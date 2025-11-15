package sentia.aryamba.clinic_mgmt.modules.pg.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CreatePGOrderRes {
    private String orderId;
    private BigDecimal amount;
    private BigDecimal amountPaid;
    private BigDecimal amountDue;
    private String currency;
    private String receiptId;
    private String status;
    private Integer attempts;
}
