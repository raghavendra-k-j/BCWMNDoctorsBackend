package sentia.aryamba.clinic_mgmt.constants;

public class DBConstants {
    public static final String PatientTable = "patients";
    public static final String UserTable = "tbl_users";

    // ---------------- Facility Table ----------------
    public static final class TblFacility {
        public static final String TABLE_NAME = "facility";

        public static final class Columns {
            public static final String FACILITY_ID = "facility_id";
            public static final String FACILITY_NAME = "facility_name";
            public static final String FACILITY_TYPE = "facility_type";
            public static final String FACILITY_LOGO = "facility_logo";
            public static final String ADDRESS_LINE1 = "address_line1";
            public static final String ADDRESS_LANDMARK = "address_landmark";
            public static final String CITY = "city";
            public static final String STATE = "state";
            public static final String PINCODE = "pincode";
            public static final String COUNTRY = "country";
            public static final String CONTACT_NUMBER = "contact_number";
            public static final String WEBSITE = "website";
            public static final String EMAIL = "email";
            public static final String IS_ACTIVE = "isactive";
            public static final String ACTIVATED_AT = "activatedat";
            public static final String INACTIVATED_AT = "inactivatedat";
            public static final String INACTIVE_REASON = "inactivereason";
            public static final String CREATED_BY = "created_by";
            public static final String CREATED_DATE = "created_date";
            public static final String UPDATED_BY = "updated_by";
            public static final String UPDATED_DATE = "updated_date";
        }
    }
}
