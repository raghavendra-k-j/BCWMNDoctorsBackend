# Appointment Cancellation Refactor — Task Breakdown (FINAL)

> Consolidated from TASK-BREAKDOWN.md, TASK-BREAKDOWN.REFINED-BY-CLAUDE.md, TASK-BREAKDOWN.REFINED.md, and all plan documents.
> Grounded against the actual codebase. Each task lists exact files to create/modify with verification criteria.

---

## Execution Slices Overview

| Slice | Phase                              | Tasks      | Dependencies           |
|-------|------------------------------------|------------|------------------------|
| 1     | DB Migrations (add columns)        | 1.1, 1.2   | None                   |
| 2     | Enums & Domain Result Models       | 2.1–2.5    | None                   |
| 3     | Request/Response DTOs              | 3.1–3.6    | Slice 2                |
| 4     | Actor Resolution & Reason Catalog  | 4.1–4.3    | Slice 2                |
| 5     | Eligibility Engine                 | 5.1        | Slice 2, 4             |
| 6     | Refund Policy Loading & Resolution | 6.1–6.2    | Slice 2, 5             |
| 7     | New Read Endpoints + Controller    | 7.1–7.5    | Slice 3–6              |
| 8     | Cancel Execution Refactor          | 8.1–8.6    | Slice 4–7              |
| 9     | Auto-Cancel Refactor               | 9.1        | Slice 8                |
| 10    | Entity Updates (add fields)        | 10.1–10.2  | Slice 1                |
| 11    | DTO / History Updates              | 11.1–11.3  | Slice 10               |
| 12    | Post-Cancel Payment Compatibility  | 12.1–12.2  | Slice 10               |
| 13    | Legacy Cleanup & Column Drops      | 13.1–13.6  | Slice 8–12             |
| 14    | Tests                              | 14.1–14.5  | Throughout (not at end) |

**Critical ordering:** Add new columns first (Slice 1). Drop legacy columns last (Slice 13). Write tests at each phase, not only at the end.

---

## Phase 1: Database Migrations

### Task 1.1 — Add Structured Fields to `appointment_cancellation`

**File:** `mysql/migrations/V00XX_add_structured_cancellation_fields.sql`

```sql
ALTER TABLE appointment_cancellation
  ADD COLUMN apcl_reason_code VARCHAR(50) NULL AFTER apcl_cancellation_reason,
  ADD COLUMN apcl_refund_policy_id BIGINT NULL,
  ADD COLUMN apcl_refund_policy_type VARCHAR(30) NULL,
  ADD COLUMN apcl_refund_rule_id VARCHAR(100) NULL,
  ADD COLUMN apcl_refund_rule_label VARCHAR(255) NULL,
  ADD COLUMN apcl_is_pg_fee_absorbed BIT NULL,
  ADD COLUMN apcl_is_refund_processable BIT NULL,
  ADD COLUMN apcl_refund_not_applicable_reason VARCHAR(50) NULL,
  ADD COLUMN apcl_refund_ineligible_reason VARCHAR(50) NULL,
  ADD COLUMN apcl_min_refundable_threshold DECIMAL(10,2) NULL;
```

> `apcl_refund_percentage` and `apcl_calculated_refund_amount` already exist — do NOT re-add.

**Verify:** Run migration, confirm columns added.

### Task 1.2 — Add Structured Fields to `appointment_refund`

**File:** `mysql/migrations/V00XX_add_structured_refund_fields.sql`

```sql
ALTER TABLE appointment_refund
  ADD COLUMN aprf_reason_code VARCHAR(50) NULL,
  ADD COLUMN aprf_refund_policy_id BIGINT NULL,
  ADD COLUMN aprf_refund_policy_type VARCHAR(30) NULL,
  ADD COLUMN aprf_refund_rule_id VARCHAR(100) NULL,
  ADD COLUMN aprf_refund_rule_label VARCHAR(255) NULL,
  ADD COLUMN aprf_is_pg_fee_absorbed BIT NULL;
```

