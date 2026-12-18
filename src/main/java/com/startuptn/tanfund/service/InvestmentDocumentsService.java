package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.InvestmentCPDocumentsDTO;
import com.startuptn.tanfund.dto.InvestmentCSDocumentsDTO;
import com.startuptn.tanfund.dto.ResponseDTO;

public interface InvestmentDocumentsService {

	ResponseEntity<ResponseDTO> cpSave(InvestmentCPDocumentsDTO investmentCPDocumentsDTO);
	
	ResponseEntity<InvestmentCPDocumentsDTO> cpGet();
	
	ResponseEntity<ResponseDTO> csSave(InvestmentCSDocumentsDTO investmentCSDocumentsDTO);
	
	ResponseEntity<InvestmentCSDocumentsDTO> csGet();
}
