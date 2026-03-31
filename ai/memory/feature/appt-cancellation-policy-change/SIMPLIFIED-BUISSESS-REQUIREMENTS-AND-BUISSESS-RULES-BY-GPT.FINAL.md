# Appointment Cancellation - Simplified Business Requirements & Business Rules (FINAL)

> Grounded against the current codebase as of March 30, 2026.
> This document intentionally replaces the complex policy-engine design with a smaller change that fits the existing implementation.

---

## 1. Simplified Objective

The original plan introduces a new refund-policy engine, multiple new preview/read endpoints, structured reason rules, and broad schema changes.

This simplified version does not do that.

Instead:

- Keep the existing single-appointment cancellation flow.
- Keep the existing `GET /appointments/{apptId}/cancellation-preview` endpoint.
- Keep the existing `POST /appointments/{apptId}/cancel` endpoint.
- Add one new optional request field: `customRefundAmount`.
- Allow staff to manually decide the exact final refund amount when needed.

This achieves the core business outcome: staff can issue the refund amount they want, without building reason-specific policy resolution.

---

## 2. Codebase Reality This Simplified Plan Uses

### 2.1 Cancellation Preview

Current `ApptCancellationPreview` already gives the frontend the key payment context:

- cancellation window
- total amount
- PG fee
- net amount
- current system-calculated refund breakdown

That is enough for staff to decide a manual refund amount.

### 2.2 Cancellation Execution

Current `CancelApptApi` already:

- validates cancellable status and cancellation window
- blocks live-meeting cancellation
- updates appointment, slot, payment, and meeting state
- creates `ApptCancellationEntity`
- creates `ApptRefundEntity` when refund is processable
- triggers refund execution after commit

### 2.3 Payment Execution

Current refund execution already uses:

- `ApptRefundEntity.finalRefundAmount` as the actual amount sent to PG

This is the key reason the simplified approach works well.

### 2.4 Appointment Details / History

Current `ApptDetails` response already exposes refund outcome through:

- `paymentInfo.refundInfo`

Important clarification:

- current `cancellationInfo` contains cancellation metadata only
- current refund details are under `paymentInfo.refundInfo`

Because `ApptRefundInfo` already has both `calculatedRefundAmount` and `refundAmount`, the existing response shape can continue to work without a redesign.

---

## 3. In Scope

- Add optional `customRefundAmount` to the single-appointment cancel request.
- Allow staff to override the final refund amount manually.
- Continue calculating the current legacy refund result in the background for reference.
- Persist the final chosen refund amount using the existing refund entities/fields.
- Continue returning the existing `ApptDetails` response shape after cancellation.

---

## 4. Out of Scope

- No JSON-based refund policy engine.
- No `ApptRefundPolicyConfig` execution work in this phase.
- No 5-endpoint cancellation redesign.
- No cancellation reason catalog endpoint.
- No reason-policy master tables.
- No structured reason-code migration.
- No multi-appointment custom refund support.
- No redesign of post-cancel payment acceptance.
- No schema-heavy history redesign.

---

## 5. Actor Rules

| Actor | Current behavior | Simplified behavior |
|------|------------------|---------------------|
| SYSTEM | Auto-cancel tentative expired appointments | Unchanged. Cannot use `customRefundAmount`. |
| PATIENT | Uses current preview + cancel flow | Unchanged. Cannot use `customRefundAmount`. |
| STAFF | Uses current preview + cancel flow | May optionally send `customRefundAmount` on single appointment cancel. |

---

## 6. Cancel API Rules

### 6.1 Request Contract

The existing request keeps its current `reason` field.

Add:

- `customRefundAmount` - optional decimal amount

Simplified request shape:

```json
{
  "reason": "Doctor unavailable today",
  "customRefundAmount": 250.00
}
```

### 6.2 Who Can Send It

- STAFF: allowed
- PATIENT: forbidden
- SYSTEM: forbidden

### 6.3 When It Applies

`customRefundAmount` is only meaningful when:

- appointment is not free
- payment entity exists
- payment was actually received

If those conditions are not met, custom refund input must be rejected as bad request.