> `aprf_refund_percentage` and `aprf_calculated_refund_amount` already exist.

**Verify:** Run migration, confirm columns added.

---

## Phase 2: New Enums & Domain Result Models

### Task 2.1 — Create `CancellationActorType` Enum

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/CancellationActorType.java`

Values: `SYSTEM`, `PATIENT`, `STAFF`. Follow existing enum pattern (`value`, `label`, `fromValue()`).

### Task 2.2 — Create `CancellationBlockCode` Enum

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/CancellationBlockCode.java`

Values (in order): `NOT_IN_CANCELLABLE_STATUS`, `CANCELLATION_WINDOW_EXPIRED`, `MEETING_IN_PROGRESS`, `MEETING_LIVE`.

### Task 2.3 — Create `RefundNotApplicableCode` Enum

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/RefundNotApplicableCode.java`

Values: `FREE_APPOINTMENT`, `PAYMENT_NOT_RECEIVED`, `NO_POLICY_FOR_REASON`, `POLICY_NOT_APPLICABLE`.

### Task 2.4 — Create `CancellationEligibilityResult` Domain Model

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancellationEligibilityResult.java`

```java
@Getter @Builder
public class CancellationEligibilityResult {
    private final LocalDateTime computedAt;
    private final boolean cancellationAllowed;
    private final CancellationBlockCode blockCode;           // null when allowed
    private final int configuredLeadTimeMinutes;
    private final long minutesUntilAppointmentStart;
    private final LocalDateTime cancellationDeadlineAt;      // null if config == -1

    @Getter @Builder
    public static class MeetingJoinContext {
        private final boolean meetingStarted;
        private final LocalDateTime doctorJoinedAt;          // nullable
        private final LocalDateTime patientJoinedAt;         // nullable
    }
    private final MeetingJoinContext meetingJoinContext;      // null for non-ONLINE
}
```

### Task 2.5 — Create `CancellationRefundDecision` Domain Model

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancellationRefundDecision.java`

```java
@Getter @Builder
public class CancellationRefundDecision {
    private final Long refundPolicyId;
    private final RefundPolicyType refundPolicyType;
    private final boolean isFreeAppointment;
    private final boolean refundApplicable;
    private final RefundNotApplicableCode refundNotApplicableCode;
    private final Boolean refundProcessable;
    private final RefundIneligibleReason refundIneligibleCode;  // reuse existing enum with updated values
    private final String matchedRuleId;
    private final String matchedRuleLabel;
    private final Boolean absorbPgFee;
    private final BigDecimal calculationBaseAmount;
    private final Integer refundPercentage;
    private final BigDecimal calculatedRefundAmount;
    private final BigDecimal minimumRefundableThreshold;
    private final BigDecimal finalRefundAmount;
    private final boolean customAmountRequired;
}
```

**Verify:** `mvn compile` passes.

---

## Phase 3: Request & Response DTOs

### Task 3.1 — Update `CancelApptReq`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancelApptReq.java`

Add: `reasonCode` (String), `refundPolicyId` (Long), `customRefundAmount` (BigDecimal), `absorbPgFee` (Boolean).
Rename: `reason` → `comment`, remove `@NotBlank`, keep `@TrimmedSize(max=500)`.

### Task 3.2 — Create `ApptCancellationEligibilityInfo` DTO

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/ApptCancellationEligibilityInfo.java`

Mirrors API response (§6.5 Endpoint 1 in REQUIREMENTS). Includes nested `LeadTimeInfo` and `MeetingJoinInfo`.

### Task 3.3 — Create `ApptCancellationReasonOption` DTO

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/ApptCancellationReasonOption.java`

Simple: `String reasonCode`, `String label`.

