package sentia.aryamba.clinic_mgmt.modules.notification.senders;

import lombok.*;
import org.springframework.core.io.Resource;

/**
 * Represents an email attachment.
 * Supports any Spring Resource type (FileSystemResource, ByteArrayResource, ClassPathResource, etc.).
 * Code Review: COMPLETED
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailAttachment {

    /**
     * The filename to display in the email attachment.
     */
    private String filename;

    /**
     * The attachment content as a Spring Resource.
     * Examples: FileSystemResource, ByteArrayResource, ClassPathResource, UrlResource
     */
    private Resource resource;

    /**
     * Creates an attachment from a Spring Resource.
     */
    public static EmailAttachment of(String filename, Resource resource) {
        return EmailAttachment.builder()
                .filename(filename)
                .resource(resource)
                .build();
    }
}