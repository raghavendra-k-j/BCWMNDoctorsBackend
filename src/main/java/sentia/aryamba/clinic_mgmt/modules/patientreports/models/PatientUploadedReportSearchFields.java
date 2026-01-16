package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import sentia.aryamba.clinic_mgmt.modules.patientreports.constants.PatientUploadedReportConstants;

import java.util.List;

public class PatientUploadedReportSearchFields {

    // Fields allowed to filter
   /* public static final List<String> ALLOWED_SEARCH_FIELDS = List.of(
            PatientUploadedReportConstants.COL_REPORT_TYPE,
            PatientUploadedReportConstants.COL_REPORT_NAME,
            PatientUploadedReportConstants.COL_REPOT_FACILITYNAME,
            PatientUploadedReportConstants.COL_PATIENT_ID
    );*/

    public static final List<String> ALLOWED_SEARCH_FIELDS = List.of(
           "ReportType",
            "patientId"
    );

    public static final List<String> ALLOWED_SORT_FIELDS = List.of(
            "ReportType",
            "patientId"
    );

  /*  // Fields allowed to sort
    public static final List<String> ALLOWED_SORT_FIELDS = List.of(
            PatientUploadedReportConstants.COL_REPORT_TYPE,
            PatientUploadedReportConstants.COL_REPORT_NAME,
            PatientUploadedReportConstants.COL_REPORT_DONE_AT,
            PatientUploadedReportConstants.COL_PATIENT_ID
    );
*/
    // Default sort field if nothing provided
//    public static final String DEFAULT_SORT_FIELD =  PatientUploadedReportConstants.COL_ID;
  public static final String DEFAULT_SORT_FIELD =  "ReportType";

}