package com.startuptn.tanfund.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.startuptn.tanfund.authentication.AuthenticationDTO;
import com.startuptn.tanfund.authentication.AuthenticationService;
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
import com.startuptn.tanfund.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@EnableScheduling
public class UserController {

	@Autowired
	private UserService userService;

	@Autowired
	private AuthenticationService authenticationService;

	@PostMapping(value = "/login", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AuthenticationDTO> login(@RequestBody AuthenticationDTO authenticationDTO,
			HttpServletRequest request) {
		return authenticationService.login(authenticationDTO, request.getRemoteAddr());
	}

	@PostMapping(value = "/register", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserDTO> register(@RequestBody UserDTO userDTO) {
		return userService.register(userDTO);
	}

	@PostMapping(value = "/verifyregister", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<AuthenticationDTO> verifyRegistration(@RequestBody UserDTO userDTO) {
		return userService.verifyRegistration(userDTO);
	}

	@PostMapping(value = "/resendregisterationmail", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> resendRegisterationMail(@RequestBody UserDTO userDTO) {
		return userService.resendRegisterationMail(userDTO);
	}

	@PostMapping(value = "/user/update", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> userUpdate(@RequestBody UserDTO userDTO) {
		return userService.userUpdate(userDTO);
	}

	@PostMapping(value = "/user/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserPageDTO> list(@RequestBody UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception {
		return userService.list(userPageDTO, response);
	}

	@PostMapping(value = "/user/startup/admin/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserPageDTO> startupAdminList(@RequestBody UserPageDTO userPageDTO,
			HttpServletResponse response) throws Exception {
		return userService.startupAdminList(userPageDTO, response);
	}

	@GetMapping(value = "/user/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserDTO> get(@RequestParam long id) {
		return userService.get(id);
	}

	@PostMapping(value = "/userprofile/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> profileSave(@RequestBody UserDTO userDTO) {
		return userService.profileSave(userDTO);
	}

	@PostMapping(value = "/admin/userprofile/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> adminInvestorProfileSave(@RequestBody UserDTO userDTO) {
		return userService.adminInvestorProfileSave(userDTO);
	}

	@GetMapping(value = "/userprofile/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserDTO> profileGet(@RequestParam long userId) {
		return userService.profileGet(userId);
	}

	@PostMapping(value = "/userprofile/changepassword", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> changePassword(@RequestBody UserDTO userDTO) {
		return userService.changePassword(userDTO);
	}

	@PostMapping(value = "/user/forgotpassword", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserDTO> forgotPassword(@RequestBody UserDTO userDTO) {
		return userService.forgotPassword(userDTO);
	}

	@PostMapping(value = "/user/forgotpasswordupdate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> forgotPasswordUpdate(@RequestBody UserDTO userDTO) {
		return userService.forgotPasswordUpdate(userDTO);
	}

	@PostMapping(value = "/user/resendforgotpwotp", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> resendForgotPWOTP(@RequestBody UserDTO userDTO) {
		return userService.resendForgotPWOTP(userDTO);
	}

	@GetMapping(value = "/user/remove")
	public ResponseEntity<ResponseDTO> userRemove(@RequestParam long id) {
		return userService.userRemove(id);
	}

	@GetMapping(value = "/admin/dashboard")
	public ResponseEntity<DashboardDTO> adminDashboard() {
		return userService.adminDashboard();
	}

	@GetMapping(value = "/home")
	public ResponseEntity<DashboardDTO> home() {
		return userService.home();
	}

	@GetMapping(value = "/user/activate", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> userActivate(@RequestParam long id) {
		return userService.userActivate(id);
	}

	@PostMapping(value = "/user/investor/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserPageDTO> investorList(@RequestBody UserPageDTO userPageDTO) {
		return userService.investorList(userPageDTO);
	}

	@GetMapping(value = "/user/logout", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> logout(@RequestParam long userid) {
		ResponseDTO response = new ResponseDTO();
		Boolean responseStatus = authenticationService.logout(userid);
		if (responseStatus != null && responseStatus) {
			response.setResponseStatus("Success");
			response.setResponseMessage("Logged out Successfully");
			return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
		} else {
			response.setResponseStatus("Success");
			response.setResponseMessage("Logout Failed");
			return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
		}
	}

	@PostMapping(value = "/user/tanseedstartupslist", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<TanseedCurrentDTO> tanseedStartupsList(@RequestBody TanseedCurrentDTO tanseedCurrentDTO,
			HttpServletResponse response) throws Exception {
		return userService.tanseedStartupsListV2(tanseedCurrentDTO, response);
	}

	@PostMapping(value = "/jury/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserDTO> saveJury(@RequestBody UserDTO userDTO) {
		return userService.saveJury(userDTO);
	}

	@PostMapping(value = "/jury/update", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserDTO> updateJury(@RequestBody UserDTO userDTO) {
		return userService.updateJury(userDTO);
	}

	@PostMapping(value = "/investor/jury/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserPageDTO> investorJuryList(@RequestBody UserPageDTO userPageDTO,
			HttpServletResponse response) throws Exception {
		return userService.investorJuryList(userPageDTO, response);
	}

	@PostMapping(value = "/sector/jury/name/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserPageDTO> sectorJuryNameList(@RequestBody List<String> sectors) {
		return userService.sectorJuryNameList(sectors);
	}

	@PostMapping(value = "/excel/import")
	public void generateProductImportExcel() throws Exception {
		userService.generateProductImportExcel();
	}

	@PostMapping(value = "/user/excel/import")
	public ResponseEntity<ResponseDTO> userManualImport(@RequestParam("file") MultipartFile file) {
		return userService.userManualImport(file);
	}

	@PostMapping(value = "/scst/user/remove")
	public ResponseEntity<ResponseDTO> scstUsersRemove(@RequestBody List<Long> userids) {
		return userService.scstUsersRemove(userids);
	}

	@PostMapping(value = "/generate/eoi/pdf")
	public ResponseEntity<ResponseDTO> generateEoiPdf(@RequestBody List<Long> userids) {
		return userService.generateEoiPdf(userids);
	}

	@PostMapping(value = "/dd/dashboard", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<DashboardGraphDTO> dashboardForBdd(@RequestBody DashboardGraphDTO dashboardGraphDTO) {
		return userService.dashboardForBdd(dashboardGraphDTO);
	}

	@PostMapping(value = "/email/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<List<String>> emailList(@RequestBody UserDTO userDTO) {
		return userService.emailList(userDTO);
	}

	@PostMapping(value = "/user/startup/admin/listv2", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<UserPageDTO> startupAdminListV2(@RequestBody UserPageDTO userPageDTO) {
		return userService.startupAdminListV2(userPageDTO);
	}

	@PostMapping(value = "/user/fav/mark", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> userFavMark(@RequestParam long id, @RequestParam String type) {
		return userService.userFavMark(id, type);
	}

	@PostMapping(value = "/user/fav/unmark", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> userFavUnMark(@RequestParam long id, @RequestParam String type) {
		return userService.userFavUnMark(id, type);
	}

	@PostMapping(value = "/user/comments/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> userCommentSave(@RequestParam long id, @RequestParam String type,
			@RequestBody String comments) {
		return userService.userCommentSave(id, type, comments);
	}

	@PostMapping(value = "/startup/list", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupsListDTO> startupList(@RequestBody StartupsListDTO startupsListDTO) {
		return userService.startupList(startupsListDTO);
	}

	@GetMapping(value = "/startup/dropdown")
	public ResponseEntity<StartupsListDTO> startupDropdown() {
		return userService.startupDropdown();
	}
	
	@PostMapping(value = "/startup/verify")
	public ResponseEntity<ResponseDTO> startupVerify() {
		return userService.startupVerify();
	}
	
	@GetMapping("/error/get")
	public ResponseEntity<EmailLogDTO> errorGet() {
		return userService.errorGet();
	}
	
	@PostMapping(value = "/message/search")
	public ResponseEntity<ErrorLogListDTO> MessageSearch(@RequestBody ErrorLogListDTO errorLogListDTO) {
		return userService.getSearchMessege(errorLogListDTO);
	}




}