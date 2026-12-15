package com.patrachar.controller;

import com.patrachar.dto.request.AddMembersRequest;
import com.patrachar.dto.request.NewGroupRequest;
import com.patrachar.dto.request.RemoveMemberRequest;
import com.patrachar.dto.request.RenameGroupRequest;
import com.patrachar.dto.request.SendAttachmentRequest;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.dto.response.ChatDetailsResponse;
import com.patrachar.dto.response.MessagesPageResponse;
import com.patrachar.dto.response.MyChatsResponse;
import com.patrachar.dto.response.MyGroupsResponse;
import com.patrachar.dto.response.SendAttachmentResponse;
import com.patrachar.security.UserPrincipal;
import com.patrachar.service.ChatService;
import com.patrachar.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final MessageService messageService;

    @PostMapping("/new")
    public ResponseEntity<ApiResponse> createGroupChat(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody NewGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chatService.createGroupChat(principal.id(), request));
    }

    @GetMapping("/my")
    public ResponseEntity<MyChatsResponse> getMyChats(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(chatService.getMyChats(principal.id()));
    }

    @GetMapping("/my/groups")
    public ResponseEntity<MyGroupsResponse> getMyGroups(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(chatService.getMyCreatedGroups(principal.id()));
    }

    @PutMapping("/addMembers")
    public ResponseEntity<ApiResponse> addMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddMembersRequest request) {
        return ResponseEntity.ok(chatService.addMembers(principal.id(), request));
    }

    @PutMapping("/removeMembers")
    public ResponseEntity<ApiResponse> removeMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RemoveMemberRequest request) {
        return ResponseEntity.ok(chatService.removeMember(principal.id(), request));
    }

    @DeleteMapping("/leave/{id}")
    public ResponseEntity<ApiResponse> leaveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(chatService.leaveGroup(principal.id(), id));
    }

    @PostMapping(value = "/message", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SendAttachmentResponse> sendAttachments(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @ModelAttribute SendAttachmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendAttachments(principal.id(), request));
    }

    @GetMapping("/message/{id}")
    public ResponseEntity<MessagesPageResponse> getMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(messageService.getChatMessages(principal.id(), id, page, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChatDetailsResponse> getChatDetails(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean populate) {
        return ResponseEntity.ok(chatService.getChatDetails(principal.id(), id, populate));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> renameGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody RenameGroupRequest request) {
        return ResponseEntity.ok(chatService.renameGroup(principal.id(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteChat(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return ResponseEntity.ok(chatService.deleteChat(principal.id(), id));
    }
}
