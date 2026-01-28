package sentia.aryamba.clinic_mgmt.modules.icdcodes.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;

import java.util.List;

@Getter
@Setter
public class QueryIcdCodesRes extends PagedRes<IcdCode> {
    public QueryIcdCodesRes(List<IcdCode> content, Long totalElements, Integer pageNumber, Integer pageSize) {
        super(content, totalElements, pageNumber, pageSize);
    }
}
