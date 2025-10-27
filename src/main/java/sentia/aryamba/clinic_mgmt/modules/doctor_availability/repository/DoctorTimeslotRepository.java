package sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DoctorTimeslotRepository extends JpaRepository<DoctorTimeslot, Long> {

    List<DoctorTimeslot> findByDoctorIdAndSlotDateBetween(String doctorId, LocalDate start, LocalDate end);

    void deleteByDoctorIdAndSlotDateBetween(String doctorId, LocalDate start, LocalDate end);
}