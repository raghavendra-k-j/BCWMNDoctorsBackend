# Problem: Create Email Templates — Group 1 (Created, Confirmed, Completed)

## Scope

Create 3 email templates for appointment lifecycle events sent to **patients**:

1. **appt-created-patient** — Booking confirmation (TENTATIVE, pending payment)
2. **appt-confirmed-patient** — Payment confirmed / free appointment confirmed
3. **appt-completed-patient** — Appointment completed (visit done)

---

## Prerequisites

Read the following files before starting:

- `core-problem.md` — for variable name reference and template design pattern
- `src/main/resources/templates/email/account-created-patient/content.html` — reference HTML structure
- `src/main/resources/templates/email/shared/footer.html` — shared footer (use `[[#include:shared/footer]]`)

---

## Step 1: Create `appt-created-patient` template

### Context
- **When sent**: After `CreateApptService.createAppt()` when appointment is in **TENTATIVE** status (paid appointment awaiting payment)
- **DTO used**: `ApptBaseNotificationDto` (passed directly)
- **Key variables available**: ALL base appointment variables including `holdExpiresMinutes`, `holdExpiresDateTime`, `paymentLink`, `patientApptLink`, `isFreeAppointment`, `totalAmountDisplay`

### 1.1 Create subject.txt

**File**: `src/main/resources/templates/email/appt-created-patient/subject.txt`

```
Appointment Confirmation - [[${facilityName}]]
```

### 1.2 Create content.html

**File**: `src/main/resources/templates/email/appt-created-patient/content.html`

**Content requirements** (from client spec):
- Greeting: "Dear [Patient Name],"
- Main text: "Your appointment with Dr. [Doctor Name] is confirmed for [Date] at [Time]."
- Show hold expiration info: "Please complete payment within [X] minutes (by [DateTime]) to secure your booking."
  - Only show if `holdExpiresMinutes` is not null (TENTATIVE status)
- Payment CTA button: "Complete Payment" linking to `${paymentLink}`
  - Only show if `isFreeAppointment` is false
- Amount info: "Amount: [totalAmountDisplay]"
  - Only show if `isFreeAppointment` is false
- Meeting link info: "Meeting link: [link]" — show only if `patientJoinMeetingLink` is not null (for online visits)
- Appointment link: "View appointment details: [patientApptLink]"  
- Contact info: "For rescheduling or cancellations, contact [supportPhoneNumbers]"
- Use shared footer: `[[#include:shared/footer]]`

**Thymeleaf conditional patterns to use:**

```html
<!-- Hold expiration (only for TENTATIVE) -->
<span th:if="${holdExpiresMinutes != null}">
  Please complete payment within <strong th:text="${holdExpiresMinutes}">30</strong> minutes 
  (by <strong th:text="${holdExpiresDateTime}">10 Mar, 2026 11:00 AM</strong>) to secure your booking.
</span>

<!-- Payment section (only for paid appointments) -->
<th:block th:if="${!isFreeAppointment}">
  <!-- payment CTA and amount -->
</th:block>

<!-- Meeting link (only for online visits) -->
<span th:if="${patientJoinMeetingLink != null}">
  Meeting link: <a th:href="${patientJoinMeetingLink}">Join Meeting</a>. 
  Please join a few minutes early and keep prior reports handy.
</span>
```

### Template Structure

Follow the exact HTML structure from `account-created-patient/content.html`:

```
DOCTYPE → html → head (charset, viewport, title) → body
  └── Outer table (100%, white bg)
       └── td (align center, padding 24px 16px)
            └── Inner table (width 600, border 1px solid #d4d4d4)
                 ├── tr > td (padding 24px 28px)  ← Body content
                 └── [[#include:shared/footer]]   ← Footer
```

**Styles to use:**
- Greeting paragraph: `margin: 0 0 14px 0; color: #333333; font-size: 15px; line-height: 1.5;`
- Body paragraphs: `margin: 0 0 14px 0; color: #555555; font-size: 14px; line-height: 1.5;`
- CTA button: `display: inline-block; padding: 10px 20px; background-color: #2563eb; color: #ffffff; text-decoration: none; font-size: 14px; font-weight: 600;`
- Links: `color: #2563eb; text-decoration: none;`

---

## Step 2: Create `appt-confirmed-patient` template

### Context
- **When sent**: After payment is received (`CreateApptService` for free appointments, `AcceptPaymentApi` for paid)
- **DTO used**: `ApptBaseNotificationDto` (passed directly)
- **Key variables**: ALL base including `paymentTransactionId`, `totalAmountDisplay`, `patientJoinMeetingLink`, `patientApptLink`

### 2.1 Create subject.txt

**File**: `src/main/resources/templates/email/appt-confirmed-patient/subject.txt`

```
Payment received – [[${paymentTransactionId}]]
```

> [!IMPORTANT]
> For free appointments, `paymentTransactionId` will be null. The subject line needs to handle this.
> Use: `Appointment Confirmed - [[${facilityName}]]` as a fallback.
> However, looking at Thymeleaf subject.txt capability — the subject is a simple text, not an HTML template. 
> **Decision**: Use a simpler subject that works for both cases:

