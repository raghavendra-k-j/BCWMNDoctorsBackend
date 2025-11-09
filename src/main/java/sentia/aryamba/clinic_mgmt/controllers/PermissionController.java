package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.PermissionSeedService;

@RequestMapping("/permissions")
@RestController
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionSeedService permissionSeedService;

    @PostMapping("/seed")
    public ResponseEntity<String> seedPermissions() {
        permissionSeedService.seedPermissions();
        return ResponseEntity.ok("Permissions seeded successfully");
    }
}