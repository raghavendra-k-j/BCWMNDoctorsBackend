package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.TimeSlotMetaDataRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimeSlotGenerationService {

    private final FacilityHolidayRepository holidayRepo;
    private final DoctorNonWorkingDayRepository leaveRepo;
    private final DoctorTimeslotRepository timeslotRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final DoctorAvailabilityRepository doctorAvailabilityRepository;
    private final TimeSlotMetaDataRepository timeSlotMetaDataRepository;
    private static final int GENERATION_MONTHS = 3;


    @Async("asyncExecutor")
    public void generateDoctorTimeslotsAsync(CurrentStaff actor) {
        try {
            log.info("Generating slots for doctor");

            LocalDate generationStart = null;
            LocalDate generationEnd = null;

                List<DoctorAvailability> availabilityList =
                        doctorAvailabilityRepository.findAvailabilityForSlotGeneration();

                for (DoctorAvailability availability : availabilityList) {

                    TimeslotsMetadataEntity meta = timeSlotMetaDataRepository.findTopByLastGeneratedAvailabilityIdAndIsActiveTrueOrderByCreatedAtDesc(availability.getAvailabilityId());

                    if (meta == null) {
                        generationStart = availability.getEffectiveFrom();

                        Long daysDiff = ChronoUnit.DAYS.between(generationStart,availability.getEffectiveTo());

                        if(daysDiff > 90)
                            generationEnd =
                                    generationStart.plusMonths(GENERATION_MONTHS);
                        else
                            generationEnd = availability.getEffectiveTo();
                    } else {

                        // 🔥 Only generate next chunk AFTER 1 month
                        if (meta.getLastGeneratedDate()
                                .plusMonths(1)
                                .isAfter(LocalDate.now())) {
                            continue;
                        }

                        generationStart =
                                meta.getEndDate().plusDays(1);

                        Long daysDiff = ChronoUnit.DAYS.between(generationStart,availability.getEffectiveTo());

                        if(daysDiff > 90)
                            generationEnd =
                                    generationStart.plusMonths(1);
                        else
                            generationEnd = availability.getEffectiveTo();
                    }

                    // ✅ Stop if already fully generated
                    if (generationStart.isAfter(availability.getEffectiveTo())) {
                        continue;
                    }

                    generateSlotsForDate(
                            availability,generationStart,generationEnd,actor);

                    TimeslotsMetadataEntity newMeta = new TimeslotsMetadataEntity();
                    newMeta.setLastGeneratedDate(LocalDate.now());
                    newMeta.setDoctorId(availability.getDoctorId());
                    newMeta.setLastGeneratedAvailabilityId(availability.getAvailabilityId());
                    newMeta.setStartDate(generationStart);
                    newMeta.setEndDate(generationEnd);
                    timeSlotMetaDataRepository.save(newMeta);
                }

            log.info("✔ Slots generated ");

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }

    void generateSlotsForDate(DoctorAvailability availability, LocalDate startDate, LocalDate endDate, CurrentActor actor) {


        // Fetch Holidays
        List<LocalDate> holidays = null;

        if(availability.getIncludeFacilityHoliday() != null && availability.getIncludeFacilityHoliday()) {
            holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetweenAndIsActiveTrue(availability.getFacilityId(), startDate, endDate)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());
        }

        // Fetch all leave entries for doctor (covers full-day and partial leaves)
        List<DoctorNonWorkingDay> doctorLeaves = leaveRepo
                .findByDoctorIdAndLeaveDateBetween(availability.getDoctorId(), startDate, endDate);

        Map<LocalDate, List<DoctorNonWorkingDay>> leaveMap = doctorLeaves.stream()
                .collect(Collectors.groupingBy(DoctorNonWorkingDay::getLeaveDate));

        List<DoctorAvailability.DayOfWeek> workingDays = availability.getDayOfWeek();
        List<DoctorTimeslot> batch = new ArrayList<>();

        // LOOP DAY BY DAY
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {

            DoctorAvailability.DayOfWeek dow =
                    DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name());

            // Skip non-working days
            if (!workingDays.contains(dow)) continue;

            // Skip facility holidays
            if (holidays != null &&  holidays.contains(date)) continue;

            // Parse break slots for this specific day
            List<LocalDateTime[]> breakSlots = parseBreakSlotsForDay(
                    availability.getBreakSlots(),
                    DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name()), date
            );

            // Check if doctor has leave on this date
            List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

            // Convert leaves into time intervals
            List<LocalDateTime[]> leaveIntervals = new ArrayList<>();
            for (DoctorNonWorkingDay leave : leavesToday) {
                LocalDateTime fromDateTime, toDateTime;

                if (leave.getFromDateTime() != null)
                    fromDateTime = leave.getLeaveDate().atTime(leave.getFromDateTime());
                else
                    fromDateTime = leave.getLeaveDate().atStartOfDay();

                if (leave.getToDateTime() != null)
                    toDateTime = leave.getLeaveDate().atTime(leave.getToDateTime());
                else
                    toDateTime = leave.getLeaveDate().atStartOfDay();

                leaveIntervals.add(new LocalDateTime[]{
                        fromDateTime,
                        toDateTime
                });
            }

            LocalTime time = availability.getStartTime();


            LocalDateTime dateTime = date.atTime(time);
            LocalDateTime slotEndDateTime = date.atTime(availability.getEndTime());

            while (true) {
                LocalDateTime slotEnd = dateTime.plusMinutes(availability.getSlotDuration());
                if (slotEnd.isAfter(slotEndDateTime)) break;


                // Check break overlap
                LocalDateTime breakEnd = getBlockedIntervalEnd(breakSlots, dateTime, slotEnd);
                if (breakEnd != null) {
                    dateTime = breakEnd;  // jump to end of break
                    continue;
                }

// Check leave overlap (partial leave)
                LocalDateTime leaveEnd = getBlockedIntervalEnd(leaveIntervals, dateTime, slotEnd);
                if (leaveEnd != null) {
                    dateTime = leaveEnd;  // jump to end of leave
                    continue;
                }


                batch.add(DoctorTimeslot.builder()
                        .doctorAvailability(availability)
                        .facilityId(availability.getFacilityId())
                        .branchId(availability.getBranchId())
                        .doctorId(availability.getDoctorId())
                        .slotDate(date)
                        .slotStart(dateTime)
                        .slotEnd(slotEnd)
                        .isBooked(false)
                        .status("Available")
//                            .isActive(true)
                        .createdBy(actor !=null ? actor.getId() : 0)
                                .createdByUserType(actor !=null ? actor.getType(): null)
                                .updatedByUserType(actor !=null ? actor.getType(): null)
                                .updatedBy(actor !=null ? actor.getId():0)
                        .build());

                // BATCH SAVE (prevents OOM)
                if (batch.size() >= 500) {
                    timeslotRepo.saveAll(batch);
                    batch.clear();
                }

//                    time = slotEnd;

                // ---- Move to Next Slot = End + Buffer
                dateTime = slotEnd.plusMinutes(availability.getBufferTime());
            }


        }

        if (!batch.isEmpty()) {
            timeslotRepo.saveAll(batch);
        }
    }


    private LocalDateTime getBlockedIntervalEnd(List<LocalDateTime[]> intervals, LocalDateTime start, LocalDateTime end) {
        for (LocalDateTime[] interval : intervals) {
            LocalDateTime intervalStart = interval[0];
            LocalDateTime intervalEnd = interval[1];

            // Overlap logic (slot overlaps interval)
            if (start.isBefore(intervalEnd) && end.isAfter(intervalStart)) {
                return intervalEnd;   // return when the blocked period ends
            }
        }
        return null;
    }

    private List<LocalDateTime[]> parseBreakSlotsForDay(
            List<BreakSlotDTO> breakSlots,
            DoctorAvailability.DayOfWeek targetDay, LocalDate slotDate
    ) {
        LocalDateTime startDateTime = null, endDateTime = null;
        if (breakSlots == null || breakSlots.isEmpty()) {
            return Collections.emptyList();
        }

        List<LocalDateTime[]> breaks = new ArrayList<>();

        for (BreakSlotDTO slot : breakSlots) {

            String startTime = slot.getStart();
            String endTime = slot.getEnd();

            if (startTime != null && !startTime.isBlank())
                startDateTime = slotDate.atTime(LocalTime.parse(startTime));
            if (endTime != null && !endTime.isBlank())
                endDateTime = slotDate.atTime(LocalTime.parse(endTime));


            if (slot.getDay() != null && slot.getDay().equalsIgnoreCase(targetDay.name()) && startDateTime != null && endDateTime != null) {
                breaks.add(new LocalDateTime[]{
                        startDateTime,
                        endDateTime
                });
            }
        }

        return breaks;
    }


    @Async("asyncExecutor")
    public void inactivateDoctorTimeslots(CurrentStaff actor, Long doctorId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        staffAccessService.ensureAuthorized(actor);

        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "doctorId"));
        }
        if (leaveDate == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "leaveDate"));
        }


        // Perform update
        ResEither<HttpError, List<DoctorTimeslot>> result =
                doInactivateDoctorTimeslots(actor, doctorId, leaveDate, fromTime, toTime);

        if (result.isError()) {
            throw HttpException.fromError(
                    "Failed to inactivate doctor timeslots -" + result.getError(),
                    result.getError()
            );
        }

    }

    @Transactional
    private ResEither<HttpError, List<DoctorTimeslot>> doInactivateDoctorTimeslots(
            CurrentStaff actor, Long doctorId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        // 1. fetch slots for given date & doctor
        List<DoctorTimeslot> slots = timeslotRepo
                .findDoctorTimeslots(doctorId, true, leaveDate, fromTime, toTime, fromTime, toTime);

        ResEither<HttpError, List<DoctorTimeslot>> updatedSlots = deactivateSlots(slots,actor,"Doctor Leave");


        return updatedSlots;
    }

    public boolean isTimeSlotsAvailable(LocalDate date) {

        List<DoctorTimeslot> doctorTimeslotList = timeslotRepo.findBySlotDateAndIsActiveTrue(date);
        if (doctorTimeslotList != null && doctorTimeslotList.size() > 0)
            return true;
        else
            return false;
    }



    @Async("asyncExecutor")
    public void reActivatateDoctorTimeslots(CurrentStaff actor, Long doctorId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        staffAccessService.ensureAuthorized(actor);

        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "doctorId"));
        }
        if (leaveDate == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "leaveDate"));
        }

        // Perform update
        ResEither<HttpError, List<DoctorTimeslot>> result =
                doReactivateDoctorTimeslots(actor, doctorId, leaveDate, fromTime, toTime);

        if (result.isError()) {
            throw HttpException.fromError(
                    "Failed to reactivate doctor timeslots -" + result.getError(),
                    result.getError()
            );
        }

    }

    @Transactional
    private ResEither<HttpError, List<DoctorTimeslot>> doReactivateDoctorTimeslots(
            CurrentStaff actor, Long doctorId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        // 1. fetch slots for given date & doctor
        List<DoctorTimeslot> slots = timeslotRepo
                .findDoctorTimeslots(doctorId, false, leaveDate, fromTime, toTime, fromTime, toTime);


        ResEither<HttpError, List<DoctorTimeslot>>  updatedSlots =  reactivateTimeSlot(slots,actor);

        return updatedSlots;
    }

    @Async("asyncExecutor")
    public void reActivatateDoctorTimeslotsFacilityLevel(CurrentStaff actor, Long facilityId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        staffAccessService.ensureAuthorized(actor);

        if (facilityId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "facilityId"));
        }
        if (leaveDate == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "leaveDate"));
        }

        // Perform update
        ResEither<HttpError, List<DoctorTimeslot>> result =
                doReactivateDoctorTimeslotsFacilityLevel(actor, facilityId, leaveDate, fromTime, toTime);

        if (result.isError()) {
            throw HttpException.fromError(
                    "Failed to reactivate doctor timeslots -" + result.getError(),
                    result.getError()
            );
        }

    }

    @Transactional
    private ResEither<HttpError, List<DoctorTimeslot>> doReactivateDoctorTimeslotsFacilityLevel(
            CurrentStaff actor, Long facilityId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        // 1. fetch slots for given date & doctor
        List<DoctorTimeslot> slots = timeslotRepo
                .findDoctorTimeslotsAtFacilityLevel(facilityId, false, leaveDate, fromTime, toTime, fromTime, toTime);


        ResEither<HttpError, List<DoctorTimeslot>>  updatedSlots =  reactivateTimeSlot(slots,actor);

        return updatedSlots;
    }

    private ResEither<HttpError, List<DoctorTimeslot>>  reactivateTimeSlot(List<DoctorTimeslot> slots, CurrentActor actor) {

        if (slots.isEmpty()) {
            return ResEither.error(
                    HttpError.notFound("No timeslots found for doctor on the given date")
            );
        }

        List<DoctorTimeslot> updatedSlots = new ArrayList<>();

        for (DoctorTimeslot slot : slots) {

            // 2. Clone for audit BEFORE changes
            DoctorTimeslot oldSlot = slot.clone();

            // 3. Apply update
            slot.setIsActive(true);
            slot.setStatus("Available");
            slot.setInactivatedAt(null);
            slot.setInactivatedReason(null);
            slot.setUpdatedBy(actor.getId());
            ;
            slot.setUpdatedAt(LocalDateTime.now());

            // 4. Save slot
            DoctorTimeslot saved = timeslotRepo.save(slot);

            // 5. Audit changes
            auditHelperService.auditUpdates(saved, oldSlot, actor);

            updatedSlots.add(saved);
        }
        return  ResEither.value(updatedSlots);
    }


    public boolean inActivatedTimeSlotsAvailable(LocalDate date) {

        List<DoctorTimeslot> doctorTimeslotList = timeslotRepo.findBySlotDateAndIsActiveFalse(date);
        if (doctorTimeslotList != null && doctorTimeslotList.size() > 0)
            return true;
        else
            return false;
    }

    public boolean checkIsSlotsAvailableForAvailabilityId(Long availabilityId) {

        List<DoctorTimeslot> doctorTimeslotList = timeslotRepo.findByDoctorAvailabilityAvailabilityId(availabilityId);
        if (doctorTimeslotList != null && doctorTimeslotList.size() > 0)
            return true;
        else
            return false;
    }

    @Transactional
    public void deleteSlotsByAvailability(Long availabilityId) {
        timeslotRepo.deleteByAvailabilityId(availabilityId);
        updateTimeSlotMetaData(availabilityId);

    }

    private void updateTimeSlotMetaData(Long availabilityId) {

        TimeslotsMetadataEntity entity = timeSlotMetaDataRepository
                .findByLastGeneratedAvailabilityId(availabilityId)
                .orElseThrow(() -> new RuntimeException("Not found"));

        entity.setIsActive(false);
        entity.setInactivatedAt(LocalDateTime.now());
        entity.setInactivatedReason("Slots are deleted for the availability");

        timeSlotMetaDataRepository.save(entity);
    }

    public void inactivateTimeslots(CurrentStaff actor, LocalDate leaveDate, LocalTime fromTime, LocalTime toTime,Long doctorId ) {
        if (!isTimeSlotsAvailable(leaveDate)) {
            return;
        }

        LocalDateTime from = fromTime != null
                ? leaveDate.atTime(fromTime)
                : null;

        LocalDateTime to = toTime != null
                ? leaveDate.atTime(toTime)
                : null;

        inactivateDoctorTimeslots(
                actor,
               doctorId,
                leaveDate,
                from,
                to
        );
    }

    public void inactivateTimeslotsAtFacilityLevel(CurrentStaff actor, LocalDate leaveDate, LocalTime fromTime, LocalTime toTime,Long facilityId ) {
        if (!isTimeSlotsAvailable(leaveDate)) {
            return;
        }

        LocalDateTime from = fromTime != null
                ? leaveDate.atTime(fromTime)
                : null;

        LocalDateTime to = toTime != null
                ? leaveDate.atTime(toTime)
                : null;

        inactivateDoctorTimeslotsAtFacilityLevel(
                actor,
                facilityId,
                leaveDate,
                from,
                to
        );
    }


    @Async("asyncExecutor")
    public void inactivateDoctorTimeslotsAtFacilityLevel(CurrentStaff actor, Long facilityId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        staffAccessService.ensureAuthorized(actor);

        if (facilityId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "facilityId"));
        }
        if (leaveDate == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "leaveDate"));
        }


        // Perform update
        ResEither<HttpError, List<DoctorTimeslot>> result =
                doInactivateDoctorTimeslotsAtFacilityLevel(actor, facilityId, leaveDate, fromTime, toTime);

        if (result.isError()) {
            throw HttpException.fromError(
                    "Failed to inactivate doctor timeslots -" + result.getError(),
                    result.getError()
            );
        }

    }

    @Transactional
    private ResEither<HttpError, List<DoctorTimeslot>> doInactivateDoctorTimeslotsAtFacilityLevel(
            CurrentStaff actor, Long facilityId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

        // 1. fetch slots for given date & doctor
        List<DoctorTimeslot> slots = timeslotRepo
                .findDoctorTimeslotsAtFacilityLevel(facilityId, true, leaveDate, fromTime, toTime, fromTime, toTime);

        ResEither<HttpError, List<DoctorTimeslot>> updatedSlots = deactivateSlots(slots,actor,"Facility Holiday");

        return updatedSlots;
    }

    ResEither<HttpError, List<DoctorTimeslot>> deactivateSlots(List<DoctorTimeslot> slots, CurrentActor actor, String reason)
    {

        if (slots.isEmpty()) {
            return ResEither.error(
                    HttpError.notFound("No timeslots found for the facility on the given date")
            );
        }

        List<DoctorTimeslot> updatedSlots = new ArrayList<>();

        for (DoctorTimeslot slot : slots) {

            // 2. Clone for audit BEFORE changes
            DoctorTimeslot oldSlot = slot.clone();

            // 3. Apply update
            slot.setIsActive(false);
            slot.setStatus("Unavailable");
            slot.setInactivatedAt(LocalDateTime.now());
            slot.setInactivatedReason(reason);
            slot.setUpdatedBy(actor.getId());
            slot.setUpdatedByUserType(actor.getType());
            slot.setUpdatedAt(LocalDateTime.now());

            // 4. Save slot
            DoctorTimeslot saved = timeslotRepo.save(slot);

            // 5. Audit changes
            auditHelperService.auditUpdates(saved, oldSlot, actor);

            updatedSlots.add(saved);
        }

        return ResEither.value(updatedSlots);
    }


    public void reActivateTimeslots(CurrentStaff actor, LocalTime fromTime, LocalTime toTime, LocalDate leaveDate, Long doctorId) {
        if (!inActivatedTimeSlotsAvailable(leaveDate)) {
            return;
        }

        LocalDateTime from = fromTime != null
                ? leaveDate.atTime(fromTime)
                : null;

        LocalDateTime to = toTime != null
                ? leaveDate.atTime(toTime)
                : null;

        reActivatateDoctorTimeslots(
                actor,
                doctorId,
                leaveDate,
                from,
                to
        );
    }

    public void reActivateTimeslotsAtFacilityLevel(CurrentStaff actor, LocalTime fromTime, LocalTime toTime, LocalDate leaveDate, Long doctorId) {
        if (!inActivatedTimeSlotsAvailable(leaveDate)) {
            return;
        }

        LocalDateTime from = fromTime != null
                ? leaveDate.atTime(fromTime)
                : null;

        LocalDateTime to = toTime != null
                ? leaveDate.atTime(toTime)
                : null;

        reActivatateDoctorTimeslotsFacilityLevel(
                actor,
                doctorId,
                leaveDate,
                from,
                to
        );
    }


    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Kolkata")
    public void ScheduleSlotGeneration() {
        try {
            System.out.println("Schedular Started");
            generateDoctorTimeslotsAsync(null);
        } catch (Exception e) {
            log.error("Scheduler failed", e);
        }
    }
}