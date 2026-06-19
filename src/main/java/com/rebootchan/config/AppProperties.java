package com.rebootchan.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String identitySecret;
    private String uploadRoot;
    private String defaultAdminPassword;
    private int accountPostThreshold = 15;
    private MediaReviewMode mediaReviewMode = MediaReviewMode.ALL;

    public String getIdentitySecret() {
        return identitySecret;
    }

    public void setIdentitySecret(String identitySecret) {
        this.identitySecret = identitySecret;
    }

    public String getUploadRoot() {
        return uploadRoot;
    }

    public void setUploadRoot(String uploadRoot) {
        this.uploadRoot = uploadRoot;
    }

    public String getDefaultAdminPassword() {
        return defaultAdminPassword;
    }

    public void setDefaultAdminPassword(String defaultAdminPassword) {
        this.defaultAdminPassword = defaultAdminPassword;
    }

    public int getAccountPostThreshold() {
        return accountPostThreshold;
    }

    public void setAccountPostThreshold(int accountPostThreshold) {
        this.accountPostThreshold = accountPostThreshold;
    }

    public MediaReviewMode getMediaReviewMode() {
        return mediaReviewMode;
    }

    public void setMediaReviewMode(MediaReviewMode mediaReviewMode) {
        this.mediaReviewMode = mediaReviewMode;
    }

    public enum MediaReviewMode {
        ALL,
        NEW_ACTORS,
        RISK_ONLY
    }
}
