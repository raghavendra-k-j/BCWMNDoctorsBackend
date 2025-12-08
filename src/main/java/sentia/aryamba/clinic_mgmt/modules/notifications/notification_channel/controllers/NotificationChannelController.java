package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelResponseDto;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelDetails;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service.NotificationChannelService;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service.NotificationChannelUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

@RestController
@RequestMapping("/api/notification-channel")
@RequiredArgsConstructor
public class NotificationChannelController {

    private final NotificationChannelService notificationChannelService;
    private final CurrentStaffService currentStaffService;
    private final NotificationChannelUpsertService notificationChannelUpsertService;


    @Operation(summary = "Create new notification channel")
    @PostMapping
    public ResponseEntity<NotificationChannelDetails> create(HttpServletRequest request, @RequestBody NotificationChannelUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
//        return ResponseEntity.status(HttpStatus.CREATED).body(notificationChannelService.createNotificationChannel(dto));
        NotificationChannelDetails patientDetails = notificationChannelUpsertService.upsertNotificationChannel(actor, req);
        return ResponseEntity.ok(patientDetails);
    }
/*
    @Operation(summary = "Update existing notification channel by ID")
    @PutMapping("/{notif_code}")
    public ResponseEntity<NotificationChannelDTO> update(@PathVariable String id, @RequestBody NotificationChannelDTO dto) {
        return ResponseEntity.ok(notificationChannelService.updateNotificationChannel(id, dto));
    }*/

    @PostMapping("/{notifCode}/update")
    @Operation(summary = "Update Notification Channel", description = "Update an existing Notification Channel by Notification Code")
    public ResponseEntity<NotificationChannelDetails> updatePatient(HttpServletRequest request, @PathVariable("notifCode") String  notifCode, @Valid @RequestBody NotificationChannelUpsertReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setNotifCode(notifCode);
        NotificationChannelDetails patientDetails = notificationChannelUpsertService.upsertNotificationChannel(staff, req);
        return ResponseEntity.ok(patientDetails);
    }

    @Operation(summary = "Get notification channel by ID")
    @GetMapping("/{notif_code}")
    public ResponseEntity<NotificationChannelDTO> getById(@PathVariable String notif_code) {
        return ResponseEntity.ok(notificationChannelService.getNotificationChannelById(notif_code));
    }

    /*@Operation(summary = "Delete notification channel by ID")
    @DeleteMapping("/{notif_code}")
    public ResponseEntity<Void> delete(@PathVariable String notif_code) {
        notificationChannelService.deleteNotificationChannel(notif_code);
        return ResponseEntity.noContent().build();
    }*/


    @Operation(summary = "Search facilities with filters")
    @PostMapping("/search")
    public ResponseEntity<PageResponse<NotificationChannelDTO>> searchNotificationChannel(@RequestBody NotificationChannelSearchRequest request) {
        var result = notificationChannelService.searchNotificationChannels(request);

        var response = new PageResponse<>(
                result.getContent().stream().map(NotificationChannelResponseDto::toDTO).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );

        return ResponseEntity.ok(response);
    }

/*
    @PostMapping("/{notifCode}/deactivate")
    @Operation(summary = "Deactivate Notification channel", description = "Deactivate a Notification channel with a reason")
    public ResponseEntity<NotificationChannelDetails> deactivateNotificationChannel(HttpServletRequest request, @PathVariable("notifCode") String notifCode, @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var notificationChannelDetails = notificationChannelUpsertService.deactivateNotificationChannel(actor, notifCode, req.getReason());
        return ResponseEntity.ok(notificationChannelDetails);
    }*/


    @PostMapping("/{notifCode}/deactivate")
    @Operation(summary = "Deactivate Notification channel", description = "Deactivate a Notification channel with a reason")
    public ResponseEntity<NotificationChannelDetails> deactivateNotificationChannel(HttpServletRequest request, @PathVariable("notifCode") String notifCode) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var notificationChannelDetails = notificationChannelUpsertService.deactivateNotificationChannel(actor, notifCode);
        return ResponseEntity.ok(notificationChannelDetails);
    }
}