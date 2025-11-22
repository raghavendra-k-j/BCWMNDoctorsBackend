package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertData;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
public class StaffUpsertHelper {

    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final RoleRepo roleRepo;
    private final AuditHelperService auditHelperService;
    private final StaffCodeService staffCodeService;
    private final PasswordService passwordService;
    private final AppMessageSource ms;

    //region Public API

    public HttpError validateAndPrepareUpsertData(StaffUpsertData upsertData) {
        StaffUpsertReq req = upsertData.getReq();

        // Clean input data
        req.performBasicNormalization();

        // Fetch existing entities or create new ones
        HttpError entityError = fetchOrCreateEntities(upsertData);
        if (entityError != null) return entityError;

        // Perform uniqueness validation
        HttpError uniquenessError = performUniquenessValidation(upsertData);
        if (uniquenessError != null) return uniquenessError;

        // Prepare derived only
        prepareDerivedFields(upsertData);

        return null;
    }

    private HttpError performUniquenessValidation(StaffUpsertData upsertData) {
        StaffUpsertReq req = upsertData.getReq();
        Long facilityId = upsertData.getFacilityId();
        Long branchId = upsertData.getBranchId();
        Long currentStaffId = upsertData.isEdit() ? upsertData.getStaffEntity().getStaffId() : null;

        // Username uniqueness
        if (req.getUsername() != null) {
            var byUsername = staffRepo.findFirstByFacilityIdAndBranchIdAndUsernameIgnoreCase(facilityId, branchId, req.getUsername());
            if (byUsername.isPresent() && !byUsername.get().getStaffId().equals(currentStaffId)) {
                return HttpError.conflict(ms.get(MStaffMgmt.upsert_staff_username_conflict_details));
            }
        }

        // Email uniqueness
        if (req.getEmail() != null) {
            var byEmail = staffRepo.findFirstByFacilityIdAndBranchIdAndEmailIgnoreCase(facilityId, branchId, req.getEmail());
            if (byEmail.isPresent() && !byEmail.get().getStaffId().equals(currentStaffId)) {
                return HttpError.conflict(ms.get(MStaffMgmt.upsert_staff_email_conflict_details));
            }
        }

        // Phone uniqueness
        if (req.getPhone() != null) {
            var byPhone = staffRepo.findFirstByFacilityIdAndBranchIdAndPhone(facilityId, branchId, req.getPhone());
            if (byPhone.isPresent() && !byPhone.get().getStaffId().equals(currentStaffId)) {
                return HttpError.conflict(ms.get(MStaffMgmt.upsert_staff_phone_conflict_details));
            }
        }

        return null;
    }

    @Transactional
    public void prepareEntitiesAndPersistData(StaffUpsertData upsertData) {
        boolean isDoctor = upsertData.getRoleEntity().getType().isDoctor();

        // Keep copy of old data for tracking changes
        StaffEntity oldStaff = auditHelperService.cloneIfEdit(upsertData.getStaffEntity(), upsertData.isEdit());
        DoctorEntity oldDoctor = isDoctor ? auditHelperService.cloneIfEdit(upsertData.getDoctorEntity(), upsertData.isEdit()) : null;

        // Save staff information to database
        saveStaffEntity(upsertData);

        // Save doctor information if staff is a doctor
        if (isDoctor) {
            saveDoctorEntity(upsertData);
        }

        // Record what changed for updates
        if (upsertData.isEdit()) {
            auditHelperService.auditUpdates(upsertData.getStaffEntity(), oldStaff, upsertData.getActor());
            if (isDoctor && oldDoctor != null) {
                auditHelperService.auditUpdates(upsertData.getDoctorEntity(), oldDoctor, upsertData.getActor());
            }
        }
    }

    //endregion

    //region Entity Fetching

