package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dto response returned for
 * Code Review: COMPLETED
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthPreflightRes {
    private Boolean accountExists;
    private Boolean accountSetupCompleted;
}
