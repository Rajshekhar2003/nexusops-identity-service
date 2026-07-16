package com.nexusops.identity.security;

import com.nexusops.identity.entity.User;
import com.nexusops.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class TenantUserDetailsService
        implements UserDetailsService {

    private static final String LOGIN_SEPARATOR = "|";

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(
            String loginIdentifier
    ) throws UsernameNotFoundException {

        String[] loginParts =
                loginIdentifier.split("\\|", -1);

        if (loginParts.length != 2 ||
                loginParts[0].isBlank() ||
                loginParts[1].isBlank()) {

            throw new UsernameNotFoundException(
                    "Invalid login credentials"
            );
        }

        String tenantCode = loginParts[0]
                .trim()
                .toUpperCase(Locale.ROOT);

        String email = loginParts[1]
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByTenant_CodeIgnoreCaseAndEmailIgnoreCase(
                        tenantCode,
                        email
                )
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Invalid login credentials"
                        )
                );

        return TenantUserPrincipal.from(user);
    }

    public static String buildLoginIdentifier(
            String tenantCode,
            String email
    ) {

        return tenantCode
                .trim()
                .toUpperCase(Locale.ROOT)
                +
                LOGIN_SEPARATOR
                +
                email
                        .trim()
                        .toLowerCase(Locale.ROOT);
    }
}