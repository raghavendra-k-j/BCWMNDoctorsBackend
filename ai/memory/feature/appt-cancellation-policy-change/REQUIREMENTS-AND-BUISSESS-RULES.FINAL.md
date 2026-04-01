# Appointment Cancellation — Requirements & Business Rules (FINAL)

> Consolidated from PLAN.FINAL.md, PLAN.REFINED-BY-CLAUDE.md, PLAN.REFINED.md, API-CONTRACT.REFINED-BY-CLAUDE.md, DB-CONFIG-REFERENCES.REFINED-BY-CLAUDE.md, and EDGE-CASES.REFINED-BY-CLAUDE.md.
> Grounded against the actual codebase state as of March 29, 2026.

---

## 1. Scope

### In Scope
- Replace the current single-appointment cancellation flow (preview + cancel) with **5 focused endpoints**.
- Replace the legacy `EARLY/LATE/FULL_REFUND` tier system (`RefundTier` enum) with the already-built `ApptRefundPolicyConfig` JSON-based reason-specific policy system.
- Remove `GET /appointments/{apptId}/cancellation-preview` and replace with 4 new read/preview endpoints.
- Remove `RefundTier` enum, converter, and all references across entities, DTOs, helpers, config methods.
- Update `POST /appointments/{apptId}/cancel` request contract.
- Update auto-cancellation flow (`ApptAutoCancellationService`) to use the shared execution core.
- Update post-cancel payment acceptance (`PostCancelPaymentAcceptService`) to use structured fields.
- Add structured cancellation/refund persistence fields to `appointment_cancellation` and `appointment_refund` tables.

### Out of Scope
- Multi-appointment preview/cancel endpoints (`GET /{apptId}/multi-cancellation-preview`, `POST /{apptIdList}/cancel-multiple-appoinments`) remain **unchanged** in this phase.
- No backward compatibility for existing cancellation/refund data — migration assumes clean drop of legacy columns.

---

## 2. Actors

There are exactly **three actors** in the cancellation domain:

| Actor    | How Resolved                                          | `isSystemInitiated` | `cancelledByUserType` | `cancelledBy`        |
|----------|-------------------------------------------------------|---------------------|-----------------------|----------------------|
| SYSTEM   | `ApptAutoCancellationService` triggers the cancel     | `true`              | `null`                | `null`               |
| PATIENT  | `CurrentActor.type == PATIENT`                        | `false`             | `PATIENT`             | `currentActor.getId()` |
| STAFF    | `CurrentActor.type == STAFF`                          | `false`             | `STAFF`               | `currentActor.getId()` |

**Resolution rules (deterministic, no fallback):**
1. If `isSystemInitiated == true` → `SYSTEM`. Ignore `CurrentActor`.
2. If `currentActor.type == PATIENT` → `PATIENT`.
3. If `currentActor.type == STAFF` → `STAFF`.
4. Otherwise → `IllegalStateException` (programming error).

---

## 3. Cancellation Reason Rules

### 3.1 CancellationReasonCode Enum (Existing — No Changes)

Existing declaration order in `CancellationReasonCode.java` defines display order:

| #  | Code                       | Label                     | Supported Policy Type | Selectable By      |
|----|----------------------------|---------------------------|-----------------------|--------------------|
| 1  | `PATIENT_NOT_AVAILABLE`    | Patient not available     | `TIME_BASED`          | Patient, Staff     |
| 2  | `DOCTOR_NOT_AVAILABLE`     | Doctor not available      | `FIXED_PERCENTAGE`    | Staff              |
| 3  | `PATIENT_NO_SHOW`          | Patient no-show           | `FIXED_PERCENTAGE`    | Staff              |
| 4  | `DOCTOR_NO_SHOW`           | Doctor no-show            | `FIXED_PERCENTAGE`    | Staff              |
| 5  | `MUTUAL_NO_SHOW`           | Mutual no-show            | `FIXED_PERCENTAGE`    | Staff              |
| 6  | `DOCTOR_TECHNICAL_ISSUE`   | Doctor technical issue    | `FIXED_PERCENTAGE`    | Staff              |
| 7  | `PATIENT_TECHNICAL_ISSUE`  | Patient technical issue   | `FIXED_PERCENTAGE`    | Staff              |
| 8  | `APPLICATION_ISSUE`        | Application issue         | `FIXED_PERCENTAGE`    | Staff              |
| 9  | `UNPAID_AUTO_CANCEL`       | Unpaid auto-cancel        | `NOT_APPLICABLE`      | System ONLY        |
| 10 | `OTHER`                    | Other                     | `CUSTOM_AMOUNT`       | Staff              |

