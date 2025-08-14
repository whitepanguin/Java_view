package com.koreait.detect.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class RestResultController {
    private final RestClient restClient;
    public RestResultController(RestClient restClient) { this.restClient = restClient; }

    @PostMapping(
            value = "/java_service",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> serviceRequest(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "progress_id", required = false) String progressId,
            @RequestParam(value = "preprocess", required = false, defaultValue = "0") String preprocess // ✅ 추가
    ) {
        try {
            ByteArrayResource filePart = new ByteArrayResource(file.getBytes()) {
                @Override public String getFilename() {
                    return file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload.bin";
                }
            };

            MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
            parts.add("file", filePart);
            if (progressId != null && !progressId.isBlank()) {
                parts.add("progress_id", progressId);
            }
            // ✅ 전처리 플래그 전달
            parts.add("preprocess", preprocess);

            var resp = restClient.post()
                    .uri("/detect")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(parts)
                    .retrieve()
                    .toEntity(String.class);

            return ResponseEntity.status(resp.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(resp.getBody());

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"error\":\"" + e.getMessage().replace("\"","\\\"") + "\"}");
        }
    }

}
