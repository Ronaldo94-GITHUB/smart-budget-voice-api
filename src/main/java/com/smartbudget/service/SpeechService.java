package com.smartbudget.service;

import org.springframework.stereotype.Service;

@Service
public class SpeechService {

    private final GeminiAudioClient client;

    public SpeechService(
            GeminiAudioClient client
    ) {
        this.client = client;
    }

    public byte[] synthesize(
            String text
    ) {

        if (
            text == null ||
            text.isBlank()
        ) {
            throw new IllegalArgumentException(
                    "Texto para sintese obrigatorio."
            );
        }

        return client.synthesize(
                text.trim()
        );
    }
}