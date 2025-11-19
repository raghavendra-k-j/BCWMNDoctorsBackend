package sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.specs.QueryPatientsSpecs;

public interface QueryPatientsRepo {
    PagedDbRes<PatientListItem> queryPatients(QueryPatientsSpecs specs);
}