---

## 7. Manual Refund Rules

### 7.1 Core Rule

When staff sends `customRefundAmount`, the backend treats it as the final refund amount that should be executed, instead of the legacy auto-calculated final amount.

### 7.2 Validation Rules

- `customRefundAmount >= 0`
- `customRefundAmount <= totalAmount`
- use the same currency precision as existing payment amounts

### 7.3 Threshold Rule

The current minimum refundable threshold remains in force.

If:

- `customRefundAmount` is positive but below the configured minimum refund threshold

Then:

- appointment cancellation still succeeds
- refund is marked ineligible
- no `ApptRefundEntity` is created
- no PG refund is executed

### 7.4 Zero-Amount Rule

If:

- `customRefundAmount == 0`

Then:

- cancellation still succeeds
- no refund row is created
- no PG refund is executed

### 7.5 PG Fee Handling

There is no separate `absorbPgFee` input in this simplified design.

Reason:

- staff is entering the exact final refund amount directly
- the chosen number already includes the staff decision about PG fee treatment

Examples:

- enter `totalAmount` if clinic wants to effectively absorb PG fee
- enter `netAmount` if clinic wants to effectively deduct PG fee
- enter any partial amount if clinic wants a discretionary partial refund

---

## 8. Legacy Calculation Still Stays

The current refund calculation should still run even when `customRefundAmount` is provided.

Why:

- it preserves current system behavior as the default path
- it keeps existing calculated values available for reference/audit
- it avoids broader DTO/schema changes

Simplified rule:

- `calculatedRefundAmount` remains the system-calculated reference amount
- `refundAmount` becomes the actual final amount that will be refunded

This means:

- when no manual override is used, both remain aligned with current behavior
- when manual override is used, the response/history can naturally show "system suggestion vs actual final refund"

---

## 9. Preview Rules

The existing preview endpoint remains unchanged.

Frontend usage in the simplified design:

- use `cancellationWindow` to know whether cancel is allowed
- use `payment.totalAmount`, `payment.pgFee`, and `payment.netAmount` as manual refund reference values
- use current `payment.refundCalculation` as the default system suggestion

No new preview endpoints are required in this phase.

---

## 10. Appointment Details / History Rules

No response redesign is required for phase 1.

Current behavior to preserve:

- cancellation metadata stays under `cancellationInfo`
- refund outcome stays under `paymentInfo.refundInfo`

For manual refund overrides:

- `paymentInfo.refundInfo.refundAmount` must show the final manual refund amount
- `paymentInfo.refundInfo.calculatedRefundAmount` may continue to show the default system-calculated amount

This keeps the current DTO shape intact and still exposes the most important business outcome: the actual refunded amount.

---

## 11. Multi-Cancel Rules

Multi-cancel stays unchanged in this phase.

Reason:

- one manual refund amount does not cleanly map to a list of appointments
- supporting it would add extra design and validation complexity

So:

- `cancel-multiple-appoinments` keeps current behavior
- no `customRefundAmount` support for multi-cancel in this phase

---

## 12. Accept Payment / Post-Cancel Payment Rules

`AcceptPaymentApi` and `PostCancelPaymentAcceptService` remain unchanged for this simplified phase.

Reason:

- `customRefundAmount` only matters when payment is already received at cancel time
- post-cancel payment receipt is a different business case already handled by existing code

The current post-cancel full-refund behavior remains as-is.

---

## 13. Practical Limitations Accepted In This Simplified Design

- Reason-specific refund policy enforcement is manual, not automatic.
- Staff must decide the correct amount themselves.
- The system does not persist a dedicated "manual override flag" in this phase.
- The system does not store a new structured policy/history model in this phase.

These are accepted tradeoffs for reducing implementation size and risk.

---

## 14. Final Simplified Decision

Ship the feature as:

- existing preview endpoint
- existing cancel endpoint
- one new optional `customRefundAmount` on single appointment cancel
- staff-only manual refund override
- no policy-engine rollout
- no new endpoint set
- no schema migration required for phase 1

This is the smallest change that still delivers the business need.
