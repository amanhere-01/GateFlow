package com.gateflow.routeservice.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class UpdateRouteRequest {

    @Size(max = 255)
    private String name;

    @URL(message = "targetUrl must be a valid URL (http or https)")
    private String targetUrl;

    private Boolean stripPrefix;

    private Boolean authRequired;

    private Boolean rateLimited;
}
