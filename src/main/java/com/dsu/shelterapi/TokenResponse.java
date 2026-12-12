package com.dsu.shelterapi;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) { }
