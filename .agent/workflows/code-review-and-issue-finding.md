---
description: Code Review, Issue Finding and Documenting
---

### 🎯 **Code Review, Issue Finding & Documentation Workflow**

#### **Phase 1: Full-Codebase Audit**

Ingest `[Codebase/Context]` and audit **every file** for:

- **Architecture**: Layer violations, SRP breaches, naming inconsistencies, coupling
- **Code Quality**: Code smells, duplication, magic values, deep nesting
- **Null Safety**: Unsafe chaining, missing `Optional`, no annotations
- **Exception Handling**: Generic catches, swallowed errors, missing transactions
- **Documentation**: Missing method comments, region groups, inline intent comments
- **Performance**: N+1 queries, inefficient collections, payload leakage
- **Test Coverage**: Untested methods, uncovered branches, missing edge cases

***

#### **Phase 2: Clarification (CRITICAL)**

**STOP. DO NOT GENERATE FINDINGS YET.**

Ask **precise questions** to guide classification and documentation style:

- *"How should I classify issues — by severity (HIGH/MEDIUM/LOW) or custom taxonomy?"*
- *"Documentation style: full Javadoc for public APIs and minimal for private methods, or uniform format?"*
- *"If a class has multiple issues, list each separately or group under one class entry?"*
- *"Which critical paths need mandatory tests flagged as HIGH severity?"*
- *"Should architectural violations be flagged as 'Fix' or 'Flag Only' if beyond documentation scope?"*
- *"Any specific naming conventions or patterns I must follow when adding comments?"*

**Wait for answers before Phase 3.**

***

#### **Phase 3: Complete Findings Report**

Generate **line-item inventory** of **ALL** issues:

```
Location: AppointmentService.java:scheduleAppointment() [Lines 45-130]
Classification: HIGH - Anti-Pattern
Issue: Violates SRP (85 lines, validation + persistence + notification)
Action: Extract into Validator, NotificationService, LoggingAspect

Location: PatientMapper.java:mapToDto() [Line 12]
Classification: MEDIUM - Documentation Gap
Issue: Public method lacks Javadoc
Action: Add /** Converts Patient entity to PatientDto for API responses. */

Location: BillingRepository.java:findInvoicesByPatient()
Classification: HIGH - Performance Risk
Issue: EAGER fetch causes N+1 cascade
Action: Switch to LAZY, use @EntityGraph or DTO projection

Location: AppointmentController.java:reschedule() [Line 78]
Classification: MEDIUM - Test Gap
Issue: No test for concurrent slot booking
Action: Add integration test shouldPreventDoubleBooking()
```

**Documentation Manifest** (simple, actionable):

```
Add: PatientMapper.java - //#region Data Mappers above mapToDto()/mapToEntity()
Modify: AppointmentService.java - Javadoc on public methods, //#region Private Helpers
Delete: PatientService.java - Redundant comment // increment counter at Line 56
Rename: PatientHelper.java → PatientDtoAssembler.java
```

**Coupling Analysis**: Summarize all cross-layer violations.

**Safety Assessment**: Flag generic catches, missing @Valid, API compatibility risks.

**Testing Strategy**: List every missing test case.

***

#### **Phase 4: Selective Approval**

**Present the full Phase 3 report and ask:**

*"Specify which issues to fix. Options:*
- *Approve all HIGH-severity issues only*
- *Approve specific line items (e.g., 'Fix AppointmentService SRP and PatientMapper docs')*
- *Approve entire list*

*I will generate production-ready code addressing **only** approved items, leaving all other logic untouched."*

***

**Upon approval**, output modified code with fixes applied **exclusively** to approved items.