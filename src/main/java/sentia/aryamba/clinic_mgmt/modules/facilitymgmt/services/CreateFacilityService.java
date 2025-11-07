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

        // 0) Perform Basic Validation
        String validationRes = validateAndSanitize(req);
        if(validationRes != null) {
            throw HttpException.badRequest(validationRes);
        }

        LocalDateTime now = LocalDateTime.now();

        // 1) Create Facility
        FacilityEntity facility = FacilityEntity.builder()
                .name(req.getName())
                .type("Hospital")
                .addressLine1("123 MG Road")
                .addressLandmark("Near Metro")
                .city("Bengaluru")
                .state("Karnataka")
                .pincode("560001")
                .country("India")
                .contactNumber("+91-9876543210")
                .website("https://example.com")
                .email("contact@example.com")
                .isActive(true)
                .activatedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        facility = facilityRepo.save(facility);

        // Update Facility Code
        facility.setCode(facilityCodeService.generateFacilityCode(facility.getId()));
        facility = facilityRepo.save(facility);


        // Create Default Branch
        BranchEntity branch = BranchEntity.builder()
                .facilityId(facility.getId())
                .name("Main Branch")
                .type("head_office")
                .addressLine1("123 MG Road")
                .addressLandmark("Near Metro")
                .city("Bengaluru")
                .state("Karnataka")
                .pincode("560001")
                .country("India")
                .contactNumber("+91-9876543210")
                .website("https://example.com/branch")
                .email("branch@example.com")
                .isActive(true)
                .activatedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        branch = branchRepo.save(branch);

        // Update Branch Code
        branch.setCode(facilityCodeService.generateBranchCode(branch.getId()));
        branch = branchRepo.save(branch);

        // Create Default Roles
        List<RoleEntity> roles = roleRepo.saveAll(List.of(
                RoleEntity.builder()
                        .facilityId(facility.getId())
                        .branchId(branch.getId())
                        .type(RoleType.ADMIN)
                        .name("Admin")
                        .description("Administrator role")
                        .isDefault(true)
                        .isActive(true)
                        .activatedAt(now)
                        .createdAt(now)
                        .updatedAt(now)
                        .build(),
                RoleEntity.builder()
                        .facilityId(facility.getId())
                        .branchId(branch.getId())
                        .type(RoleType.DOCTOR)
                        .name("Doctor")
                        .description("Doctor role")
                        .isDefault(false)
                        .isActive(true)
                        .activatedAt(now)
                        .createdAt(now)
                        .updatedAt(now)
                        .build(),
                RoleEntity.builder()
                        .facilityId(facility.getId())
                        .branchId(branch.getId())
                        .type(RoleType.FRONT_DESK)
                        .name("Front Desk")
                        .description("Front desk role")
                        .isDefault(false)
                        .isActive(true)
                        .activatedAt(now)
                        .createdAt(now)
                        .updatedAt(now)
                        .build()
        ));

        // Find First Admin Role
        RoleEntity adminRole = roles.stream()
                .filter(r -> r.getType().isAdmin())
                .findFirst()
                .orElseThrow();

        // Create Admin User
        String username = deriveUsername(req.getAdminEmail());
        StaffEntity admin = StaffEntity.builder()
                .facilityId(facility.getId())
                .branchId(branch.getId())
                .roleId(adminRole.getId())
                .uid(uidService.generateUID())
                .username(username)
                .firstName("System")
                .lastName("Administrator")
                .email(req.getAdminEmail())
                .phone("+91-9000000000")
                .gender(Gender.OTHER)
                .passwordHash(passwordService.encode(req.getAdminPassword()))
                .showProfilePicture(false)
                .userTacAccept(true)
                .isActive(true)
                .activatedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        admin = staffRepo.save(admin);

        // Update Staff Code
        admin.setCode(staffCodeService.generateStaffCode(admin.getId()));
        admin = staffRepo.save(admin);

        log.info("Created facility [{} / {}], branch [{} / {}], admin user [{} / {}|{}]",
                facility.getId(), facility.getCode(),
                branch.getId(), branch.getCode(),
                admin.getId(), admin.getCode(), admin.getUsername());

        CreateFacilityRes res = new CreateFacilityRes();
        res.setId(facility.getId());
        return res;
    }

    private String validateAndSanitize(CreateFacilityReq req) {
        req.setName(StringUtils.trimToNull(req.getName()));
        req.setAdminEmail(StringUtils.trimToNull(req.getAdminEmail()));
        req.setAdminPassword(StringUtils.trimToNull(req.getAdminPassword()));

        if(req.getName() == null) {
            return "Facility name is required";
        }
        if(req.getAdminEmail() == null) {
            return "Admin email is required";
        }
        if(req.getAdminPassword() == null) {
            return "Admin password is required";
        }

        return null;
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
