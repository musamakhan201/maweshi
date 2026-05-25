package com.maweshi.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.maweshi.config.CloudinaryProperties;
import com.maweshi.dto.ImageUploadResponse;
import com.maweshi.exception.BadRequestException;
import com.maweshi.exception.ImageUploadException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ImageUploadService {

    private static final Logger log = LoggerFactory.getLogger(ImageUploadService.class);

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg",
            "jpeg",
            "png",
            "webp"
    );

    private final Cloudinary cloudinary;
    private final CloudinaryProperties cloudinaryProperties;

    public ImageUploadResponse uploadImage(MultipartFile file) {
        validateImageFile(file);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", cloudinaryProperties.getAnimalFolder(),
                            "resource_type", "image"
                    )
            );

            String imageUrl = (String) uploadResult.get("secure_url");
            String publicId = (String) uploadResult.get("public_id");

            if (!StringUtils.hasText(imageUrl) || !StringUtils.hasText(publicId)) {
                throw new ImageUploadException("Cloudinary upload response was incomplete");
            }

            return ImageUploadResponse.builder()
                    .imageUrl(imageUrl)
                    .publicId(publicId)
                    .build();
        } catch (IOException ex) {
            throw new ImageUploadException("Failed to read uploaded image", ex);
        } catch (Exception ex) {
            throw new ImageUploadException("Failed to upload image to Cloudinary", ex);
        }
    }

    public void deleteImage(String publicId) {
        if (!StringUtils.hasText(publicId)) {
            return;
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            String resultStatus = result.get("result") != null ? result.get("result").toString() : "";

            if (!"ok".equals(resultStatus) && !"not found".equals(resultStatus)) {
                throw new ImageUploadException("Cloudinary failed to delete image: " + resultStatus);
            }
        } catch (ImageUploadException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ImageUploadException("Failed to delete image from Cloudinary", ex);
        }
    }

    public void deleteImageSafely(String publicId) {
        try {
            deleteImage(publicId);
        } catch (ImageUploadException ex) {
            log.warn("Failed to delete Cloudinary image {}: {}", publicId, ex.getMessage());
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image file is required");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Image file must not exceed 5MB");
        }

        String contentType = file.getContentType() != null
                ? file.getContentType().toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Only jpg, jpeg, png, and webp images are allowed");
        }

        String extension = getFileExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Only jpg, jpeg, png, and webp images are allowed");
        }
    }

    private String getFileExtension(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
