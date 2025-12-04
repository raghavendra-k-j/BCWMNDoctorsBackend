package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.models.FrontDeskDashboardResponse;
import sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.services.FrontDeskDashboardService;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class FrontDeskDashboardController {

    private final FrontDeskDashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<FrontDeskDashboardResponse> getStats(HttpServletRequest request) {

        // Optional: permission check
        // CurrentStaff staff = currentStaffService.requireFromRequest(request);
        // staffAccessService.checkPermission(staff, Permissions.DASHBOARD_VIEW);

        FrontDeskDashboardResponse stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }
}
