# Problem: Create Email Template — Group 3 (Expired + Integration Validation)

## Scope

1. Create 1 email template for appointment expiration notification
2. Validate all 6 templates integrate correctly with existing services (end-to-end check)
3. Ensure `appt-completed-patient` directory is created (missing from filesystem)

---

## Prerequisites

Read the following files before starting:

- `core-problem.md` — for variable name reference and template design pattern
- `src/main/resources/templates/email/account-created-patient/content.html` — reference HTML structure
- `src/main/resources/templates/email/shared/footer.html` — shared footer
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/notification/models/ApptExpiredPatientDto.java` — Expired DTO
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/lifecycle/services/ApptExpirationApi.java` — Service that sends the notification

---

## Step 1: Create `appt-expired-patient` template

### Context
- **When sent**: After `ApptExpirationApi.expire()` completes — when a confirmed appointment passes its end time without being completed (no-show)
- **DTO used**: `ApptExpiredPatientDto`
- **How DTO is passed**:
  ```java
  var expiredDto = notificationDtoMapper.buildExpiredPatientDto(appt, patient, staff, doctor);
  emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIL_APPT_EXPIRED_PATIENT, expiredDto);
  ```

### Available Variables

`ApptExpiredPatientDto` only wraps `ApptBaseNotificationDto` via `@NestedNotificationObject baseNotificationDto`. All base variables are available:

| Variable | Type | Description |
|---|---|---|
| `${facilityName}` | String | Facility name |
| `${patientFullName}` | String | Patient full name |
| `${doctorFullName}` | String | Doctor full name |
| `${doctorSpecialization}` | String | Doctor specialization |
| `${apptDate}` | String | Appointment date |
| `${apptTime}` | String | Appointment time |
| `${patientApptLink}` | String | Link to appointment details |
| `${supportPhoneNumbers}` | List\<String\> | Support phone numbers |
| (all other base fields) | ... | ... |

> [!NOTE]
> This is the simplest template — it just wraps the base DTO with no additional fields.

### 1.1 Create subject.txt

**File**: `src/main/resources/templates/email/appt-expired-patient/subject.txt`

```
Missed Appointment - [[${facilityName}]]
```

### 1.2 Create content.html

**File**: `src/main/resources/templates/email/appt-expired-patient/content.html`

**Content requirements** (from client spec):
- Greeting: "Dear [Patient Name],"
- "We noticed you missed your appointment with Dr. [Doctor Name] on [Date]."
- "To reschedule, call us at [supportPhoneNumbers]."
- CTA button: "Reschedule Appointment" (link to patientApptLink or facility website)
- Shared footer

