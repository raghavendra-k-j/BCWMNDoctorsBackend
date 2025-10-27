package sentia.aryamba.clinic_mgmt.modules.facility_branch.config;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.util.List;
import java.util.Map;

public class FacilityBranch_SearchFields {

    public static final List<String> ALLOWED_SEARCH_FIELDS = List.of(
            DBConstants.TblFacility_Branch.Columns.BRANCH_NAME,
            DBConstants.TblFacility_Branch.Columns.BRANCH_ADDRESS_LINE1
    );

    public static final List<String> ALLOWED_SORT_FIELDS = List.of(
            DBConstants.TblFacility_Branch.Columns.CREATED_DATE,
            DBConstants.TblFacility_Branch.Columns.UPDATED_DATE,
            DBConstants.TblFacility_Branch.Columns.BRANCH_NAME
    );

    // Default operator for each searchable field (optional)
    public static final Map<String, String> DEFAULT_OPERATORS = Map.of(
            DBConstants.TblFacility_Branch.Columns.BRANCH_NAME, "contains"
    );


    public static final String DEFAULT_SORT_FIELD = DBConstants.TblFacility_Branch.Columns.BRANCH_NAME; // default
}