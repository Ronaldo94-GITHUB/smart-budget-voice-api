package com.smartbudget.service;

import com.smartbudget.dto.VoiceResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

@Service
public class VoiceService {

    private final TranscriptionService
            transcriptionService;

    private final AiAssistantService
            aiAssistantService;

    private final SpeechService
            speechService;

    public VoiceService(
            TranscriptionService transcriptionService,
            AiAssistantService aiAssistantService,
            SpeechService speechService
    ) {

        this.transcriptionService =
                transcriptionService;

        this.aiAssistantService =
                aiAssistantService;

        this.speechService =
                speechService;
    }

    public VoiceResponse process(
            MultipartFile file
    ) {

        String transcription =
                transcriptionService
                    .transcribe(file);

        String response =
                aiAssistantService
                    .respond(
                        transcription
                    );

        byte[] audio =
                speechService
                    .synthesize(
                        response
                    );

        String audioBase64 =
                Base64
                    .getEncoder()
                    .encodeToString(
                        audio
                    );

        return new VoiceResponse(
                transcription,
                response,
                "audio/wav",
                audioBase64
        );
    }
}