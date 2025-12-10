package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.projs.DoctorSlotsProj;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.specs.QueryDoctorSlotsSpecs;

public interface QueryDoctorSlotRepo {
    PagedDbRes<DoctorSlotsProj> queryDoctorSlots(QueryDoctorSlotsSpecs specs);
    PagedDbRes<DoctorSlotsProj> queryDoctorSlotsTemp(QueryDoctorSlotsSpecs specs);
}
