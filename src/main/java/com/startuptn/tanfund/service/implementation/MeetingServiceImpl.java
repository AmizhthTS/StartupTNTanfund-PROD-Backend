package com.startuptn.tanfund.service.implementation;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.ZoomMeetingDTO;
import com.startuptn.tanfund.entitymodel.MeetingLogModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UsersMeetingModel;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.MeetingLogRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.UsersMeetingRepository;
import com.startuptn.tanfund.service.MeetingService;
import com.startuptn.tanfund.util.ActivityUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;

@Service
@PropertySource("classpath:zoom.properties")
public class MeetingServiceImpl implements MeetingService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("#{${zoomapi}}")
	private String zoomapi;

	@Value("#{${clientid}}")
	private String clientid;

	@Value("#{${clientsecret}}")
	private String clientsecret;

	@Value("#{${granttype}}")
	private String granttype;

	@Value("#{${createmeeting}}")
	private String createmeeting;

	@Value("#{${deletemeeting}}")
	private String deletemeeting;

	@Value("#{${listmeeting}}")
	private String listmeeting;

	@Value("#{${listrecordings}}")
	private String listrecordings;

	@Value("#{${getmeeting}}")
	private String getmeeting;

	@Value("#{${updatemeeting}}")
	private String updatemeeting;

	@Value("#{${accountid}}")
	private String accountid;

	AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);

	@Autowired
	private MeetingLogRepository meetingLogRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UsersMeetingRepository usersMeetingRepository;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private ActivityUtil activityUtil;

	public ZoomMeetingDTO createToken() {
		ZoomMeetingDTO zoomMeetingDTO = new ZoomMeetingDTO();
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("token")
				.createdtimestamp(ZonedDateTime.now()).build();
		ResponseDTO responseDTO = new ResponseDTO();
		try {
			String auth = clientid + ":" + clientsecret;
			String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

			URI uri = new URI(zoomapi + "?grant_type=" + granttype + "&account_id=" + accountid);
			HttpClient client = HttpClient.newHttpClient();
			HttpRequest request = HttpRequest.newBuilder().uri(uri)
					.header("Content-Type", "application/x-www-form-urlencoded")
					.header("Authorization", "Basic " + encodedAuth).POST(BodyPublishers.noBody()).build();
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			if (response != null) {
				if (response.statusCode() == 200) {
					ObjectMapper mapper = new ObjectMapper();
					zoomMeetingDTO = mapper.readValue(response.body(), ZoomMeetingDTO.class);
					responseDTO.setResponseCode(response.statusCode());
					meetingLogModel.setStatus("Success");
					meetingLogModel.setMessage("Token created successfully");
				} else {
					responseDTO.setResponseCode(response.statusCode());
					responseDTO.setResponseStatus("Failed");
					meetingLogModel.setStatus("Failed");
					meetingLogModel.setMessage("Unable to create token due to code :: " + response.statusCode());
				}
			} else {
				meetingLogModel.setStatus("Failed");
				meetingLogModel.setMessage("Unable to create token due to empty response");
				responseDTO.setResponseCode(500);
				responseDTO.setResponseStatus("Failed");
			}
		} catch (Exception e) {
			responseDTO.setResponseCode(500);
			responseDTO.setResponseStatus("Failed");
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to create token due to :: " + e.getMessage());
			logger.error("Unable to Create Token :: " + e.getMessage());
		}
		zoomMeetingDTO.setResponse(responseDTO);
		meetingLogRepository.save(meetingLogModel);
		return zoomMeetingDTO;
	}

	public ResponseEntity<String> createMeeting(String key, long startupid, String requestJson) {

		JSONObject requestJsonObj = new JSONObject(requestJson);
		if (!requestJsonObj.has("start_time")) {
			throw new TanfundException("Invalid Start time");
		}
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
				.withZone(ZoneId.of("Asia/Calcutta"));
		ZonedDateTime zdt = ZonedDateTime.parse(requestJsonObj.getString("start_time").replace("Z", ""), formatter);
		requestJsonObj.remove("start_time");
		requestJsonObj.put("start_time", zdt);

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("create").request(requestJson)
				.createdtimestamp(ZonedDateTime.now()).build();
		String responseJson = "";
		try {
			String token = "";
			try {
				token = aesUtil.decrypt(key);
			} catch (Exception e) {
				throw new TanfundException("Invalid Key :: " + token);
			}
			URI uri = new URI(createmeeting);

			HttpClient client = HttpClient.newHttpClient();
			HttpRequest request = HttpRequest.newBuilder().uri(uri).header("Content-Type", "application/json")
					.header("Authorization", "Bearer " + token).POST(BodyPublishers.ofString(requestJson)).build();

			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			responseJson = response.body();
			if (response.statusCode() == 201) {
				meetingLogModel.setResponse(responseJson);
				JSONObject jsonElement = new JSONObject(responseJson);

				if (jsonElement.has("id")) {
					UsersMeetingModel usersMeetingModel = UsersMeetingModel.builder().userid(userModel.getId())
							.active(true).createdby(userModel.getUsername()).createdtimestamp(ZonedDateTime.now())
							.meetingid(jsonElement.get("id").toString()).startupid(startupid).build();

					if (requestJsonObj.has("schedulefor")) {
						usersMeetingModel.setSchedulefor(requestJsonObj.getString("schedulefor"));
					}
					if (jsonElement.has("join_url")) {
						usersMeetingModel.setJoinurl(jsonElement.getString("join_url"));
					}
					usersMeetingRepository.save(usersMeetingModel);
					activityUtil.userMeetingActivitySave(usersMeetingModel);

					String subject = "Invitation: " + requestJsonObj.getString("topic") + " @ ";

					DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("EEE dd MMM yyyy hh a");
					subject = subject + formatter2.format(zdt) + " (IST)";

					if (jsonElement.has("join_url")) {
						emailUtil.sendZoomMeetingLink("scst", userModel.getId(),
								requestJsonObj.getString("schedulefor"), subject, jsonElement.getString("join_url"));
					}
				}
				meetingLogModel.setStatus("Success");
				meetingLogModel.setMessage("Meeting created successfully");

			} else {
				meetingLogModel.setStatus("Failed");
				meetingLogModel.setMessage("Unable to create meeting due to code :: " + response.statusCode());
			}
		} catch (Exception e) {
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to create meeting :: " + e.getMessage());
			logger.error("Unable to Create Meeting due to :: " + e.getMessage());
		}
		meetingLogRepository.save(meetingLogModel);
		return new ResponseEntity<String>(responseJson, HttpStatus.CREATED);
	}

	public ResponseEntity<String> getMeeting(String meetingId, String key) {
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("get").request("" + meetingId)
				.createdtimestamp(ZonedDateTime.now()).build();
		String responseJson = "";
		try {
			String token = "";
			try {
				token = aesUtil.decrypt(key);
			} catch (Exception e) {
				throw new TanfundException("Invalid Key :: " + token);
			}
			if (token != null && !token.isEmpty()) {
				URI url = new URI(getmeeting + meetingId);

				HttpClient client = HttpClient.newHttpClient();
				HttpRequest request = HttpRequest.newBuilder().uri(url).header("Authorization", "Bearer " + token).GET()
						.build();

				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
				responseJson = response.body();
				if (response.statusCode() == 200) {

					JSONObject jsonElement = new JSONObject(responseJson);

					if (jsonElement.has("id")) {
						UsersMeetingModel usersMeetingModel = usersMeetingRepository
								.findByMeetingidAndActive(jsonElement.get("id").toString(), true);

						if (usersMeetingModel != null) {
							jsonElement.put("schedulefor", usersMeetingModel.getSchedulefor());
							responseJson = jsonElement.toString();
						}
					}

					meetingLogModel.setResponse(responseJson);
					meetingLogModel.setStatus("Success");
					meetingLogModel.setMessage("Meeting details retrieved successfully");
				} else {
					meetingLogModel.setStatus("Failed");
					meetingLogModel.setMessage("Unable to get meeting due to code:: " + response.statusCode());
				}
			}
		} catch (Exception e) {
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to get meeting details due to :: " + e.getMessage());
			logger.error("Unable to get meeting details :: " + e.getMessage());
		}
		meetingLogRepository.save(meetingLogModel);
		return new ResponseEntity<String>(responseJson, HttpStatus.OK);
	}

	public ResponseEntity<String> deleteMeeting(String key, String meetingId) {
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("delete").request(meetingId)
				.createdtimestamp(ZonedDateTime.now()).build();
		String responseJson = "";
		try {
			String token = "";
			try {
				token = aesUtil.decrypt(key);
			} catch (Exception e) {
				throw new TanfundException("Invalid Key :: " + token);
			}
			if (token != null && !token.isEmpty()) {
				URI uri = new URI(deletemeeting + meetingId);

				HttpClient client = HttpClient.newHttpClient();
				HttpRequest request = HttpRequest.newBuilder().uri(uri).header("Content-Type", "application/json")
						.header("Authorization", "Bearer " + token).DELETE().build();

				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

				if (response.statusCode() == 204) {

					UsersMeetingModel usersMeetingModel = usersMeetingRepository.findByMeetingidAndActive(meetingId,
							true);

					if (usersMeetingModel != null) {
						usersMeetingModel.setActive(false);
						usersMeetingModel.setModifiedby(jwtTokenUtil.getUserName());
						usersMeetingModel.setModifiedtimestamp(ZonedDateTime.now());
						usersMeetingRepository.save(usersMeetingModel);
					}

					responseJson = "Meeting deleted successfully";
					meetingLogModel.setResponse(responseJson);
					meetingLogModel.setStatus("Success");
					meetingLogModel.setMessage("Meeting deleted successfully");
				} else {
					responseJson = "Unable to delete meeting due to code :: " + response.statusCode();
					meetingLogModel.setStatus("Failed");
					meetingLogModel.setMessage("Unable to delete meeting due to code :: " + response.statusCode());
				}
			}
		} catch (Exception e) {
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to delete meeting due to :: " + e.getMessage());
			logger.error("Unable to Delete Meeting :: " + e.getMessage());
		}
		meetingLogRepository.save(meetingLogModel);
		return new ResponseEntity<String>(responseJson, HttpStatus.OK);
	}

	public ResponseEntity<String> listMeeting(String key, long startupid) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("list")
				.createdtimestamp(ZonedDateTime.now()).build();
		String responseJson = "";
		JSONObject responseJsonObjNew = new JSONObject();
		DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("EEE dd MMM yyyy hh a");
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
				.withZone(ZoneId.of("Asia/Calcutta"));
		try {
			String token = "";
			try {
				token = aesUtil.decrypt(key);
			} catch (Exception e) {
				throw new TanfundException("Invalid Key :: " + token);
			}
			if (token != null && !token.isEmpty()) {
				URI uri = new URI(listmeeting);

				HttpClient client = HttpClient.newHttpClient();
				HttpRequest request = HttpRequest.newBuilder().uri(uri).header("Authorization", "Bearer " + token).GET()
						.build();

				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
				responseJson = response.body();
				if (response.statusCode() == 200) {
					List<String> meetingIdList = usersMeetingRepository
							.getMeetingIdByUserIdAndStartupid(userModel.getId(), true, startupid);
					if (meetingIdList != null && meetingIdList.size() > 0) {
						JSONObject responseJsonObj = new JSONObject(responseJson);
						JSONArray meetingArrayNew = new JSONArray();
						if (responseJsonObj.has("meetings")) {
							JSONArray meetingArray = (JSONArray) responseJsonObj.get("meetings");
							if (meetingArray.length() > 0) {
								int i;
								for (i = 0; i < meetingArray.length(); i++) {
									JSONObject meetingObj = (JSONObject) meetingArray.get(i);
									if (meetingObj.has("id")) {
										for (String meetingId : meetingIdList) {
											if (meetingId.equals(meetingObj.get("id").toString())) {

												ZonedDateTime zdt = ZonedDateTime.parse(
														meetingObj.getString("start_time").replace("Z", ""), formatter);

												String subject = formatter2.format(zdt) + " (IST)";
												meetingObj.put("start_time", subject);
												meetingArrayNew.put(meetingObj);
												break;
											}
										}

									}
								}
							}
						}
						responseJsonObjNew.put("meetings", meetingArrayNew);
					}

					meetingLogModel.setResponse(responseJson);
					meetingLogModel.setStatus("Success");
					meetingLogModel.setMessage("Meeting list retrieved Successfully");

				} else {
					meetingLogModel.setStatus("Failed");
					meetingLogModel.setMessage("Unable to get meeting due to code :: " + response.statusCode());
				}
			}
		} catch (Exception e) {
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to list meeting due to :: " + e.getMessage());
			logger.error("Unable to List Meeting :: " + e.getMessage());
		}
		meetingLogRepository.save(meetingLogModel);
		return new ResponseEntity<String>(responseJsonObjNew.toString(), HttpStatus.OK);
	}

	public ResponseEntity<String> meetingRecordingsList(String key, long startupid) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("recording_list")
				.createdtimestamp(ZonedDateTime.now()).build();

		String responseJson = "";
		JSONObject responseJsonObjNew = new JSONObject();

		try {
			String token = "";
			try {
				token = aesUtil.decrypt(key);
			} catch (Exception e) {
				throw new TanfundException("Invalid Key :: " + token);
			}

			if (token != null && !token.isEmpty()) {
				// Use Zoom's Cloud Recordings API
				URI uri = new URI(listrecordings);

				HttpClient client = HttpClient.newHttpClient();
				HttpRequest request = HttpRequest.newBuilder().uri(uri).header("Authorization", "Bearer " + token).GET()
						.build();

				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
				responseJson = response.body();

				if (response.statusCode() == 200) {
					List<String> meetingIdList = usersMeetingRepository
							.getMeetingIdByUserIdAndStartupid(userModel.getId(), true, startupid);

					if (meetingIdList != null && !meetingIdList.isEmpty()) {
						JSONObject responseJsonObj = new JSONObject(responseJson);
						JSONArray filteredRecordingsArray = new JSONArray();

						if (responseJsonObj.has("meetings")) {
							JSONArray meetingsArray = responseJsonObj.getJSONArray("meetings");

							for (int i = 0; i < meetingsArray.length(); i++) {
								JSONObject meetingObj = meetingsArray.getJSONObject(i);
								String meetingId = meetingObj.optString("id", "");

								if (meetingIdList.contains(meetingId) && meetingObj.has("recording_files")) {
									JSONArray recordings = meetingObj.getJSONArray("recording_files");

									for (int j = 0; j < recordings.length(); j++) {
										JSONObject recordingObj = recordings.getJSONObject(j);
										JSONObject formattedRecording = new JSONObject();

										formattedRecording.put("meeting_id", meetingId);
										formattedRecording.put("file_type", recordingObj.optString("file_type", "N/A"));
										formattedRecording.put("download_url",
												recordingObj.optString("download_url", "N/A"));
										formattedRecording.put("recording_start",
												recordingObj.optString("recording_start", "N/A"));
										formattedRecording.put("recording_end",
												recordingObj.optString("recording_end", "N/A"));

										filteredRecordingsArray.put(formattedRecording);
									}
								}
							}
						}
						responseJsonObjNew.put("recordings", filteredRecordingsArray);
					}

					meetingLogModel.setResponse(responseJson);
					meetingLogModel.setStatus("Success");
					meetingLogModel.setMessage("Meeting recordings retrieved successfully");
				} else {
					meetingLogModel.setStatus("Failed");
					meetingLogModel.setMessage("Unable to get recordings due to code :: " + response.statusCode());
				}
			}
		} catch (Exception e) {
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to list recordings due to :: " + e.getMessage());
			logger.error("Unable to List Recordings :: " + e.getMessage());
		}

		meetingLogRepository.save(meetingLogModel);
		return new ResponseEntity<>(responseJsonObjNew.toString(), HttpStatus.OK);
	}

	public ResponseEntity<String> updateMeeting(String requestJson, String key, String meetingId) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		MeetingLogModel meetingLogModel = MeetingLogModel.builder().active(true).type("update").request(requestJson)
				.createdtimestamp(ZonedDateTime.now()).build();
		String responseJson = "";
		try {
			JSONObject requestJsonObj = new JSONObject(requestJson);
			if (!requestJsonObj.has("start_time")) {
				throw new TanfundException("Invalid Start time");
			}
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
					.withZone(ZoneId.of("Asia/Calcutta"));
			ZonedDateTime zdt = ZonedDateTime.parse(requestJsonObj.getString("start_time").replace("Z", ""), formatter);
			requestJsonObj.remove("start_time");
			requestJsonObj.put("start_time", zdt);
			String token = "";
			try {
				token = aesUtil.decrypt(key);
			} catch (Exception e) {
				throw new TanfundException("Invalid Key :: " + token);
			}
			if (token != null && !token.isEmpty()) {
				URI uri = new URI(updatemeeting + meetingId);

				HttpClient client = HttpClient.newHttpClient();
				HttpRequest request = HttpRequest.newBuilder().uri(uri).header("Content-Type", "application/json")
						.header("Authorization", "Bearer " + token)
						.method("PATCH", BodyPublishers.ofString(requestJson)).build();
				HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

				if (response.statusCode() == 204) {

					UsersMeetingModel usersMeetingModel = usersMeetingRepository.findByMeetingidAndActive(meetingId,
							true);

					if (usersMeetingModel != null) {
						if (requestJsonObj.has("schedulefor")) {
							usersMeetingModel.setSchedulefor(requestJsonObj.getString("schedulefor"));
						}
						usersMeetingModel.setModifiedby(jwtTokenUtil.getUserName());
						usersMeetingModel.setModifiedtimestamp(ZonedDateTime.now());
						usersMeetingRepository.save(usersMeetingModel);
						activityUtil.userMeetingActivitySave(usersMeetingModel);
						String subject = "Invitation Updated: " + requestJsonObj.getString("topic") + " @ ";

						DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("EEE dd MMM yyyy hh a");
						subject = subject + formatter2.format(zdt) + " (IST)";

						emailUtil.sendZoomMeetingLink("scst", userModel.getId(),
								requestJsonObj.getString("schedulefor"), subject, usersMeetingModel.getJoinurl());
					}

					responseJson = "Meeting updated successfully";
					meetingLogModel.setResponse(responseJson);
					meetingLogModel.setStatus("Success");
					meetingLogModel.setMessage("Meeting updated successfully");
				} else {
					responseJson = "Unable to update meeting due to code :: " + response.statusCode();
					meetingLogModel.setStatus("Failed");
					meetingLogModel.setMessage("Unable to update meeting due to code :: " + response.statusCode());
				}
			}
		} catch (Exception e) {
			meetingLogModel.setStatus("Failed");
			meetingLogModel.setMessage("Unable to update meeting due to :: " + e.getMessage());
			logger.error("Unable to Update Meeting :: " + e.getMessage());
		}
		meetingLogRepository.save(meetingLogModel);
		return new ResponseEntity<String>(responseJson, HttpStatus.OK);
	}

}
