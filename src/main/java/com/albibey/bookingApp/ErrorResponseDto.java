package com.albibey.bookingApp;

import java.time.LocalDateTime;

public record ErrorResponseDto (
        String message,

        String detailedMessage,

        LocalDateTime errorTime
){
}
