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
import com.startuptn.tanfund.service.AdminService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping(value = "/admin")
public class AdminController {

	@Autowired
	private AdminService adminService;

	@GetMapping(value = "/startups/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> startupsList() {
		return adminService.startupsList();
	}

	@GetMapping(value = "/dropdownvalues/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<DropDownDTO> dropDownValues(@RequestParam String key) {
		return adminService.dropDownValues(key);
	}

	@PostMapping(value = "/tanseed/startups/list")
	public ResponseEntity<StartupListDTO> tanseedStartupsList(@RequestBody StartupListDTO startupListDTO) {
		return adminService.tanseedStartupsList(startupListDTO);
	}

	@PostMapping(value = "/tanseed/startups/round/list")
	public ResponseEntity<StartupListDTO> tanseedStartupsRoundList(@RequestBody StartupListDTO startupListDTO,
			HttpServletResponse response) {
		return adminService.tanseedStartupsRoundListV2(startupListDTO, response);
	}

	@PostMapping(value = "/tanseed/investor/startups/list")
	public ResponseEntity<StartupListDTO> tanseedInvestorsStartupList(@RequestBody StartupListDTO startupListDTO) {
		return adminService.tanseedInvestorsStartupList(startupListDTO);
	}

	@PostMapping(value = "/tanseed/startups/associate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> associateTanseedStartups(@RequestBody StartupDTO startupDTO) {
		return adminService.associateTanseedStartupsV2(startupDTO);
	}

	@GetMapping(value = "/tanseed/associated/investorname/list")
	public ResponseEntity<StartupListDTO> investorsAssociatedWithTanseed() {
		return adminService.investorsAssociatedWithTanseedV2();
	}

	@GetMapping(value = "/tanseed/investor/dashboard")
	public ResponseEntity<DashboardDTO> tanseedInvestorDashboard(@RequestParam Long id) {
		return adminService.tanseedInvestorDashboard(id);
	}

	@GetMapping(value = "/tanseed/jury/dashboard")
	public ResponseEntity<DashboardDTO> tanseedJuryDashboard(@RequestParam Long id) {
		return adminService.tanseedJuryDashboardV2(id);
	}

	@GetMapping(value = "/startups/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> startupGet(@RequestParam long id) {
		return adminService.startupGet(id);
	}

	@GetMapping(value = "/startups/rounds/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(@RequestParam long id,
			@RequestParam long investorid) {
		return adminService.startupRoundsGet(id, investorid);
	}

	@PostMapping(value = "/startups/fundrecieved/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> startupsFundRecievedList(@RequestBody StartupListDTO startupListDTO,
			HttpServletResponse response) {
		return adminService.previouslistV2(startupListDTO, response);
	}

	@PostMapping(value = "/startups/fundrecieved/eco/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupEcoListDTO> startupsFundRecievedListForEcosystem(
			@RequestBody StartupEcoListDTO startupEcoListDTO) {
		return adminService.startupsFundRecievedListForEcosystem(startupEcoListDTO);
	}

	@PostMapping(value = "/investor/profile/eco/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupEcoListDTO> investorProfileForEcosystem(
			@RequestBody StartupEcoListDTO startupEcoListDTO) {
		return adminService.investorProfileForEcosystem(startupEcoListDTO);
	}

	@GetMapping(value = "/fund/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<FundingProgramListDTO> fundList() {
		return adminService.fundList();
	}

	@GetMapping(value = "/fundversion/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<FundingProgramListDTO> fundVersionList(@RequestParam long id) {
		return adminService.fundVersionListV2(id);
	}

	@GetMapping(value = "/notification/template/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<NotificationTemplateDTO> notificationTemplateList(@RequestParam String template,
			@RequestParam String mode) {
		return adminService.notificationTemplateList(template, mode);
	}

	@PostMapping(value = "/workflow/activity/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<WorkflowActivitiyDTO> workflowActivityList(
			@RequestBody WorkflowActivitiyDTO workflowActivitiyDTO) {
		return adminService.workflowActivityList(workflowActivitiyDTO);
	}

