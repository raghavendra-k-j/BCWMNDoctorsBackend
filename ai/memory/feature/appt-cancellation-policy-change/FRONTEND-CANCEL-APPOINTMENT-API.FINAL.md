# Appointment Cancellation - Frontend API Guide (FINAL)

> This document is for frontend implementation only.
> It explains the backend behavior in UI terms.

---

## 1. Final Frontend Goal

Frontend should implement a cancellation modal using:

- `GET /appointments/{apptId}/cancellation-preview`
- `POST /appointments/{apptId}/cancel`

The modal should:

- check whether cancellation is allowed
- show refund/payment context
- apply different UI behavior for patient vs staff
- submit the correct `reasonCode`, `reason`, and optional `customRefundAmount`

---

## 2. Business Rule Summary

### 2.1 Patient

Patient does not need to choose a cancellation reason.

Frontend rule:

- auto-select `PATIENT_NOT_AVAILABLE`
- do not show the reason selector to patient

Patient cancel request should always use:

- `reasonCode = PATIENT_NOT_AVAILABLE`

### 2.2 Staff

Staff can choose from the staff-visible cancellation reasons.

Frontend rule:

- default selected reason = `PATIENT_NOT_AVAILABLE`
- show reason selector to staff
- allow changing to any staff-visible reason returned by preview

### 2.3 UI Mode Rule

Once a reason is selected, frontend should decide UI mode from `refundPolicy.type`.

- `TIME_BASED` -> show time-based refund UI
- `FIXED_PERCENTAGE` -> show amount UI, but amount is read-only
- `CUSTOM_FIXED_AMOUNT` -> show amount UI, and amount is editable

---

## 3. Basic Flow

### 3.1 Patient Flow

Open cancel modal  
-> call cancellation preview  
-> read `cancellationWindow` and payment/refund info  
-> auto-select `PATIENT_NOT_AVAILABLE`  
-> show time-based UI  
-> collect free-text reason/comment  
-> submit cancel request

### 3.2 Staff Flow

Open cancel modal  
-> call cancellation preview  
-> read `cancellationWindow`, payment info, and `cancellationReasons`  
-> default selected reason = `PATIENT_NOT_AVAILABLE`  
-> if staff changes reason, switch UI based on `refundPolicy.type`  
-> collect free-text reason/comment  
-> if custom mode, collect `customRefundAmount`  
-> submit cancel request

---

## 4. Preview API

### 4.1 Endpoint

`GET /appointments/{apptId}/cancellation-preview`

### 4.2 What Frontend Receives

Important fields:

- `apptId`
- `apptStatus`
- `apptStartsAt`
- `isFreeAppointment`
- `cancellationWindow`
- `payment`
- `cancellationReasons`

### 4.3 `cancellationWindow`

Important fields:

- `allowed`
- `leadTimeMinutes`
- `deadline`
- `wrtDateTime`

Frontend usage:

- if `allowed = false`, disable final cancel action
- show the reason why cancel is unavailable using deadline / window info

### 4.4 `payment`

Important fields:

- `totalAmount`
- `pgFee`
- `netAmount`
- `refundCalculation`

Frontend usage:

- use `totalAmount`, `pgFee`, and `netAmount` to show payment context
- use `refundCalculation` for the default time-based refund display

### 4.5 `cancellationReasons`

Each item contains:

- `reasonCode`
- `label`
- `refundPolicy`

Example shape:

```json
{
  "reasonCode": "DOCTOR_NOT_AVAILABLE",
  "label": "Doctor not available",
  "refundPolicy": {
    "type": "FIXED_PERCENTAGE",
    "refundPercentage": 100,
    "absorbPgFee": true
  }
}
```

Frontend usage:

- patient: ignore reason list for selection, always use `PATIENT_NOT_AVAILABLE`
- staff: build dropdown/radio options from this list

---

## 5. Reason Codes Used By Frontend

| Code | Label | Frontend Usage |
|------|------|----------------|
| `PATIENT_NOT_AVAILABLE` | Patient not available | patient default, staff default |
| `DOCTOR_NOT_AVAILABLE` | Doctor not available | staff selectable |
| `PATIENT_NO_SHOW` | Patient no-show | staff selectable |
| `DOCTOR_NO_SHOW` | Doctor no-show | staff selectable |
| `MUTUAL_NO_SHOW` | Mutual no-show | staff selectable |
| `DOCTOR_TECHNICAL_ISSUE` | Doctor technical issue | staff selectable |
| `PATIENT_TECHNICAL_ISSUE` | Patient technical issue | staff selectable |
| `APPLICATION_ISSUE` | Application issue | staff selectable |
| `OTHER` | Other | staff selectable |
| `UNPAID_AUTO_CANCEL` | Unpaid auto-cancel | system only, frontend should ignore |

---

## 6. How Frontend Should Switch UI

### 6.1 `TIME_BASED`

Use this for:

- patient default flow
- staff default flow

Frontend behavior:

