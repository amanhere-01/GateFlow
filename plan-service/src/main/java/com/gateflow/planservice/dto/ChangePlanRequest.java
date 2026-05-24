package com.gateflow.planservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePlanRequest {

    @NotBlank
    private String planId;
}
