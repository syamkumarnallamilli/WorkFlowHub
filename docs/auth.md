Step 1 → Authentication dependencies + configuration
Step 2 → PasswordEncoder
Step 3 → Auth DTOs
Step 4 → Registration
Step 5 → Login
Step 6 → JWT generation
Step 7 → JWT validation/filter
Step 8 → Refresh-token entity + repository
Step 9 → Refresh-token service
Step 10 → Refresh API
Step 11 → Logout
Step 12 → Spring Security configuration
Step 13 → Authentication tests



//otp

User submits
firstName
lastName
email
password
        │
        ▼
AuthService
        │
        ▼
Create User
emailVerified = false
        │
        ▼
VerificationTokenService
        │
        ├── invalidate old OTPs
        │
        ├── generate 6-digit OTP
        │
        ├── hash OTP
        │
        ├── expiry = 10 minutes
        │
        └── save hash
        │
        ▼
Send OTP to user's email





482913
   ↓
SHA-256
   ↓
tokenHash
   ↓
Find EMAIL_VERIFICATION token
   ↓
Does token belong to this user?
   ↓
Already used?
   ↓
Expired?
   ↓
5-attempt limit?
   ↓
Valid