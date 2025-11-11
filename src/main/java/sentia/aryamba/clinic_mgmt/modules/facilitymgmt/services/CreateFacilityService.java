package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffCodeService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CreateFacilityService {

    private final FacilityRepo facilityRepo;
    private final BranchRepo branchRepo;
    private final RoleRepo roleRepo;
    private final StaffRepo staffRepo;

    private final PasswordService passwordService;
    private final UIDService uidService;

    private final FacilityCodeService facilityCodeService;
    private final StaffCodeService staffCodeService;

    @Transactional
    public CreateFacilityRes createFacility(CreateFacilityReq req) {
        String validationError = validateAndSanitize(req);
        if (validationError != null) {
            throw HttpException.badRequest(validationError);
        }

        LocalDateTime now = LocalDateTime.now();

        FacilityEntity facility = createFacilityEntity(req, now);
        BranchEntity branch = createMainBranch(facility, now);
        List<RoleEntity> roles = createDefaultRoles(facility, branch, now);
        RoleEntity adminRole = findAdminRoleOrThrow(roles);
        StaffEntity admin = createAdminUser(req, facility, branch, adminRole, now);

        log.info("Created facility [{} / {}], branch [{} / {}], admin user [{} / {}|{}]",
                facility.getFacilityId(), facility.getFacilityCode(),
                branch.getBranchId(), branch.getBranchCode(),
                admin.getId(), admin.getCode(), admin.getUsername());

        CreateFacilityRes res = new CreateFacilityRes();
        res.setId(facility.getFacilityId());
        return res;
    }

    private String validateAndSanitize(CreateFacilityReq req) {
        if (req == null) {
            return "Request body is required";
        }

        req.setName(StringUtils.trimToNull(req.getName()));
        req.setAdminEmail(StringUtils.trimToNull(req.getAdminEmail()));
        req.setAdminPassword(StringUtils.trimToNull(req.getAdminPassword()));

        if (req.getName() == null) {
            return "Facility name is required";
        }
        if (req.getAdminEmail() == null) {
            return "Admin email is required";
        }
        if (req.getAdminPassword() == null) {
            return "Admin password is required";
        }

        return null;
    }

    private FacilityEntity createFacilityEntity(CreateFacilityReq req, LocalDateTime now) {
        FacilityEntity facility = new FacilityEntity();
        facility.setName(req.getName());
        facility.setType("Hospital");
        facility.setAddressLine1("ADDRESS LINE 1");
        facility.setAddressLandmark("LANDMARK");
        facility.setCity("CITY NAME");
        facility.setState("STATE NAME");
        facility.setPincode("000000");
        facility.setCountry("COUNTRY NAME");
        facility.setContactNumber("PHONE NUMBER");
        facility.setWebsite("WEBSITE URL");
        facility.setEmail("EMAIL ADDRESS");
        facility.setIsActive(true);
        facility.setActivatedAt(now);
        facility.setCreatedAt(now);
        facility.setUpdatedAt(now);

        facility = facilityRepo.save(facility);

        facility.setFacilityCode(facilityCodeService.generateFacilityCode(facility.getFacilityId()));
        return facilityRepo.save(facility);
    }

    private BranchEntity createMainBranch(FacilityEntity facility, LocalDateTime now) {
        BranchEntity branch = new BranchEntity();
        branch.setFacilityId(facility.getFacilityId());
        branch.setName("Main Branch");
        branch.setType("MAIN");
        branch.setAddressLine1("ADDRESS LINE 1");
        branch.setAddressLandmark("LANDMARK");
        branch.setCity("CITY NAME");
        branch.setState("STATE NAME");
        branch.setPincode("000000");
        branch.setCountry("COUNTRY NAME");
        branch.setPhone("PHONE NUMBER");
        branch.setWebsite("WEBSITE URL");
        branch.setEmail("EMAIL ADDRESS");
        branch.setIsActive(true);
        branch.setActivatedAt(now);
        branch.setCreatedAt(now);
        branch.setUpdatedAt(now);

        branch = branchRepo.save(branch);

        branch.setBranchCode(facilityCodeService.generateBranchCode(branch.getBranchId()));
        return branchRepo.save(branch);
    }

    private List<RoleEntity> createDefaultRoles(FacilityEntity facility, BranchEntity branch, LocalDateTime now) {
        List<RoleEntity> roles = new ArrayList<>();

        RoleEntity admin = new RoleEntity();
        admin.setFacilityId(facility.getFacilityId());
        admin.setBranchId(branch.getBranchId());
        admin.setType(RoleType.ADMIN);
        admin.setName("Admin");
        admin.setDescription("Administrator role");
        admin.setIsDefault(true);
        admin.setIsActive(true);
        admin.setActivatedAt(now);
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);
        roles.add(admin);

        RoleEntity doctor = new RoleEntity();
        doctor.setFacilityId(facility.getFacilityId());
        doctor.setBranchId(branch.getBranchId());
        doctor.setType(RoleType.DOCTOR);
        doctor.setName("Doctor");
        doctor.setDescription("Doctor role");
        doctor.setIsDefault(false);
        doctor.setIsActive(true);
        doctor.setActivatedAt(now);
        doctor.setCreatedAt(now);
        doctor.setUpdatedAt(now);
        roles.add(doctor);

        RoleEntity frontDesk = new RoleEntity();
        frontDesk.setFacilityId(facility.getFacilityId());
        frontDesk.setBranchId(branch.getBranchId());
        frontDesk.setType(RoleType.FRONT_DESK);
        frontDesk.setName("Front Desk");
        frontDesk.setDescription("Front desk role");
        frontDesk.setIsDefault(false);
        frontDesk.setIsActive(true);
        frontDesk.setActivatedAt(now);
        frontDesk.setCreatedAt(now);
        frontDesk.setUpdatedAt(now);
        roles.add(frontDesk);

        return roleRepo.saveAll(roles);
    }

    private RoleEntity findAdminRoleOrThrow(List<RoleEntity> roles) {
        return roles.stream()
                .filter(r -> r.getType() != null && r.getType().isAdmin())
                .findFirst()
                .orElseThrow(() -> HttpException.serverError("Failed to create admin role"));
    }

    private StaffEntity createAdminUser(CreateFacilityReq req,
                                        FacilityEntity facility,
                                        BranchEntity branch,
                                        RoleEntity adminRole,
                                        LocalDateTime now) {
        String username = deriveUsername(req.getAdminEmail());

        StaffEntity admin = new StaffEntity();
        admin.setFacilityId(facility.getFacilityId());
        admin.setBranchId(branch.getBranchId());
        admin.setRoleId(adminRole.getId());
        admin.setUid(uidService.generateUID());
        admin.setUsername(username);
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setEmail(req.getAdminEmail());
        admin.setPhone("PHONE NUMBER");
        admin.setGender(Gender.OTHER);
        admin.setPasswordHash(passwordService.encode(req.getAdminPassword()));
        admin.setShowProfilePicture(false);
        admin.setUserTacAccept(true);
        admin.setIsActive(true);
        admin.setActivatedAt(now);
        admin.setCreatedAt(now);
        admin.setUpdatedAt(now);

        admin = staffRepo.save(admin);

        admin.setCode(staffCodeService.generateStaffCode(admin.getId()));
        return staffRepo.save(admin);
    }

    private String deriveUsername(String adminEmail) {
        if (adminEmail == null || adminEmail.isBlank()) {
            return "admin";
        }
        int at = adminEmail.indexOf('@');
        String local = (at > 0) ? adminEmail.substring(0, at) : adminEmail;
        local = local.trim();
        return local.isEmpty() ? "admin" : local.toLowerCase();
    }
}
