package sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

import java.util.List;
import java.util.Map;

public interface FacilityCRUDService {
    Facility createFacility(Facility facility);
    Facility updateFacility(Integer facilityId, Facility facility);
    Facility getFacilityById(Integer facilityId);
    Facility getFacilityByName(String facilityName);
    //List<Facility> getAllFacilities();
    Page<Facility> getAllFacilities(int page, int size);
    boolean isEmailUnique(String email);
    boolean isContactNumberUnique(String contactNumber);

   // Facility searchFacility(Map<String, String> params);
}
