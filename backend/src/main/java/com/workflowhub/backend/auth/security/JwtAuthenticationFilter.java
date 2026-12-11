package com.workflowhub.backend.auth.security;

import com.workflowhub.backend.auth.service.JwtService;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.entity.UserStatus;
import com.workflowhub.backend.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository
    ) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization =
                request.getHeader("Authorization");

        /*
         * No Bearer token.
         *
         * Continue normally.
         */
        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token =
                authorization.substring(7).trim();

        if (token.isBlank()) {

            filterChain.doFilter(request, response);
            return;
        }

        /*
         * Validate JWT signature, structure and expiration.
         */
        if (!jwtService.isValid(token)) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            /*
             * -----------------------------------------------------
             * 1. Extract authenticated user
             * -----------------------------------------------------
             */
            Long userId =
                    jwtService.extractUserId(token);

            /*
             * -----------------------------------------------------
             * 2. Load current user
             * -----------------------------------------------------
             *
             * JWT proves token authenticity.
             *
             * Database determines current account status.
             */
            User user =
                    userRepository.findById(userId)
                            .orElse(null);

            if (user == null) {

                filterChain.doFilter(request, response);
                return;
            }

            /*
             * -----------------------------------------------------
             * 3. Current account must be ACTIVE
             * -----------------------------------------------------
             */
            if (user.getStatus() != UserStatus.ACTIVE) {

                filterChain.doFilter(request, response);
                return;
            }

            /*
             * -----------------------------------------------------
             * 4. Extract platform role
             * -----------------------------------------------------
             */
            String platformRole =
                    jwtService.extractPlatformRole(token);

            /*
             * -----------------------------------------------------
             * 5. Extract optional organization context
             * -----------------------------------------------------
             */
            Long organizationId =
                    jwtService.extractOrganizationId(token);

            OrganizationRole organizationRole =
                    jwtService.extractOrganizationRole(token);

            /*
             * Organization ID and organization role must
             * appear together.
             *
             * This protects against inconsistent JWT claims.
             */
            if ((organizationId == null)
                    != (organizationRole == null)) {

                filterChain.doFilter(request, response);
                return;
            }

            /*
             * -----------------------------------------------------
             * 6. Create platform authority
             * -----------------------------------------------------
             */
            SimpleGrantedAuthority platformAuthority =
                    new SimpleGrantedAuthority(
                            "ROLE_" + platformRole
                    );

            /*
             * -----------------------------------------------------
             * 7. Create Spring Authentication
             * -----------------------------------------------------
             */
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            List.of(platformAuthority)
                    );

            /*
             * -----------------------------------------------------
             * 8. Attach organization context
             * -----------------------------------------------------
             */
            authentication.setDetails(
                    new JwtAuthenticationDetails(
                            userId,
                            organizationId,
                            organizationRole
                    )
            );

            /*
             * -----------------------------------------------------
             * 9. Store authentication
             * -----------------------------------------------------
             */
            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

        } catch (Exception ignored) {

            /*
             * Any unexpected/malformed JWT claim means that
             * authentication cannot be established.
             */
            SecurityContextHolder.clearContext();
        }

        /*
         * Continue request.
         *
         * Spring Security will reject protected endpoints
         * if authentication was not established.
         */
        filterChain.doFilter(request, response);
    }
}