package com.patrachar.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AcceptRequestResponse(boolean success, String message, Long senderId) {
}
