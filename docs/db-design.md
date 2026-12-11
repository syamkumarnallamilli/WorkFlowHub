Next.js Frontend
       │
       │ REST / WebSocket
       ▼
Spring Boot Backend
       │
       ├──────────────► MySQL
       │                │
       │                ├── Organizations
       │                ├── Users
       │                ├── Memberships
       │                ├── Projects
       │                ├── Tasks
       │                ├── Comments
       │                └── Notifications
       │
       ├──────────────► MongoDB
       │                  └── Activity / Audit Events
       │
       └──────────────► Redis
                          └── Cache / Rate Limiting


# organizations

| Column | Type | Constraint | Purpose |
|---|---|---|---|
| `id` | BIGINT | PK | Unique   organization identifier |
| `name` | VARCHAR(150) | NOT NULL | Human-readable organization name |
| `slug` | VARCHAR(180) | NOT NULL, UNIQUE | URL/API-friendly identifier |
| `status` | VARCHAR/ENUM | NOT NULL | Organization lifecycle state |
| `created_at` | TIMESTAMP | NOT NULL | Creation time |
| `updated_at` | TIMESTAMP | NOT NULL | Last modification time |


# slug====>
The slug is useful for:
- URLs
- API identifiers
- readable organization references
- frontend routing
- SEO if public pages are later introduced
## example
name = "Acme Technologies"

slug = "acme-technologies"

# One organization can have multiple locations.
organizations
       │
       │ 1
       │
       │
       │ N
       ▼
organization_locations


# example

Acme Technologies
       │
       ├── Acme HQ
       │
       ├── Bengaluru Branch
       │
       └── Mumbai Branch



    CREATE TABLE organizations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    name VARCHAR(150) NOT NULL,

    slug VARCHAR(180) NOT NULL UNIQUE,

    status VARCHAR(30) NOT NULL,

    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);


CREATE TABLE organization_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    organization_id BIGINT NOT NULL,

    location_name VARCHAR(150) NOT NULL,

    address_line1 VARCHAR(255) NOT NULL,

    city VARCHAR(100) NOT NULL,

    state VARCHAR(100) NOT NULL,

    country VARCHAR(100) NOT NULL,

    postal_code VARCHAR(20),

    latitude DECIMAL(10, 7),

    longitude DECIMAL(10, 7),

    is_primary BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_location_organization
        FOREIGN KEY (organization_id)
        REFERENCES organizations(id)
);



# Step 2 — Design the users table
User
│
├── John Doe
├── Priya Shah
├── Rahul Verma
└── Ananya Rao

But there is an important architectural point:
A User is not the same thing as an Organization Member.

A user is an account.
Membership answers:
Which organization does this user belong to, and what role does the user have there?

This distinction is extremely important for our multi-tenant design.


# Our users table

users
------------------------------------------------
id
email
password_hash
first_name
last_name
status
created_at
updated_at


CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,

    email VARCHAR(255) NOT NULL UNIQUE,

    password_hash VARCHAR(255) NOT NULL,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100) NOT NULL,

    status VARCHAR(30) NOT NULL,

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP NOT NULL
);

User enters password
        │
        ▼
Spring Security PasswordEncoder
        │
        ▼
Hash
        │
        ▼
password_hash
        │
        ▼
MySQL


User enters password
        │
        ▼
PasswordEncoder.matches()
        │
        ├── MATCH → authenticate
        │
        └── NO MATCH → reject



# 10. Why don't we put organization_id here?
A beginner might design:
users
--------------------------------
id
organization_id
email
name
...
--->But it creates a problem.



Imagine:
John

works with:
Acme Technologies

and also:
BrightLabs Solutions

If we have:
users

501 | 101 | john@example.com

then John can belong to only:
organization_id = 101

We cannot represent:
John → Acme
John → BrightLabs

without duplicating the user.
We don't want:
501 | Acme     | john@example.com
502 | BrightLabs| john@example.com

because that would mean two user accounts for the same person.
### Correct solution: membership table
Instead:
USER
   N
   │
   │
   ▼
ORGANIZATION_MEMBER
   ▲
   │
   │
   N
ORGANIZATION

More precisely:
users
   │
   │ 1
   │
   │ N
   ▼
organization_members
   ▲
   │ N
   │
   │ 1
organizations

This creates a many-to-many relationship:
User N : N Organization

through:
organization_members

12. Real example
Suppose:
User 501 = John

Organizations:
101 = Acme
102 = BrightLabs

Membership table:
organization_members

id    organization_id    user_id    role
------------------------------------------------
9001       101             501      ORG_ADMIN
9002       102             501      MEMBER

Now the database says:
John
 │
 ├── Acme
 │     └── ORG_ADMIN
 │
 └── BrightLabs
       └── MEMBER

This is exactly why organization_id does not belong directly in users.



### User identity vs membership identity
This distinction is excellent for interviews.
User
Answers:
Who is this person?

User 501
John Doe
john@example.com

Membership
Answers:
What does this person do inside this organization?

User 501
Organization 101
Role = ORG_ADMIN

Therefore:
USER
    = identity

