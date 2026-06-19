package com.rebootchan.service;

import com.rebootchan.domain.Actor;
import com.rebootchan.repository.ActorRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Service
public class ActorService {

    public static final String COOKIE_NAME = "rc_actor";

    private final ActorRepository actorRepository;
    private final HashingService hashingService;

    public ActorService(ActorRepository actorRepository, HashingService hashingService) {
        this.actorRepository = actorRepository;
        this.hashingService = hashingService;
    }

    @Transactional
    public Actor currentActor(HttpServletRequest request, HttpServletResponse response) {
        String token = readCookie(request).orElseGet(() -> issueCookie(response));
        String hash = hashingService.sha256(token);
        return actorRepository.findByTokenHash(hash).orElseGet(() -> {
            Actor actor = new Actor();
            actor.setTokenHash(hash);
            return actorRepository.save(actor);
        });
    }

    private Optional<String> readCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
            .filter(cookie -> COOKIE_NAME.equals(cookie.getName()))
            .map(Cookie::getValue)
            .filter(value -> value != null && value.length() >= 20)
            .findFirst();
    }

    private String issueCookie(HttpServletResponse response) {
        String token = UUID.randomUUID().toString();
        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, token)
            .httpOnly(true)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ofDays(365))
            .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return token;
    }
}
