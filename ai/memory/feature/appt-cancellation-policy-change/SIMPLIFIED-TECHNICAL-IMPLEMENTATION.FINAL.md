# Simplified Appointment Cancellation — Technical Implementation Plan (FINAL)

> Companion to: SIMPLIFIED-BUISSESS-REQUIREMENTS-AND-BUISSESS-RULES.FINAL.md
> Grounded against the current codebase as of March 30, 2026.

---

## 1. Files to Modify (5 files)

| # | File | Change Type | Description |
|---|------|-------------|-------------|
| 1 | `CancelApptReq.java` | Add field | Add `customRefundAmount: BigDecimal` |
| 2 | `CancelApptService.java` | Pass-through | Pass `customRefundAmount` from req to API |
| 3 | `CancelApptApi.java` | Core logic | Accept + validate `customRefundAmount`, branch refund logic |
| 4 | `CancellationPaymentPreview.java` | Add field | Add `maxRefundableAmount: BigDecimal` |
| 5 | `ApptCancellationPreviewService.java` | Set field | Populate `maxRefundableAmount` in preview |

### Files NOT Modified
- `AppointmentsController.java` — no endpoint changes, request body handles it
- `ApptCancellationEntity.java` — existing nullable columns work as-is
- `ApptRefundEntity.java` — existing nullable columns work as-is
- `ApptCancellationHelper.java` — unchanged, still used for auto-calc path
- `ApptDtoBuilder.java` — unchanged, already maps all fields
- `ApptDetails.java` — unchanged
- `ApptCancellationInfo.java` — unchanged
- `ApptRefundInfo.java` — unchanged
- `ApptPaymentInfo.java` — unchanged
- `PostCancelPaymentAcceptService.java` — unchanged
- `AcceptPaymentApi.java` — unchanged
- No migration scripts needed
- No new classes needed

---

## 2. Detailed Changes Per File

### 2.1 `CancelApptReq.java`

**Path:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancelApptReq.java`

**Current:**
`java
public class CancelApptReq {
    private Long apptId;

    @NotBlank
    @TrimmedSize(max = ApptCancellationConst.CANCELLATION_REASON_MAX_LENGTH)
    private String reason;
}
`

**Change:** Add one field:
`java
    private BigDecimal customRefundAmount;  // Optional. Staff-only. Nullable.
`

No validation annotations on this field — validation is done in `CancelApptApi` because the rules depend on actor type and appointment state.

---

### 2.2 `CancelApptService.java`

**Path:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancelApptService.java`

**Current call:**
`java
cancelApptApi.cancel(
    req.getApptId(),
    req.getReason(),
    false,
    actor.getType(),
    actor.getActorId(),
    ms.get(MApptMgmt.cancel_appt_failed_title)
);
`

**Change:** Pass `customRefundAmount` through:
`java
cancelApptApi.cancel(
    req.getApptId(),
    req.getReason(),
    req.getCustomRefundAmount(),  // NEW parameter
    false,
    actor.getType(),
    actor.getActorId(),
    ms.get(MApptMgmt.cancel_appt_failed_title)
);
`

---

### 2.3 `CancelApptApi.java` — Main Changes

**Path:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancelApptApi.java`

#### 2.3.1 Update `cancel()` method signature

**Current:**
`java
public ApptDetails cancel(
    @NotNull Long apptId,
    String reason,
    boolean isSystemInitiated,
    UserType actorType, String actorId,
    String errorTitle
)
`

**New:**
`java
public ApptDetails cancel(
    @NotNull Long apptId,
    String reason,
    BigDecimal customRefundAmount,  // NEW parameter (nullable)
    boolean isSystemInitiated,
    UserType actorType, String actorId,
    String errorTitle
)
`

#### 2.3.2 Add custom refund amount validation in `validateCancelMethodArguments()`

Add new validation in the existing `validateCancelMethodArguments` method (or as a separate validation step):

`java
// Validate customRefundAmount rules
if (customRefundAmount != null) {
    // Only staff can provide custom refund amount
    if (isSystemInitiated || actorType != UserType.STAFF) {
        throw new IllegalArgumentException(
            "Custom refund amount can only be provided by staff.");
    }
    // Must be non-negative
    if (customRefundAmount.compareTo(BigDecimal.ZERO) < 0) {
        HttpError error = HttpError.badRequest(
            "Custom refund amount cannot be negative");
        throw HttpException.fromError(errorTitle, error);
    }
}
`

#### 2.3.3 Pass `customRefundAmount` to `createCancellationEntity`

**Current call:**
`java
createCancellationEntity(appt, isFreeAppt, apptPayment, reason,
    isSystemInitiated, actorType, actorId, now);
