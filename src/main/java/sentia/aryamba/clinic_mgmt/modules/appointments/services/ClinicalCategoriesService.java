package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ClinicalCategoryEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ClinicalCategory;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ClinicalCategoryRepo;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicalCategoriesService {

    private final ClinicalCategoryRepo clinicalCategoryRepo;

    public List<ClinicalCategory> getClinicalCategories() {
        List<ClinicalCategoryEntity> entities = clinicalCategoryRepo.findAll();
        return entities.stream()
                .map(this::toModel)
                .toList();
    }

    private ClinicalCategory toModel(ClinicalCategoryEntity entity) {
        return ClinicalCategory.builder()
                .clinicalCategoryId(entity.getClinicalCategoryId())
                .type(entity.getType())
                .name(entity.getName())
                .build();
    }
}
