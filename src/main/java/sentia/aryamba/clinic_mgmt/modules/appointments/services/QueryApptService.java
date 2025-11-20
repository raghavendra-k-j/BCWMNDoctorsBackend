package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptsReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.specs.QueryApptsSpecs;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class QueryApptService {

	private final ApptRepo apptRepo;
	private final StaffAccessService staffAccessService;

	public PagedRes<ApptListItem> queryAppts(CurrentStaff staff, QueryApptsReq req) {
		staffAccessService.ensureAuthorized(staff);
		if (req == null) req = new QueryApptsReq();

		req.normalizePageParams();

		QueryApptsSpecs specs = new QueryApptsSpecs(
				req.getSort(),
				req.getPageNumber(),
				req.getPageSize(),
				StringUtils.trimToNull(req.getSearchQuery()),
				staff.getFacilityId(),
				staff.getBranchId(),
				req.getDoctorId(),
				req.getPatientId(),
				req.getStatuses(),
				req.getPaymentStatuses(),
				req.getSlotStartsAt(),
				req.getSlotEndsAt()
		);

		PagedDbRes<ApptListItem> dbRes = apptRepo.queryAppts(specs);

		return new PagedRes<>(dbRes.getContent(), dbRes.getTotalElements(), req.getPageNumber(), req.getPageSize());
	}
}
