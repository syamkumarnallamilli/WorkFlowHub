# The mental model I want you to remember
Think about your company's real-world structure:
Organization = company
OrganizationMember = employee of that company
Team = group the employee works with
TeamMember = employee belongs to that team
Project = business initiative
ProjectTeam = team contributing to that initiative
ProjectMember = employee participating in that initiative
Task = specific work
Task assignee = employee responsible for that work

# one employee can be
Syam
│
├── ABC Technologies → ORG_ADMIN
│     │
│     ├── Backend Team
│     │
│     ├── E-Commerce Project
│     │     └── Login API Task
│     │
│     └── Mobile App Project
│
├── XYZ Labs → MEMBER
│     │
│     └── QA Team
│
└── PQR → MANAGER