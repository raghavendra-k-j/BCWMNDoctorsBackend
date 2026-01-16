package sentia.aryamba.clinic_mgmt.modules.meeting.models;

import lombok.Getter;

@Getter
public enum ZoomRoleType {
    HOST(1),

    PARTICIPANT(0);

    private final int value;

    ZoomRoleType(int value) {
        this.value = value;
    }

}
