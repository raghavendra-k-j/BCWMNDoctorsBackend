package sentia.aryamba.clinic_mgmt.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.appconfig.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.appconfig.ConfigStorageProperties;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/*@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class AppConfigController {*/

    @RestController
    @RequestMapping("/api/config")
    @RequiredArgsConstructor
    public class AppConfigController
    {
        private final ConfigStorageProperties configProps;
        private final ConfigService configService;

        @PostMapping("/save")
        public ResponseEntity<?> saveConfig(@RequestBody List<Map<String, Object>> input) {
            configService.updatePartialConfig(input);
            return ResponseEntity.ok("Configuration saved successfully!");
        }

        @GetMapping("/load")
        public ResponseEntity<?> loadConfig() {
            return ResponseEntity.ok(configService.loadConfig());
        }
    }

