package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ClinicalCategoryConst;

@Entity
@Table(name = ClinicalCategoryConst.TBL_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClinicalCategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ClinicalCategoryConst.COL_ID, nullable = false)
    private Long clinicalCategoryId;

    @Column(name = ClinicalCategoryConst.COL_TYPE, length = ClinicalCategoryConst.TYPE_MAX_LEN)
    private String type;

    @Column(name = ClinicalCategoryConst.COL_NAME, length = ClinicalCategoryConst.NAME_MAX_LEN)
    private String name;
}
