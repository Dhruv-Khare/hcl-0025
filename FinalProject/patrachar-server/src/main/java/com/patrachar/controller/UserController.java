package com.patrachar.controller;

import com.patrachar.dto.request.AcceptFriendRequestDto;
import com.patrachar.dto.request.LoginRequest;
import com.patrachar.dto.request.RegisterRequest;
import com.patrachar.dto.request.SendFriendRequestDto;
import com.patrachar.dto.response.AcceptRequestResponse;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.dto.response.AuthResponse;
import com.patrachar.dto.response.FriendsResponse;
import com.patrachar.dto.response.NotificationsResponse;
import com.patrachar.dto.response.UserSearchResponse;
import com.patrachar.security.UserPrincipal;
import com.patrachar.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<AuthResponse> register(
            @Valid @ModelAttribute RegisterRequest request,
            HttpServletResponse response) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.register(request, response));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        return ResponseEntity.ok(userService.login(request, response));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.getMe(principal.id()));
    }

    @GetMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletResponse response) {
        return ResponseEntity.ok(userService.logout(response));
    }

    @GetMapping("/search")
    public ResponseEntity<UserSearchResponse> searchUsers(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "") String name) {
        return ResponseEntity.ok(userService.searchUsers(principal.id(), name));
    }

    @PutMapping("/send-request")
    public ResponseEntity<ApiResponse> sendFriendRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SendFriendRequestDto request) {
        return ResponseEntity.ok(userService.sendFriendRequest(principal.id(), request.getUserId()));
    }

    @PutMapping("/accept-request")
    public ResponseEntity<AcceptRequestResponse> acceptFriendRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AcceptFriendRequestDto request) {
        return ResponseEntity.ok(userService.acceptFriendRequest(principal.id(), request));
    }

    @GetMapping("/allNotifications")
    public ResponseEntity<NotificationsResponse> getNotifications(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.getNotifications(principal.id()));
    }

    @GetMapping("/friends")
    public ResponseEntity<FriendsResponse> getFriends(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long chatId) {
        return ResponseEntity.ok(userService.getFriends(principal.id(), chatId));
    }
}
