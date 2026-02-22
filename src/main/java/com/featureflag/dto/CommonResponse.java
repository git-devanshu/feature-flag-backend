package com.featureflag.dto;

import java.time.LocalDateTime;

public record CommonResponse(
        String message,
        LocalDateTime timestamp
) {}
