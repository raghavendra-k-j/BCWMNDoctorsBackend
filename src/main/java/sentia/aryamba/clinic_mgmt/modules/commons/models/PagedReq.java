package sentia.aryamba.clinic_mgmt.modules.commons.models;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Pagination request parameters")
public class PagedReq {
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;

    @Schema(description = "Page number (0-indexed)", example = "0", defaultValue = "0")
    @JsonSetter(nulls = Nulls.SKIP)
    private Integer pageNumber = DEFAULT_PAGE_NUMBER;

    @Schema(description = "Number of items per page", example = "10", defaultValue = "10")
    @JsonSetter(nulls = Nulls.SKIP)
    private Integer pageSize = DEFAULT_PAGE_SIZE;

    public void normalizePageParams() {
        if (pageNumber < 0) {
            pageNumber = DEFAULT_PAGE_NUMBER;
        }
        if (pageSize <= 0) {
            pageSize = DEFAULT_PAGE_SIZE;
        }
    }
}
