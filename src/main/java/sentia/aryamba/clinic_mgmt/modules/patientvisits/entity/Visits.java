package sentia.aryamba.clinic_mgmt.modules.patientvisits.entity;

import jakarta.persistence.*;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.constants.VisitsConstants;
@Entity
@Setter
@Getter
public class Visits {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = VisitsConstants.Columns.AUTO_ID)
    private Integer Id;

    @Column(name = VisitsConstants.Columns.VIS_VISITID)
    private Integer visVisitId;

    @Column(name = VisitsConstants.Columns.VIS_WOMANID)
    private String visWomanId;

    @Column(name = VisitsConstants.Columns.VIS_DOCID)
    private String visDocId;

    @Column(name = VisitsConstants.Columns.VIS_DATE)
    private String visDate;

    @Column(name = VisitsConstants.Columns.VIS_TIME)
    private String visTime;

    @Column(name = VisitsConstants.Columns.VIS_STATUS)
    private String visStatus;

    @Column(name = VisitsConstants.Columns.VIS_PAYMENT)
    private String visPayment;

    @Column(name = VisitsConstants.Columns.CREATED_BY)
    private String createdBy;

    @Column(name = VisitsConstants.Columns.CREATED_DATE)
    private String createdDate;
    @Column(name = VisitsConstants.Columns.UPDATED_BY)
    private String updatedBy;
    @Column(name = VisitsConstants.Columns.UPDATED_DATE)
    private String updatedDate;


}




