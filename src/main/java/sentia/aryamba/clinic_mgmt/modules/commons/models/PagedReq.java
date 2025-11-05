package sentia.aryamba.clinic_mgmt.modules.commons.models;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PagedReq {
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;

    @JsonSetter(nulls = Nulls.SKIP)
    private Integer pageNumber = DEFAULT_PAGE_NUMBER;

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

    public void normalizeToInfinityIfNotProvided() {
        if (pageNumber == null) {
            pageNumber = -1;
        }
        if (pageSize == null) {
            pageSize = -1;
        }
    }
}
