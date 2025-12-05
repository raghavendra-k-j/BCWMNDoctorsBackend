package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.pagination.BasePageRequest;

import java.util.Map;

@Getter
@Setter
public class NotificationChannelSearchRequest extends BasePageRequest {
    @Schema(description = "Filters to apply for searching")
    private Map<String, String> filters;

    @Schema(description = "Fields to sort by")
    private Map<String, String> sortFields;

    @Schema(description = "Operators for each filter")
    private Map<String, String> operators;

    private Integer isActive;
}