### Task 3.4 — Create `ApptCancellationRefundPoliciesInfo` DTO

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/ApptCancellationRefundPoliciesInfo.java`

Contains `refundPolicyId`, `minimumRefundableThreshold`, `List<ReasonPolicyInfo> reasonPolicies`. Nested: `ReasonPolicyInfo`, `TimeBasedRuleInfo`, `FixedPercentagePolicyInfo`, `CustomAmountPolicyInfo`.

### Task 3.5 — Create `ApptCancellationRefundPreviewInfo` DTO

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/ApptCancellationRefundPreviewInfo.java`

Contains `apptId`, `computedAt`, `reasonCode`, `eligibility`, `paymentInfo`, `refundPreview`. Nested: `PreviewPaymentInfo`, `RefundPreviewBreakdown`.

### Task 3.6 — Create `CancellationRefundPreviewReq` DTO

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancellationRefundPreviewReq.java`

Single field: `String reasonCode` (nullable for patient, required for staff).

**Verify:** `mvn compile` passes.

---

## Phase 4: Actor Resolution & Reason Catalog

### Task 4.1 — Create `CancellationActorResolver`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationActorResolver.java`

`@Component`. Method: `CancellationActorType resolve(@Nullable CurrentActor actor, boolean isSystemInitiated)`.

Logic: `isSystemInitiated` → SYSTEM; `actor.type == PATIENT` → PATIENT; `actor.type == STAFF` → STAFF; else → `IllegalStateException`.

### Task 4.2 — Create `CancellationReasonCatalogService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationReasonCatalogService.java`

`@Service`. Methods:
- `getPatientReasons()` → `[PATIENT_NOT_AVAILABLE]`
- `getStaffSelectableReasons()` → all except `UNPAID_AUTO_CANCEL`, declaration order
- `getSystemReason()` → `UNPAID_AUTO_CANCEL`
- `isValidForPatient(code)` → `code == PATIENT_NOT_AVAILABLE`
- `isValidForStaff(code)` → `code != UNPAID_AUTO_CANCEL`
- `isValidForSystem(code)` → `code == UNPAID_AUTO_CANCEL`

### Task 4.3 — Create `CancellationReasonResolver`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationReasonResolver.java`

`@Component`. Method: `CancellationReasonCode resolve(CancellationActorType actorType, @Nullable String reasonCodeStr)`.

Logic: SYSTEM → `UNPAID_AUTO_CANCEL`; PATIENT → null/blank or `PATIENT_NOT_AVAILABLE` → return it, else 400; STAFF → required, parse to enum, reject `UNPAID_AUTO_CANCEL`, reject invalid values.

**Verify:** Unit test with all actor types and edge cases.

---

## Phase 5: Eligibility Engine

### Task 5.1 — Create `CancellationEligibilityService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationEligibilityService.java`

`@Service`. Method:
```java
CancellationEligibilityResult check(
    CancellationActorType actorType,
    @Nullable CurrentActor actor,
    ApptEntity appt,
    @Nullable ApptMeetingEntity meeting,
    LocalDateTime now
)
```

Implements 4-step check from REQUIREMENTS §4 in exact order. Returns result object (not exceptions).

Key details:
- Lead time: read via `ApptConfigHelper.getPatientCancellationMinLeadTimeMinutes()` or staff equivalent.
- `minutesUntilStart = ChronoUnit.MINUTES.between(now, appt.getStartsAt())`.
- Config=0: `now.isBefore(appt.getStartsAt())` (strictly before).
- Meeting-joined: load participants, check both doctor and patient `joinedAt != null`.
- SYSTEM: skip checks 2, 3, 4.
- Always populate `leadTimeInfo`; populate `meetingJoinContext` only for ONLINE.

**Verify:** Unit tests for all eligibility scenarios listed in REQUIREMENTS §4 and edge cases EC-1 through EC-9.

---

## Phase 6: Refund Policy Loading & Resolution

### Task 6.1 — Create `FacilityRefundPolicyService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/FacilityRefundPolicyService.java`

