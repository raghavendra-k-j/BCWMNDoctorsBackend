package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dto response returned for checking account existence and setup completed.
 * Code Review: COMPLETED
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CheckAccountRes {
    private Boolean accountExists;
    private Boolean accountSetupCompleted;
}
