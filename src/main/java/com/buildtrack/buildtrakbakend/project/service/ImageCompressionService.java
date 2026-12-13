package com.buildtrack.buildtrakbakend.project.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageCompressionService {

    public byte[] compressImage(MultipartFile file) throws IOException {

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(file.getInputStream())
                .size(1920, 1080)
                .outputFormat("jpg")
                .outputQuality(0.80)
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }
}