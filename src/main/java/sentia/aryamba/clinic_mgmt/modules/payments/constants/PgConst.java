package sentia.aryamba.clinic_mgmt.modules.payments.constants;

import java.math.BigDecimal;

public class PgConst {
    public static final int RECEIPT_NUMBER_MAX_LENGTH = 40;
    public static final int MAX_NO_ORDER_NOTES_LENGTH = 15;
    public static final BigDecimal MIN_PG_AMOUNT = BigDecimal.ONE;
    public static final BigDecimal MAX_PG_AMOUNT = new BigDecimal("100000");
}