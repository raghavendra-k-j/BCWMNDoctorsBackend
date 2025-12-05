package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class NotificationChannelUpsertReq {

    private Integer id;

    @NotBlank
    @Size(max = EntityConst.PERSON_NAME_PART_MAX_LEN)
    private String notifCode;

    @NotBlank
    @Size(max = EntityConst.PERSON_FULL_NAME_MAX_LEN)
    private String notifName;


    private String notifDescription;

    private Boolean notifSmsEnabled;

    private Boolean notifEmailEnabled;

    private Boolean notifWhatsappEnabled;

    private Boolean notifInappEnabled;
}
