# Email Templates Documentation

## Overview
All email templates are located in `static/messaging-channel/email-templates/` and use **Thymeleaf** syntax for dynamic content.

---

## Common Variables Used Across Templates

| Variable | Type | Description | Example |
|-----------|------|-------------|----------|
| `${facilityName}` | String | Facility/Clinic name | "WMN Healthcare" |
| `${facilityEmail}` | String | Support email | "support@clinic.com" |
| `${facilityPhone}` | String | Support phone | "+91 98765 43210" |
| `${patientName}` | String | Patient's full name | "John Doe" |
| `${doctorName}` | String | Doctor's full name | "Dr. Sarah Smith" |
| `${appointmentDate}` | String | Formatted appointment date | "Thursday, 16 January 2026" |
| `${startTime}` | String | Appointment start time | "10:30 AM" |
| `${endTime}` | String | Appointment end time | "11:00 AM" |
| `${consultationMode}` | String | "Online Consultation" or "Offline Consultation" | |
| `${appointmentLink}` | URL | Link to view appointment details | "https://..." |
| `${isOnline}` | Boolean | `true` if online consultation | true/false |

---

## 1. Appointment Created - Patient

**Folder:** `appointment-created-patient/`

**Subject:** `Appointment Booked - Action Required \| [[${facilityName}]]`

**Purpose:** Sent to patient when appointment is created (TENTATIVE status, payment pending)

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${holdExpiryNote}` | Hold expiry message (e.g., "Complete payment before 10:45 AM") |
| `${totalAmount}` | Payment amount (e.g., "Rs. 500") |
| `${paymentLink}` | URL for payment page |
| `${branchName}` | Branch name (offline only) |
| `${branchAddress}` | Branch address (offline only) |

**Conditional Logic:**
```html
<!-- Online consultation -->
<div th:if="${isOnline}" class="info-box">
    <p>Meeting link will be sent after payment</p>
</div>

<!-- Offline consultation -->
<div th:if="${!isOnline}" class="info-box">
    <p>Visit Location</p>
    <p th:text="${branchName}">Branch</p>
    <p th:text="${branchAddress}">Address</p>
</div>
```

**Key Features:**
- Blue header (#3B82F6)
- Amber alert box for payment action required
- "Pay Now" button (amber) + "View Appointment" button (outline)

---

## 2. Appointment Created - Doctor

**Folder:** `appointment-created-doctor/`

**Subject:** `New Appointment Scheduled \| [[${facilityName}]]`

**Purpose:** Sent to doctor when new appointment is scheduled (TENTATIVE or CONFIRMED)

**Template-Specific Variables:** None (uses common variables only)

**Conditional Logic:** None

**Key Features:**
- Blue header (#3B82F6)
- Sky blue info box indicating "Payment Pending"
- Appointment details box
- Single "View Appointment" button

---

## 3. Appointment Confirmed (Paid) - Patient

**Folder:** `appointment-confirmed-paid-patient/`

**Subject:** `Appointment Confirmed \| [[${facilityName}]]`

**Purpose:** Sent to patient when paid appointment is confirmed after successful payment

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${totalAmount}` | Payment amount received |
| `${meetingLink}` | Meeting link URL (online only) |
| `${branchName}` | Branch name (offline only) |
| `${branchAddress}` | Branch address (offline only) |

**Conditional Logic:**
```html
<!-- Online consultation -->
<div th:if="${isOnline}" class="meeting-box">
    <p>Online Consultation</p>
    <a th:href="${meetingLink}" class="meeting-button">Join Meeting</a>
</div>

<!-- Offline consultation -->
<div th:if="${!isOnline}" class="location-box">
    <p>Visit Location</p>
    <p th:text="${branchName}">Branch</p>
    <p th:text="${branchAddress}">Address</p>
</div>
```

