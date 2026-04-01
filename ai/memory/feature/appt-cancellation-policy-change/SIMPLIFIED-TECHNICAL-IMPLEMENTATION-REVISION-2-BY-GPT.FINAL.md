# Appointment Cancellation - Simplified Technical Implementation (Revision 2, Final BY GPT)

> Grounded against the current codebase as of March 30, 2026.
> Baseline assumption: Revision 1 is already implemented, and `POST /appointments/{apptId}/cancel` already supports staff-only `customRefundAmount`.

---

## 1. Objective

Revision 2 keeps the current working cancellation flow and adds one small master-data layer so cancellation reasons can drive refund behavior.

This revision should add:

- one reason master table
- one typed refund-policy JSON object per reason
- actor visibility flags
- actor-specific display order
- `reasonCode` in the cancel request
- preview enrichment so frontend can render reason choices correctly

This revision should not add:

- the original large policy-engine design
- multiple new cancellation endpoints
- facility-level rule resolution
- broad refund-history redesign

---

## 2. Codebase Conventions To Follow

The implementation should follow the same conventions already used in:

- `ApptConst.java`
- `ApptCancellationConst.java`
- `EntityConst.java`
- `ApptEntity.java`
- `ApptCancellationEntity.java`

That means:

- define table and column names in a constants class
- keep entity classes under `modules.appointments.entities`
- keep repository classes under `modules.appointments.repos`
- use `EntityConst.AMOUNT_MAX_PRECISION` and `EntityConst.AMOUNT_MAX_SCALE` for money
- reuse common column names from `EntityConst` where applicable
- use `@PrePersist` / `@PreUpdate` like the existing appointment entities

---

## 3. Final Data Model

### 3.1 New Master Table

Use the requested table name exactly:

- `appoinment_cancellation_reason_master`

### 3.2 Recommended Columns

Follow the existing table-constant style and keep one stable business key:

| Column | Type | Notes |
|------|------|------|
| `appt_cancellation_reason_code` | `VARCHAR(50)` | Primary key / stable code |
| `acrm_label` | `VARCHAR(200)` | Display label |
| `acrm_show_to_staff` | `BIT` | Staff visibility |
| `acrm_show_to_patient` | `BIT` | Patient visibility |
| `acrm_staff_display_order` | `INT` | Staff sort order |
| `acrm_patient_display_order` | `INT` | Patient sort order |
| `acrm_refund_policy` | `TEXT` or JSON column | Serialized `ApptRefundPolicy` |
| `created_at` | `DATETIME` | Audit column |
| `created_by` | `BIGINT` | Audit column |
| `updated_at` | `DATETIME` | Audit column |
| `updated_by` | `BIGINT` | Audit column |
| `is_active` | DB type matching `EntityConst.COL_IS_ACTIVE` usage | Active/inactive flag |

### 3.3 Why This Shape

- `appt_cancellation_reason_code` matches the review comment and stays stable across UI and history.
- prefixed attribute columns keep the table aligned with `ApptConst` and `ApptCancellationConst`.
- reduced audit fields keep master-data maintenance simpler.
- `is_active` aligns with the common active/inactive convention from `EntityConst`.

---

## 4. Refund Policy Model

Create a typed container class instead of a loose map.

### 4.1 New Class

Create:

- `ApptRefundPolicy`

