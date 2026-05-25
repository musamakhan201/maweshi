package com.maweshi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Uploaded image details from Cloudinary")
public class ImageUploadResponse {

    @Schema(description = "Secure HTTPS URL of the uploaded image")
    private String imageUrl;

    @Schema(description = "Cloudinary public ID used for future deletion")
    private String publicId;
}
