package sentia.aryamba.clinic_mgmt.modules.notification.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.notification.constants.MessagingTemplateConst;

import java.time.LocalDateTime;

@Entity
@Table(name = MessagingTemplateConst.TBL_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessagingTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MessagingTemplateConst.COL_TEMPLATE_ID)
    private Long templateId;

    @Column(name = MessagingTemplateConst.COL_FACILITY_ID)
    private Long facilityId;
    
    @Column(name = MessagingTemplateConst.COL_TEMPLATE_KEY)
    private String templateKey;

    @Column(name = MessagingTemplateConst.COL_SUBJECT)
    private String subject;

    @Lob
    @Column(name = MessagingTemplateConst.COL_CONTENT)
    private String content;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}