`@Service`. Methods:
- `loadActivePolicy(Long facilityId)` → uses `apptRefundPolicyRepo.findByFacilityIdAndIsActiveTrue()`. Throws 500 if not found.
- `loadPolicyById(Long refundPolicyId, Long facilityId)` → uses `apptRefundPolicyRepo.findByApptRefundPolicyIdAndFacilityId()`. Throws 400 if not found.
- Both return `ApptRefundPolicyEntity`. Caller parses JSON via `ApptRefundPolicyConfigValidator.validateJson()`.

### Task 6.2 — Create `CancellationRefundResolver`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationRefundResolver.java`

`@Service`. Methods:
```java
CancellationRefundDecision resolve(
    CancellationReasonCode reasonCode,
    ApptRefundPolicyConfig policyConfig, Long refundPolicyId,
    boolean isFreeAppointment, boolean isPaymentReceived,
    BigDecimal totalAmount, BigDecimal pgFee, BigDecimal netAmount,
    LocalDateTime apptStartsAt, LocalDateTime now
);

CancellationRefundDecision resolveWithCustomAmount(
    CancellationReasonCode reasonCode,
    ApptRefundPolicyConfig policyConfig, Long refundPolicyId,
    boolean isFreeAppointment, boolean isPaymentReceived,
    BigDecimal totalAmount, BigDecimal pgFee, BigDecimal netAmount,
    BigDecimal customRefundAmount, boolean absorbPgFee
);
```

Implements the decision tree from REQUIREMENTS §5.1–5.5.

TIME_BASED: sort `timeWindows` by `breakpointMinutes` descending, find first where `minutesUntilStart >= breakpointMinutes`.
FIXED_PERCENTAGE: use single `refundPercentage` and `absorbPgFee`.
CUSTOM_AMOUNT: on preview → `customAmountRequired=true`, nulls for calc fields; on cancel → validate bounds, apply threshold.
Amount: `base * percentage / 100`, round `HALF_UP` to 2 decimals.
Threshold: zero → processable=false (no code); below threshold → processable=false, `BELOW_MIN_AMOUNT`; else → processable=true.

**Verify:** Extensive unit tests covering all policy types, boundary conditions, threshold edge cases.

---

## Phase 7: New Read API Endpoints

### Task 7.1 — Create `GetApptCancellationEligibilityService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/GetApptCancellationEligibilityService.java`

Thin `@Service`. Loads appointment + meeting, calls `CancellationEligibilityService.check()`, maps to DTO, maps blockCode to user-facing message via `AppMessageSource`.

### Task 7.2 — Create `GetApptCancellationReasonOptionsService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/GetApptCancellationReasonOptionsService.java`

Thin `@Service`. Staff-only → 403 for patient. Validates appointment access. Returns `CancellationReasonCatalogService.getStaffSelectableReasons()` mapped to `List<ApptCancellationReasonOption>`.

### Task 7.3 — Create `GetApptCancellationRefundPoliciesService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/GetApptCancellationRefundPoliciesService.java`

Thin `@Service`. Loads active policy, filters reasons by actor (patient → only `PATIENT_NOT_AVAILABLE`; staff → all except `UNPAID_AUTO_CANCEL`). For `CUSTOM_AMOUNT` reasons, loads payment for max amount bounds.

### Task 7.4 — Create `GetApptCancellationRefundPreviewService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/GetApptCancellationRefundPreviewService.java`

Thin `@Service`. Validates reason per actor, runs eligibility check, loads active policy, computes refund preview, returns full DTO. Always returns 200 (business-blocked states in DTO).

