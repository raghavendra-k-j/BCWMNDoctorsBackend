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
@Table(name = IcdConst.TBL_ICD10_CODES)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IcdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = IcdConst.COL_ICD_CODE_ID)
    private Long icdCodeId;

    @Column(name = IcdConst.COL_ICD_CODE, length = IcdConst.ICD_CODE_MAX_LENGTH, nullable = false, unique = true)
    private String icd10Code;

    @Column(name = IcdConst.COL_DESCRIPTION, columnDefinition = "TEXT")
    private String description;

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
