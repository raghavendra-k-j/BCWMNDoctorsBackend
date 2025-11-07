package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import org.springframework.stereotype.Service;

@Service
public class StaffCodeService {

    public String generateStaffCode(Long id) {
        return "STF-" + String.format("%06d", id);
    }

}
