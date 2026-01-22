package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffActorService {

    private final StaffRepo staffRepo;

    public StaffActor findByIdOrNull(Long staffId) {
        if (staffId == null) {
            return null;
        }
        return staffRepo.findStaffActorById(staffId).orElse(null);
    }

    public StaffActor requireById(Long staffId) {
        if (staffId == null) {
            throw HttpException.badRequest("staffId is required.");
        }
        return staffRepo
                .findStaffActorById(staffId)
                .orElseThrow(() -> HttpException.notFound("Staff not found with id: " + staffId));
    }

    public Map<Long, StaffActor> findAllByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        List<StaffActor> actors = staffRepo.findAllStaffActorByIdIn(ids);
        return actors.stream().collect(Collectors.toMap(StaffActor::getStaffId, Function.identity()));
    }




}