package sentia.aryamba.clinic_mgmt.modules.commons.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.NamedLockEntity;
import sentia.aryamba.clinic_mgmt.modules.commons.constants.NamedLockConst;

import java.util.Optional;

public interface NamedLockRepo extends JpaRepository<NamedLockEntity, String> {

    /**
     * Ensures that the lock key exists in the database.
     * If the key does not exist, it will be created.
     * If the key already exists, it will be updated.
     * Code Review: COMPLETED
     */
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO " + NamedLockConst.TABLE_NAME + " (" + NamedLockConst.COL_LOCK_KEY + ", " + NamedLockConst.COL_LOCKED_AT + ") " +
            "VALUES (:key, NOW()) " +
            "ON DUPLICATE KEY UPDATE " + NamedLockConst.COL_LOCKED_AT + " = NOW()", nativeQuery = true)
    void ensureKeyExists(@Param("key") String key);

    /**
     * Finds and locks the lock key.
     * Code Review: COMPLETED
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM NamedLockEntity l WHERE l.lockKey = :key")
    Optional<NamedLockEntity> findAndLock(@Param("key") String key);
}
