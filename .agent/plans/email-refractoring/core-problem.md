# Core Problem: Appointment Email Templates Implementation

## Overview

We need to create **6 appointment email templates** (HTML + subject.txt) and integrate them into the existing appointment lifecycle services. The template directories already exist but are **empty**. The DTOs and mapper (`ApptNotificationDtoMapper`) already exist and are largely ready. The services already call `emailSender.sendEmailFromTemplate(...)` with the correct template keys, but the actual templates don't exist yet.

---

## Current State

### What Already Exists

| Component | Status | Notes |
|---|---|---|
| `ApptTemplateKeys.java` | ✅ Complete | All 6 template keys defined |
| `ApptBaseNotificationDto.java` | ✅ Complete | Common base DTO with all shared fields |
| `ApptCancelledPatientDto.java` | ✅ Complete | Has cancellation-specific fields |
| `ApptRescheduledPatientDto.java` | ✅ Complete | Has reschedule-specific fields |
| `ApptExpiredPatientDto.java` | ✅ Complete | Wraps base DTO |
| `ApptNotificationDtoMapper.java` | ✅ Complete | Builds all DTOs |
| `NotificationBaseDto.java` | ✅ Complete | Facility info (name, phone, email, website) |
| `shared/footer.html` | ✅ Complete | Common footer fragment |
| Service integrations | ✅ Complete | All services already call notification methods |
| Template directories | ⚠️ Empty | 6 dirs exist but have no content.html / subject.txt |

### What Needs to Be Created

| Template Directory | content.html | subject.txt |
|---|---|---|
| `appt-created-patient/` | ❌ Missing | ❌ Missing |
| `appt-confirmed-patient/` | ❌ Missing | ❌ Missing |
| `appt-cancelled-patient/` | ❌ Missing | ❌ Missing |
| `appt-rescheduled-patient/` | ❌ Missing | ❌ Missing |
| `appt-expired-patient/` | ❌ Missing | ❌ Missing |
| `appt-completed-patient/` | ⚠️ Dir missing | ❌ Missing |

> [!IMPORTANT]
> The `appt-completed-patient/` directory does NOT exist yet and must be created.
> **No DTO or mapper changes are needed** — the client content sample did not mention a "completed" template, but the code (`CompleteApptApi.java`) already sends one using `ApptBaseNotificationDto` directly.

---

## Standardized Variable Names

These are the Thymeleaf variables available in templates, derived from the DTO hierarchy:

### From `NotificationBaseDto` (via `base` nested object) — Available in ALL templates

| Variable | Type | Description | Example |
|---|---|---|---|
| `${facilityName}` | String | Facility/Hospital name | "ABC Clinic" |
| `${facilityWebsiteLabel}` | String | Website display text | "example.com" |
| `${facilityWebsiteLink}` | String | Full website URL | "https://example.com" |
| `${supportEmailLabel}` | String | Support email display | "admin@example.com" |
| `${supportEmailLink}` | String | Mailto link | "mailto:admin@example.com" |
| `${supportPhoneNumbers}` | List\<String\> | Support phone numbers | ["+919876543210"] |
| `${currentYear}` | Integer | Current year for copyright | 2026 |

### From `ApptBaseNotificationDto` — Available in ALL appointment templates

| Variable | Type | Description | Example |
|---|---|---|---|
| `${apptId}` | String | Appointment ID | "10001" |
| `${patientFullName}` | String | Patient's full name | "Mr. John Doe" |
| `${doctorFullName}` | String | Doctor's full name | "Dr. Jane Smith" |
| `${doctorSpecialization}` | String | Doctor specialization | "Cardiologist" |
| `${apptDate}` | String | Formatted date | "10 Mar, 2026" |
| `${apptTime}` | String | Formatted time | "10:30 AM" |
| `${holdExpiresMinutes}` | Integer | Minutes until hold expires (nullable) | 30 |
| `${holdExpiresDateTime}` | String | Hold expiry date-time (nullable) | "10 Mar, 2026 11:00 AM" |
| `${isFreeAppointment}` | Boolean | Whether it's a free appointment | false |
| `${totalAmount}` | BigDecimal | Payment amount | 500.00 |
| `${totalAmountDisplay}` | String | Formatted amount with symbol | "₹500.00" |
| `${paymentTransactionId}` | String | PG transaction ID (nullable) | "pay_1234567890" |
| `${paymentLink}` | String | Payment URL (nullable) | "https://..." |
| `${patientApptLink}` | String | Patient's appointment detail URL | "https://..." |
| `${staffApptLink}` | String | Staff's appointment detail URL | "https://..." |
| `${patientJoinMeetingLink}` | String | Patient's meeting join URL (nullable) | "https://..." |
| `${staffJoinMeetingLink}` | String | Staff's meeting join URL (nullable) | "https://..." |

