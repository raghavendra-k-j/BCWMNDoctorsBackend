package sentia.aryamba.clinic_mgmt.modules.patientvisit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.AppointmentTypeMasterConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.PrescriptionNotesConstants;

@Entity
@Table(name = AppointmentTypeMasterConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentTypeMasterEntity {

    @Id
    @Column(name = AppointmentTypeMasterConstants.COL_ID)
    private Integer id;

    @Column(name = AppointmentTypeMasterConstants.COL_NAME)
    private String name;

    @Column(name = AppointmentTypeMasterConstants.COL_DESC)
    private String description;

}
