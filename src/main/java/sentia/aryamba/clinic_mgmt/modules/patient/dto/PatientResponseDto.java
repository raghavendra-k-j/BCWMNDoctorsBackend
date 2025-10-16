package sentia.aryamba.clinic_mgmt.modules.patient.dto;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.DTOResponse;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;


@Getter
@Setter
public class PatientResponseDto extends DTOResponse<Patient> {

    private String firstName;
    private String lastName;

    private PatientResponseDto() {
    }

    public static PatientResponseDto fromEntity(Patient patient) {
        PatientResponseDto dto = new PatientResponseDto();
        dto.firstName = patient.getFirstName();
        dto.lastName = patient.getLastName();
        return dto;
    }

    @Override
    public PatientResponseDto response(Patient obj) {
        return PatientResponseDto.fromEntity(obj);
    }
}
