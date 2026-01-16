package sentia.aryamba.clinic_mgmt.modules.facility.service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility.config.FacilitySearchFields;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityAlreadyExistsException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.facility.repository.FacilityRepository;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityCRUDService;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityService;
import sentia.aryamba.clinic_mgmt.utils.PredicateBuilder;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FacilityServiceImpl implements FacilityCRUDService, FacilityService {

    @Autowired
    private FacilityRepository facilityRepository;

    @Override
    public Facility createFacility(Facility facility) {

        if (facilityRepository.existsByEmail(facility.getEmail())) {
            throw new FacilityAlreadyExistsException("email", facility.getEmail());
        }
        if (facilityRepository.existsByContactNumber(facility.getContactNumber())) {
            throw new FacilityAlreadyExistsException("contactNumber", facility.getContactNumber());
        }
        facility.setFacilityId(null); // let DB auto-generateMeetingUid
        facility.setCreatedDate(LocalDateTime.now());
        return facilityRepository.save(facility);
    }

    @Override
    public Facility updateFacility(Integer facilityId, Facility facility) {
        Facility existing = facilityRepository.findById(String.valueOf(facilityId))
                .orElseThrow(() -> new FacilityException(""+facilityId));

        existing.setFacilityName(facility.getFacilityName());
        existing.setFacilityType(facility.getFacilityType());
        existing.setFacilityLogo(facility.getFacilityLogo());
        existing.setAddressLine1(facility.getAddressLine1());
        existing.setAddressLandmark(facility.getAddressLandmark());
        existing.setCity(facility.getCity());
        existing.setState(facility.getState());
        existing.setPincode(facility.getPincode());
        existing.setCountry(facility.getCountry());
        existing.setContactNumber(facility.getContactNumber());
        existing.setWebsite(facility.getWebsite());
        existing.setEmail(facility.getEmail());
        existing.setIsActive(facility.getIsActive());
        existing.setActivatedAt(facility.getActivatedAt());
        existing.setInactivatedAt(facility.getInactivatedAt());
        existing.setInactiveReason(facility.getInactiveReason());
        existing.setUpdatedBy(facility.getUpdatedBy());
        existing.setUpdatedDate(LocalDateTime.now());

        return facilityRepository.save(existing);
    }

    @Override
    public Facility getFacilityById(Integer facilityId) {
        return facilityRepository.findById(String.valueOf(facilityId))
                .orElseThrow(() -> new FacilityNotFoundException(facilityId));
    }

    @Override
    public Facility getFacilityByName(String facilityName) {
        return facilityRepository.findByFacilityName(facilityName)
                .orElseThrow(() -> new FacilityNotFoundException(facilityName));
    }

    @Override
    public Page<Facility> getAllFacilities(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return facilityRepository.findAll(pageable);
    }


    @Override
    public boolean isEmailUnique(String email) {
        return !facilityRepository.existsByEmail(email);
    }

    @Override
    public boolean isContactNumberUnique(String contactNumber) {
        return !facilityRepository.existsByContactNumber(contactNumber);
    }

    public Page<Facility> searchFacilities(FacilitySearchRequest request) {

        // Sorting
        List<Sort.Order> sortOrders = request.getSortFields() != null && !request.getSortFields().isEmpty()
                ? request.getSortFields().entrySet().stream()
                .filter(e -> FacilitySearchFields.ALLOWED_SORT_FIELDS.contains(e.getKey()))
                .map(e -> new Sort.Order(
                        e.getValue().equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                        e.getKey()))
                .collect(Collectors.toList())
                : List.of(new Sort.Order(Sort.Direction.ASC, FacilitySearchFields.DEFAULT_SORT_FIELD));

        // Pagination
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(sortOrders));

        Specification<Facility> spec = (root, query, cb) -> {
            List<Predicate> predicates = PredicateBuilder.buildPredicates(
                    root, cb,
                    request.getFilters(),
                    request.getOperators(),
                    FacilitySearchFields.ALLOWED_SEARCH_FIELDS
            );
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return facilityRepository.findAll(spec, pageable);
    }
}