`

**New call:**
`java
createCancellationEntity(appt, isFreeAppt, apptPayment, reason,
    customRefundAmount, isSystemInitiated, actorType, actorId, now);
`

#### 2.3.4 Update `createCancellationEntity()` — The Core Branching Logic

**Current refund logic block (inside createCancellationEntity):**
`java
boolean isPaymentReceived = !isFreeAppt && apptPayment.getIsPaymentReceived();
RefundCalculation refundCalc = null;
if (!isFreeAppt) {
    if (isPaymentReceived) {
        refundCalc = cancellationHelper.calculateRefund(
            appt.getFacilityId(), appt.getStartsAt(), now,
            totalAmount, netAmount, false);
    }
}
`

**New refund logic block:**
`java
boolean isPaymentReceived = !isFreeAppt && apptPayment.getIsPaymentReceived();
RefundCalculation refundCalc = null;
BigDecimal totalAmount = null;
BigDecimal netAmount = null;

if (!isFreeAppt) {
    totalAmount = apptPayment.getTotalAmount();
    if (isPaymentReceived) {
        netAmount = apptPayment.getNetAmount();

        if (customRefundAmount != null) {
            // --- CUSTOM REFUND PATH (Staff override) ---
            // Validate: cannot exceed total amount
            if (customRefundAmount.compareTo(totalAmount) > 0) {
                HttpError error = HttpError.badRequest(
                    "Custom refund amount cannot exceed payment amount");
                throw HttpException.fromError(errorTitle, error);
            }

            // Build a RefundCalculation with custom values
            BigDecimal minThreshold = appApptConfig.getApptMinRefundAmt();
            boolean isBelowThreshold =
                customRefundAmount.compareTo(BigDecimal.ZERO) > 0
                && customRefundAmount.compareTo(minThreshold) < 0;

            refundCalc = RefundCalculation.builder()
                .refundTier(null)           // No tier for custom
                .refundPercentage(null)     // No percentage for custom
                .calculatedRefundAmount(customRefundAmount)
                .minRefundProcessingThreshold(minThreshold)
                .isBelowMinRefundThreshold(isBelowThreshold)
                .refundAmount(isBelowThreshold ? BigDecimal.ZERO : customRefundAmount)
                .build();
        } else {
            // --- AUTO REFUND PATH (Unchanged current behavior) ---
            refundCalc = cancellationHelper.calculateRefund(
                appt.getFacilityId(), appt.getStartsAt(), now,
                totalAmount, netAmount, false);
        }
    } else if (customRefundAmount != null) {
        // Edge case: staff sent custom amount but payment not received
        HttpError error = HttpError.badRequest(
            "Cannot specify refund amount when payment not received");
        throw HttpException.fromError(errorTitle, error);
    }
} else if (customRefundAmount != null) {
    // Edge case: staff sent custom amount for free appointment
    HttpError error = HttpError.badRequest(
        "Cannot specify refund amount for free appointments");
    throw HttpException.fromError(errorTitle, error);
}
`

**IMPORTANT:** The rest of `createCancellationEntity()` remains UNCHANGED. The existing code that reads from `refundCalc` to populate `ApptCancellationEntity` and `ApptRefundEntity` works as-is because:
- `refundCalc.getRefundTier()` returns `null` for custom -> entity column is nullable -> OK
- `refundCalc.getRefundPercentage()` returns `null` for custom -> entity column is nullable -> OK
- `refundCalc.getCalculatedRefundAmount()` returns the custom amount -> stored correctly
- `refundCalc.getRefundAmount()` returns the final amount -> stored correctly
- `refundCalc.getIsBelowMinRefundThreshold()` triggers the INELIGIBLE path correctly

#### 2.3.5 Inject `AppApptConfig` dependency

`CancelApptApi` currently does not inject `AppApptConfig`. It needs it for the `getApptMinRefundAmt()` call in the custom refund path.

**Add to constructor-injected fields:**
`java
private final AppApptConfig appApptConfig;
`

(Or alternatively, extract the threshold check to `ApptCancellationHelper` — but direct injection is simpler.)

---

### 2.4 `CancellationPaymentPreview.java`

**Path:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancellationPaymentPreview.java`

