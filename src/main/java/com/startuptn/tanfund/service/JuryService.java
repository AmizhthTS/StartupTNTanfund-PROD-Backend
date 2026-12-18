package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.StartupQuestionsListDTO;
import com.startuptn.tanfund.dto.StartupRoundsDTO;

public interface JuryService {

	ResponseEntity<StartupListDTO> tanseedStartupList(StartupListDTO startupListDTO);

	ResponseEntity<StartupListDTO> startupList(StartupListDTO startupListDTO);
	
	ResponseEntity<StartupGetDTO> startupGet(StartupDTO startupDTO);

	ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(StartupQuestionsListDTO startupQuestionsListDTO);
	
	ResponseEntity<StartupQuestionsListDTO> tanseedStartupRoundsGet(StartupQuestionsListDTO startupQuestionsListDTO);
	
	ResponseEntity<StartupRoundsDTO> startupRoundScoreSave(StartupRoundsDTO startupRoundsDTO);

	ResponseEntity<StartupQuestionsListDTO> startupRecommendSave(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<StartupQuestionsListDTO> startupMentorSave(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<StartupQuestionsListDTO> startupSubmit(long id);

	ResponseEntity<StartupRoundsDTO> startupScoreSave(StartupRoundsDTO startupRoundsDTO);

	ResponseEntity<ResponseDTO> startupAnswersSave(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<StartupQuestionsListDTO> getCurrentRoundV2(long startupid);

	ResponseEntity<ResponseDTO> saveCurrentRound(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<StartupListDTO> scstStartupList(StartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> startupAnswersSaveV2(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<StartupGetDTO> tanseedStartupGetV2(StartupDTO startupDTO);
}
