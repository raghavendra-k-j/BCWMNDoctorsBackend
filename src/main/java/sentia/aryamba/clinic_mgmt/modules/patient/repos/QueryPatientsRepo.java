package sentia.aryamba.clinic_mgmt.modules.patient.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patient.specs.QueryPatientsSpecs;

public interface QueryPatientsRepo {
    PagedDbRes<PatientListItem> queryPatients(QueryPatientsSpecs specs);
}