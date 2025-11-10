package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.constants;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

public class LabRecordConstants {

    public static final String TABLE_NAME = "labrecord";

    public static final class Columns implements DBConstants.BasicDateColumns {

        public static final String AUTO_ID = "auto_id";
        public static final String LAB_TESTID = "lab_testid";
        public static final String LAB_WOMANID = "vis_womanid";
        public static final String LAB_TESTNAME = "lab_testname";
        public static final String LAB_DATE = "lab_date";
        public static final String LAB_CONDUCTEDBYNAME = "lab_conductedbyname";
        public static final String LAB_SUGGESTEDBY = "lab_suggestedby";
        public static final String LAB_REPORTPATH = "lab_reportpath";
        public static final String LAB_PAYMENTSTATUS = "lab_paymentstatus";
    }
}
