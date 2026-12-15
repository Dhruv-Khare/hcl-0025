package com.patrachar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Embeddable
public class Avatar {

    @Column(name = "avatar_public_id", nullable = false)
    private String publicId;

    @Column(name = "avatar_url", nullable = false, length = 512)
    private String url;
}
