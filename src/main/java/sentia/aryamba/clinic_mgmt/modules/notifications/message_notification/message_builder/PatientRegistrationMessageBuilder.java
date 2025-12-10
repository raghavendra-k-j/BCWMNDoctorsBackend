package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;

import java.util.ArrayList;
import java.util.List;

public class PatientRegistrationMessageBuilder extends NotificationMessageBuilder {

    public PatientRegistrationMessageBuilder(String templateName) {
        super(templateName);
    }

    @Override
    public List<String> buildMessage(MessageTemplateData entity) {

        PatientEntity patient = (PatientEntity) entity;

        List<String> templateData = new ArrayList<>();
        templateData.add(patient.getName());
        templateData.add("WMN Doctors");
        templateData.add(patient.getPatientId().toString());
        templateData.add("9876543210");
        templateData.add("wmnhealthcareservices.com");
        return templateData;
    }
}

