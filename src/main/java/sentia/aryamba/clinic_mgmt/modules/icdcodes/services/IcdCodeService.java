package sentia.aryamba.clinic_mgmt.modules.icdcodes.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MIcdCodes;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.entities.IcdEntity;
import sentia.aryamba.clinic_mgmt.modules.icdcodes.models.IcdCode;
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

    // Constants define the allowed values for the 'column' parameter
    public static final String COL_ICD_CODE = "icdCode";
    public static final String COL_TITLE = "title";

    // Constants define the allowed values for the 'mode' parameter
    public static final String MODE_SIMPLE = "simple";
    public static final String MODE_ADVANCED = "advanced";

    /**
     * Maps IcdEntity to IcdCode.
     * Code Review: COMPLETED
     */
    private IcdCode mapToListItem(IcdEntity entity) {
        return new IcdCode(
                entity.getIcdCodeId(),
                entity.getIcdCode(),
                entity.getTitle(),
                entity.getIcdVersion()
        );
    }

    /**
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public IcdCode getIcdCodeByIcdCodeId(@NotNull Long icdCodeId) {
        var optIcdEntity = icdRepo.findById(icdCodeId);
        if (optIcdEntity.isEmpty()) {
            String title = ms.get(MIcdCodes.get_icd_code_by_id_not_found_title);
            String detail = ms.get(MIcdCodes.get_icd_code_by_id_not_found_detail);
            throw HttpException.fromError(title, HttpError.notFound(detail));
        }
        return mapToListItem(optIcdEntity.get());
    }

    /**
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public IcdCode getIcdCodeByIcdCodeAndVersion(@NotNull String icdCode, @NotNull String icdVersion) {
        var optIcdEntity = icdRepo.findByIcdCodeAndIcdVersion(icdCode, icdVersion);
        if (optIcdEntity.isEmpty()) {
            String title = ms.get(MIcdCodes.get_icd_code_by_code_not_found_title);
            String detail = ms.get(MIcdCodes.get_icd_code_by_code_not_found_detail);
            throw HttpException.fromError(title, HttpError.notFound(detail));
        }
        return mapToListItem(optIcdEntity.get());
    }

    /**
     * Query ICD entities by search query and ICD version with optional column filter and search mode.
     * mode = "simple": uses LIKE queries (JPQL)
     * mode = "advanced": uses Full-Text Search (native queries, requires FTS indexes)
     * Code Review: COMPLETED
     */
    @Transactional(readOnly = true)
    public QueryIcdCodesRes queryBySearchQueryAndIcdVersion(
            String searchQuery,
            @NotNull String icdVersion,
            String column,
            String mode,
            int pageNumber,
            int pageSize) {

        // Normalize page params
        if (pageNumber < 0) pageNumber = 0;
        if (pageSize <= 0 || pageSize > 100) {
            String error = ms.get(MError.field_invalid_reasoned, "pageSize", "must be between 1 and 100");
            throw failSearch(HttpError.badRequest(error));
        }
        searchQuery = StringUtils.trimToNull(searchQuery);

        // Default mode is simple
        boolean useAdvanced = MODE_ADVANCED.equalsIgnoreCase(mode);

        // JPQL Pageable: Sort alphabetically by title (for simple mode / listing)
        Pageable jpqlPageable = PageRequest.of(pageNumber, pageSize, Sort.by("title").ascending());
        // Native Pageable: No sort - let the query handle relevance-based ordering
        Pageable nativePageable = PageRequest.of(pageNumber, pageSize);
        Page<IcdEntity> page;

        if (column == null || column.isBlank()) {
            // Search in both code and title
            if (useAdvanced && searchQuery != null) {
                String ftQuery = formatForFullTextSearch(searchQuery);
                page = icdRepo.searchByFullText(ftQuery, icdVersion, nativePageable);
            } else {
                page = icdRepo.queryBySearchQueryAndIcdVersion(searchQuery, icdVersion, jpqlPageable);
            }
        } else if (COL_TITLE.equalsIgnoreCase(column)) {
            // Search only in title
            if (useAdvanced && searchQuery != null) {
                String ftQuery = formatForFullTextSearch(searchQuery);
                page = icdRepo.searchByTitleFullText(ftQuery, icdVersion, nativePageable);
            } else {
                page = icdRepo.queryBySearchQueryInTitleAndIcdVersion(searchQuery, icdVersion, jpqlPageable);
            }
        } else if (COL_ICD_CODE.equalsIgnoreCase(column)) {
            // Search only in code
            if (useAdvanced && searchQuery != null) {
                String ftQuery = formatForFullTextSearch(searchQuery);
                page = icdRepo.searchByCodeFullText(ftQuery, icdVersion, nativePageable);
            } else {
                page = icdRepo.queryBySearchQueryInCodeAndIcdVersion(searchQuery, icdVersion, jpqlPageable);
            }
        } else {
            // Invalid column parameter
            String error = ms.get(MError.field_invalid_reasoned, "column", "must be one of: " + COL_ICD_CODE + ", " + COL_TITLE);
            throw failSearch(HttpError.badRequest(error));
        }

        // Map entities to models
        List<IcdCode> items = page.getContent().stream()
                .map(this::mapToListItem)
                .collect(Collectors.toList());

        return new QueryIcdCodesRes(items, page.getTotalElements(), pageNumber, pageSize);
    }


    /**
     * Code Review: COMPLETED
     * */
    private HttpException failSearch(HttpError error) {
        String title = ms.get(MIcdCodes.get_icd_code_by_code_not_found_title);
        throw HttpException.fromError(title, error);
    }

    /**
     * Formats the search query for boolean mode full-text search.
     * Appends '*' to words for prefix searching.
     * e.g., "Diabet" -> "Diabet*"
     * e.g., "Type 2" -> "Type* 2*"
     */
    private String formatForFullTextSearch(String searchQuery) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return searchQuery;
        }
        String[] tokens = searchQuery.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String token : tokens) {
            sb.append(token).append("* ");
        }
        return sb.toString().trim();
    }
}