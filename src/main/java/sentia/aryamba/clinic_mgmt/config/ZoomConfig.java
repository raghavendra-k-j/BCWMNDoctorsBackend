package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class ZoomConfig {

    @Value("${zoom.video-sdk.session-name-max-length:150}")
    private int sessionNameMaxLength;

    @Value("${zoom.video-sdk.jwt-min-expiry-seconds:1800}")
    private long minExpirySeconds;

    @Value("${zoom.video-sdk.jwt-max-expiry-seconds:172800}")
    private long maxExpirySeconds;

    @Value("${zoom.video-sdk.key:kvXFDUA1NfQBnFdTVD2T68NioxpJdJs2x3oU}")
    private String videoSdkKey;

    @Value("${zoom.video-sdk.secret:33OqIXCPR8b3Mh4Ft4yT5Va3iYzWBLdESg6b}")
    private String videoSdkSecret;

    @Value("${zoom.video-sdk.jwt-expiry-seconds:3600}")
    private Long videoSdkJwtExpirySeconds;
}
