package sentia.aryamba.clinic_mgmt.modules.pg.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PGOrderDetails {
    
    private String id;
    private String entity;
    private Long amount;
    private Long amountPaid;
    private Long amountDue;
    private String currency;
    private String receipt;
    private String status;
    private Integer attempts;
    private Map<String, Object> notes;
    private Long createdAt;

}
