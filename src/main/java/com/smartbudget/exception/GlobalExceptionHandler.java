package com.smartbudget.exception;

import com.smartbudget.dto.ApiErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse>
    handleIllegalArgument(
            IllegalArgumentException exception
    ) {
        return response(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                List.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse>
    handleValidation(
            MethodArgumentNotValidException exception
    ) {
        List<String> details =
                exception
                    .getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(
                        error ->
                            error.getField() +
                            ": " +
                            error.getDefaultMessage()
                    )
                    .toList();

        return response(
                HttpStatus.BAD_REQUEST,
                "Dados de entrada invalidos.",
                details
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse>
    handleUnreadableBody(
            HttpMessageNotReadableException exception
    ) {
        return response(
                HttpStatus.BAD_REQUEST,
                "JSON invalido ou incompleto.",
                List.of()
        );
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiErrorResponse>
    handleMissingPart(
            MissingServletRequestPartException exception
    ) {
        return response(
                HttpStatus.BAD_REQUEST,
                "Parte obrigatoria ausente: " +
                exception.getRequestPartName(),
                List.of()
        );
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse>
    handleUploadSize(
            MaxUploadSizeExceededException exception
    ) {
        return response(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Arquivo de audio maior que o limite permitido.",
                List.of()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorResponse>
    handleIllegalState(
            IllegalStateException exception
    ) {
        if (isAiFailure(exception)) {
            return response(
                    HttpStatus.BAD_GATEWAY,
                    "Falha temporaria no provedor de IA.",
                    List.of()
            );
        }

        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Falha no processamento da requisicao.",
                List.of()
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiErrorResponse>
    handleRuntime(
            RuntimeException exception
    ) {
        if (isAiFailure(exception)) {
            return response(
                    HttpStatus.BAD_GATEWAY,
                    "Falha temporaria no provedor de IA.",
                    List.of()
            );
        }

        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno da aplicacao.",
                List.of()
        );
    }

    private boolean isAiFailure(
            Throwable throwable
    ) {
        Throwable current = throwable;

        while (current != null) {
            String className =
                    current
                        .getClass()
                        .getName();

            String message =
                    current.getMessage();

            if (
                className.startsWith("com.google.genai") ||
                className.startsWith("org.springframework.ai") ||
                (
                    message != null &&
                    (
                        message.contains("Gemini") ||
                        message.contains("generate content")
                    )
                )
            ) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }

    private ResponseEntity<ApiErrorResponse>
    response(
            HttpStatus status,
            String message,
            List<String> details
    ) {
        ApiErrorResponse body =
                new ApiErrorResponse(
                        Instant.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        details
                );

        return ResponseEntity
                .status(status)
                .body(body);
    }
}