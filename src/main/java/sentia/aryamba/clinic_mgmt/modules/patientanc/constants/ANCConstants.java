package sentia.aryamba.clinic_mgmt.modules.patientanc.constants;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

public class ANCConstants {

    public static final String TABLE_NAME = "anc";

    public static final class Columns implements DBConstants.BasicDateColumns {


        public static final String AUTO_ID = "auto_id";
        public static final String ANC_VISITID = "facility_id";
        public static final String ANC_WOMANID = "branch_id";
        public static final String ANC_FACILITYID = "anc_visitid";
        public static final String ANC_BRANCHID = "anc_womanid";
        public static final String ANC_DATE = "anc_date";
        public static final String ANC_TYPE = "anc_type";
        public static final String ANC_SEENBY = "anc_seenby";
        public static final String ANC_WEIGHT = "anc_weight";
        public static final String ANC_BPSYS = "anc_bpsys";
        public static final String ANC_BPDIA = "anc_bpdia";
        public static final String ANC_PULSE = "anc_pulse";
        public static final String ANC_GESTWEEKS = "anc_gestweeks";
        public static final String ANC_GESTDAYS = "anc_gestdays";
        public static final String ANC_SFH = "anc_sfh";
        public static final String ANC_PRESENTATION = "anc_presentation";
        public static final String ANC_FETALHEART = "anc_fetalheart";
        public static final String ANC_COMPLAINTS = "anc_complaints";
        public static final String ANC_RISKS = "anc_risks";
        public static final String ANC_PLANOFMANAGEMENT = "anc_planofmanagement";
        public static final String ANC_DOCTORNOTES = "anc_doctornotes";
        public static final String ANC_TESTS = "anc_tests";
        public static final String ANC_SCANS = "anc_scans";
        public static final String ANC_PRESCRIPTIONS = "anc_prescriptions";
        public static final String ANC_NEXTVISITDATE = "anc_nextvisitdate";
        public static final String ANC_AMOUNTTOCOLLECT = "anc_amounttocollect";
        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_at";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_at";

    }
}