    private HttpError fetchOrCreateEntities(StaffUpsertData upsertData) {
        StaffUpsertReq req = upsertData.getReq();
        boolean isEdit = upsertData.isEdit();

        StaffEntity staffEntity;
        RoleEntity roleEntity;
        Long resolvedRoleId = null;

        if (isEdit) {
            // Get existing staff from database
            staffEntity = staffRepo.findByFacilityIdAndBranchIdAndStaffId(
                    upsertData.getFacilityId(),
                    upsertData.getBranchId(),
                    req.getId()
            ).orElse(null);


            if (staffEntity == null) {
                return HttpError.badRequest(ms.get(MError.field_invalid_reasoned, "id", "Staff does not exist"));
            }

            resolvedRoleId = staffEntity.getRoleId();
        } else {
            // Create new staff record
            staffEntity = new StaffEntity();
            resolvedRoleId = req.getRoleId();
        }

        // Fetch role entity
        roleEntity = roleRepo.findByFacilityIdAndBranchIdAndId(
                upsertData.getFacilityId(),
                upsertData.getBranchId(),
                resolvedRoleId
        ).orElse(null);

        // Check if role exists
        if (roleEntity == null) {
            return HttpError.badRequest(ms.get(MError.field_invalid_reasoned, "roleId", "Role does not exist"));
        }

        // Store staff and role in upsert data
        upsertData.setStaffEntity(staffEntity);
        upsertData.setRoleEntity(roleEntity);

        // Get or create doctor record if role is doctor
        if (roleEntity.getType().isDoctor()) {
            DoctorEntity doctorEntity = isEdit
                    ? doctorRepo.findById(staffEntity.getStaffId()).orElse(null)
                    : new DoctorEntity();
            upsertData.setDoctorEntity(doctorEntity);
        }

        return null;
    }

    //endregion

    //region Data Preparation

    private void prepareDerivedFields(StaffUpsertData upsertData) {
        StaffUpsertReq req = upsertData.getReq();
        // Encrypt password if provided (this is derived/transformed data)
        if (req.getPassword() != null) {
            upsertData.setPasswordHash(passwordService.encode(req.getPassword()));
        }
    }

    //endregion

    //region Entity Persistence

    private void saveStaffEntity(StaffUpsertData upsertData) {
        StaffEntity staff = upsertData.getStaffEntity();
        StaffUpsertReq req = upsertData.getReq();
        CurrentStaff actor = upsertData.getActor();
        boolean isCreate = !upsertData.isEdit();

        // Set values that can't be changed later (only for new staff)
        if (isCreate) {
            staff.setFacilityId(upsertData.getFacilityId());
            staff.setBranchId(upsertData.getBranchId());
            staff.setRoleId(upsertData.getRoleEntity().getId());
            staff.setUsername(req.getUsername());
            staff.setCreatedBy(actor.getId());
        }
        staff.setUpdatedBy(actor.getId());

        // Set or update staff details (read directly from request)
        staff.setFirstName(req.getFirstName());
        staff.setLastName(req.getLastName());
        staff.setEmail(req.getEmail());
        staff.setPhone(req.getPhone());
        staff.setGender(req.getGender());
        staff.setShowProfilePicture(req.getShowProfilePicture());

        // Update password only if new password provided
        if (upsertData.getPasswordHash() != null) {
            staff.setPasswordHash(upsertData.getPasswordHash());
        }

        // Save to database
        staffRepo.save(staff);

        // Generate and save staff code (only for new staff)
        if (isCreate) {
            staff.setStaffCode(staffCodeService.generateStaffCode(staff.getStaffId()));
            staffRepo.save(staff);
        }
    }

    private void saveDoctorEntity(StaffUpsertData upsertData) {
        DoctorEntity doctor = upsertData.getDoctorEntity();
        StaffEntity staff = upsertData.getStaffEntity();
        StaffUpsertReq req = upsertData.getReq();
        CurrentStaff actor = upsertData.getActor();

        // Set values that can't be changed later (only for new doctor)
        if (!upsertData.isEdit()) {
            doctor.setStaffId(staff.getStaffId());
        }

        // Set or update doctor details (read directly from request)
        var doctorDetails = req.getDoctorDetails();
        if (doctorDetails != null) {
            doctor.setSpeciality(doctorDetails.getSpeciality());
            doctor.setQualification(doctorDetails.getQualification());
            doctor.setRegistrationNo(doctorDetails.getRegistrationNo());
            doctor.setCareerStartDate(doctorDetails.getCareerStartDate());
            Integer yearsOfExperience = doctorDetails.getCareerStartDate() != null ? DateFns.years(doctorDetails.getCareerStartDate()) : null;
            doctor.setYearsOfExperience(yearsOfExperience);
        }

        // Record who made this change
        doctor.setCreatedBy(actor.getId());
        doctor.setUpdatedBy(actor.getId());

        // Save to database
        doctorRepo.save(doctor);
    }

    //endregion
}
