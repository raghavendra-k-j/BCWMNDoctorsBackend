# Phone Verification API

**Base URL:** `/verification`

All endpoints require authentication (extracts `CurrentActor` from request).

---

## 1. Initiate Phone Verification

**POST** `/verification/phone/initiate`

Initiates phone verification by sending OTP via SMS or WhatsApp.

### Request Body

```json
{
  "phone": "string (required)",
  "intent": "string (required)",
  "channel": "string (optional)"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `phone` | string | Yes | Phone number to verify |
| `intent` | enum | Yes | Purpose of verification. Values: `VERIFY_PHONE`, `UPDATE_PHONE` |
| `channel` | enum | No | OTP delivery channel. Values: `SMS`, `WHATSAPP`. Defaults to policy setting |

### Response (200 OK)

```json
{
  "actionId": "string",
  "phone": "string",
  "channel": "SMS",
  "expiresAt": "2026-03-05T12:00:00",
  "nextResendAt": "2026-03-05T11:01:00"
}
```

| Field | Type | Description |
|-------|------|-------------|
| `actionId` | string | Unique identifier for this verification session |
| `phone` | string | The phone number being verified |
| `channel` | enum | Channel used for OTP delivery (`SMS` or `WHATSAPP`) |
| `expiresAt` | datetime | When the OTP expires |
| `nextResendAt` | datetime | Earliest time a resend is allowed |

---

## 2. Resend OTP

**POST** `/verification/phone/resend-otp`

Resends OTP for an existing verification session. Optionally changes delivery channel.

### Request Body

```json
{
  "actionId": "string (required)",
  "channel": "string (optional)"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `actionId` | string | Yes | Action ID from initiation response |
| `channel` | enum | No | Change channel for this resend. Values: `SMS`, `WHATSAPP` |

### Response (200 OK)

```json
{
  "actionId": "string",
  "channel": "SMS",
  "nextResendAt": "2026-03-05T11:02:00"
}
```

| Field | Type | Description |
|-------|------|-------------|
| `actionId` | string | The verification session ID |
| `channel` | enum | Channel used for OTP delivery |
| `nextResendAt` | datetime | Earliest time next resend is allowed |

---

## 3. Verify OTP

**POST** `/verification/phone/verify-otp`

Verifies the OTP entered by the user.

### Request Body

```json
{
  "actionId": "string (required)",
  "otp": "string (required)"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `actionId` | string | Yes | Action ID from initiation response |
| `otp` | string | Yes | The OTP code entered by user |

### Response (200 OK)

```json
{
  "actionId": "string",
  "success": true
}
```

| Field | Type | Description |
|-------|------|-------------|
| `actionId` | string | The verification session ID |
| `success` | boolean | Whether verification succeeded |

---

## Enums Reference

### VerificationIntent

| Value | Description |
|-------|-------------|
| `VERIFY_PHONE` | Verifying existing phone number |
| `UPDATE_PHONE` | Adding or updating phone number |

### PhoneOtpChannel

| Value | Description |
|-------|-------------|
| `SMS` | Deliver OTP via SMS |
| `WHATSAPP` | Deliver OTP via WhatsApp |

---

## Typical Flow

1. **Initiate** - Call `/phone/initiate` with phone and intent
2. **User receives OTP** via SMS/WhatsApp
3. **Verify** - Call `/phone/verify-otp` with actionId and OTP
4. If OTP expired or not received, **Resend** - Call `/phone/resend-otp`
