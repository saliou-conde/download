package de.inasys.download.service;

import de.inasys.download.entities.BloodpressureResponseDto;

import java.util.List;

public interface DownloadService {

    BloodpressureResponseDto downloadBloodpressure(String id);

    List<BloodpressureResponseDto> downloadAllBloodpressure();

    void updateBloodpressure(BloodpressureResponseDto bloodpressureResponseDto);
}
