package sentia.aryamba.clinic_mgmt.modules.icdcodes.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
