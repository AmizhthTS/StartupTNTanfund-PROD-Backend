package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.ZoomMeetingDTO;
import com.startuptn.tanfund.service.MeetingService;

@RestController
public class MeetingController {

	@Autowired
	private MeetingService meetingService;

	@PostMapping(value = "/create/token")
	public ResponseEntity<ZoomMeetingDTO> createToken() {
		ZoomMeetingDTO zoomMeetingDTO = new ZoomMeetingDTO();
		zoomMeetingDTO = meetingService.createToken();
		if (zoomMeetingDTO.getResponse().getResponseCode() == 200) {
			return new ResponseEntity<ZoomMeetingDTO>(zoomMeetingDTO, HttpStatus.OK);
		} else {
			HttpStatus httpStatus = HttpStatus.resolve(zoomMeetingDTO.getResponse().getResponseCode());
			return new ResponseEntity<ZoomMeetingDTO>(zoomMeetingDTO, httpStatus);
		}
	}

	@PostMapping(value = "/update/meeting", produces = { "application/json" }, consumes = "application/json")
	public ResponseEntity<String> updateMeeting(@RequestBody String requestJson, @RequestHeader("key") String key,
			@RequestHeader("meetingId") String meetingId) {
		return meetingService.updateMeeting(requestJson, key, meetingId);
	}

	@PostMapping(value = "/create/meeting", produces = { "application/json" }, consumes = "application/json")
	public ResponseEntity<String> createMeeting(@RequestHeader("key") String key,
			@RequestHeader("startupid") long startupid, @RequestBody String requestBody) {
		return meetingService.createMeeting(key, startupid, requestBody);
	}

	@GetMapping(value = "/get/meeting", produces = { "application/json" })
	public ResponseEntity<String> getMeetingdetailsV2(@RequestParam("meetingId") String meetingid,
			@RequestHeader("key") String key) {
		return meetingService.getMeeting(meetingid, key);
	}

	@DeleteMapping(value = "/delete/meeting", produces = { "application/json" })
	public ResponseEntity<String> deletemeeting(@RequestHeader("key") String key,
			@RequestParam("meetingId") String meetingId) {
		return meetingService.deleteMeeting(key, meetingId);
	}

	@PostMapping(value = "/list/meeting", produces = { "application/json" })
	public ResponseEntity<String> listMeeting(@RequestHeader("key") String key,
			@RequestHeader("startupid") long startupid) {
		return meetingService.listMeeting(key, startupid);
	}

	@PostMapping(value = "/list/meeting/recordings", produces = { "application/json" })
	public ResponseEntity<String> meetingRecordingsList(@RequestHeader("key") String key,
			@RequestHeader("startupid") long startupid) {
		return meetingService.meetingRecordingsList(key, startupid);
	}
}
