package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.constants.ObstetricHistoryConstants;

import java.time.LocalDateTime;

@Entity
@Table(name = ObstetricHistoryConstants.TABLE_NAME)
@Setter
@Getter
public class ObstetricHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ObstetricHistoryConstants.Columns.AUTO_ID)
    private String Id;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_WOMANID)
    private String obsWomanid;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_YEAR)
    private String obsYear;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_ANTENATAL)
    private String obsAntenatal;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_MODEOFDELIVERY)
    private String obsModeofdelivery;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_SEX)
    private String obsSex;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_WEIGHT)
    private String obsWeight;
    @Column(name = ObstetricHistoryConstants.Columns.OBS_REMARKS)
    private String obsRemarks;
    @Column(name = DBConstants.WomanReg.Columns.CREATED_BY)
    private String createdBy;
    @Column(name = DBConstants.WomanReg.Columns.CREATED_AT)
    private LocalDateTime createdAt;
    @Column(name = DBConstants.WomanReg.Columns.UPDATED_BY)
    private String updatedBy;
    @Column(name = DBConstants.WomanReg.Columns.UPDATED_AT)
    private LocalDateTime updatedAt;
    
}
