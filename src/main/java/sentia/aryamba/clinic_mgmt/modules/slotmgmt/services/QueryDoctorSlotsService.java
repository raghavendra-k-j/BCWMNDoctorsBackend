package sentia.aryamba.clinic_mgmt.modules.slotmgmt.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorInfo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.QueryDoctorSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.SlotInfo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs.DoctorSlotsProj;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs.QueryDoctorSlotsSpecs;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class QueryDoctorSlotsService {

    private final DoctorSlotRepo doctorSlotsRepo;
    private final StaffAccessService staffAccessService;
    private final ObjectMapper objectMapper;

    public PagedRes<DoctorSlotListItem> queryDoctorSlots(CurrentStaff actor, QueryDoctorSlotsReq req) {
        // TODO: Add Permissions
        staffAccessService.ensureAuthorized(actor);

        // Sanitize and normalize request parameters
        if (req == null) {
            req = new QueryDoctorSlotsReq();
        }
        req.normalizePageParams();
        req.setSearchQuery(StringUtils.trimToNull(req.getSearchQuery()));
        if (req.getAppointmentDate() == null) {
            // Default to today's date if not provided
            req.setAppointmentDate(LocalDateTime.now().toLocalDate());
        }

        var specs = getQueryDoctorSlotsSpecs(actor, req);

        // Query the Repo
        var pagedDbRes = doctorSlotsRepo.queryDoctorSlotsTemp(specs);

        // Convert to PagedRes<DoctorSlotListItem>
        var items = pagedDbRes.getContent().stream()
                .map(this::toDoctorSlotListItem)
                .toList();

        // Return the paged response
        return new PagedRes<>(
                items,
                pagedDbRes.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize()
        );
    }

    private QueryDoctorSlotsSpecs getQueryDoctorSlotsSpecs(CurrentStaff actor, QueryDoctorSlotsReq req) {
        LocalDate appointmentDate = req.getAppointmentDate();
        LocalDateTime starts = appointmentDate.atStartOfDay();
        LocalDateTime ends = appointmentDate.plusDays(1).atStartOfDay();

        // Build Query Specs for the Repo
        var specs = new QueryDoctorSlotsSpecs(
                actor.getFacilityId(),
                actor.getBranchId(),
                req.getSearchQuery(),
                starts,
                ends
        );
        specs.setPageNumber(req.getPageNumber());
        specs.setPageSize(req.getPageSize());
        return specs;
    }

    // Maps DoctorSlotsProj to your DTO
    private DoctorSlotListItem toDoctorSlotListItem(DoctorSlotsProj proj) {
        DoctorSlotListItem item = new DoctorSlotListItem();

        // Build the DoctorInfo
        DoctorInfo doctorInfo = new DoctorInfo();
        doctorInfo.setDoctorId(proj.getStaffId());
        doctorInfo.setFirstName(proj.getFirstName());
        doctorInfo.setLastName(proj.getLastName());
        doctorInfo.setProfilePictureUrl(proj.getProfilePictureUrl());
        doctorInfo.setShowProfilePicture(proj.getShowProfilePicture());
        doctorInfo.setSpecialization(proj.getSpecialization());
        doctorInfo.setYearsOfExperience(proj.getYearsOfExperience());
        item.setDoctor(doctorInfo);

        // Build the Slot Using the slotsJson
        List<SlotInfo> slots = parseSlotsJson(proj.getSlotsJson());
        item.setSlots(slots);

        return item;
    }

    private List<SlotInfo> parseSlotsJson(String slotsJson) {
        try {
            return objectMapper.convertValue(
                    objectMapper.readValue(slotsJson, List.class),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, SlotInfo.class)
            );
        } catch (JsonProcessingException e) {
            // TODO: Add proper error handling/logging
            throw new RuntimeException("Failed to parse slots JSON", e);
        }
    }

}
