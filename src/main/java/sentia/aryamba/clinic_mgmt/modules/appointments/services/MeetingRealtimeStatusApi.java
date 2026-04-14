package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.MeetingConstants;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingRealtimeStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingRealtimeStatusListReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.MeetingRealtimeStatusListRes;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.LiveParticipantStatusDto;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class MeetingRealtimeStatusApi {

    private final ApptRepo apptRepo;

    public MeetingRealtimeStatusListRes getMeetingRealtimeStatusList(
            @NotNull Long facilityId,
            @NotNull MeetingRealtimeStatusListReq req
    ) {
        if (CollectionUtils.isEmpty(req.getApptIds())) {
            return new MeetingRealtimeStatusListRes(Collections.emptyList());
        }

        List<Long> apptIds = req.getApptIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (apptIds.isEmpty()) {
            return new MeetingRealtimeStatusListRes(Collections.emptyList());
        }

        LocalDateTime threshold = LocalDateTime.now()
                .minusSeconds(MeetingConstants.PRESENCE_THRESHOLD_SECONDS);

        // Returns only apptIds that have live participants
        Set<Long> liveApptIds = apptRepo.findApptIdsWithLiveParticipants(
                        facilityId, apptIds, threshold)
                .stream()
                .map(LiveParticipantStatusDto::getApptId)
                .collect(Collectors.toSet());

        // Build response in original request order
        List<MeetingRealtimeStatus> contents = apptIds.stream()
                .map(apptId -> new MeetingRealtimeStatus(
                        apptId,
                        liveApptIds.contains(apptId)))
                .toList();

        return new MeetingRealtimeStatusListRes(contents);
    }
}
