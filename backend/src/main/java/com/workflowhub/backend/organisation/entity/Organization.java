package com.workflowhub.backend.organisation.entity;



import com.workflowhub.backend.common.entity.BaseEntity;

import jakarta.persistence.*;

@Entity
@Table(name = "organizations",uniqueConstraints = {
        @UniqueConstraint(name = "uk_organizations_slug", columnNames = "slug")
    }
)
public class Organization extends BaseEntity {

    // Primary key of the organization.
    // Example: 1, 2, 3...
    // MySQL will generate this automatically.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Organization name.
    // Example: Accenture, TCS, Infosys
    //
    // nullable = false means organization name is required.
    // We are NOT using unique = true because two organizations
    // can legally have the same name.
    @Column(nullable = false)
    private String name;
    // Slug is a URL-friendly version of the organization name.
    // Example: Accenture -> accenture, TCS -> tcs, Infosys ->
     @Column(nullable = false,  length = 100)
    private String slug;
// Status of the organization.
    // Example: ACTIVE, INACTIVE, PENDING
    @Column(nullable = false, length = 30)
    private String status;

    // JPA requires a no-argument constructor.
    public Organization() {
    }

    // Convenient constructor for creating an organization.
    public Organization(String name, String slug, String status) {
        this.name = name;
          this.slug = slug;
        this.status = status;
    }

    // Get organization ID.
    public Long getId() {
        return id;
    }

    // Get organization name.
    public String getName() {
        return name;
    }

    // Get organization slug.
    public String getSlug() {
        return slug;
    }

    // Get organization status.
    public String getStatus() {
        return status;
    }

    // Change organization name.
    public void setName(String name) {
        this.name = name;
    }

    // Change organization slug.
    public void setSlug(String slug) {
        this.slug = slug;
    }

    // Change organization status.
    public void setStatus(String status) {
        this.status = status;
    }
}