```
Appointment Confirmed – [[${facilityName}]]
```

### 2.2 Create content.html

**File**: `src/main/resources/templates/email/appt-confirmed-patient/content.html`

**Content requirements** (from client spec):
- Greeting: "Dear [Patient Name],"
- For paid appointment: "Your payment of [Amount] for the appointment with Dr. [Doctor Name] on [Date] at [Time] has been received successfully."
  - Show if `isFreeAppointment` is false AND `paymentTransactionId` is not null
  - "Transaction ID: [paymentTransactionId]. Your appointment is confirmed."
- For free appointment: "Your appointment with Dr. [Doctor Name] on [Date] at [Time] is confirmed."
  - Show if `isFreeAppointment` is true
- Meeting link section (for online visits):
  - Show if `patientJoinMeetingLink` is not null
  - "Meeting link: [link]. Please join a few minutes early and keep prior reports handy."
- Appointment link: "View appointment details: [patientApptLink]"
- Contact info: "For rescheduling or cancellations, contact [supportPhoneNumbers]"
- Shared footer

**Conditional logic:**
```html
<!-- Paid appointment confirmation -->
<th:block th:if="${!isFreeAppointment}">
  <p>Your payment of <strong th:text="${totalAmountDisplay}">₹500</strong> 
     for the appointment with Dr. <strong th:text="${doctorFullName}">Doctor Name</strong> 
     on <strong th:text="${apptDate}">Date</strong> at <strong th:text="${apptTime}">Time</strong> 
     has been received successfully.</p>
  <p th:if="${paymentTransactionId != null}">
    Transaction ID: <strong th:text="${paymentTransactionId}">TXN123</strong>. 
    Your appointment is confirmed.
  </p>
</th:block>

<!-- Free appointment confirmation -->
<th:block th:if="${isFreeAppointment}">
  <p>Your appointment with Dr. <strong th:text="${doctorFullName}">Doctor Name</strong> 
     on <strong th:text="${apptDate}">Date</strong> at <strong th:text="${apptTime}">Time</strong> 
     is confirmed.</p>
</th:block>
```

---

## Step 3: Create `appt-completed-patient` template

### Context
- **When sent**: After `CompleteApptApi.completeInternal()` marks appointment as COMPLETED
- **DTO used**: `ApptBaseNotificationDto` (passed directly)
- **Key variables**: Basic appointment info (patientFullName, doctorFullName, apptDate, apptTime, facilityName)
- **Directory**: `appt-completed-patient/` — **MUST BE CREATED** (does not exist yet)

### 3.1 Create directory + subject.txt

**File**: `src/main/resources/templates/email/appt-completed-patient/subject.txt`

```
Appointment Completed – [[${facilityName}]]
```

### 3.2 Create content.html

**File**: `src/main/resources/templates/email/appt-completed-patient/content.html`

**Content requirements** (no client spec — derive from context):
- Greeting: "Dear [Patient Name],"
- Main text: "Your appointment with Dr. [Doctor Name] on [Date] at [Time] has been completed."
- "Thank you for visiting [Facility Name]. We hope you had a good experience."
- Link: "View your appointment summary: [patientApptLink]"
- Contact info with support phone numbers
- Shared footer

> [!NOTE]
> The client spec did not include a "completed" template, but the codebase already references it in `CompleteApptApi.java` and `ApptTemplateKeys.java`. Create a reasonable template for this.

---

## Verification Checklist

After creating all 3 templates:

- [ ] Each template directory has both `content.html` and `subject.txt`
- [ ] All HTML templates use `xmlns:th="http://www.thymeleaf.org"` in the `<html>` tag
- [ ] All templates use `[[#include:shared/footer]]` for the footer
- [ ] All Thymeleaf variable names match the DTO field names exactly (camelCase)
- [ ] Conditional sections use `th:if` / `th:unless` properly for nullable fields
- [ ] No inline CSS classes (email clients don't support `<style>` blocks) — all styles are inline
- [ ] Template structure matches existing templates (600px table, same padding, font styling)
- [ ] Subject.txt uses `[[${variableName}]]` syntax (not `th:text`)

---

## DTO → Template Variable Mapping Quick Reference

For these 3 templates, the DTO is `ApptBaseNotificationDto` (and its nested `NotificationBaseDto`). The `@NestedNotificationObject` and `@EmailParam` annotations flatten everything to top-level context variables:

```
ApptBaseNotificationDto:
  base (NotificationBaseDto) → facilityName, facilityWebsiteLabel, facilityWebsiteLink,
                               supportEmailLabel, supportEmailLink, supportPhoneNumbers, currentYear
  apptId
  patientFullName
  doctorFullName
  doctorSpecialization
  apptDate
  apptTime
  holdExpiresMinutes
  holdExpiresDateTime
  isFreeAppointment
  totalAmount
  totalAmountDisplay
  paymentTransactionId
  paymentLink
  patientApptLink
  staffApptLink
  patientJoinMeetingLink
  staffJoinMeetingLink
```
