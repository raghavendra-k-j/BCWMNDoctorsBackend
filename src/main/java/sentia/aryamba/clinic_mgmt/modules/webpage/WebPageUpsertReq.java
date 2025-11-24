package sentia.aryamba.clinic_mgmt.modules.webpage;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class WebPageUpsertReq {
    private Long webpageId;

    @NotBlank
    @TrimmedSize(max = WebPageConst.TITLE_MAX_LEN)
    private String title;

    @TrimmedSize(max = WebPageConst.SUBTITLE_MAX_LEN)
    private String subtitle;

    @NotBlank
    private String content;
}