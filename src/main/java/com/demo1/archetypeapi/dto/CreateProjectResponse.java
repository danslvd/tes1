package com.demo1.archetypeapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProjectResponse {

    private String repositoryUrl;
    private String artifactId;
    private String status;
}
