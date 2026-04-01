# Appointment Cancellation Preview And Cancel API

> Grounded against `AppointmentsController` and the current cancellation DTOs in the codebase.
> Date: March 31, 2026.

## 1. Scope

This document covers only these two endpoints from `AppointmentsController`:

- `GET /appointments/{apptId}/cancellation-preview`
- `POST /appointments/{apptId}/cancel`

Controller base path:

- `/appointments`

Authentication:

- Both endpoints require an authenticated actor.
- The actor must have cancel permission for the target appointment.

Path parameter:

- `apptId` is supplied in the URL.
- Do not send `apptId` in the request body for the cancel API. The controller sets it from the path.

## 2. Cancellation Preview API

### Endpoint

`GET /appointments/{apptId}/cancellation-preview`

### Purpose

Returns cancellation preview data for the UI before the final cancel action is submitted.

The response includes:

- appointment status and start time
- applicable cancellation window
- payment and refund preview if applicable
- cancellation reasons visible to the current actor

### Request Body

No request body.

### Response Shape

Top-level response type: `ApptCancellationPreview`

Important fields:

- `apptId`
- `apptStatus`
- `apptStartsAt`
- `isFreeAppointment`
- `cancellationWindow`
- `payment`
- `cancellationReasons`

### Scenario 1: Staff previews a paid appointment within the allowed cancellation window

Request:

```http
GET /appointments/12045/cancellation-preview
```

Request Body:

```json
null
```

Response Body:

```json
{
  "apptId": 12045,
  "apptStatus": "CONFIRMED",
  "apptStartsAt": "2026-04-02T11:30:00",
  "isFreeAppointment": false,
  "cancellationWindow": {
    "allowed": true,
    "leadTimeMinutes": 60,
    "deadline": "2026-04-02T10:30:00",
    "wrtDateTime": "2026-03-31T15:45:00"
  },
  "payment": {
    "apptPaymentStatus": "SUCCESS",
    "isPaymentReceived": true,
    "isPaymentApproved": true,
    "totalAmount": 500.00,
    "pgFee": 10.00,
    "netAmount": 490.00,
    "refundCalculation": {
      "refundTier": "EARLY",
      "earlyRefundCutoffMinutes": 1440,
      "earlyRefundCutoffTime": "2026-04-01T11:30:00",
      "refundPercentage": 100,
      "calculatedRefundAmount": 490.00,
      "minRefundProcessingThreshold": 1.00,
      "isBelowMinRefundThreshold": false,
      "refundAmount": 490.00,
      "policyInfo": {
        "earlyPercentage": 100,
        "latePercentage": 50,
        "earlyRefundCutoffMinutes": 1440
      }
    }
  },
  "cancellationReasons": [
    {
      "reasonCode": "PATIENT_NOT_AVAILABLE",
      "label": "Patient not available",
      "refundPolicy": {
        "type": "TIME_BASED",
        "refundPercentage": null,
        "absorbPgFee": null
      }
    },
    {
      "reasonCode": "DOCTOR_NOT_AVAILABLE",
      "label": "Doctor not available",
      "refundPolicy": {
        "type": "FIXED_PERCENTAGE",
        "refundPercentage": 100,
        "absorbPgFee": true
      }
    },
    {
      "reasonCode": "OTHER",
      "label": "Other",
      "refundPolicy": {
        "type": "CUSTOM_FIXED_AMOUNT",
        "refundPercentage": null,
        "absorbPgFee": null
      }
    }
  ]
}
```

### Scenario 2: Patient previews an appointment after the cancellation deadline has passed

Request:

```http
GET /appointments/12046/cancellation-preview
```

Request Body:

```json
null
```

Response Body:

```json
{
  "apptId": 12046,
  "apptStatus": "CONFIRMED",
  "apptStartsAt": "2026-03-31T16:00:00",
  "isFreeAppointment": false,
  "cancellationWindow": {
    "allowed": false,
    "leadTimeMinutes": 60,
    "deadline": "2026-03-31T15:00:00",
    "wrtDateTime": "2026-03-31T15:45:00"
  },
  "payment": null,
  "cancellationReasons": [
    {
      "reasonCode": "PATIENT_NOT_AVAILABLE",
      "label": "Patient not available",
      "refundPolicy": {
        "type": "TIME_BASED",
        "refundPercentage": null,
        "absorbPgFee": null
      }
    },
    {
      "reasonCode": "PATIENT_TECHNICAL_ISSUE",
      "label": "Patient technical issue",
      "refundPolicy": {
        "type": "TIME_BASED",
        "refundPercentage": null,
        "absorbPgFee": null
      }
    }
  ]
}
```

### Preview Notes

- `payment` becomes `null` for free appointments.
- `payment` also becomes `null` when `cancellationWindow.allowed = false`.
- `cancellationReasons` is filtered by actor type:
  - staff gets staff-visible reasons
  - patient gets patient-visible reasons

## 3. Cancel Appointment API

### Endpoint

`POST /appointments/{apptId}/cancel`

### Purpose

Cancels a single appointment and returns the updated appointment details.

### Request Body

Request type: `CancelApptReq`

Fields:

| Field | Type | Required | Notes |
|------|------|----------|-------|
| `reasonCode` | `string` | Yes | Cancellation reason code selected by the client |
| `reason` | `string` | Yes | Free-text reason/comment |
| `customRefundAmount` | `decimal` | No | Optional. Used only for staff-driven manual refund scenarios |

