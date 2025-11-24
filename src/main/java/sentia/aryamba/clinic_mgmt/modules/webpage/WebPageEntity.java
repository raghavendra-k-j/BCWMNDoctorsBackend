package sentia.aryamba.clinic_mgmt.modules.webpage;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = WebPageConst.TBL_WEBPAGE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WebPageEntity implements AuditTrackable<WebPageEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = WebPageConst.COL_WEBPAGE_ID, nullable = false)
    private Long webpageId;

    @Column(name = WebPageConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = WebPageConst.COL_WEBPAGE_SLUG, nullable = false, length = WebPageConst.SLUG_MAX_LEN)
    private String webpageSlug;

    @Column(name = WebPageConst.COL_TITLE, nullable = false, length = WebPageConst.TITLE_MAX_LEN)
    private String title;

    @Column(name = WebPageConst.COL_SUBTITLE, length = WebPageConst.SUBTITLE_MAX_LEN)
    private String subtitle;

    @Lob
    @Column(name = WebPageConst.COL_CONTENT, nullable = false)
    private String content;

    @Column(name = WebPageConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = WebPageConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = WebPageConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = WebPageConst.COL_UPDATED_BY)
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

    @Override
    public List<AuditValue> getAuditData(WebPageEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return webpageId.toString();
    }

    @Override
    public String getTableName() {
        return WebPageConst.TBL_WEBPAGE;
    }

    @Override
    public WebPageEntity clone() {
        try {
            return (WebPageEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
