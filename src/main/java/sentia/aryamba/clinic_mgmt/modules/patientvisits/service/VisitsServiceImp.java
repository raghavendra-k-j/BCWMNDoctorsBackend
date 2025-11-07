package sentia.aryamba.clinic_mgmt.modules.patientvisits.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.entity.Visits;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.repository.VisitsRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.service.interfaces.VisitsCURDServices;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.service.interfaces.VisitsServices;

import java.util.List;

@Service
public class VisitsServiceImp implements VisitsCURDServices, VisitsServices {

    @Autowired
    VisitsRepository visitsRepository;

    @Override
    public Visits createVisits(Visits visits) {
        return visitsRepository.save(visits);
    }

    @Override
    public List<Visits> findVisitsByWomanId(String visWomanId) {
        return visitsRepository.findByvisWomanId(visWomanId);
    }
}
