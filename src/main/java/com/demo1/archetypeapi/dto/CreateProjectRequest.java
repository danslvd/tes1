package com.demo1.archetypeapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProjectRequest {

    @NotBlank(message = "groupId is required")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9.]*$",
             message = "groupId must start with a letter and contain only letters, digits, and dots")
    private String groupId;

    @NotBlank(message = "artifactId is required")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9._-]*$",
             message = "artifactId must start with a letter and contain only letters, digits, dots, hyphens, and underscores")
    private String artifactId;

    @Builder.Default
    private String version = "1.0.0-SNAPSHOT";
}
