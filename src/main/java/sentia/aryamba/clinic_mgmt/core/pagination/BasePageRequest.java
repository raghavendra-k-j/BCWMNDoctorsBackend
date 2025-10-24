package sentia.aryamba.clinic_mgmt.core.pagination;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BasePageRequest {
    @Schema(description = "Page number for pagination", example = "0")
    private int page = 0;       // default page
    @Schema(description = "Page size for pagination", example = "10")
    private int size = 10;      // default records per page
    @Schema(description = "Sort direction: asc or desc", example = "asc")
    private String sortDir = "asc";  // default sorting order
}
