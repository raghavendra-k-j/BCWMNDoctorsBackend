package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PatientUploadedReportSearchRequest {

    private int page = 0;
    private int size = 10;

    // search (LIKE)
    private String reportType;
    private String reportName;
    private String reportDoneFacilityName;

    // filters
    private String reportDoneLocation;
    private LocalDate fromDate;
    private LocalDate toDate;

    // sorting
    private String sortBy = "reportDoneAt";
    private String sortDirection = "DESC";
}