### Response Shape

Top-level response type: `ApptDetails`

Important cancellation-related fields:

- `status`
- `derivedStatus`
- `paymentInfo`
- `paymentInfo.refundInfo`
- `cancellationInfo`

### Scenario 1: Patient cancels a confirmed appointment using a standard reason code

Request:

```http
POST /appointments/12045/cancel
Content-Type: application/json
```

Request Body:

```json
{
  "reasonCode": "PATIENT_NOT_AVAILABLE",
  "reason": "Patient requested cancellation",
  "customRefundAmount": null
}
```

Response Body:

```json
{
  "apptId": 12045,
  "status": "CANCELLED",
  "derivedStatus": "CANCELLED",
  "derivedPaymentStatus": "REFUND_PENDING",
  "isExpired": false,
  "consultationMode": "ONLINE",
  "isFreeAppointment": false,
  "paymentInfo": {
    "apptPaymentId": "8501",
    "apptId": "12045",
    "status": "SUCCESS",
    "totalAmount": 500.00,
    "pgFee": 10.00,
    "netAmount": 490.00,
    "isPaymentReceived": true,
    "isPaymentApproved": true,
    "isPaymentReceivedPostCancel": false,
    "pgOrderId": "order_Q1x2y3z4",
    "pgPaymentId": "pay_Q1x2y3z4",
    "lastPgSyncedAt": "2026-03-31T15:40:00",
    "paidAt": "2026-03-31T14:50:00",
    "needsHumanReview": false,
    "humanReviewReason": null,
    "refundInfo": {
      "refundTier": "EARLY",
      "refundPercentage": 100,
      "calculatedRefundAmount": 490.00,
      "refundAmount": 490.00,
      "refundStatus": "CREATED",
      "ineligibleReason": null,
      "refundMode": null,
      "pgRefundId": null,
      "refundedAt": null
    },
    "updatedAt": null
  },
  "cancellationInfo": {
    "reasonCode": "PATIENT_NOT_AVAILABLE",
    "reasonLabel": "Patient not available",
    "cancellationReason": "Patient requested cancellation",
    "canceledAt": "2026-03-31T15:46:00",
    "isSystemInitiated": false,
    "cancelledBy": {
      "type": "PATIENT",
      "actorId": "P100045",
      "name": "Anita Sharma"
    }
  },
  "reason": "Follow-up consultation",
  "symptoms": "Lower abdominal pain",
  "createdAt": "2026-03-30T18:20:00"
}
```

### Scenario 2: Staff cancels using a manual refund amount

Request:

```http
POST /appointments/12047/cancel
Content-Type: application/json
```

Request Body:

```json
{
  "reasonCode": "OTHER",
  "reason": "Special handling approved by admin",
  "customRefundAmount": 250.00
}
```

Response Body:

```json
{
  "apptId": 12047,
  "status": "CANCELLED",
  "derivedStatus": "CANCELLED",
  "derivedPaymentStatus": "REFUND_PENDING",
  "isExpired": false,
  "consultationMode": "OFFLINE",
  "isFreeAppointment": false,
  "paymentInfo": {
    "apptPaymentId": "8502",
    "apptId": "12047",
    "status": "SUCCESS",
    "totalAmount": 500.00,
    "pgFee": 10.00,
    "netAmount": 490.00,
    "isPaymentReceived": true,
    "isPaymentApproved": true,
    "isPaymentReceivedPostCancel": false,
    "pgOrderId": "order_Q5x6y7z8",
    "pgPaymentId": "pay_Q5x6y7z8",
    "lastPgSyncedAt": "2026-03-31T15:35:00",
    "paidAt": "2026-03-31T14:20:00",
    "needsHumanReview": false,
    "humanReviewReason": null,
    "refundInfo": {
      "refundTier": "EARLY",
      "refundPercentage": 100,
      "calculatedRefundAmount": 490.00,
      "refundAmount": 250.00,
      "refundStatus": "CREATED",
      "ineligibleReason": null,
      "refundMode": null,
      "pgRefundId": null,
      "refundedAt": null
    },
    "updatedAt": null
  },
  "cancellationInfo": {
    "reasonCode": "OTHER",
    "reasonLabel": "Other",
    "cancellationReason": "Special handling approved by admin",
    "canceledAt": "2026-03-31T15:47:00",
    "isSystemInitiated": false,
    "cancelledBy": {
      "type": "STAFF",
      "actorId": "54",
      "name": "Dr. Meera Nair"
    }
  },
  "reason": "Doctor consultation",
  "symptoms": "Routine review",
  "createdAt": "2026-03-30T11:15:00"
}
```

### Cancel API Notes

- The success response is the updated `ApptDetails`.
- `cancellationInfo.reasonCode` stores the selected business reason code.
- `cancellationInfo.reasonLabel` is resolved from the cancellation reason master.
- `paymentInfo.refundInfo.calculatedRefundAmount` is the system-calculated reference amount.
- `paymentInfo.refundInfo.refundAmount` is the final persisted refund amount.
- When manual refund override is used, `refundAmount` may differ from `calculatedRefundAmount`.

## 4. Quick Summary

### Preview

- Method: `GET`
- Path: `/appointments/{apptId}/cancellation-preview`
- Request body: none
- Response: `ApptCancellationPreview`

### Cancel

- Method: `POST`
- Path: `/appointments/{apptId}/cancel`
- Request body: `CancelApptReq`
- Response: `ApptDetails`
