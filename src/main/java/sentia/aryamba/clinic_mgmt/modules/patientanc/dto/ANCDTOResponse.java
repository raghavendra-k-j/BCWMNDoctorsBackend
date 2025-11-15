package sentia.aryamba.clinic_mgmt.modules.patientanc.dto;

import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;

public class ANCDTOResponse {

    // Entity → DTO
    public static ANCDTO toDTO(ANC anc) {
        if (anc == null) return null;

        ANCDTO dto = new ANCDTO();
        dto.setId(anc.getId());
        dto.setAncVisitid(anc.getAncVisitid());
        dto.setAncWomanid(anc.getAncWomanid());
        dto.setAncDate(anc.getAncDate());
        dto.setAncType(anc.getAncType());
        dto.setAncSeenby(anc.getAncSeenby());
        dto.setAncWeight(anc.getAncWeight());
        dto.setAncBpsys(anc.getAncBpsys());
        dto.setAncBpdia(anc.getAncBpdia());
        dto.setAncPulse(anc.getAncPulse());
        dto.setAncGestweeks(anc.getAncGestweeks());
        dto.setAncGestdays(anc.getAncGestdays());

        dto.setAncSfh(anc.getAncSfh());
        dto.setAncPrescriptions(anc.getAncPresentation());
        dto.setAncFetalheart(anc.getAncFetalheart());
        dto.setAncComplaints(anc.getAncComplaints());
        dto.setAncRisks(anc.getAncRisks());
        dto.setAncPlanofmanagement(anc.getAncPlanofmanagement());
        dto.setAncDoctornotes(anc.getAncDoctornotes());
        dto.setAncTests(anc.getAncTests());
        dto.setAncScans(anc.getAncScans());
        dto.setAncPrescriptions(anc.getAncPrescriptions());
        dto.setAncNextvisitdate(anc.getAncNextvisitdate());
        dto.setAncAmounttocollect(anc.getAncAmounttocollect());

      /*  dto.setCreatedBy(a.getCreatedBy());
        dto.setCreatedDate(anc.getCreatedDate());
        dto.setUpdatedBy(anc.getUpdatedBy());
        dto.setUpdatedDate(anc.getUpdatedDate());*/
        return dto;
    }

    // DTO → Entity
    public static ANC toEntity(ANCDTO dto, boolean isCreate) {
        if (dto == null) return null;

        ANC anc = new ANC();

        // Only set ID if it's NOT a create operation
        if(!isCreate)
        anc.setId(dto.getId());
        else
            anc.setId(null);
        anc.setAncVisitid(dto.getAncVisitid());
        anc.setAncWomanid(dto.getAncWomanid());
        anc.setAncDate(dto.getAncDate());
        anc.setAncType(dto.getAncType());
        anc.setAncSeenby(dto.getAncSeenby());
        anc.setAncWeight(dto.getAncWeight());
        anc.setAncBpsys(dto.getAncBpsys());
        anc.setAncBpdia(dto.getAncBpdia());
        anc.setAncPulse(dto.getAncPulse());
        anc.setAncGestweeks(dto.getAncGestweeks());
        anc.setAncGestdays(dto.getAncGestdays());

        anc.setAncSfh(dto.getAncSfh());
        anc.setAncPrescriptions(dto.getAncPresentation());
        anc.setAncFetalheart(dto.getAncFetalheart());
        anc.setAncComplaints(dto.getAncComplaints());
        anc.setAncRisks(dto.getAncRisks());
        anc.setAncPlanofmanagement(dto.getAncPlanofmanagement());
        anc.setAncDoctornotes(dto.getAncDoctornotes());
        anc.setAncTests(dto.getAncTests());
        anc.setAncScans(dto.getAncScans());
        anc.setAncPrescriptions(dto.getAncPrescriptions());
        anc.setAncNextvisitdate(dto.getAncNextvisitdate());
        anc.setAncAmounttocollect(dto.getAncAmounttocollect());

       /* anc.setCreatedBy(dto.getCreatedBy());
        anc.setCreatedDate(dto.getCreatedDate());
        anc.setUpdatedBy(dto.getUpdatedBy());
        anc.setUpdatedDate(dto.getUpdatedDate());*/

        return anc;
    }
}