- show existing refund preview block
- show refund values from `payment.refundCalculation`
- do not show editable refund amount input

### 6.2 `FIXED_PERCENTAGE`

Frontend behavior:

- show refund amount block
- amount should not be editable
- compute display amount from:
  - `payment.totalAmount` if `absorbPgFee = true`
  - `payment.netAmount` if `absorbPgFee = false`
  - then apply `refundPercentage`

Suggested display:

- policy percentage
- PG fee handling
- final refund amount

### 6.3 `CUSTOM_FIXED_AMOUNT`

Frontend behavior:

- show refund amount block
- make amount editable
- allow full manual entry by staff

Validation to apply in frontend:

- amount must be `>= 0`
- amount must be `<= totalAmount`
- keep 2 decimal money format

Important:

- patient should never use this mode

---

## 7. Cancel API

### 7.1 Endpoint

`POST /appointments/{apptId}/cancel`

### 7.2 Request Body

```json
{
  "reasonCode": "PATIENT_NOT_AVAILABLE",
  "reason": "Patient requested cancellation",
  "customRefundAmount": null
}
```

### 7.3 Field Meaning

- `reasonCode` = selected business reason
- `reason` = free-text comment
- `customRefundAmount` = only for staff + `CUSTOM_FIXED_AMOUNT`

### 7.4 Frontend Submission Rules

#### Patient

Always submit:

```json
{
  "reasonCode": "PATIENT_NOT_AVAILABLE",
  "reason": "some user-entered comment",
  "customRefundAmount": null
}
```

#### Staff + `TIME_BASED`

Submit:

```json
{
  "reasonCode": "PATIENT_NOT_AVAILABLE",
  "reason": "some user-entered comment",
  "customRefundAmount": null
}
```

#### Staff + `FIXED_PERCENTAGE`

Submit:

```json
{
  "reasonCode": "DOCTOR_NOT_AVAILABLE",
  "reason": "some user-entered comment",
  "customRefundAmount": null
}
```

#### Staff + `CUSTOM_FIXED_AMOUNT`

Submit:

```json
{
  "reasonCode": "OTHER",
  "reason": "special handling approved",
  "customRefundAmount": 250.00
}
```

---

## 8. What Frontend Receives After Successful Cancel

Cancel API returns appointment details.

Important fields for frontend:

- `cancellationInfo.reasonCode`
- `cancellationInfo.reasonLabel`
- `cancellationInfo.cancellationReason`
- `paymentInfo.refundInfo.calculatedRefundAmount`
- `paymentInfo.refundInfo.refundAmount`
- `paymentInfo.refundInfo.refundStatus`
- `paymentInfo.refundInfo.ineligibleReason`

Frontend meaning:

- `calculatedRefundAmount` = default system-calculated reference amount
- `refundAmount` = actual final refund amount

This is especially important for staff:

- time-based reason -> both usually align with normal logic
- fixed-percentage reason -> `refundAmount` may differ from time-based default
- custom amount reason -> `refundAmount` is the staff-entered final amount

---

## 9. Recommended Frontend Modal Behavior

### 9.1 Patient Modal

Show:

- cancellation allowed / not allowed state
- deadline info
- refund preview
- comment field
- confirm button

Hide:

- reason selector
- editable refund amount

### 9.2 Staff Modal

Show:

- cancellation allowed / not allowed state
- deadline info
- reason selector
- comment field
- refund section that changes based on selected reason
- confirm button

Refund section behavior:

- `TIME_BASED` -> show preview refund calculation
- `FIXED_PERCENTAGE` -> show computed fixed amount, read-only
- `CUSTOM_FIXED_AMOUNT` -> show editable amount input

---

## 10. Frontend Default Rules

### 10.1 Patient Default

- selected reason = `PATIENT_NOT_AVAILABLE`
- UI mode = `TIME_BASED`

### 10.2 Staff Default

- selected reason = `PATIENT_NOT_AVAILABLE`
- UI mode = `TIME_BASED`

When staff changes reason:

- if selected policy = `FIXED_PERCENTAGE`, switch to read-only amount UI
- if selected policy = `CUSTOM_FIXED_AMOUNT`, switch to editable amount UI

---

## 11. Minimal Frontend Decision Logic

Pseudo flow:

```text
Open modal
-> fetch cancellation preview
-> if patient: select PATIENT_NOT_AVAILABLE
-> if staff: default PATIENT_NOT_AVAILABLE, allow change
-> read selected reason's refundPolicy.type
-> TIME_BASED => show preview refund block
-> FIXED_PERCENTAGE => show read-only amount block
-> CUSTOM_FIXED_AMOUNT => show editable amount block
-> submit POST /cancel
-> refresh appointment details from response
```

---

## 12. Final Frontend Takeaway

Frontend does not need to implement refund logic as a complex policy engine.

Frontend only needs to:

- call preview
- choose default reason correctly
- switch UI based on `refundPolicy.type`
- submit the correct cancel payload
- show final cancellation/refund result from returned appointment details
