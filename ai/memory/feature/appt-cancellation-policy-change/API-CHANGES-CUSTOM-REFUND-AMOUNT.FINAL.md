# Appointment Cancellation API Changes - `customRefundAmount` (FINAL)

> Documents the API changes actually implemented in the current codebase.
> Grounded against the code as of March 30, 2026.

---

## 1. Summary

The API change is intentionally small.

Only the single-appointment cancel flow was extended:

- `POST /appointments/{apptId}/cancel` now accepts an optional `customRefundAmount`

Everything else stays structurally the same:

- `GET /appointments/{apptId}/cancellation-preview` is unchanged
- `GET /appointments/{apptId}` response shape is unchanged
- multi-cancel API is unchanged
- post-cancel payment-accept flow is unchanged

---

## 2. Affected Endpoints

### 2.1 Changed

#### `POST /appointments/{apptId}/cancel`

Added request field:

- `customRefundAmount` - optional decimal

### 2.2 Unchanged

#### `GET /appointments/{apptId}/cancellation-preview`

No contract change.

It still returns:

- cancellation window
- payment amounts
- default refund calculation

Frontend can use it as reference before sending a manual refund amount.

#### `GET /appointments/{apptId}`

No DTO shape change.

Refund data remains under:

- `paymentInfo.refundInfo`

#### `POST /appointments/{apptIdList}/cancel-multiple-appoinments`

No contract change.

`customRefundAmount` is **not supported** for multi-cancel.

---

## 3. Updated Request Contract

### Endpoint

`POST /appointments/{apptId}/cancel`

### Request Body

```json
{
  "reason": "Doctor unavailable today",
  "customRefundAmount": 250.00
}
```

### Fields

| Field | Type | Required | Notes |
|------|------|----------|-------|
| `reason` | `string` | Yes | Existing field. No change. |
| `customRefundAmount` | `decimal` | No | New field. Staff-only. |

---

## 4. Data Change Map

This change does not add many new fields. Instead, it changes the meaning and values of a few existing refund fields when `customRefundAmount` is used.

### 4.1 Request Data

| Layer | Field | Change |
|------|------|--------|
| Request DTO | `CancelApptReq.customRefundAmount` | New optional field |

### 4.2 Persisted Data

| Layer | Field | Behavior when `customRefundAmount` is present |
|------|------|-----------------------------------------------|
| `ApptCancellationEntity` | `calculatedRefundAmount` | Keeps legacy system-calculated amount |
| `ApptCancellationEntity` | `refundAmount` | Stores actual final manual refund amount, or `0` if ineligible |
| `ApptCancellationEntity` | `refundStatus` | Becomes `CREATED` or `INELIGIBLE` based on final manual amount |
| `ApptCancellationEntity` | `ineligibleReason` | Set to `BELOW_MIN_AMOUNT` when final manual amount is non-processable |
| `ApptRefundEntity` | `calculatedRefundAmount` | Keeps legacy system-calculated amount |
| `ApptRefundEntity` | `finalRefundAmount` | Stores actual amount that will be sent to PG |
| `ApptRefundEntity` | `amountEditedReason` | Set to a fixed note when manual override is used |
| `ApptPaymentEntity` | `refundedAmount` | Stores actual final refunded amount, or `0` if no processable refund |

### 4.3 Response Data

| Response Path | Behavior when `customRefundAmount` is present |
|--------------|-----------------------------------------------|
| `paymentInfo.refundInfo.calculatedRefundAmount` | Continues to show the default system-calculated amount |
| `paymentInfo.refundInfo.refundAmount` | Shows the actual final manual refund amount |

### 4.4 Before / After Example

Assume:

- `totalAmount = 500.00`
- system-calculated refund = `490.00`
- staff sends `customRefundAmount = 250.00`

Then the effective data becomes:

| Field | Value |
|------|-------|
| `ApptCancellationEntity.calculatedRefundAmount` | `490.00` |
| `ApptCancellationEntity.refundAmount` | `250.00` |
| `ApptRefundEntity.calculatedRefundAmount` | `490.00` |
| `ApptRefundEntity.finalRefundAmount` | `250.00` |
| `ApptPaymentEntity.refundedAmount` | `250.00` |
| `paymentInfo.refundInfo.calculatedRefundAmount` | `490.00` |
| `paymentInfo.refundInfo.refundAmount` | `250.00` |

---

## 5. Validation Rules

