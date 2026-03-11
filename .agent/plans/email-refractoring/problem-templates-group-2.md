# Problem: Create Email Templates — Group 2 (Cancelled + Rescheduled)

## Scope

Create 2 email templates for appointment lifecycle events sent to **patients**:

1. **appt-cancelled-patient** — Appointment cancelled (by hospital/patient/system)
2. **appt-rescheduled-patient** — Appointment rescheduled to a new time

These templates use **extended DTOs** (not just the base DTO), so the variable context is richer.

---

## Prerequisites

Read the following files before starting:

- `core-problem.md` — for variable name reference and template design pattern
- `src/main/resources/templates/email/account-created-patient/content.html` — reference HTML structure
- `src/main/resources/templates/email/shared/footer.html` — shared footer
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/notification/models/ApptCancelledPatientDto.java` — Cancelled DTO
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/notification/models/ApptRescheduledPatientDto.java` — Rescheduled DTO
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/notification/models/ApptBaseNotificationDto.java` — Base DTO

---

## Step 1: Create `appt-cancelled-patient` template

### Context
- **When sent**: After `CancelApptApi.cancel()` completes
- **DTO used**: `ApptCancelledPatientDto`
- **How DTO is passed**: `emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIL_APPT_CANCELLED_PATIENT, cancellationDto)`
- **Service code** (line 421-428 of `CancelApptApi.java`):
  ```java
  var cancellationDto = notificationDtoMapper.buildCancelledPatientDto(
      appt, patient, staff, doctor,
      isSystemInitiated, cancelledByUserType, cancellationReason, isPaymentReceived);
  emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIL_APPT_CANCELLED_PATIENT, cancellationDto);
  ```

### Available Variables

All variables from `ApptBaseNotificationDto` (through `@NestedNotificationObject baseNotificationDto`) **PLUS**:

| Variable | Type | Description | Nullable |
|---|---|---|---|
| `${isAutoCancelled}` | Boolean | System-initiated cancellation (TENTATIVE timeout) | No |
| `${cancelledByUserType}` | String | "STAFF" or "PATIENT" (null if auto) | Yes |
| `${cancellationReason}` | String | Reason provided by user | Yes |
| `${isPaymentReceived}` | Boolean | Whether payment was already received | No |

> [!IMPORTANT]
> There are 3 cancellation scenarios to handle:
> 1. **Auto-cancelled** (system): `isAutoCancelled=true`, `cancelledByUserType=null`, `cancellationReason=null`
> 2. **Cancelled by staff**: `isAutoCancelled=false`, `cancelledByUserType="STAFF"`, reason provided
> 3. **Cancelled by patient**: `isAutoCancelled=false`, `cancelledByUserType="PATIENT"`, reason provided

### 1.1 Create subject.txt

**File**: `src/main/resources/templates/email/appt-cancelled-patient/subject.txt`

```
Appointment Cancelled - [[${facilityName}]]
```

### 1.2 Create content.html

**File**: `src/main/resources/templates/email/appt-cancelled-patient/content.html`

**Content requirements** (from client spec, combined for hospital + patient cancellation):

The template must handle all 3 scenarios:

#### Scenario A: Cancelled by Hospital/Staff
- Greeting: "Dear [Patient Name],"
- "We regret to inform you that your appointment with Dr. [Doctor Name] on [Date] at [Time] has been cancelled by the hospital."
- If cancellation reason exists: "Reason: [cancellationReason]"
- "To reschedule, please contact us at [supportPhoneNumbers]."
- If payment was received: "Any payment made will be refunded as per our refund policy."

#### Scenario B: Cancelled by Patient  
- Greeting: "Dear [Patient Name],"
- "Your appointment with Dr. [Doctor Name] on [Date] at [Time] has been cancelled as per your request."
- If cancellation reason exists: "Reason: [cancellationReason]"  
- "If you wish to reschedule, please contact us at [supportPhoneNumbers]."
- If payment was received: "Any payment made will be refunded as per our refund policy."

#### Scenario C: Auto-cancelled (system)
- Greeting: "Dear [Patient Name],"
- "Your appointment with Dr. [Doctor Name] on [Date] at [Time] has been automatically cancelled as the payment was not completed within the required time."
- "To rebook, please visit [patientApptLink] or contact us at [supportPhoneNumbers]."

**Thymeleaf conditional logic:**

```html
<!-- Auto-cancelled scenario -->
<th:block th:if="${isAutoCancelled}">
  <p>Your appointment with Dr. <strong th:text="${doctorFullName}">Doctor</strong> 
     on <strong th:text="${apptDate}">Date</strong> at <strong th:text="${apptTime}">Time</strong> 
     has been automatically cancelled as the payment was not completed within the required time.</p>
