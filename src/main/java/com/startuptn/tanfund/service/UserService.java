package com.startuptn.tanfund.service;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.startuptn.tanfund.authentication.AuthenticationDTO;
import com.startuptn.tanfund.dto.DashboardDTO;
import com.startuptn.tanfund.dto.DashboardGraphDTO;
import com.startuptn.tanfund.dto.EmailLogDTO;
import com.startuptn.tanfund.dto.ErrorLogDTO;
import com.startuptn.tanfund.dto.ErrorLogListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupsListDTO;
import com.startuptn.tanfund.dto.TanseedCurrentDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.dto.UserPageDTO;

import jakarta.servlet.http.HttpServletResponse;

public interface UserService {

	ResponseEntity<UserDTO> register(UserDTO userDTO);

	ResponseEntity<AuthenticationDTO> verifyRegistration(UserDTO userDTO);

	ResponseEntity<ResponseDTO> userUpdate(UserDTO userDTO);

	ResponseEntity<ResponseDTO> resendRegisterationMail(UserDTO userDTO);

	ResponseEntity<UserPageDTO> list(UserPageDTO userPageDTO, HttpServletResponse response) throws Exception;

	ResponseEntity<UserDTO> get(long id);

	ResponseEntity<ResponseDTO> profileSave(UserDTO userDTO);

	ResponseEntity<ResponseDTO> adminInvestorProfileSave(UserDTO userDTO);

	ResponseEntity<UserDTO> profileGet(long userId);

	ResponseEntity<ResponseDTO> changePassword(UserDTO userDTO);

	ResponseEntity<UserDTO> forgotPassword(UserDTO userDTO);

	ResponseEntity<ResponseDTO> forgotPasswordUpdate(UserDTO userDTO);

	ResponseEntity<ResponseDTO> resendForgotPWOTP(UserDTO userDTO);

	ResponseEntity<ResponseDTO> userRemove(long id);

	ResponseEntity<DashboardDTO> adminDashboard();

	ResponseEntity<DashboardDTO> home();

	ResponseEntity<ResponseDTO> userActivate(long id);

	ResponseEntity<UserPageDTO> investorList(UserPageDTO userPageDTO);

	ResponseEntity<UserPageDTO> tanseedStartupsList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception;

	ResponseEntity<UserDTO> saveJury(UserDTO userDTO);

	ResponseEntity<UserPageDTO> investorJuryList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception;

	ResponseEntity<UserPageDTO> sectorJuryNameList(List<String> sectors);

	ResponseEntity<UserPageDTO> startupAdminList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception;

	String generateProductImportExcel() throws Exception;

	ResponseEntity<UserDTO> updateJury(UserDTO userDTO);

	ResponseEntity<ResponseDTO> userManualImport(MultipartFile file);

	ResponseEntity<ResponseDTO> scstUsersRemove(List<Long> userids);

	ResponseEntity<ResponseDTO> generateEoiPdf(List<Long> startupIdList);

	ResponseEntity<DashboardGraphDTO> dashboardForBdd(DashboardGraphDTO dashboardGraphDTO);

	ResponseEntity<List<String>> emailList(UserDTO userDTO);

	ResponseEntity<TanseedCurrentDTO> tanseedStartupsListV2(TanseedCurrentDTO tanseedCurrentDTO,
			HttpServletResponse response) throws Exception;

	ResponseEntity<UserPageDTO> startupAdminListV2(UserPageDTO userPageDTO);

	ResponseEntity<ResponseDTO> userFavMark(long id, String type);

	ResponseEntity<ResponseDTO> userFavUnMark(long id, String type);

	ResponseEntity<ResponseDTO> userCommentSave(long id, String type, String comments);
	
	ResponseEntity<StartupsListDTO> startupList(StartupsListDTO startupsListDTO);

	ResponseEntity<StartupsListDTO> startupDropdown();
	
	ResponseEntity<ResponseDTO> startupVerify();

	ResponseEntity<EmailLogDTO> errorGet();

	ResponseEntity<ErrorLogListDTO> getSearchMessege(ErrorLogListDTO errorLogListDTO);

	ResponseEntity<TanseedCurrentDTO> tanseedStartupsListV3(TanseedCurrentDTO tanseedCurrentDTO,
			HttpServletResponse response);
}