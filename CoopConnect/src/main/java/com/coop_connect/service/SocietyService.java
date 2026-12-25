package com.coop_connect.service;

import java.util.List;

import com.coop_connect.dtos.PendingSocietyResponseDto;
import com.coop_connect.dtos.SocietyRegisterRequest;

public interface SocietyService {

    String registerSociety(SocietyRegisterRequest request);

    List<PendingSocietyResponseDto> getPendingSocieties(Long federationId);

    String approveSociety(Long societyId, Long federationId);

    String rejectSociety(Long societyId, Long federationId);
}