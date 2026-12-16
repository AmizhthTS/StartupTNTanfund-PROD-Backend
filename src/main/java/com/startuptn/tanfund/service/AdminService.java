package com.startuptn.tanfund.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.ApplicationStatusListDTO;
import com.startuptn.tanfund.dto.DashboardDTO;
import com.startuptn.tanfund.dto.DropDownDTO;
import com.startuptn.tanfund.dto.FundingProgramDTO;
import com.startuptn.tanfund.dto.FundingProgramListDTO;
import com.startuptn.tanfund.dto.HubDistrictDTO;
import com.startuptn.tanfund.dto.NotificationTemplateDTO;
import com.startuptn.tanfund.dto.NotificationTemplateDetailsDTO;
import com.startuptn.tanfund.dto.RecommendationDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.ScstDashboardDTO;
import com.startuptn.tanfund.dto.StartupApplicationStatusDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.StartupEcoListDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.StartupQuestionsListDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.dto.UserPageDTO;
import com.startuptn.tanfund.dto.WorkflowActivitiyDTO;
import com.startuptn.tanfund.dto.startup.SCSTStartupListDTO;

import jakarta.servlet.http.HttpServletResponse;

public interface AdminService {

	ResponseEntity<StartupListDTO> startupsList();

	ResponseEntity<DropDownDTO> dropDownValues(String key);

	ResponseEntity<StartupListDTO> tanseedStartupsList(StartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> associateTanseedStartupsV2(StartupDTO startupDTO);

	ResponseEntity<StartupListDTO> investorsAssociatedWithTanseedV2();

	ResponseEntity<StartupListDTO> tanseedInvestorsStartupList(StartupListDTO startupListDTO);

	ResponseEntity<DashboardDTO> tanseedInvestorDashboard(Long id);

	ResponseEntity<StartupListDTO> tanseedStartupsRoundListV2(StartupListDTO startupListDTO,
			HttpServletResponse response);

	ResponseEntity<StartupGetDTO> startupGet(long id);

	ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(long id, long investorid);

	ResponseEntity<StartupListDTO> previouslistV2(StartupListDTO startupListDTO, HttpServletResponse response);

	ResponseEntity<FundingProgramListDTO> fundList();

	ResponseEntity<FundingProgramListDTO> fundVersionListV2(long id);

	ResponseEntity<NotificationTemplateDTO> notificationTemplateList(String template, String mode);

	ResponseEntity<WorkflowActivitiyDTO> workflowActivityList(WorkflowActivitiyDTO workflowActivitiyDTO);

	ResponseEntity<ResponseDTO> emailSend(NotificationTemplateDetailsDTO notificationTemplateDetailsDTO);

	ResponseEntity<UserPageDTO> startupsICList(UserPageDTO userPageDTO, HttpServletResponse response);

	ResponseEntity<ResponseDTO> associateICStartups(StartupDTO startupDTO);

	ResponseEntity<StartupListDTO> investorList(long startupid);

	List<String> districtGet();

	ResponseEntity<ScstDashboardDTO> scstDashboardV2(ScstDashboardDTO scstDashboardDTO);

	HubDistrictDTO hubDistrictsGet(String hub);

	HubDistrictDTO hubGet();

	ResponseEntity<StartupListDTO> juriesAssociatedWithTanseed();

	ResponseEntity<DashboardDTO> tanseedJuryDashboardV2(Long id);

	ResponseEntity<StartupListDTO> tanseedJuryStartupsRoundList(StartupListDTO startupListDTO,
			HttpServletResponse response);

	ResponseEntity<StartupEcoListDTO> startupsFundRecievedListForEcosystem(StartupEcoListDTO startupEcoListDTO);

	ResponseEntity<StartupEcoListDTO> investorProfileForEcosystem(StartupEcoListDTO startupEcoListDTO);

	ResponseEntity<StartupListDTO> hubAndSCSTAdminReportList(StartupListDTO startupListDTO,
			HttpServletResponse response);

	void exportSCSTDetails(List<Long> startupId, HttpServletResponse response);

	ResponseEntity<byte[]> scstAndHubAdminReportAsPdf(HttpServletResponse response);

	void scstAdminMailScheduleOn8thOfEveryMonth();

	void scstAdminMailScheduleOn20thOfEveryMonth();

	void hubAdminMailScheduleOn8thOfEveryMonth();

	void hubAdminMailScheduleOn20thOfEveryMonth();

	void hubAdminMailScheduleOnEveryWeekMonday();

	void adminReportExportV2(SCSTStartupListDTO startupListDTO, HttpServletResponse response);

	void scstAdminCriteriaReportExport(StartupListDTO startupListDTO);

	void scstAdminChecklistForSelectionReportExport(StartupListDTO startupListDTO);

	ResponseEntity<ResponseDTO> updatePasswordByAdmin(UserDTO userDTO);

	ResponseEntity<StartupApplicationStatusDTO> startupApplicationProgressV2(
			StartupApplicationStatusDTO applicationStatusDTO);

	ResponseEntity<FundingProgramDTO> currentFundProgramVersionGet(long id);

	ResponseEntity<StartupApplicationStatusDTO> startupClarificationProgress(
			StartupApplicationStatusDTO applicationStatusDTO);
	
	ResponseEntity<RecommendationDTO> recommendationGet(String email);

	ResponseEntity<ApplicationStatusListDTO> applicationStatus(String email);

}
