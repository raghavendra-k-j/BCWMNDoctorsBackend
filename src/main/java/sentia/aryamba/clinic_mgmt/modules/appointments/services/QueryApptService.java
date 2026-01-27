package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptListItem;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.QueryApptsReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.specs.QueryApptsSpecs;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
@Validated
public class QueryApptService {

    private final ApptRepo apptRepo;
    private final StaffAccessService staffAccessService;

    public PagedRes<ApptListItem> queryAppts(@NotNull CurrentActor actor, QueryApptsReq req) {
        if (req == null) req = new QueryApptsReq();

        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        QueryApptsSpecs specs = new QueryApptsSpecs(
                req.getSort(),
                req.getPageNumber(),
                req.getPageSize(),
                StringUtils.trimToNull(req.getSearchQuery()),
                actor.getFacilityId(),
                null,
                req.getDoctorId(),
                req.getPatientId(),
                req.getStatuses(),
                req.getPaymentStatuses(),
                req.getIsFreeAppointment(),
                req.getSlotStartsAt(),
                req.getSlotEndsAt(),
                req.getCreatedAtFrom(),
                req.getCreatedAtTo()
        );

        PagedDbRes<ApptListItem> dbRes = apptRepo.queryAppts(specs);

        return new PagedRes<>(dbRes.getContent(), dbRes.getTotalElements(), req.getPageNumber(), req.getPageSize());
    }
}
