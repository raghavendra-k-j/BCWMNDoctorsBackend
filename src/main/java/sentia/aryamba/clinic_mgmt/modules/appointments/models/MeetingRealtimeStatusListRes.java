package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Response data model for meeting realtime status list for appointment list page to display the live
 * status
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingRealtimeStatusListRes {
    private List<MeetingRealtimeStatus> contents;
}