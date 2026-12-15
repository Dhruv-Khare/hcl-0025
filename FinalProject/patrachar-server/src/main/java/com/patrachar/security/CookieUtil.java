package com.patrachar.security;

import com.patrachar.config.AppProperties;
import com.patrachar.constant.AppConstants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CookieUtil {

    private final AppProperties appProperties;

    public void addUserCookie(HttpServletResponse response, String token) {
        Duration maxAge = Duration.ofMillis(appProperties.getJwt().getUserExpirationMs());
        addCookie(response, AppConstants.USER_COOKIE_NAME, token, maxAge);
    }

    public void addAdminCookie(HttpServletResponse response, String token) {
        Duration maxAge = Duration.ofMillis(appProperties.getJwt().getAdminExpirationMs());
        addCookie(response, AppConstants.ADMIN_COOKIE_NAME, token, maxAge);
    }

    public void clearCookie(HttpServletResponse response, String cookieName) {
        addCookie(response, cookieName, "", Duration.ZERO);
    }

    public Optional<String> extractCookie(HttpServletRequest request, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length == 0) {
            return Optional.empty();
        }

        return Arrays.stream(cookies)
                .filter(cookie -> cookieName.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.isBlank())
                .findFirst();
    }

    private void addCookie(HttpServletResponse response, String name, String value, Duration maxAge) {
        boolean production = appProperties.isProduction();

        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(production)
                .sameSite(production ? "None" : "Lax")
                .path("/")
                .maxAge(maxAge)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
