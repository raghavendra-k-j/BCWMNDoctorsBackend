package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.VisitHeaderConstants;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterConst;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.PatientMedHistoryConst;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitCategoryMedHistorySummaryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitCategoryMedHistorySummaryProj;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Repository
@RequiredArgsConstructor
public class VisitCategoryMedHistorySummaryRepoImpl implements VisitCategoryMedHistorySummaryRepo {

    private static final String QUERY =
            "SELECT"
                    + " v." + VisitHeaderConstants.COL_VISIT_ID + " AS visitId,"
                    + " v." + VisitHeaderConstants.COL_VISIT_HEADER_ID + " AS visitNo,"
                    + " v." + VisitHeaderConstants.COL_VISIT_DATE + " AS visitDate,"
                    + " JSON_ARRAYAGG(m." + MedHistoryMasterConst.COL_NAME + ") AS medHistoryNamesJson,"
                    + " SUM(CASE WHEN pmh." + PatientMedHistoryConst.COL_PMED_IS_RISK + " = true THEN 1 ELSE 0 END) AS risksCount"
                    + " FROM " + PatientMedHistoryConst.TBL_PATIENT_MED_HISTORY + " pmh"
                    + " JOIN " + MedHistoryMasterConst.TBL_MED_HISTORY_MASTER + " m"
                    + " ON pmh." + PatientMedHistoryConst.COL_MED_HISTORY_MASTER_ID + " = m." + MedHistoryMasterConst.COL_MED_HISTORY_MASTER_ID
                    + " JOIN " + VisitHeaderConstants.TABLE + " v"
                    + " ON pmh." + PatientMedHistoryConst.COL_VISIT_ID + " = v." + VisitHeaderConstants.COL_VISIT_ID
                    + " WHERE pmh." + PatientMedHistoryConst.COL_PATIENT_ID + " = :patientId"
                    + " AND pmh." + PatientMedHistoryConst.COL_VISIT_CATEGORY + " = :visitCategory"
                    + " AND m." + MedHistoryMasterConst.COL_CATEGORY + " = :category"
                    + " GROUP BY v." + VisitHeaderConstants.COL_VISIT_ID + ", v." + VisitHeaderConstants.COL_VISIT_HEADER_ID + ", v." + VisitHeaderConstants.COL_VISIT_DATE
                    + " ORDER BY v." + VisitHeaderConstants.COL_VISIT_DATE + " DESC";


    private final EntityManager em;

    @Override
    public List<VisitCategoryMedHistorySummaryProj> queryVisitCategoryMedHistorySummary(VisitCategoryMedHistorySummaryReq req) {
        Query query = em.createNativeQuery(QUERY);
        query.setParameter("patientId", req.getPatientId());
        query.setParameter("visitCategory", req.getVisitCategory().getValue());
        query.setParameter("category", req.getCategory().getValue());

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<VisitCategoryMedHistorySummaryProj> results = new ArrayList<>();
        for (Object[] row : rows) {
            VisitCategoryMedHistorySummaryProj proj = new VisitCategoryMedHistorySummaryProj();
            proj.setVisitId(row[0] != null ? ((Number) row[0]).longValue() : null);
            proj.setVisitNo(row[1] != null ? ((Number) row[1]).longValue() : null);
            proj.setVisitDate(row[2] != null ? LocalDate.parse(row[2].toString()) : null);
            proj.setMedHistoryNamesJson(row[3] != null ? row[3].toString() : null);
            proj.setRisksCount(row[4] != null ? ((Number) row[4]).longValue() : 0L);
            results.add(proj);
        }

        return results;
    }
}