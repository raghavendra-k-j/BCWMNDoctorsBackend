package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ClinicalCategoryConst;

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
}
