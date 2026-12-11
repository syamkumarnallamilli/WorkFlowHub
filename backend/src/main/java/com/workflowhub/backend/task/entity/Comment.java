package com.workflowhub.backend.task.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

@Entity
@Table(
        name = "comments",
        indexes = {
                @Index(
                        name = "idx_comments_task",
                        columnList = "task_id"
                ),
                @Index(
                        name = "idx_comments_user",
                        columnList = "user_id"
                )
        }
)
public class Comment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "task_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_comments_task"
            )
    )
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_comments_user"
            )
    )
    private User user;

    @Column(
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String content;

    protected Comment() {
    }

    public Comment(
            Task task,
            User user,
            String content
    ) {
        this.task = task;
        this.user = user;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public Task getTask() {
        return task;
    }

    public User getUser() {
        return user;
    }

    public String getContent() {
        return content;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setContent(String content) {
        this.content = content;
    }
}