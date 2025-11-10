package sentia.aryamba.clinic_mgmt.modules.appointment.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointment.entity.Appointments;
import sentia.aryamba.clinic_mgmt.modules.appointment.exception.AppoinmentException;
import sentia.aryamba.clinic_mgmt.modules.appointment.exception.AppointmentNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.appointment.repository.AppointmentsRepository;
import sentia.aryamba.clinic_mgmt.modules.appointment.service.interfaces.AppointmentsCURDService;
import sentia.aryamba.clinic_mgmt.modules.appointment.service.interfaces.AppointmentsService;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityNotFoundException;

@Service
public class AppointmentsServiceImpl implements AppointmentsCURDService, AppointmentsService {

    @Autowired
    private AppointmentsRepository appointmentsRepository;

    @Override
    public Appointments createAppointment(Appointments appointments) {
        return appointmentsRepository.save(appointments);
    }

    @Override
    public Page<Appointments> getAllAppointments(Pageable pageable, String search, String status, String paymentStatus) {

        if(search!=null && !search.isBlank() && search.trim().length()>0)
        {
           /* if(paymentStatus !=null && status !=null)
            {
                return appointmentsRepository.findByAppointmentStatusAndPaymentStatus(useCase,search,pageable);
            }*/

        }else {

            if((paymentStatus !=null && !paymentStatus.isBlank()) && (status !=null && !status.isBlank()))
            {
                return appointmentsRepository.findByAppointmentStatusAndPaymentStatus(paymentStatus,status,pageable);
            }else if(paymentStatus !=null && !paymentStatus.isBlank())
            {
                return appointmentsRepository.findByPaymentStatus(paymentStatus,pageable);
            }else if (status !=null && !status.isBlank())
            {
                return appointmentsRepository.findByAppointmentStatus(status,pageable);
            }else
                return appointmentsRepository.findAll(pageable);
        }
        return appointmentsRepository.findAll(pageable);
    }

    @Override
    public Appointments updateAppointmentStatus(Integer appointmentId, Appointments appointments) {
        Appointments existing = appointmentsRepository.findById(String.valueOf(appointmentId))
                .orElseThrow(() -> new AppoinmentException(""+appointmentId));
        existing.setAppointmentStatus(appointments.getAppointmentStatus());
        existing.setUpdatedBy(appointments.getUpdatedBy());
        return appointmentsRepository.save(existing);
    }

    @Override
    public Appointments getAppointmentById(Integer appointmentId) {
        return appointmentsRepository.findById(String.valueOf(appointmentId))
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
    }

    @Override
    public String getPaymentStatusById(Integer Id) {
        return appointmentsRepository.findPaymentStatusById(Id);
    }
}
