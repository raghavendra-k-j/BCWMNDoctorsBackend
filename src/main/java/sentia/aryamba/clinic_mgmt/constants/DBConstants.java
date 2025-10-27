package sentia.aryamba.clinic_mgmt.constants;

public class DBConstants {
    public static final String PatientTable = "patients";
    public static final String UserTable = "users";

    public DBConstants() {}

    // Columns related to Active/InActive-able tables, we can implement it.
    public interface DeactivatableColumns {
        public static final String IS_ACTIVE = "is_active";
        public static final String ACTIVATED_AT = "activated_at";
        public static final String INACTIVATED_AT = "inactivated_at";
        public static final String INACTIVE_REASON = "inactivated_reason";
    }
    /// this will implement to most of the tables. to add the date and created by for each row
    public interface BasicDateColumns {
        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_at";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_at";
    }

    public static final class CommonColumns{
        public static final String USER_ID = "user_id";
    }

    // ---------------- Facility Table ----------------
    public static final class TblFacility {
        public static final String TABLE_NAME = "facility";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {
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
        }
    }

    public static final class FacilityStaffTable {
        public static final String TABLE_NAME = "facility_staff";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {
            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_ID = "branch_id";
            public static final String FIRST_NAME = "first_name";
            public static final String LAST_NAME = "last_name";
            public static final String USER_NAME = "user_name";
            public static final String EMAIL = "email";
            public static final String PHONE = "phone";
            public static final String GENDER = "gender";
            public static final String PASSWORD = "password";
            public static final String PROFILE_PHOTO = "profile_photo";
            public static final String DISPLAY_PROFILE_PICTURE = "display_profilepic";
            public static final String USER_ROLE = "user_role";
            public static final String USER_TAC_ACCEPT = "user_TAC_accept";
        }
    }

    public static final class DoctorDetailsTable{
        public static final String TABLE_NAME = "doctor_details";

        public  static final class  Columns implements  BasicDateColumns{
            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_ID = "branch_id";
            public static final String DOCTOR_ID = "doctor_id";
            public static final String SPECIALITY = "doctor_speciality";
            public static final String QUALIFICATION = "doctor_qualification";
            public static final String REGISTRATION_NO = "doctor_registration_no";
            public static final String MEDICAL_CERTIFICATE = "doctor_medicalcertificate";
            public static final String CAREER_START_DATE = "doctor_careerstartdate";
            public static final String FACILITY_JOINED_DATE = "facility_join_date";
            public static final String YEAR_OF_EXP = "doctor_years_of_experience";
            public static final String DIGITAL_SIGNATURE = "doctor_digital_signature";
        }

    }
}