### 4.1 Actor Rules

`customRefundAmount` is allowed only for:

- STAFF actor

It is rejected for:

- PATIENT actor
- SYSTEM / auto-cancel flow

### 4.2 Payment Rules

`customRefundAmount` is valid only when:

- appointment is not free
- payment entity exists
- payment has been received

It is rejected when:

- appointment is free
- payment has not been received

### 4.3 Amount Rules

`customRefundAmount` must satisfy:

- `>= 0`
- `<= totalAmount`
- same 2-decimal money precision used by existing payment/refund amounts

### 4.4 Error Behavior

Invalid custom refund input returns `400 Bad Request`.

Examples:

- patient sends `customRefundAmount`
- amount is negative
- amount exceeds `totalAmount`
- payment not received
- free appointment

---

## 6. Refund Behavior

### 5.1 No Custom Amount Provided

Behavior is unchanged.

The system uses the existing refund calculation path:

- calculate legacy refund
- persist refund
- execute refund asynchronously if processable

### 5.2 Custom Amount Provided

The system still computes the legacy refund internally for reference, but the final refund amount is overridden by `customRefundAmount`.

Simplified behavior:

- `calculatedRefundAmount` continues to represent the default system-calculated amount
- `refundAmount` becomes the actual final refund amount
- `ApptRefundEntity.finalRefundAmount` becomes the actual amount sent to PG

### 5.3 Threshold Behavior

If `customRefundAmount` is:

- `> 0` but below the minimum refund threshold
- or `0`

Then:

- cancellation still succeeds
- refund is marked non-processable/ineligible
- no refund row is created for PG execution
- final persisted refund amount becomes `0`

---

## 7. Response Impact

### 6.1 Cancel API Response

`POST /appointments/{apptId}/cancel` still returns:

- `ApptDetails`

No response DTO shape change was introduced.

### 6.2 Appointment Details Semantics

Refund info remains under:

- `paymentInfo.refundInfo`

Important semantic change:

- `calculatedRefundAmount` may now differ from `refundAmount`

Interpretation:

- `calculatedRefundAmount` = default system suggestion
- `refundAmount` = actual final refunded amount

This is how manual override is represented in the current shortcut implementation.

### 6.3 No Explicit Manual-Override Flag

There is currently no dedicated response field such as:

- `isManualRefundOverride`

So clients must infer manual override from the values, typically when:

- `refundAmount != calculatedRefundAmount`

---

## 8. Compatibility Notes

### 7.1 Backward Compatibility

This change is backward compatible for existing cancel clients because:

- `customRefundAmount` is optional
- old request bodies still work unchanged

### 7.2 Frontend Compatibility

Frontend should be updated to:

1. call existing cancellation preview
2. display current default refund numbers
3. optionally allow staff to enter `customRefundAmount`
4. submit that field only for staff single-cancel flow

### 7.3 Consumer Caution

Consumers that previously assumed:

- `calculatedRefundAmount == refundAmount`

should no longer rely on that always being true.

---

## 9. Example Scenarios

### 8.1 Existing Behavior, No Override

Request:

```json
{
  "reason": "Patient requested cancellation"
}
```

Behavior:

- current refund logic runs
- `calculatedRefundAmount` and `refundAmount` remain aligned as before

### 8.2 Staff Manual Override

Request:

```json
{
  "reason": "Doctor unavailable today",
  "customRefundAmount": 250.00
}
```

Behavior:

- default refund is still calculated internally
- final refunded amount becomes `250.00`
- response/history may show different values for `calculatedRefundAmount` and `refundAmount`

### 8.3 Invalid Patient Override

Request:

```json
{
  "reason": "Patient requested cancellation",
  "customRefundAmount": 100.00
}
```

Behavior:

- `400 Bad Request`

### 8.4 Invalid Amount Above Total

If:

- `totalAmount = 500.00`
- `customRefundAmount = 600.00`

Behavior:

- `400 Bad Request`

---

## 10. Non-Changes

The following were intentionally not changed in this implementation:

- cancellation preview contract
- appointment details DTO shape
- multi-cancel contract
- post-cancel payment accept contract
- refund policy engine design

---

## 11. Final API Change Statement

The implemented API change is:

- add optional `customRefundAmount` to `POST /appointments/{apptId}/cancel`

This enables staff-only manual refund override while preserving the existing endpoint structure and existing appointment details response model.
