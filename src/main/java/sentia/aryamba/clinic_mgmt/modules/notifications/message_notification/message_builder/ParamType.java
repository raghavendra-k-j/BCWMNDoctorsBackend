package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

// DO NOT MODIFY

/**
 * ENTITY_COLUMN_NAME - Should be used, When a Parameter to be fetched from the DB
 * STATIC_TEXT - Should be used, when a String to be directly used from the Json
 * STATIC_URL - Should be used, when a URL from the Json is used as originalUrl in SMS flow
 * ENTITY_COLUMN_URL - Should be used, when a Parameter to be fetched from DB and used as URL in originalUrl in SMS flow
 **/
public enum ParamType {
    // DB column name reference
    ENTITY_COLUMN_NAME, STATIC_TEXT, STATIC_URL, ENTITY_COLUMN_URL,
    // WhatsApp Header Media
    MEDIA_DOCUMENT,
    MEDIA_IMAGE,
    MEDIA_VIDEO
}
