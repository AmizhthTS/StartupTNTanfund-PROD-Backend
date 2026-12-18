package com.startuptn.tanfund.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.AdminRemarksPageDTO;
import com.startuptn.tanfund.dto.ClarificationDTO;
import com.startuptn.tanfund.dto.ClarificationListDTO;
import com.startuptn.tanfund.dto.FundingProgramListDTO;
import com.startuptn.tanfund.dto.JuryAssignDTO;
import com.startuptn.tanfund.dto.JuryStatusDTO;
import com.startuptn.tanfund.dto.PanelRoundJuryDTO;
import com.startuptn.tanfund.dto.PanelRoundQuestionTemplateListDTO;
import com.startuptn.tanfund.dto.PanelRoundStartDTO;
import com.startuptn.tanfund.dto.PanelRoundsDTO;
import com.startuptn.tanfund.dto.PanelRoundsListDTO;
import com.startuptn.tanfund.dto.PartnersListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupChronologyDTO;
import com.startuptn.tanfund.dto.StartupCurrentStageDTO;
import com.startuptn.tanfund.dto.StartupCurrentStagePageDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.StartupPartnerDTO;
import com.startuptn.tanfund.dto.StartupPartnerListDTO;
import com.startuptn.tanfund.dto.StartupQuestionsListDTO;
import com.startuptn.tanfund.dto.StartupScoreDTO;
import com.startuptn.tanfund.dto.startup.ExportStartupApplicationDTO;
import com.startuptn.tanfund.dto.startup.SCSTStartupListDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.dto.startup.StartupEditUserDTO;
import com.startuptn.tanfund.service.PartnerService;

@RestController
@RequestMapping(value = "/partner")
public class PartnerController {

	@Autowired
	private PartnerService partnerService;

