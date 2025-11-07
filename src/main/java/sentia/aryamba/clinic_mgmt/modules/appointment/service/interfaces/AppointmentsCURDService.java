package sentia.aryamba.clinic_mgmt.modules.appointment.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sentia.aryamba.clinic_mgmt.modules.appointment.entity.Appointments;

public interface AppointmentsCURDService {
    Appointments createAppointment(Appointments appointments);

    Page<Appointments> getAllAppointments(Pageable pageable, String search, String status, String paymentStatus);

    Appointments updateAppointmentStatus(Integer appointmentId, Appointments appointments);

    Appointments getAppointmentById(Integer appointmentId);

    String getPaymentStatusById(Integer Id);
}
