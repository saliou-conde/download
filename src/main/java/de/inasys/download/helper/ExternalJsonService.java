package de.inasys.download.helper;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class ExternalJsonService {

    @Value("${external.json.path}")
    private String externalFolderPath;

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    public <T> T readExternalJson(String fileName, Class<T> targetClass) throws IOException {
        String fullPath = "file:" + externalFolderPath + fileName;

        Resource resource = resourceLoader.getResource(fullPath);

        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, targetClass);
        }
    }

}
