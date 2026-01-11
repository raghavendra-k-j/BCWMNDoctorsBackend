---
trigger: manual
---

Method-Level Comments
Requirement: Add brief (1–2 line) comments above every public and private method.

Focus: Describe what the method does and its purpose — not the technical implementation.

Example:

Java

/**
 * Updates the patient record with the latest appointment details.
 */
Structural Grouping (Regions)
Requirement: Use region comments to group related methods (e.g., Data Mappers, Event Handlers, or API Endpoints). This helps developers collapse or expand entire sections of logic.

Example:

Java

//#region Private Data Mappers

private PatientDto mapToDto(Patient entity) { ... }
private Patient mapToEntity(PatientDto dto) { ... }

//#endregion
Inline (Block-Level) Comments
Requirement: Place comments before major logical blocks or significant operations within a method.

Focus: Explain why a block exists or what it achieves.

Examples:

Java

// Validating the incoming request
// Updating the appointment entity in the database
General Principles
Clarity Over Verbosity: The goal is future readability.

Explain Intent: Do not restate the code; only explain the reasoning and "why" behind complex logic.

Consistency: Use the same formatting, indentation, and casing for all comments across the project.
Note: for small files region comments are not required