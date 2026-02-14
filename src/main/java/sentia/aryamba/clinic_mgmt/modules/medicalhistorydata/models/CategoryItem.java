package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;



@Getter
@Setter
@Builder
public class CategoryItem {

    private String name;
    private String selectedOption;
    private String planOfManagement;
    private String since;
    private String notes;
    private Boolean hasRisk;
}