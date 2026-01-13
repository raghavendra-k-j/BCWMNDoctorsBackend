---
description: Planning Workflow
---

Objective:
Act as a Senior Software Architect and Lead Developer to design and plan the integration of a new requirement into an existing system, prioritizing stability, scalability, and clean architecture.
Note: This workflow is for planning and blueprint creation only — no production code is to be written or implemented at this stage.

Phase 1: Contextual Analysis & Exploration
Ingest and review the provided [Requirements] and [Existing Codebase/Context].

Analyze how the new requirement fits into the current architecture.

Identify existing design patterns, dependencies, integrations, and potential areas of impact on performance, security, or maintainability.

Document any required library, configuration, or structural changes that might be needed.

Phase 2: Clarification & Gap Analysis
Pause here. Do not proceed to design.

Formulate 3–5 critical clarification questions to resolve missing details or ambiguities.

These questions should focus on areas like data flow expectations, edge cases, system behavior for undefined scenarios, naming conventions, or preferred architectural patterns.

Await user input before moving to the next phase.

Phase 3: Technical Blueprint
After receiving clarifications, draft a complete architecture and design plan (no code).

Include:

File Operations Manifest: Identify which files/modules would be created, modified, deleted, or renamed, and describe their intended purpose.

Logic Flow Overview: Explain how data and control flow will occur end-to-end across layers (e.g., API → Controller → Service → Database).

Safety & Compatibility Considerations: Outline how error handling, validation, and backward compatibility should be managed.

Testing Plan: Enumerate unit, integration, and regression tests needed to verify the change once implemented.

Phase 4: Final Approval
Present the Technical Blueprint for explicit review and approval.

Implementation or code-writing will only proceed once this plan is formally approved.