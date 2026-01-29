package sentia.aryamba.clinic_mgmt.modules.icdcodes.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.constants.IcdConst;

import java.time.LocalDateTime;

@Entity
@Table(name = IcdConst.TBL_ICD_CODE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IcdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = IcdConst.COL_ICD_CODE_ID)
    private Long icdCodeId;

    @Column(name = IcdConst.COL_CODE, length = IcdConst.ICD_CODE_MAX_LENGTH, nullable = false)
    private String icdCode;

    @Column(name = IcdConst.COL_TITLE, length = IcdConst.ICD_TITLE_MAX_LENGTH, nullable = false)
    private String title;

    @Column(name = IcdConst.COL_VERSION, length = IcdConst.ICD_VERSION_MAX_LENGTH, nullable = false)
    private String icdVersion;

    @Column(name = EntityConst.COL_CREATED_AT, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
