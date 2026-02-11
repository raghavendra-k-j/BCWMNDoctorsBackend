package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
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
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
            final Long[] availabilityId = new Long[1];

            Long maxAvailabilityId = timeSlotMetaDataRepository.findMaxLastGeneratedAvailabilityId();

            LocalDate generationStart;

            List<Long> doctorIds = doctorAvailabilityRepository.findDistinctActiveDoctors();


            for (Long doctorId : doctorIds) {


                TimeslotsMetadataEntity meta = timeSlotMetaDataRepository.findTopByDoctorIdOrderByCreatedAtDesc(doctorId);
                               /* .orElseGet(() -> timeSlotMetaDataRepository.save(
                                        TimeslotsMetadataEntity.builder()
                                                .doctorId(doctorId)
                                                .lastGeneratedDate(LocalDate.now())
                                                .build()));*/

                if(meta == null)
                {
                    generationStart = LocalDate.now();
                }else
                 generationStart =
                        meta.getEndDate().plusDays(1);

                LocalDate generationEnd =
                        LocalDate.now().plusMonths(GENERATION_MONTHS);


                List<DoctorAvailability> availabilityList =
                        doctorAvailabilityRepository.findByDoctorIdAndIsActiveTrue(doctorId);

                if (availabilityList.isEmpty())
                    continue;

                for (DoctorAvailability availability : availabilityList) {

                    LocalDate availabilityStart = availability.getEffectiveFrom();
                    LocalDate availabilityEnd = availability.getEffectiveTo();

                    // If effectiveTo is null → treat as open-ended
                    if (availabilityEnd == null) {
                        availabilityEnd = generationEnd;
                    }


                    // 🔹 Check overlap with next 3 months
                    boolean overlaps =
                            !availabilityStart.isAfter(generationEnd) &&
                                    !availabilityEnd.isBefore(generationStart);

                    if (!overlaps) {
                        continue; // Skip this availability
                    }

                    // 🔹 Calculate actual generation window
                    LocalDate actualStart =
                            availabilityStart.isAfter(generationStart)
                                    ? availabilityStart
                                    : generationStart;

                    LocalDate actualEnd =
                            availabilityEnd.isBefore(generationEnd)
                                    ? availabilityEnd
                                    : generationEnd;


                    generateSlotsForDate(
                            availability, actor.getId(),actualStart, actualEnd);
                }

                TimeslotsMetadataEntity newMeta = new TimeslotsMetadataEntity();
                newMeta.setLastGeneratedDate(LocalDate.now());
                newMeta.setDoctorId(doctorId);
                newMeta.setStartDate(generationStart);
                newMeta.setEndDate(generationEnd);
                timeSlotMetaDataRepository.save(newMeta);

               /* for (LocalDate date = startDate;
                     !date.isAfter(endDate);
                     date = date.plusDays(1)) {

                    if (leaveRepo.existsFullDayLeave(doctorId, date)) continue;

                    DayOfWeek day = date.getDayOfWeek();

                    availabilityList.stream()
//                            .filter(a -> a.getDayOfWeek() == day)
                            .forEach(a -> {

                                availabilityId[0] = a.getAvailabilityId(); // or a.getAvailabilityId()
                                generateSlotsForDate(a, actor.getId());
                            });


                }*/
            }

           /* timeSlotMetaDataRepository.save(
                    TimeslotsMetadataEntity.builder()
                            .lastGeneratedAvailabilityId(availabilityId[0])
                            .build());*/

            log.info("✔ Slots generated ");

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }

    void generateSlotsForDate(DoctorAvailability availability, Long staffId, LocalDate startDate, LocalDate endDate)
    {
//        LocalDate startDate = availability.getEffectiveFrom();
//        LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
//                .orElse(startDate.plusMonths(3)); // default 3 months

        // Fetch Holidays
        List<LocalDate> holidays = holidayRepo
                .findByFacilityIdAndHolidayDateBetweenAndIsActive(availability.getFacilityId(), startDate, endDate,true)
                .stream().map(FacilityHoliday::getHolidayDate)
                .collect(Collectors.toList());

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
            if (holidays.contains(date)) continue;

            // Parse break slots for this specific day
            List<LocalDateTime[]> breakSlots = parseBreakSlotsForDay(
                    availability.getBreakSlots(),
                    DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name()),date
            );

            // Check if doctor has leave on this date
            List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

            // Convert leaves into time intervals
            List<LocalDateTime[]> leaveIntervals = new ArrayList<>();
            for (DoctorNonWorkingDay leave : leavesToday) {
                LocalDateTime fromDateTime,toDateTime;

                if(leave.getFromDateTime()!=null)
                    fromDateTime = leave.getLeaveDate().atTime(leave.getFromDateTime());
                else
                    fromDateTime = leave.getLeaveDate().atStartOfDay();

                if(leave.getToDateTime() != null)
                    toDateTime = leave.getLeaveDate().atTime(leave.getToDateTime());
                else
                    toDateTime = leave.getLeaveDate().atStartOfDay();

                leaveIntervals.add(new LocalDateTime[]{
                        fromDateTime,
                        toDateTime
                });
            }

            LocalTime time = availability.getStartTime();

