
package com.ReachDock.backend.auth.service;

import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.service.UserService;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Service;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final UserService userService;

    public CustomOidcUserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        // 1. Let Spring Security load and validate the OIDC user
        OidcUser oidcUser = super.loadUser(userRequest);

        // 2. Extract Google identity information
        String googleSub = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String fullName = oidcUser.getFullName();
        String picture = oidcUser.getPicture();

        Boolean emailVerified = oidcUser.getEmailVerified();

        // 3. Require a verified email
        if (!Boolean.TRUE.equals(emailVerified)
                || googleSub == null
                || email == null) {

            throw new OAuth2AuthenticationException(
                    new OAuth2Error("invalid_user_info"),
                    "Google account information is incomplete or unverified."
            );
        }

        // 4. Find or create the local ReachDock user
        User user = userService.findOrCreateUser(
                googleSub,
                email,
                fullName,
                picture
        );

        // 5. Return the authenticated OIDC principal to Spring Security
        return oidcUser;
    }
}
