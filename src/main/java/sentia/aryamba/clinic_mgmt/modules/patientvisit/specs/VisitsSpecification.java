package sentia.aryamba.clinic_mgmt.modules.patientvisit.specs;


import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.ArrayList;
import java.util.List;

public class VisitsSpecification {

    public static Specification<VisitHistoryEntity> build(
            String patientId,
            VisitSearchRequest request
    ) {
        return (root, query, cb) -> {

            List<Predicate> andPredicates = new ArrayList<>();

            // ✅ Mandatory filters (AND)
            andPredicates.add(cb.equal(root.get("patientId"), patientId));
//            andPredicates.add(cb.isTrue(root.get("isActive")));

            // 🔍 OR SEARCH block
            List<Predicate> orPredicates = new ArrayList<>();

//            if (request.getDoctorName() != null && !request.getDoctorName().isBlank()) {
//                orPredicates.add(cb.like(
//                        cb.lower(root.get("doctorName")),
//                        "%" + request.getDoctorName().toLowerCase() + "%"
//                ));
//            }

         /*   // 🔗 JOIN doctor table
            Join<VisitHistoryEntity, StaffEntity> doctorJoin =
                    root.join("doctorId", JoinType.LEFT);*/

            Join<VisitHistoryEntity, StaffEntity> doctorJoin =
                    root.join("doctor", JoinType.LEFT);

            // 🔍 Doctor Name Search
            if (request.getDoctorName() != null && !request.getDoctorName().isBlank()) {
                andPredicates.add(cb.like(
                        cb.lower(doctorJoin.get("firstName")),
                        "%" + request.getDoctorName().toLowerCase() + "%"
                ));
            }



            // ➕ Attach OR block only if search fields exist
            if (!orPredicates.isEmpty()) {
                andPredicates.add(cb.or(orPredicates.toArray(new Predicate[0])));
            }


            // 📅 DATE RANGE filter (AND)
            if (request.getFromDate() != null && request.getToDate() != null) {
                andPredicates.add(cb.between(
                        root.get("visitDate"),
                        request.getFromDate(),
                        request.getToDate()
                ));
            } else if (request.getFromDate() != null) {
                andPredicates.add(cb.greaterThanOrEqualTo(
                        root.get("visitDate"),
                        request.getFromDate()
                ));
            } else if (request.getToDate() != null) {
                andPredicates.add(cb.lessThanOrEqualTo(
                        root.get("visitDate"),
                        request.getToDate()
                ));
            }

            return cb.and(andPredicates.toArray(new Predicate[0]));
        };
    }


    /*public static Specification<PatientUploadedReport> build(
            Long patientId,
            PatientUploadedReportSearchRequest request
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // mandatory patient filter
            predicates.add(cb.equal(root.get("patientId"), patientId));
            predicates.add(cb.isTrue(root.get("isActive")));

            // 🔍 SEARCH (LIKE)
            if (request.getReportType() != null) {
                predicates.add(cb.like(
                        cb.lower(root.get("reportType")),
                        "%" + request.getReportType().toLowerCase() + "%"
                ));
            }

            if (request.getReportName() != null) {
                predicates.add(cb.like(
                        cb.lower(root.get("reportName")),
                        "%" + request.getReportName().toLowerCase() + "%"
                ));
            }

            if (request.getReportDoneFacilityName() != null) {
                predicates.add(cb.like(
                        cb.lower(root.get("reportDoneFacilityName")),
                        "%" + request.getReportDoneFacilityName().toLowerCase() + "%"
                ));
            }

            // 📍 LOCATION FILTER
            if (request.getReportDoneLocation() != null) {
                predicates.add(cb.like(
                        cb.lower(root.get("reportDoneLocation")),
                        "%" + request.getReportDoneLocation().toLowerCase() + "%"
                ));
            }

            // 📅 DATE RANGE FILTER
            if (request.getFromDate() != null && request.getToDate() != null) {
                predicates.add(cb.between(
                        root.get("reportDoneAt"),
                        request.getFromDate(),
                        request.getToDate()
                ));
            } else if (request.getFromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("reportDoneAt"),
                        request.getFromDate()
                ));
            } else if (request.getToDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("reportDoneAt"),
                        request.getToDate()
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }*/
}