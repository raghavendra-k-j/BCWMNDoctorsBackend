package sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDateTime;
@Data
public class DoctorAvailabilityResponseDTO {

    // Entity → DTO
    public static DoctorAvailabilityDTO toDTO(DoctorAvailability entity) {
        if (entity == null) return null;

        DoctorAvailabilityDTO dto = new DoctorAvailabilityDTO();
        dto.setAvailabilityId(entity.getAvailabilityId());
       /* dto.setFacilityId(entity.getFacilityId());
        dto.setBranchId(entity.getBranchId());
        dto.setDoctorId(entity.getDoctorId());*/
        dto.setConsultationType(entity.getConsultationType() != null ? entity.getConsultationType().name() : null);
        dto.setDayOfWeek(entity.getDayOfWeek() != null ? entity.getDayOfWeek().name() : null);
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setSlotDuration(entity.getSlotDuration());
        dto.setBreakSlots(entity.getBreakSlots());
        dto.setIsRecurring(entity.getIsRecurring());
        dto.setEffectiveFrom(entity.getEffectiveFrom());
        dto.setEffectiveTo(entity.getEffectiveTo());
        dto.setIsActive(entity.getIsActive());
//        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedDate(entity.getCreatedAt());
//        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedDate(entity.getUpdatedAt());

        return dto;
    }

    // DTO → Entity
    public static DoctorAvailability toEntity(DoctorAvailabilityDTO dto, boolean isCreate) {
        if (dto == null) return null;

        DoctorAvailability entity = new DoctorAvailability();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            entity.setAvailabilityId(dto.getAvailabilityId());
        } else {
            entity.setAvailabilityId(null);
        }
/*
        entity.setFacilityId(dto.getFacilityId());
        entity.setBranchId(dto.getBranchId());
        entity.setDoctorId(dto.getDoctorId());*/

        if (dto.getConsultationType() != null)
            entity.setConsultationType(
                    DoctorAvailability.ConsultationType.valueOf(dto.getConsultationType().toUpperCase())
            );


        entity.setDayOfWeek(
                    DoctorAvailability.DayOfWeek.valueOf(dto.getDayOfWeek().toUpperCase())
            );

        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setSlotDuration(dto.getSlotDuration());
        entity.setBreakSlots(dto.getBreakSlots());
        entity.setIsRecurring(dto.getIsRecurring());
        entity.setEffectiveFrom(dto.getEffectiveFrom());
        entity.setEffectiveTo(dto.getEffectiveTo());
        entity.setIsActive(dto.getIsActive());
//        entity.setCreatedBy(dto.getCreatedBy());
//        entity.setUpdatedBy(dto.getUpdatedBy());

        return entity;
    }
}
