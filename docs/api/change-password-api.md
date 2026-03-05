# Change Password API Documentation

## Overview

This document describes the Change Password API endpoints for both Staff and Patient user types. These endpoints allow authenticated users to change their passwords.

## Authentication

All endpoints require Bearer Token authentication via the `Authorization` header.

---

## 1. Staff Change Password

Changes the password for the currently authenticated staff member.

### Endpoint

```
POST /auth/staff/change-password
```

### Request Headers

| Header | Value | Required |
|--------|-------|----------|
| `Authorization` | `Bearer <access_token>` | Yes |
| `Content-Type` | `application/json` | Yes |

### Request Body

```json
{
  "currentPassword": "CurrentPassword123",
  "newPassword": "NewPassword456"
}
```

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| `currentPassword` | string | Conditional* | - | Current password (optional for first-time login) |
| `newPassword` | string | Yes | Min: 8, Max: 20 characters | New password to set |

> *`currentPassword` is required unless it's the user's first-time login (initPasswordChanged is false)

### Response

| Status Code | Description |
|-------------|-------------|
| `204 No Content` | Password changed successfully |
| `400 Bad Request` | Invalid request (current password incorrect, new password same as current, validation errors) |
| `401 Unauthorized` | Invalid or expired token |

### Example Request

```bash
curl -X POST "https://api.example.com/auth/staff/change-password" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "currentPassword": "OldPass123",
    "newPassword": "NewPass456"
  }'
```

---

## 2. Patient Change Password

Changes the password for the currently authenticated patient.

### Endpoint

```
POST /auth/patient/change-password
```

### Request Headers

| Header | Value | Required |
|--------|-------|----------|
| `Authorization` | `Bearer <access_token>` | Yes |
| `Content-Type` | `application/json` | Yes |

### Request Body

```json
{
  "currentPassword": "CurrentPassword123",
  "newPassword": "NewPassword456"
}
```

| Field | Type | Required | Constraints | Description |
|-------|------|----------|-------------|-------------|
| `currentPassword` | string | Conditional* | - | Current password (optional for first-time login) |
| `newPassword` | string | Yes | Min: 8, Max: 20 characters | New password to set |

> *`currentPassword` is required unless it's the user's first-time login (initPasswordChanged is false)

### Response

| Status Code | Description |
|-------------|-------------|
| `204 No Content` | Password changed successfully |
| `400 Bad Request` | Invalid request (current password incorrect, new password same as current, validation errors) |
| `401 Unauthorized` | Invalid or expired token |

### Example Request

```bash
curl -X POST "https://api.example.com/auth/patient/change-password" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "currentPassword": "OldPass123",
    "newPassword": "NewPass456"
  }'
```

---

## Business Logic

The `ChangePasswordService` implements the following logic:

1. **First-time login handling:** If `initPasswordChanged` is false, `currentPassword` is not required
2. **Current password validation:** Verifies the provided current password matches the stored hash
3. **New password validation:** Ensures the new password is different from the current password
4. **Password hashing:** Uses BCrypt to hash the new password before storing
5. **Flag update:** Sets `initPasswordChanged` to `true` after successful password change

---

## Error Responses

### 400 Bad Request - Current password incorrect

```json
{
  "title": "Change Password Failed",
  "status": 400,
  "detail": "The current password provided is incorrect"
}
```

### 400 Bad Request - Same password

```json
{
  "title": "Change Password Failed",
  "status": 400,
  "detail": "New password cannot be the same as the current password"
}
```

### 400 Bad Request - Validation error

```json
{
  "title": "Validation Error",
  "status": 400,
  "detail": "newPassword size must be between 8 and 20"
}
```

### 401 Unauthorized - Invalid token

```json
{
  "title": "Access Denied",
  "status": 401,
  "detail": "Authentication required"
}
```

### 401 Unauthorized - Session expired

```json
{
  "title": "Session Expired",
  "status": 401,
  "detail": "Your session has expired. Please login again."
}
```

---

## Implementation References

| Component | File |
|-----------|------|
| Controller | `src/main/java/sentia/aryamba/clinic_mgmt/controllers/AuthenticationController.java` |
| Request Model | `src/main/java/sentia/aryamba/clinic_mgmt/modules/passwordreset/models/ChangePasswordReq.java` |
| Service | `src/main/java/sentia/aryamba/clinic_mgmt/modules/passwordreset/services/ChangePasswordService.java` |
| Actor Resolution | `src/main/java/sentia/aryamba/clinic_mgmt/modules/session/services/CurrentActorService.java` |

---

## Password Requirements

- **Minimum length:** 8 characters
- **Maximum length:** 20 characters
- Password must be different from the current password
