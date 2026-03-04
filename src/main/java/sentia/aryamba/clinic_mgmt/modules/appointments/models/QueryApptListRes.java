package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;

@NoArgsConstructor
@Getter
@Setter
public class QueryApptListRes extends PagedRes<ApptListItem> {

    private ApptDerivedStatusCount statusCounts;

    public QueryApptListRes(
            List<ApptListItem> content,
            Long totalElements,
            Integer pageNumber,
            Integer pageSize,
            ApptDerivedStatusCount statusCounts
    ) {
        super(content, totalElements, pageNumber, pageSize);
        this.statusCounts = statusCounts;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class ApptDerivedStatusCount {
        private Long paymentPending;
        private Long reservationExpired;
        private Long confirmed;
        private Long cancelled;
        private Long completed;
        private Long expired;
    }
}
