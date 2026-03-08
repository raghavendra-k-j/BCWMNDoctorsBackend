package sentia.aryamba.clinic_mgmt.constants;

public class DBConstants {
    public static final String PatientTable = "patients";
    public static final String UserTable = "users";

    public DBConstants() {}

    // Columns related to Active/InActive-able tables, we can implement it.
    public interface DeactivatableColumns {
        String IS_ACTIVE = "is_active";
        String ACTIVATED_AT = "activated_at";
        String INACTIVATED_AT = "inactivated_at";
        String INACTIVE_REASON = "inactivated_reason";
    }
    /// this will implement to most of the tables. to add the date and created by for each row
    public interface BasicDateColumns {
        String CREATED_BY = "created_by";
        String CREATED_DATE = "created_at";
        String UPDATED_BY = "updated_by";
        String UPDATED_DATE = "updated_at";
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
            public static final String ID = "id";
            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_ID = "branch_id";
            public static final String USER_ID = "user_id";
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

    // ---------------- Facility_branch Table ----------------
    public static final class TblFacility_Branch {
        public static final String TABLE_NAME = "facility_branch";

        public static final class Columns {
            // facility_branch Columns
            public static final String BRANCH_ID = "branch_id";
            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_NAME = "fbrn_name";
            public static final String BRANCH_TYPE = "fbrn_type";
            public static final String BRANCH_LOGO = "fbrn_logo";
            public static final String BRANCH_ADDRESS_LINE1 = "fbrn_address_line1";
            public static final String BRANCH_ADDRESS_LANDMARK = "fbrn_address_landmark";
            public static final String BRANCH_CITY = "fbrn_city";
            public static final String BRANCH_STATE = "fbrn_state";
            public static final String BRANCH_PINCODE = "fbrn_pincode";
            public static final String BRANCH_COUNTRY = "fbrn_country";
            public static final String BRANCH_CONTACT_NUMBER = "fbrn_contact_number";
            public static final String BRANCH_WEBSITE = "fbrn_website";
            public static final String BRANCH_EMAIL = "fbrn_email";
            public static final String BRANCH_IS_ACTIVE = "is_active";
            public static final String BRANCH_ACTIVATED_AT = "activated_at";
            public static final String BRANCH_INACTIVATED_AT = "inactivated_at";
            public static final String BRANCH_INACTIVE_REASON = "inactivated_reason";
            public static final String CREATED_BY = "created_by";
            public static final String CREATED_DATE = "created_at";
            public static final String UPDATED_BY = "updated_by";
            public static final String UPDATED_DATE = "updated_at";
        }
    }

    // ---------------- Facility_branch Table ----------------
    public static final class TblAudit_Log {
        public static final String TABLE_NAME = "facility_branch";

        public static final class Columns {
            // audit_log Columns
            public static final String AUDIT_ID = "AuditId";
            public static final String USER_NAME = "UserName";
            public static final String TBL_NAME = "TblName";
            public static final String COLUMN_NAME = "ColumnName";
            public static final String RECORD_ID = "RecordId";
            public static final String OLD_VALUE = "Old_Value";
            public static final String NEW_VALUE = "New_Value";
            public static final String RECORD_CREATED_DATE = "RecordCreatedDate";
        }
    }

    // ---------------- DoctorAvailability Table ----------------
    public static class TblDoctorAvailability {

        public static final String TABLE_NAME = "doctor_availability";

        public static final String AVAILABILITY_ID = "doctor_availability_id";
        public static final String FACILITY_ID = "facility_id";
        public static final String BRANCH_ID = "branch_id";
        public static final String DOCTOR_ID = "doctor_id";
        public static final String CONSULTATION_TYPE = "davl_consultation_type";
        public static final String DAY_OF_WEEK = "davl_day_of_week";
        public static final String START_TIME = "davl_start_time";
        public static final String END_TIME = "davl_end_time";
        public static final String SLOT_DURATION = "davl_slot_duration";
        public static final String BREAK_SLOTS = "davl_break_slots";
        public static final String BUFFER_TIME = "davl_buffer_time";
        public static final String IS_RECURRING = "davl_is_recurring";
        public static final String EFFECTIVE_FROM = "davl_effective_from";
        public static final String EFFECTIVE_TO = "davl_effective_to";
//        public static final String IS_ACTIVE = "davl_is_active";
        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_at";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_at";
    }

    public static class TblDoctorTimeslots {
        public static final String TABLE_NAME = "doctor_timeslots";
        public static final String SLOT_ID = "doctor_timeslots_id";
        public static final String AVAILABILITY_ID = "doctor_availability_id";
        public static final String FACILITY_ID = "facility_id";
        public static final String BRANCH_ID = "branch_id";
        public static final String DOCTOR_ID = "doctor_id";
        public static final String SLOT_DATE = "dtsl_slot_date";
        public static final String SLOT_START = "dtsl_slot_starts_at";
        public static final String SLOT_END = "dtsl_slot_ends_at";
        public static final String IS_BOOKED = "dtsl_is_booked";
        public static final String BOOKED_BY = "dtsl_booked_by";
        public static final String BOOKING_DATE = "dtsl_booking_date";
        public static final String STATUS = "dtsl_status";
        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_date";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_date";
    }