MEMBERSHIP
    = relationship + role + tenant context


    =====>The membership table tells us which role belongs to which organization.

# Edge Cases
Case 1 — One user joins one organization
Case 2 — Same user joins two organizations
Case 3 — Two users join the same organization

case 4 - Same user is invited to the same organization twice
5.User changes role within an organization
6.User leaves an organization
7.User leaves one organization but remains in another
8.Organization exists with zero members
9.User exists without belonging to any organization
Membership references a non-existent organization
Membership references a non-existent user
Two users try to register with the same email
Two organizations have the same name
Two organizations try to use the same slug
Organization is deleted
User is deleted
Admin tries to remove/leave as the only admin
Organization has multiple admins
Same user has multiple roles in the same organization
User changes from MEMBER to ORG_ADMIN
Organization has 1,000 members
User belongs to 100 organizations
Organization changes its name
User changes their email
User has a pending organization invitation
User accepts the same invitation twice
Frontend sends an incorrect organization ID
User tries to make themselves an ORG_ADMIN
User tries to access an organization they don't belong to
Duplicate memberships exist because UNIQUE constraint is missing
Organization creation succeeds but user creation fails
User and organization creation succeed but membership creation fails
Organization has multiple locations
User belongs to an organization but works at one specific location
User transfers from one organization location to another
Organization location is closed while users are assigned to it
User belongs to organization but has no location
Same organization has different membership roles
User completely deletes their WorkFlowHub account
The last member/admin leaves an organization




                    ┌─────────────────┐
                    │      users      │
                    │─────────────────│
                    │ PK id           │
                    │ email           │
                    │ password_hash   │
                    └────────┬────────┘
                             │
                             │ 1
                             │
                             │ N
                  ┌──────────▼──────────┐
                  │ organization_members│
                  │─────────────────────│
                  │ PK id               │
                  │ FK user_id          │
                  │ FK organization_id  │
                  │ FK location_id      │
                  │ role                │
                  │ status              │
                  │ joined_at           │
                  │ created_at          │
                  │ updated_at          │
                  └───────┬───────┬─────┘
                          │       │
                       N  │       │ N
                          │       │
                       1  │       │ 1
                          │       │
             ┌────────────▼─┐   ┌─▼──────────────────┐
             │ organizations│   │organization_locations│
             │──────────────│   │─────────────────────│
             │ PK id        │   │ PK id               │
             │ name         │   │ FK organization_id  │
             │ slug         │   │ city                │
             │ status       │   │ address             │
             └──────────────┘   └─────────────────────┘

final
                    ┌─────────────────┐
                    │      users      │
                    │─────────────────│
                    │ PK id           │
                    │ email           │
                    │ password_hash   │
                    └────────┬────────┘
                             │
                             │ 1
                             │
                             │ N
                  ┌──────────▼──────────┐
                  │ organization_members│
                  │─────────────────────│
                  │ PK id               │
                  │ FK user_id          │
                  │ FK organization_id  │
                  │ FK location_id      │
                  │ role                │
                  │ status              │
                  │ joined_at           │
                  │ created_at          │
                  │ updated_at          │
                  └───────┬───────┬─────┘
                          │       │
                       N  │       │ N
                          │       │
                       1  │       │ 1
                          │       │
             ┌────────────▼─┐   ┌─▼──────────────────┐
             │ organizations│   │organization_locations│
             │──────────────│   │─────────────────────│
             │ PK id        │   │ PK id               │
             │ name         │   │ FK organization_id  │
             │ slug         │   │ city                │
             │ status       │   │ address             │
             └──────────────┘   └─────────────────────┘




organization_members
Column	Type	Null	Key / Constraint	Purpose
id	BIGINT	NO	PK	Membership identifier
organization_id	BIGINT	NO	FK	Organization
user_id	BIGINT	NO	FK	User
role	VARCHAR	NO	—	Role inside this organization
joined_at	DATETIME	NO	—	When membership became active






# OrganizationMember ER diagram

┌──────────────────────┐
│       USERS          │
├──────────────────────┤
│ PK id                │
│ email UNIQUE         │
│ first_name           │
│ last_name            │
│ status               │
└──────────┬───────────┘
           │
           │ 1
           │
           │ N
┌──────────▼───────────┐
│ ORGANIZATION_MEMBERS │
├──────────────────────┤
│ PK id                │
│ FK organization_id   │
│ FK user_id           │
│ role                 │
│ joined_at            │
├──────────────────────┤
│ UNIQUE               │
│ (organization_id,    │
│  user_id)            │
└──────────┬───────────┘
           │
           │ N
           │
           │ 1
┌──────────▼───────────┐
│   ORGANIZATIONS      │
├──────────────────────┤
│ PK id                │
│ name                 │
│ slug UNIQUE          │
│ status               │
│ created_at           │
│ updated_at           │
└──────────────────────┘



USER
  │
  │ 1
  │
  │
  │ N
ORGANIZATION_MEMBER
  │
  │ N
  │
  │ 1
ORGANIZATION


One User
   ↓
can have many memberships

One Organization
   ↓
can have many members