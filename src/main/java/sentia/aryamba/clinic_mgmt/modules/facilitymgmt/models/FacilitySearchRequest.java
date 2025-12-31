package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class FacilitySearchRequest {

    private int page = 0;
    private int size = 10;

    // search (LIKE)
    private String name;
    private String type;
    private String city;

    // filters
    private Boolean status;

    // sorting
    private String sortBy = "createdBy";
    private String sortDirection = "DESC";
}
