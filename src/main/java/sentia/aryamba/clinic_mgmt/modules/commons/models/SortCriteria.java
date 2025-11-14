package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SortCriteria {
    private String field;
    private SortDirection direction = SortDirection.ASC;

    public SortCriteria(String field) {
        this.field = field;
    }
}