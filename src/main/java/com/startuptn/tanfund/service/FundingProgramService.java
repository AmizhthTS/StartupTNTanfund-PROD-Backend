package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.StartupPartnerListDTO;

public interface FundingProgramService {

	ResponseEntity<StartupPartnerListDTO> startupsList();

}