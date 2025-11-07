package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffUpsertData {

    private StaffUpsertReq req;
    private CurrentStaff actor;
    private StaffEntity staffEntity;
    private DoctorEntity doctorEntity;
    private boolean isEdit;

    public Long getFacilityId() {
        return actor.getFacilityId();
    }

    public Long getBranchId() {
        return actor.getBranchId();
    }

    private RoleEntity roleEntity;
    private String passwordHash;
}