### 3.2 Per-Actor Reason Enforcement

| Actor   | Reason on Request                                            | Rule                                                                                                        |
|---------|--------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|
| SYSTEM  | Not sent by client. Hard-coded to `UNPAID_AUTO_CANCEL`.      | Set internally. No client validation needed.                                                                |
| PATIENT | Client MAY omit or send `PATIENT_NOT_AVAILABLE`.             | If omitted or null → default to `PATIENT_NOT_AVAILABLE`. If any other value → reject `400`.                 |
| STAFF   | Client MUST send a `reasonCode`.                             | Must be in staff-selectable set. If `UNPAID_AUTO_CANCEL` → reject `400`. If missing → `400`.               |

---

## 4. Cancellation Eligibility Rules

All eligibility checks run in **this exact order**. Stop at first failure.

| #  | Check                          | Applies To     | Pass Condition                                                                                                       | Block Code                    |
|----|--------------------------------|----------------|----------------------------------------------------------------------------------------------------------------------|-------------------------------|
| 1  | Cancellable status             | All            | `appt.status ∈ {TENTATIVE, CONFIRMED}`                                                                              | `NOT_IN_CANCELLABLE_STATUS`   |
| 2  | Lead time                      | PATIENT, STAFF | See §4.1                                                                                                            | `CANCELLATION_WINDOW_EXPIRED` |
| 3  | Meeting-joined block (patient) | PATIENT only   | For ONLINE: block if `meeting.startedAt != null` AND `doctorParticipant.joinedAt != null` AND `patientParticipant.joinedAt != null`. For IN_PERSON: skipped. | `MEETING_IN_PROGRESS`       |
| 4  | Meeting-live block             | Configurable   | Uses existing `shouldBlockModifyForLiveMeeting()` — checks doctor staff participant presence. Controlled by `AppApptConfig.blockModifyIfMeetingLiveStaff`/`blockModifyIfMeetingLivePatient`. | `MEETING_LIVE` |

> **SYSTEM actor skips checks 2, 3, 4.** System only validates check 1 (cancellable status).

> **Access/ownership checks (facility match, patient ownership)** are handled at the controller/permission layer before eligibility is evaluated, not within the eligibility engine itself.

### 4.1 Lead Time Rules

Config keys per actor (from `ApptConfigHelper`):
- **Patient:** `appointments.patient-cancel-min-lead-time-minutes` (default: 120)
- **Staff:** `appointments.staff-cancel-min-lead-time-minutes` (default: 0)
- **System:** No lead time check — always skipped.

| Config Value | Meaning                        | Pass Condition                                      |
|--------------|--------------------------------|-----------------------------------------------------|
| `-1`         | Allowed at any time            | Always pass                                         |
| `0`          | Allowed until appointment start| `now < appt.startsAt` (strictly before)             |
| `> 0`        | Must cancel N minutes ahead    | `minutesUntilStart >= configuredLeadTimeMinutes`    |

Where `minutesUntilStart = ChronoUnit.MINUTES.between(now, appt.startsAt)`.

**Boundary rules:**
- `now == appt.startsAt` with config `0` → **FAIL** (not strictly before).
- `minutesUntilStart == configuredLeadTimeMinutes` with config `> 0` → **PASS** (≥ is inclusive).
- Config `-1` → pass even if `now` is after `appt.startsAt`.

### 4.2 Meeting-Joined Block Details

Applies **only** when ALL of:
- Actor is `PATIENT`
- Appointment `consultationMode == ONLINE`
- `meeting.startedAt != null`
- Doctor participant `joinedAt != null`
- Patient participant `joinedAt != null`

If **any** of these conditions is not met → block does NOT apply. Staff is **never** blocked by meeting-joined check.

