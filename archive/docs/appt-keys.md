# Appointment Configuration Properties

## Booking Limits

### Minimum Booking Lead Time
**Definition**: The minimum buffer time required before booking a new appointment slot. This prevents booking a slot that is starting almost immediately.

**Default**: 30 Minutes

**Example**:
Minimum Booking Lead Time = 30 Minutes
Current Time = 10:00 AM
The 10:00 AM slot is not available; the earliest bookable slot is 10:30 AM.

### Minimum Reschedule Lead Time
**Definition**: The minimum buffer time required when choosing a new slot during rescheduling. This prevents users from moving an appointment to a slot that starts immediately.

**Default**: 30 Minutes

**Example**:
Minimum Reschedule Lead Time = 30 Minutes
Current Time = 2:00 PM
A user can not reschedule an appointment to a slot that starts before 2:30 PM.

### Maximum Future Booking Window
**Definition**: The maximum number of days in the future for which appointments can be scheduled.

**Default**: 7 Days

**Example**:
Maximum Future Booking Window = 7 Days
Today = Jan 1st
Patients can schedule appointments up to Jan 8th.

## Action Cut-off Times

### Staff Reschedule Cut-off
**Definition**: The minimum time remaining before an appointment starts during which staff can still reschedule it.

**Default**: 15 Minutes

**Example**:
Staff Reschedule Cut-off = 15 Minutes
Appointment Time = 4:00 PM
Staff cannot reschedule this appointment after 3:45 PM.

### Patient Reschedule Cut-off
**Definition**: The minimum time remaining before an appointment starts during which a patient can still reschedule it.

**Default**: 60 Minutes

**Example**:
Patient Reschedule Cut-off = 60 Minutes
Appointment Time = 4:00 PM
Patients cannot reschedule this appointment after 3:00 PM.

### Staff Cancel Cut-off
**Definition**: The minimum time remaining before an appointment starts during which staff can still cancel it.

**Default**: 15 Minutes

**Example**:
Staff Cancel Cut-off = 15 Minutes
Appointment Time = 5:00 PM
Staff cannot cancel this appointment after 4:45 PM.

### Patient Cancel Cut-off
**Definition**: The minimum time remaining before an appointment starts during which a patient can still cancel it.

**Default**: 120 Minutes

**Example**:
Patient Cancel Cut-off = 120 Minutes
Appointment Time = 5:00 PM
Patients cannot cancel this appointment after 3:00 PM.

## Slot Management

### Slot Hold Duration
**Definition**: The duration a slot remains temporarily reserved while the user proceeds with payment.

**Default**: 15 Minutes

**Example**:
Slot selected at 9:00 AM. If payment is not completed, the slot releases at 9:15 AM.

## Refunds

### Early Refund Percentage
**Definition**: The percentage of the amount refunded if the appointment is cancelled early (before the cutoff time).

**Default**: 100%

**Example**:
100% means the user gets a full refund (excluding payment gateway charges).

### Late Refund Percentage
**Definition**: The percentage of the amount refunded if the appointment is cancelled late (after the cutoff time).

**Default**: 50%

**Example**:
50% means the user gets half of their payment back (excluding payment gateway charges).

### Early Refund Cutoff
**Definition**: The time threshold before an appointment that distinguishes an early cancellation from a late cancellation.

**Default**: 1440 Minutes (24 Hours)

**Example**:
Cutoff = 24 Hours. Cancelling 25 hours before is 'Early'. Cancelling 23 hours before is 'Late'.