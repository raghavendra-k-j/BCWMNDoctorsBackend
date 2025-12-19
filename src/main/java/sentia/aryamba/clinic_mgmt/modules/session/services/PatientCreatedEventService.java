package sentia.aryamba.clinic_mgmt.modules.session.services;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class PatientCreatedEventService {

    public void handle(Long patientId) {

    }
}
