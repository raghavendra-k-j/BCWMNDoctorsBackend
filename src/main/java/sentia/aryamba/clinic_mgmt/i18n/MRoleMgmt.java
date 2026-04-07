package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MRoleMgmt implements Msg {


    create_role_failed_title("Failed to Create Role"),
    update_role_failed_title("Failed to Update Role"),
    role_not_found_title("Role Not Found"),
    role_not_found_details("The role you are trying to access does not exist or has been removed"),
    role_not_active_title("Role Inactive"),
    role_not_active_details("This role has been deactivated and is no longer accessible."),
    upsert_role_name_already_exists_detail("A role with the same name already exists. Please choose a different name."),
    deactivate_role_failed_title("Unable to Deactivate Role"),
    deactivate_role_super_admin_detail("Super admin roles cannot be deactivated."),
    ;

    public static final String PREFIX = "role-mgmt.";

    private final String key;

    @Getter
    private final String value;

    MRoleMgmt(String value) {
        this.key = null;
        this.value = value;
    }

    MRoleMgmt(String key, String value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String getKey() {
        return key == null ? PREFIX + this.name() : key;
    }
}
