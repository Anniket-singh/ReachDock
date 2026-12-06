
package com.ReachDock.backend.auth;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CsrfController {

    public record CsrfResponse(
            String token,
            String headerName
    ) {}

    @GetMapping("/api/auth/csrf")
    public CsrfResponse getCsrfToken(CsrfToken csrfToken) {

        return new CsrfResponse(
                csrfToken.getToken(),
                csrfToken.getHeaderName()
        );
    }
}
