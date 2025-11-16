package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorFeeEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorFeeListItem;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Repository
public class QueryDoctorFeesRepoImpl implements QueryDoctorFeesRepo {

    @PersistenceContext
    private EntityManager em;

        private static final String QUERY_TEMPLATE = """
            SELECT new ${listItemClass}(f.feeId, f.feeType, f.amount, f.isCustom, f.minAmount, f.maxAmount)
            FROM ${entityClass} f
            WHERE f.doctorId = :doctorId AND f.isActive = TRUE
            ORDER BY f.displayOrder ASC
            """;

    private static final Map<String, String> PLACEHOLDERS = Map.of(
            "listItemClass", DoctorFeeListItem.class.getName(),
            "entityClass", DoctorFeeEntity.class.getName()
    );

    @Override
    public List<DoctorFeeListItem> findActiveFeesByDoctorId(Long doctorId) {
        if (doctorId == null) return Collections.emptyList();
        String jpql = StringSubstitutor.replace(QUERY_TEMPLATE, PLACEHOLDERS);

        var query = em.createQuery(jpql, DoctorFeeListItem.class);
        query.setParameter("doctorId", doctorId);
        return query.getResultList();
    }
}
