package sentia.aryamba.clinic_mgmt.core;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class TableObj {
    @CreatedDate
    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE, nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE)
    private LocalDateTime updatedAt;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY)
    private String createdBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY)
    private String updatedBy;
}
