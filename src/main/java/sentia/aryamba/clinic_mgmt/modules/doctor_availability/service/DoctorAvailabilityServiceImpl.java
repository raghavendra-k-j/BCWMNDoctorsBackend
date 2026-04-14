package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto.DoctorAvailabilityDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto.DoctorAvailabilityResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.exception.DoctorAvailabilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorAvailabilityServiceImpl implements DoctorAvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorTimeslotRepository timeslotRepo;
    private final DoctorNonWorkingDayRepository leaveRepo;
    private final FacilityHolidayRepository holidayRepo;

    @Override
    public DoctorAvailabilityDTO createDoctorAvailability(DoctorAvailabilityDTO dto) {
        DoctorAvailability availability = DoctorAvailabilityResponseDTO.toEntity(dto, true);
        availability = availabilityRepository.save(availability);
        // Background async slot generation
        generateDoctorTimeslotsAsync(availability);
        return DoctorAvailabilityResponseDTO.toDTO(availability);
    }

    @Override
    public DoctorAvailabilityDTO updateDoctorAvailability(Long availabilityId, DoctorAvailabilityDTO dto) {
        DoctorAvailability existing = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new DoctorAvailabilityNotFoundException(
                        "DoctorAvailability not found with id: " + availabilityId));

        DoctorAvailability updated = DoctorAvailabilityResponseDTO.toEntity(dto, false);
        updated.setAvailabilityId(existing.getAvailabilityId()); // ensure ID is preserved
        updated = availabilityRepository.save(updated);
        return DoctorAvailabilityResponseDTO.toDTO(updated);
    }

    @Override
    public DoctorAvailabilityDTO getDoctorAvailabilityById(Long availabilityId) {
        DoctorAvailability entity = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new DoctorAvailabilityNotFoundException(
                        "DoctorAvailability not found with id: " + availabilityId));
        return DoctorAvailabilityResponseDTO.toDTO(entity);
    }

    @Override
    public void deleteDoctorAvailability(Long availabilityId) {
        DoctorAvailability entity = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new DoctorAvailabilityNotFoundException(
                        "DoctorAvailability not found with id: " + availabilityId));
        availabilityRepository.delete(entity);
    }

    @Override
    public Page<DoctorAvailabilityDTO> searchDoctorAvailability(String doctorId,
                                                                String dayOfWeek,
                                                                Boolean isActive,
                                                                Pageable pageable) {
        Page<DoctorAvailability> entities = availabilityRepository.findAll((root, query, cb) -> {
            var predicates = cb.conjunction();
            if (doctorId != null && !doctorId.isEmpty()) {
                predicates = cb.and(predicates, cb.equal(root.get("doctorId"), doctorId));
            }
            if (dayOfWeek != null && !dayOfWeek.isEmpty()) {
                predicates = cb.and(predicates, cb.equal(root.get("dayOfWeek"), dayOfWeek.toUpperCase()));
            }
            if (isActive != null) {
                predicates = cb.and(predicates, cb.equal(root.get("isActive"), isActive));
            }
            return predicates;
        }, pageable);

        return entities.map(DoctorAvailabilityResponseDTO::toDTO);
    }

    /**
     * Background Slot Generation
     */
    @Async
    public void generateDoctorTimeslotsAsync(DoctorAvailability availability) {
        try {
            log.info("Generating slots for doctor: {}", availability.getDoctorId());

            LocalDate startDate = availability.getEffectiveFrom();
            LocalDate endDate = Optional.ofNullable(availability.getEffectiveTo())
                    .orElse(startDate.plusMonths(3)); // default 3 months

            // 1. Fetch holidays & leaves
            List<LocalDate> holidays = holidayRepo
                    .findByFacilityIdAndHolidayDateBetweenAndIsActiveTrue(availability.getFacilityId(), startDate, endDate)
                    .stream().map(FacilityHoliday::getHolidayDate)
                    .collect(Collectors.toList());

            List<LocalDate> leaves = leaveRepo
                    .findByDoctorIdAndLeaveDateBetween(availability.getDoctorId(), startDate, endDate)
                    .stream().map(DoctorNonWorkingDay::getLeaveDate)
                    .collect(Collectors.toList());

            // 2. Generate all valid dates based on day of week
            List<DoctorAvailability.DayOfWeek> targetDay = availability.getDayOfWeek();
            List<LocalDate> validDates = new ArrayList<>();

            for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
//                if (d.getDayOfWeek() == targetDay && !holidays.contains(d) && !leaves.contains(d)) {
                if (targetDay.contains(d.getDayOfWeek()) && !holidays.contains(d) && !leaves.contains(d)) {

                    validDates.add(d);
                }
            }

            // 3. Parse break slots

            // 4. Generate slot entries
            List<DoctorTimeslot> allSlots = new ArrayList<>();

            for (LocalDate date : validDates) {

                List<BreakSlotDTO> breaks = parseBreakSlots(availability.getBreakSlots(),date);


                LocalDateTime slotStart = date.atTime(availability.getStartTime());
                while (slotStart.plusMinutes(availability.getSlotDuration()).isBefore(date.atTime(availability.getEndTime()))
                        || slotStart.plusMinutes(availability.getSlotDuration()).equals(availability.getEndTime())) {

                    LocalDateTime slotEnd = slotStart.plusMinutes(availability.getSlotDuration());
                    if (isInBreak(breaks, slotStart, slotEnd,date)) {
                        slotStart = slotEnd;
                        continue;
                    }

                    allSlots.add(DoctorTimeslot.builder()
                            .doctorAvailability(availability)
                            .facilityId(availability.getFacilityId())
                            .branchId(availability.getBranchId())
                            .doctorId(availability.getDoctorId())
                            .slotDate(date)
                            .slotStart(slotStart)
                            .slotEnd(slotEnd)
                            .isBooked(false)
//                            .createdBy(ac)
                           // .createdDate(LocalDate.now())
                            .build());

                    slotStart = slotEnd;
                }
            }

            timeslotRepo.saveAll(allSlots);
            log.info("✅ Generated {} slots for doctor {}", allSlots.size(), availability.getDoctorId());

        } catch (Exception ex) {
            log.error("Error generating timeslots for doctor {}: {}", availability.getDoctorId(), ex.getMessage(), ex);
        }
    }

    private boolean isInBreak(List<BreakSlotDTO> breaks, LocalDateTime start, LocalDateTime end, LocalDate slotDate) {
        for (BreakSlotDTO b : breaks) {

            LocalDateTime startDateTime = slotDate.atTime(b.getStart());
            LocalDateTime endDateTime = slotDate.atTime(b.getEnd());

            if ((start.isAfter(startDateTime) || start.equals(startDateTime)) && start.isBefore(endDateTime)) {
                return true;
            }
        }
        return false;
    }

  /*  private List<LocalTime[]> parseBreakSlots(String breakSlots) {
        if (breakSlots == null || breakSlots.isEmpty()) return Collections.emptyList();
        List<LocalTime[]> breaks = new ArrayList<>();
        for (String b : breakSlots.split(",")) {
            String[] parts = b.trim().split("-");
            if (parts.length == 2) {
                breaks.add(new LocalTime[]{
                        LocalTime.parse(parts[0]),
                        LocalTime.parse(parts[1])
                });
            }
        }
        return breaks;
    }
*/
    private List<BreakSlotDTO> parseBreakSlots(List<BreakSlotDTO> breakSlots,LocalDate date) {
        if (breakSlots == null ) return Collections.emptyList();
//        List<LocalDateTime[]> breaks = new ArrayList<>();
        List<BreakSlotDTO> breaks = new ArrayList<>();
       /* for (String b : breakSlots.split(",")) {
            String[] parts = b.trim().split("-");
            if (parts.length == 2) {
                breaks.add(new LocalTime[]{
                        LocalTime.parse(parts[0]),
                        LocalTime.parse(parts[1])
                });
            }
        }
*/
        /*breaks.add(new LocalDateTime[]{
                LocalDateTime.parse(breakSlots.get(0).getStart()),
                LocalDateTime.parse(breakSlots.get(0).getEnd())});*/
      /*  breaks.add(new LocalDateTime[]{
                date.atTime(LocalTime.parse(breakSlots.get(0).getStart())),
                date.atTime(LocalTime.parse(breakSlots.get(0).getEnd())),breakSlots.get(0).getLabel()});*/

        breaks.add(new BreakSlotDTO(breaks.get(0).getDay(),breaks.get(0).getStart(),breaks.get(0).getEnd(),breaks.get(0).getLabel()));
        return breaks;
    }
}