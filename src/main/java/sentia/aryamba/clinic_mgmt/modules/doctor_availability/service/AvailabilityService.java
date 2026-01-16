package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final StaffAccessService staffAccessService;
    private final DoctorAvailHelperService doctorAvailHelperService;
//    private final CurrentPregnancyRepo currentPregnancyRepo;
    private final AppMessageSource ms;


    public List<DoctorAvailabilityDetails> getDoctorAvailabilityById(CurrentStaff staff, Long doctorId) {
        staffAccessService.ensureAuthorized(staff);
        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        List<DoctorAvailabilityDetails> doctorAvailabilityDetails = doctorAvailHelperService.buildScopedDoctorAvailabilityDetails(

                doctorId
        );

        if (doctorAvailabilityDetails == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorAvailability.get_doctor_availability_failed_title),
                    ms.get(MDoctorAvailability.get_doctor_availability_failed_details)
            );
        }

        return doctorAvailabilityDetails;
    }


    public DoctorAvailabilityDetails getDoctorAvailabilityByAvailabilityId(CurrentStaff staff, Long doctorId,Integer availabilityId) {
        staffAccessService.ensureAuthorized(staff);
        if (doctorId == null) {
            throw HttpException.badRequest(ms.get(MDoctorAvailability.doctorid_required));
        }

        DoctorAvailabilityDetails doctorAvailabilityDetails = doctorAvailHelperService.buildScopedDoctorAvailabilityDetailsById(

                doctorId,availabilityId
        );

        if (doctorAvailabilityDetails == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorAvailability.get_doctor_availability_failed_title),
                    ms.get(MDoctorAvailability.get_doctor_availability_failed_details)
            );
        }

        return doctorAvailabilityDetails;
    }
}
