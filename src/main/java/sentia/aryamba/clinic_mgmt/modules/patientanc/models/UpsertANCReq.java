package sentia.aryamba.clinic_mgmt.modules.patientanc.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UpsertANCReq {

    private Integer  Id;
    private Integer  ancVisitid;
    private String  ancWomanid;
    private String  ancDate;
    private String  ancType;
    private String  ancSeenby;
    private String  ancWeight;
    private Integer  ancBpsys;
    private Integer  ancBpdia;
    private Integer  ancPulse;
    private Integer  ancGestweeks;
    private Integer  ancGestdays;
    private String  ancSfh;
    private String  ancPresentation;
    private Integer  ancFetalheart;
    private String  ancComplaints;
    private String  ancRisks;
    private String  ancPlanofmanagement;
    private String  ancDoctornotes;
    private String  ancTests;
    private String  ancScans;
    private String  ancPrescriptions;
    private String  ancNextvisitdate;
    private Integer  ancAmounttocollect;
}