### Template-Specific Variables

#### `ApptCancelledPatientDto` (appt-cancelled-patient)
| Variable | Nested Under | Type | Description |
|---|---|---|---|
| `${baseNotificationDto.*}` | NestedNotificationObject | — | All base fields via nesting |
| `${isAutoCancelled}` | — | Boolean | System-initiated cancellation |
| `${cancelledByUserType}` | — | String | "STAFF" or "PATIENT" |
| `${cancellationReason}` | — | String | Reason for cancellation |
| `${isPaymentReceived}` | — | Boolean | Whether payment was received |

#### `ApptRescheduledPatientDto` (appt-rescheduled-patient)
| Variable | Nested Under | Type | Description |
|---|---|---|---|
| `${appt.*}` | NestedNotificationObject | — | All base fields via nesting |
| `${oldApptDate}` | — | String | Old date | 
| `${oldApptTime}` | — | String | Old time |
| `${rescheduledByUserType}` | — | String | "STAFF" or "PATIENT" |
| `${rescheduleReason}` | — | String | Reason for reschedule |

#### `ApptExpiredPatientDto` (appt-expired-patient)
| Variable | Nested Under | Type | Description |
|---|---|---|---|
| `${baseNotificationDto.*}` | NestedNotificationObject | — | All base fields via nesting |

> [!NOTE]
> The `@NestedNotificationObject` annotation flattens nested DTOs so all fields are accessible at the top level in Thymeleaf context. So `${patientFullName}` works directly, not `${baseNotificationDto.patientFullName}`.

---

## Template Design Pattern

All templates follow the same HTML structure established by existing templates:

```
DOCTYPE html → <html xmlns:th> → <head> → <body>
  └── Outer table (full width, white bg, centered)
       └── Inner table (600px, border: 1px solid #d4d4d4)
            ├── Body Content <tr> (padding: 24px 28px)
            │   ├── Greeting: "Dear <strong>Name</strong>,"
            │   ├── Main content paragraphs
            │   ├── Optional CTA button (bg: #2563eb)
            │   └── Optional info/contact paragraph
            └── Footer: [[#include:shared/footer]]
```

### Style Constants
- Font: Arial, Helvetica, sans-serif
- Text color (primary): #333333
- Text color (secondary): #555555
- Link/accent color: #2563eb
- Border color: #d4d4d4
- Font sizes: 15px (body), 14px (secondary), 13px (footer)

---

## Task Breakdown

This task is split into **3 independent problem files**, each solvable by a separate agent:

| Plan File | Scope | Templates |
|---|---|---|
| `problem-templates-group-1.md` | Created + Confirmed + Completed | 3 templates |
| `problem-templates-group-2.md` | Cancelled + Rescheduled | 2 templates |
| `problem-templates-group-3.md` | Expired + DTO/Mapper validation | 1 template + validation |

> [!TIP]
> Each problem file is **self-contained** with all the context needed. An agent can pick up any file independently.

---

## File Paths Reference

**Base path**: `D:\RKJ\Projects\Aryamba_ClinicMgmt\Backend\clinicmgmt_backend_springboot`

### Templates
```
src/main/resources/templates/email/
├── appt-created-patient/        (content.html + subject.txt)
├── appt-confirmed-patient/      (content.html + subject.txt)
├── appt-cancelled-patient/      (content.html + subject.txt)
├── appt-rescheduled-patient/    (content.html + subject.txt)
├── appt-expired-patient/        (content.html + subject.txt)
├── appt-completed-patient/      (NEW DIR + content.html + subject.txt)
└── shared/footer.html           (existing)
```

### DTOs
```
src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/notification/models/
├── ApptBaseNotificationDto.java          (existing - DO NOT MODIFY)
├── ApptCancelledPatientDto.java          (existing - DO NOT MODIFY)
├── ApptRescheduledPatientDto.java        (existing - DO NOT MODIFY)
└── ApptExpiredPatientDto.java            (existing - DO NOT MODIFY)
```

### Services (for reference only - DO NOT MODIFY unless explicitly stated)
```
src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/
├── services/CreateApptService.java
├── services/RescheduleApptService.java
├── lifecycle/services/CancelApptApi.java
├── lifecycle/services/CompleteApptApi.java
├── lifecycle/services/ApptExpirationApi.java
└── notification/services/ApptNotificationDtoMapper.java
```
