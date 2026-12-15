package com.patrachar.controller;

import com.patrachar.dto.request.AdminVerifyRequest;
import com.patrachar.dto.response.AdminChatsResponse;
import com.patrachar.dto.response.AdminMessagesResponse;
import com.patrachar.dto.response.AdminStatsResponse;
import com.patrachar.dto.response.AdminStatusResponse;
import com.patrachar.dto.response.AdminUsersResponse;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.service.AdminService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse> verifyAdmin(
            @Valid @RequestBody AdminVerifyRequest request,
            HttpServletResponse response) {
        return ResponseEntity.ok(adminService.verifyAdmin(request, response));
    }

    @GetMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletResponse response) {
        return ResponseEntity.ok(adminService.logout(response));
    }

    @GetMapping({"", "/"})
    public ResponseEntity<AdminStatusResponse> getAdminStatus() {
        return ResponseEntity.ok(new AdminStatusResponse(true));
    }

    @GetMapping("/users")
    public ResponseEntity<AdminUsersResponse> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/chats")
    public ResponseEntity<AdminChatsResponse> getAllChats() {
        return ResponseEntity.ok(adminService.getAllChats());
    }

    @GetMapping("/messages")
    public ResponseEntity<AdminMessagesResponse> getAllMessages() {
        return ResponseEntity.ok(adminService.getAllMessages());
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }
}