Recommended location:

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/models/ApptRefundPolicy.java`

Recommended fields:

```java
public class ApptRefundPolicy {
    private ApptRefundPolicyType type;
    private Integer refundPercentage;
    private Boolean absorbPgFee;
}
```

### 4.2 New Enum

Create:

- `ApptRefundPolicyType`

Recommended values:

- `TIME_BASED`
- `FIXED_PERCENTAGE`
- `CUSTOM_FIXED_AMOUNT`

### 4.3 Policy JSON Shapes

#### `TIME_BASED`

```json
{
  "type": "TIME_BASED"
}
```

#### `FIXED_PERCENTAGE`

```json
{
  "type": "FIXED_PERCENTAGE",
  "refundPercentage": 100,
  "absorbPgFee": true
}
```

Rule correction:

- `refundPercentage` must be in the range `[0,100]`

That means:

- `0` is valid
- `100` is valid
- values between `0` and `100` are valid
- values below `0` or above `100` are invalid

Additional rules:

- `absorbPgFee` must be non-null
- partial `FIXED_PERCENTAGE` objects are invalid

#### `CUSTOM_FIXED_AMOUNT`

```json
{
  "type": "CUSTOM_FIXED_AMOUNT"
}
```

### 4.4 Validity Rule For Stored JSON

Do not store `null`.

Do not store partial invalid objects.

Allowed persisted JSON:

- valid `TIME_BASED`
- valid `FIXED_PERCENTAGE`
- valid `CUSTOM_FIXED_AMOUNT`
- `{}` only for exceptional hidden/internal rows if absolutely required

Recommended practical rule:

- all selectable rows must store one valid typed policy object
- avoid `{}` for normal staff/patient-visible reasons

---

## 5. Refund Semantics

### 5.1 `TIME_BASED`

Use the current legacy cancellation refund calculation already implemented in:

- `ApptCancellationHelper`
- `CancelApptApi`

Rules:

- `customRefundAmount` must not be allowed
- preview continues to show the current computed refund calculation

### 5.2 `FIXED_PERCENTAGE`

Backend computes the final refund amount from policy.

Formula:

- if `absorbPgFee == true`, base amount = `totalAmount`
- if `absorbPgFee == false`, base amount = `netAmount`
- `finalRefundAmount = baseAmount * refundPercentage / 100`

Rules:

- `customRefundAmount` must be rejected
- threshold checks still apply after the amount is computed

### 5.3 `CUSTOM_FIXED_AMOUNT`

Rules:

- staff must provide `customRefundAmount`
- patient must not use this policy
- backend reuses the current Revision 1 manual-refund implementation

Recommended rollout rule:

- do not expose `CUSTOM_FIXED_AMOUNT` reasons to patients in Revision 2

---

## 6. Persistence Change On Cancellation History

Add one new column to `appointment_cancellation`:

- `appt_cancellation_reason_code`

Reason:

- the selected master reason must be stored historically
- existing `apcl_cancellation_reason` should remain the free-text comment field

Recommended column constant:

- `ApptCancellationConst.COL_APPT_CANCELLATION_REASON_CODE`

Recommended entity field:

- `private String apptCancellationReasonCode;`

Recommended DTO additions:

- `ApptCancellationInfo.reasonCode`
- `ApptCancellationInfo.reasonLabel`

---

## 7. Final API Design

### 7.1 `GET /appointments/{apptId}/cancellation-preview`

Keep the endpoint unchanged.

Extend `ApptCancellationPreview` with:

- `List<CancellationReasonInfo> cancellationReasons`

Create:

- `CancellationReasonInfo`

Recommended shape:

```java
public class CancellationReasonInfo {
    private String reasonCode;
    private String label;
    private ApptRefundPolicy refundPolicy;
}
```

Recommended response example:

```json
{
  "apptId": 1001,
  "payment": {
    "totalAmount": 500.00,
    "pgFee": 20.00,
    "netAmount": 480.00
  },
  "cancellationReasons": [
    {
      "reasonCode": "PATIENT_NOT_AVAILABLE",
      "label": "Patient not available",
      "refundPolicy": {
        "type": "TIME_BASED"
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
        "type": "CUSTOM_FIXED_AMOUNT"
      }
    }
  ]
}
```

### 7.2 `POST /appointments/{apptId}/cancel`

Extend the existing request with:

- `reasonCode`

Keep:

- `reason`
- `customRefundAmount`

Recommended request semantics:

- `reasonCode` = selected master reason
- `reason` = free-text comment
- `customRefundAmount` = only for staff + `CUSTOM_FIXED_AMOUNT`

Recommended example:

```json
{
  "reasonCode": "OTHER",
  "reason": "Approved by admin after discussion",
  "customRefundAmount": 250.00
}
```

---

## 8. Files To Create

### 8.1 Constants

Create:

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/constants/ApptCancellationReasonConst.java`

This class should define:

- table name `TBL_APPT_CANCELLATION_REASON_MASTER`
- column constants for all new master-table columns
- max lengths such as reason code length and label length

### 8.2 Entity

