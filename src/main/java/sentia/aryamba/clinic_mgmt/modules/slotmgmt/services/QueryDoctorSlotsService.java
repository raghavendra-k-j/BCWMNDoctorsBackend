package sentia.aryamba.clinic_mgmt.modules.slotmgmt.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorInfo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.DoctorSlotListItem;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.QueryDoctorSlotsReq;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.SlotInfo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs.DoctorSlotsProj;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs.QueryDoctorSlotsSpecs;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Service for querying available doctor appointment slots.
 * Implements a rolling window approach where slots in the past or within
 * the cutoff period are automatically filtered out.
 */
@Service
@AllArgsConstructor
@Validated
@Slf4j
public class QueryDoctorSlotsService {

    private final DoctorSlotRepo doctorSlotsRepo;
    private final StaffAccessService staffAccessService;
    private final ObjectMapper objectMapper;
    private final ApptConfigHelper apptConfigHelper;

    /**
     * Queries available doctor slots with rolling cutoff window applied.
     * Effective start time is the maximum of requested start time and current time + cutoff period.
     */
    public PagedRes<DoctorSlotListItem> queryDoctorSlots(
            @NotNull CurrentActor actor,
            @Valid QueryDoctorSlotsReq req) {

        // Verify permissions
        if (actor.getType().isStaff()) {
            staffAccessService.checkAnyPermission(
                    actor.asStaff(),
                    Permissions.ONLINE_APPOINTMENTS_CREATE,
                    Permissions.ONLINE_APPOINTMENTS_RESCHEDULE
            );
        }


        // Normalize and set defaults
        req = req != null ? req : new QueryDoctorSlotsReq();
        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        LocalDateTime now = LocalDateTime.now();

        // Default start time is now if not provided
        LocalDateTime requestedStartsAt = req.getStartsAt() != null
                ? req.getStartsAt()
                : now;

        // Default end time is next day midnight if not provided
        LocalDateTime requestedEndsAt = req.getEndsAt() != null
                ? req.getEndsAt()
                : requestedStartsAt.toLocalDate().plusDays(1).atStartOfDay();

        boolean isReschedule = req.getIsReschedule() != null
                ? req.getIsReschedule()
                : false;

        // Validate time range
        if (!requestedStartsAt.isBefore(requestedEndsAt)) {
            throw new IllegalArgumentException(
                    String.format(
                            "Start time must be before end time. Start: %s, End: %s",
                            requestedStartsAt,
                            requestedEndsAt
                    )
            );
        }

        // Apply minAdvanceBookingMinutes - slots must be at least X minutes in the future
        int minAdvanceBookingMinutes = apptConfigHelper.getMinAdvanceBookingMinutes(actor.getFacilityId(), isReschedule);
        LocalDateTime minAllowedTime = now.plusMinutes(minAdvanceBookingMinutes);

        // Use the later of requested start or cutoff time
        LocalDateTime effectiveStartTime = requestedStartsAt.isAfter(minAllowedTime)
                ? requestedStartsAt
                : minAllowedTime;

        // Check if effective range is valid after cutoff
        if (!effectiveStartTime.isBefore(requestedEndsAt)) {
            log.debug("No slots available: effective start time {} is not before end time {}", effectiveStartTime, requestedEndsAt);
            return new PagedRes<>(
                    Collections.emptyList(),
                    0L,
                    req.getPageNumber(),
                    req.getPageSize()
            );
        }

        // Build query specs with effective time range
        var specs = new QueryDoctorSlotsSpecs();
        specs.setFacilityId(actor.getFacilityId());
        specs.setSearchQuery(req.getSearchQuery());
        specs.setStartsAt(effectiveStartTime);
        specs.setEndsAt(requestedEndsAt);
        specs.setPageNumber(req.getPageNumber());
        specs.setPageSize(req.getPageSize());

        // Query database
        var pagedDbRes = doctorSlotsRepo.queryDoctorSlots(specs);

        // Map projections to response items, filter out nulls
        List<DoctorSlotListItem> items = pagedDbRes.getContent().stream()
                .map(this::mapToDoctorSlotListItem)
                .toList();

        return new PagedRes<>(
                items,
                pagedDbRes.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize()
        );
    }

    /**
     * Maps database projection to API response item.
     * Returns null if mapping fails to allow filtering in stream.
     */
    private DoctorSlotListItem mapToDoctorSlotListItem(@NotNull DoctorSlotsProj proj) {
        DoctorSlotListItem item = new DoctorSlotListItem();

        DoctorInfo doctorInfo = new DoctorInfo();
        doctorInfo.setDoctorId(proj.getDoctorId());
        doctorInfo.setSalutation(proj.getSalutation());
        doctorInfo.setFirstName(proj.getFirstName());
        doctorInfo.setLastName(proj.getLastName());
        doctorInfo.setProfilePictureUrl(proj.getProfilePictureUrl());
        doctorInfo.setShowProfilePicture(proj.getShowProfilePicture());
        doctorInfo.setSpeciality(proj.getSpecialization());
        doctorInfo.setYearsOfExperience(proj.getYearsOfExperience());
        item.setDoctor(doctorInfo);

        // Parse and attach slots
        item.setSlots(parseSlots(proj.getSlotsJson()));

        return item;
    }

    /**
     * Parses JSON string to list of SlotInfo objects.
     * Returns empty list on parsing failure to allow partial results.
     */
    private List<SlotInfo> parseSlots(String slotsJson) {
        if (slotsJson == null || slotsJson.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            // Parse JSON to generic list first
            List<?> rawList = objectMapper.readValue(slotsJson, List.class);
            if (rawList == null || rawList.isEmpty()) {
                return Collections.emptyList();
            }
            // Convert to typed SlotInfo list
            List<SlotInfo> slots = objectMapper.convertValue(rawList, objectMapper.getTypeFactory().constructCollectionType(List.class, SlotInfo.class));
            // Sort slots by start time in ascending order
            slots.sort(Comparator.comparing(SlotInfo::getStartsAt));
            return slots;
        } catch (JsonProcessingException e) {
            log.error("Failed to parse slots JSON: {}", slotsJson, e);
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Unexpected error parsing slots JSON: {}", slotsJson, e);
            return Collections.emptyList();
        }
    }
}