//                LocalDate slotDate = LocalDate.now();

            LocalDateTime dateTime = date.atTime(time);
            LocalDateTime slotEndDateTime = date.atTime(availability.getEndTime());

            while (true) {
                LocalDateTime slotEnd = dateTime.plusMinutes(availability.getSlotDuration());
                if (slotEnd.isAfter(slotEndDateTime)) break;

                   /* boolean insideBreak = isInBreak(breakSlots, time, slotEnd);
                    boolean insideLeave = isInBreak(leaveIntervals, time, slotEnd);
*/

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

                    /*if (insideBreak || insideLeave) {
                        time = slotEnd;
                        continue;
                    }*/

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
                        .createdBy(staffId)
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


    @Async("asyncExecutor")
    public void generateDoctorTimeslotsAsyncOld(DoctorAvailability availability, CurrentStaff actor) {
        try {
            log.info("Generating slots for doctor: {}", availability.getDoctorId());

            LocalDate startDate = availability.getEffectiveFrom();
            LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
                    .orElse(startDate.plusMonths(3)); // default 3 months

            // Fetch Holidays
            List<LocalDate> holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetweenAndIsActive(availability.getFacilityId(), startDate, endDate,true)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());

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
                if (holidays.contains(date)) continue;

                // Parse break slots for this specific day
                List<LocalDateTime[]> breakSlots = parseBreakSlotsForDay(
                        availability.getBreakSlots(),
                        DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name()),date
                );

                // Check if doctor has leave on this date
                List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

                // Convert leaves into time intervals
                List<LocalDateTime[]> leaveIntervals = new ArrayList<>();
                for (DoctorNonWorkingDay leave : leavesToday) {
                    LocalDateTime fromDateTime,toDateTime;

                    if(leave.getFromDateTime()!=null)
                        fromDateTime = leave.getLeaveDate().atTime(leave.getFromDateTime());
                    else
                        fromDateTime = leave.getLeaveDate().atStartOfDay();

                    if(leave.getToDateTime() != null)
                        toDateTime = leave.getLeaveDate().atTime(leave.getToDateTime());
                    else
                        toDateTime = leave.getLeaveDate().atStartOfDay();

                    leaveIntervals.add(new LocalDateTime[]{
                            fromDateTime,
                            toDateTime
                    });
                }

                LocalTime time = availability.getStartTime();

//                LocalDate slotDate = LocalDate.now();

                LocalDateTime dateTime = date.atTime(time);
                LocalDateTime slotEndDateTime = date.atTime(availability.getEndTime());

                while (true) {
                    LocalDateTime slotEnd = dateTime.plusMinutes(availability.getSlotDuration());
                    if (slotEnd.isAfter(slotEndDateTime)) break;

                   /* boolean insideBreak = isInBreak(breakSlots, time, slotEnd);
                    boolean insideLeave = isInBreak(leaveIntervals, time, slotEnd);
*/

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

                    /*if (insideBreak || insideLeave) {
                        time = slotEnd;
                        continue;
                    }*/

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
                            .createdBy(actor.getId())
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

            // Save remaining slots
            if (!batch.isEmpty()) {
                timeslotRepo.saveAll(batch);
            }

            log.info("✔ Slots generated for doctor: {}", availability.getDoctorId());

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }


   /* private List<LocalTime[]> parseBreakSlots(List<BreakSlotDTO> breakSlots) {
        if (breakSlots == null) return Collections.emptyList();
        List<LocalTime[]> breaks = new ArrayList<>();
        breaks.add(new LocalTime[]{
                LocalTime.parse(breakSlots.get(0).getStart()),
                LocalTime.parse(breakSlots.get(0).getEnd())});
        return breaks;
    }

    private boolean isInBreak(List<LocalTime[]> breaks, LocalTime start, LocalTime end) {
        for (LocalTime[] b : breaks) {
            if ((start.isAfter(b[0]) || start.equals(b[0])) && start.isBefore(b[1])) {
                return true;
            }
        }
        return false;
    }*/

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
            DoctorAvailability.DayOfWeek targetDay,LocalDate slotDate
    ) {
        LocalDateTime startDateTime = null,endDateTime = null;
        if (breakSlots == null || breakSlots.isEmpty()) {
            return Collections.emptyList();
        }

        List<LocalDateTime[]> breaks = new ArrayList<>();

        for (BreakSlotDTO slot : breakSlots) {

            String startTime = slot.getStart();
            String endTime = slot.getEnd();

            if(startTime != null && !startTime.isBlank())
                startDateTime = slotDate.atTime(LocalTime.parse(startTime));
            if(endTime != null && !endTime.isBlank())
                endDateTime = slotDate.atTime(LocalTime.parse(endTime));


            if (slot.getDay().equalsIgnoreCase(targetDay.name()) && startDateTime!=null && endDateTime != null) {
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

//        getTimeSlotForDateTime(leaveDate,fromTime,toTime);

        // Perform update
        ResEither<HttpError, List<DoctorTimeslot>> result =
                doInactivateDoctorTimeslots(actor, doctorId, leaveDate, fromTime, toTime);

        if (result.isError()) {
            throw HttpException.fromError(
                    "Failed to inactivate doctor timeslots -"+result.getError(),
                    result.getError()
            );
        }

//        return result.getValue();
    }

    @Transactional
    private ResEither<HttpError, List<DoctorTimeslot>> doInactivateDoctorTimeslots(
            CurrentStaff actor, Long doctorId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

//        List<DoctorTimeslot> slots = new ArrayList<>();
        // 1. fetch slots for given date & doctor
        List<DoctorTimeslot> slots = timeslotRepo
                .findDoctorTimeslots(doctorId, true, leaveDate, fromTime, toTime, fromTime, toTime);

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
            slot.setIsActive(false);
            slot.setInactivatedAt(LocalDateTime.now());
            slot.setInactivatedReason("Doctor Leave");
            slot.setUpdatedBy(actor.getId());;
            slot.setUpdatedAt(LocalDateTime.now());

            // 4. Save slot
            DoctorTimeslot saved = timeslotRepo.save(slot);

            // 5. Audit changes
            auditHelperService.auditUpdates(saved, oldSlot, actor);

            updatedSlots.add(saved);
        }

        return ResEither.value(updatedSlots);
    }

    public boolean isTimeSlotsAvailable(LocalDate date) {

        List<DoctorTimeslot> doctorTimeslotList =  timeslotRepo.findBySlotDateAndIsActiveTrue(date);
        if(doctorTimeslotList!=null && doctorTimeslotList.size()>0)
            return true;
        else
            return false;
    }

/*
    private void generateSlotsForAvailability(DoctorAvailability availability, LocalDate startDate, LocalDate endDate) {

        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            if (date.getDayOfWeek() != availability.getDayOfWeek().) {
                continue;
            }

            LocalTime slotStart = availability.getStartTime();

            while (slotStart.plusMinutes(
                    availability.getSlotDurationMinutes()
            ).isBefore(availability.getEndTime())
                    || slotStart.plusMinutes(
                    availability.getSlotDurationMinutes()
            ).equals(availability.getEndTime())) {

                boolean exists =
                        slotRepo.existsByDoctorIdAndAvailabilityIdAndSlotDateAndStartTime(
                                availability.getDoctorId(),
                                availability.getAvailabilityId(),
                                date,
                                slotStart
                        );

                if (!exists) {
                    DoctorSlot slot = DoctorSlot.builder()
                            .doctorId(availability.getDoctorId())
                            .availabilityId(availability.getAvailabilityId())
                            .slotDate(date)
                            .startTime(slotStart)
                            .endTime(slotStart.plusMinutes(
                                    availability.getSlotDurationMinutes()))
                            .status(SlotStatus.AVAILABLE)
                            .build();

                    slotRepo.save(slot);
                }

                slotStart = slotStart.plusMinutes(
                        availability.getSlotDurationMinutes());
            }
        }
    }
*/



    /*@Async("asyncExecutor")
    public void generateDoctorAdditionalTimeslotsAsync(CurrentStaff actor,Long doctorId,Date fromdate,Date toDate,Long facilityId) {
        try {
            log.info("Generating slots for doctor: {}", doctorId);

            LocalDate startDate = availability.getEffectiveFrom();
            LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
                    .orElse(startDate.plusMonths(3)); // default 3 months

            // Fetch Holidays
            List<LocalDate> holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetween(availability.getFacilityId(), startDate, endDate)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());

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
                if (holidays.contains(date)) continue;

                // Parse break slots for this specific day
                List<LocalTime[]> breakSlots = parseBreakSlotsForDay(
                        availability.getBreakSlots(),
                        DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name())
                );

                // Check if doctor has leave on this date
                List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

                // Convert leaves into time intervals
                List<LocalTime[]> leaveIntervals = new ArrayList<>();
                for (DoctorNonWorkingDay leave : leavesToday) {
                    leaveIntervals.add(new LocalTime[]{
                            leave.getFromDateTime(),
                            leave.getToDateTime()
                    });
                }

                LocalTime time = availability.getStartTime();

                while (true) {
                    LocalTime slotEnd = time.plusMinutes(availability.getSlotDuration());
                    if (slotEnd.isAfter(availability.getEndTime())) break;

                   *//* boolean insideBreak = isInBreak(breakSlots, time, slotEnd);
                    boolean insideLeave = isInBreak(leaveIntervals, time, slotEnd);
*//*

                    // Check break overlap
                    LocalTime breakEnd = getBlockedIntervalEnd(breakSlots, time, slotEnd);
                    if (breakEnd != null) {
                        time = breakEnd;  // jump to end of break
                        continue;
                    }

// Check leave overlap (partial leave)
                    LocalTime leaveEnd = getBlockedIntervalEnd(leaveIntervals, time, slotEnd);
                    if (leaveEnd != null) {
                        time = leaveEnd;  // jump to end of leave
                        continue;
                    }

                    *//*if (insideBreak || insideLeave) {
                        time = slotEnd;
                        continue;
                    }*//*

                    batch.add(DoctorTimeslot.builder()
                            .doctorAvailability(availability)
                            .facilityId(availability.getFacilityId())
                            .branchId(availability.getBranchId())
                            .doctorId(availability.getDoctorId())
                            .slotDate(date)
                            .slotStart(time)
                            .slotEnd(slotEnd)
                            .isBooked(false)
//                            .isActive(true)
                            .createdBy(actor.getId())
                            .build());

                    // BATCH SAVE (prevents OOM)
                    if (batch.size() >= 500) {
                        timeslotRepo.saveAll(batch);
                        batch.clear();
                    }

                    time = slotEnd;
                }
            }

            // Save remaining slots
            if (!batch.isEmpty()) {
                timeslotRepo.saveAll(batch);
            }

            log.info("✔ Slots generated for doctor: {}", availability.getDoctorId());

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }*/

}


