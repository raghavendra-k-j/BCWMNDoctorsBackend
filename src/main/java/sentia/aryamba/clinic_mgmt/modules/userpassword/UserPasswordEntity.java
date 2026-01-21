package sentia.aryamba.clinic_mgmt.modules.userpassword;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;

@Entity
@Table(name = UserPasswordConst.TBL_USER_PASSWORD)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPasswordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = UserPasswordConst.COL_PASSWORD_ID)
    private Long passwordId;

    @Column(name = UserPasswordConst.COL_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType userType;

    @Column(name = UserPasswordConst.COL_STAFF_ID)
    private Long staffId;

    @Column(name = UserPasswordConst.COL_PATIENT_ID)
    private String patientId;

    @Enumerated(EnumType.STRING)
    @Column(name = UserPasswordConst.COL_PASSWORD_TYPE)
    private PasswordType passwordType;

    @Column(name = UserPasswordConst.COL_PASSWORD)
    private String password;

    @Column(name = UserPasswordConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = UserPasswordConst.COL_EXPIRES_AT)
    private LocalDateTime expiresAt;

    @Column(name = UserPasswordConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
