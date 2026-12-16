package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.CloseTanseedVersionDTO;
import com.startuptn.tanfund.dto.FundReceivedStartupsDTO;
import com.startuptn.tanfund.dto.PanelRoundStartDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.TanseedVersionActionsDTO;
import com.startuptn.tanfund.dto.UserPageDTO;

import jakarta.servlet.http.HttpServletResponse;

public interface PartnerTanseedService {

	ResponseEntity<UserPageDTO> tanseedStartupsList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception;

	ResponseEntity<ResponseDTO> closeTanseedVersion(CloseTanseedVersionDTO closeTanseedVersionDTO);

	ResponseEntity<ResponseDTO> openTanseedVersion(CloseTanseedVersionDTO closeTanseedVersionDTO);

	ResponseEntity<ResponseDTO> tanseedFundReceivedStartupSave(FundReceivedStartupsDTO fundReceivedStartupsDTO);

	ResponseEntity<StartupGetDTO> adminStartupGet(FundReceivedStartupsDTO fundReceivedStartupsDTO);

	ResponseEntity<StartupGetDTO> adminCurrentStartupGet(long id);

	ResponseEntity<TanseedVersionActionsDTO> versionActions();

	ResponseEntity<CloseTanseedVersionDTO> lastRegisterationDateGet();

	ResponseEntity<ResponseDTO> updateRegistrationDate(CloseTanseedVersionDTO closeTanseedVersionDTO);

	ResponseEntity<ResponseDTO> closeRegistration(CloseTanseedVersionDTO closeTanseedVersionDTO);

	ResponseEntity<ResponseDTO> juryUnAssign(PanelRoundStartDTO unassignJuryDTO);

}