**Key Features:**
- Blue header (#3B82F6)
- Green success box with payment confirmation
- Green appointment details box
- Meeting link (online) OR location (offline)
- Single "View Appointment" button

---

## 4. Appointment Confirmed (Paid) - Doctor

**Folder:** `appointment-confirmed-paid-doctor/`

**Subject:** `Appointment Confirmed \| [[${facilityName}]]`

**Purpose:** Sent to doctor when paid appointment is confirmed after patient payment

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${totalAmount}` | Payment amount received |

**Conditional Logic:** None

**Key Features:**
- Blue header (#3B82F6)
- Green success box with payment confirmation
- Green appointment details box
- Single "View Appointment" button

---

## 5. Appointment Confirmed (Free) - Patient

**Folder:** `appointment-confirmed-free-patient/`

**Subject:** `Appointment Confirmed \| [[${facilityName}]]`

**Purpose:** Sent to patient when free appointment is confirmed immediately at creation

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${meetingLink}` | Meeting link URL (online only) |
| `${branchName}` | Branch name (offline only) |
| `${branchAddress}` | Branch address (offline only) |

**Conditional Logic:**
```html
<!-- Online consultation -->
<div th:if="${isOnline}" class="meeting-box">
    <a th:href="${meetingLink}" class="meeting-button">Join Meeting</a>
</div>

<!-- Offline consultation -->
<div th:if="${!isOnline}" class="location-box">
    <p>Visit Location</p>
</div>
```

**Key Features:**
- Blue header (#3B82F6)
- Green success box
- Green appointment details box
- Meeting link or location based on mode
- Single "View Appointment" button

---

## 6. Appointment Confirmed (Free) - Doctor

**Folder:** `appointment-confirmed-free-doctor/`

**Subject:** `Appointment Confirmed \| [[${facilityName}]]`

**Purpose:** Sent to doctor when free appointment is confirmed immediately

**Template-Specific Variables:** None (uses common variables only)

**Conditional Logic:** None

**Key Features:**
- Blue header (#3B82F6)
- Green success box
- Green appointment details box
- Single "View Appointment" button

---

## 7. Appointment Rescheduled - Patient

**Folder:** `appointment-rescheduled-patient/`

**Subject:** `Appointment Rescheduled \| [[${facilityName}]]`

**Purpose:** Sent to patient when appointment is rescheduled

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${oldDoctorName}` | Previous doctor's name |
| `${newDoctorName}` | New doctor's name |
| `${oldAppointmentDate}` | Previous appointment date |
| `${oldStartTime}` | Previous start time |
| `${oldEndTime}` | Previous end time |
| `${newAppointmentDate}` | New appointment date |
| `${newStartTime}` | New start time |
| `${newEndTime}` | New end time |
| `${meetingLink}` | Meeting link URL (online only) |
| `${branchName}` | Branch name (offline only) |
| `${branchAddress}` | Branch address (offline only) |

**Conditional Logic:**
```html
<!-- Doctor changed -->
<div th:if="${oldDoctorName != newDoctorName}" class="doctor-change-box">
    <p>Doctor Changed</p>
</div>

<!-- Online consultation -->
<div th:if="${isOnline}" class="meeting-box">
    <a th:href="${meetingLink}" class="meeting-button">Join Meeting</a>
</div>

<!-- Offline consultation -->
<div th:if="${!isOnline}" class="location-box">
    <p>Visit Location</p>
</div>
```

**Key Features:**
- Blue header (#3B82F6)
- New appointment box (green)
- Doctor change notification (conditional)
- Meeting link OR location based on mode
- "View Appointment" button

---

## 8. Appointment Rescheduled - New Doctor

**Folder:** `appointment-rescheduled-new-doctor/`

**Subject:** `Appointment Rescheduled \| [[${facilityName}]]`

**Purpose:** Sent to new doctor when appointment is rescheduled to them (or same doctor with time change)

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${oldDoctorName}` | Previous doctor's name |
| `${newDoctorName}` | New doctor's name |
| `${oldAppointmentDate}` | Previous appointment date |
| `${oldStartTime}` | Previous start time |
| `${oldEndTime}` | Previous end time |
| `${newAppointmentDate}` | New appointment date |
| `${newStartTime}` | New start time |
| `${newEndTime}` | New end time |

**Conditional Logic:**
```html
<!-- Doctor changed -->
<div th:if="${oldDoctorName != newDoctorName}" class="info-box">
    <p>Patient Transferred</p>
</div>

<!-- Time only changed (same doctor) -->
<div th:if="${oldDoctorName == newDoctorName}" class="info-box">
    <p>Time Changed</p>
</div>
```

**Key Features:**
- Blue header (#3B82F6)
- Sky blue info box for patient transfer or time change
- Schedule comparison (old vs new)
- Green new appointment box
- Single "View Appointment" button

---

## 9. Appointment Rescheduled - Old Doctor

**Folder:** `appointment-rescheduled-old-doctor/`

**Subject:** `Appointment Cancelled \| [[${facilityName}]]`

**Purpose:** Sent to old doctor when patient transfers to different doctor

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${oldDoctorName}` | Old doctor's name |
| `${newDoctorName}` | New doctor's name |
| `${oldAppointmentDate}` | Previous appointment date |
| `${oldStartTime}` | Previous start time |
| `${oldEndTime}` | Previous end time |
| `${newAppointmentDate}` | New appointment date |
| `${newStartTime}` | New start time |
| `${newEndTime}` | New end time |
| `${patientId}` | Patient ID |

**Conditional Logic:** None

**Key Features:**
- Red header (#EF4444) - "Appointment Cancelled"
- Red alert box for patient transferred
- Cancelled appointment details box
- Blue transfer box with new appointment details

---

## 10. Appointment Cancelled - Patient

**Folder:** `appointment-cancelled-patient/`

**Subject:** `Appointment Cancelled \| [[${facilityName}]]`

**Purpose:** Sent to patient when appointment is cancelled

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${cancellationReason}` | Optional reason for cancellation |

**Conditional Logic:**
```html
<!-- Reason provided -->
<p class="alert-text" th:if="${cancellationReason}">
    Reason: <span th:text="${cancellationReason}">Reason</span>
</p>

<!-- No reason provided -->
<p class="alert-text" th:if="${!cancellationReason}">
    Generic cancellation message
</p>
```

**Key Features:**
- Red header (#EF4444)
- Red alert box
- Cancelled appointment details box
- Support contact in footer

---

## 11. Appointment Cancelled - Doctor

**Folder:** `appointment-cancelled-doctor/`

**Subject:** `Appointment Cancelled \| [[${facilityName}]]`

**Purpose:** Sent to doctor when patient's appointment is cancelled

**Template-Specific Variables:**
| Variable | Description |
|----------|-------------|
| `${cancellationReason}` | Optional reason for cancellation |

**Conditional Logic:**
```html
<!-- Reason provided -->
<p class="alert-text" th:if="${cancellationReason}">
    Reason: <span th:text="${cancellationReason}">Reason</span>
</p>

<!-- No reason provided -->
<p class="alert-text" th:if="${!cancellationReason}">
    This appointment has been cancelled. Your schedule is now available.
</p>
```

**Key Features:**
- Red header (#EF4444)
- Red alert box
- Cancelled appointment details box
- Simple footer (no support contact)

---

## 12. Appointment Completed - Patient

**Folder:** `appointment-completed-patient/`

**Subject:** `Appointment Completed \| [[${facilityName}]]`

**Purpose:** Sent to patient when appointment consultation is completed

**Template-Specific Variables:** None (uses common variables only)

**Conditional Logic:** None

**Key Features:**
- Green header (#22C55E)
- Green success box with "Consultation Completed"
- Gray details box with appointment info
- Support contact in footer

---

## 13. Appointment Completed - Doctor

**Folder:** `appointment-completed-doctor/`

**Subject:** `Appointment Completed \| [[${facilityName}]]`

**Purpose:** Sent to doctor when appointment consultation is completed

**Template-Specific Variables:** None (uses common variables only)

**Conditional Logic:** None

**Key Features:**
- Green header (#22C55E)
- Green success box with "Consultation Completed"
- Gray details box with appointment info
- Simple footer (no support contact)

---

## Color Scheme Reference

| Color | Hex | Usage |
|--------|------|--------|
| Primary Blue | `#3B82F6` | Headers, buttons, appointment boxes (created/pending) |
| Primary Soft | `#EFF6FF` | Highlight backgrounds |
| Primary Dark | `#2563EB` | Button hover |
| Success Green | `#22C55E` | Headers (confirmed/completed), success boxes, appointment boxes (confirmed) |
| Success Soft | `#F0FDF4` | Success box backgrounds |
| Warning Amber | `#F59E0B` | Alert boxes (payment required), "Pay Now" button |
| Warning Soft | `#FFFBEB` | Warning box backgrounds |
| Error Red | `#EF4444` | Headers (cancelled), alert boxes (cancelled) |
| Error Soft | `#FEF2F2` | Cancelled box backgrounds |
| Info Sky | `#0EA5E9` | Info boxes, "Join Meeting" button |
| Info Soft | `#F0F9FF` | Info/meeting/location box backgrounds |
| Footer Dark | `#334155` | Footer background |

---

## Template Selection Guide

| Trigger | Patient Template | Doctor Template |
|---------|-----------------|-----------------|
| Appointment created (payment pending) | `appointment-created-patient` | `appointment-created-doctor` |
| Payment confirmed (paid) | `appointment-confirmed-paid-patient` | `appointment-confirmed-paid-doctor` |
| Appointment confirmed (free) | `appointment-confirmed-free-patient` | `appointment-confirmed-free-doctor` |
| Appointment rescheduled | `appointment-rescheduled-patient` | `appointment-rescheduled-new-doctor` OR `appointment-rescheduled-old-doctor` |
| Appointment cancelled | `appointment-cancelled-patient` | `appointment-cancelled-doctor` |
| Appointment completed | `appointment-completed-patient` | `appointment-completed-doctor` |