/*
package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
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
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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


    @Async("asyncExecutor")
    public void generateDoctorTimeslotsAsync(CurrentStaff actor, LocalDate startDate,LocalDate endDate) {
        try {
            log.info("Generating slots for doctor");
            final Long[] availabilityId = new Long[1];

            Long maxAvailabilityId = timeSlotMetaDataRepository.findMaxLastGeneratedAvailabilityId();

            List<Long> doctorIds = doctorAvailabilityRepository.findDistinctActiveDoctors();

            for (Long doctorId : doctorIds) {

                List<DoctorAvailability> availabilityList =
                        doctorAvailabilityRepository.findByDoctorIdAndIsActiveTrue(doctorId);

                if (availabilityList.isEmpty()) continue;

                for (LocalDate date = startDate;
                     !date.isAfter(endDate);
                     date = date.plusDays(1)) {

                    if (leaveRepo.existsFullDayLeave(doctorId, date)) continue;

                    DayOfWeek day = date.getDayOfWeek();

                    availabilityList.stream()
//                            .filter(a -> a.getDayOfWeek() == day)
                            .forEach(a -> {

                                    availabilityId[0] = a.getAvailabilityId(); // or a.getAvailabilityId()
                    generateSlotsForDate(a, actor.getId());
                });


                }
            }

            timeSlotMetaDataRepository.save(
                    TimeslotsMetadataEntity.builder()
                            .lastGeneratedAvailabilityId(availabilityId[0])
                            .build());

            log.info("✔ Slots generated ");

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }

    void generateSlotsForDate(DoctorAvailability availability, Long staffId)
        {
            LocalDate startDate = availability.getEffectiveFrom();
            LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
                    .orElse(startDate.plusMonths(3)); // default 3 months

            // Fetch Holidays
            List<LocalDate> holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetweenAndIsActive(availability.getFacilityId(), startDate, endDate,true)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());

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
                if (holidays.contains(date)) continue;

                // Parse break slots for this specific day
                List<LocalDateTime[]> breakSlots = parseBreakSlotsForDay(
                        availability.getBreakSlots(),
                        DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name()),date
                );

                // Check if doctor has leave on this date
                List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

                // Convert leaves into time intervals
                List<LocalDateTime[]> leaveIntervals = new ArrayList<>();
                for (DoctorNonWorkingDay leave : leavesToday) {
                    LocalDateTime fromDateTime,toDateTime;

                    if(leave.getFromDateTime()!=null)
                        fromDateTime = leave.getLeaveDate().atTime(leave.getFromDateTime());
                    else
                        fromDateTime = leave.getLeaveDate().atStartOfDay();

                    if(leave.getToDateTime() != null)
                        toDateTime = leave.getLeaveDate().atTime(leave.getToDateTime());
                    else
                        toDateTime = leave.getLeaveDate().atStartOfDay();

                    leaveIntervals.add(new LocalDateTime[]{
                            fromDateTime,
                            toDateTime
                    });
                }

                LocalTime time = availability.getStartTime();

//                LocalDate slotDate = LocalDate.now();

                LocalDateTime dateTime = date.atTime(time);
                LocalDateTime slotEndDateTime = date.atTime(availability.getEndTime());

                while (true) {
                    LocalDateTime slotEnd = dateTime.plusMinutes(availability.getSlotDuration());
                    if (slotEnd.isAfter(slotEndDateTime)) break;

                   */
