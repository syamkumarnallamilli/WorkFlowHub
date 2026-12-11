package com.workflowhub.backend.task.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.common.response.PagedResponse;
import com.workflowhub.backend.notification.entity.NotificationType;
import com.workflowhub.backend.notification.service.NotificationService;
import com.workflowhub.backend.task.dto.CommentRequest;
import com.workflowhub.backend.task.dto.CommentResponse;
import com.workflowhub.backend.task.entity.Comment;
import com.workflowhub.backend.task.entity.Task;
import com.workflowhub.backend.task.repository.CommentRepository;
import com.workflowhub.backend.task.repository.TaskRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Comments on tasks.
 *
 * Access rule: a person may read or write comments on a task only if they
 * can read the task itself. That check is delegated to
 * TaskService.getTask, which already enforces tenant isolation and project
 * membership, so the two rules can never drift apart.
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskService taskService;
    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;
    private final NotificationService notificationService;

    public CommentServiceImpl(
            CommentRepository commentRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskService taskService,
            SecurityContextService securityContextService,
            OrganizationAuthorizationService organizationAuthorizationService,
            NotificationService notificationService
    ) {
        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskService = taskService;
        this.securityContextService = securityContextService;
        this.organizationAuthorizationService = organizationAuthorizationService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CommentResponse> getComments(
            Long projectId,
            Long taskId,
            int page,
            int size
    ) {

        requireTaskAccess(projectId, taskId);

        Pageable pageable =
                PageRequest.of(
                        Math.max(page, 0),
                        Math.min(Math.max(size, 1), 100),
                        Sort.by(Sort.Direction.ASC, "createdAt", "id")
                );

        return PagedResponse.from(
                commentRepository
                        .findAllByTaskId(taskId, pageable)
                        .map(this::toResponse)
        );
    }

    @Override
    @Transactional
    public CommentResponse addComment(
            Long projectId,
            Long taskId,
            CommentRequest request
    ) {

        Task task = requireTaskAccess(projectId, taskId);

        User author = currentUser();

        Comment saved =
                commentRepository.save(
                        new Comment(
                                task,
                                author,
                                normalize(request.content())
                        )
                );

        notifyInterestedPeople(task, author);

        return toResponse(saved);
    }

    @Override
    @Transactional
    public CommentResponse updateComment(
            Long projectId,
            Long taskId,
            Long commentId,
            CommentRequest request
    ) {

        requireTaskAccess(projectId, taskId);

        Comment comment = requireComment(taskId, commentId);

        if (!comment.getUser().getId().equals(
                securityContextService.getCurrentUserId())) {

            throw new AccessDeniedException(
                    "You can only edit your own comments"
            );
        }

        comment.setContent(normalize(request.content()));

        return toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public void deleteComment(
            Long projectId,
            Long taskId,
            Long commentId
    ) {

        requireTaskAccess(projectId, taskId);

        Comment comment = requireComment(taskId, commentId);

        boolean isAuthor =
                comment.getUser().getId().equals(
                        securityContextService.getCurrentUserId()
                );

        boolean isPrivileged =
                organizationAuthorizationService.isManager()
                        || organizationAuthorizationService
                                .isOrganizationAdmin();

        if (!isAuthor && !isPrivileged) {
            throw new AccessDeniedException(
                    "You can only delete your own comments"
            );
        }

        commentRepository.delete(comment);
    }

    // ---------------------------------------------------------

    private Task requireTaskAccess(Long projectId, Long taskId) {

        // Throws 404/403 if the task is not visible to this person.
        taskService.getTask(projectId, taskId);

        return taskRepository
                .findByIdAndOrganizationId(
                        taskId,
                        securityContextService.getCurrentOrganizationId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found")
                );
    }

    private Comment requireComment(Long taskId, Long commentId) {

        return commentRepository
                .findById(commentId)
                .filter(comment ->
                        comment.getTask().getId().equals(taskId)
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Comment not found")
                );
    }

    private User currentUser() {
        return userRepository
                .findById(securityContextService.getCurrentUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );
    }

    private void notifyInterestedPeople(Task task, User author) {

        // The assignee and the creator, once each, never the author.
        Map<Long, User> recipients = new LinkedHashMap<>();

        if (task.getAssignedToUser() != null) {
            recipients.put(
                    task.getAssignedToUser().getId(),
                    task.getAssignedToUser()
            );
        }
        if (task.getCreatedBy() != null) {
            recipients.putIfAbsent(
                    task.getCreatedBy().getId(),
                    task.getCreatedBy()
            );
        }
        recipients.remove(author.getId());

        for (User recipient : recipients.values()) {
            notificationService.notifyUser(
                    recipient,
                    NotificationType.TASK_COMMENTED,
                    "New comment on \"" + task.getTitle() + "\"",
                    displayName(author) + " commented on this task."
            );
        }
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getUser().getId(),
                displayName(comment.getUser()),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }

    private String displayName(User user) {
        String last = user.getLastName();
        return last == null || last.isBlank()
                ? user.getFirstName()
                : user.getFirstName() + " " + last;
    }

    private String normalize(String content) {
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Comment cannot be empty");
        }
        return trimmed;
    }
}
