package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import java.time.LocalDateTime;

public interface UserEntity {
    Boolean getIsActive();

    void setIsInitPasswordChanged(Boolean initPasswordChanged);

    void setPasswordHash(String passwordHash);

    void setTacAccepted(Boolean tacAccepted);

    void setTacAcceptedAt(LocalDateTime tacAcceptedAt);
}
