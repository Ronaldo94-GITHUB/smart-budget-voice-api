package com.smartbudget.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class TranscriptionService {

    private static final long MAX_AUDIO_BYTES =
            14L * 1024L * 1024L;

    private static final Set<String>
            SUPPORTED_MIME_TYPES =
            Set.of(
                    "audio/wav",
                    "audio/mp3",
                    "audio/aiff",
                    "audio/aac",
                    "audio/ogg",
                    "audio/flac"
            );

    private static final Map<String, String>
            EXTENSION_TO_MIME =
            Map.of(
                    "wav",
                    "audio/wav",
                    "mp3",
                    "audio/mp3",
                    "aiff",
                    "audio/aiff",
                    "aac",
                    "audio/aac",
                    "ogg",
                    "audio/ogg",
                    "flac",
                    "audio/flac"
            );

    private final GeminiAudioClient client;

    public TranscriptionService(
            GeminiAudioClient client
    ) {
        this.client = client;
    }

    public String transcribe(
            MultipartFile file
    ) {

        validate(file);

        String mimeType =
                resolveMimeType(file);

        try {

            return client.transcribe(
                    file.getBytes(),
                    mimeType
            );

        }
        catch (IOException exception) {

            throw new IllegalStateException(
                    "Falha ao ler arquivo de audio.",
                    exception
            );
        }
    }

    private void validate(
            MultipartFile file
    ) {

        if (
            file == null ||
            file.isEmpty()
        ) {
            throw new IllegalArgumentException(
                    "Arquivo de audio obrigatorio."
            );
        }

        if (
            file.getSize() >
            MAX_AUDIO_BYTES
        ) {
            throw new IllegalArgumentException(
                    "Audio muito grande. " +
                    "Use arquivo de ate 14 MB."
            );
        }

        String mimeType =
                resolveMimeType(file);

        if (
            !SUPPORTED_MIME_TYPES.contains(
                    mimeType
            )
        ) {
            throw new IllegalArgumentException(
                    "Formato de audio nao suportado: " +
                    mimeType
            );
        }
    }

    private String resolveMimeType(
            MultipartFile file
    ) {

        String contentType =
                file.getContentType();

        if (
            contentType != null &&
            !contentType.isBlank() &&
            !contentType.equals(
                    "application/octet-stream"
            )
        ) {

            String normalized =
                    contentType
                        .toLowerCase(
                            Locale.ROOT
                        )
                        .split(";")[0]
                        .trim();

            if (
                normalized.equals(
                    "audio/mpeg"
                )
            ) {
                return "audio/mp3";
            }

            if (
                normalized.equals(
                    "audio/x-wav"
                )
            ) {
                return "audio/wav";
            }

            return normalized;
        }

        String filename =
                file.getOriginalFilename();

        if (
            filename == null ||
            !filename.contains(".")
        ) {
            throw new IllegalArgumentException(
                    "Nao foi possivel identificar " +
                    "o formato do audio."
            );
        }

        String extension =
                filename
                    .substring(
                        filename.lastIndexOf('.') + 1
                    )
                    .toLowerCase(
                        Locale.ROOT
                    );

        String detected =
                EXTENSION_TO_MIME.get(
                        extension
                );

        if (detected == null) {
            throw new IllegalArgumentException(
                    "Extensao de audio nao suportada: " +
                    extension
            );
        }

        return detected;
    }
}