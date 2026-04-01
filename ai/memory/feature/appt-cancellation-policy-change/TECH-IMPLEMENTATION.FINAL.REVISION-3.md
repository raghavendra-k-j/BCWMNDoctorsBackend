# Appointment Cancellation — Step-by-Step Implementation Plan (Revision 3)

> Shortcut approach: fast to build, grounded against actual codebase as of March 30, 2026.
> Full business requirements are in REQUIREMENTS-AND-BUSINESS-RULES.FINAL.md — this plan is a
> pragmatic subset that can be shipped quickly.

---

## 0. Strategy — What We Build and Why

### The Shortcut

The full business requirements call for a JSON-based `ApptRefundPolicyConfig` system, 5 new endpoints,
a policy resolver engine, and dozens of new files. **We skip all of that.**

Instead, we use a single database master table (`appt_cancellation_reason_master`) that holds:
1. Cancellation reasons (with display flags per actor)
2. Display ordering per actor
3. An **inline refund policy** per reason: refund percentage + whether to deduct PG fee

When both refund policy fields are null for a reason, the staff manually enters a custom numeric
refund amount and chooses whether to include/exclude PG fee.

### What This Gives Us

- Staff selects a cancellation reason from a dropdown (queried from DB, ordered, filtered by actor)
- Each reason can have its own refund percentage and PG fee rule baked in
- "Other" or custom reasons → staff enters custom amount manually
- Full refund breakdown stored on the cancellation entity and displayed in appointment details
- Cancellation preview shows the reason list + payment context so staff can make informed decisions
- **No policy engine, no JSON config, no new read endpoints beyond what's needed**

---

## 1. Display Goal — What the Frontend Sees

### 1.1 Appointment Details — `cancellationInfo` (after cancellation)

**Paid appointment, reason has a configured refund policy:**

```json
{
  "cancellationInfo": {
    "reasonCode": "DOCTOR_NOT_AVAILABLE",
    "reasonLabel": "Doctor not available",
    "comment": "Doctor had an emergency surgery",
    "cancelledAt": "2026-03-30T10:00:00",
    "isSystemInitiated": false,
    "cancelledBy": { "id": "5", "name": "Dr. Admin", "type": "STAFF" },

    "refundSummary": {
      "amountPaid": 500.00,
      "pgFeeDeduction": 0.00,
      "refundableBaseAmount": 500.00,
      "refundPercentage": 100,
      "cancellationChargeAmount": 0.00,
      "finalRefundAmount": 500.00,

      "isCustomRefundAmount": false,
      "isPgFeeDeducted": false,

      "refundProcessable": true,
      "refundIneligibleReason": null,
      "refundStatus": "CREATED",
      "refundedAt": null
    }
  }
}
```

**Paid appointment, staff entered custom amount (reason policy fields were null):**

```json
{
  "cancellationInfo": {
    "reasonCode": "OTHER",
    "reasonLabel": "Other",
    "comment": "Special case — partial goodwill refund",
    "cancelledAt": "2026-03-30T10:00:00",
    "isSystemInitiated": false,
    "cancelledBy": { "id": "5", "name": "Dr. Admin", "type": "STAFF" },

    "refundSummary": {
      "amountPaid": 500.00,
      "pgFeeDeduction": 0.00,
      "refundableBaseAmount": 500.00,
      "refundPercentage": null,
      "cancellationChargeAmount": 250.00,
      "finalRefundAmount": 250.00,

      "isCustomRefundAmount": true,
      "isPgFeeDeducted": false,

      "refundProcessable": true,
      "refundIneligibleReason": null,
      "refundStatus": "COMPLETED",
      "refundedAt": "2026-03-30T10:01:00"
    }
  }
}
```

**Free / unpaid / system auto-cancel:**

```json
{
  "cancellationInfo": {
    "reasonCode": "UNPAID_AUTO_CANCEL",
    "reasonLabel": "Unpaid auto-cancel",
    "comment": null,
    "cancelledAt": "2026-03-30T10:00:00",
    "isSystemInitiated": true,
    "cancelledBy": null,
    "refundSummary": null
  }
}
```

### 1.2 `refundSummary` Rules

| Condition | `refundSummary` |
|-----------|-----------------|
| Free appointment (`isFreeAppointment == true`) | `null` |
| Payment not received (`isPaymentReceived == false`) | `null` |
| Payment received + refund applicable | Fully populated |
| Payment received + below threshold | Populated with `refundProcessable=false` |

### 1.3 Cancellation Preview — What Staff Sees Before Cancelling

The existing `GET /{apptId}/cancellation-preview` endpoint will be **enhanced** (not replaced) to include:
- List of cancellation reasons (filtered for the actor, ordered)
- For each reason: its inline refund policy (percentage + deductPgFee) or null (= custom)
- Payment amounts (totalAmount, pgFee, netAmount) so frontend can show a preview

```json
{
  "apptId": 123,
  "apptStatus": "CONFIRMED",
  "apptStartsAt": "2026-03-31T10:00:00",
  "isFreeAppointment": false,
  "cancellationWindow": { "isAllowed": true, "leadTimeMinutes": 0, "deadline": null },
  "payment": {
    "totalAmount": 500.00,
    "pgFee": 10.00,
    "netAmount": 490.00,
    "apptPaymentStatus": "SUCCESS",
    "isPaymentReceived": true,
    "isPaymentApproved": true,
    "refundCalculation": { "..." }
  },
  "cancellationReasons": [
    {
      "reasonCode": "PATIENT_NOT_AVAILABLE",
      "label": "Patient not available",
      "refundPercentage": null,
      "deductPgFee": null
    },
    {
      "reasonCode": "DOCTOR_NOT_AVAILABLE",
      "label": "Doctor not available",
      "refundPercentage": 100,
      "deductPgFee": false
    },
    {
      "reasonCode": "OTHER",
      "label": "Other",
      "refundPercentage": null,
      "deductPgFee": null
    }
  ]
}
```

When `refundPercentage` and `deductPgFee` are both null → frontend shows custom amount input + PG fee toggle.
When they have values → frontend can pre-compute and show the refund breakdown.

---

## 2. New Master Table — `appt_cancellation_reason_master`

### 2.1 Table Design

```sql
CREATE TABLE appt_cancellation_reason_master (
    reason_code         VARCHAR(50)     NOT NULL PRIMARY KEY,
    label               VARCHAR(200)    NOT NULL,
    should_show_to_staff    BIT         NOT NULL DEFAULT 1,
    should_show_to_patient  BIT         NOT NULL DEFAULT 0,
    staff_display_order     INT         NULL,
    patient_display_order   INT         NULL,
    refund_percentage       INT         NULL,      -- 0-100, null = custom amount
    deduct_pg_fee           BIT         NULL,      -- null = staff decides
    is_active               BIT         NOT NULL DEFAULT 1,
    created_at              DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 2.2 Seed Data

```sql
INSERT INTO appt_cancellation_reason_master
    (reason_code, label, should_show_to_staff, should_show_to_patient, staff_display_order, patient_display_order, refund_percentage, deduct_pg_fee)
