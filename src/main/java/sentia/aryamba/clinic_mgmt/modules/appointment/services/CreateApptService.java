package sentia.aryamba.clinic_mgmt.modules.appointment.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.appointment.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointment.models.CreateApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointment.repos.ApptRepo;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateApptService {

    private final ApptRepo apptRepo;

    @Transactional
    public ApptDetails createAppt(CreateApptReq req) {
        return null;
    }

}
