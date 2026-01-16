package sentia.aryamba.clinic_mgmt.modules.patientvisit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.AppointmentTypeMasterConstants;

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
