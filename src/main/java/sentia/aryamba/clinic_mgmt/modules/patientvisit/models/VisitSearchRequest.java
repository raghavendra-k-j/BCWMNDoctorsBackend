package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;



@Getter
@Setter
public class VisitSearchRequest {

    private int page = 0;
    private int size = 10;

    // search (LIKE)
    private String doctorName;


    // filters
    private LocalDate fromDate;
    private LocalDate toDate;

    // sorting
    private String sortBy = "visitHistoryId";
    private String sortDirection = "DESC";
}


