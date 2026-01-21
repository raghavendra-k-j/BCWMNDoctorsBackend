package sentia.aryamba.clinic_mgmt.modules.userpassword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPasswordRepo extends JpaRepository<UserPasswordEntity, Long> {
    Optional<UserPasswordEntity> findByStaffIdAndPasswordTypeAndIsActiveTrue(Long staffId, PasswordType passwordType);
    Optional<UserPasswordEntity> findByPatientIdAndPasswordTypeAndIsActiveTrue(String patientId, PasswordType passwordType);
}