package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.DocumentRoomDTO;
import com.startuptn.tanfund.dto.DocumentRoomPageDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.service.DocumentRoomService;

@RestController
@RequestMapping(value = "/document/room")
public class DocumentRoomController {
	@Autowired
	private DocumentRoomService documentRoomService;

	@PostMapping(value = "/request/reponse/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> save(@RequestBody DocumentRoomDTO startupListDTO) {
		return documentRoomService.save(startupListDTO);
	}

	@PostMapping(value = "/details/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<DocumentRoomPageDTO> scstDocumentRoomDetailsList(@RequestBody DocumentRoomPageDTO documentRoomPageDTO) {
		return documentRoomService.scstDocumentRoomDetailsList(documentRoomPageDTO);
	}
	
	@GetMapping(value = "/notification/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<DocumentRoomDTO> notificationlist() {
		return documentRoomService.notification();
	}
	
	@PostMapping(value = "/email/startupname/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<DocumentRoomDTO> startupnameget(@RequestBody DocumentRoomDTO startupListDTO) {
		return documentRoomService.startupnameget(startupListDTO);
	}
	
	
}
