package sentia.aryamba.clinic_mgmt.modules.icdcodes.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryIcdCodesReq extends PagedReq {
    private String searchQuery;
    private String icdVersion;
}
