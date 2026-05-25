package com.maweshi.controller;

import com.maweshi.dto.ImageUploadResponse;
import com.maweshi.service.ImageUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
@Tag(name = "Uploads", description = "File upload APIs")
public class ImageUploadController {

    private final ImageUploadService imageUploadService;

    @Operation(
            summary = "Upload animal image",
            description = """
                    Uploads an animal image to Cloudinary in the maweshi/animals folder. \
                    Allowed formats: jpg, jpeg, png, webp. Maximum size: 5MB.
                    """,
            responses = @ApiResponse(
                    responseCode = "201",
                    description = "Image uploaded successfully",
                    content = @Content(schema = @Schema(implementation = ImageUploadResponse.class))
            )
    )
    @PostMapping(value = "/animal-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageUploadResponse> uploadAnimalImage(
            @Parameter(
                    description = "Animal image file (jpg, jpeg, png, webp, max 5MB)",
                    required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE)
            )
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(imageUploadService.uploadImage(file));
    }
}
