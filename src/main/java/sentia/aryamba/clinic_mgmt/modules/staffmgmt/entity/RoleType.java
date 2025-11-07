package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record RoleType(String value, String name) {

    public static final RoleType ADMIN = new RoleType("admin", "Administrator");
    public static final RoleType DOCTOR = new RoleType("doctor", "Doctor");
    public static final RoleType FRONT_DESK = new RoleType("front_desk", "Front Desk");

    public static final List<RoleType> ROLE_TYPES = List.of(
            ADMIN,
            DOCTOR,
            FRONT_DESK
    );

    public static final Map<String, RoleType> ROLE_TYPE_MAP = ROLE_TYPES
            .stream()
            .collect(Collectors.toMap(RoleType::value, roleType -> roleType));


    public static RoleType fromValue(String value) {
        return ROLE_TYPE_MAP.get(value);
    }

    public static RoleType requireFromValue(String value) {
        RoleType roleType = fromValue(value);
        if (roleType == null) {
            throw new IllegalArgumentException("Invalid role type value: " + value);
        }
        return roleType;
    }


    public boolean isAdmin() {
        return this.value.equals(ADMIN.value);
    }

    public boolean isDoctor() {
        return this.value.equals(DOCTOR.value);
    }

    public boolean isFrontDesk() {
        return this.value.equals(FRONT_DESK.value);
    }

    @JsonValue
    public String toJson() {
        return this.value;
    }

    @JsonCreator
    public static RoleType fromJson(String value) {
        return requireFromValue(value);
    }

}
