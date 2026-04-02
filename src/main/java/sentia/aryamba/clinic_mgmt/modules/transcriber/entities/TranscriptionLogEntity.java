package sentia.aryamba.clinic_mgmt.modules.transcriber.entities;

import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.transcriber.constants.TranscriptionConst;

import java.math.BigDecimal;

import java.time.LocalDateTime;

/**
 * Entity for logging transcription requests and responses.
 * Used for auditing and debugging purposes.
 */
@Entity
@Table(name = TranscriptionConst.TBL_TRANSCRIPTION_LOG)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TranscriptionLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = TranscriptionConst.COL_ID)
    private Long id;

    @Column(name = TranscriptionConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = TranscriptionConst.COL_USER_ID)
    private Long userId;

    @Column(name = TranscriptionConst.COL_USER_TYPE)
    private String userType;

    @Column(name = TranscriptionConst.COL_AUDIO_FILE_PATH)
    private String audioFilePath;

    @Column(name = TranscriptionConst.COL_AUDIO_FILE_NAME)
    private String audioFileName;

    @Column(name = TranscriptionConst.COL_AUDIO_FILE_SIZE_BYTES)
    private Long audioFileSizeBytes;

    @Lob
    @Column(name = TranscriptionConst.COL_INPUT_PROMPT, columnDefinition = "TEXT")
    private String inputPrompt;

    @Lob
    @Column(name = TranscriptionConst.COL_MODEL_RESPONSE, columnDefinition = "LONGTEXT")
    private String modelResponse;

    @Column(name = TranscriptionConst.COL_MODEL_NAME)
    private String modelName;

    @Column(name = TranscriptionConst.COL_USAGE_TOKENS, columnDefinition = "JSON")
    private String usageTokens;

    @Column(name = TranscriptionConst.COL_USAGE_METADATA, columnDefinition = "JSON")
    private String usageMetadata;

    @Column(name = TranscriptionConst.COL_COST_USD, precision = 16, scale = 8)
    private BigDecimal costUsd;

    @Enumerated(EnumType.STRING)
    @Column(name = TranscriptionConst.COL_STATUS)
    private TranscriptionStatus status;

    @Column(name = TranscriptionConst.COL_ERROR_CODE)
    private String errorCode;

    @Column(name = TranscriptionConst.COL_ERROR_MESSAGE)
    private String errorMessage;

    @Column(name = TranscriptionConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = TranscriptionConst.COL_DURATION_MS)
    private Long durationMs;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
