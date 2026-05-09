package com.micromart.dto.response;

import com.micromart.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String refreshToken;
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private User.Role role;
    private Double walletBalance;
    private SellerResponse seller;
}
