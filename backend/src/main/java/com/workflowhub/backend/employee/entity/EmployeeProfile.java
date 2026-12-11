package com.workflowhub.backend.employee.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(
        name = "employee_profiles",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_employee_profiles_member",
                        columnNames = "organization_member_id"
                )
        }
)
public class EmployeeProfile extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "organization_member_id",
            nullable = false,
            unique = true
    )
    private OrganizationMember organizationMember;

    @Column(length = 100)
    private String designation;

    @Column(length = 100)
    private String department;

    @Column(name = "total_experience_months")
    private Integer totalExperienceMonths;

    @Column(name = "employment_start_date")
    private LocalDate employmentStartDate;

    /**
     * Skills belong to the employee profile.
     * There is intentionally no Skill entity or SkillRepository.
     * JPA stores these values in employee_profile_skills.
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "employee_profile_skills",
            joinColumns = @JoinColumn(name = "employee_profile_id")
    )
    @Column(name = "skill", nullable = false, length = 100)
    private Set<String> skills = new LinkedHashSet<>();

    protected EmployeeProfile() {
    }

    public EmployeeProfile(OrganizationMember organizationMember) {
        this.organizationMember = organizationMember;
    }

    public Long getId() {
        return id;
    }

    public OrganizationMember getOrganizationMember() {
        return organizationMember;
    }

    public String getDesignation() {
        return designation;
    }

    public String getDepartment() {
        return department;
    }

    public Integer getTotalExperienceMonths() {
        return totalExperienceMonths;
    }

    public LocalDate getEmploymentStartDate() {
        return employmentStartDate;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setTotalExperienceMonths(Integer totalExperienceMonths) {
        this.totalExperienceMonths = totalExperienceMonths;
    }

    public void setEmploymentStartDate(LocalDate employmentStartDate) {
        this.employmentStartDate = employmentStartDate;
    }

    public void setSkills(Set<String> skills) {
        this.skills.clear();
        if (skills != null) {
            this.skills.addAll(skills);
        }
    }
}
