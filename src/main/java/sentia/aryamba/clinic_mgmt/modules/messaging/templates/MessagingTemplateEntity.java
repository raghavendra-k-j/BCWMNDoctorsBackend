package sentia.aryamba.clinic_mgmt.modules.messaging.templates;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
}