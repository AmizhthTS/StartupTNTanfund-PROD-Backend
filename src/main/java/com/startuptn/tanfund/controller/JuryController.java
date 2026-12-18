package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.StartupQuestionsListDTO;
import com.startuptn.tanfund.dto.StartupRoundsDTO;
import com.startuptn.tanfund.service.JuryService;

@RestController
@RequestMapping(value = "/jury")
public class JuryController {

	@Autowired
	private JuryService juryService;

	// TANSEED, TANFUND
	@PostMapping(value = "/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> startupList(@RequestBody StartupListDTO startupListDTO) {
		return juryService.startupList(startupListDTO);
	}

	// TANSEED
	@PostMapping(value = "/tanseed/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> tanseedStartupList(@RequestBody StartupListDTO startupListDTO) {
		return juryService.tanseedStartupList(startupListDTO);
	}

	// SCST
	@PostMapping(value = "scst/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstStartupList(@RequestBody StartupListDTO startupListDTO) {
		return juryService.scstStartupList(startupListDTO);
	}

	// TANSEED, TANFUND, SCST
	@PostMapping(value = "/startup/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> startupGet(@RequestBody StartupDTO startupDTO) {
		return juryService.startupGet(startupDTO);
	}

	// TANSEED
	@PostMapping(value = "/tanseed/startup/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> tanseedStartupGet(@RequestBody StartupDTO startupDTO) {
		return juryService.tanseedStartupGetV2(startupDTO);
	}

	//  TANFUND, SCST
	@PostMapping(value = "/startup/rounds/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return juryService.startupRoundsGet(startupQuestionsListDTO);
	}
	
     //  TANSEED
	@PostMapping(value = "/tanseed/startup/rounds/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> tanseedStartupRoundsGet(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return juryService.tanseedStartupRoundsGet(startupQuestionsListDTO);
	}

	// TANSEED and TANFUND
	@PostMapping(value = "/startup/recommend/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> startupRecommendSave(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return juryService.startupRecommendSave(startupQuestionsListDTO);
	}

	// TANSEED and TANFUND
	@PostMapping(value = "/startup/mentorthestartup/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> startupMentorSave(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return juryService.startupMentorSave(startupQuestionsListDTO);
	}

	// TANSEED and TANFUND
	@GetMapping(value = "/startup/rounds/getcurrentround", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> getCurrentRound(@RequestParam long startupid) {
		return juryService.getCurrentRoundV2(startupid);
	}

	// TANSEED and TANFUND
	@PostMapping(value = "/startup/round/answers/savecurrentround", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> saveCurrentRound(@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return juryService.saveCurrentRound(startupQuestionsListDTO);
	}

	// SCST
	@PostMapping(value = "/startup/round/answers/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupAnswersSave(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return juryService.startupAnswersSaveV2(startupQuestionsListDTO);
	}

	// Not Used
	@PostMapping(value = "/startup/round/score/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupRoundsDTO> startupRoundScoreSave(@RequestBody StartupRoundsDTO startupRoundsDTO) {
		return juryService.startupRoundScoreSave(startupRoundsDTO);
	}

	// Not Used
	@PostMapping(value = "/startup/score/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupRoundsDTO> startupScoreSave(@RequestBody StartupRoundsDTO startupRoundsDTO) {
		return juryService.startupScoreSave(startupRoundsDTO);
	}

	// Not Used
	@GetMapping(value = "/startup/submit", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> startupSubmit(@RequestParam long id) {
		return juryService.startupSubmit(id);
	}
}