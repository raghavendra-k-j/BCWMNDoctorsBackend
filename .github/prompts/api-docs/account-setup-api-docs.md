# Account Setup API Documentation

## Overview

The Account Setup API provides endpoints for setting up new user accounts through a multi-step verification process. The workflow includes email/phone verification, password setup, and doctor profile setup (for staff users).

**Base Path:** `/api/account-setup`

---

## Data Models

### AccountSetupStep

Enum representing the current step in the account setup workflow.

| Value | Description |
|-------|-------------|
| `PRIMARY_VERIFICATION` | First verification step (always required) |
| `SECONDARY_VERIFICATION` | Optional second verification step |
| `PASSWORD_SETUP` | Password creation step |
| `DOCTOR_PROFILE_SETUP` | Profile information collection (staff only) |
| `COMPLETED` | Account setup is complete |

### VerificationMode

Enum representing the verification method.

| Value | Description |
|-------|-------------|
| `EMAIL` | Verification via email |
| `PHONE` | Verification via phone/SMS |

### OtpDeliveryChannel

Enum representing the OTP delivery channel.

| Value | Description |
|-------|-------------|
| `EMAIL` | OTP delivered via email |
| `SMS` | OTP delivered via SMS |
| `WHATSAPP` | OTP delivered via WhatsApp |

### UserType

Enum representing the type of user being set up.

| Value | Description |
|-------|-------------|
| `STAFF` | Staff member (requires doctor profile) |
| `PATIENT` | Patient account |

### AccountSetupState

Response model containing the current state of account setup.

| Field | Type | Description |
|-------|------|-------------|
| `accountSetupId` | `String` | Unique identifier for the account setup session |
| `currentStep` | `AccountSetupStep` | The current step in the workflow |
| `verificationStepState` | `VerificationStepState` | Verification details (null if not on a verification step) |

### VerificationStepState

Verification details for the current step.

| Field | Type | Description |
|-------|------|-------------|
| `verificationMode` | `VerificationMode` | Verification method (EMAIL/PHONE) |
| `maskedIdentifier` | `String` | Masked email/phone for display |
| `otpSessionData` | `OtpSessionData` | OTP session metadata |
| `mustVerify` | `boolean` | Whether verification is mandatory (can be skipped if false) |

### OtpSessionData

OTP session information for resend timing.

| Field | Type | Description |
|-------|------|-------------|
| `otpSessionId` | `String` | Unique OTP session identifier |
| `otpDeliveryChannel` | `OtpDeliveryChannel` | Channel used for OTP delivery |
| `nextResendAt` | `LocalDateTime` | Earliest time for next resend |
| `expiryMinutes` | `Integer` | OTP expiry duration in minutes |

---

## Endpoints

### 1. Initiate Account Setup (Overall Setup)

Creates a new account setup record and prepares for the primary verification step.

**Endpoint:** `POST /api/account-setup/init`

**Request Body:**

```json
{
  "facilityId": 123,
  "userType": "STAFF",
  "identifier": "user@example.com"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `facilityId` | `Long` | Yes | Facility ID where the account is being created |
| `userType` | `UserType` | Yes | Type of user (STAFF or PATIENT) |
| `identifier` | `String` | Yes | Email address or phone number for verification |

**Response:** `200 OK`

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "verificationStepState": {
    "verificationMode": "EMAIL",
    "maskedIdentifier": "u***@example.com",
    "otpSessionData": {
      "otpSessionId": "ots_9876543210",
      "otpDeliveryChannel": "EMAIL",
      "nextResendAt": "2026-03-26T10:35:00",
      "expiryMinutes": 10
    },
    "mustVerify": true
  }
}
```

---

### 2. Initiate Verification (OTP Session)

Initiates verification for a specific step (primary or secondary) and creates a new OTP session with an OTP code.

**Endpoint:** `POST /api/account-setup/verification/init`

**Request Body:**

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "identifier": "user@example.com",
  "otpDeliveryChannel": "EMAIL"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |
| `currentStep` | `AccountSetupStep` | Yes | Current verification step (PRIMARY_VERIFICATION or SECONDARY_VERIFICATION) |
| `identifier` | `String` | No | Email/phone for secondary verification. Ignored for primary verification |
| `otpDeliveryChannel` | `OtpDeliveryChannel` | No | Preferred channel (for phone). Ignored for email verification |

