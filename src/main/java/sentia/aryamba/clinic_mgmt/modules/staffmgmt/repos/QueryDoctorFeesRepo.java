package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorFeeListItem;

import java.util.List;

public interface QueryDoctorFeesRepo {
    List<DoctorFeeListItem> findActiveFeesByDoctorId(Long doctorId);
}
