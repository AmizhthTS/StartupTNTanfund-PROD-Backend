package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.DocumentRoomDTO;
import com.startuptn.tanfund.dto.DocumentRoomPageDTO;
import com.startuptn.tanfund.dto.ResponseDTO;

public interface DocumentRoomService {
	
	ResponseEntity<ResponseDTO> save(DocumentRoomDTO documentRoomDTO);

	ResponseEntity<DocumentRoomPageDTO> scstDocumentRoomDetailsList(DocumentRoomPageDTO documentRoomPageDTO);

	ResponseEntity<DocumentRoomDTO> notification();

	ResponseEntity<DocumentRoomDTO> startupnameget(DocumentRoomDTO startupListDTO);
}
