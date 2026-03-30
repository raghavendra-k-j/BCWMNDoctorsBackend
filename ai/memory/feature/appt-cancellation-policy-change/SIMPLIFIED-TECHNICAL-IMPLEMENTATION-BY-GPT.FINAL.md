# Appointment Cancellation - Simplified Technical Implementation (FINAL)

> Grounded against the current codebase as of March 30, 2026.
> This plan follows the simplified business decision: add staff-only `customRefundAmount` support to the existing single cancel flow and avoid the new policy-engine design.

---

## 1. Technical Strategy

Use the code that already exists.

Do not introduce:

- new cancellation read endpoints
- refund policy resolution services
- reason catalog services
- policy JSON parsing
- new refund-policy tables
- large DTO/entity redesign

Instead:

- extend the existing cancel request
- pass the optional custom amount through the current service stack
- keep the current refund calculation as the reference/default amount
- override only the final refund amount when staff supplies a manual number

---

## 2. Codebase Findings That Make This Feasible

### 2.1 `AppointmentsController.java`

The controller already exposes the two single-appointment endpoints we need:

- `GET /appointments/{apptId}/cancellation-preview`
- `POST /appointments/{apptId}/cancel`

Because the cancel endpoint already accepts `CancelApptReq`, adding a new field to that DTO is enough. No controller method redesign is required.

### 2.2 `CancelApptApi.java`

This is already the transaction boundary and the main lifecycle executor.

It already:

- locks lifecycle
- validates cancellability
- updates appointment, slot, payment, and meeting state
- creates cancellation row
- creates refund row
- schedules async refund execution

This is the correct place to apply the manual refund override.

### 2.3 `ApptCancellationPreview.java`

Current preview shape already gives:

- `totalAmount`
- `pgFee`
- `netAmount`
- current refund calculation

This is enough for staff to choose a manual amount. No preview DTO change is required for phase 1.

### 2.4 `AcceptPaymentApi.java`

The payment accept flow is separate from normal cancellation.

No direct code change is required here. We only need regression verification to ensure the cancellation change does not break post-cancel payment handling.

### 2.5 `ApptDetails.java` and `ApptDtoBuilder.java`

Important current behavior:

- cancellation metadata is built into `cancellationInfo`
- refund data is built into `paymentInfo.refundInfo`

`ApptRefundInfo` already has:

- `calculatedRefundAmount`
- `refundAmount`

That means we can preserve:

- system-calculated amount as reference
- actual manual refund as final amount

without changing the response shape.

---

## 3. Proposed API Contract Change

### 3.1 `CancelApptReq`

Add:

```java
private BigDecimal customRefundAmount;
```

Keep:

- `apptId`
- `reason`

Do not add in this phase:

- `reasonCode`
- `refundPolicyId`
- `absorbPgFee`

### 3.2 Effective Behavior

- `customRefundAmount == null` -> current behavior stays unchanged
- `customRefundAmount != null` -> staff is manually overriding the final refund amount

---

## 4. Files To Modify

### 4.1 Required Changes

1. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancelApptReq.java`
2. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancelApptService.java`
3. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancelApptApi.java`
4. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/ApptAutoCancellationService.java`
5. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancelMultipleApptService.java`

### 4.2 No Change Required

1. `src/main/java/sentia/aryamba/clinic_mgmt/controllers/AppointmentsController.java`
2. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/ApptCancellationPreview.java`
3. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/paymentaccept/AcceptPaymentApi.java`
4. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/models/ApptDetails.java`
5. `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/services/ApptDtoBuilder.java`

Reason:

- the existing request DTO extension is enough for the controller
- preview already exposes enough reference data
- appointment details already expose both calculated and final refund amount

---

## 5. Implementation Details

### 5.1 Update `CancelApptReq`

Add optional `BigDecimal customRefundAmount`.

Recommended validation:

- nullable
- same scale as money fields already used in appointment payment/refund

Keep the current `reason` field unchanged.

### 5.2 Update `CancelApptService`

Add lightweight actor-level validation before calling the API:

- if `customRefundAmount != null` and actor is not STAFF -> reject with `400`

Then pass `customRefundAmount` into `CancelApptApi.cancel(...)`.

### 5.3 Update `CancelApptApi.cancel(...)` Signature

Extend the method to accept:

```java
BigDecimal customRefundAmount
```

Current callers that must be updated:

- `CancelApptService`
- `ApptAutoCancellationService`
- `CancelMultipleApptService`

For:

- auto-cancel -> pass `null`
- multi-cancel -> pass `null`

### 5.4 Validate Custom Refund Inside `CancelApptApi`

Validation must happen after appointment/payment context is loaded, because the max valid amount depends on real payment data.

Rules:

- only STAFF may use custom amount
- system flow may not use it
- patient flow may not use it
- free appointment -> reject custom amount
- payment not received -> reject custom amount
- `customRefundAmount < 0` -> reject
- `customRefundAmount > totalAmount` -> reject

These should return `400 Bad Request`.

### 5.5 Keep Current Refund Calculation

Do not remove the current call to:

