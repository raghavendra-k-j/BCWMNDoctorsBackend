package sentia.aryamba.clinic_mgmt.modules.icdcodes.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Model representing an ICD code.
 * Code Review: COMPLETED
 */
@Getter
@AllArgsConstructor
public class IcdCode {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long icdCodeId;
    private String icdCode;
    private String title;
    private String icdVersion;
}
