package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffUpsertContext {
    private boolean isUpdate;
    private Long staffId;

    private CurrentStaff actor;
    private StaffEntity staffEntity;
    private DoctorEntity doctorEntity;
    private RoleEntity roleEntity;
}
