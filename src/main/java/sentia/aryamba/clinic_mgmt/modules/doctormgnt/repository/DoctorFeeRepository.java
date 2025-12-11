package sentia.aryamba.clinic_mgmt.modules.doctormgnt.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorFeeDTO;

import java.time.LocalDate;

@Repository
public interface DoctorFeeRepository extends JpaRepository<ApptEntity, Long> {

//    @Query("""
//    SELECT new sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorFeeDTO(
//        a.apptId,
//        p.name,
//        p.hospitalNo,
//        a.aptDate,
//        a.feeCollected,
//        a.totalAmount
//    )
//    FROM ApptEntity a
//    JOIN PatientEntity p ON a.patientId = p.patientId
//    WHERE a.doctorId = :doctorId
//      AND a.status = 'COMPLETED'
//      AND a.paymentStatus = 'PAID'
//      AND a.aptDate BETWEEN :from AND :to
//""")
//    Page<DoctorFeeDTO> getDoctorFeeHistory(
//            @Param("doctorId") Long doctorId,
//            @Param("from") LocalDate from,
//            @Param("to") LocalDate to,
//            Pageable pageable
//    );
//
//
//    @Query("""
//    SELECT new sentia.aryamba.clinic_mgmt.modules.doctormgnt.models.DoctorFeeDTO(
//        a.apptId,
//        p.name,
//        p.hospitalNo,
//        a.aptDate,
//        a.feeCollected,
//        a.totalAmount
//    )
//    FROM ApptEntity a
//    JOIN PatientEntity p ON a.patientId = p.patientId
//    WHERE a.doctorId = :doctorId
//      AND a.status = 'COMPLETED'
//      AND a.paymentStatus = 'PAID'
//""")
//    Page<DoctorFeeDTO> getDoctorFeeHistory(
//            @Param("doctorId") Long doctorId,
//            Pageable pageable
//    );


}