### 4.3 Eligibility Result Shape

Eligibility always returns:
- `cancellationAllowed` (boolean)
- `blockCode` (null when allowed)
- `leadTimeInfo` — **always present**: `configuredLeadTimeMinutes`, `minutesUntilAppointmentStart`, `cancellationDeadlineAt` (null if config is `-1`)
- `meetingJoinInfo` — **only for ONLINE consultations**: `meetingStarted`, `doctorJoinedAt`, `patientJoinedAt`. When present, always fully populated regardless of block outcome.

---

## 5. Refund Policy Resolution

### 5.1 Decision Tree (Deterministic)

Run in this order. Stop at first matching terminal node.

```
1. Is appointment free? (isFreeAppointment == true)
   → YES: refundApplicable=false, code=FREE_APPOINTMENT. DONE.

2. Was payment received? (payment.isPaymentReceived == true)
   → NO: refundApplicable=false, code=PAYMENT_NOT_RECEIVED. DONE.

3. Load refund policy:
   - Read flows (preview, policies): findByFacilityIdAndIsActiveTrue(facilityId)
   - Cancel execution: findByIdAndFacilityId(refundPolicyId, facilityId)
   → NOT FOUND: Config error. 500 for reads; 400 for cancel.

4. Look up reason in policyData.reasons[reasonCode]
   → NOT FOUND: refundApplicable=false, code=NO_POLICY_FOR_REASON. DONE.

5. Check policyType of the reason entry:
   → NOT_APPLICABLE: refundApplicable=false, code=POLICY_NOT_APPLICABLE. DONE.
   → TIME_BASED: Go to §5.2
   → FIXED_PERCENTAGE: Go to §5.3
   → CUSTOM_AMOUNT: Go to §5.4
```

### 5.2 TIME_BASED Resolution

1. Compute `minutesUntilStart = ChronoUnit.MINUTES.between(now, appt.startsAt)`.
2. Sort `timeWindows` by `breakpointMinutes` **descending**.
3. Pick the **first** window where `minutesUntilStart >= window.breakpointMinutes`.
4. If no window matches → config error (500). Every TIME_BASED policy MUST include `breakpointMinutes=0`.
5. Use the matched window's `refundPercentage` and `absorbPgFee`.

**Amount calculation:**
```
if absorbPgFee:
    baseAmount = payment.totalAmount
else:
    baseAmount = payment.netAmount   (totalAmount - pgFee)

calculatedRefundAmount = baseAmount × (refundPercentage / 100)
    → round to 2 decimal places using HALF_UP
```

6. **Threshold check (§5.5).**

### 5.3 FIXED_PERCENTAGE Resolution

Same as TIME_BASED step 5–6, using the single `refundPercentage` and `absorbPgFee` from the reason policy entry. No rule matching — `matchedRuleId` / `matchedRuleLabel` are null.

### 5.4 CUSTOM_AMOUNT Resolution

**On preview:** Return `customAmountRequired=true`. Do NOT compute a final amount. Frontend uses the policy-catalog endpoint for bounds display.

**On cancel execution (staff only):**
1. `customRefundAmount` and `absorbPgFee` both required.
2. Validate `customRefundAmount >= 0`.
3. Compute max: `absorbPgFee ? payment.totalAmount : payment.netAmount`.
4. Validate `customRefundAmount <= maxRefundAmount`. Violation → `400`.
5. Apply threshold check (§5.5).

### 5.5 Threshold Check (TIME_BASED, FIXED_PERCENTAGE, CUSTOM_AMOUNT on cancel)

```
if calculatedRefundAmount == 0:
    refundProcessable=false, finalRefundAmount=0, refundIneligibleReasonCode=null (zero is valid)
else if calculatedRefundAmount > 0 AND calculatedRefundAmount < minimumRefundableThreshold:
    refundProcessable=false, finalRefundAmount=0, refundIneligibleReasonCode=BELOW_MIN_AMOUNT
else:
    refundProcessable=true, finalRefundAmount=calculatedRefundAmount
```

### 5.6 Per-Actor Refund Summary