### Task 7.5 — Controller Wiring

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/controllers/AppointmentsController.java`

Add 4 new endpoint methods:
1. `@GetMapping("/{apptId}/cancellation-eligibility")` → `GetApptCancellationEligibilityService`
2. `@GetMapping("/{apptId}/cancellation-reasons")` → `GetApptCancellationReasonOptionsService`
3. `@GetMapping("/{apptId}/cancellation-refund-policies")` → `GetApptCancellationRefundPoliciesService`
4. `@PostMapping("/{apptId}/cancellation-refund-preview")` → `GetApptCancellationRefundPreviewService`

Remove: `@GetMapping("/{apptId}/cancellation-preview")` method (old `getApptCancellationPreview`).

**Verify:** Controller tests for all 5 endpoints: 200 for business-blocked, 403 for patient on reasons, raw array response for reasons.

---

## Phase 8: Cancel Execution Refactor

### Task 8.1 — Create `CancellationStateTransitionService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationStateTransitionService.java`

`@Service`. Handles: `appt.status=CANCELLED`, `appt.cancelledAt=now`; `slot.status=AVAILABLE`, `slot.apptId=null`, `slot.holdExpiresAt=null`; `payment.status=CANCELLED` (if PENDING); `meeting.endedAt=now` (if started and not ended).

### Task 8.2 — Extend `CancellationPersistenceService`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationPersistenceService.java`

Add method to persist `ApptCancellationEntity` with ALL new structured fields from `CancellationRefundDecision`. Add method to create `ApptRefundEntity` (only if `refundProcessable && finalRefundAmount > 0`) with structured fields.

### Task 8.3 — Create `CancellationNotificationService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationNotificationService.java`

`@Service`. Post-commit notification orchestration extracted from current `CancelApptApi`.

### Task 8.4 — Create `CancellationExecutionService`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationExecutionService.java`

`@Service`. Single `@Transactional(propagation=REQUIRES_NEW, isolation=READ_COMMITTED)` method implementing the 18-step execution flow from REQUIREMENTS §7.1. Calls `CancellationActorResolver`, `CancellationReasonResolver`, `FacilityRefundPolicyService`, `CancellationEligibilityService`, `CancellationRefundResolver`, `CancellationStateTransitionService`, `CancellationPersistenceService`, `CancellationNotificationService`.

### Task 8.5 — Update `CancelApptService` to Delegate

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancelApptService.java`

Replace current logic with delegation to `CancellationExecutionService.execute()`. Keep permission checking.

### Task 8.6 — Create `CancellationErrorPresenter`

**Create:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/CancellationErrorPresenter.java`

`@Component`. Maps `CancellationBlockCode` → `AppMessageSource` messages. Maps `RefundNotApplicableCode` → user messages. Maps `RefundIneligibleReason` → user messages.

**Verify:** Integration test: full cancel flow patient + staff, verify ApptDetails response.

---

## Phase 9: Auto-Cancel Refactor

### Task 9.1 — Update `ApptAutoCancellationService`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/ApptAutoCancellationService.java`

Replace direct `cancelApptApi.cancel()` with `cancellationExecutionService.execute(isSystemInitiated=true, reason=UNPAID_AUTO_CANCEL, ...)`. System flow: only checks status, loads active policy, `UNPAID_AUTO_CANCEL` resolves to `NOT_APPLICABLE`, never creates refund row.

**Verify:** Test: auto-cancel creates cancellation row with structured fields, no refund row.

---

## Phase 10: Entity Updates

### Task 10.1 — Update `ApptCancellationEntity`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/ApptCancellationEntity.java`

Add fields with `@Column` for: `reasonCode` (with converter), `refundPolicyId`, `refundPolicyType` (with converter), `refundRuleId`, `refundRuleLabel`, `isPgFeeAbsorbed`, `isRefundProcessable`, `refundNotApplicableReason` (with converter), `minRefundableThreshold`.

Update `ineligibleReason` field if enum values change.

Create required JPA converters: `CancellationReasonCodeConverter`, `RefundPolicyTypeConverter`, `RefundNotApplicableCodeConverter`. Follow existing converter pattern (e.g., `RefundTierConverter`).

