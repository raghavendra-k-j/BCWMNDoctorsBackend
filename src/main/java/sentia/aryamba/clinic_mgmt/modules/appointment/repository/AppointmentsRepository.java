package sentia.aryamba.clinic_mgmt.modules.appointment.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.appointment.entity.Appointments;

@Repository
public interface AppointmentsRepository extends JpaRepository<Appointments, String>, JpaSpecificationExecutor<Appointments> {
    Page<Appointments> findByAppointmentStatusAndPaymentStatus(String paymentStatus, String status, Pageable pageable);

    Page<Appointments> findByPaymentStatus(String paymentStatus,  Pageable pageable);

    Page<Appointments> findByAppointmentStatus( String status, Pageable pageable);

    @Query("SELECT a.paymentStatus FROM Appointments a WHERE a.Id = :Id")
    String findPaymentStatusById(@Param("Id")Integer Id);
}
