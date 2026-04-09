package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupRateLimitStateEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupRateLimitExceededException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupBackoffPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitKeyType;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitReason;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRateLimitRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * Applies facility-scoped abuse protection for account-setup initiation and OTP send/resend flows.
 * The service evaluates both IP and IP-plus-user-agent scopes under pessimistic locking so concurrent
 * requests cannot overrun the same budget.
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupRateLimitService {

    private static final String UNKNOWN_METADATA = "unknown";
    private static final Comparator<LimitOutcome> STRICTER_OUTCOME_COMPARATOR =
            Comparator.comparing(
                            (LimitOutcome outcome) -> outcome.state().getBlockedUntil(),
                            Comparator.nullsFirst(Comparator.naturalOrder())
                    )
                    .thenComparing(outcome -> AccountSetupRateLimitKeyType.FINGERPRINT.equals(outcome.state().getKeyType()));

    private final AccountSetupRateLimitRepo accountSetupRateLimitRepo;
    private final AccountSetupConfigHelper accountSetupConfigHelper;
    private final UIDService uidService;
    private final Clock applicationClock;

    /**
     * Checks and consumes rate-limit budget for the provided action.
     * The request is rejected with retry metadata when either scope is currently blocked
     * or when the next request would cross the configured hourly/daily quotas.
     *
     * Runs in its own transaction so limiter mutations survive the rejected request path.
     * Without this, blockedUntil would roll back together with the parent endpoint transaction
     * and every refresh would recreate a fresh block window.
     */
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            noRollbackFor = AccountSetupRateLimitExceededException.class
    )
    public void checkAndConsume(
            Long facilityId,
            AccountSetupRateLimitAction action,
            RequestMetadata requestMetadata
    ) {
        LocalDateTime now = LocalDateTime.now(applicationClock);
        AccountSetupRateLimitPolicy rateLimitPolicy = accountSetupConfigHelper.getRateLimitPolicy(facilityId, action);
        AccountSetupBackoffPolicy backoffPolicy = accountSetupConfigHelper.getBackoffPolicy(facilityId, action);

        String normalizedIp = normalizeIp(requestMetadata.getIpAddress());
        String normalizedUserAgent = normalizeUserAgent(requestMetadata.getUserAgent());

        AccountSetupRateLimitStateEntity ipState = getOrCreateLockedState(
                facilityId,
                action,
                AccountSetupRateLimitKeyType.IP,
                sha256Hex(normalizedIp),
                now
        );
        AccountSetupRateLimitStateEntity fingerprintState = getOrCreateLockedState(
                facilityId,
                action,
                AccountSetupRateLimitKeyType.FINGERPRINT,
                sha256Hex(normalizedIp + "|" + normalizedUserAgent),
                now
        );

        resetExpiredWindows(ipState, now);
        resetExpiredWindows(fingerprintState, now);

        List<LimitOutcome> activeBlocks = collectActiveBlocks(now, ipState, fingerprintState);
        if (!activeBlocks.isEmpty()) {
            throwRateLimitExceeded(action, selectStricterOutcome(activeBlocks), now);
        }

        List<LimitOutcome> exceededOutcomes = new ArrayList<>();
        evaluateAndBlockIfExceeded(ipState, rateLimitPolicy, backoffPolicy, now).ifPresent(exceededOutcomes::add);
        evaluateAndBlockIfExceeded(fingerprintState, rateLimitPolicy, backoffPolicy, now).ifPresent(exceededOutcomes::add);

        if (!exceededOutcomes.isEmpty()) {
            LimitOutcome selectedOutcome = selectStricterOutcome(exceededOutcomes);
            log.info(
                    "Account setup rate limit triggered facilityId={} action={} scope={} reason={} blockedUntil={}",
                    facilityId,
                    action,
                    selectedOutcome.state().getKeyType(),
                    selectedOutcome.reason(),
                    selectedOutcome.state().getBlockedUntil()
            );
            throwRateLimitExceeded(action, selectedOutcome, now);
        }

        ipState.setHourCount(ipState.getHourCount() + 1);
        ipState.setDayCount(ipState.getDayCount() + 1);
        fingerprintState.setHourCount(fingerprintState.getHourCount() + 1);
        fingerprintState.setDayCount(fingerprintState.getDayCount() + 1);
    }

    /**
     * Normalizes the request IP before hashing so equivalent values resolve to one limiter key.
     */
    private String normalizeIp(String ipAddress) {
        if (ipAddress == null) {
            return UNKNOWN_METADATA;
        }
        String trimmedIp = ipAddress.trim();
        return trimmedIp.isEmpty() ? UNKNOWN_METADATA : trimmedIp;
    }

    /**
     * Normalizes the user-agent before hashing so trivial formatting changes do not fragment budget.
     */
    private String normalizeUserAgent(String userAgent) {
        if (userAgent == null) {
            return UNKNOWN_METADATA;
        }
        String normalized = userAgent.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
        return normalized.isEmpty() ? UNKNOWN_METADATA : normalized;
    }

    /**
     * Loads the persisted limiter row under a write lock, creating it first when this
     * scope is seen for the first time.
     */
    private AccountSetupRateLimitStateEntity getOrCreateLockedState(
            Long facilityId,
            AccountSetupRateLimitAction action,
            AccountSetupRateLimitKeyType keyType,
            String keyHash,
            LocalDateTime now
    ) {
        // Lock acquisition order is fixed by the caller: IP first, then FINGERPRINT.
        return accountSetupRateLimitRepo.findForUpdate(facilityId, action, keyType, keyHash)
                .orElseGet(() -> insertAndLockState(facilityId, action, keyType, keyHash, now));
    }

    /**
     * Inserts a new limiter row with zeroed counters and then reloads it under the
     * same pessimistic lock path used for existing rows.
     */
    private AccountSetupRateLimitStateEntity insertAndLockState(
            Long facilityId,
            AccountSetupRateLimitAction action,
            AccountSetupRateLimitKeyType keyType,
            String keyHash,
            LocalDateTime now
    ) {
        accountSetupRateLimitRepo.insertIgnore(
                uidService.generateUID(),
                facilityId,
                action.name(),
                keyType.name(),
                keyHash,
                now,
                now,
                now,
                now
        );

        return accountSetupRateLimitRepo.findForUpdate(facilityId, action, keyType, keyHash)
                .orElseThrow(() -> new IllegalStateException("Failed to create or load account-setup rate-limit state"));
    }

    /**
     * Resets fixed windows once they have expired and clears stale block timestamps.
     */
    private void resetExpiredWindows(AccountSetupRateLimitStateEntity state, LocalDateTime now) {
        if (state.getBlockedUntil() != null && !state.getBlockedUntil().isAfter(now)) {
            state.setBlockedUntil(null);
        }

        if (!now.isBefore(state.getHourWindowStartedAt().plusHours(1))) {
            state.setHourWindowStartedAt(now);
            state.setHourCount(0);
        }

        if (!now.isBefore(state.getDayWindowStartedAt().plusDays(1))) {
            state.setDayWindowStartedAt(now);
            state.setDayCount(0);
            state.setBlockLevel(0);
        }
    }

    /**
     * Collects currently active block outcomes for every tracked scope so the caller
     * can reject immediately without creating a new backoff window.
     */
    private List<LimitOutcome> collectActiveBlocks(
            LocalDateTime now,
            AccountSetupRateLimitStateEntity ipState,
            AccountSetupRateLimitStateEntity fingerprintState
    ) {
        List<LimitOutcome> outcomes = new ArrayList<>();
        if (isActivelyBlocked(ipState, now)) {
            outcomes.add(new LimitOutcome(ipState, AccountSetupRateLimitReason.ACTIVE_BLOCK));
        }
        if (isActivelyBlocked(fingerprintState, now)) {
            outcomes.add(new LimitOutcome(fingerprintState, AccountSetupRateLimitReason.ACTIVE_BLOCK));
        }
        return outcomes;
    }

    /**
     * Returns whether the persisted block window still extends past the current time.
     */
    private boolean isActivelyBlocked(AccountSetupRateLimitStateEntity state, LocalDateTime now) {
        return state.getBlockedUntil() != null && state.getBlockedUntil().isAfter(now);
    }

    /**
     * Applies quota checks to a single limiter row and creates the next block window
     * when the hourly or daily budget is already exhausted.
     */
    private java.util.Optional<LimitOutcome> evaluateAndBlockIfExceeded(
            AccountSetupRateLimitStateEntity state,
            AccountSetupRateLimitPolicy rateLimitPolicy,
            AccountSetupBackoffPolicy backoffPolicy,
            LocalDateTime now
    ) {
        int hourlyLimit = getHourlyLimit(rateLimitPolicy, state.getKeyType());
        int dailyLimit = getDailyLimit(rateLimitPolicy, state.getKeyType());

        boolean exceedsHourly = state.getHourCount() >= hourlyLimit;
        boolean exceedsDaily = state.getDayCount() >= dailyLimit;

        if (!exceedsHourly && !exceedsDaily) {
            return java.util.Optional.empty();
        }

        AccountSetupRateLimitReason reason = exceedsDaily
                ? AccountSetupRateLimitReason.DAILY_LIMIT
                : AccountSetupRateLimitReason.HOURLY_LIMIT;

        // Escalation only happens when a new quota breach is created, not while an existing block is active.
        int nextBlockLevel = state.getBlockLevel() + 1;
        long blockDurationSeconds = calculateBlockDurationSeconds(nextBlockLevel, backoffPolicy);
        state.setBlockLevel(nextBlockLevel);
        state.setBlockedUntil(now.plusSeconds(blockDurationSeconds));

        return java.util.Optional.of(new LimitOutcome(state, reason));
    }

    /**
     * Returns the hourly quota that matches the current limiter scope.
     */
    private int getHourlyLimit(AccountSetupRateLimitPolicy rateLimitPolicy, AccountSetupRateLimitKeyType keyType) {
        return AccountSetupRateLimitKeyType.IP.equals(keyType)
                ? rateLimitPolicy.getHourlyIpMaxRequests()
                : rateLimitPolicy.getHourlyFingerprintMaxRequests();
    }

    /**
     * Returns the daily quota that matches the current limiter scope.
     */
    private int getDailyLimit(AccountSetupRateLimitPolicy rateLimitPolicy, AccountSetupRateLimitKeyType keyType) {
        return AccountSetupRateLimitKeyType.IP.equals(keyType)
                ? rateLimitPolicy.getDailyIpMaxRequests()
                : rateLimitPolicy.getDailyFingerprintMaxRequests();
    }

    /**
     * Mirrors the approved backoff policy: an initial fixed phase followed by exponential growth.
     */
    private long calculateBlockDurationSeconds(int blockLevel, AccountSetupBackoffPolicy backoffPolicy) {
        if (blockLevel <= backoffPolicy.getFixedAttempts()) {
            return backoffPolicy.getFixedIntervalSeconds();
        }

        int exponentialAttempt = blockLevel - backoffPolicy.getFixedAttempts() - 1;
        long delaySeconds = backoffPolicy.getExponentialBaseSeconds() * (long) Math.pow(2, exponentialAttempt);
        return Math.min(delaySeconds, backoffPolicy.getExponentialMaxSeconds());
    }

    /**
     * Chooses the stricter rejection outcome so the client sees the longest block,
     * with fingerprint winning ties over plain IP scope.
     */
    private LimitOutcome selectStricterOutcome(List<LimitOutcome> outcomes) {
        return outcomes.stream()
                .max(STRICTER_OUTCOME_COMPARATOR)
                .orElseThrow(() -> new IllegalArgumentException("At least one rate-limit outcome is required"));
    }

    /**
     * Converts a limiter outcome into the domain exception returned to the BFF layer.
     */
    private void throwRateLimitExceeded(
            AccountSetupRateLimitAction action,
            LimitOutcome outcome,
            LocalDateTime now
    ) {
        long retryAfterSeconds = Math.max(1L, Duration.between(now, outcome.state().getBlockedUntil()).getSeconds());
        throw new AccountSetupRateLimitExceededException(
                action,
                outcome.state().getKeyType(),
                outcome.reason(),
                outcome.state().getBlockedUntil(),
                retryAfterSeconds
        );
    }

    /**
     * Hashes normalized limiter metadata so the persistence layer never stores raw
     * IP addresses or user-agent strings.
     */
    private String sha256Hex(String value) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }

    /**
     * Internal value object used while evaluating a request across IP and fingerprint scopes.
     */
    private record LimitOutcome(
            AccountSetupRateLimitStateEntity state,
            AccountSetupRateLimitReason reason
    ) {
    }
}