VALUES
    ('PATIENT_NOT_AVAILABLE',    'Patient not available',      1, 1, 1,  1,   NULL, NULL),
    ('DOCTOR_NOT_AVAILABLE',     'Doctor not available',       1, 0, 2,  NULL, 100,  0),
    ('PATIENT_NO_SHOW',          'Patient no-show',            1, 0, 3,  NULL, NULL, NULL),
    ('DOCTOR_NO_SHOW',           'Doctor no-show',             1, 0, 4,  NULL, 100,  0),
    ('MUTUAL_NO_SHOW',           'Mutual no-show',             1, 0, 5,  NULL, NULL, NULL),
    ('DOCTOR_TECHNICAL_ISSUE',   'Doctor technical issue',     1, 0, 6,  NULL, 100,  0),
    ('PATIENT_TECHNICAL_ISSUE',  'Patient technical issue',    1, 0, 7,  NULL, NULL, NULL),
    ('APPLICATION_ISSUE',        'Application issue',          1, 0, 8,  NULL, 100,  0),
    ('UNPAID_AUTO_CANCEL',       'Unpaid auto-cancel',         0, 0, NULL, NULL, NULL, NULL),
    ('OTHER',                    'Other',                      1, 0, 9,  NULL, NULL, NULL);
```

**Key design decisions:**
- `PATIENT_NOT_AVAILABLE`: shown to both staff and patient, no fixed refund policy (falls to existing early/late calc for patient, custom for staff)
- `DOCTOR_NOT_AVAILABLE`, `DOCTOR_NO_SHOW`, `DOCTOR_TECHNICAL_ISSUE`, `APPLICATION_ISSUE`: 100% refund, no PG fee deduction (clinic absorbs)
- `PATIENT_NO_SHOW`, `MUTUAL_NO_SHOW`, `PATIENT_TECHNICAL_ISSUE`, `OTHER`: null policy → staff decides
- `UNPAID_AUTO_CANCEL`: hidden from both (system only)

### 2.3 Refund Policy Resolution from Master Table

```
Given: reason = master table row for the selected reasonCode

IF reason.refund_percentage IS NOT NULL AND reason.deduct_pg_fee IS NOT NULL:
    → Use these values directly
    → refundPercentage = reason.refund_percentage
    → deductPgFee = reason.deduct_pg_fee
    → isCustomRefundAmount = false

IF reason.refund_percentage IS NULL AND reason.deduct_pg_fee IS NULL:
    → Staff must provide customRefundAmount and deductPgFee in the cancel request
    → isCustomRefundAmount = true
    → For PATIENT cancellations: fall through to existing early/late calculation
```

---

## 3. Cancel Flow — Who Decides the Refund Amount?

### 3.1 Current Flow (What Exists Today)

```
CancelApptService.cancel(actor, req)
  → CancelApptApi.cancel(apptId, reason, isSystemInitiated, actorType, actorId, errorTitle)
    → validateCancellationAllowed(...)
    → apptMeetingHelper.shouldBlockModifyForLiveMeeting(...)
    → updateApptStatusToCancelled(...)
    → slotBookingHelper.releaseSlot(...)
    → updateApptPaymentToCancelled(...)
    → createCancellationEntity(...)
      → cancellationHelper.calculateRefund(facilityId, startsAt, now, totalAmount, netAmount, false)
      → creates ApptCancellationEntity, ApptRefundEntity
      → scheduleRefundExecution + sendNotification (after commit)
```

### 3.2 New Flow

```
CancelApptService.cancel(actor, req)
  → [NEW] Validate reasonCode, load master row if needed
  → CancelApptApi.cancel(apptId, comment, reasonCode, isSystemInitiated, actorType, actorId,
                          errorTitle, customRefundAmount, deductPgFee, reasonRefundConfig)
    → [SAME] validateCancellationAllowed(...)
    → [SAME] apptMeetingHelper.shouldBlockModifyForLiveMeeting(...)
    → [SAME] updateApptStatusToCancelled(...)
    → [SAME] slotBookingHelper.releaseSlot(...)
    → [SAME] updateApptPaymentToCancelled(...)
    → [UPDATED] createCancellationEntity(...)
      → [EXISTING] cancellationHelper.calculateRefund(...) — still used as fallback
      → [NEW] Compute refund based on reason config OR custom amount OR fallback
      → [NEW] Compute and store breakdown fields (amountPaid, pgFeeDeduction, etc.)
      → [SAME] creates ApptCancellationEntity, ApptRefundEntity
      → [SAME] scheduleRefundExecution + sendNotification
```

### 3.3 Per-Actor Refund Decision

| Actor | Reason Source | Refund Calculation |
|-------|--------------|-------------------|
| **PATIENT** | Optional (defaults to `PATIENT_NOT_AVAILABLE`) | Existing `calculateRefund()` early/late logic (untouched) |
| **STAFF** (reason has refund config) | Required from `CancelApptReq.reasonCode` | Use `reason.refundPercentage` and `reason.deductPgFee` from master table |
| **STAFF** (reason has null config) | Required from `CancelApptReq.reasonCode` | Staff provides `customRefundAmount` + `deductPgFee` in request |
| **SYSTEM** | Hard-coded `UNPAID_AUTO_CANCEL` | No refund (unpaid appointment) |

### 3.4 Custom Amount Rules (when master table policy is null)

When the selected reason's `refund_percentage` and `deduct_pg_fee` are both NULL:
- Staff **must** provide `customRefundAmount` (>= 0, <= totalAmount)
- Staff **must** provide `deductPgFee` (boolean)
- `refundPercentage` stored on entity = `null` (NOT derived — staff enters a numeric value, not a percentage)
- `isCustomRefundAmount` = `true`
- Threshold check still applies (if custom amount < minThreshold, `refundProcessable = false`)

### 3.5 Configured Amount Rules (when master table policy has values)

When the selected reason has `refund_percentage` and `deduct_pg_fee` set:
- Staff does NOT provide customRefundAmount or deductPgFee (400 if provided)
- System calculates refund amount from the configured percentage and base
- `isCustomRefundAmount` = `false`
- `refundPercentage` = value from master table
- Base calculation:
  ```
  if deductPgFee:
      refundableBase = totalAmount - pgFee   (= netAmount)
  else:
      refundableBase = totalAmount           (clinic absorbs PG fee)

  calculatedRefundAmount = refundableBase × (refundPercentage / 100)
  ```
- Threshold check applies

### 3.6 Patient Cancellation (unchanged behavior)

Patient cancellations continue to use the existing `cancellationHelper.calculateRefund()` logic:
- Early/late tier based on timing
- Always uses `netAmount` as base (existing behavior)
- `isCustomRefundAmount` = `false`
- `isPgFeeDeducted` = `true` (existing behavior — patient absorbs PG fee)

---

## 4. Data Model Changes

### 4.1 New Table — `appt_cancellation_reason_master`

See §2.1 above. String PK (`reason_code`), no auto-increment.

### 4.2 New Columns on `appointment_cancellation`

| Column | Type | Purpose |
|--------|------|---------|
| `apcl_reason_code` | VARCHAR(50) | FK → `appt_cancellation_reason_master.reason_code` |
| `apcl_amount_paid` | DECIMAL(10,2) | Snapshot of `payment.totalAmount` at cancel time |
| `apcl_pg_fee_deduction` | DECIMAL(10,2) | PG fee amount deducted (0 if not deducted) |
| `apcl_refundable_base_amount` | DECIMAL(10,2) | `amountPaid - pgFeeDeduction` |
| `apcl_cancellation_charge_amount` | DECIMAL(10,2) | `refundableBase - finalRefundAmount` |
| `apcl_is_custom_refund_amount` | BIT | Whether staff provided a custom refund amount |
| `apcl_is_pg_fee_deducted` | BIT | Whether PG fee was deducted from refund base |
| `apcl_is_refund_applicable` | BIT | Whether refund applies (true when payment received) |

**Total: 8 new columns.** All nullable (backward compat with existing records).

**Existing columns reused** (no change):
- `apcl_cancellation_reason` — free-text (now semantically "comment")
- `apcl_refund_percentage` — percentage applied (from master config or null for custom)
- `apcl_calculated_refund_amount` — system-calculated refund amount
- `apcl_refund_amount` — final refund amount
- `apcl_refund_status`, `apcl_refund_ineligible_reason`, `apcl_refund_mode`, `apcl_pg_refund_id`, `apcl_refunded_at`
- `apcl_refund_tier` — kept for backward compat (still written by existing early/late calc)

### 4.3 No Changes to `appointment_refund` or `appointment_payment`

---

## 5. Migration SQL

### 5.1 Single Migration File

```sql
-- V0033_add_cancellation_reason_master_and_breakdown_fields.sql

