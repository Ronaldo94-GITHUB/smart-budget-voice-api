package com.smartbudget.dto;

public record VoiceResponse(
        String transcription,
        String response,
        String audioMimeType,
        String audioBase64
) {
}