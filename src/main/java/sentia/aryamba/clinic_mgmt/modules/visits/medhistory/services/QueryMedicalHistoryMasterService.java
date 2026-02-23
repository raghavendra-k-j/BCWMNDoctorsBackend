package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterListItem;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.specs.QueryMedHistoryMasterSpecs;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class QueryMedicalHistoryMasterService {

    private final MedHistoryMasterRepo masterRepo;
    private final ObjectMapper objectMapper;

    public PagedRes<MedHistoryMasterListItem> queryMedicalHistoryMaster(
            @NotNull CurrentStaff actor,
            @Valid QueryMedHistoryReq req
    ) {
        // If request is null, initialize with default values
        if (req == null) req = new QueryMedHistoryReq();

        // Trim all string fields and Sanitize page
        StringTrimmer.trimAllStringsToNull(req);
        req.normalizePageParams();

        // Prepare specs for repo query
        QueryMedHistoryMasterSpecs specs = new QueryMedHistoryMasterSpecs();
        specs.setFacilityId(actor.getFacilityId());
        specs.setCategory(req.getCategories());
        specs.setSearchQuery(req.getSearchQuery());
        specs.setPageNumber(req.getPageNumber());
        specs.setPageSize(req.getPageSize());

        // Query
        PagedRes<MedHistoryMasterListProj> queryRes = masterRepo.queryMedHistoryMaster(specs);
        List<MedHistoryMasterListItem> items = queryRes.getContent().stream().map(this::mapToListItem).toList();

        // Build Response
        PagedRes<MedHistoryMasterListItem> pagedRes = new PagedRes<>();
        pagedRes.setContent(items);
        pagedRes.setPageNumber(queryRes.getPageNumber());
        pagedRes.setPageSize(queryRes.getPageSize());
        pagedRes.setTotalElements(queryRes.getTotalElements());
        return pagedRes;
    }

    private MedHistoryMasterListItem mapToListItem(MedHistoryMasterListProj proj) {
        MedHistoryMasterListItem item = new MedHistoryMasterListItem();
        item.setMedHistoryMasterId(proj.getMedHistoryMasterId());
        item.setFacilityId(proj.getFacilityId());
        item.setCategory(proj.getCategory());
        item.setName(proj.getName());
        item.setInputType(proj.getInputType());
        item.setOptions(parseOptions(proj.getOptionsStr()));
        item.setDisplayDefault(proj.getDisplayDefault());
        item.setDisplayOrder(proj.getDisplayOrder());
        item.setIsActive(proj.getIsActive());
        item.setCreatedAt(proj.getCreatedAt());
        return item;
    }

    /**
     * Parses JSON string to list of option strings.
     * Returns empty list on parsing failure.
     */
    private List<String> parseOptions(String optionsJson) {
        if (optionsJson == null || optionsJson.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(optionsJson,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            log.error("Failed to parse options JSON: {}", optionsJson, e);
            return Collections.emptyList();
        }
    }
}