</th:block>

<!-- Manually cancelled by staff -->
<th:block th:if="${!isAutoCancelled and cancelledByUserType == 'STAFF'}">
  <p>We regret to inform you that your appointment with Dr. <strong th:text="${doctorFullName}">Doctor</strong> 
     on <strong th:text="${apptDate}">Date</strong> at <strong th:text="${apptTime}">Time</strong> 
     has been cancelled by the hospital.</p>
</th:block>

<!-- Cancelled by patient -->
<th:block th:if="${!isAutoCancelled and cancelledByUserType == 'PATIENT'}">
  <p>Your appointment with Dr. <strong th:text="${doctorFullName}">Doctor</strong> 
     on <strong th:text="${apptDate}">Date</strong> at <strong th:text="${apptTime}">Time</strong> 
     has been cancelled as per your request.</p>
</th:block>

<!-- Cancellation reason (not shown for auto-cancelled) -->
<p th:if="${cancellationReason != null and !isAutoCancelled}">
  Reason: <span th:text="${cancellationReason}">Reason text</span>
</p>

<!-- Refund notice -->
<p th:if="${isPaymentReceived}">
  Any payment made will be refunded as per our refund policy.
</p>
```

### Template HTML Structure

Follow the exact structure from existing templates:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Appointment Cancelled</title>
</head>
<body style="margin: 0; padding: 0; background-color: #ffffff; font-family: Arial, Helvetica, sans-serif;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background-color: #ffffff;">
    <tr>
      <td align="center" style="padding: 24px 16px;">
        <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="background-color: #ffffff; border: 1px solid #d4d4d4;">

          <!-- Body Content -->
          <tr>
            <td style="padding: 24px 28px;">
              <!-- Greeting + content paragraphs here -->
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

### Style Constants
- Greeting: `margin: 0 0 14px 0; color: #333333; font-size: 15px; line-height: 1.5;`
- Body: `margin: 0 0 14px 0; color: #555555; font-size: 14px; line-height: 1.5;`
- CTA button: `display: inline-block; padding: 10px 20px; background-color: #2563eb; color: #ffffff; text-decoration: none; font-size: 14px; font-weight: 600;`
- Links: `color: #2563eb; text-decoration: none;`

---

## Step 2: Create `appt-rescheduled-patient` template

### Context
- **When sent**: After `RescheduleApptService.rescheduleAppt()` completes
- **DTO used**: `ApptRescheduledPatientDto`
- **How DTO is passed**: 
  ```java
  ApptRescheduledPatientDto rescheduledDto = notificationDtoMapper.buildRescheduledPatientDto(
      appt, patient, newStaff, doctorEntity, oldSlot, meetingDto, userType, rescheduleReason);
  emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIL_APPT_RESCHEDULED_PATIENT, rescheduledDto);
  ```

### Available Variables

All variables from `ApptBaseNotificationDto` (through `@NestedNotificationObject appt`) **PLUS**:

| Variable | Type | Description | Nullable |
|---|---|---|---|
| `${oldApptDate}` | String | Previous appointment date | No |
| `${oldApptTime}` | String | Previous appointment time | No |
| `${rescheduledByUserType}` | String | "STAFF" or "PATIENT" | No |
| `${rescheduleReason}` | String | Reason for reschedule | Yes |

> [!NOTE]
> The nested `appt` field contains the **NEW** appointment details (new date, time, doctor).
> The `oldApptDate` and `oldApptTime` are the **PREVIOUS** appointment details.
> So: `${apptDate}` = new date, `${oldApptDate}` = old date.

### 2.1 Create subject.txt

**File**: `src/main/resources/templates/email/appt-rescheduled-patient/subject.txt`

```
Appointment Rescheduled – [[${facilityName}]]
```

### 2.2 Create content.html

**File**: `src/main/resources/templates/email/appt-rescheduled-patient/content.html`

