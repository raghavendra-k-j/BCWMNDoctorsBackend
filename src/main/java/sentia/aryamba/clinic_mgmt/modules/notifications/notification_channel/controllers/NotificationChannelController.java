package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelResponseDto;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service.NotificationChannelService;

@RestController
@RequestMapping("/api/notification-channel")
@RequiredArgsConstructor
public class NotificationChannelController {

    private final NotificationChannelService notificationChannelService;

    @Operation(summary = "Create new notification channel")
    @PostMapping
    public ResponseEntity<NotificationChannelDTO> create(@RequestBody NotificationChannelDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationChannelService.createNotificationChannel(dto));
    }

    @Operation(summary = "Update existing notification channel by ID")
    @PutMapping("/{notif_code}")
    public ResponseEntity<NotificationChannelDTO> update(@PathVariable String id, @RequestBody NotificationChannelDTO dto) {
        return ResponseEntity.ok(notificationChannelService.updateNotificationChannel(id, dto));
    }

    @Operation(summary = "Get notification channel by ID")
    @GetMapping("/{notif_code}")
    public ResponseEntity<NotificationChannelDTO> getById(@PathVariable String notif_code) {
        return ResponseEntity.ok(notificationChannelService.getNotificationChannelById(notif_code));
    }

    @Operation(summary = "Delete notification channel by ID")
    @DeleteMapping("/{notif_code}")
    public ResponseEntity<Void> delete(@PathVariable String notif_code) {
        notificationChannelService.deleteNotificationChannel(notif_code);
        return ResponseEntity.noContent().build();
    }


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
}