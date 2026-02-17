package sentia.aryamba.clinic_mgmt.core.utils;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class ApptStrFormatter {

    public String hashedId(@NotNull Long id) {
        return "#" + id;
    }

    public String fullName(@NotNull String firstName, String lastName, String salutation) {
        StringBuilder sb = new StringBuilder();
        if (salutation != null && !salutation.isBlank()) {
            sb.append(salutation).append(". ");
        }
        sb.append(firstName);
        if (lastName != null && !lastName.isBlank()) {
            sb.append(" ").append(lastName);
        }
        return sb.toString();
    }


}
