package sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

public interface FrontDeskDashboardRepo extends JpaRepository<ApptEntity, Long> {

    // Today's appointments (aptDate is LocalDate so no DATE() needed)
    @Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.apptDate = CURRENT_DATE and a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.CONFIRMED")
    long countTodaysAppointments();

    // Pending confirmations - FIXED ENUM NAME
    @Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.PENDINGCONFIRMATION")
    long countPendingConfirmation();

    // Checked-in patients (if needed)
    // @Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.CHECKED_IN")
    // long countCheckedInPatients();

    // Today's revenue
    @Query("SELECT COALESCE(SUM(a.totalAmount), 0) FROM ApptEntity a WHERE a.apptDate = CURRENT_DATE  and a.status = sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus.COMPLETED")
    Long sumTodaysRevenue();
}

/*
package sentia.aryamba.clinic_mgmt.modules.frontdeskdashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;

public interface FrontDeskDashboardRepo extends JpaRepository<ApptEntity, Long> {

    // Today's appointments (based on createdAt)
    @Query("SELECT COUNT(a) FROM ApptEntity a WHERE DATE(a.aptDate) = CURRENT_DATE")
    long countTodaysAppointments();

    // Pending confirmations
    @Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.status = sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptStatus.PENDING_CONFIRMATION")
    long countPendingConfirmation();

    // Checked-in patients
    //@Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.status = sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptStatus.CHECKED_IN")
   // long countCheckedInPatients();

    // Today's revenue using totalAmount
    @Query("SELECT COALESCE(SUM(a.feeCollected), 0) FROM ApptEntity a WHERE DATE(a.aptDate) = CURRENT_DATE")
    double sumTodaysRevenue();

    */
/*@Query("SELECT COUNT(a) FROM ApptEntity a WHERE DATE(a.appointmentDate) = CURRENT_DATE")
    long countTodaysAppointments();

    @Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.status = 'PENDING_CONFIRMATION'")
    long countPendingConfirmations();

    @Query("SELECT COUNT(a) FROM ApptEntity a WHERE a.status = 'CHECKED_IN'")
    long countCheckedInPatients();

    @Query("SELECT COALESCE(SUM(a.feesCollected), 0) FROM ApptEntity a  WHERE DATE(a.appointmentDate) = CURRENT_DATE AND a.paymentStatus = 'PAID'")
    double sumTodaysRevenue();*//*

}
*/
