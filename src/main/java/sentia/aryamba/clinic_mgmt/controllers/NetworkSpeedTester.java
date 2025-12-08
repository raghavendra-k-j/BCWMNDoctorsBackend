package sentia.aryamba.clinic_mgmt.controllers;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/network-speed")
@CrossOrigin(origins = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS})
public class NetworkSpeedTester {

    private static final int MAX_SIZE = 100 * 1024 * 1024; // 100 MB
    private static final int CHUNK_SIZE = 8192;
    private static final String DEFAULT_SIZE = "10485760"; // 10 MB

    @PostMapping("/upload-test")
    public ResponseEntity<Map<String, Object>> uploadTest(InputStream inputStream) throws IOException {
        long size = 0;
        byte[] buffer = new byte[CHUNK_SIZE];
        int bytesRead;
        
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            size += bytesRead;
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("size", size);
        response.put("timestamp", System.currentTimeMillis() / 1000);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/download-test")
    public ResponseEntity<StreamingResponseBody> downloadTest(
            @RequestParam(value = "size", required = false, defaultValue = DEFAULT_SIZE) int size) {
        
        final int downloadSize = Math.min(Math.max(size, 1), MAX_SIZE);
        
        StreamingResponseBody stream = outputStream -> {
            Random random = new Random();
            byte[] buffer = new byte[CHUNK_SIZE];
            int remaining = downloadSize;
            
            while (remaining > 0) {
                int toWrite = Math.min(CHUNK_SIZE, remaining);
                random.nextBytes(buffer);
                outputStream.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
            outputStream.flush();
        };

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentLength(downloadSize);
        headers.set("X-Content-Size", String.valueOf(downloadSize));
        headers.set("X-Timestamp", String.valueOf(System.currentTimeMillis() / 1000));

        return ResponseEntity.ok()
                .headers(headers)
                .body(stream);
    }
}