    public static class TblFacilityHoliday {
        public static final String TABLE_NAME = "facility_holiday";
        public static final String HOLIDAY_ID = "facility_holiday_id";
        public static final String FACILITY_ID = "facility_id";
        public static final String BRANCH_ID = "branch_id";
        public static final String TRANS_ID = "fhol_trans_id";

        public static final String HOLIDAY_DATE = "fhol_holiday_date";
        public static final String DESCRIPTION = "fhol_description";
        public static final String RECURRENCE_TYPE = "fhol_recurrence_type";
        public static final String FROM_TIME = "fhol_from_time";
        public static final String TO_TIME = "fhol_to_time";
        public static final String REASON = "fhol_reason";

        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_at";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_at";
    }

    public static class TblDoctorNonWorkingDays {
        public static final String TABLE_NAME = "doctor_nonworking_days";
        public static final String LEAVE_ID = "doctor_nonworking_days_id";
        public static final String DOCTOR_ID = "doctor_id";
        public static final String BATCH_ID = "dnwd_trans_id";
        public static final String BRANCH_ID = "branch_id";
        public static final String LEAVE_DATE = "dnwd_leave_date";
        public static final String FROM_DATETIME = "dnwd_from_datetime";
        public static final String TO_DATETIME = "dnwd_to_datetime";
        public static final String DESCRIPTION = "dnwd_description";
        public static final String REASON = "dnwd_reason";
        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_at";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_at";
    }

    public static class NotificationChannelDBConstants {

        public static final String TABLE_NAME = "notification_channel_master";

        public static final String ID = "notifications_channels_master_id";
        public static final String BRANCH_ID = "branch_id";
        public static final String CODE = "ntcm_code";
        public static final String NAME = "ntcm_name";
        public static final String DESCRIPTION = "ntcm_description";
        public static final String SMS_ENABLED = "ntcm_sms_enabled";
        public static final String WHATSAPP_ENABLED = "ntcm_whatsapp_enabled";
        public static final String EMAIL_ENABLED = "ntcm_email_enabled";
        public static final String INAPP_ENABLED = "ntcm_inapp_enabled";
        public static final String WHATSAPP_TEMPLATE_NAME = "ntcm_wa_template_name";
        public static final String WHATSAPP_TEMPLATE_ID = "ntcm_wa_template_id";
        public static final String SMS_TEMPLATE_NAME = "ntcm_sms_template_name";
        public static final String SMS_TEMPLATE_ID = "ntcm_sms_template_id";
        public static final String TEMPLATE_PARAMS_PATH = "ntcm_template_params_path";
        public static final String EMAIL_TEMPLATE_ID = "ntcm_email_template_id";
        /*public static final String IS_ACTIVE = "is_active";
        public static final String INACTIVATED_AT = "inactivated_at";
        public static final String CREATED_BY = "created_by";
        public static final String CREATED_DATE = "created_date";
        public static final String UPDATED_BY = "updated_by";
        public static final String UPDATED_DATE = "updated_date";*/
    }

//    Arpitha - 28Oct2025
    public static class User_Role {

        public static final String TABLE_NAME = "user_role";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {

            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_ID = "branch_id";
            public static final String ROLE_ID = "role_id";
            public static final String ROLE_NAME = "role_name";
            public static final String ROLE_DESCRIPTION = "role_description";
            public static final String IS_ACTIVE = "is_active";
            public static final String INACTIVATED_AT = "inactivated_at";
            public static final String CREATED_BY = "created_by";
            public static final String CREATED_AT = "created_at";
            public static final String UPDATED_BY = "updated_by";
            public static final String UPDATED_AT = "updated_at";
        }
    }

    //    Arpitha - 28Oct2025
    public static class WomanReg {

