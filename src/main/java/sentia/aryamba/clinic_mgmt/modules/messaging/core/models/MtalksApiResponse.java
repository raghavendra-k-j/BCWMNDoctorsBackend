package sentia.aryamba.clinic_mgmt.modules.messaging.core.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * Type-safe response DTO for Mtalkz API responses.
 * Used by both SMS and WhatsApp senders.
 * 
 * Example response:
 * <pre>
 * {
 *   "status": "OK",
 *   "data": [
 *     { "id": "32-1", "mobile": "918800852106", "status": "SUBMITTED" }
 *   ],
 *   "msgid": "9813100982",
 *   "message": "message Submitted successfully"
 * }
 * </pre>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MtalksApiResponse {
    
    /**
     * Status of the API call. "OK" indicates success.
     */
    private String status;
    
    /**
     * Human-readable message about the result.
     */
    private String message;
    
    /**
     * Message ID assigned by Mtalkz (present on successful submissions).
     */
    private String msgid;
    
    /**
     * List of individual recipient statuses.
     */
    private List<MtalksDataItem> data;
    
    /**
     * Check if the response indicates success.
     */
    public boolean isSuccess() {
        return "OK".equalsIgnoreCase(status);
    }
    
    /**
     * Individual recipient data item in the response.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MtalksDataItem {
        /**
         * Unique ID for this recipient's message.
         */
        private String id;
        
        /**
         * Mobile number the message was sent to.
         */
        private String mobile;
        
        /**
         * Status of the message for this recipient.
         */
        private String status;
    }
}
