package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppConfig;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleTypePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleTypePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageEntity;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageRepo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service for creating a new Facility with all initial setup.
 * Creates:
 * Facility
 * Main Branch
 * Default Roles with Permissions
 * Admin Staff
 * Default Webpages
 * Code Review: COMPLETED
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
    private final WebPageRepo webPageRepo;
    private final AppConfig appConfig;

    /**
     * Creates a new facility with complete initial setup.
     * Code Review: COMPLETED
     */
    @Transactional
    public CreateFacilityRes createFacility(@NotNull @Valid CreateFacilityReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        validateSuperAdminPassword(req.getSuperAdminPassword());

        LocalDateTime now = LocalDateTime.now();

        FacilityEntity facility = createFacilityEntity(req, now);
        BranchEntity branch = createMainBranch(facility, now);
        List<RoleEntity> roles = createDefaultRoles(facility, branch);
        assignPermissionsToRoles(roles);
        RoleEntity adminRole = findAdminRole(roles);
        createAdminStaff(req, facility, branch, adminRole);
        createDefaultWebpages(facility.getFacilityId());

        log.info("Created facility {} with branch {}", facility.getFacilityId(), branch.getBranchId());

        CreateFacilityRes res = new CreateFacilityRes();
        res.setId(facility.getFacilityId());
        return res;
    }

    private void validateSuperAdminPassword(String password) {
        if (!appConfig.getSuperAdminPassword().equals(password)) {
            throw HttpException.unauthorized("Invalid super admin password");
        }
    }

    //#region Facility Entity

    private FacilityEntity createFacilityEntity(CreateFacilityReq req, LocalDateTime now) {
        FacilityEntity facility = new FacilityEntity();

        facility.setName(req.getName());
        facility.setBrandName(req.getBrandName());
        facility.setType(req.getType());

        facility.setAddressLine1(req.getAddressLine1());
        facility.setAddressLandmark(req.getAddressLandmark());
        facility.setCity(req.getCity());
        facility.setState(req.getState());
        facility.setPincode(req.getPincode());
        facility.setCountry(req.getCountry());

        facility.setContactNumber(req.getContactNumber());
        facility.setEmail(req.getEmail());
        facility.setWebsite(req.getWebsite());
        facility.setTeleconsultationPhone(req.getTeleconsultationPhone());

        facility.setAbbrevation(req.getAbbrevation());
        facility.setPrintableName(req.getPrintableName());

        facility.setIsActive(true);
        facility.setActivatedAt(now);
        facility.setCreatedAt(now);
        facility.setUpdatedAt(now);

        return facilityRepo.saveAndFlush(facility);
    }

    //#endregion

    //#region Branch Entity

    private BranchEntity createMainBranch(FacilityEntity facility, LocalDateTime now) {
        BranchEntity branch = new BranchEntity();

        branch.setFacilityId(facility.getFacilityId());
        branch.setName("Main Branch");

        branch.setAddressLine1(facility.getAddressLine1());
        branch.setAddressLandmark(facility.getAddressLandmark());
        branch.setCity(facility.getCity());
        branch.setState(facility.getState());
        branch.setPincode(facility.getPincode());
        branch.setCountry(facility.getCountry());

        branch.setContactNumber(facility.getContactNumber());
        branch.setEmail(facility.getEmail());
        branch.setWebsite(facility.getWebsite());

        branch.setIsActive(true);
        branch.setActivatedAt(now);
        branch.setCreatedAt(now);
        branch.setUpdatedAt(now);

        return branchRepo.save(branch);
    }

    //#endregion

    //#region Roles and Permissions

    private List<RoleEntity> createDefaultRoles(FacilityEntity facility, BranchEntity branch) {
        List<RoleEntity> roles = List.of(
                buildRole(facility.getFacilityId(), branch.getBranchId(), RoleType.ADMIN),
                buildRole(facility.getFacilityId(), branch.getBranchId(), RoleType.DOCTOR)
        );

        List<RoleEntity> savedRoles = roleRepo.saveAllAndFlush(roles);
        log.info("Created default roles: {}", savedRoles.stream().map(RoleEntity::getType).toList());
        return savedRoles;
    }

    private RoleEntity buildRole(Long facilityId, Long branchId, RoleType type) {
        RoleEntity role = new RoleEntity();
        role.setFacilityId(facilityId);
        role.setBranchId(branchId);
        role.setType(type);
        role.setName(type.getName());
        role.setIsDefault(true);
        return role;
    }

    private void assignPermissionsToRoles(List<RoleEntity> roles) {
        List<RolePermissionEntity> permissions = new ArrayList<>();

        for (RoleEntity role : roles) {
            List<RoleTypePermissionEntity> typePermissions = roleTypePermissionRepo.findAllByRoleType(role.getType());

            for (RoleTypePermissionEntity rtp : typePermissions) {
                RolePermissionEntity rp = new RolePermissionEntity();
                rp.setRoleId(role.getRoleId());
                rp.setPermissionId(rtp.getPermissionId());
                permissions.add(rp);
            }
        }

        rolePermissionRepo.saveAllAndFlush(permissions);
        log.info("Assigned {} permissions to roles", permissions.size());
    }

    private RoleEntity findAdminRole(List<RoleEntity> roles) {
        return roles.stream()
                .filter(r -> r.getType() != null && r.getType().isAdmin())
                .findFirst()
                .orElseThrow(() -> HttpException.serverError("Failed to find admin role"));
    }

    //#endregion

    //#region Staff Entity

    private void createAdminStaff(CreateFacilityReq req, FacilityEntity facility, BranchEntity branch, RoleEntity adminRole) {
        StaffEntity admin = new StaffEntity();

        admin.setFacilityId(facility.getFacilityId());
        admin.setBranchId(branch.getBranchId());
        admin.setRoleId(adminRole.getRoleId());
        admin.setUsername("admin");
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setEmail(req.getAdminEmail());
        admin.setPhone(req.getAdminPhone());
        admin.setGender(Gender.MALE);
        admin.setPasswordHash(passwordService.encode(req.getAdminPassword()));
        admin.setShowProfilePicture(false);

        staffRepo.save(admin);
        log.info("Created admin staff for facility {}", facility.getFacilityId());
    }

    //#endregion

    //#region Default Webpages

    private void createDefaultWebpages(Long facilityId) {
        Map<String, String> defaultPages = Map.of(
                "about-us", "About Us",
                "privacy-policy", "Privacy Policy",
                "terms-of-service", "Terms of Service",
                "refund-policy", "Refund Policy",
                "contact-us", "Contact Us"
        );

        List<WebPageEntity> webpages = new ArrayList<>();
        for (Map.Entry<String, String> entry : defaultPages.entrySet()) {
            WebPageEntity page = new WebPageEntity();
            page.setFacilityId(facilityId);
            page.setWebpageSlug(entry.getKey());
            page.setTitle(entry.getValue());
            page.setSubtitle(null);
            page.setContent("");
            webpages.add(page);
        }

        webPageRepo.saveAllAndFlush(webpages);
        log.info("Created {} default webpages for facility {}", webpages.size(), facilityId);
    }

    //#endregion
}