| Actor   | Refund Policy Loaded                | Reason Code              | refundPolicyId in Request | Custom Amount Fields       |
|---------|--------------------------------------|--------------------------|---------------------------|----------------------------|
| SYSTEM  | Active policy for facility           | `UNPAID_AUTO_CANCEL`     | N/A (internal)            | N/A                        |
| PATIENT | Active for preview; client-supplied ID for cancel | `PATIENT_NOT_AVAILABLE` | Required on cancel        | Cannot send                |
| STAFF   | Active for preview; client-supplied ID for cancel | Staff-selected           | Required on cancel        | Required for `OTHER` only  |

**SYSTEM:** `UNPAID_AUTO_CANCEL` maps to `NOT_APPLICABLE`. No refund row ever created. No money was received.

### 5.7 RefundNotApplicableCode Values

| Code                    | When                                                |
|-------------------------|-----------------------------------------------------|
| `FREE_APPOINTMENT`      | `isFreeAppointment == true`                         |
| `PAYMENT_NOT_RECEIVED`  | Paid appointment but `isPaymentReceived == false`   |
| `NO_POLICY_FOR_REASON`  | Reason code not found in policy's `reasons` map     |
| `POLICY_NOT_APPLICABLE` | Policy entry has `policyType == NOT_APPLICABLE`     |

### 5.8 RefundIneligibleCode Values

| Code                       | When                                                                |
|----------------------------|---------------------------------------------------------------------|
| `BELOW_MIN_AMOUNT`         | `0 < calculatedRefundAmount < minimumRefundableThreshold`           |

> minimumRefundableThreshold must be greater than zero and it must be greater than or equal to 1.

---

## 6. API Endpoints

### 6.1 Five New Single-Appointment Endpoints

| # | Method | Path                                              | Purpose                                    | Access           |
|---|--------|---------------------------------------------------|--------------------------------------------|------------------|
| 1 | GET    | `/appointments/{apptId}/cancellation-eligibility`  | Can this appointment be cancelled now?     | Patient, Staff   |
| 2 | GET    | `/appointments/{apptId}/cancellation-reasons`      | Staff-only selectable reason list          | Staff only       |
| 3 | GET    | `/appointments/{apptId}/cancellation-refund-policies` | Full refund policy catalog for actor    | Patient, Staff   |
| 4 | POST   | `/appointments/{apptId}/cancellation-refund-preview`  | Computes refund breakdown for a reason  | Patient, Staff   |
| 5 | POST   | `/appointments/{apptId}/cancel`                    | Executes the cancellation                  | Patient, Staff   |

### 6.2 Removed Endpoint

- `GET /appointments/{apptId}/cancellation-preview` — replaced by endpoints 1–4.

### 6.3 Unchanged Endpoints

- `GET /{apptId}/multi-cancellation-preview`
- `POST /{apptIdList}/cancel-multiple-appoinments`

### 6.4 HTTP Status Strategy

- **Endpoints 1–4:** Always return `200`. Business-blocked states are part of the response DTO, not HTTP errors.
- **Endpoint 5 (cancel):** Returns `200` on success. Uses `4xx` for rejected execution:
  - `400` — Validation failure, window expired, meeting joined
  - `403` — Facility mismatch, not appointment owner
  - `404` — Appointment not found
  - `409` — Invalid status (already cancelled/completed)
  - `500` — Configuration error (no policy, missing breakpoint)

### 6.5 Endpoint-Specific Contracts

#### Endpoint 1: Cancellation Eligibility
- Returns `ApptCancellationEligibilityInfo`: `apptId`, `computedAt`, `cancellationAllowed`, `blockingReasonCode`, `blockingReasonMessage`, `leadTimeInfo`, `meetingJoinInfo` (ONLINE only).

#### Endpoint 2: Cancellation Reasons
- **Staff-only.** Patient → `403`.
- Returns **raw JSON array** (no wrapper): `[{ "reasonCode", "label" }]`.
- Order is `CancellationReasonCode` declaration order, excluding `UNPAID_AUTO_CANCEL`.
- Endpoint needs `apptId` for access-control validation (the list itself is static per enum).

