package sentia.aryamba.clinic_mgmt.modules.patient.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.core.TableObj;

@Entity
@Table(name = DBConstants.PatientTable)
@Setter
@Getter
public class Patient extends TableObj {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    String firstName;
    String lastName;

}
