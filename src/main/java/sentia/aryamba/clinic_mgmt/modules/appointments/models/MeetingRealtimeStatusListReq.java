package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Request data model for querying the meeting realtime status list for appointment list page to display the live status
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingRealtimeStatusListReq {
    @NotNull
    private List<Long> apptIds;
}