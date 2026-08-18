package com.smartbudget.controller;

import com.smartbudget.dto.SpeechRequest;
import com.smartbudget.dto.TranscriptionResponse;
import com.smartbudget.dto.VoiceResponse;

import com.smartbudget.service.SpeechService;
import com.smartbudget.service.TranscriptionService;
import com.smartbudget.service.VoiceService;

import jakarta.validation.Valid;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/voice")
public class VoiceController {

    private final TranscriptionService
            transcriptionService;

    private final VoiceService
            voiceService;

    private final SpeechService
            speechService;

    public VoiceController(
            TranscriptionService transcriptionService,
            VoiceService voiceService,
            SpeechService speechService
    ) {

        this.transcriptionService =
                transcriptionService;

        this.voiceService =
                voiceService;

        this.speechService =
                speechService;
    }

    @PostMapping(
        value = "/transcribe",
        consumes =
            MediaType.MULTIPART_FORM_DATA_VALUE,
        produces =
            MediaType.APPLICATION_JSON_VALUE
    )
    public TranscriptionResponse transcribe(

            @RequestPart("file")
            MultipartFile file
    ) {

        return new TranscriptionResponse(
                transcriptionService
                    .transcribe(file)
        );
    }

    @PostMapping(
        value = "/command",
        consumes =
            MediaType.MULTIPART_FORM_DATA_VALUE,
        produces =
            MediaType.APPLICATION_JSON_VALUE
    )
    public VoiceResponse command(

            @RequestPart("file")
            MultipartFile file
    ) {

        return voiceService
                .process(file);
    }

    @PostMapping(
        value = "/speech",
        consumes =
            MediaType.APPLICATION_JSON_VALUE,
        produces = "audio/wav"
    )
    public ResponseEntity<byte[]> speech(

            @Valid
            @RequestBody
            SpeechRequest request
    ) {

        byte[] wav =
                speechService
                    .synthesize(
                        request.text()
                    );

        ContentDisposition disposition =
                ContentDisposition
                    .attachment()
                    .filename(
                        "response.wav",
                        StandardCharsets.UTF_8
                    )
                    .build();

        return ResponseEntity
                .ok()
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    disposition.toString()
                )
                .contentType(
                    MediaType.parseMediaType(
                        "audio/wav"
                    )
                )
                .contentLength(
                    wav.length
                )
                .body(wav);
    }
}