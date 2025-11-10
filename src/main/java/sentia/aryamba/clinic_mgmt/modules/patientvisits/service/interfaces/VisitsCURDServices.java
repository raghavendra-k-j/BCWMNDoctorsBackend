package sentia.aryamba.clinic_mgmt.modules.patientvisits.service.interfaces;

import jakarta.transaction.Transactional;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.entity.Visits;

import java.util.List;

public interface VisitsCURDServices {
    @Transactional
    Visits createVisits(Visits visits);

    List<Visits> findVisitsByWomanId(String visWomanId);
}