Create:

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/ApptCancellationReasonMasterEntity.java`

This entity should follow the structure style of `ApptEntity.java` and `ApptCancellationEntity.java`:

- `@Entity`
- `@Table(name = ...)`
- audit columns
- `@PrePersist`
- `@PreUpdate`

### 8.3 Repository

Create:

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/repos/ApptCancellationReasonMasterRepo.java`

Recommended methods:

- `findByApptCancellationReasonCode(String code)`
- `findAllByShowToStaffTrueOrderByStaffDisplayOrderAscLabelAsc()`
- `findAllByShowToPatientTrueOrderByPatientDisplayOrderAscLabelAsc()`

### 8.4 Policy Classes

Create:

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/models/ApptRefundPolicy.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/models/ApptRefundPolicyType.java`
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/ApptRefundPolicyJsonConverter.java`

### 8.5 Preview DTO

Create:

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/models/CancellationReasonInfo.java`

---

## 9. Files To Modify

### 9.1 Database Migration

Create a new Flyway migration in:

- `src/main/resources/db/migration/`

The migration must:

1. create `appoinment_cancellation_reason_master`
2. add `appt_cancellation_reason_code` to `appointment_cancellation`
3. seed the initial reason rows

### 9.2 `ApptCancellationConst.java`

Add:

- `COL_APPT_CANCELLATION_REASON_CODE = "appt_cancellation_reason_code"`

Do not rename any existing constants.

### 9.3 `ApptCancellationEntity.java`

Add:

- `apptCancellationReasonCode`

Mapping:

```java
@Column(name = ApptCancellationConst.COL_APPT_CANCELLATION_REASON_CODE)
private String apptCancellationReasonCode;
```

### 9.4 `CancelApptReq.java`

Add:

- `reasonCode`

Recommended validation:

- `@NotBlank`
- trimmed max length from the new constants class

Keep current validation on:

- `reason`
- `customRefundAmount`

### 9.5 `ApptCancellationPreview.java`

Add:

- `List<CancellationReasonInfo> cancellationReasons`

### 9.6 `ApptCancellationPreviewService.java`

Add logic to:

1. resolve actor type from `CurrentActor`
2. fetch visible reasons from `ApptCancellationReasonMasterRepo`
3. map them to `CancellationReasonInfo`
4. attach them to preview

Do not change the existing payment preview calculation.

### 9.7 `CancelApptService.java`

Add actor-level request validation:

- `reasonCode` required for staff and patient cancel flow
- `customRefundAmount` still staff-only

Pass `reasonCode` into `CancelApptApi.cancel(...)`.

### 9.8 `CancelApptApi.java`

Extend the method signature to accept:

- `String reasonCode`

Then implement:

1. load the selected master row
2. validate actor visibility
3. parse and validate `refundPolicy`
4. branch by policy type
5. persist `apptCancellationReasonCode` on `ApptCancellationEntity`

### 9.9 `ApptCancellationInfo.java`

Add:

- `reasonCode`
- `reasonLabel`

### 9.10 `ApptDtoBuilder.java`

Update `buildCancellationInfo(...)` so details response includes:

- free-text cancellation reason
- master reason code
- reason label

This is optional for API compatibility, but recommended because otherwise the master selection is not visible in details/history.

---

## 10. Final Step-By-Step Implementation Sequence

### Step 1. Create Constants For The New Master Table

Create `ApptCancellationReasonConst.java`.

Define:

- table name
- column names
- max lengths

Recommended constants:

- `TBL_APPT_CANCELLATION_REASON_MASTER`
- `COL_APPT_CANCELLATION_REASON_CODE`
- `COL_LABEL`
- `COL_SHOW_TO_STAFF`
- `COL_SHOW_TO_PATIENT`
- `COL_STAFF_DISPLAY_ORDER`
- `COL_PATIENT_DISPLAY_ORDER`
- `COL_REFUND_POLICY`
- `REASON_CODE_MAX_LENGTH`
- `LABEL_MAX_LENGTH`

### Step 2. Add The Migration

Create one migration that:

1. creates `appoinment_cancellation_reason_master`
2. adds `appt_cancellation_reason_code` to `appointment_cancellation`
3. seeds initial rows

Recommended seed data:

| appt_cancellation_reason_code | label | acrm_show_to_staff | acrm_show_to_patient | acrm_refund_policy |
|------|------|------|------|------|
| `PATIENT_NOT_AVAILABLE` | Patient not available | `1` | `1` | `{"type":"TIME_BASED"}` |
| `DOCTOR_NOT_AVAILABLE` | Doctor not available | `1` | `0` | `{"type":"FIXED_PERCENTAGE","refundPercentage":100,"absorbPgFee":true}` |
| `PATIENT_NO_SHOW` | Patient no-show | `1` | `0` | `{"type":"FIXED_PERCENTAGE","refundPercentage":0,"absorbPgFee":false}` |
| `OTHER` | Other | `1` | `0` | `{"type":"CUSTOM_FIXED_AMOUNT"}` |
| `UNPAID_AUTO_CANCEL` | Unpaid auto-cancel | `0` | `0` | `{}` |

### Step 3. Create The Policy Model

Create:

- `ApptRefundPolicy`
- `ApptRefundPolicyType`
- `ApptRefundPolicyJsonConverter`

Converter responsibilities:

- deserialize JSON text to `ApptRefundPolicy`
- serialize `ApptRefundPolicy` to JSON text
- reject invalid `FIXED_PERCENTAGE` objects
- accept `refundPercentage` only in `[0,100]`
- allow `{}` only when the calling use case intentionally permits it

### Step 4. Create The Master Entity

Create `ApptCancellationReasonMasterEntity`.

Implementation details:

- package under `modules.appointments.entities`
- use the new constants class for table/column names
- include audit fields from `EntityConst`
- include `@Convert(converter = ApptRefundPolicyJsonConverter.class)` on `refundPolicy`

### Step 5. Create The Repository

Create `ApptCancellationReasonMasterRepo`.

Add queries for:

- by reason code
- staff-visible ordered list
- patient-visible ordered list

### Step 6. Extend Preview DTOs

Create `CancellationReasonInfo`.

Modify `ApptCancellationPreview` to include:

- `List<CancellationReasonInfo> cancellationReasons`

No other preview fields need to change.

### Step 7. Extend Preview Service

Modify `ApptCancellationPreviewService`.

New logic:

1. after existing preview/payment calculation, fetch reasons for actor type
2. map entity rows to `CancellationReasonInfo`
3. attach to `preview.setCancellationReasons(...)`

Actor-specific rules:

- staff preview -> only `show_to_staff = true`, ordered by `staff_display_order`
- patient preview -> only `show_to_patient = true`, ordered by `patient_display_order`

### Step 8. Extend Cancel Request

Modify `CancelApptReq`.

Add:

- `reasonCode`

Validation:

- `reasonCode` required for user-driven cancel flow
- `customRefundAmount` remains `@PositiveOrZero`
- `customRefundAmount` still uses `EntityConst.AMOUNT_MAX_PRECISION` / `EntityConst.AMOUNT_MAX_SCALE`

### Step 9. Update Service Entry Validation

Modify `CancelApptService`.

Implementation:

1. reject missing `reasonCode` for non-system cancel
2. reject `customRefundAmount` for non-staff
3. pass `reasonCode` to `CancelApptApi.cancel(...)`

Auto-cancel callers should pass:

- `reasonCode = "UNPAID_AUTO_CANCEL"`
- `reason = null`
- `customRefundAmount = null`

Multi-cancel should stay unchanged for now unless you explicitly decide to add `reasonCode` support there.

Recommended Revision 2 decision:

- keep multi-cancel unchanged in this phase
- if needed, pass `null` and leave that API untouched

### Step 10. Update Cancellation Core Logic

Modify `CancelApptApi.cancel(...)`.

Add input:

- `String reasonCode`

Implementation order inside the method:

1. keep current cancellability and meeting checks
2. fetch appointment/payment as today
3. if not system initiated, load master row by `reasonCode`
4. validate the actor can use that row
5. validate `refundPolicy`
6. decide refund mode from `refundPolicy.type`
7. compute final refund amount
8. persist `apptCancellationReasonCode`

### Step 11. Implement Refund Decision Branches

Inside `CancelApptApi`, implement these branches:

#### Branch A. `TIME_BASED`

- run existing `cancellationHelper.calculateRefund(...)`
- keep current refund tier/percentage/calculated amount behavior
- reject `customRefundAmount`

#### Branch B. `FIXED_PERCENTAGE`

- require `refundPolicy.refundPercentage != null`
- require `refundPolicy.refundPercentage` in `[0,100]`
- require `refundPolicy.absorbPgFee != null`
- reject `customRefundAmount`
- compute final amount from `totalAmount` or `netAmount`
- preserve threshold/ineligible handling

Recommended handling of reference values:

- `calculatedRefundAmount` can still keep the legacy system-calculated reference amount
- `refundAmount` becomes the actual fixed-policy final amount

This preserves the existing "reference vs actual final" pattern already used in Revision 1.

#### Branch C. `CUSTOM_FIXED_AMOUNT`

- require staff actor
- require `customRefundAmount`
- reject patient usage
- reuse current manual override logic already implemented

### Step 12. Persist Reason Code On Cancellation Entity

Modify `createCancellationEntity(...)` logic in `CancelApptApi`.

Set:

- `entity.setApptCancellationReasonCode(reasonCode);`

Keep:

- `entity.setCancellationReason(reason);`

That preserves:

- code = controlled master reference
- reason = free-text human comment

### Step 13. Expose Reason Info In Appointment Details

Modify:

- `ApptCancellationInfo`
- `ApptDtoBuilder.buildCancellationInfo(...)`

Implementation:

1. add `reasonCode`
2. fetch the label from the master repo
3. populate `reasonLabel`

This gives frontend/history both:

- the free-text note
- the structured selected reason

### Step 14. Verify Backward Compatibility

Confirm:

- current `customRefundAmount` path still works for `CUSTOM_FIXED_AMOUNT`
- current preview refund numbers remain unchanged
- auto-cancel still works
- `AcceptPaymentApi` and post-cancel payment flow remain unchanged

---

## 11. Validation Rules To Enforce

### 11.1 Master Data Validation

- `appt_cancellation_reason_code` must be unique
- selectable rows must have valid `acrm_refund_policy`
- patient-visible rows should not use `CUSTOM_FIXED_AMOUNT` in Revision 2

### 11.2 Request Validation

- non-system cancel must provide `reasonCode`
- non-system cancel must still provide `reason`
- `customRefundAmount` only for staff
- `customRefundAmount >= 0`
- `customRefundAmount <= totalAmount`

### 11.3 Policy Validation

For `FIXED_PERCENTAGE`:

- `refundPercentage` required
- `refundPercentage` must be in `[0,100]`
- `absorbPgFee` required

### 11.4 Threshold Validation

Keep the existing current behavior:

- positive amount below minimum threshold -> cancellation succeeds, refund ineligible
- zero amount -> cancellation succeeds, no refund execution

---

## 12. Verification Checklist

### 12.1 Preview

- staff preview returns only staff-visible reasons in staff order
- patient preview returns only patient-visible reasons in patient order
- each returned reason has a valid `refundPolicy`

### 12.2 Cancel With `TIME_BASED`

- legacy refund logic is used
- `customRefundAmount` is rejected

### 12.3 Cancel With `FIXED_PERCENTAGE`

- final refund is computed from policy
- `refundPercentage = 0` works
- `refundPercentage = 100` works
- values outside `[0,100]` are rejected
- `customRefundAmount` is rejected

### 12.4 Cancel With `CUSTOM_FIXED_AMOUNT`

- staff custom refund still works
- patient cannot use it
- missing `customRefundAmount` is rejected

### 12.5 History / Details

- `appointment_cancellation.appt_cancellation_reason_code` is populated
- `ApptDetails.cancellationInfo.reasonCode` is populated
- `ApptDetails.cancellationInfo.reasonLabel` is populated

### 12.6 Regression

- normal cancel still works
- auto-cancel still works
- multi-cancel stays unchanged
- post-cancel payment acceptance still works

---

## 13. Final Decision

Implement Revision 2 by adding one new master table, one typed `ApptRefundPolicy` JSON field, one new cancellation reason code on history, and small DTO/service changes around the existing preview and cancel flow.

This is the smallest next step that:

- centralizes cancellation reasons
- enforces a few real refund rules
- preserves the current working `customRefundAmount` implementation
- stays aligned with the current entity/constants structure in this codebase
