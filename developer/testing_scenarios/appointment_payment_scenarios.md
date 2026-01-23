# Comprehensive Appointment Payment & Confirmation - Tester Guide

This document lists **all** testing scenarios for Appointment Payments. It covers happy paths, edge cases, error handling, and complex scenarios.

**Role:** Patient (unless specified otherwise)
**Goal:** Successfully book and pay for an appointment (or handle failure gracefully).

---

## 1. Happy Path: Successful Payments
These are the most common scenarios that must work 100% of the time.

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-01** | **Standard Payment (Card/UPI)** | 1. Book a slot -> Proceed to Pay.<br>2. Enter valid Card/UPI details.<br>3. Complete transaction. | 1. "Payment Successful" screen appears.<br>2. Appt Status: **Confirmed**.<br>3. Slot is blocked for others.<br>4. Confirmation SMS/Email received. |
| **TC-02** | **Physical Visit Confirmation** | 1. Select "Clinic Visit".<br>2. Pay successfully. | 1. Appt Confirmed.<br>2. **No** Video/Zoom link is generated.<br>3. Details show clinic address. |
| **TC-03** | **Online Consultation Confirmation** | 1. Select "Online/Video Consult".<br>2. Pay successfully. | 1. Appt Confirmed.<br>2. **Video Meeting Link** IS generated and visible in details.<br>3. "Join Meeting" button appears (active only at appt time). |
| **TC-04** | **Payment for "Free" Appointment** | 1. Select a slot marked as "Free" (if available in UI).<br>2. Try to proceed to payment gateway. | 1. **Should skip payment gateway**.<br>2. Directly confirm the appointment.<br>*(Note: If system asks for payment on a free slot, it is a bug).* |

---

## 2. Payment Interruptions & Recovery (Reconciliation)
Testing what happens when verification is delayed or interrupted.

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-05** | **Browser Closed Post-Payment (Auto-Recovery)** | 1. Complete payment at Bank/UPI app.<br>2. **Immediately close the browser tab** before returning to the clinic app.<br>3. Wait 2-5 minutes. | 1. User receives money deducted SMS.<br>2. **Webhook** runs in background.<br>3. Appt Status updates to **Confirmed** automatically.<br>4. User sees confirmed status upon logging back in. |
| **TC-06** | **Manual Refresh (Reconcile Button)** | 1. Complete payment.<br>2. Network disconnects, app stuck on "Processing".<br>3. Reconnect internet.<br>4. Refresh page or click "Check Status". | 1. App calls "Reconcile" API.<br>2. Status updates to **Confirmed** immediately. |
| **TC-07** | **Payment Debited but Status Pending** | 1. Payment success at bank.<br>2. App still shows "Tentative/Pay Now".<br>3. Wait for 15+ mins without refreshing. | 1. Background job/Webhook should eventually sync it.<br>2. Status becomes **Confirmed**. |
| **TC-08** | **Retry Payment after Abandonment** | 1. Open Verify OTP page on bank site.<br>2. Click Cancel/Back or close tab.<br>3. Open Appt Details again. | 1. Appt sets to "Tentative".<br>2. "Pay Now" button is still active.<br>3. User can start a **new** payment attempt. |

---

## 3. Negative Scenarios (Failures)

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-09** | **Insufficient Funds / Declined** | 1. Try to pay with empty wallet/card.<br>2. Bank declines transaction. | 1. App shows "Payment Failed".<br>2. Appt remains **Tentative**.<br>3. Slot is **not** confirmed. |
| **TC-10** | **Invalid Signature (Security)** | 1. (Technical) Intercept response and tamper with signature. | 1. System rejects request.<br>2. "Security Error" or "Verification Failed".<br>3. Appt NOT confirmed. |
| **TC-11** | **Mismatched Order ID** | 1. Open Payment Page for Appt A.<br>2. In another tab, Open Payment Page for Appt B.<br>3. Try to use Pay Session A for Appt B. | 1. System validates Order ID.<br>2. Fails with "Invalid Request" / "Order Mismatch". |

---

## 4. Cancellation & Refund Conflicts
Testing scenarios where status changes during the payment process.

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-12** | **Paying for a Cancelled Appointment** | 1. User opens Payment Page.<br>2. **Admin cancels** the appointment from backend.<br>3. User completes payment. | 1. Money Deducted.<br>2. Appt Status remains **Cancelled**.<br>3. System flags "Human Review Needed" (Refund required).<br>4. User sees "Appointment Cancelled" (and potentially "Refund Processing"). |
| **TC-13** | **Refund on Confirmed Appt (Early)** | 1. Book & Pay successfully.<br>2. Cancel appointment immediately (days before visit). | 1. Appt becomes **Cancelled**.<br>2. **Full Refund** (minus gateway charges if applicable) processed automatically. |
| **TC-14** | **Refund on Confirmed Appt (Late)** | 1. Book & Pay.<br>2. Cancel appointment 1 hour before visit. | 1. Appt becomes **Cancelled**.<br>2. **Partial Refund** (or No Refund) based on policy.<br>3. User notified of cancellation charges. |

---

## 5. Concurrency & Competition (Race Conditions)

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-15** | **Double Booking Attempt (Same Slot)** | 1. User A is on Payment Page for 10:00 AM.<br>2. User B sees 10:00 AM available and goes to Payment Page.<br>3. **User A completes payment first.**<br>4. User B completes payment 1 second later. | 1. **User A**: Gets Confirmation.<br>2. **User B**: Payment might succeed at bank, but **App rejects confirmation** ("Slot no longer available").<br>3. User B gets **auto-refund**. |
| **TC-16** | **Double Payment (Same User)** | 1. User pays on Mobile.<br>2. User pays on Desktop for same appt at same time. | 1. Only **one** payment is recorded.<br>2. Second payment is either rejected or refunded.<br>3. Status is **Confirmed**. |

---

## 6. Post-Payment Validation

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-17** | **Email/SMS Verification** | 1. Complete payment. | 1. Receive Email/SMS.<br>2. Check: Time, Doctor Name, Clinic Address/Link.<br>3. Ensure **Amount Paid** is correct in the notification. |
| **TC-18** | **Invoice Generation** | 1. Complete payment.<br>2. Check "My Appointments". | 1. Option to "Download Invoice/Receipt" should be available (if feature exists). |

---

## 7. Timeout Scenarios

| ID | Scenario | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-19** | **Slot Expiry Timeout** | 1. Select slot.<br>2. Wait on Payment Page for 15+ minutes (until temporary hold expires).<br>3. Attempt to Pay. | 1. **If slot is taken by someone else**: Payment fails/refunded.<br>2. **If slot is free**: App allows payment and re-locks slot. |
