package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Used for determining the persona of the user
 * Staff
 * Doctor
 * <p>
 * Code Review: COMPLETED
 */
@SuppressWarnings("ClassCanBeRecord")
@Getter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public final class RoleType {

    private final String value;
    private final String name;

    //TODO: Rename the admin value to staff in future releases
    public static final RoleType ADMIN = new RoleType("admin", "Staff");
    public static final RoleType DOCTOR = new RoleType("doctor", "Doctor");

    public static final List<RoleType> VALUES_LIST = List.of(ADMIN, DOCTOR);

    public static final Map<String, RoleType> VALUES_MAP = VALUES_LIST.stream().collect(Collectors.toMap(RoleType::getValue, roleType -> roleType));

    @JsonCreator
    public static RoleType fromValue(String value) {
        return VALUES_MAP.get(value);
    }

    public static RoleType requireFromValue(String value) {
        RoleType roleType = fromValue(value);
        if (roleType == null) {
            throw new IllegalArgumentException("Invalid role type value: " + value);
        }
        return roleType;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public boolean isAdmin() {
        return this.value.equals(ADMIN.value);
    }

    public boolean isDoctor() {
        return this.value.equals(DOCTOR.value);
    }
}