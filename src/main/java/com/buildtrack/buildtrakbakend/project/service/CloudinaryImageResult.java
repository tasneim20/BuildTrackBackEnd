package com.buildtrack.buildtrakbakend.project.service;

public class CloudinaryImageResult {

    private final String imageUrl;
    private final String publicId;

    public CloudinaryImageResult(String imageUrl, String publicId) {
        this.imageUrl = imageUrl;
        this.publicId = publicId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getPublicId() {
        return publicId;
    }
}