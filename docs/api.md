                    WORKFLOWHUB
                         │
             ┌───────────┴───────────┐
             │                       │
          SIGN UP                  LOGIN
             │                       │
             ▼                       ▼
     POST /api/auth/register   POST /api/auth/login
             │                       │
             ▼                       ▼
       Create User             Authenticate User
             │                       │
             ▼                       ▼
        OTP sent              Get organizations
             │                       │
             ▼                       ▼
 POST /api/auth/verify-email   AuthResponse
             │
             ▼
      Email verified
             │
             ▼
   Does user have organization?
             │
        ┌────┴────┐
        │         │
       NO        YES
        │         │
        ▼         ▼
 Organization   Dashboard
    Setup
        │
        ▼
POST /api/organizations
        │
        ▼
 Create Organization
 + Primary Location
 + OrganizationMember
        │
        ▼
     ORG_ADMIN
        │
        ▼
    Dashboard



GET /api/organizations/{organizationId}/members

    Frontend/Postman
      │
      ▼
GET /api/organizations/4/members
      │
      ▼
JwtAuthenticationFilter
      │
      ▼
Authenticated user
      │
      ▼
SecurityContextService
      │
      ├── currentUserId = 6
      │
      └── organizationId = 4
      │
      ▼
OrganizationAuthorizationService
      │
      ▼
Does user 6 belong to organization 4?
      │
   ┌──┴──┐
   │     │
  YES    NO
   │     │
   │     └──────► 403 FORBIDDEN
   │
   ▼
OrganizationMemberRepository
      │
      ▼
findByOrganizationIdAndStatus(
    4,
    ACTIVE
)
      │
      ▼
OrganizationMember entities
      │
      ▼
Map Entity → DTO
      │
      ▼
JSON response


GET /api/organizations/{organizationId}/members/{userId}

Request
  │
  ▼
Authenticate user
  │
  ▼
Check membership in organization
  │
  ▼
Find requested member
  │
  ├── exists → return member
  │
  └── doesn't exist → 404
  The userId in the URL is the member being viewed, not the authenticated user.

  Syam (userId=6)
       │
       │ GET /organizations/4/members/7
       ▼
View Rahul (userId=7)


PATCH /api/organizations/{organizationId}/members/{userId}/role
Authenticated user
       │
       ▼
Active organization membership?
       │
       ▼
ORG_ADMIN?
       │
   ┌───┴────┐
   │        │
  YES       NO
   │        │
   │        └────► 403
   │
   ▼
Find target member
   │
   ▼
Validate role transition
   │
   ▼
Update role
   │
   ▼
Save
   │
   ▼
Return member


7. Phase D — Last-admin protection
Before changing/removing ORG_ADMIN
             │
             ▼
Count active ORG_ADMIN members
             │
        ┌────┴────┐
        ▼         ▼
      > 1         1
       │           │
       ▼           ▼
     ALLOW       REJECT
                  409




DELETE /api/organizations/{organizationId}/members/{userId}


But we probably won't physically delete the row.

Instead:
status:
ACTIVE
   ↓
REMOVED

Why?

Because membership history can matter for:
- auditing
- activity logs
- reporting
- future re-invitation
- historical project information
So:
organization_members

user 7
status = ACTIVE

       ↓ remove

user 7
status = REMOVED

And our normal member-list API won't show that person because it queries:
OrganizationMemberStatus.ACTIVE




Phase F — Invitation system
Only after membership management is understood.
ORG_ADMIN
    │
    ▼
Invite user
    │
    ▼
OrganizationInvitation
    │
    ├── email
    ├── organization
    ├── invitedBy
    ├── token
    ├── status
    ├── expiresAt
    └── ...
    │
    ▼
User accepts
    │
    ▼
OrganizationMember created
    │
    ▼
ACTIVE

Notice something important:
Invitation ≠ Membership
Invitation means:
"We want this person to join."

Membership means:
"This person is a member."

So don't create an invitation record every time we create a membership.

Your initial organization creator is different:
Create Organization
       ↓
OrganizationMember
       ↓
ORG_ADMIN + ACTIVE

No invitation is required.



10. Role-change business rules
We now have:
MEMBER → MANAGER
ORG_ADMIN
   │
   ▼
MEMBER → MANAGER

Allowed.
MANAGER → MEMBER
Allowed.
MEMBER → ORG_ADMIN
Allowed by the current core role model.
MANAGER → ORG_ADMIN
Allowed.
ORG_ADMIN → MANAGER
Allowed only if another active ORG_ADMIN exists.
ORG_ADMIN → MEMBER
Same protection.
Removing ORG_ADMIN
Allowed only when another active admin remains.

So the important invariant is:
Every ACTIVE organization must have
at least one ACTIVE ORG_ADMIN.

That is a business invariant, not merely a security rule.




Organization Invitations

USER
 │
 ├── Register
 │
 ├── Verify Email
 │
 ├── Create Organization
 │       │
 │       └── ORG_ADMIN membership
 │
 └── Organization Dashboard
          │
          ├── Members
          │    ├── View members
          │    ├── Change role
          │    └── Remove member
          │
          └── Invitations  ← NEXT
               │
               ├── Invite user
               ├── Pending invitation
               ├── Accept invitation
               ├── Reject invitation
               ├── Cancel invitation
               └── Expire invitation



               ORG_ADMIN / MANAGER
       │
       │ email + role
       ▼
Create Invitation
       │
       ├── email = rahul@gmail.com
       ├── role = MEMBER
       ├── status = PENDING
       ├── token_hash
       └── expires_at
       │
       ▼
Send invitation email
       │
       ▼
/invitations/{token}
       │
       ├───────────────┐
       ▼               ▼
Existing account   No account
       │               │
     LOGIN          REGISTER
       │               │
       └───────┬───────┘
               ▼
        Email verified
               │
               ▼
     Invitation validation
               │
        ┌──────┴──────┐
        ▼             ▼
      ACCEPT        REJECT
        │
        ▼
OrganizationMember
ACTIVE
        │
        ▼
MEMBER / MANAGER





project

POST /api/projects
        │
        ▼
JWT Authentication
        │
        ▼
JwtAuthenticationFilter
        │
        ├── userId
        ├── organizationId
        └── organizationRole
        │
        ▼
ProjectController
        │
        ▼
ProjectServiceImpl
        │
        ├── requireManagerOrAdmin()
        │
        ├── getCurrentOrganizationId()
        │
        ├── validate dates
        │
        ├── load Organization
        │
        ├── load User
        │
        ├── create Project
        │
        ▼
ProjectRepository
        │
        ▼
MySQL



                         USER
                          │
                          ▼
                       LOGIN
                          │
                 ┌────────┴────────┐
                 │                 │
              1 org              2+ orgs
                 │                 │
             auto-select       user selects
                 │                 │
                 └────────┬────────┘
                          ▼
                  CURRENT ORG JWT
                          │
              ┌───────────┴───────────┐
              │                       │
          organizationId          organizationRole
              │                       │
              └───────────┬───────────┘
                          ▼
                    PROJECT API
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
      CREATE             READ             UPDATE
        │                 │                 │
 Manager/Admin       Any member       Manager/Admin
        │                 │                 │
        └─────────────────┼─────────────────┘
                          │
                          ▼
                     ORGANIZATION
                          │
                          ▼
                       PROJECT