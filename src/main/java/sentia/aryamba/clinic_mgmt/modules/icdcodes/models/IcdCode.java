package sentia.aryamba.clinic_mgmt.modules.icdcodes.models;

import lombok.*;

/**
 * Model representing an ICD code.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IcdCode {
    private Long id;
    private String code;
    private String title;
    private String icdVersion;
}
