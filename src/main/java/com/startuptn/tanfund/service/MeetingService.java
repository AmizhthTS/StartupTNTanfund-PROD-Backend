package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.ZoomMeetingDTO;

public interface MeetingService {

	ZoomMeetingDTO createToken();

	ResponseEntity<String> updateMeeting(String requestJson, String token, String meetingId);

	ResponseEntity<String> createMeeting(String key, long startupid, String requestJson);

	ResponseEntity<String> getMeeting(String meetingId, String key);

	ResponseEntity<String> deleteMeeting(String key, String meetingId);

	ResponseEntity<String> listMeeting(String key, long startupid);

	ResponseEntity<String> meetingRecordingsList(String key, long startupid);
}
