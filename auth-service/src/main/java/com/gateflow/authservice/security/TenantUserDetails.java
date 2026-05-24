package com.gateflow.authservice.security;

import com.gateflow.authservice.entity.Tenant;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class TenantUserDetails implements UserDetails {

    private final UUID tenantId;
    private final String email;
    private final String passwordHash;
    private final boolean active;

    public TenantUserDetails(Tenant tenant) {
        this.tenantId = tenant.getId();
        this.email = tenant.getEmail();
        this.passwordHash = tenant.getPasswordHash();
        this.active = tenant.getStatus() != null &&
                tenant.getStatus().name().equals("ACTIVE");
    }

    public UUID getTenantId() {
        return tenantId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_TENANT"));
    }

    @Override public String getPassword()  { return passwordHash; }
    @Override public String getUsername()  { return email; }
    @Override public boolean isEnabled()   { return active; }
    @Override public boolean isAccountNonExpired()   { return true; }
    @Override public boolean isAccountNonLocked()    { return true; }
    @Override public boolean isCredentialsNonExpired(){ return true; }
}