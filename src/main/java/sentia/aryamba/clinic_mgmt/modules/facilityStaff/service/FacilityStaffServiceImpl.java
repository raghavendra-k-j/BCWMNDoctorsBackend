package sentia.aryamba.clinic_mgmt.modules.facilityStaff.service;

import jakarta.annotation.Nullable;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.PasswordConfig;
import sentia.aryamba.clinic_mgmt.exceptions.custom_exceptions.AppValidationException;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility.service.FacilityServiceImpl;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.mapper.DoctorMapper;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.DoctorDetailsRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.FacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.GetFacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.PutFacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.responses.FacilityStaffResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.DoctorDetails;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.FacilityStaff;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.repository.DoctorDetailsRepo;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.repository.FacilityStaffRepo;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FacilityStaffServiceImpl implements FacilityStaffCRUDService {

    final private FacilityStaffRepo facilityStaffRepo;
    final private DoctorDetailsRepo doctorDetailsRepo;
    final private FacilityServiceImpl facilityService;
    final private PasswordConfig passwordConfig;
    final private DoctorMapper doctorMapper;

    public FacilityStaffServiceImpl(FacilityStaffRepo facilityStaffRepo, DoctorDetailsRepo doctorDetailsRepo, FacilityServiceImpl facilityService, PasswordConfig passwordConfig,
                                    DoctorMapper doctorMapper) {
        this.facilityStaffRepo = facilityStaffRepo;
        this.doctorDetailsRepo = doctorDetailsRepo;
        this.facilityService = facilityService;
        this.passwordConfig = passwordConfig;
        this.doctorMapper = doctorMapper;
    }

    @Override
    public FacilityStaffResponseDTO create(FacilityStaffRequestDTO requestDTO) {
        String encryptedPassword = passwordConfig.passwordEncoder().encode(requestDTO.getPassword());
        requestDTO.setPassword(encryptedPassword);
        Facility facility = facilityService.getFacilityById(requestDTO.getFacilityId());
        final FacilityStaff entity = requestDTO.toFacilityStaffEntity(requestDTO);
        entity.setFacilityId(facility);
        final FacilityStaff savedStaff = facilityStaffRepo.save(entity);
        FacilityStaffResponseDTO response = new FacilityStaffResponseDTO(savedStaff);
        if (savedStaff.getUserRole()==2) { // Todo 2 is hardcoded for the Doctor
            DoctorDetailsRequestDTO doctorDetailsRequest = requestDTO.getDoctorDetails();
            if (doctorDetailsRequest==null) throw new AppValidationException("Doctor details No found");
            DoctorDetails doctorDetailsEntity = doctorMapper.toEntity(doctorDetailsRequest,savedStaff);
            doctorDetailsEntity.setFacilityStaff(savedStaff);
            DoctorDetails savedDoctor = doctorDetailsRepo.save(doctorDetailsEntity);
            response.setDoctorDetails(doctorMapper.toDTO(savedDoctor));

        }
        return response;
    }

    @Override
    public List<FacilityStaffResponseDTO> getFacilityStaffs(@Nullable GetFacilityStaffRequestDTO request) {
        List<FacilityStaffResponseDTO> response;
        List<FacilityStaff> staffFromDB;
        if (request!=null && request.getFacilityId()!=null) {
            staffFromDB = facilityStaffRepo.findByFacilityId_FacilityId(request.getFacilityId());
        } else {
            staffFromDB = facilityStaffRepo.findAll();
        }

        response = staffFromDB.stream().map(facilityStaff -> {
            FacilityStaffResponseDTO dto = new FacilityStaffResponseDTO(facilityStaff);
            if (dto.getUserRole()==2) {
                DoctorDetails doctorDetails = doctorDetailsRepo.findByDoctorId(dto.getUserId());
                dto.setDoctorDetails(doctorMapper.toDTO(doctorDetails));
            }
            return dto;
        }).collect(Collectors.toList());
        return response;
    }

    @Override
    public FacilityStaffResponseDTO updateFacilityStaff(PutFacilityStaffRequestDTO request) {
        String userId = request.getUserId();
        FacilityStaff staff = facilityStaffRepo.findByUserId(userId).orElseThrow(() -> new AppValidationException("Facility staff not found with userId: " + userId));

        if (request.getFirstName()!=null) staff.setFirstName(request.getFirstName());
        if (request.getLastName()!=null) staff.setLastName(request.getLastName());
        if (request.getUserName()!=null) staff.setLastName(request.getUserName());
        if (request.getPhone()!=null) staff.setPhone(request.getPhone());
        if (request.getGender()!=null) staff.setGender(request.getGender());
        if (request.getDisplayProfilePic()!=null) staff.setDisplayProfilePic(request.getDisplayProfilePic());
        if (request.getProfilePicUrl()!=null) staff.setProfilePicUrl(request.getProfilePicUrl());

        FacilityStaff updatedStaff = facilityStaffRepo.save(staff);
        FacilityStaffResponseDTO response = new FacilityStaffResponseDTO(updatedStaff);

        if (staff.getUserRole()==2) { // Todo Doctor role is hardcoded
            DoctorDetails doctorDetailsFromDB = doctorDetailsRepo.findByDoctorId(staff.getUserId());
            if (doctorDetailsFromDB==null) throw new AppValidationException("Doctor Details are not found in Database");
            if (request.getDoctorDetails()!=null) {
                DoctorDetails doctorDetailsRequest = doctorMapper.toEntity(request.getDoctorDetails(),updatedStaff);
                if (doctorDetailsRequest.getDoctorSpeciality()!=null) doctorDetailsFromDB.setDoctorSpeciality(doctorDetailsRequest.getDoctorSpeciality());
                if (doctorDetailsRequest.getDoctorQualification()!=null) doctorDetailsFromDB.setDoctorQualification(doctorDetailsRequest.getDoctorQualification());
                if (doctorDetailsRequest.getDoctorRegistrationNo()!=null) doctorDetailsFromDB.setDoctorRegistrationNo(doctorDetailsRequest.getDoctorRegistrationNo());
                if (doctorDetailsRequest.getCareerStartedDate()!=null) doctorDetailsFromDB.setCareerStartedDate(doctorDetailsRequest.getCareerStartedDate());

                DoctorDetails updatedDoctorDetails = doctorDetailsRepo.save(doctorDetailsFromDB);
                response.setDoctorDetails(doctorMapper.toDTO(updatedDoctorDetails));
            } else {
                response.setDoctorDetails(doctorMapper.toDTO(doctorDetailsFromDB));
            }
        }

        return response;
    }
}
