package sentia.aryamba.clinic_mgmt.modules.conditions.models;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.conditions.constants.ConditionsConstants;

@Setter
@Getter
public class ConditionsDetails {

    private Integer conditionId;
    private String categoryName;
    private String conditionName;
    private String type;
    private String applicableFor;
}
