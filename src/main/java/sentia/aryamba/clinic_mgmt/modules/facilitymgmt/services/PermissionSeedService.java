package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionGroups;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.PermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.PermissionGroupEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleTypePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionGroupRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleTypePermissionRepo;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PermissionSeedService {

    private final PermissionGroupRepo permissionGroupRepo;
    private final PermissionRepo permissionRepo;
    private final RoleTypePermissionRepo roleTypePermissionRepo;

    @Transactional
    public void seedPermissions() {
        log.info("Starting permission seeding...");

        // Reset existing data
        roleTypePermissionRepo.deleteAll();
        permissionRepo.deleteAll();
        permissionGroupRepo.deleteAll();

        seedPermissionGroups();
        seedPermissionsData();
        seedRoleTypePermissions();

        log.info("Permission seeding completed successfully");
    }

    private void seedPermissionGroups() {
        List<PermissionGroupEntity> groups = List.of(
                new PermissionGroupEntity(PermissionGroups.PATIENT_MANAGEMENT, "Patient management", 10),
                new PermissionGroupEntity(PermissionGroups.ONLINE_APPOINTMENTS, "Online appointments", 20),
                new PermissionGroupEntity(PermissionGroups.STAFF_MANAGEMENT, "Staff management", 30),
                new PermissionGroupEntity(PermissionGroups.ROLE_MANAGEMENT, "Role management", 40),
                new PermissionGroupEntity(PermissionGroups.FACILITY_SETTINGS, "Facility settings", 50),
                new PermissionGroupEntity(PermissionGroups.EMAIL_SETTINGS, "Email settings & templates", 60),
                new PermissionGroupEntity(PermissionGroups.SMS_SETTINGS, "SMS settings & templates", 70),
                new PermissionGroupEntity(PermissionGroups.WHATSAPP_SETTINGS, "WhatsApp settings & templates", 80)
        );
        permissionGroupRepo.saveAll(groups);
        log.info("Seeded {} permission groups", groups.size());
    }

    private void seedPermissionsData() {
        List<PermissionEntity> permissions = Arrays.asList(
                // Patient management
                new PermissionEntity(Permissions.PATIENT_VIEW, "View patients", "View patient profiles and details.", 1, PermissionGroups.PATIENT_MANAGEMENT, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.PATIENT_CREATE, "Create patients", "Register new patients.", 2, PermissionGroups.PATIENT_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.PATIENT_VIEW))),
                new PermissionEntity(Permissions.PATIENT_EDIT, "Edit patients", "Edit patient information.", 3, PermissionGroups.PATIENT_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.PATIENT_VIEW))),
                new PermissionEntity(Permissions.PATIENT_DEACTIVATE, "Deactivate patients", "Deactivate patient records when required.", 4, PermissionGroups.PATIENT_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.PATIENT_VIEW))),

                // Online appointments
                new PermissionEntity(Permissions.ONLINE_APPOINTMENTS_VIEW, "View appointments", "View online appointments.", 1, PermissionGroups.ONLINE_APPOINTMENTS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.ONLINE_APPOINTMENTS_CREATE, "Create appointments", "Create online appointments.", 2, PermissionGroups.ONLINE_APPOINTMENTS, new LinkedHashSet<>(Set.of(Permissions.ONLINE_APPOINTMENTS_VIEW))),
                new PermissionEntity(Permissions.ONLINE_APPOINTMENTS_EDIT, "Edit appointments", "Edit online appointments.", 3, PermissionGroups.ONLINE_APPOINTMENTS, new LinkedHashSet<>(Set.of(Permissions.ONLINE_APPOINTMENTS_VIEW))),
                new PermissionEntity(Permissions.ONLINE_APPOINTMENTS_RESCHEDULE, "Reschedule appointments", "Reschedule online appointments.", 4, PermissionGroups.ONLINE_APPOINTMENTS, new LinkedHashSet<>(Set.of(Permissions.ONLINE_APPOINTMENTS_VIEW))),
                new PermissionEntity(Permissions.ONLINE_APPOINTMENTS_CANCEL, "Cancel appointments", "Cancel online appointments.", 5, PermissionGroups.ONLINE_APPOINTMENTS, new LinkedHashSet<>(Set.of(Permissions.ONLINE_APPOINTMENTS_VIEW))),

                // Staff management
                new PermissionEntity(Permissions.STAFF_VIEW, "View staff", "View staff profiles.", 1, PermissionGroups.STAFF_MANAGEMENT, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.STAFF_CREATE, "Create staff", "Create staff profiles.", 2, PermissionGroups.STAFF_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.STAFF_VIEW))),
                new PermissionEntity(Permissions.STAFF_EDIT, "Edit staff", "Edit staff profiles.", 3, PermissionGroups.STAFF_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.STAFF_VIEW))),
                new PermissionEntity(Permissions.STAFF_DEACTIVATE, "Deactivate staff", "Deactivate staff profiles.", 4, PermissionGroups.STAFF_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.STAFF_VIEW))),

                // Role management
                new PermissionEntity(Permissions.ROLE_VIEW, "View roles", "View roles and their permissions.", 1, PermissionGroups.ROLE_MANAGEMENT, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.ROLE_CREATE, "Create roles", "Create roles.", 2, PermissionGroups.ROLE_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.ROLE_VIEW))),
                new PermissionEntity(Permissions.ROLE_EDIT, "Edit roles", "Edit existing roles.", 3, PermissionGroups.ROLE_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.ROLE_VIEW))),
                new PermissionEntity(Permissions.ROLE_DEACTIVATE, "Deactivate roles", "Deactivate roles.", 4, PermissionGroups.ROLE_MANAGEMENT, new LinkedHashSet<>(Set.of(Permissions.ROLE_VIEW))),

                // Facility settings
                new PermissionEntity(Permissions.FACILITY_SETTINGS_VIEW, "View facility details", "View facility profile and core details.", 1, PermissionGroups.FACILITY_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.FACILITY_SETTINGS_EDIT, "Edit facility settings", "Edit facility profile and settings.", 2, PermissionGroups.FACILITY_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.FACILITY_SETTINGS_VIEW))),

                // Email settings & templates
                new PermissionEntity(Permissions.EMAIL_CONFIG_VIEW, "View email configuration", "View email configuration settings.", 1, PermissionGroups.EMAIL_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.EMAIL_CONFIG_EDIT, "Edit email configuration", "Edit email configuration settings.", 2, PermissionGroups.EMAIL_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.EMAIL_CONFIG_VIEW))),
                new PermissionEntity(Permissions.EMAIL_TEMPLATE_VIEW, "View email templates", "View email templates.", 3, PermissionGroups.EMAIL_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.EMAIL_TEMPLATE_CREATE, "Create email templates", "Create new email templates.", 4, PermissionGroups.EMAIL_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.EMAIL_TEMPLATE_VIEW))),
                new PermissionEntity(Permissions.EMAIL_TEMPLATE_EDIT, "Edit email templates", "Edit existing email templates.", 5, PermissionGroups.EMAIL_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.EMAIL_TEMPLATE_VIEW))),

                // SMS settings & templates
                new PermissionEntity(Permissions.SMS_CONFIG_VIEW, "View SMS configuration", "View SMS configuration settings.", 1, PermissionGroups.SMS_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.SMS_CONFIG_EDIT, "Edit SMS configuration", "Edit SMS configuration settings.", 2, PermissionGroups.SMS_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.SMS_CONFIG_VIEW))),
                new PermissionEntity(Permissions.SMS_TEMPLATE_VIEW, "View SMS templates", "View SMS templates.", 3, PermissionGroups.SMS_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.SMS_TEMPLATE_CREATE, "Create SMS templates", "Create new SMS templates.", 4, PermissionGroups.SMS_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.SMS_TEMPLATE_VIEW))),
                new PermissionEntity(Permissions.SMS_TEMPLATE_EDIT, "Edit SMS templates", "Edit existing SMS templates.", 5, PermissionGroups.SMS_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.SMS_TEMPLATE_VIEW))),

                // WhatsApp settings & templates
                new PermissionEntity(Permissions.WHATSAPP_CONFIG_VIEW, "View WhatsApp configuration", "View WhatsApp configuration settings.", 1, PermissionGroups.WHATSAPP_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.WHATSAPP_CONFIG_EDIT, "Edit WhatsApp configuration", "Edit WhatsApp configuration settings.", 2, PermissionGroups.WHATSAPP_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.WHATSAPP_CONFIG_VIEW))),
                new PermissionEntity(Permissions.WHATSAPP_TEMPLATE_VIEW, "View WhatsApp templates", "View WhatsApp templates.", 3, PermissionGroups.WHATSAPP_SETTINGS, new LinkedHashSet<>()),
                new PermissionEntity(Permissions.WHATSAPP_TEMPLATE_CREATE, "Create WhatsApp templates", "Create new WhatsApp templates.", 4, PermissionGroups.WHATSAPP_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.WHATSAPP_TEMPLATE_VIEW))),
                new PermissionEntity(Permissions.WHATSAPP_TEMPLATE_EDIT, "Edit WhatsApp templates", "Edit existing WhatsApp templates.", 5, PermissionGroups.WHATSAPP_SETTINGS, new LinkedHashSet<>(Set.of(Permissions.WHATSAPP_TEMPLATE_VIEW)))
        );
        permissionRepo.saveAll(permissions);
        log.info("Seeded {} permissions", permissions.size());
    }

    private void seedRoleTypePermissions() {
        List<PermissionEntity> allPerms = permissionRepo.findAll();

        // Admin: all permissions
        List<RoleTypePermissionEntity> adminPerms = allPerms.stream()
                .map(p -> new RoleTypePermissionEntity(null, RoleType.ADMIN, p.getPermissionId()))
                .collect(Collectors.toList());
        roleTypePermissionRepo.saveAll(adminPerms);

        // Front desk: all permissions
        List<RoleTypePermissionEntity> frontDeskPerms = allPerms.stream()
                .map(p -> new RoleTypePermissionEntity(null, RoleType.FRONT_DESK, p.getPermissionId()))
                .collect(Collectors.toList());
        roleTypePermissionRepo.saveAll(frontDeskPerms);

        // Doctor: specific permissions
        List<String> doctorPermIds = List.of(
                Permissions.PATIENT_VIEW, Permissions.PATIENT_CREATE, Permissions.PATIENT_EDIT, Permissions.PATIENT_DEACTIVATE,
                Permissions.ONLINE_APPOINTMENTS_VIEW, Permissions.ONLINE_APPOINTMENTS_CREATE, Permissions.ONLINE_APPOINTMENTS_EDIT,
                Permissions.ONLINE_APPOINTMENTS_RESCHEDULE, Permissions.ONLINE_APPOINTMENTS_CANCEL
        );
        List<RoleTypePermissionEntity> doctorPerms = doctorPermIds.stream()
                .map(id -> new RoleTypePermissionEntity(null, RoleType.DOCTOR, id))
                .collect(Collectors.toList());
        roleTypePermissionRepo.saveAll(doctorPerms);

        log.info("Seeded role type permissions for admin, front_desk, and doctor");
    }
}