#### Endpoint 3: Cancellation Refund Policies
- Returns `refundPolicyId`, `minimumRefundableThreshold`, and `reasonPolicies` array.
- **Patient:** `reasonPolicies` contains only `PATIENT_NOT_AVAILABLE`.
- **Staff:** `reasonPolicies` contains all except `UNPAID_AUTO_CANCEL`, in declaration order.
- Each `reasonPolicy` contains `reasonCode`, `label`, `refundPolicyType`, and type-specific details: `timeBasedRules`, `fixedPercentagePolicy`, or `customAmountPolicy`.
- `customAmountPolicy.maxRefundAmountWhenAbsorbPgFee` = `payment.totalAmount`; `maxRefundAmountWhenPgFeeNotAbsorbed` = `payment.netAmount`. Null if free/unpaid.

#### Endpoint 4: Cancellation Refund Preview
- Request: `{ "reasonCode" }` — optional for patient (defaults to `PATIENT_NOT_AVAILABLE`), required for staff.
- Returns: `apptId`, `computedAt`, `reasonCode`, `eligibility` (same shape as endpoint 1), optional `paymentInfo` (paid appointments only), `refundPreview`.
- `refundPreview` contains: `refundPolicyId`, `refundPolicyType`, `refundApplicable`, `refundNotApplicableReasonCode/Message`, `refundProcessable`, `refundIneligibleReasonCode/Message`, `matchedRuleId/Label`, `refundPercentage`, `absorbPgFee`, `calculationBaseAmount`, `calculatedRefundAmount`, `finalRefundAmount`, `customAmountRequired`.
- For `OTHER` (CUSTOM_AMOUNT): returns `customAmountRequired=true` and nulls for calculation fields. Exact amount validated only on cancel.

#### Endpoint 5: Cancel
- Request: `{ "reasonCode", "comment", "refundPolicyId", "customRefundAmount", "absorbPgFee" }`.

| Field              | PATIENT                                  | STAFF (non-OTHER)                | STAFF (OTHER)                          |
|--------------------|------------------------------------------|----------------------------------|----------------------------------------|
| `reasonCode`       | Nullable → defaults `PATIENT_NOT_AVAILABLE`. Other → `400`. | Required. Staff-selectable.      | Required. Must be `OTHER`.             |
| `comment`          | Optional, max 500 chars                  | Optional, max 500 chars          | Optional, max 500 chars                |
| `refundPolicyId`   | Required                                 | Required                         | Required                               |
| `customRefundAmount` | Must be absent/null → `400` if present | Must be absent/null → `400` if present | Required. `≥ 0`, `≤ maxAllowed`       |
| `absorbPgFee`      | Must be absent/null → `400` if present   | Must be absent/null → `400` if present | Required.                              |

- Success: `200` with `ApptDetails` (enriched with updated `cancellationInfo` and `refundInfo`).

---

## 7. Cancel Execution Flow

### 7.1 Execution Sequence (All Actors)

Single `@Transactional(propagation=REQUIRES_NEW, isolation=READ_COMMITTED)` method.

```
 1. Lock appointment row (pessimistic write lock)
 2. Fetch ApptEntity, ApptPaymentEntity (if not free), ApptMeetingEntity (if online)
 3. Resolve actor → CancellationActorType
 4. Resolve reason → CancellationReasonCode
 5. Load refund policy:
      - SYSTEM: load active policy for facility
      - PATIENT/STAFF cancel: load by request.refundPolicyId + validate facility match
 6. Run full eligibility check — recompute inside transaction, do NOT trust preview
 7. If not eligible → throw mapped exception (4xx for public, log+skip for system)
 8. Compute refund decision
 9. Update ApptEntity: status=CANCELLED, cancelledAt=now
10. Update DoctorSlotEntity: status=AVAILABLE, apptId=null, holdExpiresAt=null
11. Update ApptPaymentEntity (if exists): status=CANCELLED (if PENDING)
12. If meeting exists and was started: endedAt=now
13. Create ApptCancellationEntity with ALL structured fields
14. If refundProcessable && finalRefundAmount > 0: Create ApptRefundEntity
15. If !refundProcessable || finalRefundAmount == 0: No ApptRefundEntity created
16. Flush and commit
17. AFTER COMMIT: If refund row created → apptRefundExecutorService.executeRefund(refundId)
18. AFTER COMMIT: Send cancellation notifications
```

