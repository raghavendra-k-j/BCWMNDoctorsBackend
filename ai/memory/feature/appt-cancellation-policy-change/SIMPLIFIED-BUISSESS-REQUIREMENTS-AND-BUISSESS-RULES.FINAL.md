# Simplified Appointment Cancellation — Requirements & Business Rules (FINAL)

> **Rationale:** The original requirements (REQUIREMENTS-AND-BUISSESS-RULES.FINAL.md) called for 5 new endpoints, a JSON-based reason-specific `ApptRefundPolicyConfig` system, TIME_BASED/FIXED_PERCENTAGE/CUSTOM_AMOUNT policy types, and heavy schema changes. This simplified approach achieves the same business outcomes with **minimal code changes** by adding a single `customRefundAmount` property to the existing cancel flow. Staff manually enters the refund amount — no automated policy engine needed.

---

## 1. Scope

### In Scope
- Add `customRefundAmount` (optional `BigDecimal`) to the **existing** `POST /appointments/{apptId}/cancel` request.
- Allow **staff** to override the system-calculated refund amount with a custom value.
- Update `CancelApptReq`, `CancelApptApi`, `ApptCancellationEntity`, `ApptRefundEntity`, and related DTOs to support the custom refund amount.
- Update `ApptCancellationPreview` / `CancellationPaymentPreview` to expose the `maxRefundableAmount` so the frontend knows the upper bound.

### Out of Scope (Deferred / Not Needed)
- No new endpoints (no eligibility, reasons, policy-catalog, or refund-preview endpoints).
- No `ApptRefundPolicyConfig` JSON-based policy system.
- No `CancellationReasonCode` enum or reason-specific refund rules.
- No `TIME_BASED` / `FIXED_PERCENTAGE` / `CUSTOM_AMOUNT` policy types.
- No `appointment_refund_policy` table or immutability tracking.
- No removal of `RefundTier` enum — it stays as-is in the existing system.
- No schema migration for new policy columns.
- Multi-appointment cancel endpoints remain unchanged.

---

## 2. Actors (Unchanged from Current System)

| Actor    | `isSystemInitiated` | `actorType`  | `actorId`              |
|----------|---------------------|--------------|------------------------|
| SYSTEM   | `true`              | `null`       | `null`                 |
| PATIENT  | `false`             | `PATIENT`    | `currentActor.getId()` |
| STAFF    | `false`             | `STAFF`      | `currentActor.getId()` |

---

## 3. What Changes — The `customRefundAmount` Feature

### 3.1 Core Idea

Currently, `CancelApptApi.cancel()` always uses `ApptCancellationHelper.calculateRefund()` to compute the refund. The refund is calculated based on the EARLY/LATE tier and configured percentages. **Staff has no way to specify a different refund amount.**

With this change:
- The cancel request accepts an **optional** `customRefundAmount` field.
- **Only staff** can provide `customRefundAmount`.
- When provided, the system **skips the automatic EARLY/LATE calculation** and uses the custom amount directly.
- The system still validates that the custom amount is within bounds (`>= 0` and `<= maxRefundableAmount`).
- The system still applies the minimum refund threshold check.

### 3.2 Per-Actor Rules for `customRefundAmount`

| Actor   | `customRefundAmount` on Request | Rule                                                                                    |
|---------|---------------------------------|-----------------------------------------------------------------------------------------|
| SYSTEM  | N/A (internal call)             | Never uses custom amount. Always auto-calculated (results in no refund for auto-cancel).|
| PATIENT | Must be `null` / absent         | If provided -> `400 Bad Request`. Patients cannot override refund amounts.               |
| STAFF   | Optional                        | If `null` -> use auto-calculated refund (current behavior). If provided -> use custom amount. |

### 3.3 Validation Rules for `customRefundAmount` (When Provided by Staff)

| # | Validation                                       | Error                                                        |
|---|--------------------------------------------------|--------------------------------------------------------------|
| 1 | `customRefundAmount >= 0`                        | `400`: "Custom refund amount cannot be negative"             |
| 2 | `customRefundAmount <= maxRefundableAmount`       | `400`: "Custom refund amount cannot exceed payment amount"   |
| 3 | Payment must have been received (`isPaymentReceived == true`) | `400`: "Cannot specify refund amount when payment not received" |
| 4 | Appointment must not be free                     | `400`: "Cannot specify refund amount for free appointments"  |

