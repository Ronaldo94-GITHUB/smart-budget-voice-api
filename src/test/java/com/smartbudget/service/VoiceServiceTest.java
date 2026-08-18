package com.smartbudget.service;

import com.smartbudget.dto.VoiceResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VoiceServiceTest {

    private TranscriptionService transcriptionService;
    private AiAssistantService aiAssistantService;
    private SpeechService speechService;
    private VoiceService service;

    @BeforeEach
    void setUp() {
        transcriptionService =
                mock(TranscriptionService.class);

        aiAssistantService =
                mock(AiAssistantService.class);

        speechService =
                mock(SpeechService.class);

        service =
                new VoiceService(
                        transcriptionService,
                        aiAssistantService,
                        speechService
                );
    }

    @Test
    void shouldExecuteVoicePipeline() {
        MultipartFile file =
                mock(MultipartFile.class);

        when(
            transcriptionService.transcribe(file)
        )
        .thenReturn(
            "Gastei R$ 45 no supermercado."
        );

        when(
            aiAssistantService.respond(
                "Gastei R$ 45 no supermercado."
            )
        )
        .thenReturn("Despesa registrada.");

        byte[] audio =
                new byte[] {1, 2, 3};

        when(
            speechService.synthesize(
                "Despesa registrada."
            )
        )
        .thenReturn(audio);

        VoiceResponse response =
                service.process(file);

        assertEquals(
                "Gastei R$ 45 no supermercado.",
                response.transcription()
        );

        assertEquals(
                "Despesa registrada.",
                response.response()
        );

        assertEquals(
                "audio/wav",
                response.audioMimeType()
        );

        assertEquals(
                Base64
                    .getEncoder()
                    .encodeToString(audio),
                response.audioBase64()
        );
    }
}