/* boolean insideBreak = isInBreak(breakSlots, time, slotEnd);
                    boolean insideLeave = isInBreak(leaveIntervals, time, slotEnd);
*//*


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

                    */
/*if (insideBreak || insideLeave) {
                        time = slotEnd;
                        continue;
                    }*//*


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
                            .createdBy(staffId)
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
        }


    @Async("asyncExecutor")
    public void generateDoctorTimeslotsAsyncOld(DoctorAvailability availability, CurrentStaff actor) {
        try {
            log.info("Generating slots for doctor: {}", availability.getDoctorId());

            LocalDate startDate = availability.getEffectiveFrom();
            LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
                    .orElse(startDate.plusMonths(3)); // default 3 months

            // Fetch Holidays
            List<LocalDate> holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetweenAndIsActive(availability.getFacilityId(), startDate, endDate,true)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());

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
                if (holidays.contains(date)) continue;

                // Parse break slots for this specific day
                List<LocalDateTime[]> breakSlots = parseBreakSlotsForDay(
                        availability.getBreakSlots(),
                        DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name()),date
                );

                // Check if doctor has leave on this date
                List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

                // Convert leaves into time intervals
                List<LocalDateTime[]> leaveIntervals = new ArrayList<>();
                for (DoctorNonWorkingDay leave : leavesToday) {
                    LocalDateTime fromDateTime,toDateTime;

                    if(leave.getFromDateTime()!=null)
                        fromDateTime = leave.getLeaveDate().atTime(leave.getFromDateTime());
                    else
                        fromDateTime = leave.getLeaveDate().atStartOfDay();

                    if(leave.getToDateTime() != null)
                        toDateTime = leave.getLeaveDate().atTime(leave.getToDateTime());
                    else
                        toDateTime = leave.getLeaveDate().atStartOfDay();

                    leaveIntervals.add(new LocalDateTime[]{
                            fromDateTime,
                            toDateTime
                    });
                }

                LocalTime time = availability.getStartTime();

//                LocalDate slotDate = LocalDate.now();

                LocalDateTime dateTime = date.atTime(time);
                LocalDateTime slotEndDateTime = date.atTime(availability.getEndTime());

                while (true) {
                    LocalDateTime slotEnd = dateTime.plusMinutes(availability.getSlotDuration());
                    if (slotEnd.isAfter(slotEndDateTime)) break;

                   */
