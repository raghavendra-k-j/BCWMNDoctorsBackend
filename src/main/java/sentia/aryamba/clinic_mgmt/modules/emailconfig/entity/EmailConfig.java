package sentia.aryamba.clinic_mgmt.modules.emailconfig.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = DBConstants.Email_Configuration.TABLE_NAME)
public class EmailConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.Email_Configuration.Columns.ID)
    private Integer id;

    @Column(name = DBConstants.Email_Configuration.Columns.FACILITY_ID)
    private Integer facility_Id;

    @Column(name = DBConstants.Email_Configuration.Columns.HOST)
    private String host;

    @Column(name = DBConstants.Email_Configuration.Columns.PORT)
    private Integer port;

    @Column(name = DBConstants.Email_Configuration.Columns.USERNAME)
    private String userName;

    @Column(name = DBConstants.Email_Configuration.Columns.PASSWORD)
    private String password;

    @Column(name = DBConstants.Email_Configuration.Columns.FROM_EMAIL)
    private String fromEmail;

    @Column(name = DBConstants.Email_Configuration.Columns.DISPLAY_NAME)
    private String displayName;

    @Column(name = DBConstants.Email_Configuration.Columns.ENCRYPTION_TYPE)
    private String encryptionType;

    @Column(name = DBConstants.Email_Configuration.Columns.CREATED_BY)
    private Integer createdBy;

    @Column(name = DBConstants.Email_Configuration.Columns.CREATED_DATE)
    private LocalDateTime CreatedDate;

    @Column(name = DBConstants.Email_Configuration.Columns.UPDATED_BY)
    private Integer updatedBy;

    @Column(name = DBConstants.Email_Configuration.Columns.UPDATED_DATE)
    private LocalDateTime updatedDate;



}