```java
cancellationHelper.calculateRefund(...)
```

Keep using it to compute the legacy/default refund result.

Reason:

- this preserves current behavior when no override is supplied
- this preserves current calculated values for reference/history
- this avoids DTO changes

### 5.6 Override Only The Final Refund Amount

Recommended behavior when `customRefundAmount` is present:

#### Cancellation entity

- `refundTier` -> keep current auto-calculated value
- `refundPercentage` -> keep current auto-calculated value
- `calculatedRefundAmount` -> keep current auto-calculated value
- `refundAmount` -> set to the final manual amount, subject to threshold rule

#### Refund entity

- `calculatedRefundAmount` -> keep current auto-calculated value
- `finalRefundAmount` -> set to the final manual amount
- optional: populate `amountEditedReason` with a fixed note such as `"customRefundAmount override during cancellation"`

This is the lowest-risk option because it preserves existing response structure and semantics:

- calculated amount = system suggestion
- final amount = actual executed refund

### 5.7 Threshold Handling

Use the existing minimum refund threshold concept.

When `customRefundAmount` is present:

- if final manual amount is positive but below threshold:
  - set cancellation refund status to `INELIGIBLE`
  - set ineligible reason to `BELOW_MIN_AMOUNT`
  - set final refund amount to `0`
  - do not create `ApptRefundEntity`

- if final manual amount is `0`:
  - do not create `ApptRefundEntity`
  - mark as non-processable using the current ineligible handling

- otherwise:
  - create `ApptRefundEntity`
  - execute refund asynchronously after commit as today

### 5.8 Payment Entity Update

When refund is processable:

- update `ApptPaymentEntity.refundedAmount` with the actual final manual refund amount

When refund is not processable:

- keep refunded amount as `0`

---

## 6. Why `ApptDetails` / `ApptDtoBuilder` Need No Change

Current builder logic already maps:

- `cancellation.calculatedRefundAmount` -> `paymentInfo.refundInfo.calculatedRefundAmount`
- `cancellation.refundAmount` -> `paymentInfo.refundInfo.refundAmount`

That is already enough to display:

- what the system would have refunded by default
- what was actually refunded after staff override

So for phase 1:

- no DTO change
- no builder change
- no response contract redesign

This is one of the main reasons the simplified design is much smaller than the original plan.

---

## 7. Why Preview Can Stay Unchanged

Current preview already returns the numbers staff needs:

- total amount
- PG fee
- net amount
- current default refund calculation

So the frontend can do:

1. call existing preview
2. show current default refund suggestion
3. allow staff to manually type a different final amount
4. send that amount in `POST /cancel`

No preview endpoint change is required.

---

## 8. Why Accept Payment Flow Can Stay Unchanged

`AcceptPaymentApi` and `PostCancelPaymentAcceptService` handle the different case where payment arrives after the appointment was already cancelled.

That flow should remain unchanged because:

- it is not driven by the cancel request
- there is no staff-entered manual amount in that scenario

So this simplified implementation does not touch that code path.

Only regression verification is needed.

---

## 9. Known Limitations Of This Technical Shortcut

- No dedicated persistent flag says "this refund was manually overridden".
- No exact manual-entered amount is stored separately from the final refund result.
- No reason-specific refund policy is enforced by backend rules.
- Multi-cancel does not support manual refund amount.

These are accepted tradeoffs for keeping the change small.

---

## 10. Recommended Implementation Order

1. Update `CancelApptReq`.
2. Update `CancelApptService` to reject non-staff use of `customRefundAmount`.
3. Extend `CancelApptApi.cancel(...)` and update all three call sites.
4. Add custom refund validation inside `CancelApptApi` after loading appointment/payment.
5. Update refund persistence logic so manual override changes only final refund amount.
6. Verify returned `ApptDetails` still shows the final refund correctly.
7. Run regression checks for auto-cancel, multi-cancel, preview, and post-cancel payment.

---

## 11. Verification Checklist

### 11.1 Happy Path

- staff cancels paid appointment with `customRefundAmount`
- cancellation succeeds
- refund row is created
- `ApptRefundExecutorService` executes the manual final amount
- response `paymentInfo.refundInfo.refundAmount` shows the manual amount

### 11.2 Validation

- patient sends `customRefundAmount` -> `400`
- staff sends negative amount -> `400`
- staff sends amount greater than `totalAmount` -> `400`
- staff sends custom amount for free appointment -> `400`
- staff sends custom amount when payment not received -> `400`

### 11.3 Threshold

- manual amount below threshold -> cancellation succeeds, refund row not created
- manual amount zero -> cancellation succeeds, refund row not created

### 11.4 Regression

- normal cancel without custom amount still works unchanged
- preview endpoint remains unchanged
- auto-cancel still works
- multi-cancel still works
- post-cancel payment acceptance still works

---

## 12. Final Technical Decision

Implement the simplified feature by changing only the current cancel request and cancel execution path.

Do not expand the cancellation module architecture in this phase.

This keeps the work focused, low-risk, and directly aligned with what the current codebase already supports.