### 7.2 System Auto-Cancel Specifics

- Fetches expired TENTATIVE appointments via `apptRepo.findExpiredTentativeAppointmentIds(now)`.
- Calls the shared execution service with `isSystemInitiated=true`, no actor, reason=`UNPAID_AUTO_CANCEL`.
- Catches and logs exceptions per appointment — one failure must not block others.
- Skips lead-time and meeting checks.
- Never creates a refund row.

### 7.3 Post-Cancel Payment Compatibility

When PG webhook confirms payment after cancellation, `PostCancelPaymentAcceptService` creates 100% full refund with:
- `refundPolicyType=FIXED_PERCENTAGE`, `refundPercentage=100`, `absorbPgFee=true`
- `matchedRuleId="post_cancel_payment_received_full_refund"`, `matchedRuleLabel="Post-cancel full refund"`
- `refundPolicyId` = active policy ID for facility at refund creation time
- `reasonCode` = copied from the original cancellation entity

---

## 8. Refund Policy Immutability

- `appointment_refund_policy` stores immutable rows per facility with `is_active` flag.
- One active row per facility at a time.
- Read flows (preview, policy catalog) load via `findByFacilityIdAndIsActiveTrue(facilityId)`.
- Cancel execution loads via `findByIdAndFacilityId(refundPolicyId, facilityId)` — does NOT require the row to still be active.
- This ensures preview/cancel consistency: the policy the user saw is the policy used for execution, even if a newer policy was activated between preview and cancel.
- **Every facility must have an active policy row before go-live.** Missing policy = configuration error (500), not a business case.

---

## 9. Persistence Changes

### 9.1 New Columns on `appointment_cancellation`

`apcl_reason_code`, `apcl_refund_policy_id`, `apcl_refund_policy_type`, `apcl_refund_rule_id`, `apcl_refund_rule_label`, `apcl_is_pg_fee_absorbed`, `apcl_is_refund_processable`, `apcl_refund_not_applicable_reason`, `apcl_refund_ineligible_reason`, `apcl_min_refundable_threshold`.

Existing `apcl_cancellation_reason` column repurposed as free-text `comment`. Existing `apcl_refund_percentage` and `apcl_calculated_refund_amount` kept.

### 9.2 New Columns on `appointment_refund`

`aprf_reason_code`, `aprf_refund_policy_id`, `aprf_refund_policy_type`, `aprf_refund_rule_id`, `aprf_refund_rule_label`, `aprf_is_pg_fee_absorbed`.

Existing `aprf_refund_percentage` and `aprf_calculated_refund_amount` kept.

### 9.3 Removed Columns

- `apcl_refund_tier` from `appointment_cancellation`
- `aprf_refund_tier` from `appointment_refund`

### 9.4 No Schema Change on `appointment_refund_policy`

Table already supports immutable rows with `is_active` flag. Existing index covers read pattern.

---

## 10. DTO / History Updates

### 10.1 ApptCancellationInfo (in ApptDetails)

- **Add:** `reasonCode`, `reasonLabel`, `comment`
- **Rename:** `cancellationReason` → `comment`
- **Keep:** `cancelledAt`, `isSystemInitiated`, `cancelledBy`
- **Remove:** any `refundTier` reference

### 10.2 ApptRefundInfo (in ApptDetails)

- **Add:** `refundPolicyId`, `refundPolicyType`, `matchedRuleId`, `matchedRuleLabel`, `absorbPgFee`, `refundNotApplicableReason`, `refundIneligibleReason`
- **Keep:** `refundPercentage`, `calculatedRefundAmount`, `refundAmount`, `refundStatus`, `refundedAt`, `pgRefundId`
- **Remove:** `refundTier`, `refundMode`

---

## 11. Edge Cases Summary

