package de.inasys.download.helper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalJsonService {

    @Value("${external.json.path}")
    private String externalFolderPath;

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    public <T> T readExternalJson(String fileName, Class<T> targetClass) throws IOException {
        // Path.of verbindet Ordner und Dateiname automatisch mit einem sauberen Pfadtrenner
        Path path = Path.of(externalFolderPath, fileName).normalize();
        log.info("Reading external JSON file from path: {}", path.toUri());

        // Konvertiert den Pfad sauber in eine file:/ URI
        Resource resource = resourceLoader.getResource(path.toUri().toString());

        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, targetClass);
        }
    }

}
