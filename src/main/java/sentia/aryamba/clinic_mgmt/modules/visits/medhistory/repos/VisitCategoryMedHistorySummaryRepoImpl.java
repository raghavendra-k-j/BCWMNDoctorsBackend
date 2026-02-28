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

    private static final String BASE_QUERY =
            "SELECT"
                    + " vh." + VisitHeaderConstants.COL_VISIT_HEADER_ID + " AS visitHeaderId,"
                    + " vh." + VisitHeaderConstants.COL_VISIT_ID + " AS visitNo,"
                    + " vh." + VisitHeaderConstants.COL_VISIT_DATE + " AS visitDate,"
                    + " COALESCE(JSON_ARRAYAGG(mhm." + MedHistoryMasterConst.COL_NAME + "), JSON_ARRAY()) AS medHistoryNamesJson,"
                    + " COALESCE(SUM(pmh." + PatientMedHistoryConst.COL_PMED_IS_RISK + "), 0) AS risksCount"
                    + " FROM " + VisitHeaderConstants.TABLE + " vh"
                    + " JOIN " + PatientMedHistoryConst.TBL_PATIENT_MED_HISTORY + " pmh"
                    + " ON vh." + VisitHeaderConstants.COL_VISIT_HEADER_ID + " = pmh." + PatientMedHistoryConst.COL_VISIT_ID
                    + " AND vh." + VisitHeaderConstants.COL_PATIENT_ID + " = pmh." + PatientMedHistoryConst.COL_PATIENT_ID + " COLLATE utf8mb4_unicode_ci"
                    + " AND vh." + VisitHeaderConstants.COL_VISIT_TYPE + " = pmh." + PatientMedHistoryConst.COL_VISIT_CATEGORY + " COLLATE utf8mb4_unicode_ci"
                    + " JOIN " + MedHistoryMasterConst.TBL_MED_HISTORY_MASTER + " mhm"
                    + " ON pmh." + PatientMedHistoryConst.COL_MED_HISTORY_MASTER_ID + " = mhm." + MedHistoryMasterConst.COL_MED_HISTORY_MASTER_ID
                    + " WHERE vh." + VisitHeaderConstants.COL_PATIENT_ID + " = :patientId COLLATE utf8mb4_unicode_ci"
                    + " AND vh." + VisitHeaderConstants.COL_VISIT_TYPE + " = :visitCategory COLLATE utf8mb4_unicode_ci"
                    + " AND mhm." + MedHistoryMasterConst.COL_CATEGORY + " = :category COLLATE utf8mb4_unicode_ci";

    private static final String EXCLUDE_VISIT_CLAUSE =
            " AND vh." + VisitHeaderConstants.COL_VISIT_HEADER_ID + " != :excludeVisitId";

    private static final String GROUP_ORDER =
            " GROUP BY vh." + VisitHeaderConstants.COL_VISIT_HEADER_ID + ", vh." + VisitHeaderConstants.COL_VISIT_ID + ", vh." + VisitHeaderConstants.COL_VISIT_DATE
                    + " ORDER BY vh." + VisitHeaderConstants.COL_VISIT_DATE + " DESC, vh." + VisitHeaderConstants.COL_VISIT_ID + " DESC";

    private final EntityManager em;

    @Override
    public List<VisitCategoryMedHistorySummaryProj> queryVisitCategoryMedHistorySummary(VisitCategoryMedHistorySummaryReq req) {
        String sql = BASE_QUERY;
        if (req.getExcludeVisitId() != null) {
            sql += EXCLUDE_VISIT_CLAUSE;
        }
        sql += GROUP_ORDER;

        Query query = em.createNativeQuery(sql);
        query.setParameter("patientId", req.getPatientId());
        query.setParameter("visitCategory", req.getVisitCategory().getValue());
        query.setParameter("category", req.getCategory().getValue());
        if (req.getExcludeVisitId() != null) {
            query.setParameter("excludeVisitId", req.getExcludeVisitId());
        }

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<VisitCategoryMedHistorySummaryProj> results = new ArrayList<>();
        for (Object[] row : rows) {
            VisitCategoryMedHistorySummaryProj proj = new VisitCategoryMedHistorySummaryProj();
            proj.setVisitHeaderId(row[0] != null ? ((Number) row[0]).longValue() : null);
            proj.setVisitNo(row[1] != null ? ((Number) row[1]).longValue() : null);
            proj.setVisitDate(row[2] != null ? LocalDate.parse(row[2].toString()) : null);
            proj.setMedHistoryNamesJson(row[3] != null ? row[3].toString() : null);
            proj.setRisksCount(row[4] != null ? ((Number) row[4]).longValue() : 0L);
            results.add(proj);
        }

        return results;
    }
}
