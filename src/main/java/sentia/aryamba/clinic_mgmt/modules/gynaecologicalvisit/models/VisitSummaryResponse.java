package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder

public class VisitSummaryResponse {

    private Integer visitId;
    private String visitType;
    private String visitCategory;
    private String consultationMode;
    private LocalDate visitDate;
    private LocalDate followUpDate;
    private String seenBy;

    private List<String> labs;
    private List<String> scans;

    private List<String> presentComplaints;

   /* private String patientId;
    private String name;
    private Integer age;
    private String  phoneNumber;
    private LocalDate dob;*/
}