### Task 10.2 — Update `ApptRefundEntity`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/ApptRefundEntity.java`

Add fields: `reasonCode`, `refundPolicyId`, `refundPolicyType`, `refundRuleId`, `refundRuleLabel`, `isPgFeeAbsorbed`. Reuse converters from Task 10.1.

**Verify:** `mvn compile` with entity changes matching migration columns.

---

## Phase 11: DTO / History Updates

### Task 11.1 — Update `ApptCancellationInfo`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/models/ApptCancellationInfo.java`

Add: `reasonCode` (`CancellationReasonCode`), `reasonLabel` (String), `comment` (String — renamed from `cancellationReason`).

### Task 11.2 — Update `ApptRefundInfo`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/models/ApptRefundInfo.java`

Add: `refundPolicyId`, `refundPolicyType`, `matchedRuleId`, `matchedRuleLabel`, `absorbPgFee`, `refundNotApplicableReason`, `refundIneligibleReason`.

### Task 11.3 — Update `ApptDtoBuilder`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/services/ApptDtoBuilder.java`

Map new entity fields to updated DTOs: `cancellation.reasonCode → cancellationInfo.reasonCode`, `cancellation.reasonCode.getLabel() → cancellationInfo.reasonLabel`, `cancellation.cancellationReason → cancellationInfo.comment`, plus all refund info fields.

**Verify:** DTO tests: `ApptDetails` returns complete cancellation/refund context.

---

## Phase 12: Post-Cancel Payment Compatibility

### Task 12.1 — Update `PostCancelPaymentAcceptService`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/refund/services/PostCancelPaymentAcceptService.java`

Replace `refundTier=FULL_REFUND` with: `refundPolicyType=FIXED_PERCENTAGE`, `refundPercentage=100`, `absorbPgFee=true`, `matchedRuleId="post_cancel_payment_received_full_refund"`, `matchedRuleLabel="Post-cancel full refund"`, `refundPolicyId=` active policy ID, `reasonCode=` copied from cancellation entity.

### Task 12.2 — Update `ApptRefundExecutorService`

