package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;

@Service
@RequiredArgsConstructor
public class PatientDetailsService {

    private final PatientDetailHelper patientDetailHelper;
    private final AppMessageSource ms;

    public PatientDetails getPatientDetailsById(CurrentStaff staff, Long id) {
        if (staff == null) throw HttpException.unauthorized();
        if (id == null) throw HttpException.badRequest(ms.get(MPatientMgmt.patient_id_required));

        PatientDetails patientDetails = patientDetailHelper.buildScopedPatientDetails(
                staff.getFacilityId(),
                staff.getBranchId(),
                id
        );
        if (patientDetails == null) {
            throw HttpException.notFound(
                    ms.get(MPatientMgmt.get_patient_details_failed_title),
                    ms.get(MPatientMgmt.get_patient_details_failed_details)
            );
        }
        return patientDetails;
    }

}