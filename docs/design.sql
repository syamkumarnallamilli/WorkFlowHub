CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,

    email VARCHAR(255) NOT NULL,

    password_hash VARCHAR(255) NOT NULL,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100) NOT NULL,

    status VARCHAR(30) NOT NULL,

    created_at DATETIME NOT NULL,

    updated_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uk_users_email
        UNIQUE (email)
);

CREATE TABLE organization_members (
    id BIGINT NOT NULL AUTO_INCREMENT,

    organization_id BIGINT NOT NULL,

    user_id BIGINT NOT NULL,

    role VARCHAR(30) NOT NULL,

    joined_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_members_organization
        FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    CONSTRAINT fk_members_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT uk_members_organization_user
        UNIQUE (organization_id, user_id),

    INDEX idx_members_user (user_id)
);


CREATE TABLE projects (
    id BIGINT NOT NULL AUTO_INCREMENT,

    organization_id BIGINT NOT NULL,

    name VARCHAR(150) NOT NULL,

    description TEXT,

    status VARCHAR(30) NOT NULL,

    start_date DATE,

    due_date DATE,

    created_at DATETIME NOT NULL,

    updated_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_projects_organization
        FOREIGN KEY (organization_id)
        REFERENCES organizations(id),

    INDEX idx_projects_organization (organization_id)
);




CREATE TABLE project_members (
    id BIGINT NOT NULL AUTO_INCREMENT,

    project_id BIGINT NOT NULL,

    user_id BIGINT NOT NULL,

    joined_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_project_members_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id),

    CONSTRAINT fk_project_members_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT uk_project_members_project_user
        UNIQUE (project_id, user_id),

    INDEX idx_project_members_user (user_id)
);



CREATE TABLE tasks (
    id BIGINT NOT NULL AUTO_INCREMENT,

    project_id BIGINT NOT NULL,

    assigned_to_user_id BIGINT,

    title VARCHAR(200) NOT NULL,

    description TEXT,

    status VARCHAR(30) NOT NULL,

    priority VARCHAR(30) NOT NULL,

    due_date DATE,

    version BIGINT NOT NULL DEFAULT 0,

    created_at DATETIME NOT NULL,

    updated_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_tasks_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id),

    CONSTRAINT fk_tasks_assigned_user
        FOREIGN KEY (assigned_to_user_id)
        REFERENCES users(id),

    INDEX idx_tasks_project (project_id),

    INDEX idx_tasks_assigned_user (assigned_to_user_id)

);



CREATE TABLE comments (
    id BIGINT NOT NULL AUTO_INCREMENT,

    task_id BIGINT NOT NULL,

    user_id BIGINT NOT NULL,

    content TEXT NOT NULL,

    created_at DATETIME NOT NULL,

    updated_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_comments_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id),

    CONSTRAINT fk_comments_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    INDEX idx_comments_task (task_id),

    INDEX idx_comments_user (user_id)
);



CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,

    user_id BIGINT NOT NULL,

    type VARCHAR(50) NOT NULL,

    title VARCHAR(200) NOT NULL,

    message TEXT NOT NULL,

    is_read BOOLEAN NOT NULL DEFAULT FALSE,

    created_at DATETIME NOT NULL,

    updated_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    INDEX idx_notifications_user (user_id),

    INDEX idx_notifications_user_read (user_id, is_read)
);