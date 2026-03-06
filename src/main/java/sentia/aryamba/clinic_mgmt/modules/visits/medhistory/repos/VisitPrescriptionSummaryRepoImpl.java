package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.VisitHeaderConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.PrescriptionNotesConstants;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitPrescriptionSummaryProj;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


/*
 * Code Review: COMPLETED
 */
@Repository
@RequiredArgsConstructor
public class VisitPrescriptionSummaryRepoImpl implements VisitPrescriptionSummaryRepo {

    private static final String QUERY =
            "SELECT"
                    + " v." + VisitHeaderConstants.COL_VISIT_HEADER_ID + " AS visitHeaderId,"
                    + " v." + VisitHeaderConstants.COL_VISIT_ID + " AS visitNo,"
                    + " v." + VisitHeaderConstants.COL_VISIT_DATE + " AS visitDate,"
                    + " JSON_ARRAYAGG(p." + PrescriptionNotesConstants.COL_PRES_MED_NAME + ") AS medicationNamesJson"
                    + " FROM " + PrescriptionNotesConstants.TABLE_NAME + " p"
                    + " JOIN " + VisitHeaderConstants.TABLE + " v"
                    + " ON p." + PrescriptionNotesConstants.COL_VISIT_ID + " = v." + VisitHeaderConstants.COL_VISIT_ID
                    + " AND v." + VisitHeaderConstants.COL_PATIENT_ID + " = :patientId"
                    + " WHERE p." + PrescriptionNotesConstants.COL_PATIENT_ID + " = :patientId"
                    + " AND v." + VisitHeaderConstants.COL_VISIT_ID + " != :excludeVisitId"
                    + " AND p." + PrescriptionNotesConstants.COL_VISIT_TYPE + " = 'Gynae'"   // ← fixed: was v.vhea_visit_category
                    + " AND p." + PrescriptionNotesConstants.COL_IsCurrentMedication + " = 1"
                    + " GROUP BY v." + VisitHeaderConstants.COL_VISIT_HEADER_ID + ", v." + VisitHeaderConstants.COL_VISIT_ID + ", v." + VisitHeaderConstants.COL_VISIT_DATE
                    + " ORDER BY v." + VisitHeaderConstants.COL_VISIT_DATE + " DESC, v." + VisitHeaderConstants.COL_VISIT_ID + " DESC";

    private final EntityManager em;

    @Override
    public List<VisitPrescriptionSummaryProj> queryPrescriptionSummary(String patientId, Long excludeVisitId) {
        Query query = em.createNativeQuery(QUERY);
        query.setParameter("patientId", patientId);
        query.setParameter("excludeVisitId", excludeVisitId);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<VisitPrescriptionSummaryProj> results = new ArrayList<>();
        for (Object[] row : rows) {
            VisitPrescriptionSummaryProj proj = new VisitPrescriptionSummaryProj();
            proj.setVisitId(row[0] != null ? ((Number) row[0]).longValue() : null);
            proj.setVisitNo(row[1] != null ? ((Number) row[1]).longValue() : null);
            proj.setVisitDate(row[2] != null ? LocalDate.parse(row[2].toString()) : null);
            proj.setMedicationNamesJson(row[3] != null ? row[3].toString() : null);
            results.add(proj);
        }
        return results;
    }
}