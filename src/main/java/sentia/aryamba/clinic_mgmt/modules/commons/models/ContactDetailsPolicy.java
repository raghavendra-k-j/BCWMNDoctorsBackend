package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

/* 
 * Code Review: COMPLETED
*/
@Getter
@Setter
public class ContactDetailsPolicy {
    private int contactNumberMaxLength = EntityConst.PHONE_MAX_LEN;
    private int websiteMaxLength = EntityConst.WEBSITE_MAX_LEN;
    private int emailMaxLength = EntityConst.EMAIL_MAX_LEN;
}
