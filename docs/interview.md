# "What is JPA auditing in Spring Boot?"
JPA auditing allows us to automatically maintain metadata such as an entity's creation time and last modification time. We enable it using @EnableJpaAuditing, mark fields with @CreatedDate and @LastModifiedDate, and use AuditingEntityListener to handle the entity lifecycle events.


@EnableJpaAuditing
        ↓
Turn auditing ON


@CreatedDate
        ↓
When was it created?


@LastModifiedDate
        ↓
When was it last changed?


AuditingEntityListener
        ↓
Listen to entity lifecycle
and apply the auditing information



# Why use Map<String, String> for validation errors?
Good interview answer:
We need to associate each invalid field with its corresponding validation message. A map gives direct key-based lookup, so the client can easily retrieve the error for a specific field.


# Why use a generic ApiResponse<T>?
Answer:
Different APIs return different data types, such as a User, Project, Task, or List of objects. Generics allow us to create one reusable response wrapper while maintaining compile-time type safety.


# Why use @RestControllerAdvice?
Answer:
It centralizes exception handling across controllers, keeps controllers focused on HTTP request handling, and ensures that API errors have a consistent response format.

# Why use DTOs instead of exposing JPA entities?
Answer:
DTOs separate the external API contract from the persistence model. This prevents clients from controlling internal fields, allows independent validation, and avoids exposing persistence details.




# Why did you create organization_members instead of putting organization_id inside the users table?

A strong answer is:
"Because WorkFlowHub is a multi-tenant application where a user can belong to multiple organizations. Therefore, User and Organization have a many-to-many relationship. I model that relationship using an organization_members bridge table, where each membership stores the organization, user, role, status, and membership-specific information such as location. I also enforce a unique constraint on organization_id and user_id to prevent duplicate memberships."