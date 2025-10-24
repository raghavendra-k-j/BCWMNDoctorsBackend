package sentia.aryamba.clinic_mgmt.modules.facility.config;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.util.List;
import java.util.Map;

public class FacilitySearchFields {

    public static final List<String> ALLOWED_SEARCH_FIELDS = List.of(
            DBConstants.TblFacility.Columns.FACILITY_NAME,
            DBConstants.TblFacility.Columns.CITY,
            DBConstants.TblFacility.Columns.STATE,
            DBConstants.TblFacility.Columns.COUNTRY,
            DBConstants.TblFacility.Columns.EMAIL,
            DBConstants.TblFacility.Columns.FACILITY_TYPE
    );

    public static final List<String> ALLOWED_SORT_FIELDS = List.of(
            DBConstants.TblFacility.Columns.CREATED_DATE,
            DBConstants.TblFacility.Columns.UPDATED_DATE,
            DBConstants.TblFacility.Columns.FACILITY_NAME
    );

    // Default operator for each searchable field (optional)
    public static final Map<String, String> DEFAULT_OPERATORS = Map.of(
            DBConstants.TblFacility.Columns.FACILITY_NAME, "contains",
            DBConstants.TblFacility.Columns.CITY, "contains",
            DBConstants.TblFacility.Columns.STATE, "equals"
    );


    public static final String DEFAULT_SORT_FIELD = DBConstants.TblFacility.Columns.FACILITY_NAME; // default
}