-- 1. Create master table
CREATE TABLE appt_cancellation_reason_master (
    reason_code             VARCHAR(50)     NOT NULL,
    label                   VARCHAR(200)    NOT NULL,
    should_show_to_staff    BIT             NOT NULL DEFAULT 1,
    should_show_to_patient  BIT             NOT NULL DEFAULT 0,
    staff_display_order     INT             NULL,
    patient_display_order   INT             NULL,
    refund_percentage       INT             NULL,
    deduct_pg_fee           BIT             NULL,
    is_active               BIT             NOT NULL DEFAULT 1,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (reason_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Seed data
INSERT INTO appt_cancellation_reason_master
    (reason_code, label, should_show_to_staff, should_show_to_patient,
     staff_display_order, patient_display_order, refund_percentage, deduct_pg_fee)
VALUES
    ('PATIENT_NOT_AVAILABLE',    'Patient not available',      1, 1, 1,    1,    NULL, NULL),
    ('DOCTOR_NOT_AVAILABLE',     'Doctor not available',       1, 0, 2,    NULL, 100,  0),
    ('PATIENT_NO_SHOW',          'Patient no-show',            1, 0, 3,    NULL, NULL, NULL),
    ('DOCTOR_NO_SHOW',           'Doctor no-show',             1, 0, 4,    NULL, 100,  0),
    ('MUTUAL_NO_SHOW',           'Mutual no-show',             1, 0, 5,    NULL, NULL, NULL),
    ('DOCTOR_TECHNICAL_ISSUE',   'Doctor technical issue',     1, 0, 6,    NULL, 100,  0),
    ('PATIENT_TECHNICAL_ISSUE',  'Patient technical issue',    1, 0, 7,    NULL, NULL, NULL),
    ('APPLICATION_ISSUE',        'Application issue',          1, 0, 8,    NULL, 100,  0),
    ('UNPAID_AUTO_CANCEL',       'Unpaid auto-cancel',         0, 0, NULL, NULL, NULL, NULL),
    ('OTHER',                    'Other',                      1, 0, 9,    NULL, NULL, NULL);

-- 3. Add breakdown columns to appointment_cancellation
ALTER TABLE appointment_cancellation
    ADD COLUMN apcl_reason_code                 VARCHAR(50)     NULL AFTER apcl_cancellation_reason,
    ADD COLUMN apcl_amount_paid                 DECIMAL(10,2)   NULL,
    ADD COLUMN apcl_pg_fee_deduction            DECIMAL(10,2)   NULL,
    ADD COLUMN apcl_refundable_base_amount      DECIMAL(10,2)   NULL,
    ADD COLUMN apcl_cancellation_charge_amount  DECIMAL(10,2)   NULL,
    ADD COLUMN apcl_is_custom_refund_amount     BIT             NULL,
    ADD COLUMN apcl_is_pg_fee_deducted          BIT             NULL,
    ADD COLUMN apcl_is_refund_applicable        BIT             NULL;
```

---

## 6. New Files

### 6.1 `ApptCancellationReasonMasterEntity.java` (NEW)

**Package:** `sentia.aryamba.clinic_mgmt.modules.appointments.entities`

```java
@Entity
@Table(name = "appt_cancellation_reason_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptCancellationReasonMasterEntity {

    @Id
    @Column(name = "reason_code", length = 50)
    private String reasonCode;

    @Column(name = "label", nullable = false, length = 200)
    private String label;

    @Column(name = "should_show_to_staff", nullable = false)
    private Boolean shouldShowToStaff;

    @Column(name = "should_show_to_patient", nullable = false)
    private Boolean shouldShowToPatient;

    @Column(name = "staff_display_order")
    private Integer staffDisplayOrder;

    @Column(name = "patient_display_order")
    private Integer patientDisplayOrder;

    @Column(name = "refund_percentage")
    private Integer refundPercentage;

    @Column(name = "deduct_pg_fee")
    private Boolean deductPgFee;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Returns true if this reason has a configured refund policy (not custom).
     */
    public boolean hasRefundPolicy() {
        return refundPercentage != null && deductPgFee != null;
    }
}
```

### 6.2 `ApptCancellationReasonMasterRepo.java` (NEW)

**Package:** `sentia.aryamba.clinic_mgmt.modules.appointments.repos`

```java
public interface ApptCancellationReasonMasterRepo
        extends JpaRepository<ApptCancellationReasonMasterEntity, String> {

    List<ApptCancellationReasonMasterEntity> findByShouldShowToStaffTrueAndIsActiveTrueOrderByStaffDisplayOrderAsc();

    List<ApptCancellationReasonMasterEntity> findByShouldShowToPatientTrueAndIsActiveTrueOrderByPatientDisplayOrderAsc();

    Optional<ApptCancellationReasonMasterEntity> findByReasonCodeAndIsActiveTrue(String reasonCode);
}
```

### 6.3 `CancellationRefundSummary.java` (NEW DTO)

**Package:** `sentia.aryamba.clinic_mgmt.modules.appointments.models`

```java
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class CancellationRefundSummary {
    // --- The 5 Display Figures ---
    private BigDecimal amountPaid;
    private BigDecimal pgFeeDeduction;
    private BigDecimal refundableBaseAmount;
    private Integer refundPercentage;           // null when isCustomRefundAmount = true
    private BigDecimal cancellationChargeAmount;
    private BigDecimal finalRefundAmount;

    // --- Metadata ---
    private Boolean isCustomRefundAmount;
    private Boolean isPgFeeDeducted;

    // --- Status ---
    private Boolean refundProcessable;
    private RefundIneligibleReason refundIneligibleReason;
    private CancellationRefundStatus refundStatus;
    private LocalDateTime refundedAt;
}
```

### 6.4 `CancellationReasonInfo.java` (NEW DTO — for preview response)

**Package:** `sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models`

```java
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class CancellationReasonInfo {
    private String reasonCode;
    private String label;
    private Integer refundPercentage;   // null = custom amount
    private Boolean deductPgFee;        // null = staff decides
}
```

### 6.5 Migration SQL File (NEW)

**File:** `mysql/migrations/V0033_add_cancellation_reason_master_and_breakdown_fields.sql`

Content as specified in §5.1.

---

## 7. Modified Files — Step by Step

The implementation steps below are ordered for a safe, incremental build. Each step builds
on the previous one. Tests can be written per step.

---

### STEP 1: Create the migration SQL file

**File:** `mysql/migrations/V0033_add_cancellation_reason_master_and_breakdown_fields.sql`

Create the file with the SQL from §5.1. This creates:
1. `appt_cancellation_reason_master` table with seed data
2. 8 new columns on `appointment_cancellation`

**Verify:** Run the migration against the database. Confirm table created, data seeded, columns added.

---

### STEP 2: Create `ApptCancellationReasonMasterEntity` and `ApptCancellationReasonMasterRepo`

**New file:** `src/main/java/.../appointments/entities/ApptCancellationReasonMasterEntity.java`
- Content as specified in §6.1
- No constants class needed — column names are simple and only used in this one entity

**New file:** `src/main/java/.../appointments/repos/ApptCancellationReasonMasterRepo.java`
- Content as specified in §6.2
- Three query methods: staff reasons, patient reasons, find by code

**Verify:** Application starts. Repo methods work (manual test or unit test).

---

### STEP 3: Add column constants to `ApptCancellationConst`

**File:** `src/main/java/.../appointments/constants/ApptCancellationConst.java`

**Add after existing constants (after `COL_REFUNDED_AT`):**

```java
// Cancellation Reason & Refund Breakdown (added in V0033)
public static final String COL_REASON_CODE = "apcl_reason_code";
public static final String COL_AMOUNT_PAID = "apcl_amount_paid";
public static final String COL_PG_FEE_DEDUCTION = "apcl_pg_fee_deduction";
public static final String COL_REFUNDABLE_BASE_AMOUNT = "apcl_refundable_base_amount";
public static final String COL_CANCELLATION_CHARGE_AMOUNT = "apcl_cancellation_charge_amount";
public static final String COL_IS_CUSTOM_REFUND_AMOUNT = "apcl_is_custom_refund_amount";
public static final String COL_IS_PG_FEE_DEDUCTED = "apcl_is_pg_fee_deducted";
public static final String COL_IS_REFUND_APPLICABLE = "apcl_is_refund_applicable";
```

**Verify:** Compiles.

---

### STEP 4: Add new fields to `ApptCancellationEntity`

**File:** `src/main/java/.../appointments/entities/ApptCancellationEntity.java`

**Add 8 new fields after the existing `refundedAt` field, before the audit region:**

```java
// Cancellation Reason & Refund Breakdown (added in V0033)

@Column(name = ApptCancellationConst.COL_REASON_CODE, length = 50)
private String reasonCode;

@Column(name = ApptCancellationConst.COL_AMOUNT_PAID,
        precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
private BigDecimal amountPaid;

@Column(name = ApptCancellationConst.COL_PG_FEE_DEDUCTION,
        precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
private BigDecimal pgFeeDeduction;

@Column(name = ApptCancellationConst.COL_REFUNDABLE_BASE_AMOUNT,
        precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
private BigDecimal refundableBaseAmount;

@Column(name = ApptCancellationConst.COL_CANCELLATION_CHARGE_AMOUNT,
        precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
private BigDecimal cancellationChargeAmount;

@Column(name = ApptCancellationConst.COL_IS_CUSTOM_REFUND_AMOUNT)
private Boolean isCustomRefundAmount;

@Column(name = ApptCancellationConst.COL_IS_PG_FEE_DEDUCTED)
private Boolean isPgFeeDeducted;

@Column(name = ApptCancellationConst.COL_IS_REFUND_APPLICABLE)
private Boolean isRefundApplicable;
```

**Note:** `reasonCode` is stored as a plain `String` (VARCHAR), NOT as an enum. It references the
master table's `reason_code` PK. No JPA `@ManyToOne` relation needed — we keep it simple.

**Verify:** Application starts, existing queries still work (columns are nullable = backward compat).

---

### STEP 5: Create `CancellationRefundSummary` DTO

**New file:** `src/main/java/.../appointments/models/CancellationRefundSummary.java`

Content as specified in §6.3. This is a pure display DTO used in `ApptCancellationInfo`.

**Verify:** Compiles.

---

### STEP 6: Update `ApptCancellationInfo` DTO

**File:** `src/main/java/.../appointments/models/ApptCancellationInfo.java`

**Current state:**
```java
public class ApptCancellationInfo {
    private String cancellationReason;
    private LocalDateTime canceledAt;
    private Boolean isSystemInitiated;
    private Actor cancelledBy;
}
```

**Add 3 new fields:**
```java
private String reasonCode;                          // NEW
private String reasonLabel;                         // NEW
private CancellationRefundSummary refundSummary;    // NEW (null for free/unpaid)
```

**Keep `cancellationReason` as-is** — do NOT rename it to `comment` yet. That's a breaking frontend change.
In the DTO builder (Step 10), we'll populate it from the same entity column. For new cancellations, the
request field is renamed from `reason` to `comment` (Step 7), but the entity column and DTO field stay
as `cancellationReason` to avoid breaking existing API consumers.

**Verify:** Compiles.

---

### STEP 7: Update `CancelApptReq`

**File:** `src/main/java/.../appointments/lifecycle/models/CancelApptReq.java`

**Current state:**
```java
public class CancelApptReq {
    private Long apptId;

    @NotBlank
    @TrimmedSize(max = ApptCancellationConst.CANCELLATION_REASON_MAX_LENGTH)
    private String reason;
}
```

**New state:**
```java
public class CancelApptReq {
    private Long apptId;

    private String reasonCode;                 // NEW: reason_code from master table (nullable for patient)

    @TrimmedSize(max = ApptCancellationConst.CANCELLATION_REASON_MAX_LENGTH)
    private String comment;                    // RENAMED from "reason"; no longer @NotBlank

    private BigDecimal customRefundAmount;     // NEW: staff only, when reason has null policy
    private Boolean deductPgFee;               // NEW: staff only, when reason has null policy
}
```

**Changes:**
1. `reason` → `comment` (rename)
2. Remove `@NotBlank` from comment (now optional — reasonCode carries the structured info)
3. Add `reasonCode` (String, nullable)
4. Add `customRefundAmount` (BigDecimal, nullable)
5. Add `deductPgFee` (Boolean, nullable)

**Breaking change note:** The field `reason` is renamed to `comment`. Frontend must update the
cancel API request body. If backward compat is needed, keep `reason` and add `comment` as an alias,
reading whichever is non-null. For now we assume frontend is updated simultaneously.

**Verify:** Compiles. Existing `@Valid` no longer requires `reason` (was `@NotBlank`, now removed).

---

### STEP 8: Update `CancelApptApi` — Method Signature

**File:** `src/main/java/.../appointments/lifecycle/services/CancelApptApi.java`

**Current signature (line ~89):**
```java
public ApptDetails cancel(
        @NotNull Long apptId,
        String reason,
        boolean isSystemInitiated,
        UserType actorType, String actorId,
        String errorTitle
)
```

**New signature:**
```java
public ApptDetails cancel(
        @NotNull Long apptId,
        String comment,                                         // renamed from reason
        String reasonCode,                                      // NEW
        boolean isSystemInitiated,
        UserType actorType, String actorId,
        String errorTitle,
        BigDecimal customRefundAmount,                          // NEW (nullable)
        Boolean deductPgFee,                                    // NEW (nullable)
        ApptCancellationReasonMasterEntity reasonMaster         // NEW (nullable — loaded by caller, null for system/patient-default)
)
```

**Also update `validateCancelMethodArguments()` (line ~376):**
- Remove the check that requires `reason` to be non-blank for non-system cancellations
- `comment` is now always optional
- Keep the system-initiated checks (actorType/actorId must be null)

**Verify:** Does NOT compile yet — callers need updating (Steps 9.1–9.3).

---

### STEP 9: Update All Callers of `CancelApptApi.cancel()`

There are **3 callers** that must be updated to match the new signature.

#### STEP 9.1: Update `CancelApptService`

**File:** `src/main/java/.../appointments/lifecycle/services/CancelApptService.java`

**Current call (line ~49):**
```java
cancelApptApi.cancel(
        req.getApptId(),
        req.getReason(),
        false,
        actor.getType(),
        actor.getActorId(),
        ms.get(MApptMgmt.cancel_appt_failed_title)
);
```

**Replace with:**
```java
// Resolve reason code and load master row
String reasonCode = req.getReasonCode();
ApptCancellationReasonMasterEntity reasonMaster = null;

if (StringUtils.isNotBlank(reasonCode)) {
    reasonMaster = cancellationReasonMasterRepo
            .findByReasonCodeAndIsActiveTrue(reasonCode)
            .orElseThrow(() -> {
                HttpError error = HttpError.badRequest("Invalid cancellation reason code: " + reasonCode);
                return HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
            });
}

// For patient: default reason if not provided
if (actor.getType() == UserType.PATIENT && reasonMaster == null) {
    reasonMaster = cancellationReasonMasterRepo
            .findByReasonCodeAndIsActiveTrue("PATIENT_NOT_AVAILABLE")
            .orElse(null);
    reasonCode = reasonMaster != null ? reasonMaster.getReasonCode() : null;
}

// Validate custom amount fields
if (req.getCustomRefundAmount() != null && actor.getType() == UserType.PATIENT) {
    HttpError error = HttpError.badRequest("Patients cannot provide custom refund amounts");
    throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
}

// If reason has a configured policy, reject custom amount fields
if (reasonMaster != null && reasonMaster.hasRefundPolicy()) {
    if (req.getCustomRefundAmount() != null || req.getDeductPgFee() != null) {
        HttpError error = HttpError.badRequest(
                "Custom refund amount and deductPgFee are not allowed for this cancellation reason");
        throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
    }
}

// If reason has null policy (custom), validate that staff provided the required fields
if (reasonMaster != null && !reasonMaster.hasRefundPolicy() && actor.getType() == UserType.STAFF) {
    // customRefundAmount is optional — if not provided, falls to existing early/late calc
    // deductPgFee is only required when customRefundAmount is provided
    if (req.getCustomRefundAmount() != null) {
        if (req.getCustomRefundAmount().compareTo(BigDecimal.ZERO) < 0) {
            HttpError error = HttpError.badRequest("Refund amount cannot be negative");
            throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
        }
        if (req.getDeductPgFee() == null) {
            HttpError error = HttpError.badRequest("deductPgFee is required when providing a custom refund amount");
            throw HttpException.fromError(ms.get(MApptMgmt.cancel_appt_failed_title), error);
        }
    }
}

cancelApptApi.cancel(
        req.getApptId(),
        req.getComment(),
        reasonCode,
        false,
        actor.getType(),
        actor.getActorId(),
        ms.get(MApptMgmt.cancel_appt_failed_title),
        req.getCustomRefundAmount(),
        req.getDeductPgFee(),
        reasonMaster
);
```

**Also inject** `ApptCancellationReasonMasterRepo` in the class constructor.

#### STEP 9.2: Update `ApptAutoCancellationService`

**File:** `src/main/java/.../appointments/lifecycle/services/ApptAutoCancellationService.java`

**Current call (line ~66):**
```java
cancelApptApi.cancel(
        apptId,
        null,
        true,
        null,
        null,
        "Auto Cancellation Failed"
);
```

**Replace with:**
```java
cancelApptApi.cancel(
        apptId,
        null,                       // comment
        "UNPAID_AUTO_CANCEL",       // reasonCode
        true,
        null,
        null,
        "Auto Cancellation Failed",
        null,                       // customRefundAmount
        null,                       // deductPgFee
        null                        // reasonMaster (not needed for system cancel)
);
```

#### STEP 9.3: Update `CancelMultipleApptService`

**File:** `src/main/java/.../appointments/lifecycle/services/CancelMultipleApptService.java`

**Current call (line ~59):**
```java
cancelApptApi.cancel(
        apptId,
        req.getReason(),
        false,
        actor.getType(),
        actor.getActorId(),
        ms.get(MApptMgmt.cancel_appt_failed_title)
);
```

**Replace with:**
```java
cancelApptApi.cancel(
        apptId,
        req.getReason(),            // keep as-is (multi-cancel still uses "reason" field)
        null,                       // no reasonCode for multi-cancel (MVP shortcut)
        false,
        actor.getType(),
        actor.getActorId(),
        ms.get(MApptMgmt.cancel_appt_failed_title),
        null,                       // no custom refund for multi-cancel
        null,                       // no deductPgFee for multi-cancel
        null                        // no reasonMaster for multi-cancel
);
```

**Note:** Multi-cancel is out of scope for reason codes. It continues to use the simple text reason.
The new fields on `ApptCancellationEntity` will just be null for multi-cancelled appointments.

**Verify:** All callers updated, project compiles.

---

### STEP 10: Update `CancelApptApi.createCancellationEntity()` — Core Logic

**File:** `src/main/java/.../appointments/lifecycle/services/CancelApptApi.java`

This is the **central change**. The existing `createCancellationEntity()` method must be updated to:
1. Accept new parameters
2. Compute refund based on reason master config OR custom amount OR existing early/late
3. Store the 8 new breakdown fields

#### 10.1 Update method signature

**Current (line ~182):**
```java
private void createCancellationEntity(
        ApptEntity appt, boolean isFreeAppt,
        ApptPaymentEntity apptPayment,
        String reason,
        boolean isSystemInitiated,
        UserType actorType, String actorId, LocalDateTime now
)
```

**New:**
```java
private void createCancellationEntity(
        ApptEntity appt, boolean isFreeAppt,
        ApptPaymentEntity apptPayment,
        String comment,                                         // renamed
        String reasonCode,                                      // NEW
        boolean isSystemInitiated,
        UserType actorType, String actorId, LocalDateTime now,
        BigDecimal customRefundAmount,                          // NEW
        Boolean requestDeductPgFee,                             // NEW
        ApptCancellationReasonMasterEntity reasonMaster         // NEW
)
```

#### 10.2 Update the method body — after refund calculation, before entity creation

Inside the existing `if (isPaymentReceived)` block, **after** the existing `calculateRefund()` call,
add the new breakdown computation. The existing code already computes `refundCalc`. We layer on top:

```java
// ── NEW: Determine refund source and compute breakdown ──

boolean isCustom = false;
boolean isPgFeeDeducted;
BigDecimal amountPaid = apptPayment.getTotalAmount();
BigDecimal pgFee = apptPayment.getPgFee() != null ? apptPayment.getPgFee() : BigDecimal.ZERO;
BigDecimal pgFeeDeduction;
BigDecimal refundableBaseAmount;
BigDecimal finalRefundAmount;
Integer appliedRefundPercentage;

if (customRefundAmount != null) {
    // ── CASE 1: Staff custom amount (reason had null policy) ──

    // Validate max
    if (customRefundAmount.compareTo(amountPaid) > 0) {
        HttpError error = HttpError.badRequest(
                "Custom refund amount cannot exceed the amount paid: " + amountPaid);
        throw HttpException.fromError(errorTitle, error);
    }

    isCustom = true;
    isPgFeeDeducted = Boolean.TRUE.equals(requestDeductPgFee);
    pgFeeDeduction = isPgFeeDeducted ? pgFee : BigDecimal.ZERO;
    refundableBaseAmount = amountPaid.subtract(pgFeeDeduction);

    // Additional validation: custom amount can't exceed refundable base
    if (customRefundAmount.compareTo(refundableBaseAmount) > 0) {
        HttpError error = HttpError.badRequest(
                "Custom refund amount cannot exceed the refundable base amount: " + refundableBaseAmount);
        throw HttpException.fromError(errorTitle, error);
    }

    finalRefundAmount = customRefundAmount;
    appliedRefundPercentage = null;  // NOT derived

} else if (reasonMaster != null && reasonMaster.hasRefundPolicy()) {
    // ── CASE 2: Reason has configured refund policy ──

    isPgFeeDeducted = Boolean.TRUE.equals(reasonMaster.getDeductPgFee());
    pgFeeDeduction = isPgFeeDeducted ? pgFee : BigDecimal.ZERO;
    refundableBaseAmount = amountPaid.subtract(pgFeeDeduction);
    appliedRefundPercentage = reasonMaster.getRefundPercentage();

    finalRefundAmount = refundableBaseAmount
            .multiply(BigDecimal.valueOf(appliedRefundPercentage))
            .divide(BigDecimal.valueOf(100), appPaymentConfig.getDecimalPlaces(), appPaymentConfig.getRoundingMode());

} else {
    // ── CASE 3: Fallback to existing early/late calculation ──
    // (patient cancellations, staff without custom amount for null-policy reasons, system, etc.)

    isPgFeeDeducted = true;  // existing behavior: early/late calc uses netAmount
    pgFeeDeduction = pgFee;
    refundableBaseAmount = amountPaid.subtract(pgFeeDeduction);
    finalRefundAmount = refundCalc.getRefundAmount();
    appliedRefundPercentage = refundCalc.getRefundPercentage();
}

// Threshold check (applies to all cases)
BigDecimal minThreshold = appApptConfig.getApptMinRefundAmt();
boolean isBelowThreshold = finalRefundAmount.compareTo(BigDecimal.ZERO) > 0
        && finalRefundAmount.compareTo(minThreshold) < 0;
if (isBelowThreshold) {
    finalRefundAmount = BigDecimal.ZERO;
}

BigDecimal cancellationChargeAmount = refundableBaseAmount.subtract(finalRefundAmount);
```

#### 10.3 Update entity population

After the breakdown computation, update how the entity fields are set:

```java
// Existing fields (update to use new computed values where applicable)
entity.setCancellationReason(comment);               // was: reason
entity.setReasonCode(reasonCode);                    // NEW

// For CASE 1 and CASE 2: override the refundCalc-based values
if (isCustom || (reasonMaster != null && reasonMaster.hasRefundPolicy())) {
    entity.setRefundPercentage(appliedRefundPercentage);
    entity.setCalculatedRefundAmount(finalRefundAmount);   // before threshold
    entity.setRefundAmount(finalRefundAmount);              // after threshold
    // Keep existing refundTier from refundCalc for backward compat (or null if no refundCalc)
    if (refundCalc != null) {
        entity.setRefundTier(refundCalc.getRefundTier());
    }
} else {
    // CASE 3: existing code already sets these from refundCalc (unchanged)
    entity.setRefundTier(refundCalc.getRefundTier());
    entity.setRefundPercentage(refundCalc.getRefundPercentage());
    entity.setCalculatedRefundAmount(refundCalc.getCalculatedRefundAmount());
    entity.setRefundAmount(refundCalc.getRefundAmount());
}

// NEW breakdown fields
entity.setAmountPaid(amountPaid);
entity.setPgFeeDeduction(pgFeeDeduction);
entity.setRefundableBaseAmount(refundableBaseAmount);
entity.setCancellationChargeAmount(cancellationChargeAmount);
entity.setIsCustomRefundAmount(isCustom);
entity.setIsPgFeeDeducted(isPgFeeDeducted);
entity.setIsRefundApplicable(true);

// Threshold handling
if (isBelowThreshold) {
    entity.setRefundStatus(CancellationRefundStatus.INELIGIBLE);
    entity.setIneligibleReason(RefundIneligibleReason.BELOW_MIN_AMOUNT);
    entity.setRefundAmount(BigDecimal.ZERO);
} else if (finalRefundAmount.compareTo(BigDecimal.ZERO) == 0) {
    // Zero refund (e.g., 0% configured, or custom amount was 0)
    entity.setRefundStatus(CancellationRefundStatus.INELIGIBLE);
    entity.setIneligibleReason(null);
} else {
    entity.setRefundStatus(CancellationRefundStatus.CREATED);
    entity.setIneligibleReason(null);

    // Create ApptRefundEntity (same as existing code)
    ApptRefundEntity refundEntity = ApptRefundEntity.builder()
            .facilityId(appt.getFacilityId())
            .apptId(appt.getApptId())
            .apptPaymentId(apptPayment.getApptPaymentId())
            .status(ApptRefundStatus.PENDING)
            .refundTier(entity.getRefundTier())
            .refundPercentage(appliedRefundPercentage)
            .calculatedRefundAmount(finalRefundAmount)
            .finalRefundAmount(finalRefundAmount)
            .createdAt(now)
            .updatedAt(now)
            .build();
    refundEntity = apptRefundRepo.save(refundEntity);
    refundIdForAsyncExecution = refundEntity.getRefundId();
    entity.setApptPgRefundId(refundIdForAsyncExecution);
}

// Update refundedAmount on ApptPaymentEntity
apptPayment.setRefundedAmount(finalRefundAmount);
apptPayment.setUpdatedAt(now);
apptPaymentRepo.save(apptPayment);
```

#### 10.4 Handle non-payment-received and free cases

For the `!isPaymentReceived` branch (already exists):
```java
entity.setReasonCode(reasonCode);             // NEW
entity.setIsRefundApplicable(false);          // NEW
// All other breakdown fields stay null
```

For the free appointment case (before the payment check):
```java
entity.setReasonCode(reasonCode);             // NEW
// isRefundApplicable stays null (signals "not a paid appointment")
// All breakdown fields stay null → refundSummary will be null in DTO
```

#### 10.5 Update the call site in `cancel()` method

Where `createCancellationEntity` is called (line ~165), pass the new parameters:

```java
createCancellationEntity(appt, isFreeAppt, apptPayment,
        comment, reasonCode,                              // renamed + new
        isSystemInitiated, actorType, actorId, now,
        customRefundAmount, deductPgFee, reasonMaster);   // new params
```

#### 10.6 Inject `AppPaymentConfig` and `AppApptConfig`

Add to the class constructor:
```java
private final AppPaymentConfig appPaymentConfig;
private final AppApptConfig appApptConfig;
```

These are needed for `getDecimalPlaces()`, `getRoundingMode()`, and `getApptMinRefundAmt()`.

**Verify:** Compiles, existing tests pass (with updated test fixtures).

---

### STEP 11: Update `ApptDtoBuilder.buildCancellationInfo()`

**File:** `src/main/java/.../appointments/services/ApptDtoBuilder.java`

**Current `buildCancellationInfo()` method (line ~210):**
```java
public ApptCancellationInfo buildCancellationInfo(@NotNull Long apptId) {
    var cancellationOpt = apptCancellationRepo.findByApptId(apptId);
    if (cancellationOpt.isEmpty()) {
        throw new IllegalStateException(...);
    }
    ApptCancellationEntity entity = cancellationOpt.get();
    ApptCancellationInfo cancellationInfo = new ApptCancellationInfo();
    cancellationInfo.setCancellationReason(entity.getCancellationReason());
    cancellationInfo.setCanceledAt(entity.getCreatedAt());
    cancellationInfo.setIsSystemInitiated(entity.getIsSystemInitiated());
    if (!entity.getIsSystemInitiated()) {
        Actor cancelledBy = actorService.getActor(entity.getCreatedByUserType(), entity.getCancelledBy());
        cancellationInfo.setCancelledBy(cancelledBy);
    }
    return cancellationInfo;
}
```

**Replace with:**
```java
public ApptCancellationInfo buildCancellationInfo(@NotNull Long apptId) {
    var cancellationOpt = apptCancellationRepo.findByApptId(apptId);
    if (cancellationOpt.isEmpty()) {
        throw new IllegalStateException(
                "Cancellation info not found for cancelled appointment with ID: " + apptId);
    }
    ApptCancellationEntity entity = cancellationOpt.get();
    ApptCancellationInfo cancellationInfo = new ApptCancellationInfo();

    // Reason info (new)
    cancellationInfo.setReasonCode(entity.getReasonCode());
    if (entity.getReasonCode() != null) {
        cancellationReasonMasterRepo.findById(entity.getReasonCode())
                .ifPresent(master -> cancellationInfo.setReasonLabel(master.getLabel()));
    }

    cancellationInfo.setCancellationReason(entity.getCancellationReason());  // existing field kept for compat
    cancellationInfo.setCanceledAt(entity.getCreatedAt());
    cancellationInfo.setIsSystemInitiated(entity.getIsSystemInitiated());
    if (!Boolean.TRUE.equals(entity.getIsSystemInitiated())) {
        Actor cancelledBy = actorService.getActor(entity.getCreatedByUserType(), entity.getCancelledBy());
        cancellationInfo.setCancelledBy(cancelledBy);
    }

    // Refund summary — only when refund is applicable (payment was received)
    if (Boolean.TRUE.equals(entity.getIsRefundApplicable())) {
        CancellationRefundSummary summary = new CancellationRefundSummary();
        summary.setAmountPaid(entity.getAmountPaid());
        summary.setPgFeeDeduction(entity.getPgFeeDeduction());
        summary.setRefundableBaseAmount(entity.getRefundableBaseAmount());
        summary.setRefundPercentage(
                Boolean.TRUE.equals(entity.getIsCustomRefundAmount()) ? null : entity.getRefundPercentage());
        summary.setCancellationChargeAmount(entity.getCancellationChargeAmount());
        summary.setFinalRefundAmount(entity.getRefundAmount());
        summary.setIsCustomRefundAmount(entity.getIsCustomRefundAmount());
        summary.setIsPgFeeDeducted(entity.getIsPgFeeDeducted());
        summary.setRefundProcessable(
                !CancellationRefundStatus.INELIGIBLE.equals(entity.getRefundStatus()));
        summary.setRefundIneligibleReason(entity.getIneligibleReason());
        summary.setRefundStatus(entity.getRefundStatus());
        summary.setRefundedAt(entity.getRefundedAt());
        cancellationInfo.setRefundSummary(summary);
    }
    // else: refundSummary stays null (free, unpaid, legacy records without the new fields)

    return cancellationInfo;
}
```

**Also inject** `ApptCancellationReasonMasterRepo` in `ApptDtoBuilder` constructor.

**Verify:** Cancellation info in appointment details now includes `reasonCode`, `reasonLabel`, and
`refundSummary` for newly cancelled appointments. Old appointments get null for new fields (graceful).

---

### STEP 12: Update `PostCancelPaymentAcceptService`

**File:** `src/main/java/.../appointments/refund/services/PostCancelPaymentAcceptService.java`

When payment arrives after cancellation, a 100% refund is created. Update the cancellation entity
update block to also populate the new breakdown fields.

**In `createRefund()`, inside the `apptCancellationRepo.findByApptId(apptId).ifPresent(...)` lambda,
add after the existing field updates:**

```java
// Populate breakdown for post-cancel 100% refund
cancellation.setIsRefundApplicable(true);
cancellation.setIsCustomRefundAmount(false);
cancellation.setIsPgFeeDeducted(false);                     // clinic absorbs PG fee for post-cancel
cancellation.setAmountPaid(payment.getTotalAmount());
cancellation.setPgFeeDeduction(BigDecimal.ZERO);
cancellation.setRefundableBaseAmount(payment.getTotalAmount());
cancellation.setCancellationChargeAmount(BigDecimal.ZERO);
// reasonCode: keep whatever was already set on the cancellation entity
```

**Verify:** Post-cancel refunds now populate breakdown fields, `refundSummary` shows correctly.

---

### STEP 13: Create `CancellationReasonInfo` DTO (for preview)

**New file:** `src/main/java/.../appointments/lifecycle/models/CancellationReasonInfo.java`

Content as specified in §6.4.

**Verify:** Compiles.

---

### STEP 14: Update `ApptCancellationPreview` DTO

**File:** `src/main/java/.../appointments/lifecycle/models/ApptCancellationPreview.java`

**Add a new field:**
```java
private List<CancellationReasonInfo> cancellationReasons;   // NEW
```

This field will be populated by the preview service.

**Verify:** Compiles.

---

### STEP 15: Update `ApptCancellationPreviewService`

**File:** `src/main/java/.../appointments/lifecycle/services/ApptCancellationPreviewService.java`

**In `getCancellationPreview()`, after building `preview.setPayment(paymentPreview)`, add:**

```java
// Build cancellation reasons list for the actor
List<CancellationReasonInfo> reasons = buildCancellationReasons(actor.getType());
preview.setCancellationReasons(reasons);
```

**Add new method to the class:**

```java
private List<CancellationReasonInfo> buildCancellationReasons(UserType actorType) {
    List<ApptCancellationReasonMasterEntity> masterList;
    if (UserType.STAFF.equals(actorType)) {
        masterList = cancellationReasonMasterRepo
                .findByShouldShowToStaffTrueAndIsActiveTrueOrderByStaffDisplayOrderAsc();
    } else {
        masterList = cancellationReasonMasterRepo
                .findByShouldShowToPatientTrueAndIsActiveTrueOrderByPatientDisplayOrderAsc();
    }

    return masterList.stream().map(master -> {
        CancellationReasonInfo info = new CancellationReasonInfo();
        info.setReasonCode(master.getReasonCode());
        info.setLabel(master.getLabel());
        info.setRefundPercentage(master.getRefundPercentage());
        info.setDeductPgFee(master.getDeductPgFee());
        return info;
    }).collect(Collectors.toList());
}
```

**Also inject** `ApptCancellationReasonMasterRepo` in the class constructor.

**Verify:** Cancellation preview now returns `cancellationReasons` with the correct list and order
per actor type.

---

### STEP 16: Update `AppointmentsController` (if needed)

**File:** `src/main/java/.../controllers/AppointmentsController.java`

The existing `cancelAppointment()` endpoint already uses `@Valid @RequestBody CancelApptReq`. Since
we updated `CancelApptReq` in Step 7, the controller picks up the changes automatically.

The existing `getApptCancellationPreview()` endpoint returns `ApptCancellationPreview` which was
updated in Step 14. No controller change needed.

**Verify:** Full end-to-end flow works via API.

---

## 8. Complete File Inventory

### New Files (5)

| # | File | Package/Location | Description |
|---|------|-----------------|-------------|
| 1 | `ApptCancellationReasonMasterEntity.java` | entities/ | JPA entity for master table |
| 2 | `ApptCancellationReasonMasterRepo.java` | repos/ | Spring Data JPA repository |
| 3 | `CancellationRefundSummary.java` | models/ | Display DTO (12 fields) |
| 4 | `CancellationReasonInfo.java` | lifecycle/models/ | Preview DTO (4 fields) |
| 5 | `V0033_...sql` | mysql/migrations/ | Migration: table + seed + columns |

### Modified Files (10)

| # | File | Change Summary |
|---|------|---------------|
| 1 | `ApptCancellationConst.java` | Add 8 column name constants |
| 2 | `ApptCancellationEntity.java` | Add 8 new `@Column` fields |
| 3 | `ApptCancellationInfo.java` | Add `reasonCode`, `reasonLabel`, `refundSummary` |
| 4 | `CancelApptReq.java` | Rename `reason→comment`, add `reasonCode`, `customRefundAmount`, `deductPgFee` |
| 5 | `CancelApptApi.java` | Updated signature + breakdown computation in `createCancellationEntity()` |
| 6 | `CancelApptService.java` | Reason validation, load master row, map new request fields |
| 7 | `ApptDtoBuilder.java` | Build `CancellationRefundSummary` from entity, resolve label from master |
| 8 | `PostCancelPaymentAcceptService.java` | Populate 7 breakdown fields on post-cancel refund |
| 9 | `ApptCancellationPreview.java` | Add `cancellationReasons` field |
| 10 | `ApptCancellationPreviewService.java` | Build cancellation reasons list from master table |

### Touched But Minimal Change (2)

| # | File | Change |
|---|------|--------|
| 1 | `ApptAutoCancellationService.java` | Pass new params to `cancel()` (mostly nulls + `UNPAID_AUTO_CANCEL`) |
| 2 | `CancelMultipleApptService.java` | Pass new params to `cancel()` (mostly nulls) |

**Total: 5 new + 12 modified = 17 files.**

---

## 9. Validation Matrix

### Cancel Request Validation per Actor

| Field | PATIENT | STAFF (configured reason) | STAFF (null-policy reason) | SYSTEM |
|-------|---------|--------------------------|---------------------------|--------|
| `reasonCode` | Optional → defaults `PATIENT_NOT_AVAILABLE` | Required, must exist in master | Required, must exist in master | Hard-coded `UNPAID_AUTO_CANCEL` |
| `comment` | Optional, max 500 | Optional, max 500 | Optional, max 500 | null |
| `customRefundAmount` | Must be null (400) | Must be null (400) | Optional. If set: >= 0, <= totalAmount, <= refundableBase | null |
| `deductPgFee` | Must be null (400) | Must be null (400) | Required when `customRefundAmount` is set | null |

### Refund Calculation per Scenario

| Scenario | Source | `isCustomRefundAmount` | `refundPercentage` | `isPgFeeDeducted` | Base |
|----------|--------|----------------------|-------------------|--------------------|------|
| Patient cancel | Existing early/late calc | `false` | From calc | `true` | netAmount |
| Staff + configured reason (100%, no PG deduction) | Master table | `false` | 100 | `false` | totalAmount |
| Staff + configured reason (50%, PG deducted) | Master table | `false` | 50 | `true` | netAmount |
| Staff + custom amount (null-policy reason) | Request body | `true` | `null` | From request | Depends on `deductPgFee` |
| Staff + null-policy reason, no custom amount | Existing early/late calc | `false` | From calc | `true` | netAmount |
| System auto-cancel | N/A (no payment) | N/A | N/A | N/A | N/A |
| Post-cancel payment (100%) | PostCancelPaymentAcceptService | `false` | 100 | `false` | totalAmount |

---

## 10. Edge Cases

| # | Scenario | Resolution |
|---|----------|-----------|
| 1 | Old cancellation records (no new fields) | `refundSummary` = null in DTO (graceful null handling) |
| 2 | Patient sends `customRefundAmount` | 400 Bad Request |
| 3 | Staff sends custom amount for configured reason | 400 Bad Request |
| 4 | Staff sends custom amount exceeding totalAmount | 400 Bad Request |
| 5 | Staff sends custom amount exceeding refundable base | 400 Bad Request |
| 6 | Custom amount below min threshold | `refundProcessable=false`, `finalRefundAmount=0`, `BELOW_MIN_AMOUNT` |
| 7 | Custom amount = 0 | Valid. `refundProcessable=false`, no refund entity created |
| 8 | Configured reason gives 0% refund | Valid. Same as #7 |
| 9 | PG fee is null on payment entity | Treated as 0 |
| 10 | Multi-cancel flow | New fields are null (backward compat) |
| 11 | Master table row not found for reasonCode | 400 Bad Request |
| 12 | Master table row is inactive | 400 Bad Request (findByReasonCodeAndIsActiveTrue returns empty) |
| 13 | `deductPgFee` sent without `customRefundAmount` | Ignored (only used when customRefundAmount is present) |
| 14 | Patient cancel with no reasonCode | Defaults to `PATIENT_NOT_AVAILABLE` |

---

## 11. Implementation Order Summary

```
STEP  1  → Migration SQL (table + seed + columns)
STEP  2  → Master entity + repo
STEP  3  → Column constants
STEP  4  → Entity fields
STEP  5  → CancellationRefundSummary DTO
STEP  6  → ApptCancellationInfo DTO update
STEP  7  → CancelApptReq update
STEP  8  → CancelApptApi signature update
STEP  9  → Update all 3 callers (CancelApptService, AutoCancel, MultiCancel)
STEP 10  → Core logic: createCancellationEntity() breakdown computation
STEP 11  → ApptDtoBuilder display logic
STEP 12  → PostCancelPaymentAcceptService breakdown
STEP 13  → CancellationReasonInfo DTO (preview)
STEP 14  → ApptCancellationPreview DTO update
STEP 15  → ApptCancellationPreviewService update
STEP 16  → Verify controller (no changes expected)
```

After each step, ensure the project compiles. After Steps 10-12, run the full cancel flow
end-to-end to verify breakdown computation. After Step 15, verify the preview endpoint returns
the correct reason list.