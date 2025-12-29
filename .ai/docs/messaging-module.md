# Messaging Module Documentation

This document provides comprehensive documentation for the Clinic Management messaging module, covering Email, SMS, and WhatsApp communication channels.

---

## Overview

The messaging module provides a unified interface for sending messages through multiple channels:

| Channel | Provider | Mock Support |
|---------|----------|--------------|
| **Email** | Spring JavaMailSender | ✅ `MockEmailSender` |
| **SMS** | Mtalkz API | ✅ `MockSmsSender` |
| **WhatsApp** | Mtalkz API | ✅ `MockWhatsAppSender` |

---

## Architecture

```mermaid
graph TB
    subgraph "Core Layer"
        Channels[Channels Enum]
        MtalksApiResponse[MtalksApiResponse DTO]
        PhoneValidator[PhoneNumberValidator]
        FacilityData[MessagingFacilityDataService]
    end
    
    subgraph "Email Channel"
        EmailSender[EmailSender Interface]
        LocalEmailSender[LocalEmailSender]
        MockEmailSender[MockEmailSender]
        EmailConfig[LocalEmailConfig]
        EmailSenderConfig[EmailSenderConfiguration]
    end
    
    subgraph "SMS Channel"
        SmsSender[SmsSender Interface]
        MtalksSmsSender[MtalksSmsSender]
        MockSmsSender[MockSmsSender]
        SmsConfig[SmsConfig]
        SmsSenderConfig[SmsSenderConfiguration]
    end
    
    subgraph "WhatsApp Channel"
        WhatsAppSender[WhatsAppSender Interface]
        MtalksWhatsAppSender[MtalksWhatsAppSender]
        MockWhatsAppSender[MockWhatsAppSender]
        WhatsAppConfig[WhatsAppConfig]
        WhatsAppSenderConfig[WhatsAppSenderConfiguration]
    end
```

---

## Configuration

### Application Properties

```properties
# ========================
# EMAIL CONFIGURATION
# ========================
# Spring Mail SMTP settings
spring.mail.host=smtp.example.com
spring.mail.port=587
spring.mail.username=your-email@example.com
spring.mail.password=your-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Custom email config
email.local.from-name=Clinic Management System
email.local.mock=false  # Set to true for development

# ========================
# SMS CONFIGURATION
# ========================
sms.mtalks.api-key=YOUR_API_KEY
sms.mtalks.sender-id=YOUR_SENDER_ID
sms.mtalks.base-url=https://msg.mtalkz.com/V2
sms.mtalks.connect-timeout-ms=30000
sms.mtalks.read-timeout-ms=60000
sms.mtalks.mock=false  # Set to true for development

# ========================
# WHATSAPP CONFIGURATION
# ========================
whatsapp.mtalks.api-key=YOUR_API_KEY
whatsapp.mtalks.source=YOUR_SOURCE
whatsapp.mtalks.base-url=https://msg.mtalkz.com/V2
whatsapp.mtalks.connect-timeout-ms=30000
whatsapp.mtalks.read-timeout-ms=60000
whatsapp.mtalks.mock=false  # Set to true for development
```

---

## Usage Examples

### Sending Emails

```java
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final EmailSender emailSender;
    
    public void sendWelcomeEmail(String recipientEmail, String name) {
        EmailSenderReq request = new EmailSenderReq();
        request.setTo(recipientEmail);
        request.setSubject("Welcome to Our Clinic!");
        request.setBody("<h1>Hello " + name + "</h1><p>Welcome to our clinic management system.</p>");
        request.setType(EmailType.HTML);
        
        EmailSenderRes response = emailSender.sendEmail(request);
        
        if (!response.isSuccess()) {
            log.error("Failed to send email: {}", response.getMessage());
        }
    }
}
```

### Sending SMS

```java
@Service
@RequiredArgsConstructor
public class AppointmentReminderService {
    
    private final SmsSender smsSender;
    
    public void sendReminder(String phoneNumber, String message) {
        SmsSenderReq request = new SmsSenderReq();
        request.setTo(phoneNumber);
        request.setMessage(message);
        // Optional: request.setTemplateId("YOUR_TEMPLATE_ID");
        
        SmsSenderRes response = smsSender.sendSms(request);
        
        if (response.isSuccess()) {
            log.debug("SMS sent with ID: {}", response.getMsgId());
        }
    }
}
```

### Sending WhatsApp Messages

