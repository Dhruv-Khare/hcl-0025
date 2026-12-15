package com.patrachar.security;

import java.security.Principal;

public record UserPrincipal(Long id, String userName) implements Principal{
    @Override
    public String getName(){
        return String.valueOf(id);
    }
}
