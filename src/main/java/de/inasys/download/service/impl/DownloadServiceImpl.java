package de.inasys.download.service.impl;

import de.inasys.download.entities.BloodpressureResponseDto;
import de.inasys.download.service.DownloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DownloadServiceImpl implements DownloadService {

    @Value("${download.url}")
    private String tslUrl;
    private final WebClient webClient;

    @Override
    public BloodpressureResponseDto downloadBloodpressure(String id) {
        var url = tslUrl + "/" + id + ".json";
        log.info("Start downloading blood pressure data from URL: {}", url);
        var responseDto = webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(BloodpressureResponseDto.class)
                .block();
        assert responseDto != null;
        log.info("Finished downloading blood pressure data for ID: {}", responseDto.id());
        return responseDto;
    }

    @Override
    public List<BloodpressureResponseDto> downloadAllBloodpressure() {
        var url = tslUrl + "/blood-pressure-values.json";
        log.info("Start downloading all blood pressure data from URL: {}", url);
        var responseDtos = webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(BloodpressureResponseDto.class)
                .collectList()
                .block();
        assert responseDtos != null;
        log.info("Finished downloading all blood pressure data, total entries: {}", responseDtos.size());
        return responseDtos;
    }

    @Override
    public void updateBloodpressure(BloodpressureResponseDto dto) {
        var url = tslUrl +"/"+ dto.id()+".json";
        log.info("Start uploading blood pressure data to URL: {}", url);

        webClient.post()
                .uri(url)
                .bodyValue(dto)
                .retrieve()
                .toBodilessEntity()
                .block();

        log.info("Upload finished for id {}", dto.id());
    }

}
