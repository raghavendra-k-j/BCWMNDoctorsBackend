package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.Getter;
import lombok.Setter;

/**
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class CommonFormPolicy {
    private AddressPolicy addressPolicy = new AddressPolicy();
    private ContactDetailsPolicy contactDetailsPolicy = new ContactDetailsPolicy();
}