        public static final String TABLE_NAME = "woman_registration";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {

            public static final String AUTO_ID = "auto_id";
            public static final String WOMAN_ID = "woman_id";
            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_ID = "branch_id";
            public static final String USER_ID = "user_id";
            public static final String WOMAN_NAME = "woman_name";
            public static final String PHOTO_URL = "photo_url";
            public static final String HOSPITAL_NO = "hospital_no";
            public static final String DOB = "dob";
            public static final String AGE = "age";
            public static final String OCCUPATION = "occupation";
            public static final String ADDRESS_LINE1 = "address_line1";
            public static final String ADDRESS_LINE2 = "address_line2";
            public static final String PINCODE = "pincode";
            public static final String CITY = "city";
            public static final String STATE = "state";
            public static final String COUNTRY = "country";
            public static final String PHONE_PRIMARY = "phone_primary";
            public static final String PHONE_SECONDARY = "phone_secondary";
            public static final String WHATSAPP_NO = "whatsapp_no";
            public static final String EMAIL = "email";
            public static final String BLOOD_GROUP = "blood_group";
            public static final String BLOOD_RH_FACTOR = "blood_rh_factor";
            public static final String HUSBAND_NAME = "husband_name";
            public static final String HUSBAND_OCCUPATION = "husband_occupation";
            public static final String HUSBAND_BLOOD_GROUP = "husband_blood_group";
            public static final String EMERGENCY_CONTACT_NAME = "emergency_contact_name";
            public static final String EMERGENCY_CONTACT_NO = "emergency_contact_no";
            public static final String EMERGENCY_RELATIONSHIP = "emergency_relationship";
            public static final String ALLERGIES = "allergies";
            public static final String REG_RISK_FACTORS = "reg_risk_factors";
            public static final String WOMAN_ALLRISKS = "woman_allrisks";
            public static final String PLAN_OF_MANAGEMENT = "plan_of_management";
            public static final String PREGNANCY_STATUS = "pregnancy_status";
            public static final String MENSTURAL_CYCLE = "menstural_cycle";
            public static final String HEIGHT = "height";
            public static final String WEIGHT = "weight";
            public static final String BASIC_COMMENTS = "basic_comments";
            public static final String CONSULTANT_INCHARGE = "consultant_incharge";
            public static final String WOMAN_TAC_ACCEPT = "woman_TAC_accept";
            public static final String TAC_ACCEPTEDAT = "TAC_acceptedat";
            public static final String WOMAN_ISACTIVE = "woman_isactive";
            public static final String INACTIVATED_AT = "inactivated_at";
            public static final String INACTIVATED_REASON = "inactivated_reason";
            public static final String CREATED_BY = "created_by";
            public static final String CREATED_AT = "created_at";
            public static final String UPDATED_BY = "updated_by";
            public static final String UPDATED_AT = "updated_at";


        }
    }

    //    Arpitha - 02Nov2025
    public static class Email_Configuration {

        public static final String TABLE_NAME = "email_configuration";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {

            public static final String ID = "id";
            public static final String FACILITY_ID = "facility_id";
            public static final String HOST = "host";
            public static final String PORT = "port";
            public static final String USERNAME = "username";
            public static final String PASSWORD = "password";
            public static final String FROM_EMAIL = "from_email";
            public static final String DISPLAY_NAME = "display_name";
            public static final String ENCRYPTION_TYPE = "encryption_type";
            public static final String CREATED_BY = "created_by";
            public static final String CREATED_DATE = "created_date";
            public static final String UPDATED_BY = "updated_by";
            public static final String UPDATED_DATE = "updated_date";

        }
    }

    //    Arpitha - 02Nov2025
    public static class Email_Template {

        public static final String TABLE_NAME = "email_templates";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {

            public static final String EMAIL_TEMP_ID = "email_temp_id";
            public static final String FACILITY_ID = "facility_id";
            public static final String NOTIFICATION_ID = "notification_channel_master_id";
            public static final String EMAIL_TEMP_SUBJECT = "emtp_subject";
            public static final String EMAIL_TEMP_BODY_HTML = "emtp_body_html";
            public static final String EMAIL_TEMP_PLACEHOLDERS = "emtp_placeholders";
            public static final String CREATED_BY = "created_by";
            public static final String CREATED_DATE = "created_at";
            public static final String UPDATED_BY = "updated_by";
            public static final String UPDATED_DATE = "updated_date";


        }
    }


    //    Arpitha - 02Nov2025
    public static class Appointments {

        public static final String TABLE_NAME = "appointments";

        public static final class Columns implements DeactivatableColumns, BasicDateColumns {

            public static final String APPOINTMENT_ID = "appointment_id";
            public static final String FACILITY_ID = "facility_id";
            public static final String BRANCH_ID = "branch_id";
            public static final String APPOINTMENT_CODE = "appointment_code";
            public static final String PATIENT_ID = "patient_id";
            public static final String DOCTOR_ID = "doctor_id";
            public static final String SLOT_ID = "slot_id";
            public static final String APPOINTMENT_DATE = "appointment_date";
            public static final String APPOINTMENT_START = "appointment_start";
            public static final String APPOINTMENT_END = "appointment_end";
            public static final String CONSULTATION_TYPE = "consultation_type";
            public static final String APPOINTMENT_STATUS = "appointment_status";
            public static final String REASON_FOR_VISIT = "reason_for_visit";
            public static final String FEE_COLLECTED = "fee_collected";
            public static final String DISCOUNT = "discount";
            public static final String PAYMENT_STATUS = "payment_status";
            public static final String PAYMENT_REFERENCE = "payment_reference";
            public static final String MEETING_LINK = "meeting_link";
            public static final String MEETING_ID = "meeting_id";
            public static final String ACCESS_TOKEN = "access_token";
            public static final String MEETING_EXPIRY = "meeting_expiry";
            public static final String NOTES = "notes";
            public static final String CREATED_DATE = "created_date";
            public static final String UPDATED_DATE = "updated_date";


        }
    }

}
