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

import com.startuptn.tanfund.dto.CloseTanseedVersionDTO;
import com.startuptn.tanfund.dto.FundReceivedStartupsDTO;
import com.startuptn.tanfund.dto.PanelRoundStartDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.TanseedVersionActionsDTO;
import com.startuptn.tanfund.service.PartnerTanseedService;

@RestController
@RequestMapping(value = "/partner/tanseed")
public class PartnerTanseedController {

	@Autowired
	private PartnerTanseedService partnerTanseedService;

//	@PostMapping(value = "/user/tanseedstartupslist", produces = { MediaType.APPLICATION_JSON_VALUE })
//	public ResponseEntity<UserPageDTO> tanseedStartupsList(@RequestBody UserPageDTO userPageDTO,
//			HttpServletResponse response) throws Exception {
//		return partnerTanseedService.tanseedStartupsList(userPageDTO, response);
//	}

	@PostMapping(value = "/close/version", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> closeTanseedVersion(@RequestBody CloseTanseedVersionDTO closeTanseedVersionDTO) {
		return partnerTanseedService.closeTanseedVersion(closeTanseedVersionDTO);
	}

	@PostMapping(value = "/open/version", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> openTanseedVersion(@RequestBody CloseTanseedVersionDTO closeTanseedVersionDTO) {
		return partnerTanseedService.openTanseedVersion(closeTanseedVersionDTO);
	}

	@PostMapping(value = "/fundreceived/startups/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> tanseedFundReceivedStartupSave(
			@RequestBody FundReceivedStartupsDTO FundReceivedStartupsDTO) {
		return partnerTanseedService.tanseedFundReceivedStartupSave(FundReceivedStartupsDTO);
	}

	@PostMapping(value = "/admin/startups/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> adminStartupGet(@RequestBody FundReceivedStartupsDTO FundReceivedStartupsDTO) {
		return partnerTanseedService.adminStartupGet(FundReceivedStartupsDTO);
	}

	@GetMapping(value = "/current/startups/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupGetDTO> adminCurrentStartupGet(@RequestParam long id) {
		return partnerTanseedService.adminCurrentStartupGet(id);
	}

	@GetMapping(value = "/version/actions", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<TanseedVersionActionsDTO> versionActions() {
		return partnerTanseedService.versionActions();
	}

	@GetMapping(value = "/lastregister/date/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<CloseTanseedVersionDTO> lastRegisterationDateGet() {
		return partnerTanseedService.lastRegisterationDateGet();
	}

	@PostMapping(value = "/update/lastregisterdate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> updateRegistrationDate(
			@RequestBody CloseTanseedVersionDTO closeTanseedVersionDTO) {
		return partnerTanseedService.updateRegistrationDate(closeTanseedVersionDTO);
	}

	@PostMapping(value = "/close/registration", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> closeRegistration(@RequestBody CloseTanseedVersionDTO closeTanseedVersionDTO) {
		return partnerTanseedService.closeRegistration(closeTanseedVersionDTO);
	}

	@PostMapping(value = "/jury/unassign", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> juryUnAssign(@RequestBody PanelRoundStartDTO unassignJuryDTO) {
		return partnerTanseedService.juryUnAssign(unassignJuryDTO);
	}

}
