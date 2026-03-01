package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedDbRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryMasterNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterListItem;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterOptionItem;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.MedHistoryMasterListProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Server for
 * - Querying paginated list of med history master records with optional filters.
 * - Retrieving details of a specific med history master record, including options if applicable.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class QueryMedicalHistoryMasterService {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final MedHistoryMasterOptionRepo masterOptionRepo;
    private final UpsertMedicalHistoryMasterApi upsertMedicalHistoryMasterApi;
    private final MedHistoryDetailsApi medHistoryDetailsApi;

    /**
     * Handles the master list query by normalizing request parameters,
     * executing the repository search, and enriching results with options.
     * Code Review: COMPLETED
     */
    public PagedRes<MedHistoryMasterListItem> queryMedicalHistoryMaster(@NotNull CurrentStaff actor, @Valid QueryMedHistoryReq req) {
        req = (req == null) ? new QueryMedHistoryReq() : req;
        StringTrimmer.trimAllStringsToNull(req);

        // Only normalize page params if pagination is not ignored
        if (req.getIgnorePagination() == null || !req.getIgnorePagination()) {
            req.normalizePageParams();
        }

        PagedDbRes<MedHistoryMasterListProj> dbRes = medHistoryMasterRepo.queryMedHistoryMaster(actor.getFacilityId(), req);
        List<MedHistoryMasterListItem> items = assembleListItems(dbRes.getContent());

        PagedRes<MedHistoryMasterListItem> pagedRes = new PagedRes<>();
        pagedRes.setContent(items);

        // Set pagination metadata only if pagination is not ignored
        if (req.getIgnorePagination() == null || !req.getIgnorePagination()) {
            pagedRes.setPageNumber(req.getPageNumber());
            pagedRes.setPageSize(req.getPageSize());
            pagedRes.setTotalElements(dbRes.getTotalElements());
        } else {
            pagedRes.setTotalElements((long) items.size());
        }
        return pagedRes;
    }

    /**
     * Efficiently fetches all options for a list of master records in
     * a single query (Batch Fetch) to prevent performance degradation.
     */
    private List<MedHistoryMasterListItem> assembleListItems(List<MedHistoryMasterListProj> projs) {
        if (projs.isEmpty()) return List.of();

        List<Long> masterIds = projs.stream().map(MedHistoryMasterListProj::getMedHistoryMasterId).toList();
        Map<Long, List<MedHistoryMasterOptionEntity>> optionsMap = masterOptionRepo.findAllByMedHistoryMasterIdIn(masterIds).stream().collect(Collectors.groupingBy(MedHistoryMasterOptionEntity::getMedHistoryMasterId));

        return projs.stream().map(p -> mapToListItem(p, optionsMap.getOrDefault(p.getMedHistoryMasterId(), List.of()))).toList();
    }

    /**
     * Maps a database projection and its related options into a
     * consolidated DTO, ensuring options are sorted by display order.
     */
    private MedHistoryMasterListItem mapToListItem(MedHistoryMasterListProj proj, List<MedHistoryMasterOptionEntity> options) {
        var optionItems = options.stream().sorted(Comparator.comparing(MedHistoryMasterOptionEntity::getDisplayOrder, Comparator.nullsLast(Comparator.naturalOrder())).thenComparing(MedHistoryMasterOptionEntity::getName, Comparator.nullsLast(Comparator.naturalOrder()))).map(opt -> new MedHistoryMasterOptionItem(opt.getMedHistoryMasterOptionId(), opt.getName(), opt.getDisplayOrder(), opt.getIsActive(), opt.getCreatedAt())).toList();

        MedHistoryMasterListItem item = new MedHistoryMasterListItem();
        item.setMedHistoryMasterId(proj.getMedHistoryMasterId());
        item.setCategory(proj.getCategory());
        item.setName(proj.getName());
        item.setInputType(proj.getInputType());
        item.setOptions(optionItems);
        item.setDisplayDefault(proj.getDisplayDefault());
        item.setDisplayOrder(proj.getDisplayOrder());
        item.setNoOptionLabel(proj.getNoOptionLabel());
        item.setNoOptionPosition(proj.getNoOptionPosition());
        item.setIsActive(proj.getIsActive());
        item.setCreatedAt(proj.getCreatedAt());
        return item;
    }

    /**
     * Retrieves full details for a specific record. If the type is
     * a selection, it fetches the associated drop-down options.
     */
    public MedHistoryMasterDetails getMedicalHistoryMasterDetails(@NotNull CurrentStaff actor, @NotNull Long medHistoryMasterId) {
        try {
            return medHistoryDetailsApi.getById(actor.getFacilityId(), medHistoryMasterId);
        } catch (MedHistoryMasterNotFoundException e) {
            throw HttpException.notFound();
        }
    }
}