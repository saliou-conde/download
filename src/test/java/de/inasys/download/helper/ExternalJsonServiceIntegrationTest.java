package de.inasys.download.helper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ExternalJsonServiceIntegrationTest {

    @Autowired
    private ExternalJsonService externalJsonService;

    @TempDir
    Path tempFolder;

    @Test
    void readExternalJson_shouldSuccessfullyReadJsonFileViaSpringContext() throws Exception {
        // Setzt das private Feld @Value("${external.json.path}") auf den Temp-Ordner
        ReflectionTestUtils.setField(externalJsonService, "externalFolderPath", tempFolder.toAbsolutePath().toString());

        // Ordnerstruktur frontend/src/resources anlegen
        Path resourceDir = tempFolder.resolve(Path.of("frontend", "src", "resources"));
        Files.createDirectories(resourceDir);

        String jsonContent = """
                {
                  "spring": {
                    "application": {
                      "name": "bloodpressure-service"
                    }
                  },
                  "server": {
                    "port": 9999
                  }
                }
                """;
        Files.writeString(resourceDir.resolve("application.json"), jsonContent);

        Map<?, ?> result = externalJsonService.readExternalJson(
                "/frontend/src/resources/application.json",
                Map.class
        );

        // Assert
        assertThat(result).isNotNull();

        Map<?, ?> serverMap = (Map<?, ?>) result.get("server");
        var port = serverMap.get("port");
        assertThat(port).isNotNull().isEqualTo(9999);

        Map<?, ?> springMap = (Map<?, ?>) result.get("spring");
        Map<?, ?> appMap = (Map<?, ?>) springMap.get("application");
        var appName = appMap.get("name");
        assertThat(appName).isNotNull().isEqualTo("bloodpressure-service");
    }
}