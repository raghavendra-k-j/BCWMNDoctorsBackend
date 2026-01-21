package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.DoctorAvailHelperService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryDataHelperService medicalHistoryDataHelperService;
    private  final  MedicalHistoryDataDetailService medicalHistoryDataDetailService;
    private final AppMessageSource ms;

    public List<MedicalHistoryDataDetails> getMedicalHistoryDataByVisitId(CurrentStaff staff, String patientId, Integer visitId,String visitType) {
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        List<MedicalHistoryDataDetails> doctorAvailabilityDetails = medicalHistoryDataDetailService.buildScopedDoctorAvailabilityDetails(

                patientId,visitId,visitType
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
