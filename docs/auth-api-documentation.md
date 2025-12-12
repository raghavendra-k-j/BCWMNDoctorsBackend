# Authentication API Documentation

This document provides complete API documentation for Staff and Patient authentication endpoints.

---

## Staff Authentication

Base URL: `/staff/auth`

### 1. Staff Login

**Endpoint:** `POST /staff/auth/login`

**Description:** Authenticate staff member and create a session.

#### Request Body

```json
{
  "facilityId": 1,
  "branchId": 1,
  "identifier": "john.doe@example.com",
  "password": "your_password"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `facilityId` | `Long` | ✅ Yes | The facility ID the staff belongs to |
| `branchId` | `Long` | ✅ Yes | The branch ID the staff belongs to |
| `identifier` | `String` | ✅ Yes | Email, phone number, or username (max 255 chars) |
| `password` | `String` | ✅ Yes | Staff password |

#### Success Response (200 OK)

```json
{
  "user": {
    "id": 1,
    "userType": "STAFF",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "+1234567890",
    "profilePictureUrl": "https://example.com/profile.jpg",
    "staffSessionRole": {
      "role": {
        "roleId": "1",
        "type": "admin",
        "isDefault": true,
        "name": "Administrator"
      },
      "permissions": [
        "staff.view",
        "staff.create",
        "staff.update",
        "patient.view",
        "patient.create"
      ]
    }
  },
  "authToken": {
    "type": "Bearer",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

#### Response Fields

| Field | Type | Description |
|-------|------|-------------|
| `user.id` | `Long` | Staff ID |
| `user.userType` | `String` | Always `"STAFF"` |
| `user.firstName` | `String` | Staff first name |
| `user.lastName` | `String` | Staff last name |
| `user.email` | `String` | Staff email address |
| `user.phone` | `String` | Staff phone number |
| `user.profilePictureUrl` | `String` | URL to profile picture (nullable) |
| `user.staffSessionRole.role.roleId` | `String` | Role ID (serialized as string) |
| `user.staffSessionRole.role.type` | `String` | Role type: `"admin"`, `"doctor"`, or `"front_desk"` |
| `user.staffSessionRole.role.isDefault` | `Boolean` | Whether this is a default role |
| `user.staffSessionRole.role.name` | `String` | Display name of the role |
| `user.staffSessionRole.permissions` | `String[]` | List of permission IDs granted to this role |
| `authToken.type` | `String` | Token type, always `"Bearer"` |
| `authToken.accessToken` | `String` | JWT access token for authentication |

#### Error Responses

| Status | Condition | Response |
|--------|-----------|----------|
| 401 | Invalid credentials | `{ "title": "Login Failed", "detail": "The email or password you entered is incorrect..." }` |
| 401 | Account inactive | `{ "title": "Login Failed", "detail": "Your account is currently inactive..." }` |
| 401 | Role inactive | `{ "title": "Login Failed", "detail": "Your role has been deactivated..." }` |

---

### 2. Staff Logout

**Endpoint:** `POST /staff/auth/logout`

**Description:** End the current staff session.

#### Headers

| Header | Required | Description |
|--------|----------|-------------|
| `Authorization` | ✅ Yes | `Bearer <accessToken>` |

#### Success Response (204 No Content)

No response body.

---

### 3. Get Current Staff

**Endpoint:** `GET /staff/auth/me`

**Description:** Return current session user details.

#### Headers

| Header | Required | Description |
|--------|----------|-------------|
| `Authorization` | ✅ Yes | `Bearer <accessToken>` |

#### Success Response (200 OK)

```json
{
  "id": 1,
  "userType": "STAFF",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "profilePictureUrl": "https://example.com/profile.jpg",
  "staffSessionRole": {
    "role": {
      "roleId": "1",
      "type": "admin",
      "isDefault": true,
      "name": "Administrator"
    },
    "permissions": [
      "staff.view",
      "staff.create"
    ]
  }
}
```

---

## Patient Authentication

Base URL: `/patient/auth`

### 1. Patient Login

**Endpoint:** `POST /patient/auth/login`

**Description:** Authenticate patient and create a session.

#### Request Body

```json
{
  "facilityId": 1,
  "identifier": "patient@example.com",
  "password": "your_password"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `facilityId` | `Long` | ✅ Yes | The facility ID the patient belongs to |
| `identifier` | `String` | ✅ Yes | Email or phone number (max 255 chars) |
| `password` | `String` | ✅ Yes | Patient password |

> **Note:** Patient login does not require `branchId` (unlike staff login).

#### Success Response (200 OK)

```json
{
  "user": {
    "id": 1,
    "userType": "PATIENT",
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "phone": "+1234567890",
    "profilePictureUrl": "https://example.com/profile.jpg"
  },
  "authToken": {
    "type": "Bearer",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

#### Response Fields

| Field | Type | Description |
|-------|------|-------------|
| `user.id` | `Long` | Patient ID |
| `user.userType` | `String` | Always `"PATIENT"` |
| `user.name` | `String` | Patient full name |
| `user.email` | `String` | Patient email address |
| `user.phone` | `String` | Patient phone number |
| `user.profilePictureUrl` | `String` | URL to profile picture (nullable) |
| `authToken.type` | `String` | Token type, always `"Bearer"` |
| `authToken.accessToken` | `String` | JWT access token for authentication |

#### Error Responses

| Status | Condition | Response |
|--------|-----------|----------|
| 401 | Invalid credentials | `{ "title": "Login Failed", "detail": "The email or password you entered is incorrect..." }` |
| 401 | Account inactive | `{ "title": "Login Failed", "detail": "Your account is currently inactive..." }` |

---

### 2. Patient Logout

**Endpoint:** `POST /patient/auth/logout`

**Description:** End the current patient session.

#### Headers

| Header | Required | Description |
|--------|----------|-------------|
| `Authorization` | ✅ Yes | `Bearer <accessToken>` |

#### Success Response (204 No Content)

No response body.

---

### 3. Get Current Patient

**Endpoint:** `GET /patient/auth/me`

**Description:** Return current session user details.

#### Headers

| Header | Required | Description |
|--------|----------|-------------|
| `Authorization` | ✅ Yes | `Bearer <accessToken>` |

#### Success Response (200 OK)

```json
{
  "id": 1,
  "userType": "PATIENT",
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "phone": "+1234567890",
  "profilePictureUrl": "https://example.com/profile.jpg"
}
```

---

## Enums Reference

### UserType

| Value | Label | Description |
|-------|-------|-------------|
| `STAFF` | Staff | Staff member user type |
| `PATIENT` | Patient | Patient user type |

### RoleType

| Value | Name | Description |
|-------|------|-------------|
| `admin` | Administrator | Full administrative access |
| `doctor` | Doctor | Medical professional access |
| `front_desk` | Front Desk | Reception/front desk access |

---

## Authentication Headers

For all authenticated endpoints, include the Authorization header:

```
Authorization: Bearer <accessToken>
```

The `accessToken` is obtained from the login response's `authToken.accessToken` field.

---

## TypeScript Interfaces (Frontend Reference)

```typescript
// Request Types
interface StaffLoginReq {
  facilityId: number;
  branchId: number;
  identifier: string;
  password: string;
}

interface PatientLoginReq {
  facilityId: number;
  identifier: string;
  password: string;
}

// Response Types
interface StaffLoginRes {
  user: StaffSessionUser;
  authToken: AuthToken;
}

interface PatientLoginRes {
  user: PatientSessionUser;
  authToken: AuthToken;
}

interface AuthToken {
  type: string;       // "Bearer"
  accessToken: string;
}

interface StaffSessionUser {
  id: number;
  userType: "STAFF";
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  profilePictureUrl: string | null;
  staffSessionRole: StaffSessionRole;
}

interface StaffSessionRole {
  role: RoleBase;
  permissions: string[];
}

interface RoleBase {
  roleId: string;
  type: "admin" | "doctor" | "front_desk";
  isDefault: boolean;
  name: string;
}

interface PatientSessionUser {
  id: number;
  userType: "PATIENT";
  name: string;
  email: string;
  phone: string;
  profilePictureUrl: string | null;
}
```
