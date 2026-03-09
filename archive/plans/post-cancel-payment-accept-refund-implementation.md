# Post Cancel Payment Accept Refund Implementation Plan

## Overview
Complete the full refund implementation for post cancellation accept in `PostCancelPaymentAcceptService`.

## Context Analysis

### Current State
- `PostCancelPaymentAcceptService` has two empty methods:
  - `createRefund(Long apptId)` - Should create a refund entity when payment was received after cancellation
  - `updateApprovedStatus(Long apptId)` - Should update the payment approved status in database for showing user-friendly message

### Existing Patterns
- `ApptCancellationHelper.createRefundEntity()` shows how refund entities are created
- `ApptCancellationRefundCalculator.calculateRefundBreakdown()` calculates refund amounts
- `ApptConfigHelper.getRefundPercentage()` gets refund percentage based on tier
- `RefundTier.FULL_REFUND` is used for post-cancel payments (100% refund)

### Database Schema
The `appointment_payment` table has the following columns (defined in `ApptPaymentConst`):
- `appy_is_payment_received` - Boolean flag indicating payment was received
- `appy_is_payment_approved` - Boolean flag indicating payment was authorized at PG
- `appy_is_payment_received_post_cancel` - Boolean flag indicating payment was received after cancellation

## Implementation Tasks

### Task 1: Add Missing Fields to ApptPaymentEntity

**File:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/ApptPaymentEntity.java`

The entity is missing three fields that exist in the database:

```java
/**
 * Indicates whether the payment was received (captured) from the payment gateway.
 * This is different from payment status.
 */
@Column(name = ApptPaymentConst.COL_IS_PAYMENT_RECEIVED)
private Boolean isPaymentReceived;

/**
 * Indicates whether the payment was authorized at the payment gateway.
 * Set to true when user makes payment, even if not yet captured.
 */
@Column(name = ApptPaymentConst.COL_IS_PAYMENT_APPROVED)
private Boolean isPaymentApproved;

/**
 * Indicates whether the payment was received after the appointment was cancelled.
 * When true, a full refund should be processed.
 */
@Column(name = ApptPaymentConst.COL_IS_PAYMENT_RECEIVED_POST_CANCEL)
private Boolean isPaymentReceivedPostCancel;
```

### Task 2: Implement createRefund Method

**File:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/refund/services/PostCancelPaymentAcceptService.java`

The method should:
1. Fetch the appointment entity by apptId
2. Fetch the payment entity by apptId
3. Validate that payment was received after cancellation (`isPaymentReceivedPostCancel == true`)
4. Calculate refund using `ApptCancellationRefundCalculator`
5. Create and save the refund entity with:
   - `refundTier = RefundTier.FULL_REFUND`
   - `refundPercentage = 100`
   - `calculatedRefundAmount = netAmount` (totalAmount - pgFee)
   - `finalRefundAmount = calculatedRefundAmount`
   - `status = ApptRefundStatus.PENDING`

**Dependencies needed:**
- `ApptRepo` - to fetch appointment
- `ApptPaymentRepo` - to fetch payment
- `ApptCancellationRefundCalculator` - to calculate refund
- `ApptConfigHelper` - to get refund percentage
- `AuditHelperService` - to audit changes
- `RequestMetaDataHelper` - to get current actor info

### Task 3: Implement updateApprovedStatus Method

