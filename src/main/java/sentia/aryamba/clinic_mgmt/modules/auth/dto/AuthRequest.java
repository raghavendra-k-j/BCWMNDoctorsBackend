package sentia.aryamba.clinic_mgmt.modules.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
public class AuthRequest {
    String userName;
    String email;
    String password;
}
