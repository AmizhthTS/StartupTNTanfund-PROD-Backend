package com.startuptn.tanfund.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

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
import com.startuptn.tanfund.dto.StartupCurrentStageDTO;
import com.startuptn.tanfund.dto.StartupCurrentStagePageDTO;
import com.startuptn.tanfund.dto.PartnersListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupChronologyDTO;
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

public interface PartnerService {

	ResponseEntity<FundingProgramListDTO> fundProgramListv2();

	ResponseEntity<StartupPartnerListDTO> startupsList(String searchString);

	ResponseEntity<StartupGetDTO> startupGet(Long id);

	ResponseEntity<ResponseDTO> panelRoundSave(PanelRoundsListDTO panelRoundsListDTO);

	ResponseEntity<PanelRoundsListDTO> panelRoundList();

	ResponseEntity<ResponseDTO> panelRoundRemove(Long id);

	ResponseEntity<ResponseDTO> panelRoundQuestionRemove(Long id);

	ResponseEntity<ResponseDTO> questionsTemplateSave(PanelRoundsDTO panelRoundsDTO);

	ResponseEntity<PanelRoundQuestionTemplateListDTO> questionsTemplateList();

	ResponseEntity<ResponseDTO> panelReviewSave(StartupPartnerDTO startupPartnerDTO);

	ResponseEntity<ResponseDTO> startRoundV2(PanelRoundStartDTO panelRoundStartDTO);

	ResponseEntity<ResponseDTO> additionalInfoSave(StartupAdditionalInfoDTO startupsSaveDTO);

	ResponseEntity<StartupAdditionalInfoDTO> additionalInfoGet(Long id);

	ResponseEntity<StartupPartnerListDTO> startupsRoundNotStartedList(StartupPartnerListDTO startupPartnerListDTO);

	ResponseEntity<StartupPartnerListDTO> startupsRoundStartedListV4(StartupPartnerListDTO startupPartnerListDTO);

	ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(long startupid);

	ResponseEntity<StartupListDTO> scstStartupsList(StartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> startupAnswersSave(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<List<String>> districtFilter();

	ResponseEntity<List<String>> hubFilter();

	// ResponseEntity<StartupListDTO> scstAdminStartupsList(StartupListDTO
	// startupListDTO);

	ResponseEntity<ResponseDTO> partnerJuryAssign(JuryAssignDTO juryAssignDTO);

	ResponseEntity<PartnersListDTO> hubList();

	ResponseEntity<StartupQuestionsListDTO> scstAdminStartupsGetV2(StartupQuestionsListDTO startupQuestionsListDTO);

	ResponseEntity<ResponseDTO> panelRoundJuryRemoveV2(PanelRoundJuryDTO panelRoundJuryDTO);

	ResponseEntity<ResponseDTO> promoteRoundV2(List<Long> id);

	ResponseEntity<ResponseDTO> StopAndRemoveRounds(PanelRoundStartDTO panelRoundStartDTO);

	ResponseEntity<StartupGetDTO> scstadminStartupGet(long id, long partnerorinvestorid);

	ResponseEntity<ResponseDTO> calculateAverageofJury(ResponseDTO startupid);

	ResponseEntity<PanelRoundsDTO> panelRoundJuryList(PanelRoundsDTO panelRoundDTO);

	ResponseEntity<PanelRoundsDTO> panelRoundJuryAddList(PanelRoundsDTO panelRoundDTO);

	ResponseEntity<ResponseDTO> panelRoundJuryAdd(PanelRoundJuryDTO panelRoundJuryDTO);

	ResponseEntity<ResponseDTO> partnerScstJuryAssignV2(JuryAssignDTO juryAssignDTO);

	ResponseEntity<ResponseDTO> sendMail(ResponseDTO responseDTO);

	ResponseEntity<StartupScoreDTO> partnerJuryWeightedScore(StartupScoreDTO startupScoreDTO);

	ResponseEntity<StartupListDTO> scstAdminEvaluationStartupsList(StartupListDTO startupListDTO);

	ResponseEntity<ClarificationDTO> clarificationList(ClarificationDTO clarificationDTO);

	ResponseEntity<AdditionalInfoListDTO> additionalInfoHistory(AdditionalInfoListDTO additionalInfoListDTO);

	ResponseEntity<ResponseDTO> additionalInfoResubmit(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<ResponseDTO> additionalInfoStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<ResponseDTO> clarificationSaveV2(ClarificationDTO clarificationDTO);

	ResponseEntity<ResponseDTO> clarificationStatusSave(ClarificationDTO clarificationDTO);

	ResponseEntity<ClarificationListDTO> clarificationHistoryV2(ClarificationListDTO clarificationListDTO);

	ResponseEntity<ResponseDTO> scstStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<ResponseDTO> clarificationFddStatusSave(ClarificationDTO clarificationDTO);

	ResponseEntity<ResponseDTO> clarificationFddSave(ClarificationDTO clarificationDTO);

	ResponseEntity<SCSTStartupListDTO> scstAdminStartupsListV2(SCSTStartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> clarificationLddStatusSave(ClarificationDTO clarificationDTO);

	ResponseEntity<ResponseDTO> clarificationLddSave(ClarificationDTO clarificationDTO);

	ResponseEntity<ResponseDTO> partnerScstJuryUnAssignV2(JuryAssignDTO juryAssignDTO);

	ResponseEntity<ResponseDTO> scstEnableEditForm(StartupEditUserDTO startupEditUserDTO);

	ResponseEntity<ResponseDTO> exportScstStartupApplication(ExportStartupApplicationDTO exportStartupApplicationDTO);

	ResponseEntity<ResponseDTO> scstMentorshipStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<StartupListDTO> scstMentorshipStatuslist(StartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> scstMentorshipAdminStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<StartupListDTO> scstMentorshipAdminStartuplist(StartupListDTO startupListDTO);

	ResponseEntity<SCSTStartupListDTO> scstAdminStartupsPendingList(SCSTStartupListDTO startupListDTO);

	ResponseEntity<SCSTStartupListDTO> scstJuryStartupsPendingList(SCSTStartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> exportTanseedStartupApplication(long idF);

	ResponseEntity<ResponseDTO> scstHubLevelJuryStatusSave(JuryStatusDTO juryStatusDTO);

	ResponseEntity<ResponseDTO> scstStartupLevelJuryStatusSave(JuryStatusDTO juryStatusDTO);

	ResponseEntity<ResponseDTO> scstCurrentStageSave(StartupCurrentStageDTO startupCurrentStageDTO);

	ResponseEntity<StartupCurrentStagePageDTO> scstCurrentStageTeamList(
			StartupCurrentStagePageDTO startupCurrentStagePageDTO);

	ResponseEntity<StartupChronologyDTO> scstStartupChronologyList(StartupChronologyDTO startupChronologyDTO);

	void scstAdminAgingMailSchedule();

	ResponseEntity<AdminRemarksPageDTO> scstMentorRemarksList(AdminRemarksPageDTO adminRemarksPageDTO);

	ResponseEntity<SCSTStartupListDTO> scstAdminStartupsList(SCSTStartupListDTO startupListDTO);

	ResponseEntity<SCSTStartupListDTO> scstAdminStartupsListV3(SCSTStartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> tanseedPanelRoundSave(PanelRoundsListDTO panelRoundsListDTO);

	ResponseEntity<PanelRoundsListDTO> tanseedPanelRoundList();

}