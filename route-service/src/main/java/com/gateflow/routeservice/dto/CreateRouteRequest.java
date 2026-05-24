package com.gateflow.routeservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class CreateRouteRequest {

    @NotBlank
    @Size(max = 255)
    private String name;

    /**
     * Path pattern registered in the Gateway, e.g. {@code /payments/**}.
     * Must start with / and can contain Ant-style wildcards.
     */
    @NotBlank
    @Size(max = 500)
    @Pattern(
            regexp = "^/[a-zA-Z0-9/_*{}-]*$",
            message = "routePath must start with / and contain only valid path characters"
    )
    private String routePath;

    /**
     * The upstream URL GateFlow proxies to, e.g. {@code https://acme.com/api/payment}.
     */
    @NotBlank
    @URL(message = "targetUrl must be a valid URL (http or https)")
    private String targetUrl;

    /** Strip /proxy prefix before forwarding. Defaults to true. */
    private boolean stripPrefix = true;

    /** Enforce API key authentication for this route. Defaults to true. */
    private boolean authRequired = true;

    /** Enforce rate limiting for this route. Defaults to true. */
    private boolean rateLimited = true;
}
