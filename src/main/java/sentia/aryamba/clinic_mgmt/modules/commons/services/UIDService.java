package sentia.aryamba.clinic_mgmt.modules.commons.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UIDService {


    public String generateUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

}
