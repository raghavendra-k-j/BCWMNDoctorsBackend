package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientProfile;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@RestController
@RequestMapping("/v1/patient-profile")
@RequiredArgsConstructor
public class PatientProfileController {

    private final PatientRepo patientRepo;
    private final StaffActorService actorService;

    /*
    *  private String patientId;
    private String name;
    private LocalDate dob;
    private StaffActor creator;
    * */

    @GetMapping("/{patientId}")
    public PatientProfile getMyProfile(@PathVariable("patientId") String patientId) {
        var patientEntity = patientRepo.findById(patientId).orElseThrow();
        PatientProfile profile = new PatientProfile();
        profile.setPatientId(patientEntity.getPatientId());
        profile.setName(patientEntity.getName());
        profile.setDob(patientEntity.getDob());

        StaffActor staffActor = new StaffActor();
        staffActor.setStaffId(1L);
        staffActor.setFirstName("System");
        staffActor.setLastName("");
        staffActor.setEmail("system@example.com");
        profile.setCreator(staffActor);
        return profile;
    }


}
