# Cancel Appointment Frontend Integration Preview

> Scope: planning only
> Target widget: `Frontend/app/features/common/apptmgmt/cancel-appt`
> Date: March 31, 2026

## 1. Goal

Design the frontend integration for appointment cancellation so that:

- the modal loads cancellation preview immediately on open
- blocked states feel informational, not like technical failures
- patient flow stays simple and low-stress
- staff flow remains flexible and policy-driven
- refund UI is driven by backend preview data and selected reason policy
- the implementation follows existing frontend patterns already used in this widget:
  - `MobX store`
  - `DataState`
  - `ActionDialog`
  - domain service + Zod schema parsing
  - small presentational subviews

## 2. What Exists Today

Current files:

- `Frontend/app/features/common/apptmgmt/cancel-appt/view.tsx`
- `Frontend/app/features/common/apptmgmt/cancel-appt/store.ts`
- `Frontend/app/features/common/apptmgmt/cancel-appt/refund-info-view.tsx`

Current behavior:

- modal already loads preview on mount
- modal already has four high-level branches:
  - loading
  - error
  - blocked
  - form
- refund UI currently assumes a staff-only toggle between:
  - calculated
  - custom
- cancel request currently sends:
  - `reason`
  - optional `customRefundAmount`

Current gap versus backend:

1. Preview model in frontend is outdated.
   It does not include `cancellationReasons`.

2. Cancel request model in frontend is outdated.
   It does not include `reasonCode`.

3. Refund rendering is not reason-policy-driven.
   It is still driven by a local `refundMode` toggle instead of:
   - `TIME_BASED`
   - `FIXED_PERCENTAGE`
   - `CUSTOM_FIXED_AMOUNT`

4. Blocked states are too generic.
   The current blocked branch is good structurally, but it needs softer, clearer messaging for:
   - lead-time window blocked
   - meeting live / joined / started-like cases

## 3. UX Principles

### 3.1 Emotional Design

The user is already in a negative moment. They are trying to cancel something.

So the modal should feel:

- calm
- clear
- guided
- not bureaucratic
- not punishing

What this means in practice:

- patient should see fewer decisions
- staff should see more control, but only when needed
- blocked states should read as "here is what happened" instead of "you did something wrong"
- the first screen should answer:
  - can I cancel?
  - what happens to the refund?
  - what do I need to fill?

### 3.2 Blocked State Tone

Blocked state must look like an information notice, not an error page.

Use:

- soft info background
- icon with calm visual meaning
- one primary explanation
- one optional helper line about what the user can do next

Avoid:

- red danger styling unless it is a real technical failure
- generic "Something went wrong"
- raw backend text shown without curation

## 4. Target Flow

### 4.1 On Modal Open

1. Open dialog
2. Immediately call `GET /appointments/{apptId}/cancellation-preview`
3. Branch based on result:
   - loading -> show loading state
   - technical failure -> show `ComponentError`
   - business-blocked via preview payload -> show informational blocked state
   - business-blocked via known preview API error -> show informational blocked state
   - eligible -> show cancellation form

### 4.2 Preview Result Handling

#### Case A: Preview returns `allowed = false`

Treat as blocked informational state.

Examples:

- lead-time deadline already passed
- actor cannot cancel within the current time window

#### Case B: Preview API returns known business-block error

Treat as blocked informational state, not `ComponentError`.

Examples:

- meeting already live
- meeting already started / joined style restriction

#### Case C: Preview API returns unexpected failure

Treat as technical error.

Examples:

- network issue
- unknown 500
- malformed response

### 4.3 Eligible Form Flow

#### Patient

1. Load preview
2. If `cancellationReasons.length === 1`
   - auto-select that reason
   - do not render reason selector
3. If patient reasons ever become more than one
   - render selector
4. Show refund section if applicable
5. Show additional comment textarea
6. Submit:
   - `reasonCode`
   - `reason`
   - no `customRefundAmount`

#### Staff

1. Load preview
2. Auto-select first available reason from backend
3. Show reason selector
4. When reason changes, update refund panel from selected reason policy
5. Show additional comment textarea
6. If selected policy is custom-fixed-amount:
   - allow editable refund amount
7. Submit:
   - `reasonCode`
   - `reason`
   - optional `customRefundAmount`

## 5. UI State Design

## 5.1 Loading

Keep this close to current design.

```text
+--------------------------------------------------+
| Cancel Appointment                            [x]|
+--------------------------------------------------+
|                                                  |
|                  (spinner)                        |
|                                                  |
|        Checking cancellation details...          |
|                                                  |
+--------------------------------------------------+
|                            [Close disabled]      |
+--------------------------------------------------+
```

## 5.2 Blocked: Lead-Time / Window Expired

This should feel informative and respectful.

Suggested icon direction:

