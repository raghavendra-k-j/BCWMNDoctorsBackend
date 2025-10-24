package sentia.aryamba.clinic_mgmt.modules.auth.service;

import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.authentication.JwtUtils;
import sentia.aryamba.clinic_mgmt.modules.auth.dto.AuthRequest;
import sentia.aryamba.clinic_mgmt.modules.auth.dto.AuthResponse;
import sentia.aryamba.clinic_mgmt.modules.auth.entity.User;
import sentia.aryamba.clinic_mgmt.modules.auth.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    public UserService(UserRepository userRepository, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
    }

    public AuthResponse authenticate(AuthRequest requestParams) {
        String password = requestParams.getPassword();
        if (password == null) {
            return null;
        }
        User user = null;
        String username = requestParams.getUsername();
        if (!requestParams.getUsername().isEmpty()) {
            user = userRepository.findByUsernameAndPassword(username, password).orElse(null);

        } else if (!requestParams.getEmail().isEmpty()) {
            String email = requestParams.getEmail();

            user = userRepository.findByEmailAndPassword(email, password).orElse(null);
        }
        if (user == null) return null;
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", user.getEmail());

        String accessToken = jwtUtils.generateAccessToken(username, claims);
        String refreshToken = jwtUtils.generateRefreshToken(username);
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        return response;
    }


    public Map<String, String> refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken))
            throw new RuntimeException("Invalid refresh token");

        String username = jwtUtils.getUsernameFromToken(refreshToken);
        String newAccessToken = jwtUtils.generateAccessToken(username, Map.of());

        return Map.of("accessToken", newAccessToken);
    }
}
