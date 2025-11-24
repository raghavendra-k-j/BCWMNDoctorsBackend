package sentia.aryamba.clinic_mgmt.modules.commons.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Sorting configuration")
public class SortCriteria {

    @Schema(description = "Field name to sort by")
    private String field;

    @Schema(description = "Sort direction", example = "ASC", defaultValue = "ASC")
    private SortDirection direction = SortDirection.ASC;

    public SortCriteria(String field) {
        this.field = field;
    }
}