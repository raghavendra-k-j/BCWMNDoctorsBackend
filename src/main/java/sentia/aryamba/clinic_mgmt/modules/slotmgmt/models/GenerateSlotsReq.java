package sentia.aryamba.clinic_mgmt.modules.slotmgmt.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class GenerateSlotsReq {

	@NotNull
	private Long doctorId;

	@NotNull
	private LocalDate date;

}