Where `maxRefundableAmount = payment.totalAmount` (staff is allowed to specify refund up to the full total amount paid by the patient, including PG fee — the clinic absorbs the fee in this case).

### 3.4 Threshold Check Still Applies

Even with a custom amount, the minimum refund processing threshold applies:
- If `0 < customRefundAmount < minRefundProcessingThreshold` -> refund is **INELIGIBLE** (`BELOW_MIN_AMOUNT`), `finalRefundAmount = 0`.
- If `customRefundAmount == 0` -> no refund entity created, `refundStatus = null`, `refundAmount = 0`.
- If `customRefundAmount >= minRefundProcessingThreshold` -> refund entity created, processed normally.

### 3.5 Refund Tier for Custom Amounts

When `customRefundAmount` is provided:
- `refundTier` = `null` (not applicable — staff overrode the tier system)
- `refundPercentage` = `null` (not percentage-based)
- `calculatedRefundAmount` = the custom amount provided
- `refundAmount` = the custom amount (or 0 if below threshold)

---

## 4. Cancellation Eligibility (Unchanged)

The existing eligibility rules remain exactly as they are:

1. **Status check:** Appointment must be `TENTATIVE` or `CONFIRMED`.
2. **Lead time check (PATIENT/STAFF):** Based on `appointments.patient-cancel-min-lead-time-minutes` / `appointments.staff-cancel-min-lead-time-minutes`.
3. **Meeting-live block:** Based on `shouldBlockModifyForLiveMeeting()`.
4. **SYSTEM** skips lead-time and meeting-live checks.

---

## 5. Cancellation Preview Endpoint (Enhanced)

### Existing: `GET /appointments/{apptId}/cancellation-preview`

No new endpoints. The existing preview is enhanced to include:
- **New field:** `payment.maxRefundableAmount` (`BigDecimal`) — equals `payment.totalAmount` when payment is received. This tells the frontend the upper bound for the custom refund input field.

Everything else in the preview remains unchanged.

---

## 6. Cancel Endpoint (Enhanced)

### Existing: `POST /appointments/{apptId}/cancel`

#### Updated Request Body: `CancelApptReq`

| Field               | Type         | Current   | New        | Description                                         |
|---------------------|-------------|-----------|------------|-----------------------------------------------------|
| `apptId`            | `Long`      | Exists    | Unchanged  | Set from path param                                |
| `reason`            | `String`    | Exists    | Unchanged  | Cancellation reason text (max 500 chars, required)  |
| `customRefundAmount`| `BigDecimal`| **NEW**   | **NEW**    | Optional. Staff-only. Custom refund override.       |

#### Updated Cancel Flow

The existing `CancelApptApi.cancel()` method signature changes to accept an optional `customRefundAmount`:

`cancel(apptId, reason, customRefundAmount, isSystemInitiated, actorType, actorId, errorTitle)`

**Decision logic inside `createCancellationEntity`:**

If customRefundAmount is not null:
    // Staff custom override
    validate(customRefundAmount >= 0)
    validate(customRefundAmount <= payment.totalAmount)
    use customRefundAmount as the refundAmount
    set refundTier = null
    set refundPercentage = null
    apply threshold check
Else:
    // Original auto-calculated flow (unchanged)
    refundCalc = cancellationHelper.calculateRefund(...)
    use refundCalc results

#### Response: `ApptDetails` (Unchanged Structure)

Same as current. The `cancellationInfo` and `paymentInfo.refundInfo` fields already contain all the data needed.

---

## 7. Cancel Execution Flow (Minimal Changes)

The existing execution flow in `CancelApptApi.cancel()` stays the same with one branching point:

`
 1. Lock appointment row                              — UNCHANGED
 2. Fetch entities                                    — UNCHANGED
 3. Validate method arguments                         — UPDATED (validate customRefundAmount rules)
 4. Validate cancellation allowed (status, window)    — UNCHANGED
 5. Check meeting-live block                          — UNCHANGED
 6. Update appointment status to CANCELLED            — UNCHANGED
 7. Release slot                                      — UNCHANGED
 8. Update payment status                             — UNCHANGED
 9. Create cancellation entity (refund logic)         — UPDATED (branching: custom vs auto)
10. Clear meeting sessions                            — UNCHANGED
11. Return ApptDetails                                — UNCHANGED
`

