# Appointment Configuration Keys – Tester Documentation

## Overview

This document describes all **appointment-related configuration keys** used in the system.
These configurations are **facility-level**, fetched via `ConfigService`, and control:

* Booking & rescheduling rules
* Cancellation policies
* Slot holding behavior
* Refund calculation
* Email notifications & templates

If a configuration is **not present**, the system falls back to the **default value** mentioned below.

---

## 1. Booking Window Constraints

Controls **when appointments can be booked or rescheduled**.

---

### 1.1 `appointments.booking-min-advance-minutes`

**Description:**
Minimum time (in minutes) before appointment start that a **new booking** is allowed.

**Default Value:** `30`

**Example:**
If current time is **10:00 AM** and this value is `30`, the earliest bookable slot starts at **10:30 AM**.

---

### 1.2 `appointments.reschedule-min-advance-minutes`

**Description:**
Minimum time (in minutes) before appointment start that a **reschedule** is allowed.

**Default Value:** `0`

**Example:**
If set to `60`, an appointment scheduled at **3:00 PM** cannot be rescheduled after **2:00 PM**.

---

### 1.3 `appointments.max-future-booking-days`

**Description:**
Maximum number of days into the future an appointment can be booked.

**Default Value:** `7`

**Example:**
If today is **1st Jan**, appointments can be booked up to **8th Jan** (inclusive).

---

## 2. Action Lead Times (Reschedule & Cancel Rules)

Defines **how close to the appointment time** rescheduling or cancellation is allowed.

---

### 2.1 `appointments.staff-reschedule-min-lead-time-minutes`

**Description:**
Minimum lead time required for **staff** to reschedule an appointment.

**Default Value:** `0`

**Example:**
Staff can reschedule even **5 minutes before** appointment start.

---

### 2.2 `appointments.staff-cancel-min-lead-time-minutes`

**Description:**
Minimum lead time required for **staff** to cancel an appointment.

**Default Value:** `0`

**Example:**
Staff can cancel an appointment **at any time**, including just before start.

---

### 2.3 `appointments.patient-cancel-min-lead-time-minutes`

**Description:**
Minimum notice required for **patients** to cancel an appointment.

**Default Value:** `120` (2 hours)

**Example:**
For a **4:00 PM** appointment, patient cancellation is blocked after **2:00 PM**.

---

## 3. Slot Management

Controls **temporary slot reservation behavior**.

---

### 3.1 `appointments.slot-hold-duration-minutes`

**Description:**
Duration for which a slot is held for **tentative appointments** (e.g., pending payment).

**Default Value:** `15`

**Example:**
If payment is not completed within **15 minutes**, the slot becomes available again.

---

## 4. Refund Configuration

Defines **refund eligibility and calculation rules**.

---

### 4.1 `appointments.full-refund-window-minutes`

**Description:**
Time window before appointment start during which **full refund** is applicable.

**Default Value:** `1440` (24 hours)

**Example:**
Cancelling **more than 24 hours** before appointment → **100% refund**.

---

### 4.2 `appointments.partial-refund-percentage`

**Description:**
Refund percentage applied when cancellation happens **after full refund window**.

**Default Value:** `50`

**Example:**
Appointment fee = ₹1000
Refund = 50% → ₹500

---

### 4.3 `appointments.staff-can-edit-refund`

**Description:**
Whether staff can **manually override** the system-calculated refund.

**Default Value:** `true`

**Example:**
Staff can adjust refund from ₹500 to ₹700 if required.

---

## 5. Email Notification Configuration

Controls **whether email notifications are sent** for appointment events.

---

### 5.1 `appointments.email-notify-on-create`

**Description:**
Send email when appointment is **created**.

**Default Value:** `true`

**Example:**
Patient receives an email immediately after booking.

---

### 5.2 `appointments.email-notify-on-confirm`

**Description:**
Send email when appointment is **confirmed**.

**Default Value:** `true`

**Example:**
Patient receives confirmation email after payment or staff confirmation.

---

### 5.3 `appointments.email-notify-on-reschedule`

**Description:**
Send email when appointment is **rescheduled**.

**Default Value:** `true`

**Example:**
Patient and doctor receive updated date/time email.

---

### 5.4 `appointments.email-notify-on-cancel`

**Description:**
Send email when appointment is **cancelled**.

**Default Value:** `true`

**Example:**
Cancellation email with refund details is sent.

---

## 6. Email Template Configuration (DB Override)

These keys allow **custom email templates** to be configured in DB.
If not configured, system falls back to **default file-based templates**.

---

### 6.1 Patient Email Templates

| Configuration Key                                 | Description                   |
| ------------------------------------------------- | ----------------------------- |
| `appointments.email-template.created-patient`     | Appointment created email     |
| `appointments.email-template.confirmed-patient`   | Appointment confirmed email   |
| `appointments.email-template.rescheduled-patient` | Appointment rescheduled email |
| `appointments.email-template.cancelled-patient`   | Appointment cancelled email   |

**Example:**
DB value = `APPT_CREATED_PATIENT_V2` → system uses this template.

---

### 6.2 Doctor Email Templates

| Configuration Key                                | Description                   |
| ------------------------------------------------ | ----------------------------- |
| `appointments.email-template.created-doctor`     | Notify doctor on creation     |
| `appointments.email-template.confirmed-doctor`   | Notify doctor on confirmation |
| `appointments.email-template.rescheduled-doctor` | Notify doctor on reschedule   |
| `appointments.email-template.cancelled-doctor`   | Notify doctor on cancellation |

**Example:**
Doctor receives customized cancellation email from DB-configured template.

---

## Important Notes for Testers

* All configurations are **facility-specific**
* Missing configuration → **default value is applied**
* Negative values for advance/lead times → **system throws error**
* Booking date limits are based on **server local date**
* Email template keys are optional and override defaults only if present

---