/* boolean insideBreak = isInBreak(breakSlots, time, slotEnd);
                    boolean insideLeave = isInBreak(leaveIntervals, time, slotEnd);
*//*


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

                    */
/*if (insideBreak || insideLeave) {
                        time = slotEnd;
                        continue;
                    }*//*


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
                            .createdBy(actor.getId())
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

            // Save remaining slots
            if (!batch.isEmpty()) {
                timeslotRepo.saveAll(batch);
            }

            log.info("✔ Slots generated for doctor: {}", availability.getDoctorId());

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }


   */
/* private List<LocalTime[]> parseBreakSlots(List<BreakSlotDTO> breakSlots) {
        if (breakSlots == null) return Collections.emptyList();
        List<LocalTime[]> breaks = new ArrayList<>();
        breaks.add(new LocalTime[]{
                LocalTime.parse(breakSlots.get(0).getStart()),
                LocalTime.parse(breakSlots.get(0).getEnd())});
        return breaks;
    }

    private boolean isInBreak(List<LocalTime[]> breaks, LocalTime start, LocalTime end) {
        for (LocalTime[] b : breaks) {
            if ((start.isAfter(b[0]) || start.equals(b[0])) && start.isBefore(b[1])) {
                return true;
            }
        }
        return false;
    }*//*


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
            DoctorAvailability.DayOfWeek targetDay,LocalDate slotDate
    ) {
        LocalDateTime startDateTime = null,endDateTime = null;
        if (breakSlots == null || breakSlots.isEmpty()) {
            return Collections.emptyList();
        }

        List<LocalDateTime[]> breaks = new ArrayList<>();

        for (BreakSlotDTO slot : breakSlots) {

            String startTime = slot.getStart();
            String endTime = slot.getEnd();

            if(startTime != null && !startTime.isBlank())
             startDateTime = slotDate.atTime(LocalTime.parse(startTime));
            if(endTime != null && !endTime.isBlank())
             endDateTime = slotDate.atTime(LocalTime.parse(endTime));


            if (slot.getDay().equalsIgnoreCase(targetDay.name()) && startDateTime!=null && endDateTime != null) {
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

//        getTimeSlotForDateTime(leaveDate,fromTime,toTime);

        // Perform update
        ResEither<HttpError, List<DoctorTimeslot>> result =
                doInactivateDoctorTimeslots(actor, doctorId, leaveDate, fromTime, toTime);

        if (result.isError()) {
            throw HttpException.fromError(
                    "Failed to inactivate doctor timeslots -"+result.getError(),
                    result.getError()
            );
        }

//        return result.getValue();
    }

    @Transactional
    private ResEither<HttpError, List<DoctorTimeslot>> doInactivateDoctorTimeslots(
            CurrentStaff actor, Long doctorId, LocalDate leaveDate, LocalDateTime fromTime, LocalDateTime toTime) {

//        List<DoctorTimeslot> slots = new ArrayList<>();
        // 1. fetch slots for given date & doctor
        List<DoctorTimeslot> slots = timeslotRepo
                .findDoctorTimeslots(doctorId, true, leaveDate, fromTime, toTime, fromTime, toTime);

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
            slot.setIsActive(false);
            slot.setInactivatedAt(LocalDateTime.now());
            slot.setInactivatedReason("Doctor Leave");
            slot.setUpdatedBy(actor.getId());;
            slot.setUpdatedAt(LocalDateTime.now());

            // 4. Save slot
            DoctorTimeslot saved = timeslotRepo.save(slot);

            // 5. Audit changes
            auditHelperService.auditUpdates(saved, oldSlot, actor);

            updatedSlots.add(saved);
        }

        return ResEither.value(updatedSlots);
    }

    public boolean isTimeSlotsAvailable(LocalDate date) {

       List<DoctorTimeslot> doctorTimeslotList =  timeslotRepo.findBySlotDateAndIsActiveTrue(date);
       if(doctorTimeslotList!=null && doctorTimeslotList.size()>0)
           return true;
       else
           return false;
    }


    */
