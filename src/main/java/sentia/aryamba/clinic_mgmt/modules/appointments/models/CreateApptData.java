package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/*
 * A Data holder required to process the appointment further once it was created.
 * */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreateApptData {
    private Long apptId;
}
