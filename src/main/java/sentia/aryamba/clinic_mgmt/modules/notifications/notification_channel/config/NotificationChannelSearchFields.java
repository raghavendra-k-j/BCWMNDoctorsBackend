package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.config;

import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.util.List;
import java.util.Set;

public class NotificationChannelSearchFields {

    // Fields allowed to filter
    public static final List<String> ALLOWED_SEARCH_FIELDS = List.of(
            DBConstants.NotificationChannelDBConstants.CODE,
            DBConstants.NotificationChannelDBConstants.NAME,
            DBConstants.NotificationChannelDBConstants.IS_ACTIVE
    );

    // Fields allowed to sort
    public static final List<String> ALLOWED_SORT_FIELDS = List.of(
            DBConstants.NotificationChannelDBConstants.CODE,
            DBConstants.NotificationChannelDBConstants.NAME,
            DBConstants.NotificationChannelDBConstants.CREATED_DATE
    );

    // Default sort field if nothing provided
    public static final String DEFAULT_SORT_FIELD =  DBConstants.NotificationChannelDBConstants.ID;
}