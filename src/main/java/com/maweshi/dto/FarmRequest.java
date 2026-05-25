package com.maweshi.dto;

import com.maweshi.entity.FarmType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class FarmRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 255)
    private String location;

    @NotBlank
    @Size(max = 100)
    private String ownerName;

    @NotBlank
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be a valid phone number")
    private String phoneNumber;

    @Size(max = 500)
    private String description;

    @NotNull
    private FarmType farmType;
}