- `Info`
- `Clock3`
- `CalendarClock`

Not:

- `Ban` as the primary emotional signal

```text
+--------------------------------------------------+
| Cancel Appointment                            [x]|
+--------------------------------------------------+
|                                                  |
|            (soft blue/amber info icon)           |
|                                                  |
|         Cancellation is no longer available      |
|                                                  |
|  This appointment can only be cancelled at least |
|  1 hour before the scheduled start time.         |
|                                                  |
|  What you can do:                                |
|  - keep the appointment                          |
|  - contact the clinic if you still need help     |
|                                                  |
+--------------------------------------------------+
|                                      [Close]     |
+--------------------------------------------------+
```

Content rule:

- headline should be short and neutral
- body should explain:
  - what rule applied
  - what the time requirement was
  - what the user can do now

## 5.3 Blocked: Meeting Live / Joined / Started

This should feel like a session-state notice, not a failed form.

Suggested icon direction:

- `Info`
- `Video`
- `Users`

```text
+--------------------------------------------------+
| Cancel Appointment                            [x]|
+--------------------------------------------------+
|                                                  |
|             (soft blue info / video icon)        |
|                                                  |
|       Cancellation is unavailable right now      |
|                                                  |
|  This appointment cannot be cancelled because    |
|  the consultation has already started or the     |
|  meeting is currently active.                    |
|                                                  |
|  What you can do:                                |
|  - return to the appointment details             |
|  - contact the clinic if you need assistance     |
|                                                  |
+--------------------------------------------------+
|                                      [Close]     |
+--------------------------------------------------+
```

## 5.4 Patient: Eligible Flow

If only one reason is returned:

- do not render selector
- do not make user choose something obvious

```text
+--------------------------------------------------+
| Cancel Appointment                            [x]|
+--------------------------------------------------+
| We can help you cancel this appointment.         |
|                                                  |
| [Refund Summary Card]                            |
|  Amount paid:         Rs 500                     |
|  Final refund:        Rs 490                     |
|                                                  |
| Additional comments                              |
| [______________________________________________] |
| [______________________________________________] |
|                                                  |
+--------------------------------------------------+
|                    [Keep Appointment] [Cancel]   |
+--------------------------------------------------+
```

If patient ever gets multiple reasons in future:

```text
+--------------------------------------------------+
| Cancel Appointment                            [x]|
+--------------------------------------------------+
| Reason                                           |
| [Patient not available                    v ]    |
|                                                  |
| [Refund Summary Card]                            |
|                                                  |
| Additional comments                              |
| [______________________________________________] |
|                                                  |
+--------------------------------------------------+
|                    [Keep Appointment] [Cancel]   |
+--------------------------------------------------+
```

## 5.5 Staff: Eligible Flow

Staff always sees the reason selector.

```text
+--------------------------------------------------+
| Cancel Appointment                            [x]|
+--------------------------------------------------+
| Reason                                           |
| [Doctor not available                    v ]     |
|                                                  |
| Refund                                           |
| +----------------------------------------------+ |
| | Policy type changes this section dynamically | |
| +----------------------------------------------+ |
|                                                  |
| Additional comments                              |
| [______________________________________________] |
| [______________________________________________] |
|                                                  |
+--------------------------------------------------+
|                    [Keep Appointment] [Cancel]   |
+--------------------------------------------------+
```

### Staff Refund Substates

#### A. TIME_BASED

Show:

- backend-calculated refund card
- policy breakdown
- no editable amount field

```text
+----------------------------------------------+
| Refund based on cancellation policy          |
| Paid amount                  Rs 500          |
| PG fee                      -Rs 10           |
| Refund rate                 100%             |
| Final refund                Rs 490           |
+----------------------------------------------+
```

#### B. FIXED_PERCENTAGE

Show:

- read-only amount card
- reason policy explanation
- absorb PG fee vs not absorb PG fee behavior
- no editable amount field

```text
+----------------------------------------------+
| Refund for selected reason                   |
| Policy                     100% fixed refund |
| Base amount                Net / Total       |
| Final refund               Rs 500            |
+----------------------------------------------+
```

#### C. CUSTOM_FIXED_AMOUNT

Show:

- editable refund amount input
- payment context
- live breakdown of final refund and cancellation charges
- optional helper/warning if entered amount is above net amount and clinic covers difference

```text
+----------------------------------------------+
| Manual refund for selected reason            |
| Amount paid                  Rs 500          |
| Net amount                   Rs 490          |
|                                              |
| Custom refund amount                         |
| [ Rs | 250.00                            ]   |
|                                              |
| Cancellation charges          Rs 250         |
| Final refund                  Rs 250         |
+----------------------------------------------+
```

## 6. State Model Proposal

Keep the current `CancelApptStore`, but evolve it from a simple preview/refund toggle store into a preview-driven state model.