	@GetMapping(value = "/fundprograms", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<FundingProgramListDTO> fundProgramList() {
		return partnerService.fundProgramListv2();
	}

	@GetMapping(value = "/startups/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupPartnerListDTO> startupsList(@RequestParam String searchString) {
		return partnerService.startupsList(searchString);
	}

	@PostMapping(value = "/scst/startups/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstStartupsList(@RequestBody StartupListDTO startupListDTO) {
		return partnerService.scstStartupsList(startupListDTO);
	}

	@GetMapping(value = "/startups/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> startupGet(@RequestParam long id) {
		return partnerService.startupGet(id);
	}

	@GetMapping(value = "/scstadmin/startups/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> scstadminStartupGet(@RequestParam long id,
			@RequestParam long partnerOrInvestorId) {
		return partnerService.scstadminStartupGet(id, partnerOrInvestorId);
	}

	@PostMapping(value = "/panelround/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> panelRoundSave(@RequestBody PanelRoundsListDTO panelRoundsListDTO) {
		return partnerService.panelRoundSave(panelRoundsListDTO);
	}

	@PostMapping(value = "/panelround/jury/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PanelRoundsDTO> panelRoundJuryList(@RequestBody PanelRoundsDTO panelRoundDTO) {
		return partnerService.panelRoundJuryList(panelRoundDTO);
	}

	@PostMapping(value = "/panelround/jury/add/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PanelRoundsDTO> panelRoundJuryAddList(@RequestBody PanelRoundsDTO panelRoundDTO) {
		return partnerService.panelRoundJuryAddList(panelRoundDTO);
	}

	@PostMapping(value = "/panelround/jury/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> panelRoundJuryRemove(@RequestBody PanelRoundJuryDTO panelRoundJuryDTO) {
		return partnerService.panelRoundJuryRemoveV2(panelRoundJuryDTO);
	}

	@PostMapping(value = "/panelround/jury/add", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> panelRoundJuryAdd(@RequestBody PanelRoundJuryDTO panelRoundJuryDTO) {
		return partnerService.panelRoundJuryAdd(panelRoundJuryDTO);
	}

	@GetMapping(value = "/panelround/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PanelRoundsListDTO> panelRoundList() {
		return partnerService.panelRoundList();
	}
	
	@GetMapping(value = "/tanseed/panelround/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PanelRoundsListDTO> tanseedPanelRoundList() {
		return partnerService.tanseedPanelRoundList();
	}
	
	@GetMapping(value = "/panelround/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> panelRoundRemove(@RequestParam long id) {
		return partnerService.panelRoundRemove(id);
	}

	@GetMapping(value = "/panelround/question/remove", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> panelRoundQuestionRemove(@RequestParam long id) {
		return partnerService.panelRoundQuestionRemove(id);
	}

	@PostMapping(value = "/questions/template/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> questionsTemplateSave(@RequestBody PanelRoundsDTO panelRoundsDTO) {
		return partnerService.questionsTemplateSave(panelRoundsDTO);
	}

	@GetMapping(value = "/questions/template/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PanelRoundQuestionTemplateListDTO> questionsTemplateList() {
		return partnerService.questionsTemplateList();
	}

	@PostMapping(value = "/panel/review/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> panelReviewSave(@RequestBody StartupPartnerDTO startupPartnerDTO) {
		return partnerService.panelReviewSave(startupPartnerDTO);
	}

	@PostMapping(value = "/startup/round/answers/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startupAnswersSave(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return partnerService.startupAnswersSave(startupQuestionsListDTO);
	}

	@PostMapping(value = "/startups/startround", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> startRound(@RequestBody PanelRoundStartDTO panelRoundStartDTO) {
		return partnerService.startRoundV2(panelRoundStartDTO);
	}

	@PostMapping(value = "/startups/promoteround", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> promoteRound(@RequestBody List<Long> id) {
		return partnerService.promoteRoundV2(id);
	}

	@PostMapping(value = "/additionalinfo/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoSave(@RequestBody StartupAdditionalInfoDTO startupsSaveDTO) {
		return partnerService.additionalInfoSave(startupsSaveDTO);
	}

	@GetMapping(value = "/additionalinfo/get")
	public ResponseEntity<StartupAdditionalInfoDTO> additionalInfoGet(@RequestParam Long id) {
		return partnerService.additionalInfoGet(id);
	}

	@PostMapping(value = "/startups/round/notstarted/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupPartnerListDTO> startupsRoundNotStartedList(
			@RequestBody StartupPartnerListDTO startupPartnerListDTO) {
		return partnerService.startupsRoundNotStartedList(startupPartnerListDTO);
	}

	@PostMapping(value = "/startups/round/started/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupPartnerListDTO> startupsRoundStartedList(
			@RequestBody StartupPartnerListDTO startupPartnerListDTO) {
		return partnerService.startupsRoundStartedListV4(startupPartnerListDTO);
	}

	@GetMapping(value = "/startup/rounds/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(@RequestParam long startupid) {
		return partnerService.startupRoundsGet(startupid);
	}

	@GetMapping(value = "/district/filter", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<List<String>> districtFilter() {
		return partnerService.districtFilter();
	}

	@GetMapping(value = "/hub/filter", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<List<String>> hubFilter() {
		return partnerService.hubFilter();
	}

	@PostMapping(value = "/scst/admin/startups/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<SCSTStartupListDTO> scstAdminStartupsList(@RequestBody SCSTStartupListDTO startupListDTO) {
		return partnerService.scstAdminStartupsListV3(startupListDTO);
	}

	@PostMapping(value = "/jury/assign", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> partnerJuryAssign(@RequestBody JuryAssignDTO juryAssignDTO) {
		return partnerService.partnerJuryAssign(juryAssignDTO);
	}

	@GetMapping(value = "/hub/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PartnersListDTO> hubList() {
		return partnerService.hubList();
	}

	@PostMapping(value = "/scst/admin/startup/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> scstAdminStartupsGet(
			@RequestBody StartupQuestionsListDTO startupQuestionsListDTO) {
		return partnerService.scstAdminStartupsGetV2(startupQuestionsListDTO);
	}

	@PostMapping(value = "/startups/StopAndRemoveRounds", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> stopround(@RequestBody PanelRoundStartDTO panelRoundStartDTO) {
		return partnerService.StopAndRemoveRounds(panelRoundStartDTO);
	}

	@PostMapping(value = "/calculateAverageofJury")
	public ResponseEntity<ResponseDTO> calculateAverageofJury(@RequestBody ResponseDTO startupid) {
		return partnerService.calculateAverageofJury(startupid);
	}

	@PostMapping(value = "/scst/jury/assign", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> partnerScstJuryAssign(@RequestBody JuryAssignDTO juryAssignDTO) {
		return partnerService.partnerScstJuryAssignV2(juryAssignDTO);
	}

	@PostMapping(value = "/sendmail")
	public ResponseEntity<ResponseDTO> sendMail(@RequestBody ResponseDTO responseDTO) {
		return partnerService.sendMail(responseDTO);
	}

	@PostMapping(value = "/jury/weightedscore", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupScoreDTO> partnerJuryWeightedScore(@RequestBody StartupScoreDTO startupScoreDTO) {
		return partnerService.partnerJuryWeightedScore(startupScoreDTO);
	}

	@PostMapping(value = "/scst/admin/evaluation/startups/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstAdminEvaluationStartupsList(@RequestBody StartupListDTO startupListDTO) {
		return partnerService.scstAdminEvaluationStartupsList(startupListDTO);
	}

	// SCST BDD Clarifications List
	@PostMapping(value = "/startup/clarification/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ClarificationDTO> clarificationList(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationList(clarificationDTO);
	}

	// SCST BDD Clarifications
	@PostMapping(value = "/startup/clarification/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationSave(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationSaveV2(clarificationDTO);
	}

	// SCST LDD Clarifications
	@PostMapping(value = "/startup/clarification/ldd/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationLddSave(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationLddSave(clarificationDTO);
	}

	// SCST FDD Clarifications
	@PostMapping(value = "/startup/clarification/fdd/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationFddSave(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationFddSave(clarificationDTO);
	}

	@PostMapping(value = "/startup/clarification/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ClarificationListDTO> clarificationHistory(
			@RequestBody ClarificationListDTO clarificationListDTO) {
		return partnerService.clarificationHistoryV2(clarificationListDTO);
	}

	// SCST BDD Clarifications
	@PostMapping(value = "/startups/clarification/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationStatusSave(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationStatusSave(clarificationDTO);
	}

	// SCST LDD Clarifications
	@PostMapping(value = "/startups/clarification/ldd/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationLddStatusSave(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationLddStatusSave(clarificationDTO);
	}

	// SCST FDD Clarifications
	@PostMapping(value = "/startups/clarification/fdd/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> clarificationFddStatusSave(@RequestBody ClarificationDTO clarificationDTO) {
		return partnerService.clarificationFddStatusSave(clarificationDTO);
	}

	@PostMapping(value = "/startups/additionalinfo/history", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdditionalInfoListDTO> additionalInfoHistory(
			@RequestBody AdditionalInfoListDTO additionalInfoListDTO) {
		return partnerService.additionalInfoHistory(additionalInfoListDTO);
	}

	@PostMapping(value = "/startups/additionalinfo/resubmit", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoResubmit(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return partnerService.additionalInfoResubmit(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/startups/additionalinfo/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> additionalInfoStatusSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return partnerService.additionalInfoStatusSave(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/scst/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstStatusSave(@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return partnerService.scstStatusSave(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/scst/jury/unassign", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> partnerScstJuryUnAssign(@RequestBody JuryAssignDTO juryAssignDTO) {
		return partnerService.partnerScstJuryUnAssignV2(juryAssignDTO);
	}

	@PostMapping(value = "/scst/enable/editform", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstEnableEditForm(@RequestBody StartupEditUserDTO startupEditUserDTO) {
		return partnerService.scstEnableEditForm(startupEditUserDTO);
	}

	@PostMapping(value = "/export/scst/startup/application", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> exportScstStartupApplication(
			@RequestBody ExportStartupApplicationDTO exportStartupApplicationDTO) {
		return partnerService.exportScstStartupApplication(exportStartupApplicationDTO);
	}

	@GetMapping(value = "/export/tanseed/startup/application", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> exportTanseedStartupApplication(@RequestParam long id) {
		return partnerService.exportTanseedStartupApplication(id);
	}

	@PostMapping(value = "/scst/mentorship/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstMentorshipStatusSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return partnerService.scstMentorshipStatusSave(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/scst/mentorship/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstMentorshipStatuslist(@RequestBody StartupListDTO startupListDTO) {
		return partnerService.scstMentorshipStatuslist(startupListDTO);
	}

	@PostMapping(value = "/scst/admin/mentorship/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstAdminMentorshipStatusSave(
			@RequestBody StartupAdditionalInfoDTO startupAdditionalInfoDTO) {
		return partnerService.scstMentorshipAdminStatusSave(startupAdditionalInfoDTO);
	}

	@PostMapping(value = "/scst/mentorship/admin/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> scstMentorshipAdminStartuplist(@RequestBody StartupListDTO startupListDTO) {
		return partnerService.scstMentorshipAdminStartuplist(startupListDTO);
	}

	@PostMapping(value = "/scst/admin/startups/pending/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<SCSTStartupListDTO> scstAdminStartupsPendingList(
			@RequestBody SCSTStartupListDTO startupListDTO) {
		return partnerService.scstAdminStartupsPendingList(startupListDTO);
	}

	@PostMapping(value = "/scst/jury/startups/pending/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<SCSTStartupListDTO> scstJuryStartupsPendingList(
			@RequestBody SCSTStartupListDTO startupListDTO) {
		return partnerService.scstJuryStartupsPendingList(startupListDTO);
	}

	@PostMapping(value = "scst/hublevel/jury/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstHubLevelJuryStatusSave(@RequestBody JuryStatusDTO juryStatusDTO) {
		return partnerService.scstHubLevelJuryStatusSave(juryStatusDTO);
	}

	@PostMapping(value = "scst/startuplevel/jury/status/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstStartupLevelJuryStatusSave(@RequestBody JuryStatusDTO juryStatusDTO) {
		return partnerService.scstStartupLevelJuryStatusSave(juryStatusDTO);
	}

	@PostMapping(value = "/scst/startup/current/stage/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> scstCurrentStageSave(
			@RequestBody StartupCurrentStageDTO startupCurrentStageDTO) {
		return partnerService.scstCurrentStageSave(startupCurrentStageDTO);
	}

	@PostMapping(value = "/scst/startup/current/stage/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupCurrentStagePageDTO> scstCurrentStageList(
			@RequestBody StartupCurrentStagePageDTO startupCurrentStagePageDTO) {
		return partnerService.scstCurrentStageTeamList(startupCurrentStagePageDTO);
	}

	@PostMapping(value = "/scst/startup/chronology/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupChronologyDTO> scstStartupChronologyList(
			@RequestBody StartupChronologyDTO startupChronologyDTO) {
		return partnerService.scstStartupChronologyList(startupChronologyDTO);
	}

//	@Scheduled(cron = "0 */2 * * * ?", zone = "Asia/Kolkata")
//	@PostMapping(value = "/scst/aging/mail/schedule")
//	public void scstAdminMailScheduleEveryFiveMinutes() {
//	    partnerService.scstAdminAgingMailSchedule();
//	}
	@Scheduled(cron = "0 0 19 * * ?", zone = "Asia/Kolkata")
	@PostMapping(value = "/scst/aging/mail/schedule")
	public void scstAdminMailScheduleEveryEvening() {
		partnerService.scstAdminAgingMailSchedule();
	}

	@PostMapping(value = "/scst/admin/mentorship/remarks/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AdminRemarksPageDTO> scstMentorRemarksList(
			@RequestBody AdminRemarksPageDTO adminRemarksPageDTO) {
		return partnerService.scstMentorRemarksList(adminRemarksPageDTO);
	}

	@PostMapping(value = "/scst/dd/startups/pending/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<SCSTStartupListDTO> scstDDStartupsPendingList(
			@RequestBody SCSTStartupListDTO startupListDTO) {
		return partnerService.scstAdminStartupsPendingList(startupListDTO);
	}
	
	@PostMapping(value = "/tanseed/panelround/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> tanseedPanelRoundSave(@RequestBody PanelRoundsListDTO panelRoundsListDTO) {
		return partnerService.tanseedPanelRoundSave(panelRoundsListDTO);
	}

}