package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.repository.MedicalHistoryMasterRepoistory;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalHistoryMasterDataService {


    private final StaffAccessService staffAccessService;
    private final AppMessageSource ms;
    private final MedicalHistoryMasterDetailHelper medicalHistoryMasterDetailHelper;
    private final MedicalHistoryMasterRepoistory medicalHistoryMasterRepoistory;
    

    public List<MedicalHistoryMasterDetails> getMedicalHistoryMasterByCategory(CurrentStaff staff, String category) {
        staffAccessService.ensureAuthorized(staff);
        checkPermissions(staff);
        if (category == null) {
            throw HttpException.badRequest(ms.get(MDoctorNonWorkingDays.doctor_id_required));
        }

        List<MedicalHistoryMasterDetails> medicalHistoryMasterDetailsList = medicalHistoryMasterDetailHelper.buildScopedNonWorkingDaysDetails(

                category
        );

        if (medicalHistoryMasterDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MMedicalHistoryMaster.get_medicalhistorymaster_details_failed_title),
                    ms.get(MMedicalHistoryMaster.get_medicalhistorymaster_details_failed_details)
            );
        }

        return medicalHistoryMasterDetailsList;
    }

    public Integer getDisplayOrderBasedOnCategory(CurrentStaff staff, String category) {

        staffAccessService.ensureAuthorized(staff);
        checkPermissions(staff);

        return medicalHistoryMasterRepoistory.findMaxDisplayOrder(category)+1;

    }

    private void checkPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.MASTER_DATA_MEDICAL_HISTORY_VIEW);
        }
    }
}