```java
@Service
@RequiredArgsConstructor
public class WhatsAppNotificationService {
    
    private final WhatsAppSender whatsAppSender;
    
    public void sendNotification(String phoneNumber, String message) {
        WhatsAppSenderReq request = new WhatsAppSenderReq();
        request.setTo(phoneNumber);
        request.setMessage(message);
        
        WhatsAppSenderRes response = whatsAppSender.sendWhatsApp(request);
        
        if (!response.isSuccess()) {
            log.error("WhatsApp failed: {}", response.getMessage());
        }
    }
}
```

---

## Phone Number Validation

The `PhoneNumberValidator` utility provides validation and normalization for Indian mobile numbers.

```java
import static sentia.aryamba.clinic_mgmt.modules.messaging.core.utils.PhoneNumberValidator.*;

// Validate a phone number
boolean isValid = isValidIndianMobile("9876543210");        // true
boolean isValid = isValidIndianMobile("+919876543210");     // true
boolean isValid = isValidIndianMobile("09876543210");       // true

// Normalize to 10 digits
String normalized = normalizeToTenDigits("+919876543210");  // "9876543210"

// Normalize with country code
String withCode = normalizeWithCountryCode("9876543210");   // "919876543210"

// Validate multiple numbers
boolean allValid = areAllValidIndianMobiles("9876543210,8765432109"); // true
```

---

## API Response Handling

Both SMS and WhatsApp senders use the type-safe `MtalksApiResponse` DTO:

```java
public class MtalksApiResponse {
    private String status;    // "OK" for success
    private String message;   // Human-readable message
    private String msgid;     // Message ID from provider
    private List<MtalksDataItem> data;  // Per-recipient status
    
    public boolean isSuccess() {
        return "OK".equalsIgnoreCase(status);
    }
}
```

---

## Error Codes

### Mtalkz API Error Codes

| Code | Description |
|------|-------------|
| `AZQ01` | API key not provided |
| `AZQ02` | Invalid API key |
| `AZQ03` | User deactivated |
| `AZQ04` | Invalid route |
| `AZQ05` | Invalid sender ID / source |
| `AZQ06` | No message found |
| `AZQ09` | No numbers found |
| `AZQ10` | Insufficient credit |

---

## Testing

### Using Mock Senders

For development and testing, enable mock mode in configuration:

```properties
email.local.mock=true
sms.mtalks.mock=true
whatsapp.mtalks.mock=true
```

Mock senders will:
- Log message details at DEBUG level
- Return success responses with mock message IDs
- Not make any external API calls

### Enabling Debug Logging

```properties
logging.level.sentia.aryamba.clinic_mgmt.modules.messaging=DEBUG
```

---

## Channel Enum

```java
public enum Channels {
    EMAIL("EMAIL"),
    SMS("SMS"),
    WHATSAPP("WHATSAPP");
    
    public static Channels fromValue(String value) {
        // Returns matching channel or null
    }
}
```

---

## Best Practices

1. **Always use mock mode in development** to avoid sending real messages
2. **Validate phone numbers** before sending SMS/WhatsApp using `PhoneNumberValidator`
3. **Handle failures gracefully** - check `response.isSuccess()` before proceeding
4. **Use appropriate email types** - HTML for formatted content, TEXT for plain messages
5. **Configure appropriate timeouts** for production environments (30s connect, 60s read recommended)

---

## File Reference

### Core
- [Channels.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/core/models/Channels.java) - Channel enumeration
- [MtalksApiResponse.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/core/models/MtalksApiResponse.java) - Type-safe API response
- [PhoneNumberValidator.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/core/utils/PhoneNumberValidator.java) - Phone validation utility

### Email
- [EmailSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/email/EmailSender.java) - Interface
- [LocalEmailSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/email/LocalEmailSender.java) - SMTP implementation
- [MockEmailSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/email/MockEmailSender.java) - Mock implementation

### SMS
- [SmsSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/sms/SmsSender.java) - Interface
- [MtalksSmsSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/sms/MtalksSmsSender.java) - Mtalkz implementation
- [MockSmsSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/sms/MockSmsSender.java) - Mock implementation

### WhatsApp
- [WhatsAppSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/whatsapp/WhatsAppSender.java) - Interface
- [MtalksWhatsAppSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/whatsapp/MtalksWhatsAppSender.java) - Mtalkz implementation
- [MockWhatsAppSender.java](file:///d:/RKJ/Projects/Aryamba_ClinicMgmt/clinicmgmt_backend_springboot/src/main/java/sentia/aryamba/clinic_mgmt/modules/messaging/whatsapp/MockWhatsAppSender.java) - Mock implementation
