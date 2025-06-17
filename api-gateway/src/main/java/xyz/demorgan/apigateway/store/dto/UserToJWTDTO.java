package xyz.demorgan.apigateway.store.dto;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserToJWTDTO {
    private String token;
    private String refreshToken;
    private long expiresAt;
}
