package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.GynaeVisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.VisitHeaderRepository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.specification.GynaeVisitsSpecification;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.specs.VisitsSpecification;

@Service
@RequiredArgsConstructor
public class GynaeVisitHistoryService {

    private final VisitHeaderRepository visitHeaderRepository;


    public Page<VisitHeaderEntity> searchReports(
            Long patientId,
            GynaeVisitSearchRequest request
    ) {

        Sort sort = Sort.by(
                request.getSortDirection().equalsIgnoreCase("ASC")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                request.getSortBy()
        );

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                sort
        );

        Specification<VisitHeaderEntity> spec =
                GynaeVisitsSpecification.build(patientId, request);

        return visitHeaderRepository.findAll(spec, pageable);
    }
}
