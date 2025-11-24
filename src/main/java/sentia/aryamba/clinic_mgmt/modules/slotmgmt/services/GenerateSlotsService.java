package sentia.aryamba.clinic_mgmt.modules.slotmgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class GenerateSlotsService {

	private final DoctorSlotRepo doctorSlotRepo;
	private final DoctorRepo doctorRepo;
	private final StaffHelperService staffHelperService;
	private final StaffAccessService staffAccessService;
	private final AppMessageSource ms;

	@Transactional
	public DoctorSlotListItem generateSlots(@NotNull CurrentStaff actor, @NotNull @Valid GenerateSlotsReq req) {
		// Basic permission check
		staffAccessService.ensureAuthorized(actor);

		// Ensure doctor staff exists and is in scope + active
		StaffEntity staff = staffHelperService.findActiveByIdInScopeOrThrow(actor, req.getDoctorId());

		// Ensure doctor record exists
		DoctorEntity doctor = doctorRepo.findByStaffId(req.getDoctorId()).orElse(null);
		if (doctor == null) {
			throw HttpException.notFound(ms.get(MStaffMgmt.doctor_not_found_details));
		}

		LocalDate date = req.getDate();
		LocalDateTime dayStart = date.atStartOfDay();
		LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

		// Define fixed times
		List<LocalTime> startTimes = List.of(
				LocalTime.of(9, 0),
				LocalTime.of(9, 30),
				LocalTime.of(16, 0),
				LocalTime.of(16, 30),
				LocalTime.of(17, 0)
		);

		List<DoctorSlotEntity> toSave = new ArrayList<>();
		for (LocalTime t : startTimes) {
			LocalDateTime startsAt = date.atTime(t);
			LocalDateTime endsAt = startsAt.plusMinutes(30);

			boolean exists = doctorSlotRepo.existsByDoctorIdAndStartsAt(req.getDoctorId(), startsAt);
			if (!exists) {
				DoctorSlotEntity slot = new DoctorSlotEntity();
				slot.setDoctorId(req.getDoctorId());
				slot.setStartsAt(startsAt);
				slot.setEndsAt(endsAt);
				slot.setCreatedBy(actor.getId());
				toSave.add(slot);
			}
		}

		if (!toSave.isEmpty()) {
			doctorSlotRepo.saveAll(toSave);
		}

		// Fetch all slots for the day for this doctor
		List<DoctorSlotEntity> allSlots = doctorSlotRepo.findByDoctorIdAndStartsAtBetween(req.getDoctorId(), dayStart, dayEnd);

		// Map to SlotInfo
		List<SlotInfo> slotInfos = allSlots.stream()
				.map(s -> new SlotInfo(s.getSlotId(), s.getStartsAt(), s.getEndsAt(), s.getStatus()))
				.collect(Collectors.toList());

		// Build DoctorInfo
		DoctorInfo doctorInfo = toDoctorInfo(staff, doctor);

		DoctorSlotListItem result = new DoctorSlotListItem();
		result.setDoctor(doctorInfo);
		result.setSlots(slotInfos);
		return result;
	}

	/**
	 * List slots for a doctor in the given date range (inclusive). Defaults to today's date if startDate == null.
	 */
	public List<SlotInfo> listDoctorSlots(@NotNull CurrentStaff actor, @NotNull Long doctorId, LocalDate startDate, LocalDate endDate) {
		staffAccessService.ensureAuthorized(actor);

		// ensure doctor exists in scope and is active
		// Validate doctor and scope; we don't use the objects directly here but need to verify they exist
		staffHelperService.findActiveByIdInScopeOrThrow(actor, doctorId);
		doctorRepo.findByStaffId(doctorId).orElseThrow(() -> HttpException.notFound(ms.get(MStaffMgmt.doctor_not_found_details)));

		LocalDate start = (startDate != null) ? startDate : LocalDate.now();
		LocalDate end = (endDate != null) ? endDate : start;
		if (end.isBefore(start)) {
			throw HttpException.badRequest("endDate must be equal or after startDate");
		}

		LocalDateTime startsAt = start.atStartOfDay();
		LocalDateTime endsAt = end.plusDays(1).atStartOfDay();

		List<DoctorSlotEntity> slots = doctorSlotRepo.findByDoctorIdAndStartsAtBetween(doctorId, startsAt, endsAt);
		return slots.stream().map(s -> new SlotInfo(s.getSlotId(), s.getStartsAt(), s.getEndsAt(), s.getStatus())).toList();
	}

	private DoctorInfo toDoctorInfo(StaffEntity staff, DoctorEntity doctor) {
		DoctorInfo info = new DoctorInfo();
		info.setDoctorId(staff.getStaffId());
		info.setFirstName(staff.getFirstName());
		info.setLastName(staff.getLastName());
		info.setUsername(staff.getUsername());
		info.setEmail(staff.getEmail());
		info.setPhone(staff.getPhone());
		info.setProfilePictureUrl(staff.getProfilePictureUrl());
		info.setShowProfilePicture(staff.getShowProfilePicture());
		info.setSpecialization(doctor.getSpeciality());
		info.setYearsOfExperience(doctor.getYearsOfExperience());
		return info;
	}

}
