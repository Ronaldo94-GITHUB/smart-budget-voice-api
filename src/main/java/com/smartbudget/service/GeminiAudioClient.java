package com.smartbudget.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GeminiAudioClient {

    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com";

    private static final int SAMPLE_RATE = 24000;
    private static final int CHANNELS = 1;
    private static final int BITS_PER_SAMPLE = 16;

    private final RestClient restClient;
    private final String audioModel;
    private final String ttsModel;
    private final String ttsVoice;

    public GeminiAudioClient(
            @Value(
                "${spring.ai.google.genai.api-key}"
            )
            String apiKey,

            @Value(
                "${app.gemini.audio-model:gemini-3.7-flash}"
            )
            String audioModel,

            @Value(
                "${app.gemini.tts-model:gemini-3.1-flash-tts-preview}"
            )
            String ttsModel,

            @Value(
                "${app.gemini.tts-voice:Kore}"
            )
            String ttsVoice
    ) {

        if (
            apiKey == null ||
            apiKey.isBlank()
        ) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY nao configurada."
            );
        }

        this.audioModel = audioModel;
        this.ttsModel = ttsModel;
        this.ttsVoice = ttsVoice;

        this.restClient =
                RestClient
                    .builder()
                    .baseUrl(BASE_URL)
                    .defaultHeader(
                            "x-goog-api-key",
                            apiKey
                    )
                    .build();
    }

    public String transcribe(
            byte[] audio,
            String mimeType
    ) {

        String base64 =
                Base64
                    .getEncoder()
                    .encodeToString(audio);

        Map<String, Object> inlineData =
                new LinkedHashMap<>();

        inlineData.put(
                "mimeType",
                mimeType
        );

        inlineData.put(
                "data",
                base64
        );

        Map<String, Object> audioPart =
                new LinkedHashMap<>();

        audioPart.put(
                "inlineData",
                inlineData
        );

        Map<String, Object> textPart =
                new LinkedHashMap<>();

        textPart.put(
                "text",
                """
                Transcreva exatamente a fala deste audio.

                Retorne somente o texto falado.
                Nao explique.
                Nao use Markdown.
                Preserve valores monetarios.
                Use portugues do Brasil quando a fala estiver em portugues.
                """
        );

        Map<String, Object> content =
                new LinkedHashMap<>();

        content.put(
                "parts",
                List.of(
                        textPart,
                        audioPart
                )
        );

        Map<String, Object> payload =
                new LinkedHashMap<>();

        payload.put(
                "contents",
                List.of(content)
        );

        Map<?, ?> response =
                generateContent(
                        audioModel,
                        payload
                );

        return extractFirstText(
                response
        );
    }

    public byte[] synthesize(
            String text
    ) {

        Map<String, Object> textPart =
                new LinkedHashMap<>();

        textPart.put(
                "text",
                """
                Fale em portugues do Brasil,
                de forma natural, clara e amigavel.

                """ + text
        );

        Map<String, Object> content =
                new LinkedHashMap<>();

        content.put(
                "parts",
                List.of(textPart)
        );

        Map<String, Object> prebuiltVoiceConfig =
                new LinkedHashMap<>();

        prebuiltVoiceConfig.put(
                "voiceName",
                ttsVoice
        );

        Map<String, Object> voiceConfig =
                new LinkedHashMap<>();

        voiceConfig.put(
                "prebuiltVoiceConfig",
                prebuiltVoiceConfig
        );

        Map<String, Object> speechConfig =
                new LinkedHashMap<>();

        speechConfig.put(
                "voiceConfig",
                voiceConfig
        );

        Map<String, Object> generationConfig =
                new LinkedHashMap<>();

        generationConfig.put(
                "responseModalities",
                List.of("AUDIO")
        );

        generationConfig.put(
                "speechConfig",
                speechConfig
        );

        Map<String, Object> payload =
                new LinkedHashMap<>();

        payload.put(
                "contents",
                List.of(content)
        );

        payload.put(
                "generationConfig",
                generationConfig
        );

        Map<?, ?> response =
                generateContent(
                        ttsModel,
                        payload
                );

        String base64Audio =
                extractAudioData(
                        response
                );

        byte[] pcm =
                Base64
                    .getDecoder()
                    .decode(
                        base64Audio
                    );

        return pcmToWav(
                pcm
        );
    }

    private Map<?, ?> generateContent(
            String model,
            Map<String, Object> payload
    ) {

        final int maxAttempts = 4;

        long delayMillis = 1000L;

        for (
                int attempt = 1;
                attempt <= maxAttempts;
                attempt++
        ) {

            try {

                Map<?, ?> response =
                        restClient
                            .post()
                            .uri(
                                "/v1beta/models/{model}:generateContent",
                                model
                            )
                            .contentType(
                                MediaType.APPLICATION_JSON
                            )
                            .body(payload)
                            .retrieve()
                            .body(Map.class);

                if (response == null) {
                    throw new IllegalStateException(
                            "Resposta vazia da Gemini API."
                    );
                }

                return response;

            }
            catch (
                RestClientResponseException exception
            ) {

                int status =
                        exception
                            .getStatusCode()
                            .value();

                boolean retryable =
                        status == 429 ||
                        status == 503;

                if (
                    retryable &&
                    attempt < maxAttempts
                ) {

                    try {

                        Thread.sleep(
                                delayMillis
                        );

                    }
                    catch (
                        InterruptedException interrupted
                    ) {

                        Thread
                            .currentThread()
                            .interrupt();

                        throw new IllegalStateException(
                                "Retry da Gemini foi interrompido.",
                                interrupted
                        );
                    }

                    delayMillis *= 2;

                    continue;
                }

                throw new IllegalStateException(
                        "Gemini API retornou HTTP " +
                        exception.getStatusCode() +
                        " apos " +
                        attempt +
                        " tentativa(s): " +
                        exception.getResponseBodyAsString(),
                        exception
                );
            }
        }

        throw new IllegalStateException(
                "Gemini API indisponivel apos retries."
        );
    }

    private String extractFirstText(
            Map<?, ?> response
    ) {

        List<?> parts =
                extractParts(
                        response
                );

        for (Object partObject : parts) {

            if (
                partObject instanceof Map<?, ?> part
            ) {

                Object text =
                        part.get("text");

                if (
                    text instanceof String value &&
                    !value.isBlank()
                ) {
                    return value.trim();
                }
            }
        }

        throw new IllegalStateException(
                "Gemini nao retornou transcricao."
        );
    }

    private String extractAudioData(
            Map<?, ?> response
    ) {

        List<?> parts =
                extractParts(
                        response
                );

        for (Object partObject : parts) {

            if (
                !(partObject instanceof Map<?, ?> part)
            ) {
                continue;
            }

            Object inlineObject =
                    part.get(
                        "inlineData"
                    );

            if (inlineObject == null) {
                inlineObject =
                        part.get(
                            "inline_data"
                        );
            }

            if (
                inlineObject instanceof Map<?, ?> inlineData
            ) {

                Object data =
                        inlineData.get(
                                "data"
                        );

                if (
                    data instanceof String value &&
                    !value.isBlank()
                ) {
                    return value;
                }
            }
        }

        throw new IllegalStateException(
                "Gemini TTS nao retornou audio."
        );
    }

    private List<?> extractParts(
            Map<?, ?> response
    ) {

        Object candidatesObject =
                response.get(
                        "candidates"
                );

        if (
            !(candidatesObject instanceof List<?> candidates) ||
            candidates.isEmpty()
        ) {
            throw new IllegalStateException(
                    "Resposta Gemini sem candidates."
            );
        }

        Object candidateObject =
                candidates.get(0);

        if (
            !(candidateObject instanceof Map<?, ?> candidate)
        ) {
            throw new IllegalStateException(
                    "Candidate Gemini invalido."
            );
        }

        Object contentObject =
                candidate.get(
                        "content"
                );

        if (
            !(contentObject instanceof Map<?, ?> content)
        ) {
            throw new IllegalStateException(
                    "Resposta Gemini sem content."
            );
        }

        Object partsObject =
                content.get(
                        "parts"
                );

        if (
            !(partsObject instanceof List<?> parts) ||
            parts.isEmpty()
        ) {
            throw new IllegalStateException(
                    "Resposta Gemini sem parts."
            );
        }

        return parts;
    }

    private byte[] pcmToWav(
            byte[] pcm
    ) {

        int byteRate =
                SAMPLE_RATE *
                CHANNELS *
                BITS_PER_SAMPLE /
                8;

        int blockAlign =
                CHANNELS *
                BITS_PER_SAMPLE /
                8;

        ByteArrayOutputStream output =
                new ByteArrayOutputStream(
                        pcm.length + 44
                );

        writeAscii(
                output,
                "RIFF"
        );

        writeIntLE(
                output,
                36 + pcm.length
        );

        writeAscii(
                output,
                "WAVE"
        );

        writeAscii(
                output,
                "fmt "
        );

        writeIntLE(
                output,
                16
        );

        writeShortLE(
                output,
                1
        );

        writeShortLE(
                output,
                CHANNELS
        );

        writeIntLE(
                output,
                SAMPLE_RATE
        );

        writeIntLE(
                output,
                byteRate
        );

        writeShortLE(
                output,
                blockAlign
        );

        writeShortLE(
                output,
                BITS_PER_SAMPLE
        );

        writeAscii(
                output,
                "data"
        );

        writeIntLE(
                output,
                pcm.length
        );

        output.writeBytes(
                pcm
        );

        return output.toByteArray();
    }

    private void writeAscii(
            ByteArrayOutputStream output,
            String value
    ) {

        output.writeBytes(
                value.getBytes(
                        java.nio.charset.StandardCharsets.US_ASCII
                )
        );
    }

    private void writeIntLE(
            ByteArrayOutputStream output,
            int value
    ) {

        output.write(
                value & 0xff
        );

        output.write(
                (value >> 8) & 0xff
        );

        output.write(
                (value >> 16) & 0xff
        );

        output.write(
                (value >> 24) & 0xff
        );
    }

    private void writeShortLE(
            ByteArrayOutputStream output,
            int value
    ) {

        output.write(
                value & 0xff
        );

        output.write(
                (value >> 8) & 0xff
        );
    }
}