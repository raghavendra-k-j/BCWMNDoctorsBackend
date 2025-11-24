package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleTypePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffCodeService;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageEntity;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageRepo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * Code responsible for creating a new Facility
 * This is only for the internal purposes of setting up new facilities
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CreateFacilityService {

    private final FacilityRepo facilityRepo;
    private final BranchRepo branchRepo;
    private final RoleRepo roleRepo;
    private final RolePermissionRepo rolePermissionRepo;
    private final StaffRepo staffRepo;
    private final RoleTypePermissionRepo roleTypePermissionRepo;
    private final PasswordService passwordService;
    private final FacilityCodeService facilityCodeService;
    private final StaffCodeService staffCodeService;
    private final WebPageRepo webPageRepo;
    private final AppConfig appConfig;

    @Transactional
    public CreateFacilityRes createFacility(@Valid CreateFacilityReq req) {
        // Trim all string fields
        StringTrimmer.trimAllStringsToNull(req);

        // Check superadmin password
        if (!appConfig.getSuperAdminPassword().equals(req.getSuperAdminPassword())) {
            throw HttpException.unauthorized("Invalid super admin password");
        }

        LocalDateTime now = LocalDateTime.now();

        // Create Facility
        FacilityEntity facility = createFacilityEntity(req, now);

        // Create Main Branch
        BranchEntity branch = createMainBranch(facility, now);

        // Create Default Roles
        List<RoleEntity> roles = createDefaultRolesAndAssignPermissions(facility, branch, now);

        // Find the First Admin Role
        RoleEntity adminRole = roles.stream().filter(r -> r.getType() != null && r.getType().isAdmin()).findFirst().orElseThrow(() -> HttpException.serverError("Failed to create admin role"));

        // Create Admin Staff
        createAdminStaff(req, facility, branch, adminRole, now);

        createDefaultWebpages(facility.getFacilityId());

        CreateFacilityRes res = new CreateFacilityRes();
        res.setId(facility.getFacilityId());
        return res;
    }

    private FacilityEntity createFacilityEntity(CreateFacilityReq req, LocalDateTime now) {
        FacilityEntity facility = new FacilityEntity();

        facility.setName(req.getFacilityName());

        facility.setType("Hospital");
        facility.setAddressLine1("ADDRESS LINE 1");
        facility.setAddressLandmark("LANDMARK");
        facility.setCity("CITY NAME");
        facility.setState("STATE NAME");
        facility.setPincode("000000");
        facility.setCountry("COUNTRY NAME");
        facility.setPhone("PHONE NUMBER");
        facility.setEmail("EMAIL ADDRESS");
        facility.setWebsite("WEBSITE URL");
        facility.setTeleconsultationPhone("TELECONSULTATION PHONE NUMBER");
        facility.setIsActive(true);
        facility.setActivatedAt(now);
        facility.setCreatedAt(now);
        facility.setUpdatedAt(now);

        facility = facilityRepo.saveAndFlush(facility);
        facility.setFacilityCode(facilityCodeService.generateFacilityCode(facility.getFacilityId()));
        facility = facilityRepo.save(facility);

        log.info("Created facility entity: {} / {}", facility.getFacilityId(), facility.getFacilityCode());

        return facility;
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
        branch.setEmail("EMAIL ADDRESS");
        branch.setWebsite("WEBSITE URL");
        branch.setIsActive(true);
        branch.setActivatedAt(now);
        branch.setCreatedAt(now);
        branch.setUpdatedAt(now);

        branch = branchRepo.save(branch);
        branch.setBranchCode(facilityCodeService.generateBranchCode(branch.getBranchId()));
        branch = branchRepo.save(branch);

        log.info("Created branch entity: {} / {}", branch.getBranchId(), branch.getBranchCode());

        return branch;
    }

    private List<RoleEntity> createDefaultRolesAndAssignPermissions(FacilityEntity facility, BranchEntity branch, LocalDateTime now) {
        List<RoleEntity> roles = new ArrayList<>();

        // Create Admin Role
        RoleEntity adminRoleEntity = buildRole(facility, branch, RoleType.ADMIN);
        roles.add(adminRoleEntity);

        // Create Doctor Role
        RoleEntity doctorRoleEntity = buildRole(facility, branch, RoleType.DOCTOR);
        roles.add(doctorRoleEntity);

        // Create Front Desk Role
        RoleEntity frontDeskRoleEntity = buildRole(facility, branch, RoleType.FRONT_DESK);
        roles.add(frontDeskRoleEntity);

        // Save Roles
        var createdRoles = roleRepo.saveAllAndFlush(roles);
        log.info("Created default roles for facility {}: {}", facility.getFacilityId(), createdRoles.stream().map(RoleEntity::getType).toList());

        // Assign Permissions to Roles
        List<RolePermissionEntity> toSave = new ArrayList<>();
        for (RoleEntity role : roles) {
            // Find permissions for role type
            List<RoleTypePermissionEntity> permissionsByRoleType = roleTypePermissionRepo.findAllByRoleType(role.getType());

            // Create RolePermissionEntity for each permission
            for (RoleTypePermissionEntity rtp : permissionsByRoleType) {
                RolePermissionEntity rp = new RolePermissionEntity();
                rp.setRoleId(role.getRoleId());
                rp.setPermissionId(rtp.getPermissionId());
                toSave.add(rp);
            }
        }

        // Save Role Permissions
        rolePermissionRepo.saveAllAndFlush(toSave);

        return createdRoles;
    }


    private RoleEntity buildRole(FacilityEntity facility, BranchEntity branch, RoleType type) {
        RoleEntity role = new RoleEntity();
        role.setFacilityId(facility.getFacilityId());
        role.setBranchId(branch.getBranchId());
        role.setType(type);
        role.setName(type.name());
        role.setIsDefault(true);
        return role;
    }

    private void createAdminStaff(CreateFacilityReq req, FacilityEntity facility, BranchEntity branch, RoleEntity adminRole, LocalDateTime now) {
        StaffEntity admin = new StaffEntity();
        admin.setFacilityId(facility.getFacilityId());
        admin.setBranchId(branch.getBranchId());
        admin.setRoleId(adminRole.getRoleId());
        admin.setUsername("admin");
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setEmail(req.getAdminEmail());
        admin.setPhone("PHONE NUMBER");
        admin.setGender(Gender.OTHER);
        admin.setPasswordHash(passwordService.encode(req.getAdminPassword()));
        admin.setShowProfilePicture(false);

        admin = staffRepo.save(admin);
        staffRepo.save(admin);
    }

    private void createDefaultWebpages(Long facilityId) {
        Map<String, String> defaultPages = Map.of(
                "about-us", "About Us",
                "privacy-policy", "Privacy Policy",
                "terms-of-service", "Terms of Service",
                "refund-policy", "Refund Policy",
                "contact-us", "Contact Us"
        );
        List<WebPageEntity> webpages = new ArrayList<>();
        for (String slug : defaultPages.keySet()) {
            WebPageEntity page = new WebPageEntity();
            page.setFacilityId(facilityId);
            page.setWebpageSlug(slug);
            page.setTitle(defaultPages.get(slug));
            page.setSubtitle(null);
            page.setContent("");
            webpages.add(page);
        }
        webPageRepo.saveAllAndFlush(webpages);
        log.info("Created default webpages for facility {}: {}", facilityId, defaultPages.keySet());
    }

}