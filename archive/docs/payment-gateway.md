## The "Two-Listener" Concurrency Problem

### 1. The Necessity of Webhooks (The Safety Net)
We cannot rely solely on the user's browser to confirm a payment.
*   **Scenario:** A user pays successfully, BUT:
    *   A network error occurs immediately after.
    *   The user accidentally closes the tab or refreshes the page.
    *   A backend error occurs (e.g., JSON parsing error, database length error) during the browser's request.
*   **Consequence:** The "Client-Side" request fails. We lose the Payment ID. The user's money is gone, but our database still says `PENDING`.
*   **Solution:** We must implement a **Webhook Listener** (Server-to-Server) as a failsafe. This ensures the order status is updated even if the user's browser disconnects or crashes.

### 2. The Resulting Problem: Concurrency (The Race Condition)
By adding the Webhook listener, we now have **two** sources trying to update the same order. If both arrive successfully, they create a race condition.

**Timing Scenario:**
*   **Time T1 (Payment Success):** User successfully completes payment on Razorpay.
*   **Time T2 (The Race Begins):**
    *   **Source A (Client):** The User's browser redirects and calls our `confirmPayment` API.
    *   **Source B (Webhook):** Razorpay's server asynchronously fires the `payment.captured` webhook to our backend.
*   **Time T3 (The Collision):** Both requests hit our application server at the **exact same time**.
    *   Thread A (Client) checks Database: "Status is `PENDING`". *Logic: Proceed.*
    *   Thread B (Webhook) checks Database: "Status is `PENDING`". *Logic: Proceed.*
*   **Time T4 (Double Execution):**
    *   Thread A marks status `CONFIRMED`, creates a Meeting ID, and sends an Email.
    *   Thread B marks status `CONFIRMED`, creates *another* Meeting ID, and sends *another* Email.


**The Failure Result:**
*   **Duplicate Notifications:** User receives multiple SMS and Email confirmations.
*   **Data Corruption:** Duplicate rows in the `Meeting` table or `Transaction` table.

## Problem 2: The "User-Only" Approach & Scheduler Trap

### 1. The Scenario (Ignoring Webhooks)
To avoid Problem 1, we decide to **disable webhooks** and rely solely on the user to confirm the payment via browser redirect or a manual "Sync Payment" button.

### 2. The Dependency Failure (The "False Expiration")
*   **Context:** We often run a cleanup scheduler to free up slots for "Pending" appointments that are older than 15 minutes.
*   **Scenario:**
    *   User pays successfully at minute 14.
    *   Network/Redirect delay occurs.
    *   **Minute 15 (Scheduler):** The cleanup job sees the appointment is still "Pending" and marks it `EXPIRED` or `CANCELLED` to free the slot for others.
    *   **Minute 16 (User):** User finally lands on the success page or clicks "Sync".
*   **Result:** **Money Paid, Slot Lost.** The system rejects the confirmation because the appointment is already cancelled. We now have to process a manual refund or awkwardly un-cancel the appointment if the slot hasn't been taken.

### 3. The Scheduler Fix... Recreates the Problem
To fix the "stuck data" issue, we write a **Scheduler (Cron Job)** to check pending orders every 5 minutes.
*   **Time T1:** The Scheduler wakes up to sync Order #123.
*   **Time T2:** The User finally clicks the "Sync Status" button at the exact same moment.
*   **Time T3 (The Collision):**
    *   Thread A (Scheduler) checks DB -> "Pending" -> Confirms.
    *   Thread B (User Button) checks DB -> "Pending" -> Confirms.
*   **Conclusion:** We have **recreated the exact same Race Condition** (Scheduler vs User) while adding the extra engineering effort of building and maintaining a background job system. We cannot escape concurrency handling.