**File:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/refund/services/PostCancelPaymentAcceptService.java`

The method should:
1. Fetch the payment entity by apptId
2. Set `isPaymentApproved = true`
3. Update `updatedAt` timestamp
4. Save the payment entity
5. Audit the change

**Dependencies needed:**
- `ApptPaymentRepo` - to fetch and save payment
- `AuditHelperService` - to audit changes
- `RequestMetaDataHelper` - to get current actor info

### Task 4: Add Necessary Repository Queries

**File:** `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/repos/ApptRepo.java`

May need to add a method to fetch appointment with payment details:
```java
@Query("SELECT a FROM ApptEntity a WHERE a.apptId = :apptId")
Optional<ApptEntity> findById(@Param("apptId") Long apptId);
```

### Task 5: Verify Implementation

Ensure the implementation follows existing patterns:
- Use `@Transactional(propagation = Propagation.MANDATORY)` as specified
- Use `LocalDateTime.now()` for timestamps
- Use `AuditHelperService` for auditing
- Follow the pattern in `ApptCancellationHelper.createRefundEntity()`

## Sequence Diagram

```mermaid
sequenceDiagram
    participant Caller
    participant PostCancelPaymentAcceptService
    participant ApptRepo
    participant ApptPaymentRepo
    participant ApptCancellationRefundCalculator
    participant ApptRefundRepo
    participant AuditHelperService

    Note over Caller,PostCancelPaymentAcceptService: Transaction already active

    Caller->>PostCancelPaymentAcceptService: createRefund(apptId)
    PostCancelPaymentAcceptService->>ApptRepo: findById(apptId)
    ApptRepo-->>PostCancelPaymentAcceptService: ApptEntity
    PostCancelPaymentAcceptService->>ApptPaymentRepo: findByApptId(apptId)
    ApptPaymentRepo-->>PostCancelPaymentAcceptService: ApptPaymentEntity
    PostCancelPaymentAcceptService->>PostCancelPaymentAcceptService: Validate isPaymentReceivedPostCancel
    PostCancelPaymentAcceptService->>ApptCancellationRefundCalculator: calculateRefundBreakdown()
    ApptCancellationRefundCalculator-->>PostCancelPaymentAcceptService: RefundCalculation
    PostCancelPaymentAcceptService->>PostCancelPaymentAcceptService: Create ApptRefundEntity
    PostCancelPaymentAcceptService->>ApptRefundRepo: save(refundEntity)
    ApptRefundRepo-->>PostCancelPaymentAcceptService: saved entity
    PostCancelPaymentAcceptService->>AuditHelperService: auditUpdates()
    PostCancelPaymentAcceptService-->>Caller: void

    Caller->>PostCancelPaymentAcceptService: updateApprovedStatus(apptId)
    PostCancelPaymentAcceptService->>ApptPaymentRepo: findByApptId(apptId)
    ApptPaymentRepo-->>PostCancelPaymentAcceptService: ApptPaymentEntity
    PostCancelPaymentAcceptService->>PostCancelPaymentAcceptService: Set isPaymentApproved = true
    PostCancelPaymentAcceptService->>ApptPaymentRepo: save(paymentEntity)
    ApptPaymentRepo-->>PostCancelPaymentAcceptService: saved entity
    PostCancelPaymentAcceptService->>AuditHelperService: auditUpdates()
    PostCancelPaymentAcceptService-->>Caller: void
```

## Key Considerations

1. **Transaction Management**: Both methods use `@Transactional(propagation = Propagation.MANDATORY)`, meaning they must be called within an existing transaction.

2. **Refund Tier**: For post-cancel payments, the refund tier should be `RefundTier.FULL_REFUND` with 100% refund percentage.

3. **Refund Amount**: The refund amount should be the net amount (totalAmount - pgFee), not the total amount.

4. **Audit Trail**: All changes must be audited using `AuditHelperService`.

5. **Error Handling**: Appropriate exceptions should be thrown if:
   - Appointment not found
   - Payment not found
   - Payment was not received after cancellation

6. **Actor Information**: Use `RequestMetaDataHelper` to get current actor information for audit purposes.

## Related Files

- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/entities/ApptPaymentEntity.java` - Needs field additions
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/refund/services/PostCancelPaymentAcceptService.java` - Main implementation
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/services/ApptCancellationHelper.java` - Reference pattern
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/services/ApptCancellationRefundCalculator.java` - Refund calculation
- `src/main/java/sentia/aryamba/clinic_mgmt/modules/appointments/services/ApptConfigHelper.java` - Configuration lookup
