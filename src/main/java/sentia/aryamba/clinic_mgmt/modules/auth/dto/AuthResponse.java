package sentia.aryamba.clinic_mgmt.modules.auth.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {
    String accessToken;
    String refreshToken;


    public String toJson() {
        try {
            return new ObjectMapper().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert AuthResponse to JSON", e);
        }
    }
}
