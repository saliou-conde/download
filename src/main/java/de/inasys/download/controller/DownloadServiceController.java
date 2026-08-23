package de.inasys.download.controller;

import de.inasys.download.entities.BloodpressureResponseDto;
import de.inasys.download.helper.ExternalJsonService;
import de.inasys.download.service.DownloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/v1/download")
@RequiredArgsConstructor
@Slf4j
public class DownloadServiceController {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DownloadService downloadService;
    private final ExternalJsonService externalJsonService;

    @GetMapping("/bloodpressure/{id}")
    public ResponseEntity<BloodpressureResponseDto> download(@PathVariable("id") String id) {
        log.info("Received request to download blood pressure data");
        var response = downloadService.downloadBloodpressure(id);
        log.info("Successfully downloaded blood pressure data for ID: {}", response.id());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BloodpressureResponseDto> readExternalJson(@PathVariable("id") String id) throws IOException {
        log.info("Received request to read external JSON for ID: {}", id);
        var response = externalJsonService.readExternalJson(id, BloodpressureResponseDto.class);
        log.info("Successfully read external JSON for ID: {}", response.id());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/bloodpressure")
    public ResponseEntity<List<BloodpressureResponseDto>> downloadAll() {
        log.info("Start downloadAll()");
        var response = downloadService.downloadAllBloodpressure();
        log.info("End downloadAll()");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bloodpressure")
    public ResponseEntity<BloodpressureResponseDto> updateBloodpressure(@RequestBody BloodpressureResponseDto bloodpressureResponseDto) throws Exception {
        log.info("Sending request to update blood pressure data for ID: {}", bloodpressureResponseDto.id());
        downloadService.updateBloodpressure(bloodpressureResponseDto);
        log.info("Successfully updated blood pressure data for ID: {}", bloodpressureResponseDto.id());
        return ResponseEntity.ok(bloodpressureResponseDto);
    }

    @PostMapping("/bloodpressure/{id}")
    public ResponseEntity<String> uploadBloodPressure(@PathVariable String id,
                                                      @RequestBody BloodpressureResponseDto dto) throws IOException {
        Path path = Paths.get("/var/www/html/Blood-Pressure/" + id + ".json");
        Files.createDirectories(path.getParent());
        objectMapper.writeValue(path.toFile(), dto);
        log.info("File saved at: {}", path.toAbsolutePath());

        return ResponseEntity.ok("File uploaded: " + path.toAbsolutePath());
    }
}