**Response:** `200 OK`

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "verificationStepState": {
    "verificationMode": "EMAIL",
    "maskedIdentifier": "u***@example.com",
    "otpSessionData": {
      "otpSessionId": "ots_9876543210",
      "otpDeliveryChannel": "EMAIL",
      "nextResendAt": "2026-03-26T10:35:00",
      "expiryMinutes": 10
    },
    "mustVerify": true
  }
}
```

**Notes:**
- For `PRIMARY_VERIFICATION`: The `identifier` field is ignored; server uses the identifier from initial account setup
- For `SECONDARY_VERIFICATION`: The `identifier` can override the stored identifier
- For email verification: `otpDeliveryChannel` is ignored (always EMAIL)
- For phone verification: `otpDeliveryChannel` can be specified (SMS/WHATSAPP) or server decides based on configuration

---

### 3. Resend OTP

Initiates a new account setup session and sends the first OTP.

**Endpoint:** `POST /api/account-setup/init`

**Request Body:**

```json
{
  "facilityId": 123,
  "userType": "STAFF",
  "identifier": "user@example.com"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `facilityId` | `Long` | Yes | Facility ID where the account is being created |
| `userType` | `UserType` | Yes | Type of user (STAFF or PATIENT) |
| `identifier` | `String` | Yes | Email address or phone number for verification |

**Response:** `200 OK`

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "verificationStepState": {
    "verificationMode": "EMAIL",
    "maskedIdentifier": "u***@example.com",
    "otpSessionData": {
      "otpSessionId": "ots_9876543210",
      "otpDeliveryChannel": "EMAIL",
      "nextResendAt": "2026-03-26T10:35:00",
      "expiryMinutes": 10
    },
    "mustVerify": true
  }
}
```

---

### 2. Initiate Verification

Initiates verification for a specific step (primary or secondary) and creates a new OTP session.

**Endpoint:** `POST /api/account-setup/verification/init`

**Request Body:**

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "identifier": "user@example.com",
  "otpDeliveryChannel": "EMAIL"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |
| `currentStep` | `AccountSetupStep` | Yes | Current verification step (PRIMARY_VERIFICATION or SECONDARY_VERIFICATION) |
| `identifier` | `String` | No | Email/phone for secondary verification. Ignored for primary verification |
| `otpDeliveryChannel` | `OtpDeliveryChannel` | No | Preferred channel (for phone). Ignored for email verification |

**Response:** `200 OK`

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "verificationStepState": {
    "verificationMode": "EMAIL",
    "maskedIdentifier": "u***@example.com",
    "otpSessionData": {
      "otpSessionId": "ots_9876543210",
      "otpDeliveryChannel": "EMAIL",
      "nextResendAt": "2026-03-26T10:35:00",
      "expiryMinutes": 10
    },
    "mustVerify": true
  }
}
```

**Notes:**
- For `PRIMARY_VERIFICATION`: The `identifier` field is ignored; server uses the identifier from initial account setup
- For `SECONDARY_VERIFICATION`: The `identifier` can override the stored identifier
- For email verification: `otpDeliveryChannel` is ignored (always EMAIL)
- For phone verification: `otpDeliveryChannel` can be specified (SMS/WHATSAPP) or server decides based on configuration

---

### 3. Resend OTP

Resends the OTP for the current verification step.

**Endpoint:** `POST /api/account-setup/verification/resend`

**Request Body:**

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |
| `currentStep` | `AccountSetupStep` | Yes | Current step (PRIMARY_VERIFICATION or SECONDARY_VERIFICATION) |

**Response:** `200 OK`

Same structure as Initiate Account Setup response.

---

### 4. Verify OTP

Verifies the OTP code submitted by the user.

**Endpoint:** `POST /api/account-setup/verification/verify`

**Request Body:**

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PRIMARY_VERIFICATION",
  "otpCode": "123456"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |
| `currentStep` | `AccountSetupStep` | Yes | Current verification step |
| `otpCode` | `String` | Yes | 6-digit OTP code |

**Response:** `200 OK`

