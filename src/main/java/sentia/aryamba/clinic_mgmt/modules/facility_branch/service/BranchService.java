package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchResponse;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_SearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.specifications.BranchSpecs;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;

@Service
@AllArgsConstructor
public class BranchService {

    FacilityBranchRepository facilityBranchRepository;
    private final StaffAccessService staffAccessService;
    private final FacilityBranchDetailHelper facilityBranchDetailHelper;
    private final AppMessageSource ms;

    public List<FacilityBranchResponse> getBranchesByFacility(Long facilityId) {
        return facilityBranchRepository
                .findByFacilityIdAndIsActiveTrue(facilityId)
                .stream()
                .map(b -> new FacilityBranchResponse(
                        b.getBranchId(),
                        b.getBranchName(),
                        b.getBranchType(),
                        b.getBranchCity(),
                        b.getIsActive()
                ))
                .toList();
    }

    public Page<FacilityBranch> searchReports(
            Long facilityId,
            FacilityBranch_SearchRequest request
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

        Specification<FacilityBranch> spec =
                BranchSpecs.build(facilityId, request);

        return facilityBranchRepository.findAll(spec, pageable);
    }



    public FacilityBranchDetails getFacilityBranchDetailsById(CurrentStaff staff, Long facilityId, Long branchId) {
        staffAccessService.ensureAuthorized(staff);
        if (branchId == null) {
            throw HttpException.badRequest(ms.get(MBranch.branch_id_required));
        }

        FacilityBranchDetails facilityHolidayDetailsList = facilityBranchDetailHelper.buildScopedFacilityBranchDetailsById(

                facilityId,branchId
        );

        if (facilityHolidayDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MBranch.branch_not_found_title),
                    ms.get(MBranch.branch_not_found_details)
            );
        }

        return facilityHolidayDetailsList;
    }
}
