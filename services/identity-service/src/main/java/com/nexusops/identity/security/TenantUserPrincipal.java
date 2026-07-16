package com.nexusops.identity.security;

import com.nexusops.identity.entity.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.List;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantUserPrincipal implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final Long tenantId;
    private final String tenantCode;
    private final String email;
    private final String username;
    private final String password;
    private final boolean enabled;
    private final List<GrantedAuthority> authorities;

    public static TenantUserPrincipal from(User user) {

        List<GrantedAuthority> authorities = user
                .getRoles()
                .stream()
                .<GrantedAuthority>map(role ->
                        new SimpleGrantedAuthority(
                                "ROLE_" + role.getName().name()
                        )
                )
                .sorted((first, second) ->
                        first.getAuthority()
                                .compareTo(second.getAuthority())
                )
                .toList();

        String username =
                user.getTenant().getCode() +
                        "|" +
                        user.getEmail();

        boolean enabled =
                user.isActive() &&
                        user.getTenant().isActive();

        return new TenantUserPrincipal(
                user.getId(),
                user.getTenant().getId(),
                user.getTenant().getCode(),
                user.getEmail(),
                username,
                user.getPasswordHash(),
                enabled,
                authorities
        );
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}