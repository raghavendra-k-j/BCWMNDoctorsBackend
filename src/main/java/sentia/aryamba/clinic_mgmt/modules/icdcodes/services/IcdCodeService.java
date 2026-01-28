package sentia.aryamba.clinic_mgmt.modules.icdcodes.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIcdCodes;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.IcdCode;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesReq;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.QueryIcdCodesRes;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.repos.IcdRepo;

import java.util.List;
import java.util.stream.Collectors;


/**
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class IcdCodeService {

    private final IcdRepo icdRepo;
    private final AppMessageSource ms;

    /**
     * Query ICD codes with pagination and optional filters.
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public QueryIcdCodesRes queryIcdCodes(@NotNull @Valid QueryIcdCodesReq req) {
        if (req == null) req = new QueryIcdCodesReq();

        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        Pageable pageable = PageRequest.of(req.getPageNumber(), req.getPageSize(), Sort.by("code").ascending());

        Page<IcdEntity> page = icdRepo.search(req.getSearchQuery(), req.getIcdVersion(), pageable);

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

    /**
     * Maps IcdEntity to IcdCode.
     * Code Review: COMPLETED
     */
    private IcdCode mapToListItem(IcdEntity entity) {
        return IcdCode.builder()
                .id(entity.getIcdCodeId())
                .code(entity.getCode())
                .title(entity.getTitle())
                .icdVersion(entity.getIcdVersion())
                .build();
    }

    /**
     * Get ICD code by its ID.
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public IcdCode getIcdCodeById(@NotNull Long id) {
        var optIcdEntity = icdRepo.findById(id);
        if (optIcdEntity.isEmpty()) {
            String title = ms.get(MIcdCodes.get_icd_code_by_id_not_found_title);
            String detail = ms.get(MIcdCodes.get_icd_code_by_id_not_found_detail);
            throw HttpException.fromError(title, HttpError.notFound(detail));
        }
        return mapToListItem(optIcdEntity.get());
    }

    /**
     * Get ICD code by its code string and version.
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public IcdCode getIcdCodeByCode(@NotNull String code, @NotNull String version) {
        var optIcdEntity = icdRepo.findByCodeAndIcdVersion(code, version);
        if (optIcdEntity.isEmpty()) {
            String title = ms.get(MIcdCodes.get_icd_code_by_code_not_found_title);
            String detail = ms.get(MIcdCodes.get_icd_code_by_code_not_found_detail);
            throw HttpException.fromError(title, HttpError.notFound(detail));
        }
        return mapToListItem(optIcdEntity.get());
    }
}
