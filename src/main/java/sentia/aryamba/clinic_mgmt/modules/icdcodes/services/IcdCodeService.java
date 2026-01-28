package sentia.aryamba.clinic_mgmt.modules.icdcodes.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.IcdCode;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesReq;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesRes;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.repos.IcdRepo;

@Service
@RequiredArgsConstructor
@Validated
public class IcdCodeService {

    private final IcdRepo icdRepo;

    @Transactional(readOnly = true)
    public QueryIcdCodesRes queryIcdCodes(@NotNull @Valid QueryIcdCodesReq req) {
        if (req == null) req = new QueryIcdCodesReq();
        
        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        Pageable pageable = PageRequest.of(req.getPageNumber(), req.getPageSize(), Sort.by("icd10Code").ascending());
        
        Page<IcdEntity> page = icdRepo.search(req.getSearchQuery(), pageable);

        List<IcdCode> items = page.getContent().stream()
                .map(this::mapToListItem)
                .collect(Collectors.toList());

        return new QueryIcdCodesRes(
                items,
                page.getTotalElements(),
                req.getPageNumber(),
                req.getPageSize()
        );
    }

    private IcdCode mapToListItem(IcdEntity entity) {
        return IcdCode.builder()
                .id(entity.getIcdCodeId())
                .icdCode(entity.getIcd10Code())
                .description(entity.getDescription())
                .build();
    }

    @Transactional(readOnly = true)
    public IcdCode getIcdCodeById(@NotNull Long id) {
        return icdRepo.findById(id)
                .map(this::mapToListItem)
                .orElseThrow(() -> sentia.aryamba.clinic_mgmt.core.exception.HttpException.fromError(
                        sentia.aryamba.clinic_mgmt.core.exception.HttpError.notFound("ICD Code Not Found", "The requested ICD code ID was not found.")
                ));
    }

    @Transactional(readOnly = true)
    public IcdCode getIcdCodeByCode(@NotNull String code) {
        return icdRepo.findByIcd10Code(code)
                .map(this::mapToListItem)
                .orElseThrow(() -> sentia.aryamba.clinic_mgmt.core.exception.HttpException.fromError(
                        sentia.aryamba.clinic_mgmt.core.exception.HttpError.notFound("ICD Code Not Found", "The requested ICD code was not found.")
                ));
    }
}