Step 9 branching:
- **If `customRefundAmount != null` AND `isPaymentReceived`:** Use the custom amount directly. Skip `ApptCancellationHelper.calculateRefund()`. Set `refundTier=null`, `refundPercentage=null`.
- **If `customRefundAmount == null`:** Use existing `ApptCancellationHelper.calculateRefund()` for auto EARLY/LATE tier calculation (current behavior, completely unchanged).

---

## 8. Post-Cancel Payment Accept (Unchanged)

`PostCancelPaymentAcceptService` continues to create 100% full refunds when payment arrives after cancellation. No changes needed.

---

## 9. Persistence Changes

### 9.1 `appointment_cancellation` Table — No Schema Change Needed

The existing columns already support this:
- `refund_tier` -> set to `null` when custom amount used (column is nullable)
- `refund_percentage` -> set to `null` when custom amount used (column is nullable)
- `calculated_refund_amount` -> stores the custom amount provided
- `refund_amount` -> stores the final amount (custom amount or 0 if below threshold)

### 9.2 `appointment_refund` Table — No Schema Change Needed

Same as above:
- `refund_tier` -> `null` for custom refunds
- `refund_percentage` -> `null` for custom refunds
- `calculated_refund_amount` -> custom amount
- `final_refund_amount` -> custom amount (or 0 if below threshold)

### 9.3 No New Tables, No Migration Scripts

Zero schema changes required.

---

## 10. DTO Changes

### 10.1 `CancelApptReq` — Add Field
- **Add:** `customRefundAmount: BigDecimal` (optional, nullable)

### 10.2 `CancellationPaymentPreview` — Add Field
- **Add:** `maxRefundableAmount: BigDecimal` (equals `totalAmount` when payment received, null otherwise)

### 10.3 `ApptCancellationInfo` — No Changes
### 10.4 `ApptRefundInfo` — No Changes
### 10.5 `ApptPaymentInfo` — No Changes
### 10.6 `ApptDetails` — No Changes

---

## 11. Edge Cases

| ID   | Scenario                                        | Resolution                                                                               |
|------|-------------------------------------------------|------------------------------------------------------------------------------------------|
| EC-1 | Patient sends `customRefundAmount`              | `400 Bad Request` — only staff can provide custom refund amount                          |
| EC-2 | Staff sends negative `customRefundAmount`       | `400 Bad Request` — "Custom refund amount cannot be negative"                            |
| EC-3 | Staff sends `customRefundAmount > totalAmount`  | `400 Bad Request` — "Custom refund amount cannot exceed payment amount"                  |
| EC-4 | Staff sends `customRefundAmount` for free appt  | `400 Bad Request` — "Cannot specify refund amount for free appointments"                 |
| EC-5 | Staff sends `customRefundAmount` when not paid  | `400 Bad Request` — "Cannot specify refund amount when payment not received"             |
| EC-6 | Staff sends `customRefundAmount = 0`            | Valid. No refund created. `refundAmount = 0`, no `ApptRefundEntity`.                     |
| EC-7 | Custom amount below min threshold               | `refundStatus = INELIGIBLE`, `ineligibleReason = BELOW_MIN_AMOUNT`, `finalRefundAmount = 0` |
| EC-8 | Staff sends `customRefundAmount = null`          | Falls through to existing auto-calculation (EARLY/LATE tier). Current behavior preserved.|
| EC-9 | System auto-cancel with custom amount            | Impossible — system calls never have custom amounts. UNPAID appointments = no refund.    |
| EC-10| Custom refund + post-cancel payment              | N/A — these are mutually exclusive scenarios. Custom is for already-paid appointments.   |

---

## 12. Summary of Changes vs. Original Plan

| Original Plan                                    | Simplified Approach                               |
|--------------------------------------------------|---------------------------------------------------|
| 5 new endpoints                                  | 0 new endpoints (enhance existing 2)              |
| `ApptRefundPolicyConfig` JSON policy system      | Not needed — staff enters amount manually          |
| `CancellationReasonCode` enum with 10 codes      | Not needed — existing `reason` string is sufficient|
| `TIME_BASED`, `FIXED_PERCENTAGE`, `CUSTOM_AMOUNT`| Not needed — only auto (EARLY/LATE) + custom override |
| `appointment_refund_policy` table                | Not needed                                         |
| Remove `RefundTier` enum                         | Keep it — works fine for auto-calculated refunds   |
| 10+ new columns on cancellation/refund tables    | 0 new columns                                      |
| 3+ migration scripts                             | 0 migration scripts                                |
