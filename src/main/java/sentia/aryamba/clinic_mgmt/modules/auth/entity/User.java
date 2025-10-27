package sentia.aryamba.clinic_mgmt.modules.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.core.TableObj;

@Getter
@Setter
@Entity
@Table(name = DBConstants.UserTable)
public class User extends TableObj {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="user_name")
    String username;
    String email;
    String password;
}
