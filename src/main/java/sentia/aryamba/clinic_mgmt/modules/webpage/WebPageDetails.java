package sentia.aryamba.clinic_mgmt.modules.webpage;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class WebPageDetails {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long webpageId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    private String webpageSlug;
    private Integer pageVersion;
    private String title;
    private String subtitle;
    private String content;

    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;
}
