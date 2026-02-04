package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class GynaeVisitSearchRequest {

    private int page = 0;
    private int size = 10;

    // search (LIKE)
//    private String scan;
//    private String test;

    private String search;



    // filters
    private LocalDate fromDate;
    private LocalDate toDate;
    private String consultationMode;


    // sorting
    private String sortBy = "visitHeaderId";
    private String sortDirection = "ASC";
}
