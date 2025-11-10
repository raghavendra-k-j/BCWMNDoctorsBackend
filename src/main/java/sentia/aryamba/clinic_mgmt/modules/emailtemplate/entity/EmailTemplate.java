package sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = DBConstants.Email_Template.TABLE_NAME)
public class EmailTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.Email_Template.Columns.EMAIL_TEMP_ID, length = 50)
    private Integer emailTempId;

    @Column(name = DBConstants.Email_Template.Columns.FACILITY_ID, length = 50)
    private Integer facilityId;

    @Column(name = DBConstants.Email_Template.Columns.NOTIFICATION_ID, length = 50)
    private Integer notificationId;

    @Column(name = DBConstants.Email_Template.Columns.EMAIL_TEMP_SUBJECT, length = 50)
    private String emailTempSubject;

    @Column(name = DBConstants.Email_Template.Columns.EMAIL_TEMP_BODY_HTML, length = 50)
    private String emailTempBodyHtml;

    @Column(name = DBConstants.Email_Template.Columns.EMAIL_TEMP_PLACEHOLDERS, length = 50)
    private String emailTempPlaceholders;

    @Column(name = DBConstants.Email_Template.Columns.CREATED_BY, length = 50)
    private Integer createdBy;

    @Column(name = DBConstants.Email_Template.Columns.CREATED_DATE, length = 50)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.Email_Template.Columns.UPDATED_BY, length = 50)
    private Integer updatedBy;

    @Column(name = DBConstants.Email_Template.Columns.UPDATED_DATE, length = 50)
    private LocalDateTime updatedDate;

}