Returns the updated account setup state. If verification is successful, `currentStep` will advance to the next step (SECONDARY_VERIFICATION, PASSWORD_SETUP, or DOCTOR_PROFILE_SETUP).

---

### 5. Skip Verification

Skips the secondary verification step (only allowed if `mustVerify` is false).

**Endpoint:** `POST /api/account-setup/verification/skip`

**Request Body:**

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "SECONDARY_VERIFICATION"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |
| `currentStep` | `AccountSetupStep` | Yes | Must be SECONDARY_VERIFICATION |

**Response:** `200 OK`

Returns the updated account setup state with `currentStep` advanced to PASSWORD_SETUP.

---

### 6. Get Current State

Retrieves the current state of an account setup session.

**Endpoint:** `GET /api/account-setup/{accountSetupId}/state`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |

**Response:** `200 OK`

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "PASSWORD_SETUP",
  "verificationStepState": null
}
```

---

### 7. Set Password

Sets the password for the account.

**Endpoint:** `POST /api/account-setup/{accountSetupId}/password`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |

**Request Body:**

```json
{
  "password": "SecurePass123!"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `password` | `String` | Yes | Password (min/max length as per EntityConst) |

**Response:** `200 OK`

Returns the updated account setup state. For staff users, advances to DOCTOR_PROFILE_SETUP. For patients, advances to COMPLETED.

---

### 8. Setup Doctor Profile

Sets up the doctor profile (staff only).

**Endpoint:** `POST /api/account-setup/{accountSetupId}/doctor-profile`

**Path Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `accountSetupId` | `String` | Yes | Account setup session ID |

**Request Body:** `multipart/form-data`

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `qualification` | `String` | Yes | Medical qualification |
| `speciality` | `String` | Yes | Medical specialty |
| `registrationNo` | `String` | Yes | Medical registration number |
| `careerStartDate` | `LocalDate` | Yes | Date when career started |
| `registrationCertificate` | `MultipartFile` | Yes | Registration certificate file |
| `digitalSignature` | `MultipartFile` | Yes | Digital signature file |

**Response:** `200 OK`

```json
{
  "accountSetupId": "as_1234567890",
  "currentStep": "COMPLETED",
  "verificationStepState": null
}
```

---

## Workflow Diagram

```
┌─────────────────┐
│  Init Account   │
│     Setup       │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────┐
│  PRIMARY_VERIFICATION       │
│  - Receive OTP              │
│  - Verify OTP               │
│  (mustVerify: true)         │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│  SECONDARY_VERIFICATION     │
│  - Receive OTP              │
│  - Verify OR Skip           │
│  (mustVerify: varies)       │
└────────┬────────────────────┘
         │
         ▼
┌─────────────────────────────┐
│  PASSWORD_SETUP             │
│  - Set password             │
└────────┬────────────────────┘
         │
         ├─────────────────┬──────────────────┐
         │                 │                  │
         ▼                 ▼                  ▼
    ┌─────────┐      ┌─────────┐       ┌─────────┐
    │ STAFF   │      │ PATIENT │       │  Other  │
    └────┬────┘      └────┬────┘       └────┬────┘
         │                │                │
         ▼                │                │
    ┌─────────┐           │                │
    │ DOCTOR_ │           │                │
    │ PROFILE │           │                │
    │ _SETUP  │           │                │
    └────┬────┘           │                │
         │                │                │
         └────────────────┴────────────────┘
                         │
                         ▼
                  ┌───────────┐
                  │ COMPLETED │
                  └───────────┘
```

---

## Error Responses

All endpoints may return the following error responses:

| Status Code | Description |
|-------------|-------------|
| `400 Bad Request` | Invalid request parameters or validation failure |
| `404 Not Found` | Account setup session not found |
| `409 Conflict` | Account already exists or identifier in use |
| `429 Too Many Requests` | OTP resend limit reached |
| `500 Internal Server Error` | Server error |

---

## Notes

1. **OTP Expiry:** OTP codes expire based on the `expiryMinutes` field in the response
2. **Resend Throttling:** OTP can only be resent after `nextResendAt` timestamp
3. **Step Validation:** All requests include `currentStep` to prevent out-of-order operations
4. **File Upload:** Doctor profile setup requires `multipart/form-data` encoding
5. **Staff vs Patient:** Staff users require additional doctor profile setup step
