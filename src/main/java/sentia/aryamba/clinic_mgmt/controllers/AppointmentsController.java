package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.QueryDoctorSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.services.QueryDoctorSlotsService;

@RestController("appointmentsControllerV2")
@RequestMapping("/v2/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments")
public class AppointmentsController {

    private final QueryDoctorSlotsService queryDoctorSlotsService;
    private final CurrentStaffService currentStaffService;

    @PostMapping("/doctor-slots/query")
    public ResponseEntity<PagedRes<DoctorSlotListItem>> queryDoctorSlots(
            HttpServletRequest request,
            @RequestBody QueryDoctorSlotsReq req
    ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<DoctorSlotListItem> result = queryDoctorSlotsService.queryDoctorSlots(actor, req);
        return ResponseEntity.ok(result);
    }
}