/*@Async("asyncExecutor")
    public void generateDoctorAdditionalTimeslotsAsync(CurrentStaff actor,Long doctorId,Date fromdate,Date toDate,Long facilityId) {
        try {
            log.info("Generating slots for doctor: {}", doctorId);

            LocalDate startDate = availability.getEffectiveFrom();
            LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
                    .orElse(startDate.plusMonths(3)); // default 3 months

            // Fetch Holidays
            List<LocalDate> holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetween(availability.getFacilityId(), startDate, endDate)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());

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
                if (holidays.contains(date)) continue;

                // Parse break slots for this specific day
                List<LocalTime[]> breakSlots = parseBreakSlotsForDay(
                        availability.getBreakSlots(),
                        DoctorAvailability.DayOfWeek.valueOf(date.getDayOfWeek().name())
                );

                // Check if doctor has leave on this date
                List<DoctorNonWorkingDay> leavesToday = leaveMap.getOrDefault(date, List.of());

                // Convert leaves into time intervals
                List<LocalTime[]> leaveIntervals = new ArrayList<>();
                for (DoctorNonWorkingDay leave : leavesToday) {
                    leaveIntervals.add(new LocalTime[]{
                            leave.getFromDateTime(),
                            leave.getToDateTime()
                    });
                }

                LocalTime time = availability.getStartTime();

                while (true) {
                    LocalTime slotEnd = time.plusMinutes(availability.getSlotDuration());
                    if (slotEnd.isAfter(availability.getEndTime())) break;

                   *//*
*/
/* boolean insideBreak = isInBreak(breakSlots, time, slotEnd);
                    boolean insideLeave = isInBreak(leaveIntervals, time, slotEnd);
*//*
*/
/*

                    // Check break overlap
                    LocalTime breakEnd = getBlockedIntervalEnd(breakSlots, time, slotEnd);
                    if (breakEnd != null) {
                        time = breakEnd;  // jump to end of break
                        continue;
                    }

// Check leave overlap (partial leave)
                    LocalTime leaveEnd = getBlockedIntervalEnd(leaveIntervals, time, slotEnd);
                    if (leaveEnd != null) {
                        time = leaveEnd;  // jump to end of leave
                        continue;
                    }

                    *//*
*/
/*if (insideBreak || insideLeave) {
                        time = slotEnd;
                        continue;
                    }*//*
*/
/*

                    batch.add(DoctorTimeslot.builder()
                            .doctorAvailability(availability)
                            .facilityId(availability.getFacilityId())
                            .branchId(availability.getBranchId())
                            .doctorId(availability.getDoctorId())
                            .slotDate(date)
                            .slotStart(time)
                            .slotEnd(slotEnd)
                            .isBooked(false)
//                            .isActive(true)
                            .createdBy(actor.getId())
                            .build());

                    // BATCH SAVE (prevents OOM)
                    if (batch.size() >= 500) {
                        timeslotRepo.saveAll(batch);
                        batch.clear();
                    }

                    time = slotEnd;
                }
            }

            // Save remaining slots
            if (!batch.isEmpty()) {
                timeslotRepo.saveAll(batch);
            }

            log.info("✔ Slots generated for doctor: {}", availability.getDoctorId());

        } catch (Exception ex) {
            log.error("Failed to generate slots: {}", ex.getMessage(), ex);
        }
    }*//*


}
*/
