package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupEvaluationStatusDTO;
import com.startuptn.tanfund.dto.StartupStatusDTO;
import com.startuptn.tanfund.dto.startup.fdd.FDDPriorityDocumentsDTO;
import com.startuptn.tanfund.dto.startup.fdd.StartupFddSection1DTO;
import com.startuptn.tanfund.dto.startup.fdd.StartupFddSection2DTO;

public interface StartupFDDService {
	ResponseEntity<ResponseDTO> prioritydocumentssave(FDDPriorityDocumentsDTO fDDPriorityDocumentsDTO);

	ResponseEntity<FDDPriorityDocumentsDTO> prioritydocumentsGet();

	ResponseEntity<ResponseDTO> startupFddSection1Save(StartupFddSection1DTO startupFddSection1DTO);

	ResponseEntity<StartupFddSection1DTO> startupFddSection1Get();

	ResponseEntity<ResponseDTO> startupFddSection2Save(StartupFddSection2DTO startupFddSection2DTO);

	ResponseEntity<StartupFddSection2DTO> startupFddSection2Get();

	ResponseEntity<StartupStatusDTO> startupClarificationStatusGetV2(Long id);

	ResponseEntity<StartupEvaluationStatusDTO> startupClarificationEvaluationStatusGet(StartupEvaluationStatusDTO startupEvaluationStatusDTO);
}