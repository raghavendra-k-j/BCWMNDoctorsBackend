package sentia.aryamba.clinic_mgmt.modules.appointments.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApptRepo extends JpaRepository<ApptEntity, Long>, QueryApptsRepo {

    @Query(value = "SELECT COALESCE(MAX(appointment_id),0) FROM appointment WHERE patient_id = :patientId FOR UPDATE", nativeQuery = true)
    int lockAndGetMaxApptId(@Param("patientId") Long patientId);

//    ApptEntity findFirstByPatientIdOrderByAppointmentDateDesc(Long patientId);

    /*@Query("""
       SELECT new sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit(
            a.appointmentId,
            a.patient.patientId,
            a.aptDate,
            p.totalAmount,
            p.status
       )
       FROM ApptEntity a
       LEFT JOIN ApptPaymentEntity p
             ON p.appointment.appointmentId = a.appointmentId
       WHERE a.patient.patientId = :patientId
       ORDER BY a.aptDate DESC
       """)
    List<AppointmentDetailsForVisit> findLatestAppointmentWithPayment(Long patientId);
*/

  /*  @Query("""
    SELECT new sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit(
        a.apptId,
        a.patientId,
        a.aptDate,
        a.startTime,
        a.consultationType,
        a.status, 
        COALESCE(p.totalAmount, 0), 
        p.status 
    )
    FROM ApptEntity a
    LEFT JOIN ApptPaymentEntity p
        ON p.apptId = a.apptId
    WHERE a.patientId = :patientId
    ORDER BY a.aptDate DESC
    """)
    List<AppointmentDetailsForVisit> findLatestAppointmentWithPayment(Long patientId);
*/
    @Query("""
    SELECT new sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit(
    a.apptId,
    a.patientId,
    a.apptDate as aptDate,
    a.status,
    t.slotStart,
    atm.name,
    COALESCE(p.totalAmount),
    COALESCE(p.status, sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus.INITIATED)
)
    FROM ApptEntity a
    LEFT JOIN ApptPaymentEntity p
    ON p.apptId = a.apptId
    LEFT JOIN DoctorTimeslot t
    ON t.slotId = a.slotId
    LEFT JOIN AppointmentTypeMasterEntity atm
    ON atm.id = a.apptTypeId
    WHERE a.patientId = :patientId
    ORDER BY a.apptDate DESC
            """)
                List<AppointmentDetailsForVisit> findLatestAppointmentWithPayment(Long patientId);

    /*
    @Query("""
    SELECT new sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit(
        a.apptId,
        a.patientId,
        a.aptDate,
        a.status,
        a.startTime,
        a.consultationType,
        COALESCE(p.totalAmount,0),
        COALESCE(p.status, sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus.INITIATED)
    )
    FROM ApptEntity a
    LEFT JOIN ApptPaymentEntity p
        ON p.apptId = a.apptId
    WHERE a.patientId = :patientId
    ORDER BY a.aptDate DESC
    """)
    List<AppointmentDetailsForVisit> findLatestAppointmentWithPayment(Long patientId);*/

}
