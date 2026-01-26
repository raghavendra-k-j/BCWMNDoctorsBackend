package sentia.aryamba.clinic_mgmt.modules.commons.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.commons.repos.NamedLockRepo;

@Service
@RequiredArgsConstructor
@Slf4j
public class NamedLockService {

    private final NamedLockRepo lockRepo;

    /**
     * Locks the given resource key for the duration of the CURRENT transaction.
     * Must be called inside a @Transactional method.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock(String lockKey) {
        ensureKeyExistsSafely(lockKey);
        lockRepo.findAndLock(lockKey);
    }

    /**
     * Creates a lock key in a separate transaction.
     * This is used to ensure that the lock key exists before acquiring the lock.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ensureKeyExistsSafely(String key) {
        lockRepo.ensureKeyExists(key);
    }
}
