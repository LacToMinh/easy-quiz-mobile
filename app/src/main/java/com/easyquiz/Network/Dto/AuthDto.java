package com.easyquiz.Network.Dto;

import com.easyquiz.Domain.UserModel;

import java.io.Serializable;

public class AuthDto {
    public static class LoginRequest implements Serializable {
        private String email;
        private String password;

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }

        public String getEmail() { return email; }
        public String getPassword() { return password; }
    }

    public static class RegisterRequest implements Serializable {
        private String email;
        private String password;
        private String fullName;
        private String avatarUrl;

        public RegisterRequest(String email, String password, String fullName, String avatarUrl) {
            this.email = email;
            this.password = password;
            this.fullName = fullName;
            this.avatarUrl = avatarUrl;
        }

        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public String getFullName() { return fullName; }
        public String getAvatarUrl() { return avatarUrl; }
    }

    public static class AuthResponse implements Serializable {
        private String message;
        private UserModel user;
        private String accessToken;

        public AuthResponse() {}

        public AuthResponse(String message, UserModel user, String accessToken) {
            this.message = message;
            this.user = user;
            this.accessToken = accessToken;
        }

        public String getMessage() { return message; }
        public UserModel getUser() { return user; }
        public String getAccessToken() { return accessToken; }
    }
}
