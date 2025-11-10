package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.constants.LabRecordConstants;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
public class LabRecords {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = LabRecordConstants.Columns.AUTO_ID)
    private Integer Id;
    @Column(name = LabRecordConstants.Columns.LAB_TESTID)
    private Integer labTestId;
    @Column(name = LabRecordConstants.Columns.LAB_WOMANID)
    private String visWomanId;
    @Column(name = LabRecordConstants.Columns.LAB_TESTNAME)
    private String labTestName;
    @Column(name = LabRecordConstants.Columns.LAB_DATE)
    private String labDate;
    @Column(name = LabRecordConstants.Columns.LAB_CONDUCTEDBYNAME)
    private String labConductedByName;
    @Column(name = LabRecordConstants.Columns.LAB_SUGGESTEDBY)
    private String labSuggestedBy;
    @Column(name = LabRecordConstants.Columns.LAB_REPORTPATH)
    private String labReportPath;
    @Column(name = LabRecordConstants.Columns.LAB_PAYMENTSTATUS)
    private String labPaymentStatus;
    @Column(name = DBConstants.WomanReg.Columns.CREATED_BY)
    private String createdBy;
    @Column(name = DBConstants.WomanReg.Columns.CREATED_AT)
    private LocalDateTime createdAt;
    @Column(name = DBConstants.WomanReg.Columns.UPDATED_BY)
    private String updatedBy;
    @Column(name = DBConstants.WomanReg.Columns.UPDATED_AT)
    private LocalDateTime updatedAt;


}
