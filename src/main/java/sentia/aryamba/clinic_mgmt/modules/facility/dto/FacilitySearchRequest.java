package sentia.aryamba.clinic_mgmt.modules.facility.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.pagination.BasePageRequest;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class FacilitySearchRequest extends BasePageRequest {

    @Schema(description = "Filters to apply for searching facilities",
            example = "{ \"facilityName\": \"Aryamba\", \"city\": \"Bangalore\" }")
    private Map<String, String> filters;

    @Schema(description = "Fields to sort by",
            example = "{ \"facilityName\": \"asc\", \"createdDate\": \"desc\" }")
    private Map<String, String> sortFields;

    @Schema(description = "Operators for each filter",
            example = "{ \"facilityName\": \"contains\", \"city\": \"contains\", \"state\": \"equals\" }")
    private Map<String, String> operators;

}