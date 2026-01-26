package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.constants.NamedLockConst;

import java.time.LocalDateTime;

@Entity
@Table(name = NamedLockConst.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
public class NamedLockEntity {

    @Id
    @Column(name = NamedLockConst.COL_LOCK_KEY, length = NamedLockConst.LOCK_KEY_LENGTH)
    private String lockKey;

    @Column(name = NamedLockConst.COL_LOCKED_AT)
    private LocalDateTime lockedAt;

    public NamedLockEntity(String lockKey) {
        this.lockKey = lockKey;
        this.lockedAt = LocalDateTime.now();
    }
}
