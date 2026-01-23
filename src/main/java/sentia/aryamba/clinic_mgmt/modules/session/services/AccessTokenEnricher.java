package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;


@Service
@RequiredArgsConstructor
public class AccessTokenEnricher {

    private final StaffRepo staffRepository;

    public AccessTokenDetails enrichWithRole(AccessTokenDetails token) {

        StaffEntity staff = staffRepository.findByStaffId(Long.parseLong(token.getUserId()))
                .orElseThrow(() -> new IllegalStateException("Staff not found"));

        token.setStaffRole(staff.getRoleId()); // or staff.getRole().name()

        return token;
    }
}
