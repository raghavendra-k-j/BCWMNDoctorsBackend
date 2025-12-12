package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;


/**
 * Helper class for checking the permissions and authorization of staff members.
 */
@Service
@RequiredArgsConstructor
public class StaffAccessService {

    public void ensureAuthorized(CurrentStaff staff) {
        if(staff == null) {
            throw HttpException.unauthorized();
        }
        // TODO: Implement actual authorization logic
        // TODO: Permission Handling with method overloading
    }


    public void checkPermission(CurrentStaff staff, String permission) {
        if(staff == null) {
            throw HttpException.unauthorized();
        }
        // TODO: Implement actual permission checking logic
    }

}