**Modify:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/refund/services/ApptRefundExecutorService.java`

Update `buildRefundNotes()` to use `refundPolicyType`, `refundRuleId`, `refundRuleLabel` instead of `refundTier`.

**Verify:** Post-cancel payment test: webhook creates structured 100% refund.

---

## Phase 13: Legacy Cleanup

### Task 13.1 — Remove Old Preview Endpoint

Remove `getApptCancellationPreview` method from `AppointmentsController.java` (if not already removed in Phase 7).

### Task 13.2 — Remove/Deprecate Old Services and Models

**Delete:**
- `src/.../lifecycle/services/ApptCancellationPreviewService.java`
- `src/.../lifecycle/models/ApptCancellationPreview.java`
- `src/.../lifecycle/models/ApptCancellationWindow.java`
- `src/.../lifecycle/models/CancellationPaymentPreview.java`
- `src/.../lifecycle/models/RefundCalculation.java`
- Duplicate in `models/` if exists: `ApptCancellationWindow.java`, `RefundCalculation.java`
- `src/.../services/ApptCancellationRefundCalculator.java` (if exists, unused parallel calculator)

### Task 13.3 — Remove `RefundTier` Enum and Converter

**Delete:**
- `src/.../entities/RefundTier.java`
- `src/.../entities/RefundTierConverter.java`

**Fix all compilation errors** across: `ApptCancellationEntity`, `ApptRefundEntity`, `ApptCancellationHelper`, `CancelApptApi`, `ApptConfigHelper`, `ApptRefundInfo`, `ApptDtoBuilder`.

### Task 13.4 — Remove `refundTier` Fields from Entities

Remove `refundTier` field from `ApptCancellationEntity` and `ApptRefundEntity`.

### Task 13.5 — Remove Legacy Config Methods

Remove from `ApptConfigHelper.java`: `getRefundPercentage(facilityId, RefundTier)`, `getEarlyRefundPercentage()`, `getLateRefundPercentage()`, `getEarlyRefundCutoffMinutes()`, `canStaffEditRefund()`.

### Task 13.6 — Drop Legacy Columns (LAST)

**File:** `mysql/migrations/V00XX_drop_legacy_refund_tier_columns.sql`

```sql
ALTER TABLE appointment_cancellation DROP COLUMN apcl_refund_tier;
ALTER TABLE appointment_refund DROP COLUMN aprf_refund_tier;
```

**Verify:** Full `mvn compile`. All tests pass.

---

## Phase 14: Tests

### Task 14.1 — Unit Tests: Reason Catalog & Actor Resolution

- Patient → `[PATIENT_NOT_AVAILABLE]`
- Staff → all except `UNPAID_AUTO_CANCEL`, declaration order
- System → `UNPAID_AUTO_CANCEL`
- Staff sending `UNPAID_AUTO_CANCEL` → rejected
- Patient sending other reason → rejected
- Null reason for patient → defaults to `PATIENT_NOT_AVAILABLE`
- Actor resolution: PATIENT/STAFF/SYSTEM correctly identified

### Task 14.2 — Unit Tests: Eligibility Engine

- TENTATIVE → allowed; CONFIRMED → allowed; COMPLETED → blocked; CANCELLED → blocked
- Lead time `-1`, `0`, `> 0` with exact boundaries
- `now == appt.startsAt` with config=0 → FAIL
- `minutesUntil == configuredMinutes` → PASS
- Patient + ONLINE + both joined → `MEETING_IN_PROGRESS`
- Patient + ONLINE + only one joined → NOT blocked
- Patient + IN_PERSON → no meeting checks
- Staff + ONLINE + both joined → NOT blocked
- SYSTEM skips checks 2, 3, 4

### Task 14.3 — Unit Tests: Refund Resolver

- Free appointment → `NOT_APPLICABLE(FREE_APPOINTMENT)`
- Paid not received → `NOT_APPLICABLE(PAYMENT_NOT_RECEIVED)`
- `UNPAID_AUTO_CANCEL` → `NOT_APPLICABLE(POLICY_NOT_APPLICABLE)`
- TIME_BASED: each breakpoint boundary; `absorbPgFee` true vs false
- FIXED_PERCENTAGE: basic calc
- CUSTOM_AMOUNT: preview → `customAmountRequired=true`
- Below threshold → `BELOW_MIN_AMOUNT`
- Zero refund → processable=false, no code
- Custom amount: valid, exceeds max, negative

### Task 14.4 — Controller Tests

- All 5 endpoints: 4 new + updated cancel
- 200 for business-blocked eligibility/preview
- 403 for patient on reasons endpoint
- Raw array response for reasons endpoint
- Per-actor validation on cancel request fields

### Task 14.5 — Integration Tests

- Full patient cancel with refund
- Full staff cancel with CUSTOM_AMOUNT
- Auto-cancel: `UNPAID_AUTO_CANCEL` + no refund row
- Concurrent cancel: only one succeeds (409 for second)
- Post-cancel payment: 100% refund with structured fields
- `ApptDetails` history: `cancellationInfo` + `refundInfo` populated correctly
- Preview/cancel parity: same eligibility and rule selection

---

## Guardrails

- **Do not touch** multi-appointment cancellation preview/cancel.
- **Do not keep** old single-appointment preview endpoint after new endpoints are wired.
- **Do not trust** preview data on cancel. Recompute eligibility and refund inside the transaction.
- **Do not allow** public APIs to use `UNPAID_AUTO_CANCEL`.
- **Do not create** refund rows for: free appointments, unpaid appointments, zero refund outcomes, below-threshold positive refunds.
- **Do not drop** legacy columns until ALL code referencing them has been migrated (Task 13.6 is LAST).
- **Write tests** at each phase, not just at the end.