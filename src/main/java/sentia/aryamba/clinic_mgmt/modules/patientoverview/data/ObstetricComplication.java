package sentia.aryamba.clinic_mgmt.modules.patientoverview.data;

public class ObstetricComplication {

    private Boolean isRisk;
    private String complication;
    private String planOfmanagement;

    public Boolean getIsRisk() {
        return isRisk;
    }

    public void setIsRisk(Boolean isRisk) {
        this.isRisk = isRisk;
    }

    public String getComplication() {
        return complication;
    }

    public void setComplication(String complication) {
        this.complication = complication;
    }

    public String getPlanOfmanagement() {
        return planOfmanagement;
    }

    public void setPlanOfmanagement(String planOfmanagement) {
        this.planOfmanagement = planOfmanagement;
    }
}