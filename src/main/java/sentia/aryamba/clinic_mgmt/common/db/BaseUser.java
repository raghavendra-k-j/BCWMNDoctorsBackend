package sentia.aryamba.clinic_mgmt.common.db;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.core.TableObj;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseUser extends TableObj {

    @Column(name = DBConstants.DeactivatableColumns.IS_ACTIVE)
    boolean isActive = false;
    @Column(name = DBConstants.DeactivatableColumns.INACTIVATED_AT)
    String inActivatedAt = null;
    @Column(name = DBConstants.DeactivatableColumns.ACTIVATED_AT)
    String activatedAt = null;
    @Column(name = DBConstants.DeactivatableColumns.INACTIVE_REASON)
    String inActivatedReason = null;
    @Id
    @Column(name = DBConstants.CommonColumns.USER_ID, unique = true, nullable = false, updatable = false, length = 16)
    private String userId;

    @PrePersist
    public void prePersist() {
        if (this.userId == null) {
            this.userId = generateRandomId();
        }
    }

    protected String generateRandomId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();

        // Generate 16 random characters
        String rawId = IntStream.range(0, 16)
                                .map(i -> random.nextInt(chars.length()))
                                .mapToObj(chars::charAt)
                                .map(Object::toString)
                                .collect(Collectors.joining());

        // Insert hyphens every 4 characters
        return rawId.replaceAll("(.{4})(?!$)", "$1-");
    }
}
