package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptType;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ClinicalCategory;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptTypesService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ClinicalCategoriesService;

import java.util.List;


@RestController
@RequestMapping("/master-data")
@RequiredArgsConstructor
@Tag(name = "Master Data")
public class MasterDataService {

    private final ClinicalCategoriesService clinicalCategoriesService;
    private final ApptTypesService apptTypesService;


    @GetMapping("/clinical-categories")
    public ResponseEntity<List<ClinicalCategory>> getClinicalCategories() {
        List<ClinicalCategory> categories = clinicalCategoriesService.getClinicalCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/appointment-types")
    public ResponseEntity<List<ApptType>> getAppointmentTypes() {
        List<ApptType> types = apptTypesService.getApptTypes();
        return ResponseEntity.ok(types);
    }

}