**Content requirements** (from client spec):
- Greeting: "Dear [Patient Name],"
- "Your appointment with Dr. [Doctor Name] has been rescheduled."
- Old schedule: "Previous: [OldDate] at [OldTime]"
- New schedule: "New: [NewDate] at [NewTime]"
- If reschedule reason exists: "Reason: [rescheduleReason]"
- Meeting link line (if online visit): "Meeting link: [patientJoinMeetingLink]. Please join a few minutes early."
  - Only show if `patientJoinMeetingLink` is not null
- Contact: "For any queries, call [supportPhoneNumbers]."
- CTA button: "View Appointment" linking to `${patientApptLink}`
- Shared footer

**Thymeleaf template logic:**

```html
<!-- Greeting -->
<p style="...">Dear <strong th:text="${patientFullName}">Patient Name</strong>,</p>

<!-- Main text -->
<p style="...">
  Your appointment with Dr. <strong th:text="${doctorFullName}">Doctor Name</strong> has been rescheduled.
</p>

<!-- Schedule comparison -->
<table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="margin: 0 0 14px 0;">
  <tr>
    <td style="padding: 8px 12px; background-color: #fef2f2; border-left: 3px solid #ef4444;">
      <span style="color: #991b1b; font-size: 13px;">Previous:</span><br/>
      <strong style="color: #333333; font-size: 14px;">
        <span th:text="${oldApptDate}">Old Date</span> at <span th:text="${oldApptTime}">Old Time</span>
      </strong>
    </td>
  </tr>
  <tr>
    <td style="padding: 8px 12px; background-color: #f0fdf4; border-left: 3px solid #22c55e;">
      <span style="color: #166534; font-size: 13px;">New:</span><br/>
      <strong style="color: #333333; font-size: 14px;">
        <span th:text="${apptDate}">New Date</span> at <span th:text="${apptTime}">New Time</span>
      </strong>
    </td>
  </tr>
</table>

<!-- Reschedule reason -->
<p th:if="${rescheduleReason != null}" style="...">
  Reason: <span th:text="${rescheduleReason}">Reason text</span>
</p>

<!-- Meeting link (online only) -->
<p th:if="${patientJoinMeetingLink != null}" style="...">
  Meeting link: <a th:href="${patientJoinMeetingLink}" style="color: #2563eb; text-decoration: none;">Join Meeting</a>.
  Please join a few minutes early and keep prior reports handy.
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

<!-- Contact -->
<p style="...">
  <span th:if="${supportPhoneNumbers != null and !supportPhoneNumbers.empty}">
    For any queries, call us at <strong th:text="${#strings.listJoin(supportPhoneNumbers, ', ')}">+91 9876543210</strong>.
  </span>
</p>
```

---

## Verification Checklist

After creating both templates:

- [ ] Each template directory has both `content.html` and `subject.txt`
- [ ] All HTML templates use `xmlns:th="http://www.thymeleaf.org"` in the `<html>` tag
- [ ] All templates use `[[#include:shared/footer]]` for the footer
- [ ] All Thymeleaf variable names match the DTO field names exactly (camelCase)
- [ ] Cancelled template handles all 3 scenarios: auto-cancelled, staff, patient
- [ ] Cancelled template conditionally shows refund info only when `isPaymentReceived` is true
- [ ] Rescheduled template shows both old and new dates/times
- [ ] Rescheduled template shows meeting link only when `patientJoinMeetingLink` is not null
- [ ] No inline CSS classes — all styles are inline
- [ ] Structure matches existing templates (600px inner table, same padding, same font styling)
- [ ] Subject.txt uses `[[${variableName}]]` syntax (not `th:text`)

---

## DTO → Template Variable Mapping

### `ApptCancelledPatientDto`
```
ApptCancelledPatientDto:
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
  isAutoCancelled         ← Boolean
  cancelledByUserType     ← String (nullable: "STAFF" or "PATIENT")
  cancellationReason      ← String (nullable)
  isPaymentReceived       ← Boolean
```

### `ApptRescheduledPatientDto`
```
ApptRescheduledPatientDto:
  appt (ApptBaseNotificationDto) → @NestedNotificationObject → flattened
    base (NotificationBaseDto) → [same as above]
    [same base fields as above - but these reflect NEW appointment details]
  oldApptDate             ← String (formatted old date)
  oldApptTime             ← String (formatted old time)
  rescheduledByUserType   ← String ("STAFF" or "PATIENT")
  rescheduleReason        ← String (nullable)
```