### Proposed UI States

- `loading`
- `technicalError`
- `blocked`
- `ready`
- `submitting`

### Proposed Blocked Reason Types

- `windowExpired`
- `leadTimeRestricted`
- `meetingLive`
- `meetingStarted`
- `unknownBusinessBlock`

### Proposed Store Fields

- `previewState: DataState<ApptCancellationPreview>`
- `cancelState: DataState<ApptDetails | void>`
- `selectedReasonCode: string | null`
- `commentReason: FieldState<string>`
- `customRefundAmount: FieldState<string>`
- `blockedInfo: { type, title, description, helperText, iconKind } | null`

### Proposed Derived Computeds

- `previewData`
- `canCancel`
- `isBlocked`
- `isTechnicalError`
- `visibleReasons`
- `selectedReason`
- `shouldShowReasonSelector`
- `selectedRefundPolicy`
- `refundViewMode`
- `showRefundSection`
- `showCustomRefundInput`
- `submitPayload`

## 7. Contract Alignment Required Before UI Integration

## 7.1 Frontend Domain Models

Update:

- `Frontend/app/domain/appt/models/cancellation-preview.ts`
- `Frontend/app/domain/appt/models/appt-upsert-models.ts`

Required changes:

1. Add `cancellationReasons` to preview schema.
2. Add `CancellationReasonInfo` model.
3. Add `ApptRefundPolicy` model.
4. Add `ApptRefundPolicyType` enum/model.
5. Add `reasonCode` to cancel request schema.

## 7.2 Service Layer

Keep using:

- `getCancellationPreview(apptId)`
- `cancelAppointment(apptId, req)`

But update request/response parsing to the new backend contract.

## 7.3 Error Mapping

Need one mapper in store or service-adjacent helper:

- known preview business blocks -> blocked info state
- unknown failures -> `ComponentError`

Examples:

- `Cancellation unavailable right now` + meeting-live detail -> blocked info
- generic network/server failure -> technical error

## 8. View Composition Plan

Follow the current file structure and split by responsibility instead of growing one large component.

### Keep

- `view.tsx` as dialog shell + top-level state switch
- `store.ts` as state orchestration
- `refund-info-view.tsx` as refund section renderer

### Add or Extract

- `blocked-info-view.tsx`
- `reason-selector-view.tsx`
- `reason-summary-view.tsx` if we want a non-editable single-reason label later
- refund policy subviews inside `refund-info-view.tsx`:
  - `TimeBasedRefundView`
  - `FixedPercentageRefundView`
  - `CustomFixedAmountRefundView`

## 9. Detailed Implementation Plan

### Phase 1: Contract Sync

1. Update frontend preview schema to match backend.
2. Update cancel request schema to include `reasonCode`.
3. Add reason-policy model types.

### Phase 2: Store Refactor

1. Replace local `refundMode`-first logic with `selectedReasonCode`-first logic.
2. Auto-select reason on preview load:
   - patient: auto-select only reason if one exists
   - staff: auto-select first returned reason
3. Derive refund presentation from selected reason policy.
4. Add blocked-info mapping for preview payload and known API errors.

### Phase 3: UI Refactor

1. Replace current blocked view with softer informational design.
2. Add reason selector for staff.
3. Hide patient selector when only one reason exists.
4. Keep comment textarea below refund section.
5. Render refund section dynamically by selected reason policy type.

### Phase 4: Submit Flow

1. Build payload from selected reason:
   - `reasonCode`
   - `reason`
   - optional `customRefundAmount`
2. On success:
   - keep existing success toast pattern
   - close modal
   - trigger `onAppointmentCancelled`

### Phase 5: QA Scenarios

Must verify:

1. Patient with one reason:
   - no selector shown
   - cancel works

2. Staff with multiple reasons:
   - first reason auto-selected
   - changing reason updates refund section

3. Time-based reason:
   - read-only calculated refund

4. Fixed-percentage reason:
   - read-only policy-based refund

5. Custom-fixed-amount reason:
   - editable amount
   - validation enforced

6. Lead-time blocked preview:
   - informational blocked card
   - no confirm button

7. Meeting-live blocked preview error:
   - informational blocked card
   - not `ComponentError`

8. Network failure:
   - `ComponentError` with retry

## 10. Recommended First Build Slice

Implement in this order:

1. domain model updates
2. store refactor for selected reason + reason policy
3. blocked-state mapper
4. patient flow with hidden selector when only one reason
5. staff selector + policy-driven refund rendering
6. visual polish and copy refinement

## 11. Final Recommendation

Do not start with pixel polish.

Start by making the modal state machine correct:

- preview-driven
- reason-driven
- policy-driven
- blocked-state aware

Once that is correct, the existing dialog structure is already good enough to evolve without fighting the codebase.
