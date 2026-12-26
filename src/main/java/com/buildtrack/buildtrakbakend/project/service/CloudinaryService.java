package com.buildtrack.buildtrakbakend.project.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;
    private final ImageCompressionService imageCompressionService;
    private final ImageValidationService imageValidationService;

    public CloudinaryService(
            Cloudinary cloudinary,
            ImageCompressionService imageCompressionService,
            ImageValidationService imageValidationService
    ) {
        this.cloudinary = cloudinary;
        this.imageCompressionService = imageCompressionService;
        this.imageValidationService = imageValidationService;
    }

    public CloudinaryImageResult uploadProjectImage(
            MultipartFile file,
            Long projectId
    ) throws IOException {

        // Every upload path reaches Cloudinary through this method, so the
        // check belongs here: nothing can be stored without passing it.
        imageValidationService.validate(file);

        // Compress image before uploading
        byte[] compressedImage =
                imageCompressionService.compressImage(file);

        // Upload compressed image to Cloudinary
        Map<?, ?> uploadResult = cloudinary.uploader().upload(
                compressedImage,
                ObjectUtils.asMap(
                        "folder", "buildtrack/projects/" + projectId,
                        "resource_type", "image"
                )
        );

        String imageUrl = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");

        return new CloudinaryImageResult(imageUrl, publicId);
    }

    public void deleteImage(String publicId) throws IOException {
        cloudinary.uploader().destroy(
                publicId,
                ObjectUtils.asMap("resource_type", "image")
        );
    }
}