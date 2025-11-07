package sentia.aryamba.clinic_mgmt.modules.patientvisits.constants;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

public class VisitsConstants {

    public static final String TABLE_NAME = "visits";

    public static final class Columns implements DBConstants.BasicDateColumns {

        public static final String AUTO_ID = "auto_id";
        public static final String VIS_VISITID = "vis_visitid";
        public static final String VIS_WOMANID = "vis_womanid";
        public static final String VIS_DOCID = "vis_docid";
        public static final String VIS_DATE = "vis_date";
        public static final String VIS_TIME = "vis_time";
        public static final String VIS_STATUS = "vis_status";
        public static final String VIS_PAYMENT = "vis_payment";

    }
}
