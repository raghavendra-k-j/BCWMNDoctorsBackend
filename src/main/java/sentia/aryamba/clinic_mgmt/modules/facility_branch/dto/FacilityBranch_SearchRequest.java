package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.pagination.BasePageRequest;

import java.util.Map;

@Getter
@Setter
public class FacilityBranch_SearchRequest extends BasePageRequest {
    /*@Schema(description = "Filters to apply for searching facility branches")
    private Map<String, String> filters;

    @Schema(description = "Fields to sort by")
    private Map<String, String> sortFields;

    @Schema(description = "Operators for each filter")
    private Map<String, String> operators;*/

    private int page = 0;
    private int size = 10;

    // search (LIKE)
    private String branchName;

    // sorting
    private String sortBy = "branchId";
    private String sortDirection = "DESC";
}
