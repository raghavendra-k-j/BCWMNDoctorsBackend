package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.DiagnosisDetails;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GynaeVisitHistoryDetailHelper {


    private final ApptRepo apptRepo;


    public AppointmentDetailsForVisit getCurrentAppointmentDetails(CurrentActor actor, String patientId)
    {
        //TODO: Add access control checks if needed
        List<AppointmentDetailsForVisit> appointmentEntityList = apptRepo.findLatestAppointmentWithPayment(patientId);
        if(appointmentEntityList==null || (appointmentEntityList!=null && appointmentEntityList.size()<=0))
            return new AppointmentDetailsForVisit();
        else
            return appointmentEntityList.get(0);

    }


}