| ID   | Scenario                                  | Resolution                                                                                     |
|------|-------------------------------------------|-----------------------------------------------------------------------------------------------|
| EC-1 | Cancel already-cancelled appointment     | Eligibility check #1 → `INVALID_STATUS` (`409`)                                               |
| EC-2 | Cancel COMPLETED/EXPIRED appointment     | Same as EC-1                                                                                   |
| EC-3 | Cancel at exact `now == appt.startsAt`, config=0 | Strict `<` comparison → **FAIL** → `CANCELLATION_WINDOW_EXPIRED`                             |
| EC-4 | Cancel at exactly N minutes before start, config=N | `>=` comparison → **PASS**                                                                   |
| EC-5 | Lead time config = -1                    | Always pass, even after appointment start                                                      |
| EC-6 | Patient cancel after both parties joined meeting | All three conditions met → `MEETING_IN_PROGRESS`                                             |
| EC-7 | Cancel when only one party has joined    | Block NOT applied (requires both `joinedAt` non-null)                                          |
| EC-8 | Staff cancel during live meeting         | Staff never blocked by meeting-joined check                                                    |
| EC-9 | Meeting check on IN_PERSON appointment   | Skipped entirely; `meetingJoinInfo` = null                                                     |
| EC-10 | Concurrent cancellation attempts        | Pessimistic lock on appointment row; second request gets `INVALID_STATUS` (`409`)              |
| EC-11 | No active refund policy for facility    | Config error → `500`                                                                           |
| EC-12 | refundPolicyId doesn't match facility   | `400 Bad Request`                                                                              |
| EC-13 | refundPolicyId no longer active         | Still valid — cancel uses `findByIdAndFacilityId`, doesn't require `isActive=true`             |
| EC-14 | Reason code missing from policy JSON    | `refundApplicable=false`, `NO_POLICY_FOR_REASON`                                               |
| EC-15 | TIME_BASED missing breakpoint=0 rule    | Config error → `500`                                                                           |
| EC-16 | Refund below minimum threshold          | `refundProcessable=false`, `finalRefundAmount=0`, `BELOW_MIN_AMOUNT`. No refund row.          |
| EC-17 | Refund amount exactly zero              | `refundProcessable=false`, `finalRefundAmount=0`, no ineligible code. No refund row.           |
| EC-18 | Free appointment cancellation           | `refundApplicable=false`, `FREE_APPOINTMENT`. No payment/refund info.                          |
| EC-19 | Paid but payment not yet received       | `refundApplicable=false`, `PAYMENT_NOT_RECEIVED`. Payment status → CANCELLED.                  |
| EC-20 | Payment received after cancellation     | `PostCancelPaymentAcceptService` → 100% refund with structured fields                         |
| EC-21 | Patient sends custom refund fields      | `400 Bad Request`                                                                              |
| EC-22 | Staff sends custom for non-OTHER reason | `400 Bad Request`                                                                              |
| EC-23 | Staff sends OTHER without custom amount | `400 Bad Request`                                                                              |
| EC-24 | Custom refund exceeds maximum           | `400`: "Refund amount cannot exceed the maximum allowed amount"                                |
| EC-25 | Negative custom refund amount           | `400`: "Refund amount cannot be negative"                                                      |
| EC-26 | PG fee exceeds total (netAmount ≤ 0)    | With `absorbPgFee=false` → base=0 → zero refund (EC-17)                                       |
| EC-27 | Public API sends UNPAID_AUTO_CANCEL     | `400` — system-only reason                                                                     |

---

## 12. Assumptions

1. Every facility has exactly one active refund policy row before go-live. Missing = 500.
2. No existing cancellation/refund data needs backward compatibility. Clean column drop.
3. `meetingJoinInfo` returned only for ONLINE appointments; when returned, always fully populated.
4. TIME_BASED `timeWindows` must include `breakpointMinutes=0` catch-all (enforced by `ApptRefundPolicyConfigValidator`).
5. Custom amount preview does not compute final amounts; frontend uses policy-catalog for bounds.
6. Below-threshold refunds: appointment still cancellable, no `ApptRefundEntity` row created.
7. Zero-percentage refunds: `refundApplicable=true`, `calculatedRefundAmount=0`, `refundProcessable=false`, no ineligible reason code.
8. The `comment` field (renamed from `reason`/`cancellationReason`) is max 500 chars, optional for all actors.