**Add one field:**
`java
    /**
     * Maximum refundable amount for custom refund input.
     * Equals totalAmount when payment is received, null otherwise.
     */
    private BigDecimal maxRefundableAmount;
`

---

### 2.5 `ApptCancellationPreviewService.java`

**Path:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/ApptCancellationPreviewService.java`

In the `buildPaymentPreviewIfApplicable()` method (or wherever `CancellationPaymentPreview` is built):

**Add after setting other payment fields:**
`java
if (Boolean.TRUE.equals(apptPayment.getIsPaymentReceived())) {
    paymentPreview.setMaxRefundableAmount(apptPayment.getTotalAmount());
}
`

---

## 3. System Auto-Cancel — No Changes Needed

`ApptAutoCancellationService` (or wherever system-initiated cancels happen) calls `CancelApptApi.cancel()` with `isSystemInitiated=true`. The new parameter can be passed as `null`:

`java
cancelApptApi.cancel(apptId, null, null, true, null, null, errorTitle);
//                               ^^^^ customRefundAmount = null
`

Since `UNPAID_AUTO_CANCEL` appointments never have payment received, the refund path is skipped entirely (existing behavior unchanged).

---

## 4. Implementation Order

| Step | Task | Estimated Effort |
|------|------|-----------------|
| 1 | Add `customRefundAmount` field to `CancelApptReq.java` | trivial |
| 2 | Add `maxRefundableAmount` field to `CancellationPaymentPreview.java` | trivial |
| 3 | Update `ApptCancellationPreviewService.java` to set `maxRefundableAmount` | trivial |
| 4 | Update `CancelApptApi.cancel()` signature and validation | small |
| 5 | Update `CancelApptApi.createCancellationEntity()` with branching refund logic | medium |
| 6 | Update `CancelApptService.java` to pass `customRefundAmount` | trivial |
| 7 | Update any system-initiated callers to pass `null` for new param | trivial |
| 8 | Test: staff cancel with custom amount | — |
| 9 | Test: patient cancel (cannot use custom amount) | — |
| 10 | Test: edge cases (negative, exceeds max, free appt, unpaid) | — |

---

## 5. Callers of `CancelApptApi.cancel()` That Need Updating

Find all places that call `cancelApptApi.cancel(...)` and add the `customRefundAmount` parameter (as `null` for non-staff flows):

| # | Caller | Location | `customRefundAmount` Value |
|---|--------|----------|----------------------------|
| 1 | `CancelApptService.cancel()` | Staff/Patient cancel from API | `req.getCustomRefundAmount()` |
| 2 | `ApptAutoCancellationService` | System auto-cancel | `null` |
| 3 | `CancelMultipleApptService` (if exists) | Multi-cancel | `null` (multi-cancel doesn't support custom) |

---

## 6. Risk Assessment

| Risk | Likelihood | Impact | Mitigation |
|------|-----------|--------|------------|
| Existing auto-calc refund behavior breaks | Low | High | Custom param defaults to `null`; `null` -> exact existing code path |
| Refund entity created with null tier/percentage | Low | Low | All columns are nullable in the schema already |
| `PostCancelPaymentAcceptService` conflicts | None | — | It always creates 100% refund; unrelated to custom amount |
| Patient exploits custom amount via API | Low | High | Validated by actorType check before any processing |

---

## 7. What This Does NOT Change

To be explicit, these remain completely untouched:

1. **Endpoint signatures** — Same URLs, same HTTP methods
2. **Cancellation eligibility** — Same status/window/meeting checks
3. **Auto-refund calculation** — `ApptCancellationHelper.calculateRefund()` unchanged
4. **Refund execution** — `ApptRefundExecutorService.executeRefund()` unchanged
5. **Post-cancel payment flow** — `PostCancelPaymentAcceptService` unchanged
6. **Notification flow** — Same email/SMS/WhatsApp logic
7. **Audit trail** — `AuditHelperService` unchanged
8. **Database schema** — Zero migration scripts
9. **Multi-appointment cancel** — Completely separate flow, untouched
10. **`ApptDtoBuilder`** — Reads from entities; entities store the right values regardless of custom vs auto
