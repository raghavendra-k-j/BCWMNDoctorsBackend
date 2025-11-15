package sentia.aryamba.clinic_mgmt.modules.patientanc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientanc.constants.ANCConstants;

@Entity
@Setter
@Getter
@Table(name = "anc")
public class ANC extends AuditableEntity {

    @Id
    @Column(name = ANCConstants.Columns.AUTO_ID)
    private Integer Id;
    @Column(name = ANCConstants.Columns.ANC_FACILITYID)
    private Integer facilityId;
    @Column(name = ANCConstants.Columns.ANC_BRANCHID)
    private Integer branchId;
    @Column(name = ANCConstants.Columns.ANC_VISITID)
    private Integer ancVisitid;
    @Column(name = ANCConstants.Columns.ANC_WOMANID)
    private String ancWomanid;
    @Column(name = ANCConstants.Columns.ANC_DATE)
    private String ancDate;
    @Column(name = ANCConstants.Columns.ANC_TYPE)
    private String ancType;
    @Column(name = ANCConstants.Columns.ANC_SEENBY)
    private String ancSeenby;
    @Column(name = ANCConstants.Columns.ANC_WEIGHT)
    private String ancWeight;
    @Column(name = ANCConstants.Columns.ANC_BPSYS)
    private Integer ancBpsys;
    @Column(name = ANCConstants.Columns.ANC_BPDIA)
    private Integer ancBpdia;
    @Column(name = ANCConstants.Columns.ANC_PULSE)
    private Integer ancPulse;
    @Column(name = ANCConstants.Columns.ANC_GESTWEEKS)
    private Integer ancGestweeks;
    @Column(name = ANCConstants.Columns.ANC_GESTDAYS)
    private Integer ancGestdays;
    @Column(name = ANCConstants.Columns.ANC_SFH)
    private String ancSfh;
    @Column(name = ANCConstants.Columns.ANC_PRESENTATION)
    private String ancPresentation;
    @Column(name = ANCConstants.Columns.ANC_FETALHEART)
    private Integer ancFetalheart;
    @Column(name = ANCConstants.Columns.ANC_COMPLAINTS)
    private String ancComplaints;
    @Column(name = ANCConstants.Columns.ANC_RISKS)
    private String ancRisks;
    @Column(name = ANCConstants.Columns.ANC_PLANOFMANAGEMENT)
    private String ancPlanofmanagement;
    @Column(name = ANCConstants.Columns.ANC_DOCTORNOTES)
    private String ancDoctornotes;
    @Column(name = ANCConstants.Columns.ANC_TESTS)
    private String ancTests;
    @Column(name = ANCConstants.Columns.ANC_SCANS)
    private String ancScans;
    @Column(name = ANCConstants.Columns.ANC_PRESCRIPTIONS)
    private String ancPrescriptions;
    @Column(name = ANCConstants.Columns.ANC_NEXTVISITDATE)
    private String ancNextvisitdate;
    @Column(name = ANCConstants.Columns.ANC_AMOUNTTOCOLLECT)
    private Integer ancAmounttocollect;
    /*@Column(name = ANCConstants.Columns.CREATED_BY)
    private String createdBy;
    @Column(name = ANCConstants.Columns.CREATED_DATE)
    private String createdDate;
    @Column(name = ANCConstants.Columns.UPDATED_BY)
    private String updatedBy;
    @Column(name = ANCConstants.Columns.UPDATED_DATE)
    private String updatedDate;
*/
}
