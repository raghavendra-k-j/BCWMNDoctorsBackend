package sentia.aryamba.clinic_mgmt.modules.commons.models;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Searchable pagination request with optional search query")
public class SearchablePagedReq extends PagedReq {
    @Schema(description = "Search query to filter results")
    @JsonSetter(nulls = Nulls.SKIP)
    private String searchQuery;

    public SearchablePagedReq(Integer pageNumber, Integer pageSize, String searchQuery) {
        super(pageNumber, pageSize);
        this.searchQuery = searchQuery;
    }
}
