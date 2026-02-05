package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Simple DTO for representing an actor (user)
 * Code Review: COMPLETED
 * Used in representing createdBy and updatedBy fields in other DTOs
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Actor {
    private String id;
    private UserType userType;
    private String name;
}