	@PostMapping(value = "/email/send", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> emailSend(
			@RequestBody NotificationTemplateDetailsDTO notificationTemplateDetailsDTO) {
		return adminService.emailSend(notificationTemplateDetailsDTO);
	}

	@PostMapping(value = "/ic/startups/list")
	public ResponseEntity<UserPageDTO> icStartupsList(@RequestBody UserPageDTO userPageDTO,
			HttpServletResponse response) {
		return adminService.startupsICList(userPageDTO, response);
	}

	@PostMapping(value = "/ic/startups/associate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> associateICStartups(@RequestBody StartupDTO startupDTO) {
		return adminService.associateICStartups(startupDTO);
	}

	@GetMapping(value = "/investor/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupListDTO> investorList(@RequestParam long startupid) {
		return adminService.investorList(startupid);
	}

	// based on token get hub districts
	@GetMapping(value = "/district/get")
	public List<String> districtGet() {
		return adminService.districtGet();
	}

	// based on token get hub districts
	@GetMapping(value = "/hub/district/get")
	public HubDistrictDTO hubDistrictsGet(@RequestParam String hub) {
		return adminService.hubDistrictsGet(hub);
	}

	// based on token get hub districts
	@GetMapping(value = "/hub/get")
	public HubDistrictDTO hubGet() {
		return adminService.hubGet();
	}

	@PostMapping(value = "/scst/dashboard", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ScstDashboardDTO> scstDashboard(@RequestBody ScstDashboardDTO scstDashboard) {
		return adminService.scstDashboardV2(scstDashboard);
	}

	@GetMapping(value = "/tanseed/associated/juryname/list")
	public ResponseEntity<StartupListDTO> juriesAssociatedWithTanseed() {
		return adminService.juriesAssociatedWithTanseed();
	}

	@PostMapping(value = "/tanseed/jury/startups/round/list")
	public ResponseEntity<StartupListDTO> tanseedJuryStartupsRoundList(@RequestBody StartupListDTO startupListDTO,
			HttpServletResponse response) {
		return adminService.tanseedJuryStartupsRoundList(startupListDTO, response);
	}

	@PostMapping(value = "/hub/scst/report/list")
	public ResponseEntity<StartupListDTO> hubAdminAndSCSTAndHubReportList(@RequestBody StartupListDTO startupListDTO,
			HttpServletResponse response) {
		return adminService.hubAndSCSTAdminReportList(startupListDTO, response);
	}

	@PostMapping(value = "/scst/export")
	public void exportSCSTDetails(@RequestBody List<Long> startupId, HttpServletResponse response) {
		adminService.exportSCSTDetails(startupId, response);
	}

	@GetMapping(value = "/scst/hub/pdf")
	public ResponseEntity<byte[]> scstAndHubAdminReportAsPdf(HttpServletResponse response) {
		return adminService.scstAndHubAdminReportAsPdf(response);
	}

//  Schedule for the 8th of the month at 8 AM
	@Scheduled(cron = "0 0 8 8 * ?", zone = "Asia/Kolkata")
	@PostMapping(value = "/scst/email/scheduleon8th")
	public void scstAdminMailScheduleOn8thOfEveryMonth() {
		adminService.scstAdminMailScheduleOn8thOfEveryMonth();
	}

//  Schedule for the 20th of the month at 8 AM
	@Scheduled(cron = "0 0 8 20 * ?", zone = "Asia/Kolkata")
	@PostMapping(value = "/scst/email/scheduleon20th")
	public void scstAdminMailScheduleOn20thOfEveryMonth() {
		adminService.scstAdminMailScheduleOn20thOfEveryMonth();
	}

//  Schedule for the 8th of the month at 8 AM
	@Scheduled(cron = "0 0 8 8 * ?", zone = "Asia/Kolkata")
	@PostMapping(value = "/hub/email/scheduleon8th")
	public void hubAdminMailScheduleOn8thOfEveryMonth() {
		adminService.hubAdminMailScheduleOn8thOfEveryMonth();
	}

//  Schedule for the 20th of the month at 8 AM
	@Scheduled(cron = "0 0 8 20 * ?", zone = "Asia/Kolkata")
	@PostMapping(value = "/hub/email/scheduleon20th")
	public void hubAdminMailScheduleOn20thOfEveryMonth() {
		adminService.hubAdminMailScheduleOn20thOfEveryMonth();
	}

//  Schedule for the every Monday at 8 AM
	@Scheduled(cron = "0 0 8 ? * MON", zone = "Asia/Kolkata")
	@PostMapping(value = "/hub/email/scheduleonMon")
	public void hubAdminMailScheduleOnEveryWeekMonday() {
		adminService.hubAdminMailScheduleOnEveryWeekMonday();
	}

	@PostMapping(value = "/export/excel/mail", produces = { MediaType.APPLICATION_JSON_VALUE })
	public void adminReportExport(@RequestBody SCSTStartupListDTO startupListDTO, HttpServletResponse response) {
		adminService.adminReportExportV2(startupListDTO, response);
	}

	@PostMapping(value = "/scst/admin/report/mail", produces = { MediaType.APPLICATION_JSON_VALUE })
	public void scstAdminCriteriaReportExport(@RequestBody StartupListDTO startupListDTO) {
		adminService.scstAdminCriteriaReportExport(startupListDTO);
	}

	@PostMapping(value = "/scst/admin/checklist/report/mail", produces = { MediaType.APPLICATION_JSON_VALUE })
	public void scstAdminChecklistForSelectionReportExport(@RequestBody StartupListDTO startupListDTO) {
		adminService.scstAdminChecklistForSelectionReportExport(startupListDTO);
	}

	@PostMapping(value = "/update/password", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> updatePasswordByAdmin(@RequestBody UserDTO userDTO) {
		return adminService.updatePasswordByAdmin(userDTO);
	}

	@PostMapping(value = "/startup/application/status", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupApplicationStatusDTO> startupApplicationProgress(
			@RequestBody StartupApplicationStatusDTO applicationStatusDTO) {
		return adminService.startupApplicationProgressV2(applicationStatusDTO);
	}

	@GetMapping(value = "/current/fundprogram/version/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<FundingProgramDTO> currentFundProgramVersionGet(@RequestParam long id) {
		return adminService.currentFundProgramVersionGet(id);
	}

	@PostMapping(value = "/startup/clarification/status", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupApplicationStatusDTO> startupClarificationProgress(
			@RequestBody StartupApplicationStatusDTO applicationStatusDTO) {
		return adminService.startupClarificationProgress(applicationStatusDTO);
	}

	@GetMapping(value = "/recommendation/get")
	public ResponseEntity<RecommendationDTO> recommendationGet(@RequestParam String email) {
		return adminService.recommendationGet(email);
	}

	@GetMapping(value = "/application/status/get")
	public ResponseEntity<ApplicationStatusListDTO> applicationStatus(@RequestParam String email) {
		return adminService.applicationStatus(email);
	}
}