**Template content:**

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Missed Appointment</title>
</head>
<body style="margin: 0; padding: 0; background-color: #ffffff; font-family: Arial, Helvetica, sans-serif;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color: #ffffff;">
    <tr>
      <td align="center" style="padding: 24px 16px;">
        <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="background-color: #ffffff; border: 1px solid #d4d4d4;">

          <!-- Body Content -->
          <tr>
            <td style="padding: 24px 28px;">
              <p style="margin: 0 0 14px 0; color: #333333; font-size: 15px; line-height: 1.5;">
                Dear <strong th:text="${patientFullName}">Patient Name</strong>,
              </p>

              <p style="margin: 0 0 14px 0; color: #333333; font-size: 15px; line-height: 1.5;">
                We noticed you missed your appointment with Dr. <strong th:text="${doctorFullName}">Doctor Name</strong> 
                on <strong th:text="${apptDate}">Date</strong>.
              </p>

              <p style="margin: 0 0 14px 0; color: #555555; font-size: 14px; line-height: 1.5;">
                We understand things come up. If you'd like to reschedule, please don't hesitate to reach out.
              </p>

              <!-- CTA Button -->
              <table role="presentation" width="100%" cellpadding="0" cellspacing="0">
                <tr>
                  <td align="left" style="padding: 6px 0;">
                    <a th:href="${patientApptLink}" href="#" 
                       style="display: inline-block; padding: 10px 20px; background-color: #2563eb; color: #ffffff; text-decoration: none; font-size: 14px; font-weight: 600;">
                      View Appointment
                    </a>
                  </td>
                </tr>
              </table>

              <p style="margin: 14px 0 0 0; color: #555555; font-size: 14px; line-height: 1.5;">
                <span th:if="${supportPhoneNumbers != null and !supportPhoneNumbers.empty}">
                  To reschedule, call us at <strong th:text="${#strings.listJoin(supportPhoneNumbers, ', ')}">+91 9876543210</strong>.
                </span>
              </p>
            </td>
          </tr>

          <!-- Footer -->
          [[#include:shared/footer]]

        </table>
      </td>
    </tr>
  </table>
</body>
</html>
```

---

## Step 2: Integration Validation

After ALL templates from Group 1, Group 2, and Group 3 are created, validate the following:

### 2.1 Verify Template Files Exist

All 6 template directories must have both files:

```
src/main/resources/templates/email/
├── appt-created-patient/
│   ├── content.html    ← Must exist
│   └── subject.txt     ← Must exist
├── appt-confirmed-patient/
│   ├── content.html    ← Must exist
│   └── subject.txt     ← Must exist
├── appt-cancelled-patient/
│   ├── content.html    ← Must exist
│   └── subject.txt     ← Must exist
├── appt-rescheduled-patient/
│   ├── content.html    ← Must exist
│   └── subject.txt     ← Must exist
├── appt-expired-patient/
│   ├── content.html    ← Must exist
│   └── subject.txt     ← Must exist
└── appt-completed-patient/   ← DIR must be CREATED
    ├── content.html    ← Must exist
    └── subject.txt     ← Must exist
```

### 2.2 Verify Template Keys Match Directories

Check that `ApptTemplateKeys.java` keys match the directory names:

| Constant | Value | Directory |
|---|---|---|
| `EMAIL_APPT_CREATED_PATIENT` | `"appt-created-patient"` | ✅ exists |
| `EMAIL_APPT_CONFIRMED_PATIENT` | `"appt-confirmed-patient"` | ✅ exists |
| `EMAIL_APPT_CANCELLED_PATIENT` | `"appt-cancelled-patient"` | ✅ exists |
| `EMAIL_APPT_COMPLETED_PATIENT` | `"appt-completed-patient"` | ⚠️ dir must be created |
| `EMAIL_APPT_RESCHEDULED_PATIENT` | `"appt-rescheduled-patient"` | ✅ exists |
| `EMAIL_APPT_EXPIRED_PATIENT` | `"appt-expired-patient"` | ✅ exists |

### 2.3 Verify Service → DTO → Template Flow

| Service | DTO Passed to EmailSender | Template Key | Variables Used |
|---|---|---|---|
| `CreateApptService` (TENTATIVE) | `ApptBaseNotificationDto` | `appt-created-patient` | base + hold info + payment |
| `CreateApptService` (CONFIRMED/free) | `ApptBaseNotificationDto` | `appt-confirmed-patient` | base + payment txn |
| `AcceptPaymentApi` | `ApptBaseNotificationDto` | `appt-confirmed-patient` | base + payment txn |
| `CancelApptApi` | `ApptCancelledPatientDto` | `appt-cancelled-patient` | base + cancel fields |
| `RescheduleApptService` | `ApptRescheduledPatientDto` | `appt-rescheduled-patient` | base + old dates + reason |
| `CompleteApptApi` | `ApptBaseNotificationDto` | `appt-completed-patient` | base only |
| `ApptExpirationApi` | `ApptExpiredPatientDto` | `appt-expired-patient` | base only (wrapped) |

### 2.4 Compile Test

Run a build to ensure no Thymeleaf template resolution errors:

```bash
mvn compile -q
```

> [!WARNING]
> Thymeleaf template errors will only be caught at runtime, not compile time. 
> To fully validate, you would need to run the application and trigger each notification.
> At minimum, ensure the build succeeds and all template files are syntactically valid HTML.

---

## Step 3: No DTO/Mapper Changes Needed

After thorough analysis of the codebase:

### DTOs — No Changes Required
- `ApptBaseNotificationDto.java` — ✅ Complete, has all necessary fields
- `ApptCancelledPatientDto.java` — ✅ Complete, has isAutoCancelled, cancelledByUserType, cancellationReason, isPaymentReceived
- `ApptRescheduledPatientDto.java` — ✅ Complete, has oldApptDate, oldApptTime, rescheduledByUserType, rescheduleReason
- `ApptExpiredPatientDto.java` — ✅ Complete, wraps base DTO

### Mapper — No Changes Required
- `ApptNotificationDtoMapper.java` — ✅ Complete, has all build methods:
  - `buildBaseDto()` — for created/confirmed/completed templates
  - `buildCancelledPatientDto()` — for cancelled template
  - `buildRescheduledPatientDto()` — for rescheduled template
  - `buildExpiredPatientDto()` — for expired template

### Services — No Changes Required
All services already:
- ✅ Build the correct DTOs via `notificationDtoMapper`
- ✅ Call `emailSender.sendEmailFromTemplate(...)` with correct template keys
- ✅ Check notification channel configuration
- ✅ Send notifications asynchronously via post-commit hooks

> [!TIP]
> The entire backend integration is already done. The ONLY missing piece is the HTML templates themselves.

---

## Verification Checklist for This Plan

- [ ] `appt-expired-patient/content.html` created with correct Thymeleaf syntax
- [ ] `appt-expired-patient/subject.txt` created
- [ ] All 6 template directories verified to have both files
- [ ] `appt-completed-patient/` directory created (if not by Group 1)
- [ ] Template keys in `ApptTemplateKeys.java` match directory names
- [ ] Build succeeds (`mvn compile`)

---

## DTO → Template Variable Mapping for Expired

```
ApptExpiredPatientDto:
  baseNotificationDto (ApptBaseNotificationDto) → @NestedNotificationObject → flattened
    base (NotificationBaseDto) → facilityName, supportPhoneNumbers, supportEmailLabel,
                                  supportEmailLink, facilityWebsiteLabel, facilityWebsiteLink, currentYear
    apptId, patientFullName, doctorFullName, doctorSpecialization
    apptDate, apptTime
    isFreeAppointment, totalAmount, totalAmountDisplay
    paymentTransactionId, paymentLink
    patientApptLink, staffApptLink
    patientJoinMeetingLink, staffJoinMeetingLink
    holdExpiresMinutes, holdExpiresDateTime
```
