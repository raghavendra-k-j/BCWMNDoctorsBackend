package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ClinicalCategoryConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.time.LocalDateTime;

@Entity
@Table(name = ClinicalCategoryConst.TBL_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClinicalCategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ClinicalCategoryConst.COL_ID)
    private Long clinicalCategoryId;

    @Column(name = ClinicalCategoryConst.COL_NAME)
    private String name;

    //#region Audit
    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private String createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private String updatedBy;
}
