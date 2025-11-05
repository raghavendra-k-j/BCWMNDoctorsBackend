package sentia.aryamba.clinic_mgmt.modules.usermgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.Permission;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.models.PermissionGroup;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionGroupQueryService {

    public List<PermissionGroup> getPermissionGroups() {
        // Patient Management Permissions
        Permission patientView = new Permission("patient_view", "View Patient", "View patient information and records", List.of());
        Permission patientCreate = new Permission("patient_create", "Create Patient", "Register new patients", List.of("patient_view"));
        Permission patientUpdate = new Permission("patient_update", "Update Patient", "Modify patient information", List.of("patient_view"));
        Permission patientDelete = new Permission("patient_delete", "Delete Patient", "Remove patient records", Arrays.asList("patient_view", "patient_update"));
        Permission patientExport = new Permission("patient_export", "Export Patient Data", "Export patient records to file", List.of("patient_view"));

        // Appointment Management Permissions
        Permission appointmentView = new Permission("appointment_view", "View Appointments", "View appointment schedule", List.of());
        Permission appointmentCreate = new Permission("appointment_create", "Create Appointment", "Schedule new appointments", Arrays.asList("appointment_view", "patient_view"));
        Permission appointmentUpdate = new Permission("appointment_update", "Update Appointment", "Modify appointment details", List.of("appointment_view"));
        Permission appointmentCancel = new Permission("appointment_cancel", "Cancel Appointment", "Cancel scheduled appointments", Arrays.asList("appointment_view", "appointment_update"));
        Permission appointmentReschedule = new Permission("appointment_reschedule", "Reschedule Appointment", "Change appointment time/date", Arrays.asList("appointment_view", "appointment_update"));

        // Doctor Management Permissions
        Permission doctorView = new Permission("doctor_view", "View Doctors", "View doctor profiles and schedules", List.of());
        Permission doctorCreate = new Permission("doctor_create", "Add Doctor", "Register new doctors", List.of("doctor_view"));
        Permission doctorUpdate = new Permission("doctor_update", "Update Doctor", "Modify doctor information", List.of("doctor_view"));
        Permission doctorDelete = new Permission("doctor_delete", "Remove Doctor", "Delete doctor records", Arrays.asList("doctor_view", "doctor_update"));
        Permission doctorSchedule = new Permission("doctor_schedule", "Manage Doctor Schedule", "Configure doctor availability", Arrays.asList("doctor_view", "doctor_update"));

        // Prescription Management Permissions
        Permission prescriptionView = new Permission("prescription_view", "View Prescriptions", "View prescription records", List.of("patient_view"));
        Permission prescriptionCreate = new Permission("prescription_create", "Create Prescription", "Issue new prescriptions", Arrays.asList("prescription_view", "patient_view", "appointment_view"));
        Permission prescriptionUpdate = new Permission("prescription_update", "Update Prescription", "Modify prescription details", List.of("prescription_view"));
        Permission prescriptionDelete = new Permission("prescription_delete", "Delete Prescription", "Remove prescription records", Arrays.asList("prescription_view", "prescription_update"));

        // Billing & Payment Permissions
        Permission billingView = new Permission("billing_view", "View Billing", "View billing information", List.of());
        Permission billingCreate = new Permission("billing_create", "Create Invoice", "Generate invoices", Arrays.asList("billing_view", "appointment_view"));
        Permission billingUpdate = new Permission("billing_update", "Update Billing", "Modify billing details", List.of("billing_view"));
        Permission paymentProcess = new Permission("payment_process", "Process Payment", "Accept and process payments", List.of("billing_view"));
        Permission paymentRefund = new Permission("payment_refund", "Process Refund", "Issue refunds", Arrays.asList("billing_view", "payment_process"));

        // Reports & Analytics Permissions
        Permission reportView = new Permission("report_view", "View Reports", "Access reports and analytics", List.of());
        Permission reportGenerate = new Permission("report_generate", "Generate Reports", "Create custom reports", List.of("report_view"));
        Permission reportExport = new Permission("report_export", "Export Reports", "Export reports to file", List.of("report_view"));
        Permission analyticsAccess = new Permission("analytics_access", "Access Analytics", "View dashboard analytics", List.of("report_view"));

        // Staff Management Permissions
        Permission staffView = new Permission("staff_view", "View Staff", "View staff members", List.of());
        Permission staffCreate = new Permission("staff_create", "Add Staff", "Register new staff", List.of("staff_view"));
        Permission staffUpdate = new Permission("staff_update", "Update Staff", "Modify staff information", List.of("staff_view"));
        Permission staffDelete = new Permission("staff_delete", "Remove Staff", "Delete staff records", Arrays.asList("staff_view", "staff_update"));

        // Role Management Permissions
        Permission roleView = new Permission("role_view", "View Roles", "View role definitions", List.of());
        Permission roleCreate = new Permission("role_create", "Create Role", "Create new roles", List.of("role_view"));
        Permission roleUpdate = new Permission("role_update", "Update Role", "Modify role permissions", List.of("role_view"));
        Permission roleDelete = new Permission("role_delete", "Delete Role", "Remove roles", Arrays.asList("role_view", "role_update"));
        Permission roleAssign = new Permission("role_assign", "Assign Role", "Assign roles to users", Arrays.asList("role_view", "staff_view"));

        // System Settings Permissions
        Permission settingsView = new Permission("settings_view", "View Settings", "View system settings", List.of());
        Permission settingsUpdate = new Permission("settings_update", "Update Settings", "Modify system configuration", List.of("settings_view"));
        Permission systemLogs = new Permission("system_logs", "Access System Logs", "View system audit logs", List.of());

        // Permission Groups
        PermissionGroup patientGroup = new PermissionGroup(
                "patient_management",
                "Patient Management",
                Arrays.asList(patientView, patientCreate, patientUpdate, patientDelete, patientExport)
        );

        PermissionGroup appointmentGroup = new PermissionGroup(
                "appointment_management",
                "Appointment Management",
                Arrays.asList(appointmentView, appointmentCreate, appointmentUpdate, appointmentCancel, appointmentReschedule)
        );

        PermissionGroup doctorGroup = new PermissionGroup(
                "doctor_management",
                "Doctor Management",
                Arrays.asList(doctorView, doctorCreate, doctorUpdate, doctorDelete, doctorSchedule)
        );

        PermissionGroup prescriptionGroup = new PermissionGroup(
                "prescription_management",
                "Prescription Management",
                Arrays.asList(prescriptionView, prescriptionCreate, prescriptionUpdate, prescriptionDelete)
        );

        PermissionGroup billingGroup = new PermissionGroup(
                "billing_payment",
                "Billing & Payment",
                Arrays.asList(billingView, billingCreate, billingUpdate, paymentProcess, paymentRefund)
        );

        PermissionGroup reportGroup = new PermissionGroup(
                "reports_analytics",
                "Reports & Analytics",
                Arrays.asList(reportView, reportGenerate, reportExport, analyticsAccess)
        );

        PermissionGroup staffGroup = new PermissionGroup(
                "staff_management",
                "Staff Management",
                Arrays.asList(staffView, staffCreate, staffUpdate, staffDelete)
        );

        PermissionGroup roleGroup = new PermissionGroup(
                "role_management",
                "Role Management",
                Arrays.asList(roleView, roleCreate, roleUpdate, roleDelete, roleAssign)
        );

        PermissionGroup systemGroup = new PermissionGroup(
                "system_settings",
                "System Settings",
                Arrays.asList(settingsView, settingsUpdate, systemLogs)
        );

        return Arrays.asList(
                patientGroup,
                appointmentGroup,
                doctorGroup,
                prescriptionGroup,
                billingGroup,
                reportGroup,
                staffGroup,
                roleGroup,
                systemGroup
        );
    }
}
