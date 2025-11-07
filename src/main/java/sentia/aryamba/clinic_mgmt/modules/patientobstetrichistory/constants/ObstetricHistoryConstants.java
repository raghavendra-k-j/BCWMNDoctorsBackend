package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.constants;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

public class ObstetricHistoryConstants {

    public static final String TABLE_NAME = "obstetric_history";

    public static final class Columns implements DBConstants.BasicDateColumns {

        public static final String  AUTO_ID = "auto_id";
        public static final String  OBS_WOMANID = "obs_womanid";
        public static final String  OBS_YEAR = "obs_year";
        public static final String  OBS_ANTENATAL = "obs_antenatal";
        public static final String  OBS_MODEOFDELIVERY = "obs_modeofdelivery";
        public static final String  OBS_SEX = "obs_sex";
        public static final String  OBS_WEIGHT = "obs_weight";
        public static final String  OBS_REMARKS = "obs_remarks";



    }
}
