package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.security.SecureRandom;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ResourceUtils;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.util.IOUtils;
import com.itextpdf.html2pdf.HtmlConverter;
import com.startuptn.tanfund.authentication.AuthenticationDTO;
import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.authentication.JwtUserDetailsService;
import com.startuptn.tanfund.dto.BarChartGraphDTO;
import com.startuptn.tanfund.dto.DashboardDTO;
import com.startuptn.tanfund.dto.DashboardGraphDTO;
import com.startuptn.tanfund.dto.EmailLogDTO;
import com.startuptn.tanfund.dto.ErrorLogDTO;
import com.startuptn.tanfund.dto.ErrorLogListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupDetailsListDTO;
import com.startuptn.tanfund.dto.StartupsListDTO;
import com.startuptn.tanfund.dto.TanseedCurrentDTO;
import com.startuptn.tanfund.dto.TanseedCurrentDetailsDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.dto.UserPageDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.entitymodel.EmailLogModel;
import com.startuptn.tanfund.entitymodel.ErrorLogModel;
import com.startuptn.tanfund.entitymodel.ExcelActivityModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.PartnerAdminJuryModel;
import com.startuptn.tanfund.entitymodel.PartnerJuryModel;
import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBddModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupFddModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupLddModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.UserFavModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserOtpModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.entitymodel.UserRemoveLogModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.EmailLogRepository;
import com.startuptn.tanfund.repository.ErrorLogRepository;
import com.startuptn.tanfund.repository.ExcelActivityRepository;
import com.startuptn.tanfund.repository.MaintenanceTemplateRepository;
import com.startuptn.tanfund.repository.PanelRoundJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.PartnerAdminJuryRepository;
import com.startuptn.tanfund.repository.PartnerJuryRepository;
import com.startuptn.tanfund.repository.RolesRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBddRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupFddDetailsRepository;
import com.startuptn.tanfund.repository.StartupFddRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupFundHistoryRepository;
import com.startuptn.tanfund.repository.StartupJuryRepository;
import com.startuptn.tanfund.repository.StartupLddDetailsRepository;
import com.startuptn.tanfund.repository.StartupLddRepository;
import com.startuptn.tanfund.repository.StartupMarketCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.UserFavRepository;
import com.startuptn.tanfund.repository.UserOtpRepository;
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRemoveLogRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.tanseed.StartupApplicationTanseedRepository;
import com.startuptn.tanfund.service.UserService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.ActivityUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.EmailUtilV2;
import com.startuptn.tanfund.util.GeneralConfigUtil;
import com.startuptn.tanfund.util.StartupPartnerUtil;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.servlet.http.HttpServletResponse;

@Service
@EnableAsync
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private UserOtpRepository userOtpRepository;

	@Autowired
	private RolesRepository userRoleRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private StartupPartnerUtil startupPartnerUtil;

	@Autowired
	private JwtUserDetailsService jwtUserDetailsService;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private ExportInvestorsImpl exportInvestorsImpl;

	@Autowired
	private ExportStartupsImpl exportStartupsImpl;

	@Autowired
	private ExportJuriesImpl exportJuriesImpl;

	@Autowired
	private GeneralConfigUtil generalConfigUtil;

	@Autowired
	private MaintenanceTemplateRepository maintenanceTemplateRepositroy;

	@Autowired
	private PartnerJuryRepository partnerJuryRepository;

	@Autowired
	private PartnerAdminJuryRepository partnerAdminJuryRepository;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupMarketCompetitorsRepository startupMarketCompetitorsRepository;

	@Autowired
	private StartupFundHistoryRepository startupFundHistoryRepository;

	@Autowired
	private ExcelActivityRepository excelActivityRepository;

	@Autowired
	private StartupJuryRepository startupJuryRepository;

	@Autowired
	private ActivityUtil activityUtil;

	@Autowired
	private ScstUserImportServiceImpl scstUserImportServiceImpl;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private StartupPanelRoundQuestionsRepository startupPanelRoundQuestionsRepository;

	@Autowired
	private StartupPanelRoundQuestionsJuryRepository startupPanelRoundQuestionsJuryRepository;

	@Autowired
	private UserRemoveLogRepository userRemoveLogRepository;

	@Autowired
	private StartupBddRepository startupBddRepository;

	@Autowired
	private StartupLddRepository startupLddRepository;

	@Autowired
	private StartupFddRepository startupFddRepository;

	@Autowired
	private StartupFddDetailsRepository startupFddDetailsRepository;

	@Autowired
	private StartupLddDetailsRepository startupLddDetailsRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private PanelRoundJuryRepository panelRoundJuryRepository;

	@Autowired
	private PanelRoundQuestionsRepository panelRoundQuestionsRepository;

	@Autowired
	private PanelRoundQuestionsJuryRepository panelRoundQuestionsJuryRepository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

	@Autowired
	private UserFavRepository userFavRepository;

	@Autowired
	private ExportTanseedImpl exportTanseedImpl;

	@Autowired
	private EmailLogRepository emailLogRepository;

	@Autowired
	private ErrorLogRepository errorLogRepository;

	@Value("${OTPValidatityInSeconds}")
	private int OTPValidatityInSeconds;

	final DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ResponseEntity<UserDTO> register(UserDTO userDTO) {
		if (userDTO.getEmail() == null) {
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		} else {
			if (userDTO.getEmail().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_EMAIL);
			} else {
				// UserModel userModel =
				// userRepository.findByEmailIgnoreCaseAndActiveAndEnabled(userDTO.getEmail(),
				// true,
				// true);
				UserModel userModel = userRepository.findByEmailIgnoreCaseAndActive(userDTO.getEmail(), true);
				if (userModel != null)
					throw new TanfundException(ErrorEnum.EMAIL_ALREADY_EXISTS, userModel.getEmail());
			}
		}
		logger.info("Registration Started for Email :: " + userDTO.getEmail());
		if (userDTO.getRoleId() == 0) {
			throw new TanfundException(ErrorEnum.INVALID_ROLE);
		} else {
			RolesModel userRoleModel = userRoleRepository.findByIdAndActive(userDTO.getRoleId(), true);
			if (userRoleModel == null) {
				throw new TanfundException(ErrorEnum.INVALID_ROLE);
			} else {
				if (userRoleModel.getRole().equalsIgnoreCase("INVESTOR")) {
					if (userDTO.getEmail().contains("@")) {
						String fullFileName = userDTO.getEmail();
						String[] fileArray = fullFileName.split("[@]");
						String organizationName = fileArray[1];
						List<UserModel> userModelList = userRepository.findByEmailContainsIgnoreCase(organizationName);
						if (userModelList != null && userModelList.size() > 0) {
							throw new TanfundException(ErrorEnum.ORGANIZATION_ALREADY_EXISTS);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_EMAIL);
					}
				}
			}
		}
		if (userDTO.getPhone() == null) {
			throw new TanfundException(ErrorEnum.INVALID_PHONE);
		} else {
			if (userDTO.getPhone().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_PHONE);
			}
		}

		if (userDTO.getName() == null) {
			throw new TanfundException(ErrorEnum.INVALID_NAME);
		} else {
			if (userDTO.getName().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_NAME);
			}
		}

		String digits = new SecureRandom().ints(6, 48, 57).mapToObj(i -> String.valueOf((char) i))
				.collect(Collectors.joining());
		List<String> digitsList = Arrays.asList(digits.split(""));
		Collections.shuffle(digitsList);
		String otp = "";
		for (String digit : digitsList) {
			otp += digit;
		}
		AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
		String encodedOtp = Util.encrypt(otp);

		RolesModel userRoleModel = userRoleRepository.findByIdAndActive(userDTO.getRoleId(), true);
		String userName = userRoleModel.getPrefix() + (userRoleModel.getUniqueid() + 1);
		UserModel userModel = UserModel.builder().username(userName).roleid(userDTO.getRoleId()).id(userDTO.getId())
				.name(userDTO.getName()).email(userDTO.getEmail()).phone(userDTO.getPhone()).enabled(false)
				.createdby(userDTO.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
				.failedloginattempt(0).forcechangepassword(false).modifiedtimestamp(null)
				.city(userDTO.getCity() != null ? userDTO.getCity() : null).build();
		if (userDTO.getRoleId() == 3) {
			userModel.setEnabled(true);
		}

		userRoleModel.setUniqueid(userRoleModel.getUniqueid() + 1);
		userModel = userRepository.save(userModel);
		userRoleRepository.save(userRoleModel);

		if (userRoleModel.getRole().equalsIgnoreCase("JURY")) {
			UserProfileModel UserProfileModel = new UserProfileModel();
			UserProfileModel.setLinkedin(userDTO.getLinkedIn());
			UserProfileModel.setUserid(userModel.getId());
			UserProfileModel.setExpertise(userDTO.getExpertise());
			userProfileRepository.save(UserProfileModel);
			activityUtil.userProfileActivityModelSave(UserProfileModel);
			emailUtilV2.sendRegistrationMail("", userModel.getId(), userDTO.getName(), "REGISTRATION_OTP",
					userModel.getEmail(), userModel.getName(), otp);
		} else {
			UserOtpModel userOtpModel = UserOtpModel.builder().active(true).createdby(userDTO.getName())
					.createdtimestamp(ZonedDateTime.now()).otp(encodedOtp).status("GENERATED").userid(userModel.getId())
					.validity(ZonedDateTime.now().plusSeconds(OTPValidatityInSeconds)).build();
			userOtpRepository.save(userOtpModel);

			emailUtilV2.sendRegistrationMail("", userModel.getId(), userDTO.getName(), "REGISTRATION_OTP",
					userModel.getEmail(), userModel.getName(), otp);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseMessage("Registered Successfully");
		userDTO.setResponse(response);
		userDTO.setId(userModel.getId());
		return new ResponseEntity<UserDTO>(userDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<AuthenticationDTO> verifyRegistration(UserDTO userDTO) {

		AuthenticationDTO authenticationDTO = new AuthenticationDTO();
		AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);

		if (userDTO.getId() == 0) {
			if (userDTO.getUserName() == null) {
				throw new TanfundException(ErrorEnum.INVALID_USERNAME);
			} else {
				if (userDTO.getUserName().isEmpty()) {
					throw new TanfundException(ErrorEnum.INVALID_USERNAME);
				}
			}
		}
		if (userDTO.getNewPassword() == null) {
			throw new TanfundException(ErrorEnum.INVALID_PASSWORD);
		} else {
			if (userDTO.getNewPassword().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_PASSWORD);
			} else {
				try {
					// Checking integrity of password
					Util.decrypt(userDTO.getNewPassword());
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_PASSWORD);
				}
			}
		}
		UserModel userModel = null;
		if (userDTO.getId() == 0) {
			userModel = userRepository.findByUsernameAndActive(userDTO.getUserName(), true);
			if (userModel == null) {
				userModel = userRepository.findByEmailIgnoreCaseAndActive(userDTO.getUserName(), true);
				if (userModel == null) {
					throw new TanfundException(ErrorEnum.INVALID_USERNAME);
				}
			}
		} else {
			userModel = userRepository.findByIdAndActive(userDTO.getId(), true);
			if (userModel == null) {
				throw new TanfundException(ErrorEnum.INVALID_USERNAME);
			}
		}

		if (userDTO.getOtp() == null) {
			throw new TanfundException(ErrorEnum.OTP_INVALID);
		} else {
			if (userDTO.getOtp().isEmpty()) {
				throw new TanfundException(ErrorEnum.OTP_INVALID);
			} else {
				try {
					// Checking integrity of OTP
					Util.decrypt(userDTO.getOtp());
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.OTP_INVALID);
				}
			}

			UserOtpModel userOtpModel = userOtpRepository.findByOtpAndActiveAndStatus(userDTO.getOtp(), true,
					"GENERATED");
			if (userOtpModel != null) {
				long expiredMinutes = java.time.temporal.ChronoUnit.SECONDS.between(ZonedDateTime.now(),
						userOtpModel.getValidity());

				userOtpModel.setModifiedby(userDTO.getUserName());
				userOtpModel.setModifiedtimestamp(ZonedDateTime.now());

				if (expiredMinutes > 0) {
					userOtpModel.setStatus("VERIFIED");
					userOtpModel.setModifiedby(userDTO.getUserName());
					userOtpModel.setModifiedtimestamp(ZonedDateTime.now());
					userOtpRepository.save(userOtpModel);

					userModel.setEnabled(true);
					userModel.setForcechangepassword(false);
					userModel.setPassword(passwordEncoder.encode(Util.decrypt(userDTO.getNewPassword())));
					userModel.setModifiedby(userDTO.getUserName());
					userModel.setModifiedtimestamp(ZonedDateTime.now());
					userRepository.save(userModel);

					final UserDetails userDetails = jwtUserDetailsService.loadUserByUsername(userModel.getUsername());
					final String token = jwtTokenUtil.generateToken(userDetails);

					ArrayList<String> authorities = (ArrayList<String>) userDetails.getAuthorities().stream()
							.map(s -> s.getAuthority()).collect(Collectors.toList());

					authenticationDTO.setToken(token);
					authenticationDTO.setPrivileges(authorities);

					// authenticationDTO.setForceChangePassword(userModel.isForcechangepassword());
					authenticationDTO.setName(userModel.getName());
					userModel.setLastlogintime(ZonedDateTime.now());
					authenticationDTO.setUserId(userModel.getId());
					authenticationDTO.setProfileUpdated(true);
					UserProfileModel userProfile = userProfileRepository.findByUserid(userModel.getId());
					if (userProfile == null && (userModel.getRoleid() == 2 || userModel.getRoleid() == 5)) {
						authenticationDTO.setProfileUpdated(false);
					}
					if (userProfile != null && userProfile.getOrganizationlogo() != null
							&& !userProfile.getOrganizationlogo().isEmpty()) {
						String fileName = userProfile.getOrganizationlogo();
						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							authenticationDTO.setOrganizationLogoName(preSignedFileUrl);
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					RolesModel userRoleModel = userRoleRepository.findByIdAndActive(userModel.getRoleid(), true);
					authenticationDTO.setRole(userRoleModel.getRole());
					emailUtilV2.sendRegistrationSuccessMail("", userModel.getId(), userModel.getName(),
							userModel.getEmail(), "REGISTRATION_SUCCESS");
				} else {
					userOtpModel.setStatus("EXPIRED");
					userOtpRepository.save(userOtpModel);
					throw new TanfundException(ErrorEnum.OTP_EXPIRED);
				}
			} else {
				throw new TanfundException(ErrorEnum.OTP_INVALID);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<AuthenticationDTO>(authenticationDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> resendRegisterationMail(UserDTO userDTO) {

		UserModel userModel = null;
		if (userDTO.getId() > 0) {
			userModel = userRepository.findByIdAndActive(userDTO.getId(), true);
			if (userModel == null)
				throw new TanfundException(ErrorEnum.REGISTRATION_FAILED);
		} else {
			userModel = userRepository.findByEmailIgnoreCaseAndActive(userDTO.getEmail(), true);
			if (userModel == null)
				throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		}

//		RolesModel userRoleModel = userRoleRepository.findByIdAndActive(userModel.getRoleid(), true);

		List<UserOtpModel> userOtpModelList = userOtpRepository.findByUseridAndActiveAndStatus(userModel.getId(), true,
				"GENERATED");

		if (userOtpModelList != null && userOtpModelList.size() > 0) {

			for (UserOtpModel userOtpModel : userOtpModelList) {
				userOtpModel.setStatus("INVALIDATED");
				userOtpModel.setModifiedby(userModel.getUsername());
				userOtpModel.setModifiedtimestamp(ZonedDateTime.now());
				userOtpRepository.save(userOtpModel);
			}

			String digits = new SecureRandom().ints(6, 48, 57).mapToObj(i -> String.valueOf((char) i))
					.collect(Collectors.joining());
			List<String> digitsList = Arrays.asList(digits.split(""));
			Collections.shuffle(digitsList);
			String otp = "";
			for (String digit : digitsList) {
				otp += digit;
			}
			AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			String encodedOtp = Util.encrypt(otp);

			UserOtpModel userOtpModel = UserOtpModel.builder().active(true).createdby(userModel.getName())
					.createdtimestamp(ZonedDateTime.now()).otp(encodedOtp).status("GENERATED").userid(userModel.getId())
					.validity(ZonedDateTime.now().plusSeconds(OTPValidatityInSeconds)).build();
			userOtpRepository.save(userOtpModel);

			// emailUtil.sendRegistrationMail("", userModel.getId(), userModel.getName(),
			// userRoleModel.getRole(),
			// userModel.getEmail(), userModel.getUsername(), otp);

			emailUtilV2.sendRegistrationMail("", userModel.getId(), userDTO.getName(), "REGISTRATION_OTP",
					userModel.getEmail(), userModel.getName(), otp);

		} else {
			userOtpModelList = userOtpRepository.findByUseridAndActiveAndStatus(userModel.getId(), true, "EXPIRED");

			if (userOtpModelList != null && userOtpModelList.size() > 0) {

				String digits = new SecureRandom().ints(6, 48, 57).mapToObj(i -> String.valueOf((char) i))
						.collect(Collectors.joining());
				List<String> digitsList = Arrays.asList(digits.split(""));
				Collections.shuffle(digitsList);
				String otp = "";
				for (String digit : digitsList) {
					otp += digit;
				}
				AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
				String encodedOtp = Util.encrypt(otp);

				UserOtpModel userOtpModel = UserOtpModel.builder().active(true).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).otp(encodedOtp).status("GENERATED")
						.userid(userModel.getId()).validity(ZonedDateTime.now().plusSeconds(OTPValidatityInSeconds))
						.build();
				userOtpRepository.save(userOtpModel);

				// emailUtil.sendRegistrationMail("", userModel.getId(), userModel.getName(),
				// userRoleModel.getRole(),
				// userModel.getEmail(), userModel.getUsername(), otp);

				emailUtilV2.sendRegistrationMail("", userModel.getId(), userDTO.getName(), "REGISTRATION_OTP",
						userModel.getEmail(), userModel.getName(), otp);

			} else {

				userOtpModelList = userOtpRepository.findByUseridAndActiveAndStatus(userModel.getId(), true,
						"VERIFIED");
				if (userOtpModelList != null && userOtpModelList.size() > 0) {
					throw new TanfundException(ErrorEnum.USER_VERIFIED);
				} else {
					throw new TanfundException(ErrorEnum.REGISTRATION_FAILED);
				}
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseMessage("OTP ReSent Successfully");
		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> userUpdate(UserDTO userDTO) {

		UserModel userModel = userRepository.findByIdAndActive(userDTO.getId(), true);
		if (userModel != null) {

			userModel.setName(userDTO.getName());
			userModel.setCity(userDTO.getCity() != null ? userDTO.getCity() : userModel.getCity());
			userModel.setPhone(userDTO.getPhone());
			userModel.setModifiedby(jwtTokenUtil.getUserName());
			userModel.setModifiedtimestamp(ZonedDateTime.now());
			userRepository.save(userModel);
			if (userModel.getRoleid() == 3) {
				UserProfileModel UserProfileModel = userProfileRepository.findByUserid(userDTO.getId());
				UserProfileModel.setLinkedin(userDTO.getLinkedIn());
				UserProfileModel.setExpertise(userDTO.getExpertise());
				userProfileRepository.save(UserProfileModel);
				activityUtil.userProfileActivityModelSave(UserProfileModel);
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<UserPageDTO> list(UserPageDTO userPageDTO, HttpServletResponse response) throws Exception {
		ResponseDTO responseDTO = new ResponseDTO();
		Pageable paging = null;
		Pageable profilePaging = null;
		Page<UserModel> userModelPageList = null;
		Page<UserProfileModel> userProfileModelPageList = null;
		List<UserModel> userModelList = new ArrayList<UserModel>();
		List<UserDTO> userDTOList = new ArrayList<UserDTO>();
		RolesModel userRoleModel = null;

		if (userPageDTO.getRoleId() == 0) {
			throw new TanfundException(ErrorEnum.INVALID_ROLE);
		} else {
			userRoleModel = userRoleRepository.findByIdAndActive(userPageDTO.getRoleId(), true);
			if (userRoleModel == null)
				throw new TanfundException(ErrorEnum.INVALID_ROLE);
		}

		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("enabled").ascending().and(Sort.by("createdtimestamp").descending()));
			profilePaging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize());
		} else {
			paging = PageRequest.of(0, 25,
					Sort.by("enabled").ascending().and(Sort.by("createdtimestamp").descending()));
			profilePaging = PageRequest.of(0, 25);
		}

		boolean downloadAll = false;
		if (userPageDTO.getDownload() != null && !userPageDTO.getDownload().isEmpty()) {
			if (userPageDTO.getDownload().equalsIgnoreCase("All")) {
				downloadAll = true;
			}
		}
		if (downloadAll) {
			profilePaging = PageRequest.of(0, 100000000, Sort.by("name").ascending());
			userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), true, profilePaging);
			if (userModelPageList != null)
				userModelList = userModelPageList.getContent();
		} else {
			if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {

				paging = PageRequest.of(0, userPageDTO.getListSize() > 0 ? userPageDTO.getListSize() : 50,
						Sort.by("enabled").ascending().and(Sort.by("createdtimestamp").descending()));
				profilePaging = PageRequest.of(0, 25);

				if (userPageDTO.getActive() == 0) {
					userModelPageList = userRepository.findByRoleidAndActiveAndNameContainingIgnoreCase(
							userPageDTO.getRoleId(), false, userPageDTO.getSearchString(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				} else if (userPageDTO.getActive() == 1) {
					userModelPageList = userRepository.findByRoleidAndActiveAndNameContainingIgnoreCase(
							userPageDTO.getRoleId(), true, userPageDTO.getSearchString(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				} else {
					userModelPageList = userRepository.findByRoleidAndNameContainingIgnoreCase(userPageDTO.getRoleId(),
							userPageDTO.getSearchString(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				}
			} else {
				if (userPageDTO.getRoleId() == 5) {
					if (userPageDTO.getInvestorProfileType() == 0) {
						userProfileModelPageList = userProfileRepository.findByRoleidAndAccepttermsandconditions(5,
								false, profilePaging);
						for (UserProfileModel userProfileModel : userProfileModelPageList) {
							if (userPageDTO.getActive() == 0) {
								UserModel userModel = userRepository.findByIdAndActive(userProfileModel.getUserid(),
										false);
								if (userModel != null)
									userModelList.add(userModel);
							} else if (userPageDTO.getActive() == 1) {
								UserModel userModel = userRepository.findByIdAndActive(userProfileModel.getUserid(),
										true);
								if (userModel != null)
									userModelList.add(userModel);
							} else {
								UserModel userModel = userRepository.findById(userProfileModel.getUserid());
								if (userModel != null)
									userModelList.add(userModel);
							}
						}
					} else if (userPageDTO.getInvestorProfileType() == 1) {
						userProfileModelPageList = userProfileRepository.findByRoleidAndAccepttermsandconditions(5,
								true, profilePaging);
						for (UserProfileModel userProfileModel : userProfileModelPageList) {
							if (userPageDTO.getActive() == 0) {
								UserModel userModel = userRepository.findByIdAndActive(userProfileModel.getUserid(),
										false);
								if (userModel != null)
									userModelList.add(userModel);
							} else if (userPageDTO.getActive() == 1) {
								UserModel userModel = userRepository.findByIdAndActive(userProfileModel.getUserid(),
										true);
								if (userModel != null)
									userModelList.add(userModel);
							} else {
								UserModel userModel = userRepository.findById(userProfileModel.getUserid());
								if (userModel != null)
									userModelList.add(userModel);
							}
						}
					} else {
						if (userPageDTO.getActive() == 0) {
							userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), false,
									paging);
							if (userModelPageList != null)
								userModelList = userModelPageList.getContent();
						} else if (userPageDTO.getActive() == 1) {
							userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), true,
									paging);
							if (userModelPageList != null)
								userModelList = userModelPageList.getContent();
						} else {
							userModelPageList = userRepository.findByRoleid(userPageDTO.getRoleId(), paging);
							if (userModelPageList != null)
								userModelList = userModelPageList.getContent();
						}
					}
				} else {
					if (userPageDTO.getActive() == 0) {
						userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), false,
								paging);
						if (userModelPageList != null)
							userModelList = userModelPageList.getContent();
					} else if (userPageDTO.getActive() == 1) {
						userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), true, paging);
						if (userModelPageList != null)
							userModelList = userModelPageList.getContent();
					} else {
						userModelPageList = userRepository.findByRoleid(userPageDTO.getRoleId(), paging);
						if (userModelPageList != null)
							userModelList = userModelPageList.getContent();
					}
				}
			}
		}
		if (userModelList != null && userModelList.size() > 0) {
			if (userPageDTO.getDownload() != null && !userPageDTO.getDownload().isEmpty()) {

				if (userPageDTO.getDownload().equalsIgnoreCase("All")) {
					if (userPageDTO.getEmail() != null && userPageDTO.getEmail().size() > 0) {

						ExcelActivityModel excelActivityModel = new ExcelActivityModel();
						UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
						excelActivityModel.setUserid(userModel.getId());
						excelActivityModel.setExcel("User List - Email");
						excelActivityModel.setDownloadedtime(ZonedDateTime.now());
						excelActivityRepository.save(excelActivityModel);

						if (userPageDTO.getRoleId() == 3) {
							exportJuriesImpl.exportJuriesEmail(userModelList, userPageDTO.getEmail());
						} else if (userPageDTO.getRoleId() == 4) {
							exportStartupsImpl.exportStartupsEmail(userModelList, userPageDTO.getEmail());
						} else if (userPageDTO.getRoleId() == 5) {
							exportInvestorsImpl.exportInvestorsEmail(userModelList, userPageDTO.getEmail());
						}
					}
				} else {
					ExcelActivityModel excelActivityModel = new ExcelActivityModel();
					UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
					excelActivityModel.setUserid(userModel.getId());
					excelActivityModel.setExcel("User List");
					excelActivityModel.setDownloadedtime(ZonedDateTime.now());
					excelActivityRepository.save(excelActivityModel);
					if (userPageDTO.getRoleId() == 3) {
						exportJuriesImpl.exportJuries(userModelList, response);
					} else if (userPageDTO.getRoleId() == 4) {
						exportStartupsImpl.exportStartups(userModelList, response);
					} else if (userPageDTO.getRoleId() == 5) {
						exportInvestorsImpl.exportInvestors(userModelList, response);
					}
				}
			} else {
				userDTOList = userModelList.stream().map(userModel -> constructUserResponseModels(userModel))
						.collect(Collectors.toList());

				if (userPageDTO.getRoleId() == 5
						&& (userPageDTO.getInvestorProfileType() == 1 || userPageDTO.getInvestorProfileType() == 0)) {
					if (userProfileModelPageList != null) {
						userPageDTO.setTotalPages(userProfileModelPageList.getTotalPages());
						userPageDTO.setCount(userProfileModelPageList.getTotalElements());
					} else {
						userPageDTO.setTotalPages(0);
						userPageDTO.setCount(0);
					}
				} else {
					if (userModelPageList != null) {
						userPageDTO.setTotalPages(userModelPageList.getTotalPages());
						userPageDTO.setCount(userModelPageList.getTotalElements());
					}
				}
				userPageDTO.setResponseModelList(userDTOList);
			}
		} else {

			userPageDTO.setTotalPages(0);
			userPageDTO.setCount(0);
			userPageDTO.setResponseModelList(userDTOList);
		}
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserDTO> get(long id) {
		ResponseDTO responseDTO = new ResponseDTO();
		UserModel userModel = userRepository.findByIdAndActive(id, true);
		UserDTO userDTO = new UserDTO();
		if (userModel != null) {
			userDTO = constructUserResponseModels(userModel);
		}
		responseDTO.setResponseStatus("Success");
		userDTO.setResponse(responseDTO);
		return new ResponseEntity<UserDTO>(userDTO, HttpStatus.OK);
	}

	private UserDTO constructUserResponseModels(UserModel userModel) {

		UserProfileModel userProfileModel = userProfileRepository.findByUserid(userModel.getId());
		UserDTO userDTO = null;
		if (userProfileModel != null) {
			userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid()).name(userModel.getName())
					.email(userModel.getEmail()).phone(userModel.getPhone()).accountVerified(userModel.isEnabled())
					.active(userModel.isActive()).organizationBrief(userProfileModel.getOrganizationbrief())
					.organizationType(userProfileModel.getOrganizationtype())
					.organizationType(userProfileModel.getOrganizationtype()).city(userProfileModel.getCity())
					.preferredSectors(userProfileModel.getPreferredsectors() != null
							? Arrays.asList(userProfileModel.getPreferredsectors().split("#"))
							: null)
					.build();

			if (userProfileModel.getOrganizationlogo() != null && !userProfileModel.getOrganizationlogo().isEmpty()) {
				String fileName = userProfileModel.getOrganizationlogo();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					userDTO.setOrganizationLogoName(preSignedFileUrl);
					userDTO.setOrganizationLogo("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (userModel.getRoleid() == 3 || userModel.getRoleid() == 5) {
				UserProfileModel UserProfileModel = userProfileRepository.findByUserid(userModel.getId());
				if (UserProfileModel != null) {
					userDTO.setAcceptTermsAndConditions(UserProfileModel.isAccepttermsandconditions());
					userDTO.setLinkedIn(UserProfileModel.getLinkedin());
					userDTO.setExpertise(UserProfileModel.getExpertise());
				}
			}

			StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationTanseedModel != null) {
				userDTO.setCity(startupApplicationTanseedModel.getCity());
				userDTO.setSector(startupApplicationTanseedModel.getSector());
			}
		} else {
			userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid()).name(userModel.getName())
					.email(userModel.getEmail()).phone(userModel.getPhone()).accountVerified(userModel.isEnabled())
					.active(userModel.isActive()).build();
		}

		return userDTO;
	}

	private UserDTO constructUserResponseModelsV2(UserModel userModel, UserModel investorModel) {

		UserProfileModel userProfileModel = userProfileRepository.findByUserid(userModel.getId());
		UserDTO userDTO = null;
		if (userProfileModel != null) {
			userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid()).name(userModel.getName())
					.email(userModel.getEmail()).phone(userModel.getPhone()).accountVerified(userModel.isEnabled())
					.active(userModel.isActive()).organizationBrief(userProfileModel.getOrganizationbrief())
					.organizationType(userProfileModel.getOrganizationtype()).linkedIn(userProfileModel.getLinkedin())
					.expertise(userProfileModel.getOrganizationtype() != null ? userProfileModel.getOrganizationtype()
							: userProfileModel.getExpertise())
					.city(userProfileModel.getCity())
					.preferredSectors(userProfileModel.getPreferredsectors() != null
							? Arrays.asList(userProfileModel.getPreferredsectors().split("#"))
							: null)
					.build();

			if (userProfileModel.getOrganizationlogo() != null && !userProfileModel.getOrganizationlogo().isEmpty()) {
				String fileName = userProfileModel.getOrganizationlogo();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					userDTO.setOrganizationLogoName(preSignedFileUrl);
					userDTO.setOrganizationLogo("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (userModel.getRoleid() == 3 || userModel.getRoleid() == 5) {
				UserProfileModel UserProfileModel = userProfileRepository.findByUserid(userModel.getId());
				if (UserProfileModel != null) {
					userDTO.setAcceptTermsAndConditions(UserProfileModel.isAccepttermsandconditions());
					userDTO.setLinkedIn(UserProfileModel.getLinkedin());
					userDTO.setExpertise(UserProfileModel.getExpertise());
				}
			}

			StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationTanseedModel != null) {
				userDTO.setCity(startupApplicationTanseedModel.getCity());
				userDTO.setSector(startupApplicationTanseedModel.getSector());
			}
		} else {
			userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid()).name(userModel.getName())
					.email(userModel.getEmail()).phone(userModel.getPhone()).accountVerified(userModel.isEnabled())
					.active(userModel.isActive()).build();
		}
		PartnerJuryModel partnerJuryModel = partnerJuryRepository
				.findByPartnerorinvestoridAndJuryidAndActive(investorModel.getId(), userModel.getId(), true);
		if (partnerJuryModel != null) {
			if (partnerJuryModel.isAbsent()) {
				userDTO.setMarkAsPresent(true);
			} else {
				userDTO.setMarkAsPresent(false);
			}
		}

		return userDTO;
	}

	public ResponseEntity<TanseedCurrentDTO> tanseedStartupsListV2(TanseedCurrentDTO tanseedCurrentDTO,
			HttpServletResponse response) throws Exception {

		ResponseDTO responseDTO = new ResponseDTO();
		Pageable paging = null;
		Page<StartupApplicationTanseedModel> startupApplicationTanseedModelPage = null;

		boolean download = false;
		if (tanseedCurrentDTO.getDownload() != null && !tanseedCurrentDTO.getDownload().isEmpty()) {
			download = true;
		}

		if (tanseedCurrentDTO.getPageNumber() > 0 && tanseedCurrentDTO.getListSize() > 0) {
			paging = PageRequest.of(tanseedCurrentDTO.getPageNumber() - 1, tanseedCurrentDTO.getListSize(),
					Sort.by("createdtimestamp").ascending());
		} else {
			paging = PageRequest.of(0, 12, Sort.by("createdtimestamp").ascending());
		}

		Specification<StartupApplicationTanseedModel> combinedSpec = null;
		Specification<StartupApplicationTanseedModel> sectorSpec = null;
		Specification<StartupApplicationTanseedModel> citySpec = null;
		Specification<StartupApplicationTanseedModel> searchStringSpec = null;

		Specification<StartupApplicationTanseedModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		Specification<StartupApplicationTanseedModel> termsSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("accepttanseedterms"), tanseedCurrentDTO.isAcceptTanseedTerms());

		if (tanseedCurrentDTO.getSector() != null && !tanseedCurrentDTO.getSector().isEmpty()
				&& !tanseedCurrentDTO.getSector().equalsIgnoreCase("ALL")) {
			sectorSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("sector"),
					tanseedCurrentDTO.getSector());
		}

		if (tanseedCurrentDTO.getCity() != null && !tanseedCurrentDTO.getCity().isEmpty()
				&& !tanseedCurrentDTO.getCity().equalsIgnoreCase("ALL")) {
			citySpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("city"),
					tanseedCurrentDTO.getCity());
		}

		if (tanseedCurrentDTO.getSearchString() != null && !tanseedCurrentDTO.getSearchString().isEmpty()) {
			searchStringSpec = (root, query, criteriaBuilder) -> {
				Subquery<String> subquery = query.subquery(String.class);
				Root<UserModel> subUser = subquery.from(UserModel.class);
				subquery.select(subUser.get("id"))
						.where(criteriaBuilder.and(
								criteriaBuilder.like(criteriaBuilder.lower(subUser.get("name")),
										"%" + tanseedCurrentDTO.getSearchString().toLowerCase() + "%"),
								criteriaBuilder.equal(subUser.get("active"), true)));
				return criteriaBuilder.in(root.get("userid")).value(subquery);
			};
		}

		combinedSpec = Specification.where(activeSpec).and(termsSpec).and(sectorSpec).and(citySpec)
				.and(searchStringSpec);
		List<StartupApplicationTanseedModel> startupApplicationTanseedModelList = new ArrayList<>();
		if (tanseedCurrentDTO.getDownload() != null && tanseedCurrentDTO.getDownload().equalsIgnoreCase("All")) {
			startupApplicationTanseedModelList = startupApplicationTanseedRepository.findAll(combinedSpec);
		} else {
			startupApplicationTanseedModelPage = startupApplicationTanseedRepository.findAll(combinedSpec, paging);
			if (startupApplicationTanseedModelPage != null && startupApplicationTanseedModelPage.getContent() != null
					&& startupApplicationTanseedModelPage.getContent().size() > 0) {
				startupApplicationTanseedModelList = startupApplicationTanseedModelPage.getContent();
			}

		}
		if (startupApplicationTanseedModelList != null && startupApplicationTanseedModelList.size() > 0) {

			List<TanseedCurrentDetailsDTO> tanseedCurrentDetailsDTO = startupApplicationTanseedModelList.stream()
					.map(startupApplicationTanseedModel -> constructTanseedUsers(startupApplicationTanseedModel))
					.collect(Collectors.toList());
			if (download) {
				exportTanseedImpl.exportTanseedStartups(startupApplicationTanseedModelList,
						tanseedCurrentDTO.getEmails(), false);
			} else {
				tanseedCurrentDTO.setResponseModelList(tanseedCurrentDetailsDTO);
				tanseedCurrentDTO.setCount(startupApplicationTanseedModelPage.getTotalElements());
				tanseedCurrentDTO.setTotalPages(startupApplicationTanseedModelPage.getTotalPages());
			}

		}
		responseDTO.setResponseStatus("Success");
		tanseedCurrentDTO.setResponse(responseDTO);
		return new ResponseEntity<TanseedCurrentDTO>(tanseedCurrentDTO, HttpStatus.OK);

	}

	private TanseedCurrentDetailsDTO constructTanseedUsers(
			StartupApplicationTanseedModel startupApplicationTanseedModel) {

		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd MMM, yyyy");
		String appliedDate = startupApplicationTanseedModel.getModifiedtimestamp() != null
				? startupApplicationTanseedModel.getModifiedtimestamp().format(dft)
				: startupApplicationTanseedModel.getCreatedtimestamp().format(dft);

		UserModel userModel = userRepository.findById(startupApplicationTanseedModel.getUserid());
		TanseedCurrentDetailsDTO tanseedCurrentDetailsDTO = TanseedCurrentDetailsDTO.builder()
				.id(startupApplicationTanseedModel.getUserid()).name(userModel.getName()).appliedDate(appliedDate)
				.email(userModel.getEmail()).phone(userModel.getPhone())
				.sector(startupApplicationTanseedModel.getSector()).city(startupApplicationTanseedModel.getCity())
				.build();
		return tanseedCurrentDetailsDTO;
	}

	public ResponseEntity<ResponseDTO> profileSave(UserDTO userDTO) {
		ResponseDTO responseDTO = new ResponseDTO();
		String awsFileName = "";

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		UserProfileModel userProfile = userProfileRepository.findByUserid(userModel.getId());

		if (userDTO.getOrganizationLogo() != null && !userDTO.getOrganizationLogo().toString().isEmpty()
				&& userDTO.getOrganizationLogo().length > 0) {

			if (!Arrays.equals(userDTO.getOrganizationLogo(), "somevalue".getBytes())) {
				InputStream targetStream = new ByteArrayInputStream(userDTO.getOrganizationLogo());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (userDTO.getOrganizationLogoName().isEmpty() || !userDTO.getOrganizationLogoName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = userDTO.getOrganizationLogoName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					awsFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}
				if (awsFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (userProfile != null && userProfile.getOrganizationlogo() != null
							&& !userProfile.getOrganizationlogo().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(userProfile.getOrganizationlogo(),
									userProfile.getOrganizationlogo(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: " + userProfile.getOrganizationlogo());
						}
					}
				}
			} else {
				awsFileName = userProfile.getOrganizationlogo();
			}
		}

		userProfile = UserProfileModel.builder().userid(userModel.getId()).id(userDTO.getProfileId())
				.roleid(userModel.getRoleid()).fundingprogramversionconfigid(userDTO.getFundingProgramVersionConfigId())
				.organizationtype(userDTO.getOrganizationType()).organizationbrief(userDTO.getOrganizationBrief())
				.estdyear(userDTO.getEstdYear()).city(userDTO.getCity()).state(userDTO.getState())
				.country(userDTO.getCountry()).noofportfoliostartups(userDTO.getNoOfPortfolioStartups())
				.website(userDTO.getWebsite()).pocname(userDTO.getPocName()).designation(userDTO.getPocDesignation())
				.linkedin(userDTO.getLinkedIn()).portfolio(userDTO.getPortfolio()).twitter(userDTO.getTwitter())
				.preferredsectors(
						userDTO.getPreferredSectors() != null ? String.join("#", userDTO.getPreferredSectors()) : null)
				.investticketsize(
						userDTO.getInvestTicketSize() != null ? String.join("#", userDTO.getInvestTicketSize()) : null)

				.startupstages(userDTO.getStartupStages() != null ? String.join("#", userDTO.getStartupStages()) : null)
				.fundingstatuses(
						userDTO.getFundingStatuses() != null ? String.join("#", userDTO.getFundingStatuses()) : null)
				.geopreferences(
						userDTO.getGeoPreferences() != null ? String.join("#", userDTO.getGeoPreferences()) : null)
				.opentocoinvest(userDTO.isOpenToCoInvest())
				.revenuestage(userDTO.getRevenueStage() != null ? String.join("#", userDTO.getRevenueStage()) : null)
				.startupevaluation(userDTO.getStartupEvaluation()).comments(userDTO.getComments())

				.investmentinstrumenttype(userDTO.getInvestmentInstrumentType() != null
						? String.join("#", userDTO.getInvestmentInstrumentType())
						: null)
				.businessmodels(
						userDTO.getBusinessModels() != null ? String.join("#", userDTO.getBusinessModels()) : null)
				.organizationlogo(awsFileName).accepttermsandconditions(userDTO.isAcceptTermsAndConditions())
				.totalinvestmentcommitted(userDTO.getTotalInvestmentCommitted()).aun(userDTO.getAun())
				.investedintnbasedstartup(userDTO.isInvestedInTNbasedStartup())
				.noofstartupsinpipeline(userDTO.getNoOfStartupsInPipeline()).pocemail(userDTO.getPocEmail())
				.pocphone(userDTO.getPocPhone()).startupevaluationother(userDTO.getStartupEvaluationOther())
				.expectedvaluation(userDTO.getExpectedValuation())
				.investmentcharacterstics(userDTO.getInvestmentCharacterstics() != null
						? String.join("#", userDTO.getInvestmentCharacterstics())
						: null)
				.minrevenue(userDTO.getMinRevenue() != null ? String.join("#", userDTO.getMinRevenue()) : null)
				.acceptprivacypolicy(userDTO.isAcceptPrivacyPolicy()).build();

//		if (userDTO.getOrganizationType() != null
//				&& userDTO.getOrganizationType().equalsIgnoreCase("StartupTN TANSEED")) {
//			int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
//
//			FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
//					.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
//			String organizationType = "";
//			if (fundingProgramVersionConfigModel != null) {
//				organizationType = "StartupTN TANSEED " + fundingProgramVersionConfigModel.getVersion();
//				userProfile.setOrganizationtype(organizationType);
//			}
//
//		} else {
//			userProfile.setOrganizationtype(userDTO.getOrganizationType());
//		}
		userProfile.setOrganizationtype(userDTO.getOrganizationType());

		userProfile = userProfileRepository.save(userProfile);
		activityUtil.userProfileActivityModelSave(userProfile);

		userModel.setEmail(userDTO.getEmail());
		userModel.setPhone(userDTO.getPhone());
		userModel.setName(userDTO.getName());
		userRepository.save(userModel);
		if (userProfile.getRoleid() == 5) {
			if (userProfile.getFundingstatuses() != null && userProfile.getPreferredsectors() != null
					&& userProfile.getInvestticketsize() != null && userProfile.getStartupstages() != null
					&& userProfile.getRevenuestage() != null && userProfile.getInvestmentinstrumenttype() != null
					&& userProfile.getBusinessmodels() != null && userProfile.getOrganizationtype() != null) {
				startupPartnerUtil.assignStartupToPartner(userProfile, userDTO.getName());
			}

			if (userProfile.getOrganizationtype() != null
					&& userProfile.getOrganizationtype().equalsIgnoreCase(generalConfigUtil.tanseedInvestorKey())) {
				// startupPartnerUtil.assignStartupToTanseedPartner(userProfile,
				// userDTO.getName());
			}
		}
		userDTO = new UserDTO();
		userDTO.setId(userProfile.getUserid());
		userDTO.setProfileId(userProfile.getId());
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> adminInvestorProfileSave(UserDTO userDTO) {
		ResponseDTO responseDTO = new ResponseDTO();
		String awsFileName = "";

		UserProfileModel userProfile = userProfileRepository.findById(userDTO.getId());

		UserModel userModel = userRepository.findByIdAndActive(userProfile.getUserid(), true);

		if (userDTO.getOrganizationLogo() != null && !userDTO.getOrganizationLogo().toString().isEmpty()
				&& userDTO.getOrganizationLogo().length > 0) {

			if (!Arrays.equals(userDTO.getOrganizationLogo(), "somevalue".getBytes())) {
				InputStream targetStream = new ByteArrayInputStream(userDTO.getOrganizationLogo());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (userDTO.getOrganizationLogoName().isEmpty() || !userDTO.getOrganizationLogoName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = userDTO.getOrganizationLogoName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					awsFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}
				if (awsFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (userProfile != null && userProfile.getOrganizationlogo() != null
							&& !userProfile.getOrganizationlogo().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(userProfile.getOrganizationlogo(),
									userProfile.getOrganizationlogo(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: " + userProfile.getOrganizationlogo());
						}
					}
				}
			} else {
				awsFileName = userProfile.getOrganizationlogo();
			}
		}

		userProfile = UserProfileModel.builder().userid(userModel.getId()).id(userDTO.getProfileId())
				.roleid(userModel.getRoleid()).fundingprogramversionconfigid(userDTO.getFundingProgramVersionConfigId())
				.organizationtype(userDTO.getOrganizationType()).organizationbrief(userDTO.getOrganizationBrief())
				.estdyear(userDTO.getEstdYear()).city(userDTO.getCity()).state(userDTO.getState())
				.country(userDTO.getCountry()).noofportfoliostartups(userDTO.getNoOfPortfolioStartups())
				.website(userDTO.getWebsite()).pocname(userDTO.getPocName()).designation(userDTO.getPocDesignation())
				.linkedin(userDTO.getLinkedIn()).portfolio(userDTO.getPortfolio()).twitter(userDTO.getTwitter())
				.preferredsectors(
						userDTO.getPreferredSectors() != null ? String.join("#", userDTO.getPreferredSectors()) : null)
				.investticketsize(
						userDTO.getInvestTicketSize() != null ? String.join("#", userDTO.getInvestTicketSize()) : null)

				.startupstages(userDTO.getStartupStages() != null ? String.join("#", userDTO.getStartupStages()) : null)
				.fundingstatuses(
						userDTO.getFundingStatuses() != null ? String.join("#", userDTO.getFundingStatuses()) : null)
				.geopreferences(
						userDTO.getGeoPreferences() != null ? String.join("#", userDTO.getGeoPreferences()) : null)
				.opentocoinvest(userDTO.isOpenToCoInvest())
				.revenuestage(userDTO.getRevenueStage() != null ? String.join("#", userDTO.getRevenueStage()) : null)
				.startupevaluation(userDTO.getStartupEvaluation()).comments(userDTO.getComments())

				.investmentinstrumenttype(userDTO.getInvestmentInstrumentType() != null
						? String.join("#", userDTO.getInvestmentInstrumentType())
						: null)
				.businessmodels(
						userDTO.getBusinessModels() != null ? String.join("#", userDTO.getBusinessModels()) : null)
				.organizationlogo(awsFileName).accepttermsandconditions(userDTO.isAcceptTermsAndConditions())
				.totalinvestmentcommitted(userDTO.getTotalInvestmentCommitted()).aun(userDTO.getAun())
				.investedintnbasedstartup(userDTO.isInvestedInTNbasedStartup())
				.noofstartupsinpipeline(userDTO.getNoOfStartupsInPipeline()).pocemail(userDTO.getPocEmail())
				.pocphone(userDTO.getPocPhone()).startupevaluationother(userDTO.getStartupEvaluationOther())
				.expectedvaluation(userDTO.getExpectedValuation())
				.investmentcharacterstics(userDTO.getInvestmentCharacterstics() != null
						? String.join("#", userDTO.getInvestmentCharacterstics())
						: null)
				.minrevenue(userDTO.getMinRevenue() != null ? String.join("#", userDTO.getMinRevenue()) : null)
				.acceptprivacypolicy(userDTO.isAcceptPrivacyPolicy()).build();

		userProfile = userProfileRepository.save(userProfile);
		activityUtil.userProfileActivityModelSave(userProfile);

		userModel.setEmail(userDTO.getEmail());
		userModel.setPhone(userDTO.getPhone());
		userModel.setName(userDTO.getName());
		userRepository.save(userModel);
		if (userProfile.getRoleid() == 5) {
			if (userProfile.getFundingstatuses() != null && userProfile.getPreferredsectors() != null
					&& userProfile.getInvestticketsize() != null && userProfile.getStartupstages() != null
					&& userProfile.getRevenuestage() != null && userProfile.getInvestmentinstrumenttype() != null
					&& userProfile.getBusinessmodels() != null && userProfile.getOrganizationtype() != null) {
				startupPartnerUtil.assignStartupToPartner(userProfile, userDTO.getName());
			}
		}
		userDTO = new UserDTO();
		userDTO.setId(userProfile.getUserid());
		userDTO.setProfileId(userProfile.getId());
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<UserDTO> profileGet(long userId) {
		ResponseDTO responseDTO = new ResponseDTO();
		UserDTO userDTO = new UserDTO();
		UserModel userModel = userRepository.findByIdAndActive(userId, true);
		UserProfileModel userProfile = userProfileRepository.findByUserid(userId);
		if (userProfile != null) {

			userDTO = UserDTO.builder().id(userProfile.getId()).roleId(userModel.getRoleid())
					.profileId(userProfile.getId()).name(userModel.getName()).phone(userModel.getPhone())
					.email(userModel.getEmail()).organizationType(userProfile.getOrganizationtype())
					.organizationBrief(userProfile.getOrganizationbrief())
					.organizationLogoName(userProfile.getOrganizationlogo()).estdYear(userProfile.getEstdyear())
					.city(userProfile.getCity()).state(userProfile.getState()).country(userProfile.getCountry())
					.noOfPortfolioStartups(userProfile.getNoofportfoliostartups()).website(userProfile.getWebsite())
					.pocName(userProfile.getPocname()).pocDesignation(userProfile.getDesignation())
					.linkedIn(userProfile.getLinkedin()).portfolio(userProfile.getPortfolio())
					.twitter(userProfile.getTwitter()).openToCoInvest(userProfile.isOpentocoinvest())
					.preferredSectors(userProfile.getPreferredsectors() != null
							? Arrays.asList(userProfile.getPreferredsectors().split("#"))
							: null)
					.investTicketSize(userProfile.getInvestticketsize() != null
							? Arrays.asList(userProfile.getInvestticketsize().split("#"))
							: null)

					.startupStages(userProfile.getStartupstages() != null
							? Arrays.asList(userProfile.getStartupstages().split("#"))
							: null)
					.fundingStatuses(userProfile.getFundingstatuses() != null
							? Arrays.asList(userProfile.getFundingstatuses().split("#"))
							: null)
					.geoPreferences(userProfile.getGeopreferences() != null
							? Arrays.asList(userProfile.getGeopreferences().split("#"))
							: null)

					.revenueStage(userProfile.getRevenuestage() != null
							? Arrays.asList(userProfile.getRevenuestage().split("#"))
							: null)
					.startupEvaluation(userProfile.getStartupevaluation()).comments(userProfile.getComments())

					.investmentInstrumentType(userProfile.getInvestmentinstrumenttype() != null
							? Arrays.asList(userProfile.getInvestmentinstrumenttype().split("#"))
							: null)
					.businessModels(userProfile.getBusinessmodels() != null
							? Arrays.asList(userProfile.getBusinessmodels().split("#"))
							: null)
					.investmentCharacterstics(userProfile.getInvestmentcharacterstics() != null
							? Arrays.asList(userProfile.getInvestmentcharacterstics().split("#"))
							: null)
					.minRevenue(
							userProfile.getMinrevenue() != null ? Arrays.asList(userProfile.getMinrevenue().split("#"))
									: null)
					.fundingProgramVersionConfigId(userProfile.getFundingprogramversionconfigid())
					.acceptTermsAndConditions(userProfile.isAccepttermsandconditions())
					.expertise(userProfile.getExpertise())
					.totalInvestmentCommitted(userProfile.getTotalinvestmentcommitted()).aun(userProfile.getAun())
					.investedInTNbasedStartup(userProfile.isInvestedintnbasedstartup())
					.noOfStartupsInPipeline(userProfile.getNoofstartupsinpipeline()).pocEmail(userProfile.getPocemail())
					.pocPhone(userProfile.getPocphone()).startupEvaluationOther(userProfile.getStartupevaluationother())
					.expectedValuation(userProfile.getExpectedvaluation()).revenueMaking(userProfile.isRevenuemaking())
					.acceptPrivacyPolicy(userProfile.isAcceptprivacypolicy()).build();

			if (userProfile.getOrganizationlogo() != null && !userProfile.getOrganizationlogo().isEmpty()) {
				String fileName = userProfile.getOrganizationlogo();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					userDTO.setOrganizationLogoName(preSignedFileUrl);
					userDTO.setOrganizationLogo("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
		} else {
			userDTO = UserDTO.builder().roleId(userModel.getRoleid()).name(userModel.getName())
					.phone(userModel.getPhone()).email(userModel.getEmail()).build();
		}
		responseDTO.setResponseStatus("Success");
		userDTO.setResponse(responseDTO);
		return new ResponseEntity<UserDTO>(userDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> changePassword(UserDTO userDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		boolean checkPassword = false;
		AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
		if (userDTO.getOldPassword() != null && !userDTO.getOldPassword().isEmpty()) {
			String decrptedPassword = Util.decrypt(userDTO.getOldPassword());
			checkPassword = passwordEncoder.matches(decrptedPassword, userModel.getPassword());
		} else {
			checkPassword = true;
		}
		if (checkPassword) {
			String decrypt = Util.decrypt(userDTO.getNewPassword());
			String encodedPassword = passwordEncoder.encode(decrypt);
			userModel.setPassword(encodedPassword);

			if (userModel.isForcechangepassword()) {
				userModel.setForcechangepassword(false);
			}
			userRepository.save(userModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_OLD_PASSWORD);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserDTO> forgotPassword(UserDTO userDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(userDTO.getUserName(), true);
		if (userModel == null) {
			userModel = userRepository.findByEmailIgnoreCaseAndActive(userDTO.getUserName(), true);
		}
		if (userModel != null) {
			List<UserOtpModel> userOtpModelList = userOtpRepository.findByUseridAndActiveAndStatus(userModel.getId(),
					true, "GENERATED");

			if (userOtpModelList != null && userOtpModelList.size() > 0) {

				for (UserOtpModel userOtpModel : userOtpModelList) {
					userOtpModel.setStatus("INVALIDATED");
					userOtpModel.setModifiedby(userModel.getUsername());
					userOtpModel.setModifiedtimestamp(ZonedDateTime.now());
					userOtpRepository.save(userOtpModel);
				}
			}

			String digits = new SecureRandom().ints(6, 48, 57).mapToObj(i -> String.valueOf((char) i))
					.collect(Collectors.joining());
			List<String> digitsList = Arrays.asList(digits.split(""));
			Collections.shuffle(digitsList);
			String otp = "";
			for (String digit : digitsList) {
				otp += digit;
			}
			AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			String encodedOtp = Util.encrypt(otp);

			UserOtpModel userOtpModel = UserOtpModel.builder().active(true).createdby(userDTO.getName())
					.createdtimestamp(ZonedDateTime.now()).otp(encodedOtp).status("GENERATED").userid(userModel.getId())
					.validity(ZonedDateTime.now().plusSeconds(OTPValidatityInSeconds)).build();
			userOtpRepository.save(userOtpModel);

			emailUtil.sendForgotPasswordMail("", userModel.getId(), userModel.getName(), userModel.getEmail(),
					userModel.getUsername(), otp);

		} else {
			throw new TanfundException(ErrorEnum.INVALID_USERNAME);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("OTP Sent Successfully");
		userDTO.setId(userModel.getId());
		userDTO.setResponse(responseDTO);
		return new ResponseEntity<UserDTO>(userDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> resendForgotPWOTP(UserDTO userDTO) {

		UserModel userModel = userRepository.findByIdAndActive(userDTO.getId(), true);

		if (userModel != null) {

			List<UserOtpModel> userOtpModelList = userOtpRepository.findByUseridAndActiveAndStatus(userModel.getId(),
					true, "GENERATED");

			if (userOtpModelList != null && userOtpModelList.size() > 0) {

				for (UserOtpModel userOtpModel : userOtpModelList) {
					userOtpModel.setStatus("INVALIDATED");
					userOtpModel.setModifiedby(userModel.getUsername());
					userOtpModel.setModifiedtimestamp(ZonedDateTime.now());
					userOtpRepository.save(userOtpModel);
				}
			}

			String digits = new SecureRandom().ints(6, 48, 57).mapToObj(i -> String.valueOf((char) i))
					.collect(Collectors.joining());
			List<String> digitsList = Arrays.asList(digits.split(""));
			Collections.shuffle(digitsList);
			String otp = "";
			for (String digit : digitsList) {
				otp += digit;
			}
			AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			String encodedOtp = Util.encrypt(otp);

			UserOtpModel userOtpModel = UserOtpModel.builder().active(true).createdby(userDTO.getName())
					.createdtimestamp(ZonedDateTime.now()).otp(encodedOtp).status("GENERATED").userid(userModel.getId())
					.validity(ZonedDateTime.now().plusSeconds(OTPValidatityInSeconds)).build();
			userOtpRepository.save(userOtpModel);

			emailUtil.sendForgotPasswordMail("", userModel.getId(), userModel.getName(), userModel.getEmail(),
					userModel.getUsername(), otp);

		} else {
			throw new TanfundException(ErrorEnum.INVALID_USERNAME);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("OTP Sent Successfully");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> forgotPasswordUpdate(UserDTO userDTO) {

		ResponseDTO responseDTO = new ResponseDTO();

		if (userDTO.getNewPassword() == null) {
			throw new TanfundException(ErrorEnum.INVALID_PASSWORD);
		} else {
			if (userDTO.getNewPassword().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_PASSWORD);
			}
		}

		if (userDTO.getOtp() == null) {
			throw new TanfundException(ErrorEnum.OTP_INVALID);
		} else {
			if (userDTO.getOtp().isEmpty()) {
				throw new TanfundException(ErrorEnum.OTP_INVALID);
			}
		}

		UserModel userModel = userRepository.findByIdAndActive(userDTO.getId(), true);

		if (userModel != null) {
			AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			try {
				Util.decrypt(userDTO.getOtp());
			} catch (Exception e) {
				throw new TanfundException(ErrorEnum.OTP_INVALID);
			}

			UserOtpModel userOtpModel = userOtpRepository.findByOtpAndActiveAndStatus(userDTO.getOtp(), true,
					"GENERATED");
			if (userOtpModel != null) {
				long expiredMinutes = java.time.temporal.ChronoUnit.SECONDS.between(ZonedDateTime.now(),
						userOtpModel.getValidity());

				userOtpModel.setModifiedby(userDTO.getUserName());
				userOtpModel.setModifiedtimestamp(ZonedDateTime.now());

				if (expiredMinutes > 0) {
					userOtpModel.setStatus("VERIFIED");
					userOtpModel.setModifiedby(userDTO.getUserName());
					userOtpModel.setModifiedtimestamp(ZonedDateTime.now());
					userOtpRepository.save(userOtpModel);

					userModel.setPassword(passwordEncoder.encode(Util.decrypt(userDTO.getNewPassword())));
					userModel.setEnabled(true);
					userModel.setFailedloginattempt(0);
					userModel.setModifiedby(userDTO.getUserName());
					userModel.setModifiedtimestamp(ZonedDateTime.now());
					userRepository.save(userModel);

				} else {
					userOtpModel.setStatus("EXPIRED");
					userOtpRepository.save(userOtpModel);
					throw new TanfundException(ErrorEnum.OTP_EXPIRED);
				}
			} else {
				throw new TanfundException(ErrorEnum.OTP_INVALID);
			}
		} else {
			throw new TanfundException(ErrorEnum.INVALID_USERNAME);
		}
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> userRemove(long id) {

		UserModel userModel = userRepository.findByIdAndActive(id, true);
		if (userModel != null) {
			userModel.setActive(false);
			userModel.setModifiedby(jwtTokenUtil.getUserName());
			userModel.setModifiedtimestamp(ZonedDateTime.now());
			userRepository.save(userModel);
		} else {
			userModel = userRepository.findByIdAndActive(id, false);
			if (userModel != null) {
				throw new TanfundException(ErrorEnum.USER_ALREADY_REMOVED);
			} else {
				throw new TanfundException(ErrorEnum.INVALID_USERID);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> userActivate(long id) {

		UserModel userModel = userRepository.findByIdAndActive(id, false);
		userModel.setActive(true);
		userModel.setModifiedby(jwtTokenUtil.getUserName());
		userModel.setModifiedtimestamp(ZonedDateTime.now());
		userRepository.save(userModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<DashboardDTO> adminDashboard() {
		DashboardDTO dashboardDTO = new DashboardDTO();
		ResponseDTO responseDTO = new ResponseDTO();

		List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 4);
		if (userModelList != null && userModelList.size() > 0) {
			dashboardDTO.setTotalStartups(userModelList.size());
		} else {
			dashboardDTO.setTotalStartups(0);
		}

		userModelList = userRepository.findByActiveAndRoleid(true, 5);
		if (userModelList != null && userModelList.size() > 0) {
			dashboardDTO.setTotalInvestors(userModelList.size());
		} else {
			dashboardDTO.setTotalInvestors(0);
		}

		List<UserProfileModel> userProfileList = userProfileRepository.findByAccepttermsandconditions(true);
		if (userProfileList != null && userProfileList.size() > 0) {
			dashboardDTO.setProfileCompletedInvestors(userProfileList.size());
			dashboardDTO.setPendingInvestors(
					dashboardDTO.getTotalInvestors() - dashboardDTO.getProfileCompletedInvestors());
		} else {
			dashboardDTO.setProfileCompletedInvestors(0);
			dashboardDTO.setPendingInvestors(0);
		}

		userProfileList = userProfileRepository.findByAccepttermsandconditions(false);
		if (userProfileList != null && userModelList.size() > 0) {
			dashboardDTO.setProfilePartiallyCompletedInvestors(userProfileList.size());
		} else {
			dashboardDTO.setProfilePartiallyCompletedInvestors(0);
		}

		List<Long> startupsList = startupApplicationRepository.getIdsByAccepttermsandconditionsAndActive(true, true);

		if (startupsList != null && startupsList.size() > 0) {
			dashboardDTO.setProfileCompletedStartups(startupsList.size());
			dashboardDTO
					.setPendingStartups(dashboardDTO.getTotalStartups() - dashboardDTO.getProfileCompletedStartups());
		} else {
			dashboardDTO.setProfileCompletedStartups(0);
			dashboardDTO.setPendingStartups(0);
		}

		startupsList = startupApplicationRepository.getIdsByAccepttermsandconditionsAndActive(false, true);

		if (startupsList != null && userModelList.size() > 0) {
			dashboardDTO.setProfilePartiallyCompletedStartups(startupsList.size());
		} else {
			dashboardDTO.setProfilePartiallyCompletedStartups(0);
		}

		Collection<Long> StartupPartnerStartupIdList = startupPartnerRepository.getStartupidIdListByActive(true);
		if (StartupPartnerStartupIdList != null && StartupPartnerStartupIdList.size() > 0) {
			Collection<Long> startupsIdList = userRepository.getUsersIdListByRoleAndActive(4, true);
			StartupPartnerStartupIdList.retainAll(startupsIdList);
			dashboardDTO.setAssociateStartups(StartupPartnerStartupIdList.size());
		} else {
			dashboardDTO.setAssociateStartups(0);
		}

		responseDTO.setResponseStatus("Success");
		dashboardDTO.setResponse(responseDTO);
		return new ResponseEntity<DashboardDTO>(dashboardDTO, HttpStatus.OK);
	}

	public ResponseEntity<DashboardDTO> home() {
		DashboardDTO dashboardDTO = new DashboardDTO();
		ResponseDTO responseDTO = new ResponseDTO();
		List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 4);
		if (userModelList != null && userModelList.size() > 0) {
			dashboardDTO.setTotalStartups(userModelList.size());
		} else {
			dashboardDTO.setTotalStartups(0);
		}
		userModelList = userRepository.findByActiveAndRoleid(true, 5);
		if (userModelList != null && userModelList.size() > 0) {
			dashboardDTO.setTotalInvestors(userModelList.size());
		} else {
			dashboardDTO.setTotalInvestors(0);
		}
		Collection<Long> StartupPartnerStartupIdList = startupPartnerRepository.getStartupidIdListByActive(true);
		if (StartupPartnerStartupIdList != null && StartupPartnerStartupIdList.size() > 0) {
			Collection<Long> startupsIdList = userRepository.getUsersIdListByRoleAndActive(4, true);
			StartupPartnerStartupIdList.retainAll(startupsIdList);
			dashboardDTO.setAssociateStartups(StartupPartnerStartupIdList.size());
		} else {
			dashboardDTO.setAssociateStartups(0);
		}
		dashboardDTO.setMaintenanceMessage(maintenanceTemplateRepositroy.getByStartDateEndDatePriority(true));
		dashboardDTO.setTamilnaduStartups(generalConfigUtil.tnStartups());
		responseDTO.setResponseStatus("Success");
		dashboardDTO.setResponse(responseDTO);
		return new ResponseEntity<DashboardDTO>(dashboardDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> investorList(UserPageDTO userPageDTO) {

		Pageable paging = null;
		Page<UserModel> userModelPageList = null;
		Page<UserProfileModel> userProfilePageList = null;

		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("id").ascending());
		} else {
			paging = PageRequest.of(0, 12, Sort.by("id").ascending());
		}

		if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {

			if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
				paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
						Sort.by("name").ascending());
			} else {
				paging = PageRequest.of(0, 12, Sort.by("name").ascending());
			}

			userModelPageList = userRepository.findByRoleidAndActiveAndNameContainingIgnoreCase(5, true,
					userPageDTO.getSearchString(), paging);

		} else if (userPageDTO.getOrganizationType() != null && !userPageDTO.getOrganizationType().isEmpty()
				&& !userPageDTO.getOrganizationType().equalsIgnoreCase("ALL")) {

			userProfilePageList = userProfileRepository
					.findByAccepttermsandconditionsAndOrganizationtypeContainsIgnoreCaseAndRoleid(true,
							userPageDTO.getOrganizationType(), 5, paging);
			if (userProfilePageList != null && userProfilePageList.getContent() != null) {
				List<UserModel> userModelList = new ArrayList<>();
				for (UserProfileModel userProfileModel : userProfilePageList.getContent()) {
					UserModel userModel = userRepository.findById(userProfileModel.getUserid());
					if (userModel != null) {
						userModelList.add(userModel);
					}
				}
				userModelPageList = new PageImpl<UserModel>(userModelList);
			}
		} else {
			userProfilePageList = userProfileRepository.findByAccepttermsandconditionsAndRoleid(true, 5, paging);
			if (userProfilePageList != null && userProfilePageList.getContent() != null) {
				List<UserModel> userModelList = new ArrayList<>();
				for (UserProfileModel userProfileModel : userProfilePageList.getContent()) {
					UserModel userModel = userRepository.findById(userProfileModel.getUserid());
					if (userModel != null) {
						userModelList.add(userModel);
					}
				}
				userModelPageList = new PageImpl<UserModel>(userModelList);
			}
		}

		List<UserModel> userModelList = null;
		List<UserDTO> userDTOList = null;
		if (userModelPageList != null) {
			userModelList = userModelPageList.getContent();
			if (userModelList != null && userModelList.size() > 0) {
				userDTOList = userModelList.stream().map(usersModel -> constructInvestorResponseModels(usersModel))
						.collect(Collectors.toList());
			}
		}

		if (userDTOList != null) {
			if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {
				userPageDTO.setTotalPages(userModelPageList.getTotalPages());
				userPageDTO.setCount(userModelPageList.getTotalElements());
			} else {
				userPageDTO.setTotalPages(userProfilePageList.getTotalPages());
				userPageDTO.setCount(userProfilePageList.getTotalElements());
			}
		} else {
			userPageDTO.setTotalPages(0);
			userPageDTO.setCount(0);
		}
		userPageDTO.setResponseModelList(userDTOList);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> tanseedStartupsList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception {
		ResponseDTO responseDTO = new ResponseDTO();
		Pageable paging = null;
		Page<UserModel> userModelPageList = null;
		List<UserModel> userModelList = new ArrayList<UserModel>();
		List<UserDTO> userDTOList = new ArrayList<UserDTO>();
		List<Long> startupsList = null;

		boolean download = false;
		if (userPageDTO.getDownload() != null && !userPageDTO.getDownload().isEmpty()) {
			download = true;
		}

		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("name").ascending());
		} else {
			paging = PageRequest.of(0, 12, Sort.by("name").ascending());
		}

		if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {

			if (userPageDTO.getAcceptTanseedTerms() != null) {

				startupsList = startupApplicationRepository
						.getIdsByActiveAndAcceptTermsAndConditionsAndAcceptTanseedTerms(true, true,
								userPageDTO.getAcceptTanseedTerms());

				userModelPageList = userRepository.findByIdInAndActiveAndNameContainingIgnoreCase(startupsList, true,
						userPageDTO.getSearchString(), paging);
			} else {
				userModelPageList = userRepository.findByActiveAndNameContainingIgnoreCase(true,
						userPageDTO.getSearchString(), paging);
			}
		} else {
			if (userPageDTO.getAcceptTanseedTerms() == null) {
				startupsList = startupApplicationRepository
						.getIdsByActiveAndAcceptTermsAndConditionsAndAcceptTanseedTerms(true, true, true);
			} else {
				startupsList = startupApplicationRepository
						.getIdsByActiveAndAcceptTermsAndConditionsAndAcceptTanseedTerms(true, true,
								userPageDTO.getAcceptTanseedTerms());
			}
			userModelPageList = userRepository.findByIdInAndActive(startupsList, true, paging);
		}
		userModelList = userModelPageList.getContent();

		if (userModelList != null && userModelList.size() > 0) {
			if (download) {
				if (userPageDTO.getDownload().equalsIgnoreCase("All")) {
					if (userPageDTO.getEmail() != null && userPageDTO.getEmail().size() > 0) {

						ExcelActivityModel excelActivityModel = new ExcelActivityModel();
						UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
						excelActivityModel.setUserid(userModel.getId());
						excelActivityModel.setExcel("tanseedStartupsList - Email");
						excelActivityModel.setDownloadedtime(ZonedDateTime.now());
						excelActivityRepository.save(excelActivityModel);

						exportStartupsImpl.exportStartupsEmail(userModelList, userPageDTO.getEmail());
					}
				} else {
					ExcelActivityModel excelActivityModel = new ExcelActivityModel();
					UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
					excelActivityModel.setUserid(userModel.getId());
					excelActivityModel.setExcel("tanseedStartupsList");
					excelActivityModel.setDownloadedtime(ZonedDateTime.now());
					excelActivityRepository.save(excelActivityModel);

					exportStartupsImpl.exportStartups(userModelList, response);
				}
			} else {
				userDTOList = userModelList.stream().map(userModel -> constructUserResponseModels(userModel))
						.collect(Collectors.toList());

				if (userModelPageList != null) {
					userPageDTO.setTotalPages(userModelPageList.getTotalPages());
					userPageDTO.setCount(userModelPageList.getTotalElements());
				}
				userPageDTO.setResponseModelList(userDTOList);
			}
		} else {

			userPageDTO.setTotalPages(0);
			userPageDTO.setCount(0);
			userPageDTO.setResponseModelList(userDTOList);
		}
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	private UserDTO constructInvestorResponseModels(UserModel userModel) {

		UserDTO userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid())
				.name(userModel.getName()).email(userModel.getEmail()).phone(userModel.getPhone())
				.accountVerified(userModel.isEnabled()).active(userModel.isActive()).build();

		UserProfileModel userProfileModel = userProfileRepository.findByUserid(userModel.getId());
		if (userProfileModel != null) {

			userDTO.setOrganizationBrief(userProfileModel.getOrganizationbrief());
			userDTO.setOrganizationType(userProfileModel.getOrganizationtype());
			userDTO.setPreferredSectors(userProfileModel.getPreferredsectors() != null
					? Arrays.asList(userProfileModel.getPreferredsectors().split("#"))
					: null);

			if (userProfileModel.getOrganizationlogo() != null && !userProfileModel.getOrganizationlogo().isEmpty()) {
				String fileName = userProfileModel.getOrganizationlogo();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					userDTO.setOrganizationLogoName(preSignedFileUrl);
					userDTO.setOrganizationLogo("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
		}
		return userDTO;
	}

	public ResponseEntity<UserDTO> saveJury(UserDTO userDTO) {

		UserModel investorUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (userDTO.getEmail() == null) {
			throw new TanfundException(ErrorEnum.INVALID_EMAIL);
		} else {
			if (userDTO.getEmail().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_EMAIL);
			} else {
				UserModel userModel = userRepository.findByEmailIgnoreCaseAndActive(userDTO.getEmail(), true);
				if (userModel != null) {
					if (userModel.getRoleid() == 3) {
						if (userDTO.isAssociate()) {
							if (investorUserModel.getRoleid() == 5 || investorUserModel.getRoleid() == 2) {

								PartnerJuryModel partnerJuryModel = partnerJuryRepository
										.findByPartnerorinvestoridAndJuryidAndActive(investorUserModel.getId(),
												userModel.getId(), true);
								if (partnerJuryModel == null) {
									partnerJuryModel = PartnerJuryModel.builder().createdby(investorUserModel.getName())
											.createdtimestamp(ZonedDateTime.now()).active(true)
											.juryid(userModel.getId()).juryname(userModel.getName())
											.partnerorinvestorid(investorUserModel.getId())
											.partnername(investorUserModel.getName()).build();
									partnerJuryModel = partnerJuryRepository.save(partnerJuryModel);

									/*
									 * List<StartupPartnerModel> startupPartnerModelList = startupPartnerRepository
									 * .findByPartnerorinvestoridAndActive(investorUserModel.getId(), true); if
									 * (startupPartnerModelList != null && startupPartnerModelList.size() > 0) { for
									 * (StartupPartnerModel startupPartnerModel : startupPartnerModelList) {
									 * StartupJuryModel startupJuryModel = startupJuryRepository
									 * .findByStartupidAndPartneridAndJuryidAndActive(
									 * startupPartnerModel.getStartupid(), investorUserModel.getId(),
									 * userModel.getId(), true); if (startupJuryModel == null) { startupJuryModel =
									 * StartupJuryModel.builder() .createdby(investorUserModel.getName())
									 * .createdtimestamp(ZonedDateTime.now()).active(true).edit(true)
									 * .mentorthestartup(0).recommend(0).juryid(userModel.getId())
									 * .juryname(userModel.getName()) .partnerid(investorUserModel.getId())
									 * .partnername(investorUserModel.getName())
									 * .startupid(startupPartnerModel.getStartupid())
									 * .startupname(startupPartnerModel.getStartupname()).build(); startupJuryModel
									 * = startupJuryRepository.save(startupJuryModel); }
									 * startupIdList.add(startupPartnerModel.getStartupid()); } }
									 * 
									 * List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
									 * .findByPartneridAndActiveOrderById(investorUserModel.getId(), true);
									 * 
									 * if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) { for
									 * (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
									 * PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									 * .findByJuryidAndPanelroundsidAndActive(userModel.getId(),
									 * panelRoundsModel.getId(), true); if (panelRoundJuryModel == null) {
									 * panelRoundJuryModel = PanelRoundJuryModel.builder()
									 * .createdby(investorUserModel.getName())
									 * .createdtimestamp(ZonedDateTime.now()).active(true)
									 * .juryid(userModel.getId()).juryname(userModel.getName())
									 * .panelroundsid(panelRoundsModel.getId()).build(); panelRoundJuryModel =
									 * panelRoundJuryRepository .save(panelRoundJuryModel); }
									 * 
									 * if (startupIdList.size() > 0) { for (Long id : startupIdList) {
									 * StartupPanelRoundJuryModel startupPanelRoundJuryModel =
									 * StartupPanelRoundJuryModel .builder().active(true)
									 * .createdby(jwtTokenUtil.getUserName())
									 * .createdtimestamp(ZonedDateTime.now()).startupid(id)
									 * .panelroundjuryid(panelRoundJuryModel.getId()) .questionsavgscore(0).build();
									 * startupPanelRoundJuryRepository.save(startupPanelRoundJuryModel); } }
									 * 
									 * List<PanelRoundQuestionsModel> panelRoundQuestionsModelList =
									 * panelRoundQuestionsRepository
									 * .findByPanelroundsidAndActive(panelRoundsModel.getId(), true);
									 * 
									 * if (panelRoundQuestionsModelList != null &&
									 * panelRoundQuestionsModelList.size() > 0) { for (PanelRoundQuestionsModel
									 * panelRoundQuestionsModel : panelRoundQuestionsModelList) {
									 * PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel =
									 * panelRoundQuestionsJuryRepository
									 * .findByPanelroundquestionsidAndPanelroundjuryidAndActive(
									 * panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(), true); if
									 * (panelRoundQuestionsJuryModel == null) { panelRoundQuestionsJuryModel =
									 * PanelRoundQuestionsJuryModel
									 * .builder().createdby(investorUserModel.getName())
									 * .createdtimestamp(ZonedDateTime.now()).active(true)
									 * .panelroundjuryid(panelRoundJuryModel.getId())
									 * .panelroundquestionsid(panelRoundQuestionsModel.getId()) .build();
									 * panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
									 * .save(panelRoundQuestionsJuryModel); } if (startupIdList.size() > 0) { for
									 * (Long id : startupIdList) { StartupPanelRoundQuestionsJuryModel
									 * startupPanelRoundQuestionsJuryModel = StartupPanelRoundQuestionsJuryModel
									 * .builder().active(true) .createdby(jwtTokenUtil.getUserName())
									 * .createdtimestamp(ZonedDateTime.now()).startupid(id)
									 * .panelroundquestionsjuryid( panelRoundQuestionsJuryModel.getId())
									 * .score(0).build(); startupPanelRoundQuestionsJuryRepository
									 * .save(startupPanelRoundQuestionsJuryModel); } } } } } }
									 */
								}
								ResponseDTO response = new ResponseDTO();
								response.setResponseStatus("Success");
								response.setResponseMessage("Jury Saved Successfully");
								userDTO.setResponse(response);
								userDTO.setId(userModel.getId());
								return new ResponseEntity<UserDTO>(userDTO, HttpStatus.CREATED);
							} else if (investorUserModel.getRoleid() == 8) {
								PartnerAdminJuryModel partnerAdminJuryModel = partnerAdminJuryRepository
										.findByPartneradminidAndJuryidAndActive(investorUserModel.getId(),
												userModel.getId(), true);
								if (partnerAdminJuryModel == null) {
									partnerAdminJuryModel = PartnerAdminJuryModel.builder()
											.createdby(investorUserModel.getName())
											.createdtimestamp(ZonedDateTime.now()).active(true)
											.partneradminid(investorUserModel.getId())
											.partneradminname(investorUserModel.getName()).juryid(userModel.getId())
											.juryname(userModel.getName()).build();
									partnerAdminJuryRepository.save(partnerAdminJuryModel);
								}
								return new ResponseEntity<UserDTO>(userDTO, HttpStatus.OK);
							} else {
								userDTO.setUserAlreadyExist(true);
								return new ResponseEntity<UserDTO>(userDTO, HttpStatus.OK);
							}
						} else {
							userDTO.setUserAlreadyExist(true);
							return new ResponseEntity<UserDTO>(userDTO, HttpStatus.OK);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_EMAIL_FOR_JURY);
					}
				}
			}
		}
		if (userDTO.getPhone() == null)

		{
			throw new TanfundException(ErrorEnum.INVALID_PHONE);
		} else {
			if (userDTO.getPhone().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_PHONE);
			}
		}

		if (userDTO.getName() == null) {
			throw new TanfundException(ErrorEnum.INVALID_NAME);
		} else {
			if (userDTO.getName().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_NAME);
			}
		}

		String characters = "abcdefghijklmnopqrstuvwxyz1234567890ABCDEFGHIJLMNOPQRSTUVWXYZ";
		StringBuilder password = new StringBuilder();
		int length = 10;
		while (length > 0) {
			SecureRandom rand = new SecureRandom();
			password.append(characters.charAt(rand.nextInt(characters.length())));
			length--;
		}

		String encodedPassword = passwordEncoder.encode(password);

		RolesModel userRoleModel = userRoleRepository.findByIdAndActive(3, true);
		String userName = userRoleModel.getPrefix() + (userRoleModel.getUniqueid() + 1);
		UserModel userModel = UserModel.builder().username(userName).roleid(3).id(userDTO.getId())
				.name(userDTO.getName()).email(userDTO.getEmail()).phone(userDTO.getPhone()).enabled(true)
				.createdby(investorUserModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
				.active(true).failedloginattempt(0).forcechangepassword(false).modifiedtimestamp(null)
				.password(encodedPassword).city(userDTO.getCity() != null ? userDTO.getCity() : null).build();

		userRoleModel.setUniqueid(userRoleModel.getUniqueid() + 1);
		userModel = userRepository.save(userModel);
		userRoleRepository.save(userRoleModel);

		UserProfileModel userProfileModel = new UserProfileModel();
		userProfileModel.setLinkedin(userDTO.getLinkedIn());
		userProfileModel.setUserid(userModel.getId());
		userProfileModel.setRoleid(userRoleModel.getId());
		userProfileModel.setExpertise(userDTO.getExpertise());
		userProfileModel.setOrganizationtype(userDTO.getExpertise());
		userProfileModel.setPreferredsectors(
				userDTO.getPreferredSectors() != null ? String.join("#", userDTO.getPreferredSectors()) : null);
		userProfileRepository.save(userProfileModel);
		activityUtil.userProfileActivityModelSave(userProfileModel);
		long partnerorinvestorid = 0;
		String partnerName = "";
		if (investorUserModel.getRoleid() == 5 || investorUserModel.getRoleid() == 2) {
			partnerorinvestorid = investorUserModel.getId();
			partnerName = investorUserModel.getName();
			PartnerJuryModel partnerJuryModel = PartnerJuryModel.builder().createdby(investorUserModel.getName())
					.createdtimestamp(ZonedDateTime.now()).active(true).juryid(userModel.getId())
					.juryname(userModel.getName()).partnerorinvestorid(partnerorinvestorid).partnername(partnerName)
					.build();
			partnerJuryRepository.save(partnerJuryModel);

			/*
			 * List<StartupPartnerModel> startupPartnerModelList = startupPartnerRepository
			 * .findByPartnerorinvestoridAndActive(investorUserModel.getId(), true); if
			 * (startupPartnerModelList != null && startupPartnerModelList.size() > 0) { for
			 * (StartupPartnerModel startupPartnerModel : startupPartnerModelList) {
			 * StartupJuryModel startupJuryModel = startupJuryRepository
			 * .findByStartupidAndPartneridAndJuryidAndActive(startupPartnerModel.
			 * getStartupid(), investorUserModel.getId(), userModel.getId(), true); if
			 * (startupJuryModel == null) { startupJuryModel =
			 * StartupJuryModel.builder().createdby(investorUserModel.getName())
			 * .createdtimestamp(ZonedDateTime.now()).active(true).edit(true).
			 * mentorthestartup(0)
			 * .recommend(0).juryid(userModel.getId()).juryname(userModel.getName())
			 * .partnerid(investorUserModel.getId()).partnername(investorUserModel.getName()
			 * ) .startupid(startupPartnerModel.getStartupid())
			 * .startupname(startupPartnerModel.getStartupname()).build(); startupJuryModel
			 * = startupJuryRepository.save(startupJuryModel); }
			 * startupIdList.add(startupPartnerModel.getStartupid()); } }
			 * 
			 * List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
			 * .findByPartneridAndActiveOrderById(investorUserModel.getId(), true);
			 * 
			 * if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) { for
			 * (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
			 * PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
			 * .findByJuryidAndPanelroundsidAndActive(userModel.getId(),
			 * panelRoundsModel.getId(), true); if (panelRoundJuryModel == null) {
			 * panelRoundJuryModel =
			 * PanelRoundJuryModel.builder().createdby(investorUserModel.getName())
			 * .createdtimestamp(ZonedDateTime.now()).active(true).juryid(userModel.getId())
			 * .juryname(userModel.getName()).panelroundsid(panelRoundsModel.getId()).build(
			 * ); panelRoundJuryModel = panelRoundJuryRepository.save(panelRoundJuryModel);
			 * } if (startupIdList.size() > 0) { for (Long id : startupIdList) {
			 * StartupPanelRoundJuryModel startupPanelRoundJuryModel =
			 * StartupPanelRoundJuryModel.builder()
			 * .active(true).createdby(jwtTokenUtil.getUserName())
			 * .createdtimestamp(ZonedDateTime.now()).startupid(id)
			 * .panelroundjuryid(panelRoundJuryModel.getId()).questionsavgscore(0).build();
			 * startupPanelRoundJuryRepository.save(startupPanelRoundJuryModel); } }
			 * 
			 * List<PanelRoundQuestionsModel> panelRoundQuestionsModelList =
			 * panelRoundQuestionsRepository
			 * .findByPanelroundsidAndActive(panelRoundsModel.getId(), true);
			 * 
			 * if (panelRoundQuestionsModelList != null &&
			 * panelRoundQuestionsModelList.size() > 0) { for (PanelRoundQuestionsModel
			 * panelRoundQuestionsModel : panelRoundQuestionsModelList) {
			 * PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel =
			 * panelRoundQuestionsJuryRepository
			 * .findByPanelroundquestionsidAndPanelroundjuryidAndActive(
			 * panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(), true); if
			 * (panelRoundQuestionsJuryModel == null) { panelRoundQuestionsJuryModel =
			 * PanelRoundQuestionsJuryModel.builder()
			 * .createdby(investorUserModel.getName()).createdtimestamp(ZonedDateTime.now())
			 * .active(true).panelroundjuryid(panelRoundJuryModel.getId())
			 * .panelroundquestionsid(panelRoundQuestionsModel.getId()).build();
			 * panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
			 * .save(panelRoundQuestionsJuryModel); } if (startupIdList.size() > 0) { for
			 * (Long id : startupIdList) { StartupPanelRoundQuestionsJuryModel
			 * startupPanelRoundQuestionsJuryModel = StartupPanelRoundQuestionsJuryModel
			 * .builder().active(true).createdby(jwtTokenUtil.getUserName())
			 * .createdtimestamp(ZonedDateTime.now()).startupid(id)
			 * .panelroundquestionsjuryid(panelRoundQuestionsJuryModel.getId()).score(0)
			 * .build(); startupPanelRoundQuestionsJuryRepository.save(
			 * startupPanelRoundQuestionsJuryModel); } } } } } }
			 */
		} else if (investorUserModel.getRoleid() == 8) {
			PartnerAdminJuryModel partnerAdminJuryModel = partnerAdminJuryRepository
					.findByPartneradminidAndJuryidAndActive(investorUserModel.getId(), userModel.getId(), true);
			if (partnerAdminJuryModel == null) {
				partnerAdminJuryModel = PartnerAdminJuryModel.builder().createdby(investorUserModel.getName())
						.createdtimestamp(ZonedDateTime.now()).active(true).partneradminid(investorUserModel.getId())
						.partneradminname(investorUserModel.getName()).juryid(userModel.getId())
						.juryname(userModel.getName()).build();
				partnerAdminJuryRepository.save(partnerAdminJuryModel);
			}
		}

//		emailUtil.sendJuryLoginMail("", userModel.getId(), userDTO.getName(), userRoleModel.getRole(),
//				userModel.getEmail(), userModel.getUsername(), password.toString());

		HashMap<String, String> hashMap = new HashMap<String, String>();
		hashMap.put("userName", userModel.getUsername());
		hashMap.put("role", userRoleModel.getRole());
		hashMap.put("password", password.toString());

		emailUtilV2.sendEmail(userModel.getEmail(), hashMap, "JURY_LOGIN_MAIL", "");

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseMessage("Jury Saved Successfully");
		userDTO.setResponse(response);
		userDTO.setId(userModel.getId());
		return new ResponseEntity<UserDTO>(userDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<UserDTO> updateJury(UserDTO userDTO) {
		UserModel userModel = userRepository.findByIdAndActive(userDTO.getId(), true);
		if (userModel != null) {
			userModel.setName(userDTO.getName());
			userModel.setPhone(userDTO.getPhone());
			userModel.setModifiedby(jwtTokenUtil.getUserName());
			userModel.setModifiedtimestamp(ZonedDateTime.now());
			userRepository.save(userModel);

			UserProfileModel userProfileModel = userProfileRepository.findByUserid(userModel.getId());
			if (userProfileModel != null) {
				userProfileModel.setLinkedin(userDTO.getLinkedIn());
				userProfileModel.setExpertise(userDTO.getExpertise());
				userProfileModel.setOrganizationtype(userDTO.getExpertise());
				userProfileModel.setPreferredsectors(
						userDTO.getPreferredSectors() != null ? String.join("#", userDTO.getPreferredSectors()) : null);
				userProfileRepository.save(userProfileModel);
			}

			List<PartnerJuryModel> partnerJuryModelList = partnerJuryRepository.findByActiveAndJuryid(true,
					userModel.getId());
			if (partnerJuryModelList != null && partnerJuryModelList.size() > 0) {
				for (PartnerJuryModel partnerJuryModel : partnerJuryModelList) {
					partnerJuryModel.setJuryname(userDTO.getName());
				}
				partnerJuryRepository.saveAll(partnerJuryModelList);
			}

			List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
					.findByJuryidAndActive(userModel.getId(), true);
			if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
				for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
					panelRoundJuryModel.setJuryname(userDTO.getName());
				}
				panelRoundJuryRepository.saveAll(panelRoundJuryModelList);
			}

			List<StartupJuryModel> startupJuryModelList = startupJuryRepository.findByActiveAndJuryid(true,
					userModel.getId());
			if (startupJuryModelList != null && startupJuryModelList.size() > 0) {
				for (StartupJuryModel startupJuryModel : startupJuryModelList) {
					startupJuryModel.setJuryname(userDTO.getName());
				}
				startupJuryModelList = startupJuryRepository.saveAll(startupJuryModelList);
				activityUtil.startupJuryActivityListSave(startupJuryModelList);
			}
		} else {

			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseMessage("Details Updated");
		userDTO.setResponse(response);
		return new ResponseEntity<UserDTO>(userDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<UserPageDTO> adminJuryList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception {
		ResponseDTO responseDTO = new ResponseDTO();
		Pageable paging = null;
		Page<UserModel> userModelPageList = null;
		List<UserModel> userModelList = new ArrayList<UserModel>();
		List<UserDTO> userDTOList = new ArrayList<UserDTO>();
		userPageDTO.setRoleId(3);
		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("enabled").ascending().and(Sort.by("createdtimestamp").descending()));
		} else {
			paging = PageRequest.of(0, 25,
					Sort.by("enabled").ascending().and(Sort.by("createdtimestamp").descending()));
		}

		boolean downloadAll = false;
		if (userPageDTO.getDownload() != null && !userPageDTO.getDownload().isEmpty()) {
			if (userPageDTO.getDownload().equalsIgnoreCase("All")) {
				downloadAll = true;
			}
		}
		if (downloadAll) {
			userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), true, paging);
			if (userModelPageList != null)
				userModelList = userModelPageList.getContent();
		} else {
			if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {

				paging = PageRequest.of(0, userPageDTO.getListSize() > 0 ? userPageDTO.getListSize() : 50,
						Sort.by("enabled").ascending().and(Sort.by("createdtimestamp").descending()));

				if (userPageDTO.getActive() == 0) {
					userModelPageList = userRepository.findByRoleidAndActiveAndNameContainingIgnoreCase(
							userPageDTO.getRoleId(), false, userPageDTO.getSearchString(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				} else if (userPageDTO.getActive() == 1) {
					userModelPageList = userRepository.findByRoleidAndActiveAndNameContainingIgnoreCase(
							userPageDTO.getRoleId(), true, userPageDTO.getSearchString(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				} else {
					userModelPageList = userRepository.findByRoleidAndNameContainingIgnoreCase(userPageDTO.getRoleId(),
							userPageDTO.getSearchString(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				}
			} else {
				if (userPageDTO.getActive() == 0) {
					userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), false, paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				} else if (userPageDTO.getActive() == 1) {
					userModelPageList = userRepository.findByRoleidAndActive(userPageDTO.getRoleId(), true, paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				} else {
					userModelPageList = userRepository.findByRoleid(userPageDTO.getRoleId(), paging);
					if (userModelPageList != null)
						userModelList = userModelPageList.getContent();
				}
			}

		}
		if (userModelList != null && userModelList.size() > 0) {
			if (userPageDTO.getDownload() != null && !userPageDTO.getDownload().isEmpty()) {

				if (userPageDTO.getDownload().equalsIgnoreCase("All")) {
					if (userPageDTO.getEmail() != null && userPageDTO.getEmail().size() > 0) {
						ExcelActivityModel excelActivityModel = new ExcelActivityModel();
						UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
						excelActivityModel.setUserid(userModel.getId());
						excelActivityModel.setExcel("adminJuryList- Email");
						excelActivityModel.setDownloadedtime(ZonedDateTime.now());
						excelActivityRepository.save(excelActivityModel);

						exportJuriesImpl.exportJuriesEmail(userModelList, userPageDTO.getEmail());
					}
				} else {
					ExcelActivityModel excelActivityModel = new ExcelActivityModel();
					UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
					excelActivityModel.setUserid(userModel.getId());
					excelActivityModel.setExcel("adminJuryList");
					excelActivityModel.setDownloadedtime(ZonedDateTime.now());
					excelActivityRepository.save(excelActivityModel);

					exportJuriesImpl.exportJuries(userModelList, response);
				}
			} else {
				userDTOList = userModelList.stream().map(userModel -> constructUserResponseModels(userModel))
						.collect(Collectors.toList());

				if (userModelPageList != null) {
					userPageDTO.setTotalPages(userModelPageList.getTotalPages());
					userPageDTO.setCount(userModelPageList.getTotalElements());
				}
				userPageDTO.setResponseModelList(userDTOList);
			}
		} else {
			userPageDTO.setTotalPages(0);
			userPageDTO.setCount(0);
			userPageDTO.setResponseModelList(userDTOList);
		}
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> investorJuryList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception {

		UserModel investorUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		ResponseDTO responseDTO = new ResponseDTO();
		Page<UserModel> userModelPageList = null;
		Pageable paging = null;
		List<UserModel> userModelList = new ArrayList<UserModel>();
		List<UserDTO> userDTOList = new ArrayList<UserDTO>();
		userPageDTO.setRoleId(3);

		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("name").ascending());
		} else {
			paging = PageRequest.of(0, Integer.MAX_VALUE, Sort.by("name").ascending());
		}
		List<Long> userIdList = new ArrayList<Long>();

		if (investorUserModel.getRoleid() == 8) {

			List<PartnerAdminJuryModel> partnerAdminJuryModelList = partnerAdminJuryRepository
					.findByPartneradminidAndActive(investorUserModel.getId(), true);
			if (partnerAdminJuryModelList != null && partnerAdminJuryModelList.size() > 0) {
				for (PartnerAdminJuryModel partnerAdminJuryModel : partnerAdminJuryModelList) {
					userIdList.add(partnerAdminJuryModel.getJuryid());
				}
			}
		} else {
			List<PartnerJuryModel> partnerJuryModelList = partnerJuryRepository
					.findByPartnerorinvestoridAndActive(investorUserModel.getId(), true);
			if (partnerJuryModelList != null && partnerJuryModelList.size() > 0) {
				for (PartnerJuryModel partnerJuryModel : partnerJuryModelList) {
					userIdList.add(partnerJuryModel.getJuryid());
				}
			}
		}

		if (userIdList.size() > 0) {
			if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {
				userModelPageList = userRepository.findByIdInAndActiveAndNameContainingIgnoreCase(userIdList, true,
						userPageDTO.getSearchString(), paging);
				if (userModelPageList != null) {
					userModelList = userModelPageList.getContent();
				}
			} else {
				userModelPageList = userRepository.findByIdInAndActive(userIdList, true, paging);
				if (userModelPageList != null) {
					userModelList = userModelPageList.getContent();
				}
			}
		}

		if (userModelList != null && userModelList.size() > 0) {
			if (userPageDTO.getDownload() != null && !userPageDTO.getDownload().isEmpty()) {

				ExcelActivityModel excelActivityModel = new ExcelActivityModel();
				UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
				excelActivityModel.setUserid(userModel.getId());
				excelActivityModel.setExcel("investorJuryList");
				excelActivityModel.setDownloadedtime(ZonedDateTime.now());
				excelActivityRepository.save(excelActivityModel);

				exportJuriesImpl.exportJuries(userModelList, response);
			} else {
				userDTOList = userModelList.stream()
						.map(userModel -> constructUserResponseModelsV2(userModel, investorUserModel))
						.collect(Collectors.toList());

				if (userModelPageList != null) {
					userPageDTO.setTotalPages(userModelPageList.getTotalPages());
					userPageDTO.setCount(userModelPageList.getTotalElements());
				}
				userPageDTO.setResponseModelList(userDTOList);
			}
		} else {
			userPageDTO.setTotalPages(0);
			userPageDTO.setCount(0);
			userPageDTO.setResponseModelList(userDTOList);
		}
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> sectorJuryNameList(List<String> sectors) {
		UserModel investorUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		Set<UserDTO> userDTOList = new HashSet<UserDTO>();
		UserPageDTO userPageDTO = new UserPageDTO();

		List<Long> juryIds = partnerJuryRepository.getByInvestorid(investorUserModel.getId(), true);
		if (juryIds != null && juryIds.size() > 0) {
			if (sectors.size() > 0) {
				for (String sector : sectors) {
					List<Long> juryIdList = userProfileRepository.getByRoleidAndPreferredsectorsAndUserid(3,
							sector.toLowerCase(), juryIds);
					for (Long juryId : juryIdList) {
						UserDTO userDTO = UserDTO.builder().id(juryId).name(userRepository.getName(juryId, true))
								.build();
						userDTOList.add(userDTO);
					}
				}
			} else {
				for (Long juryId : juryIds) {
					UserDTO userDTO = UserDTO.builder().id(juryId).name(userRepository.getName(juryId, true)).build();
					userDTOList.add(userDTO);
				}
			}
			userPageDTO.setResponseModelList(new ArrayList<>(userDTOList));
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> startupAdminList(UserPageDTO userPageDTO, HttpServletResponse response)
			throws Exception {

		ResponseDTO responseDTO = new ResponseDTO();
		Pageable paging = null;
		Page<StartupApplicationModel> startupApplicationPageList = null;

		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("createdtimestamp").ascending());
		} else {
			paging = PageRequest.of(0, 25, Sort.by("createdtimestamp").ascending());
		}

		List<Long> userIdList = null;
		List<Long> applicationFiltereduserIdList = null;

		if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {
			Page<UserModel> userModelPageList = userRepository
					.findByNameContainsIgnoreCaseAndRoleid(userPageDTO.getSearchString(), 4, paging);

			if (userModelPageList != null && userModelPageList.getContent() != null
					&& userModelPageList.getContent().size() > 0) {
				List<UserDTO> userDTOList = userModelPageList.getContent().stream()
						.map(userModel -> constructStartupResponseModelMin(userModel)).collect(Collectors.toList());

				userPageDTO.setTotalPages(userModelPageList.getTotalPages());
				userPageDTO.setCount(userModelPageList.getTotalElements());
				userPageDTO.setResponseModelList(userDTOList);
			}

		} else {
			if (userPageDTO.getActive() == 0) {
				if (!userPageDTO.isApplicationStatus()) {
					Page<UserModel> userModelPageList = userRepository.findByActiveAndEnabled(true, false, paging);
					if (userModelPageList != null && userModelPageList.getContent() != null
							&& userModelPageList.getContent().size() > 0) {
						List<UserDTO> userDTOList = userModelPageList.getContent().stream()
								.map(userModel -> constructStartupResponseModelMin(userModel))
								.collect(Collectors.toList());

						userPageDTO.setTotalPages(userModelPageList.getTotalPages());
						userPageDTO.setCount(userModelPageList.getTotalElements());
						userPageDTO.setResponseModelList(userDTOList);
					}
				}
			} else {
				userIdList = userRepository.getUsersIdListByActiveAndEnabled(true, true);
				applicationFiltereduserIdList = startupApplicationRepository.getStartupIdsByAcceptTermsAndActive(true,
						true, userIdList);
				if (!userPageDTO.isApplicationStatus()) {
					userIdList.removeAll(applicationFiltereduserIdList);
					applicationFiltereduserIdList = new ArrayList<>(userIdList);
				}
			}

			if (applicationFiltereduserIdList != null && applicationFiltereduserIdList.size() > 0) {
				if (userPageDTO.getSectors() != null && userPageDTO.getSectors().size() > 0) {

					if (userPageDTO.getStartupStage() != null && !userPageDTO.getStartupStage().isEmpty()) {

						if (userPageDTO.getRevenuStage() != null && !userPageDTO.getRevenuStage().isEmpty()) {

							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {

								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndStartupstageAndRevenustageAndCity(
												applicationFiltereduserIdList, userPageDTO.getSectors(),
												userPageDTO.getStartupStage(), userPageDTO.getRevenuStage(),
												userPageDTO.getCity(), paging);

							} else {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndStartupstageAndRevenustage(
												applicationFiltereduserIdList, userPageDTO.getSectors(),
												userPageDTO.getStartupStage(), userPageDTO.getRevenuStage(), paging);
							}
						} else {
							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndStartupstageAndCity(applicationFiltereduserIdList,
												userPageDTO.getSectors(), userPageDTO.getStartupStage(),
												userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndStartupstage(applicationFiltereduserIdList,
												userPageDTO.getSectors(), userPageDTO.getStartupStage(), paging);
							}
						}

					} else {
						if (userPageDTO.getRevenuStage() != null && !userPageDTO.getRevenuStage().isEmpty()) {

							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndRevenustageAndCity(applicationFiltereduserIdList,
												userPageDTO.getSectors(), userPageDTO.getRevenuStage(),
												userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndRevenustage(applicationFiltereduserIdList,
												userPageDTO.getSectors(), userPageDTO.getRevenuStage(), paging);

							}
						} else {
							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndSectorInAndCity(applicationFiltereduserIdList,
												userPageDTO.getSectors(), userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository.findByUseridInAndSectorIn(
										applicationFiltereduserIdList, userPageDTO.getSectors(), paging);
							}
						}
					}
				} else {
					if (userPageDTO.getStartupStage() != null && !userPageDTO.getStartupStage().isEmpty()) {

						if (userPageDTO.getRevenuStage() != null && !userPageDTO.getRevenuStage().isEmpty()) {

							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndStartupstageAndRevenustageAndCity(
												applicationFiltereduserIdList, userPageDTO.getStartupStage(),
												userPageDTO.getRevenuStage(), userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndStartupstageAndRevenustage(applicationFiltereduserIdList,
												userPageDTO.getStartupStage(), userPageDTO.getRevenuStage(), paging);
							}
						} else {
							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndStartupstageAndCity(applicationFiltereduserIdList,
												userPageDTO.getStartupStage(), userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository.findByUseridInAndStartupstage(
										applicationFiltereduserIdList, userPageDTO.getStartupStage(), paging);
							}
						}

					} else {
						if (userPageDTO.getRevenuStage() != null && !userPageDTO.getRevenuStage().isEmpty()) {

							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridInAndRevenustageAndCity(applicationFiltereduserIdList,
												userPageDTO.getRevenuStage(), userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository.findByUseridInAndRevenustage(
										applicationFiltereduserIdList, userPageDTO.getRevenuStage(), paging);
							}
						} else {
							if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
								startupApplicationPageList = startupApplicationRepository.findByUseridInAndCity(
										applicationFiltereduserIdList, userPageDTO.getCity(), paging);
							} else {
								startupApplicationPageList = startupApplicationRepository
										.findByUseridIn(applicationFiltereduserIdList, paging);
							}
						}
					}
				}
			}
		}

		if (startupApplicationPageList != null && startupApplicationPageList.getContent() != null
				&& startupApplicationPageList.getContent().size() > 0) {
			List<UserDTO> userDTOList = startupApplicationPageList.getContent().stream()
					.map(startupAppModel -> constructStartupResponseModel(startupAppModel))
					.collect(Collectors.toList());

			userPageDTO.setTotalPages(startupApplicationPageList.getTotalPages());
			userPageDTO.setCount(startupApplicationPageList.getTotalElements());
			userPageDTO.setResponseModelList(userDTOList);

		}
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	private UserDTO constructStartupResponseModel(StartupApplicationModel startupAppModel) {

		UserModel userModel = userRepository.findById(startupAppModel.getUserid());
		UserDTO userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid())
				.name(userModel.getName()).email(userModel.getEmail()).phone(userModel.getPhone())
				.accountVerified(userModel.isEnabled()).active(userModel.isActive()).sector(startupAppModel.getSector())
				.startupRevenueStage(startupAppModel.getRevenustage()).startupStage(startupAppModel.getStartupstage())
				.city(startupAppModel.getCity()).build();
		return userDTO;
	}

	private UserDTO constructStartupResponseModelV2(StartupApplicationModel startupAppModel) {

		UserModel userModel = userRepository.findById(startupAppModel.getUserid());
		UserFavModel userFavModel = userFavRepository.findByUseridAndActiveAndTypeContains(startupAppModel.getUserid(),
				true, "TANFUND");

		UserDTO userDTO = UserDTO.builder().id(userModel.getId())
				.fav(userFavModel != null ? userFavModel.isFav() : false).name(userModel.getName())
				.comments(userFavModel != null ? userFavModel.getComments() : null).email(userModel.getEmail())
				.phone(userModel.getPhone()).startupStage(startupAppModel.getStartupstage())
				.sector(startupAppModel.getSector()).city(startupAppModel.getCity())
				.startupRevenueStage(startupAppModel.getRevenustage()).annualRevenue(startupAppModel.getAnnualrevenue())
				.totalFundRaised(startupAppModel.getTotalfundsraised())
				.incubationName(startupAppModel.getIncubationcentername())
				.category(startupAppModel.getStartupcategory()).about(startupAppModel.getBriefstartupdescription())
				.customers(startupAppModel.getNoofcustomers()).build();

		if (startupAppModel.getPitchdeckname() != null && !startupAppModel.getPitchdeckname().isEmpty()) {
			String preSignedFileUrl = awsUtil.getpreSignedFile(48, startupAppModel.getPitchdeckname());
			if (!preSignedFileUrl.isEmpty()) {
				userDTO.setPitchDeckName(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + startupAppModel.getPitchdeckname());
			}
		}

		List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();
		List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
				.findByStartupapplicationidAndActive(startupAppModel.getId(), true);
		if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
			for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
				StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
						.name(startupFoundersModel.getName()).linkedIn(startupFoundersModel.getLinkedin()).build();
				startupFoundersDTOList.add(startupFoundersDTO);
			}
			userDTO.setFounders(startupFoundersDTOList);
		}
		return userDTO;
	}

	private UserDTO constructStartupResponseModelMin(UserModel userModel) {

		UserDTO userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid())
				.name(userModel.getName()).email(userModel.getEmail()).phone(userModel.getPhone())
				.accountVerified(userModel.isEnabled()).active(userModel.isActive()).build();
		return userDTO;
	}

	public String generateProductImportExcel() throws Exception {

		File file = ResourceUtils.getFile("classpath:SC_ST_Application_2023.xlsx");
		java.io.InputStream excelFile = new FileInputStream(file);

		@SuppressWarnings("resource")
		Workbook workbook = new XSSFWorkbook(excelFile);

		Sheet datatypeSheet = workbook.getSheetAt(0);

//		int rowTotal = datatypeSheet.getLastRowNum();

		long num = 6579;
		for (int i = 0; i < datatypeSheet.getPhysicalNumberOfRows(); i++) {

			@SuppressWarnings("unused")
			int totalcustomer = 0;
			String targetCustomer = null;
			String fundRaised = null;
			String awardsOrProject = null;
			ZonedDateTime zonedDateTime = null;
			Row currentRow = datatypeSheet.getRow(i);
			Iterator<Cell> cellIterator = currentRow.iterator();
			UserModel userModel = new UserModel();
			StartupApplicationModel startupApplicationModel = new StartupApplicationModel();
			StartupFoundersModel startupFoundersModel = new StartupFoundersModel();
			StartupMarketCompetitorsModel startupMarketCompetitorsModel = new StartupMarketCompetitorsModel();
			StartupFundHistoryModel startupFundHistoryModel = new StartupFundHistoryModel();

			while (cellIterator.hasNext()) {
				Cell currentCell = cellIterator.next();
				if (currentCell.getColumnIndex() == 0) {
					try {

						Date date = currentCell.getDateCellValue();
						LocalDate localDate = date.toInstant().atZone(ZoneId.of("UTC")).toLocalDate();
						zonedDateTime = localDate.atStartOfDay(ZoneId.of("Asia/Kolkata"));

					} catch (Exception ex) {
						throw new Exception("Createdtimestamp :: " + ex.getMessage());
					}
				} else if (currentCell.getColumnIndex() == 1) {
					try {
						startupFoundersModel.setName(currentCell.getStringCellValue().trim());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 2) {
					try {
						DataFormatter formatter = new DataFormatter();
						String val = formatter.formatCellValue(currentCell);
						userModel.setPhone(val);
						startupFoundersModel.setPhone(val);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				} else if (currentCell.getColumnIndex() == 3) {
					try {
						userModel.setEmail(currentCell.getStringCellValue());
						startupFoundersModel.setEmail(currentCell.getStringCellValue().trim());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 4) {
					try {
						startupFoundersModel.setCommunity(currentCell.getStringCellValue().trim());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 5) {
					try {
						startupFoundersModel.setCaste(currentCell.getStringCellValue().trim());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 6) {
					try {
						String communitycertificate = "";

						String urlString = currentCell.getStringCellValue();
						if (urlString != null && !urlString.isEmpty()) {
							urlString = urlString.replace("https://drive.google.com/open?id=",
									currentCell.getStringCellValue());
							urlString = urlString + "&export=download";
							URL url = new URL(urlString);
							URLConnection connection = url.openConnection();
							InputStream inputStream = connection.getInputStream();
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									IOUtils.toByteArray(inputStream));
							try {
								communitycertificate = awsUtil.saveFile(targetStream, "com_cer" + 17, "pdf",
										userModel.getId(), "profile");
								startupFoundersModel.setCommunitycertificate(communitycertificate);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 7) {
					try {
						userModel.setName(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}

				} else if (currentCell.getColumnIndex() == 8) {
					try {
						startupApplicationModel.setEntitytype(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 9) {
					try {
						startupApplicationModel.setSector(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 10) {
					try {

						String pattern = "MM/dd/yyyy";
						DateFormat df = new SimpleDateFormat(pattern);
						Date date = currentCell.getDateCellValue();
						String todayAsString = df.format(date);

						startupApplicationModel.setIncorporateddate(todayAsString);
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 11) {
					try {
						startupApplicationModel.setCertificatenumber(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}

				} else if (currentCell.getColumnIndex() == 12) {
					try {
						String incorporationcertificate = "";

						String urlString = currentCell.getStringCellValue();
						if (urlString != null && !urlString.isEmpty()) {
							urlString = urlString.replace("https://drive.google.com/open?id=",
									currentCell.getStringCellValue());
							urlString = urlString + "&export=download";
							URL url = new URL(urlString);
							URLConnection connection = url.openConnection();
							InputStream inputStream = connection.getInputStream();
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									IOUtils.toByteArray(inputStream));
							try {
								incorporationcertificate = awsUtil.saveFile(targetStream, "incor_cer" + 1, "pdf",
										userModel.getId(), "profile");
								startupApplicationModel.setIncorpcertificatename(incorporationcertificate);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 13) {
					try {
						String udhyamregistrationcertificate = "";

						String urlString = currentCell.getStringCellValue();
						if (urlString != null && !urlString.isEmpty()) {
							urlString = urlString.replace("https://drive.google.com/open?id=",
									currentCell.getStringCellValue());
							urlString = urlString + "&export=download";
							URL url = new URL(urlString);
							URLConnection connection = url.openConnection();
							InputStream inputStream = connection.getInputStream();
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									IOUtils.toByteArray(inputStream));
							try {
								udhyamregistrationcertificate = awsUtil.saveFile(targetStream, "udh_cer" + 1, "pdf",
										userModel.getId(), "profile");
								startupApplicationModel.setUdayamcertificatename(udhyamregistrationcertificate);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 14) {
					try {
						String moadocname = "";

						String urlString = currentCell.getStringCellValue();
						if (urlString != null && !urlString.isEmpty()) {
							urlString = urlString.replace("https://drive.google.com/open?id=",
									currentCell.getStringCellValue());
							urlString = urlString + "&export=download";
							URL url = new URL(urlString);
							URLConnection connection = url.openConnection();
							InputStream inputStream = connection.getInputStream();
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									IOUtils.toByteArray(inputStream));
							try {
								moadocname = awsUtil.saveFile(targetStream, "moa_doc" + 1, "pdf", userModel.getId(),
										"profile");
								startupApplicationModel.setMoadocname(moadocname);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 15) {
					try {
						boolean dpiit = false;
						if (currentCell.getStringCellValue().equalsIgnoreCase("Yes")) {
							dpiit = true;
						}
						startupApplicationModel.setDpiitregistered(dpiit);
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 16) {
					try {
						String dpiitcertificate = "";

						String urlString = currentCell.getStringCellValue();
						if (urlString != null && !urlString.isEmpty()) {
							urlString = urlString.replace("https://drive.google.com/open?id=",
									currentCell.getStringCellValue());
							urlString = urlString + "&export=download";
							URL url = new URL(urlString);
							URLConnection connection = url.openConnection();
							InputStream inputStream = connection.getInputStream();
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									IOUtils.toByteArray(inputStream));
							try {
								dpiitcertificate = awsUtil.saveFile(targetStream, "dpi_cer" + 1, "pdf",
										userModel.getId(), "profile");
								startupApplicationModel.setDpiitcertificatename(dpiitcertificate);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 17) {
					try {
						startupApplicationModel.setAddress(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 18) {
					try {
						startupApplicationModel.setCity(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 19) {
					try {
						startupApplicationModel.setBriefstartupdescription(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 20) {
					try {
						startupApplicationModel.setWebsite(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 21) {
					try {
						startupApplicationModel.setBriefproblemstatement(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 22) {
					try {
						startupApplicationModel.setBriefproposedsolution(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 23) {
					try {
						startupApplicationModel.setUniqueness(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 24) {
					try {
						DataFormatter formatter = new DataFormatter();
						String val = formatter.formatCellValue(currentCell);
						startupApplicationModel.setAnnualrevenue(val);
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 25) {
					try {
						targetCustomer = currentCell.getStringCellValue();
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 26) {
					try {
						DataFormatter formatter = new DataFormatter();
						String val = formatter.formatCellValue(currentCell);
						totalcustomer = Integer.valueOf(val);
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 27) {
					try {
						DataFormatter formatter = new DataFormatter();
						String val = formatter.formatCellValue(currentCell);
						startupApplicationModel.setExpectedfunding(val);
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 28) {
					try {
						startupApplicationModel.setUtilizationdesc(currentCell.getStringCellValue());
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 29) {
					try {
						fundRaised = currentCell.getStringCellValue();
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 30) {
					try {
						awardsOrProject = currentCell.getStringCellValue();
					} catch (Exception ex) {
					}
				} else if (currentCell.getColumnIndex() == 31) {
					try {
						String pitchDesk = "";

						String urlString = currentCell.getStringCellValue();
						if (urlString != null && !urlString.isEmpty()) {
							urlString = urlString.replace("https://drive.google.com/open?id=",
									"https://drive.usercontent.google.com/u/0/uc?id=");
							urlString = urlString + "&export=download";
							URL url = new URL(urlString);
							URLConnection connection = url.openConnection();
							InputStream inputStream = connection.getInputStream();
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									IOUtils.toByteArray(inputStream));
							try {
								pitchDesk = awsUtil.saveFile(targetStream, "pit_" + 1, "pdf", userModel.getId(),
										"profile");
								startupApplicationModel.setPitchdeckname(pitchDesk);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					} catch (Exception ex) {
					}
				}
			}
			startupApplicationModel.setState("Tamil Nadu");

			userModel.setRoleid(4);
			userModel.setEnabled(true);
			userModel.setPassword("$2a$10$6MSZ4J/inLMKsNL/TyQIXek.eOk0iXJcCSQXj9.Pitk2N.2iQwTcm");
			userModel.setForcechangepassword(true);
			userModel.setUsername("TANFUNDS" + num);
			userModel.setCreatedby("AMIZHTH_SCST_MANUAL");
			userModel.setCreatedtimestamp(zonedDateTime);
			userModel.setActive(true);

			UserModel userModel2 = userRepository.findByEmailIgnoreCaseAndActive(userModel.getEmail(), true);
			if (userModel2 != null) {

				startupApplicationModel = startupApplicationRepository.findByUseridAndActive(userModel2.getId(), true);
				if (startupApplicationModel != null) {
					startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

					startupFoundersModel = startupFoundersRepository.findByStartupapplicationidAndNameAndActive(
							startupApplicationModel.getId(), startupFoundersModel.getName(), true);

					if (startupFoundersModel != null) {
						startupFoundersModel.setStartupapplicationid(startupApplicationModel.getId());
						startupFoundersModel.setActive(true);
						startupFoundersModel.setCreatedby("AMIZHTH_SCST_MANUAL");
						startupFoundersModel.setCreatedtimestamp(zonedDateTime);
						startupFoundersRepository.save(startupFoundersModel);
					}
					startupFundHistoryModel = startupFundHistoryRepository.findByActiveAndStartupapplicationid(true,
							startupApplicationModel.getId());
					if (startupFundHistoryModel != null) {
						startupFundHistoryModel.setFundraised(fundRaised);
						startupFundHistoryRepository.save(startupFundHistoryModel);
					}
				}

				startupMarketCompetitorsModel.setAwardsorprojects(awardsOrProject);
				startupMarketCompetitorsModel.setTargetcustomers(targetCustomer);
				startupMarketCompetitorsModel.setActive(true);
				startupMarketCompetitorsModel.setCreatedby("AMIZHTH_SCST_MANUAL");
				startupMarketCompetitorsRepository.save(startupMarketCompetitorsModel);
			} else {
				userModel = userRepository.save(userModel);
				num = num + 1;
				startupApplicationModel.setUserid(userModel.getId());
				startupApplicationModel.setEdit(true);
				startupApplicationModel.setAcceptscstterms(true);
				startupApplicationModel.setActive(true);
				startupApplicationModel.setCreatedby("AMIZHTH_SCST_MANUAL");
				startupApplicationModel.setCreatedtimestamp(zonedDateTime);
				startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

				startupMarketCompetitorsModel.setStartupapplicationid(startupApplicationModel.getId());
				startupMarketCompetitorsModel.setActive(true);
				startupMarketCompetitorsModel.setAwardsorprojects(awardsOrProject);
				startupMarketCompetitorsModel.setTargetcustomers(targetCustomer);
				startupMarketCompetitorsRepository.save(startupMarketCompetitorsModel);

				startupFundHistoryModel.setStartupapplicationid(startupApplicationModel.getId());
				startupFundHistoryModel.setActive(true);
				startupFundHistoryRepository.save(startupFundHistoryModel);

				startupFoundersModel.setStartupapplicationid(startupApplicationModel.getId());
				startupFoundersModel.setActive(true);
				startupFoundersModel.setCreatedby("AMIZHTH_SCST_MANUAL");
				startupFoundersModel.setCreatedtimestamp(zonedDateTime);
				startupFoundersRepository.save(startupFoundersModel);

				startupPartnerUtil.assignScstHubToStartupManual(startupApplicationModel);
			}
		}

		workbook.close();
		String status = "success";
		return status;
	}

	public ResponseEntity<ResponseDTO> userManualImport(MultipartFile file) {
		UserModel loggedInUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<String> ccAdmin = null;
		if (loggedInUserModel.getRoleid() != 9) {
			ccAdmin = userRepository.getEmailListByRole(true, 9);
		}
		String fileName = "";
		try {
			DateTimeFormatter dft = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
			String datetimef = LocalDateTime.now().format(dft);
			fileName = "/opt/tanfund/temp/" + datetimef + "_" + file.getOriginalFilename();
			File file2 = new File(fileName);
			file.transferTo(file2);
		} catch (Exception e) {
			logger.error("Exception in reading file :: " + e.getMessage());
			fileName = "";
		}
		ResponseDTO responseDTO = new ResponseDTO();
		if (fileName.isEmpty()) {
			responseDTO.setResponseStatus("Failed");
		} else {
			responseDTO.setResponseStatus("Success");
			scstUserImportServiceImpl.userManualImport(fileName, jwtTokenUtil.getUserName(), ccAdmin);
		}
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> scstUsersRemove(List<Long> userids) {
		UserModel loggedInUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		ResponseDTO responseDTO = new ResponseDTO();
		if (userids != null && userids.size() > 0) {
			for (long id : userids) {
				String removedEmail = "";
				UserRemoveLogModel userRemoveLogModel = UserRemoveLogModel.builder().userid(id)
						.createdby(jwtTokenUtil.getUserName()).createdtimestamp(ZonedDateTime.now()).build();
				userRemoveLogRepository.save(userRemoveLogModel);
				try {

					StartupApplicationModel startupApplicationModel = startupApplicationRepository
							.findByUseridAndActive(id, true);
					if (startupApplicationModel != null) {

						StartupPartnerModel startupPartnerModel = startupPartnerRepository
								.findByActiveAndStartupidAndFundContains(true, id, "scst");

						List<StartupPartnerModel> tanfundTanseedstartupPartnerModels = startupPartnerRepository
								.getListUsingFundContainsAndStartupidAndActive("tanfund", id, true);
						if (tanfundTanseedstartupPartnerModels.isEmpty()) {
							tanfundTanseedstartupPartnerModels = startupPartnerRepository
									.getListUsingFundContainsAndStartupidAndActive("tanseed", id, true);
						}
						if (tanfundTanseedstartupPartnerModels.isEmpty()) {
							UserModel userModel = userRepository.findByIdAndActive(id, true);
							if (userModel != null) {
								removedEmail = userModel.getEmail();
								userModel.setActive(false);
								userModel.setModifiedby(jwtTokenUtil.getUserName());
								userModel.setModifiedtimestamp(ZonedDateTime.now());
								userRepository.save(userModel);
							}
							List<StartupFoundersModel> startupFoundersModels = startupFoundersRepository
									.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
							if (startupFoundersModels != null && startupFoundersModels.size() > 0) {
								for (StartupFoundersModel startupFoundersModel : startupFoundersModels) {
									startupFoundersModel.setActive(false);
									startupFoundersModel.setModifiedby(jwtTokenUtil.getUserName());
									startupFoundersModel.setModifiedtimestamp(ZonedDateTime.now());
								}
								startupFoundersRepository.saveAll(startupFoundersModels);
							}

							// 2. StartupMarketCompetitors
							StartupMarketCompetitorsModel startupMarketCompetitorsModels = startupMarketCompetitorsRepository
									.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
							if (startupMarketCompetitorsModels != null) {
								startupMarketCompetitorsModels.setActive(false);
								startupMarketCompetitorsModels.setModifiedby(jwtTokenUtil.getUserName());
								startupMarketCompetitorsModels.setModifiedtimestamp(ZonedDateTime.now());
								startupMarketCompetitorsRepository.save(startupMarketCompetitorsModels);
							}

							startupApplicationModel.setActive(false);
							startupApplicationModel.setModifiedby(jwtTokenUtil.getUserName());
							startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
							startupApplicationRepository.save(startupApplicationModel);

						}
						if (startupPartnerModel != null) {
							startupPartnerModel.setActive(false);
							startupPartnerModel.setModifiedby(jwtTokenUtil.getUserName());
							startupPartnerModel.setModifiedtimestamp(ZonedDateTime.now());
							startupPartnerRepository.save(startupPartnerModel);
						}
						// 10. StartupFddDetails
						StartupFddDetailsModel startupFddDetailsModels = startupFddDetailsRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupFddDetailsModels != null) {
							startupFddDetailsModels.setActive(false);
							startupFddDetailsModels.setModifiedby(jwtTokenUtil.getUserName());
							startupFddDetailsModels.setModifiedtime(ZonedDateTime.now());
							startupFddDetailsRepository.save(startupFddDetailsModels);
						}

						// 11. StartupLddDetails
						StartupLddDetailsModel startupLddDetailsModels = startupLddDetailsRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupLddDetailsModels != null) {
							startupLddDetailsModels.setActive(false);
							startupLddDetailsModels.setModifiedby(jwtTokenUtil.getUserName());
							startupLddDetailsModels.setModifiedtimestamp(ZonedDateTime.now());
							startupLddDetailsRepository.save(startupLddDetailsModels);
						}

						// 12. StartupDocuments
						StartupDocumentsModel startupDocumentsModels = startupDocumentsRespository
								.findByStartupidAndActive(startupApplicationModel.getId(), true);
						if (startupDocumentsModels != null) {
							startupDocumentsModels.setActive(false);
							startupDocumentsModels.setModifiedby(jwtTokenUtil.getUserName());
							startupDocumentsModels.setModifiedtimestamp(ZonedDateTime.now());
							startupDocumentsRespository.save(startupDocumentsModels);
						}

//							if (startupPartnerModel.isImported()) {
//								List<StartupPartnerModel> startupPartnerModelList = startupPartnerRepository
//										.findByActiveAndStartupidAndFundNotContains(true, id, "scst");
//								if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
//									// Do Not delete founder, market competitors, startup application and user
//								} else {
//									// when user applied only for scst fund, Delete founder, market competitors,
//									// startup application and user
//									startupFoundersRepository.deleteByStartupapplicationidAndActive(
//											startupApplicationModel.getId(), true);
//									startupMarketCompetitorsRepository.deleteByStartupapplicationidAndActive(
//											startupApplicationModel.getId(), true);
//									startupApplicationRepository.deleteById((int) startupApplicationModel.getId());
//									userRepository.deleteById((int) id);
//								}
//							} 
//							else {
//								// User onboarded through portal, enable edit
//								startupApplicationModel.setAcceptscstterms(false);
//								startupApplicationModel.setEdit(true);
//								startupApplicationModel.setModifiedby(jwtTokenUtil.getUserName());
//								startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
//								startupApplicationRepository.save(startupApplicationModel);
//							}

						if (startupPartnerModel != null) {
							tanfundTanseedstartupPartnerModels.add(startupPartnerModel);
						}
						if (tanfundTanseedstartupPartnerModels != null
								&& tanfundTanseedstartupPartnerModels.size() > 0) {
							List<Long> panelRoundsIdsList = new ArrayList<>();
							List<Long> panelRoundsJuryIdList = new ArrayList<>();
							List<Long> panelRoundsQuestionsIdList = new ArrayList<>();
							List<Long> panelRoundsJuryQuestionsIdList = new ArrayList<>();

							for (StartupPartnerModel startupPartnerModel1 : tanfundTanseedstartupPartnerModels) {
								List<Long> panelRoundsIds = panelRoundsRepository.getPanelRoundId(true,
										startupPartnerModel1.getPartnerorinvestorid());
								if (panelRoundsIds != null && panelRoundsIds.size() > 0) {
									panelRoundsIdsList.addAll(panelRoundsIds);
								}
							}

							if (panelRoundsIdsList != null && panelRoundsIdsList.size() > 0) {

								panelRoundsJuryIdList = panelRoundJuryRepository
										.getByActiveAndPanelroundsidIn(panelRoundsIdsList, true);
								panelRoundsQuestionsIdList = panelRoundQuestionsRepository
										.getByActiveAndPanelroundsidIn(true, panelRoundsIdsList);

								if (panelRoundsJuryIdList != null && panelRoundsJuryIdList.size() > 0) {
									panelRoundsJuryQuestionsIdList = panelRoundQuestionsJuryRepository
											.getByActiveAndPanelroundJuryIdIn(panelRoundsJuryIdList, true);
								}

								if (panelRoundsJuryQuestionsIdList != null
										&& panelRoundsJuryQuestionsIdList.size() > 0) {
									List<StartupPanelRoundQuestionsJuryModel> startupPanelRoundQuestionsJuryModels = startupPanelRoundQuestionsJuryRepository
											.findByPanelroundquestionsjuryidInAndStartupidAndActive(
													panelRoundsJuryQuestionsIdList, id, true);
									if (startupPanelRoundQuestionsJuryModels != null
											&& startupPanelRoundQuestionsJuryModels.size() > 0) {
										for (StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel : startupPanelRoundQuestionsJuryModels) {
											startupPanelRoundQuestionsJuryModel.setActive(false);
											startupPanelRoundQuestionsJuryModel
													.setModifiedby(jwtTokenUtil.getUserName());
											startupPanelRoundQuestionsJuryModel
													.setModifiedtimestamp(ZonedDateTime.now());
										}
										startupPanelRoundQuestionsJuryRepository
												.saveAll(startupPanelRoundQuestionsJuryModels);
									}
								}

								List<StartupPanelRoundModel> startupPanelRoundModels = startupPanelRoundRepository
										.findByPanelroundsidInAndStartupidAndActive(panelRoundsIdsList, id, true);
								if (startupPanelRoundModels != null && startupPanelRoundModels.size() > 0) {
									for (StartupPanelRoundModel startupPanelRoundModel : startupPanelRoundModels) {
										startupPanelRoundModel.setActive(false);
										startupPanelRoundModel.setModifiedby(jwtTokenUtil.getUserName());
										startupPanelRoundModel.setModifiedtimestamp(ZonedDateTime.now());
									}
									startupPanelRoundRepository.saveAll(startupPanelRoundModels);
								}
							}
							if (panelRoundsQuestionsIdList != null && panelRoundsQuestionsIdList.size() > 0) {
								List<StartupPanelRoundQuestionsModel> startupPanelRoundQuestionsModels = startupPanelRoundQuestionsRepository
										.findByStartupidAndPanelroundquestionsidInAndActive(id,
												panelRoundsQuestionsIdList, true);
								if (startupPanelRoundQuestionsModels != null
										&& startupPanelRoundQuestionsModels.size() > 0) {
									for (StartupPanelRoundQuestionsModel model : startupPanelRoundQuestionsModels) {
										model.setActive(false);
										model.setModifiedby(jwtTokenUtil.getUserName());
										model.setModifiedtimestamp(ZonedDateTime.now());
									}
									startupPanelRoundQuestionsRepository.saveAll(startupPanelRoundQuestionsModels);
								}
							}
							if (panelRoundsJuryIdList != null && panelRoundsJuryIdList.size() > 0) {
								List<StartupPanelRoundJuryModel> startupPanelRoundJuryModels = startupPanelRoundJuryRepository
										.findByPanelroundjuryidInAndStartupidAndActive(panelRoundsJuryIdList, id, true);
								if (startupPanelRoundJuryModels != null && startupPanelRoundJuryModels.size() > 0) {
									for (StartupPanelRoundJuryModel startupPanelRoundJuryModel : startupPanelRoundJuryModels) {
										startupPanelRoundJuryModel.setActive(false);
										startupPanelRoundJuryModel.setModifiedby(jwtTokenUtil.getUserName());
										startupPanelRoundJuryModel.setModifiedtimestamp(ZonedDateTime.now());
									}
									startupPanelRoundJuryRepository.saveAll(startupPanelRoundJuryModels);
								}
							}
						}

						List<StartupBddModel> startupBddModels = startupBddRepository.findByStartupidAndActive(id,
								true);
						if (startupBddModels != null && startupBddModels.size() > 0) {
							for (StartupBddModel model : startupBddModels) {
								model.setActive(false);
								model.setModifiedby(jwtTokenUtil.getUserName());
								model.setModifiedtimestamp(ZonedDateTime.now());
							}
							startupBddRepository.saveAll(startupBddModels);
						}

						List<StartupLddModel> startupLddModels = startupLddRepository.findByStartupidAndActive(id,
								true);
						if (startupLddModels != null && startupLddModels.size() > 0) {
							for (StartupLddModel model : startupLddModels) {
								model.setActive(false);
								model.setModifiedby(jwtTokenUtil.getUserName());
								model.setModifiedtimestamp(ZonedDateTime.now());
							}
							startupLddRepository.saveAll(startupLddModels);
						}

						List<StartupFddModel> startupFddModels = startupFddRepository.findByStartupidAndActive(id,
								true);
						if (startupFddModels != null && startupFddModels.size() > 0) {
							for (StartupFddModel model : startupFddModels) {
								model.setActive(false);
								model.setModifiedby(jwtTokenUtil.getUserName());
								model.setModifiedtimestamp(ZonedDateTime.now());
							}
							startupFddRepository.saveAll(startupFddModels);
						}

						// 13. StartupPartner

//								startupFoundersRepository
//										.deleteByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
//								startupMarketCompetitorsRepository
//										.deleteByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
//								startupApplicationRepository.deleteById((int) startupApplicationModel.getId());
//	
//								// StartupPanelRound Delete using PanelRounds
//								startupPanelRoundRepository.deleteByPanelroundsidAndStartupidAndActive(id, true,
//										startupPartnerModel.getPartnerorinvestorid());
//	
//								// StartupPanelRoundJury Delete using PanelRounds
//								startupPanelRoundJuryRepository.deleteByPanelroundjuryidAndStartupidAndActive(id, true,
//										startupPartnerModel.getPartnerorinvestorid());
//	
//								// StartupPanelRoundQuestions Delete using PanelRounds
//								startupPanelRoundQuestionsRepository.deleteByPanelroundquestionidAndStartupidAndActive(id,
//										true, startupPartnerModel.getPartnerorinvestorid());
//	
//								// StartupPanelRoundQuestionsJury Delete using PanelRounds
//								startupPanelRoundQuestionsJuryRepository
//										.deleteByPanelroundquestionsjuryAndPanelroundjuryStartupidAndActive(id, true,
//												startupPartnerModel.getPartnerorinvestorid());
//								// StartupBdd delete
//								startupBddRepository.deleteByStartupidAndActive(id, true);
//	
//								// StartupLdd delete
//								startupLddRepository.deleteByStartupidAndActive(id, true);
//	
//								// StartupFdd delete
//								startupFddRepository.deleteByStartupidAndActive(id, true);
//	
//								startupFddDetailsRepository
//										.deleteByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
//	
//								startupLddDetailsRepository
//										.deleteByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
//	
//								startupDocumentsRespository.deleteByStartupidAndActive(startupApplicationModel.getId(),
//										true);
//	
//								startupPartnerRepository.delete(startupPartnerModel);
					}

					if (removedEmail != null && !removedEmail.isEmpty()) {
						List<String> ccAdmin = null;
						if (loggedInUserModel.getRoleid() != 9) {
							ccAdmin = userRepository.getEmailListByRole(true, 9);
						}
						UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
						emailUtil.scstUserRemove(removedEmail, userModel.getEmail(), userModel.getId(), ccAdmin);
					}

					userRemoveLogModel.setStatus("Succesfully Removed");
					userRemoveLogModel.setEmail(removedEmail);

					responseDTO.setResponseStatus("Success");
				} catch (Exception ex) {
					String status = userRemoveLogModel.getStatus() != null ? userRemoveLogModel.getStatus() : "";
					userRemoveLogModel.setStatus(status + "Failed :: " + ex.getMessage());
					userRemoveLogModel.setEmail(removedEmail);
					ex.printStackTrace();
				}

				userRemoveLogRepository.save(userRemoveLogModel);
			}
		}
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> generateEoiPdf(List<Long> startupIdList) {

		String outputPath = "";
		HashMap<String, String> hashMap = new HashMap<String, String>();

		String template = "<!DOCTYPE html>\r\n" + "<html lang=\"en\">\r\n" + "\r\n" + "<head>\r\n"
				+ "    <meta charset=\"UTF-8\">\r\n"
				+ "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
				+ "    <title>Certificate of Acknowledgment</title>\r\n" + "    <style>\r\n" + "        @page {\r\n"
				+ "            size: A4;\r\n" + "            margin: 0mm;\r\n" + "        }\r\n" + "\r\n"
				+ "        body {\r\n" + "            font-family: Arial, sans-serif;\r\n"
				+ "            text-align: center;\r\n" + "            margin: 0;\r\n" + "            padding: 0;\r\n"
				+ "        }\r\n" + "\r\n" + "        .container {\r\n" + "            width: 90%;\r\n"
				+ "            margin: 40px auto;\r\n" + "        }\r\n" + "\r\n" + "        .logo {\r\n"
				+ "            width: 150px;\r\n" + "            margin-bottom: 20px;\r\n" + "        }\r\n" + "\r\n"
				+ "        h1 {\r\n" + "            font-size: 24px;\r\n" + "            font-weight: bold;\r\n"
				+ "            margin: 0;\r\n" + "            margin-bottom: 10px;\r\n" + "        }\r\n" + "\r\n"
				+ "        .details,\r\n" + "        .acknowledgment {\r\n" + "            text-align: left;\r\n"
				+ "            margin: 20px 0;\r\n" + "        }\r\n" + "\r\n" + "        .footer {\r\n"
				+ "            font-size: 14px;\r\n" + "            margin-top: 40px;\r\n"
				+ "            border-top: 1px solid;\r\n" + "            padding-top: 10px;\r\n"
				+ "            text-align: left;\r\n" + "            page-break-after: always;\r\n" + "        }\r\n"
				+ "    </style>\r\n" + "</head>\r\n" + "\r\n" + "<body>\r\n" + "    <div class=\"container\">\r\n"
				+ "        <img style=\"height: 70px;width: 300px;padding-top: 30px;\"\r\n"
				+ "            src=\"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/blue+horizontal.png\" alt=\"StartupTN Logo\"\r\n"
				+ "            class=\"logo\">\r\n" + "        <h1>Certificate of Acknowledgment</h1>\r\n" + "\r\n"
				+ "        <div class=\"details\" style=\"padding-top: 25px;\">\r\n"
				+ "            <p><strong>TANFUND Number : </strong> <?userName?><br><strong>Date of Issuance : </strong>\r\n"
				+ "                <?createdTime?></p>\r\n"
				+ "            <p style=\"padding-top: 25px;\">This is to certify that <strong><?company?></strong>,\r\n"
				+ "                represented by <strong><?name?></strong>, has successfully submitted an Expression of\r\n"
				+ "                Interest (EOI) for onboarding on TANFUND to explore potential investment opportunities in Tamil\r\n"
				+ "                Nadu-based startups.</p>\r\n"
				+ "            <p style=\"padding-top: 25px;padding-bottom: 30px;\">The submission has been officially\r\n"
				+ "                <strong>accepted</strong>.\r\n" + "            </p>\r\n" + "        </div>\r\n"
				+ "\r\n"
				+ "        <div class=\"acknowledgment\" style=\"padding-top: 30px;border-top: 1px solid #5c5c5c;;\">\r\n"
				+ "            <h3>Acknowledgment</h3>\r\n"
				+ "            <p>Your EOI submission has been successfully reviewed and accepted. Please keep this certificate as proof of\r\n"
				+ "                your submission for your records.</p>\r\n" + "        </div>\r\n" + "\r\n"
				+ "        <div class=\"details\" style=\"padding-top: 60px;\">\r\n"
				+ "            <p><strong>Authorized by:</strong><br>StartupTN Team</p>\r\n" + "        </div>\r\n"
				+ "\r\n" + "        <div class=\"footer\">\r\n"
				+ "            <p style=\"margin: 0; padding-left: 5px;display: inline-block; transform: skew(-12deg)\">This certificate is\r\n"
				+ "                system-generated and does not require a physical signature.</p>\r\n"
				+ "        </div>\r\n" + "        <div style=\"text-align: left;padding-top: 25px;\">\r\n"
				+ "            <p></p>\r\n" + "            <?name?><br>\r\n" + "            <?city?>,\r\n"
				+ "            <?state?>,\r\n" + "            <?country?><br>\r\n" + "            <?date?>\r\n"
				+ "            </p>\r\n" + "\r\n" + "            <div>\r\n"
				+ "                <p style=\"margin: 0px;\"><b>To</b>,\r\n"
				+ "                <p style=\"padding-left: 23px;margin: 0px;\"> Mission Director & CEO,<br>\r\n"
				+ "                    Tamil Nadu Startup and Innovation Mission,<br>\r\n"
				+ "                    EDII Campus, Chennai - 600032</p>\r\n" + "                </p>\r\n"
				+ "            </div>\r\n" + "\r\n"
				+ "            <p><strong>Subject:</strong> Expression of Interest for TANFUND Collaboration - Reg</p>\r\n"
				+ "            <p><strong>Dear Sir/Madam,</strong></p>\r\n"
				+ "            <p>We, <strong><?company?></strong>, hereby express our keen interest in collaborating with TANFUND.</p>\r\n"
				+ "            <p><strong>Hereby we agree to:</strong></p>\r\n" + "            <ol>\r\n"
				+ "                <li>Exploring diverse investment avenues in Tamil Nadu via the TANFUND Platform.</li><br>\r\n"
				+ "                <li>Evaluating the prospects of establishing an operational base in Tamil Nadu.</li><br>\r\n"
				+ "                <li>Offering our consent to showcase our organization's logo and name in alignment with the\r\n"
				+ "                    collaborative\r\n"
				+ "                    efforts on the TANFUND portal.</li>\r\n" + "            </ol>\r\n"
				+ "            <p><strong>Declaration:</strong></p>\r\n" + "            <ol>\r\n"
				+ "                <li>I am a duly incorporated legal entity, established in accordance with the applicable laws and\r\n"
				+ "                    regulations\r\n"
				+ "                    of the Union of India, duly authorized to engage in the business of making investments in startup\r\n"
				+ "                    enterprises,\r\n"
				+ "                    and I am in full compliance with all relevant statutory provisions and regulatory requirements.</li>\r\n"
				+ "                <br>\r\n"
				+ "                <li>I hereby understand the level of risk involved in investing in a startup, and hereby irrevocably and\r\n"
				+ "                    unconditionally undertake that Startup TN or TANFUND shall not undertake any liability, from and\r\n"
				+ "                    against\r\n"
				+ "                    any and all Losses, disputes (including without limitation legal and other professional fees, and\r\n"
				+ "                    expenses)\r\n"
				+ "                    incurred towards the investments undertaken by means of TANFUND Portal.</li><br>\r\n"
				+ "                <li>I hereby understand that StartupTN or TANFUND, in its absolute discretion, reserves the right to\r\n"
				+ "                    reject\r\n"
				+ "                    my application or discontinue access to TANFUND platform at any juncture, for reasons including, but\r\n"
				+ "                    not\r\n"
				+ "                    limited to, the provision of inaccurate or erroneous information.</li>\r\n"
				+ "            </ol>\r\n" + "            <p><b>Sincerely</b>,<br>\r\n"
				+ "                <?name?><br>\r\n" + "                <?designation?><br>\r\n"
				+ "                <?company?>\r\n" + "            </p>\r\n" + "        </div>\r\n" + "    </div>\r\n"
				+ "</body>\r\n" + "\r\n" + "</html>";

		DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

		if (startupIdList != null && startupIdList.size() > 0) {
			for (long userId : startupIdList) {

				UserModel userModel = userRepository.findByIdAndActive(userId, true);
				hashMap.put("company", userModel.getName());
				hashMap.put("userName", userModel.getUsername());
				hashMap.put("createdTime", "" + userModel.getModifiedtimestamp().format(formatter));

				UserProfileModel userProfileModel = userProfileRepository.findByUserid(userModel.getId());
				if (userProfileModel != null) {
					hashMap.put("name", userProfileModel.getPocname());
					hashMap.put("designation", userProfileModel.getDesignation());
					hashMap.put("city", userProfileModel.getCity());
					hashMap.put("state", userProfileModel.getState());
					hashMap.put("country", userProfileModel.getCountry());

					LocalDate date = LocalDate.parse(userModel.getCreatedtimestamp().toLocalDate().toString(),
							inputFormatter);
					hashMap.put("date", "" + date.format(outputFormatter));
				}

				String body = dynamicTemplate(hashMap, template);

				String name = userModel.getName() != null ? userModel.getName() : userModel.getUsername();

				outputPath = "opt/tanfund/temp/" + name + ".pdf";
				File outputFile = new File(outputPath);
				outputFile.getParentFile().mkdirs();
				try (FileOutputStream outputStream = new FileOutputStream(new File(outputPath))) {
					HtmlConverter.convertToPdf(body, outputStream);
					System.out.println("PDF generated successfully and saved to " + outputPath);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public String dynamicTemplate(HashMap<String, String> map, String template) {
		try {
			while (template.contains("<?")) {
				int startIndex = template.indexOf("<?") + 2;
				int endIndex = template.indexOf("?>", startIndex);
				if (endIndex == -1) {
					logger.error("Template syntax error: missing closing '?>'");
					break;
				}
				String key = template.substring(startIndex, endIndex);
				String value = map.getOrDefault(key, "");
				template = template.replace("<?" + key + "?>", value);
			}
		} catch (Exception ex) {
			logger.error("TemplateProcessor : dynamicTemplate : " + ex.getMessage(), ex);
		}
		return template;
	}

	public ResponseEntity<DashboardGraphDTO> dashboardForBdd(DashboardGraphDTO dashboardGraphDTO) {

		DashboardGraphDTO dashboardGraphResponse = new DashboardGraphDTO();
		List<BarChartGraphDTO> barChartGraphDTOList = new ArrayList<>();

		dashboardGraphResponse.setCategories(Arrays.asList("1", "2", "4", "6", "8", "10", "12", "14", ">14"));
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (userModel.getRoleid() == 10) {
			// BDD
			if ((dashboardGraphDTO.getFromDate() != null && !dashboardGraphDTO.getFromDate().isEmpty())
					&& (dashboardGraphDTO.getToDate() != null && !dashboardGraphDTO.getToDate().isEmpty())) {

				String fromDate = dashboardGraphDTO.getFromDate() + " 00:00:00";
				String toDate = dashboardGraphDTO.getToDate() + " 23:59:59";

				// BDDFirstConnect
				List<Object[]> objectList = startupStatusHistoryRepository.getBddDaywiseCountUsingDateFilter(true, 5, 6,
						fromDate, toDate);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setFirstConnectTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("First Connect");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}

				// BDDDeepDive
				objectList = startupStatusHistoryRepository.getBddDaywiseCountUsingDateFilter(true, 8, 10, fromDate,
						toDate);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setDeepDiveTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("Deep Dive");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}
				dashboardGraphResponse.setSeries(barChartGraphDTOList);

			} else {
				// BDD First Connect
				List<Object[]> objectList = startupStatusHistoryRepository.getBddDaywiseCount(true, 5, 6);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setFirstConnectTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("First Connect");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}

				objectList = startupStatusHistoryRepository.getBddDaywiseCount(true, 8, 10);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setDeepDiveTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("Deep Dive");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}
				dashboardGraphResponse.setSeries(barChartGraphDTOList);
			}
		} else if (userModel.getRoleid() == 14) {
			// LDD
			if ((dashboardGraphDTO.getFromDate() != null && !dashboardGraphDTO.getFromDate().isEmpty())
					&& (dashboardGraphDTO.getToDate() != null && !dashboardGraphDTO.getToDate().isEmpty())) {

				String fromDate = dashboardGraphDTO.getFromDate() + " 00:00:00";
				String toDate = dashboardGraphDTO.getToDate() + " 23:59:59";

				List<Object[]> objectList = startupStatusHistoryRepository
						.getDdDaywiseCountUsingDateFilter("LDD-REPORT", true, 17, fromDate, toDate);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("LDD");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}
				dashboardGraphResponse.setSeries(barChartGraphDTOList);

			} else {
				List<Object[]> objectList = startupStatusHistoryRepository.getDdDaywiseCount("LDD-REPORT", true, 17);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("LDD");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}
				dashboardGraphResponse.setSeries(barChartGraphDTOList);
			}
		} else if (userModel.getRoleid() == 15) {
			// FDD
			if ((dashboardGraphDTO.getFromDate() != null && !dashboardGraphDTO.getFromDate().isEmpty())
					&& (dashboardGraphDTO.getToDate() != null && !dashboardGraphDTO.getToDate().isEmpty())) {

				String fromDate = dashboardGraphDTO.getFromDate() + " 00:00:00";
				String toDate = dashboardGraphDTO.getToDate() + " 23:59:59";

				List<Object[]> objectList = startupStatusHistoryRepository
						.getDdDaywiseCountUsingDateFilter("FDD-REPORT", true, 17, fromDate, toDate);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("FDD");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}
				dashboardGraphResponse.setSeries(barChartGraphDTOList);

			} else {
				List<Object[]> objectList = startupStatusHistoryRepository.getDdDaywiseCount("FDD-REPORT", true, 17);
				if (objectList != null && objectList.size() > 0) {
					for (Object[] object : objectList) {
						BarChartGraphDTO barChartGraphDTO = new BarChartGraphDTO();

						List<Long> count = Arrays.asList(Long.valueOf(object[0].toString()),
								Long.valueOf(object[1].toString()), Long.valueOf(object[2].toString()),
								Long.valueOf(object[3].toString()), Long.valueOf(object[4].toString()),
								Long.valueOf(object[5].toString()), Long.valueOf(object[6].toString()),
								Long.valueOf(object[7].toString()), Long.valueOf(object[8].toString()));

						dashboardGraphResponse.setTotalStartups(Long.valueOf(object[0].toString())
								+ Long.valueOf(object[1].toString()) + Long.valueOf(object[2].toString())
								+ Long.valueOf(object[3].toString()) + Long.valueOf(object[4].toString())
								+ Long.valueOf(object[5].toString()) + Long.valueOf(object[6].toString())
								+ Long.valueOf(object[7].toString()) + Long.valueOf(object[8].toString()));

						barChartGraphDTO.setName("FDD");
						barChartGraphDTO.setData(count);
						barChartGraphDTOList.add(barChartGraphDTO);
					}
				}
				dashboardGraphResponse.setSeries(barChartGraphDTOList);
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		dashboardGraphResponse.setResponse(response);

		return new ResponseEntity<DashboardGraphDTO>(dashboardGraphResponse, HttpStatus.OK);
	}

	public ResponseEntity<List<String>> emailList(UserDTO userDTO) {

		List<String> emailList = new ArrayList<>();

		List<UserModel> userModelList = userRepository.findByActiveAndEmailContainingIgnoreCase(true,
				userDTO.getEmail());

		if (userModelList != null && userModelList.size() > 0) {
			for (UserModel userModel : userModelList) {
				emailList.add(userModel.getEmail());
			}
		}
		return new ResponseEntity<List<String>>(emailList, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> startupAdminListV2(UserPageDTO userPageDTO) {

		ResponseDTO responseDTO = new ResponseDTO();
		Pageable paging = null;
		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(),
					Sort.by("name").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("name").ascending());
		}
		if (userPageDTO.getActive() == 0) {
			Page<UserModel> userModelPage = null;
			Specification<UserModel> searchStringSpec = null;

			if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {
				searchStringSpec = (root, query, criteriaBuilder) -> {
					return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
							"%" + userPageDTO.getSearchString().toLowerCase() + "%");
				};
			}
			Specification<UserModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
					.equal(root.get("active"), false);

			Specification<UserModel> combinedSpec = Specification.where(activeSpec).and(searchStringSpec);
			userModelPage = userRepository.findAll(combinedSpec, paging);

			if (userModelPage != null && userModelPage.getContent() != null && userModelPage.getContent().size() > 0) {
				List<UserDTO> userDTOList = userModelPage.getContent().stream()
						.map(userModel -> constructStartupResponseModelMin(userModel)).collect(Collectors.toList());

				userPageDTO.setTotalPages(userModelPage.getTotalPages());
				userPageDTO.setCount(userModelPage.getTotalElements());
				userPageDTO.setResponseModelList(userDTOList);
			}
		} else {

			Page<StartupApplicationModel> startupApplicationPageList = null;
			Sort sort = null;
			if (userPageDTO.getSort() != null && !userPageDTO.getSort().isEmpty()) {
				sort = userPageDTO.getSortDirection().equalsIgnoreCase("desc")
						? Sort.by(userPageDTO.getSort()).descending()
						: Sort.by(userPageDTO.getSort()).ascending();
			} else {
				sort = Sort.by("annualrevenue").ascending();
			}
			if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
				paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize(), sort);
			} else {
				paging = PageRequest.of(0, 10, sort);
			}

			Specification<StartupApplicationModel> combinedSpec = null;
			Specification<StartupApplicationModel> searchStringSpec = null;
			Specification<StartupApplicationModel> sectorSpec = null;
			Specification<StartupApplicationModel> stageSpec = null;
			Specification<StartupApplicationModel> revenueSpec = null;
			Specification<StartupApplicationModel> citySpec = null;
			Specification<StartupApplicationModel> favSpec = null;

			Specification<StartupApplicationModel> activeSpec = (root, query, criteriaBuilder) -> {
				Subquery<String> subquery = query.subquery(String.class);
				Root<UserModel> sub = subquery.from(UserModel.class);
				subquery.select(sub.get("id")).where(criteriaBuilder.equal(sub.get("active"), true));
				return criteriaBuilder.in(root.get("userid")).value(subquery);
			};

			Specification<StartupApplicationModel> applicationStatusSpec = (root, query,
					criteriaBuilder) -> criteriaBuilder.equal(root.get("accepttermsandconditions"),
							userPageDTO.isApplicationStatus());

			if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {
				searchStringSpec = (root, query, criteriaBuilder) -> {

					Subquery<String> subquery = query.subquery(String.class);
					Root<UserModel> sub = subquery.from(UserModel.class);
					subquery.select(sub.get("id"))
							.where(criteriaBuilder.and(
									criteriaBuilder.like(criteriaBuilder.lower(sub.get("name")),
											"%" + userPageDTO.getSearchString().toLowerCase() + "%"),
									criteriaBuilder.equal(sub.get("active"), true)));
					return criteriaBuilder.in(root.get("userid")).value(subquery);
				};
			}

			if (userPageDTO.isFav()) {
				favSpec = (root, query, criteriaBuilder) -> {
					Subquery<String> subquery = query.subquery(String.class);
					Root<UserFavModel> sub = subquery.from(UserFavModel.class);
					subquery.select(sub.get("userid"))
							.where(criteriaBuilder.and(criteriaBuilder.equal(sub.get("type"), "TANFUND"),
									criteriaBuilder.equal(sub.get("active"), true),
									criteriaBuilder.equal(sub.get("fav"), true)));
					return criteriaBuilder.in(root.get("userid")).value(subquery);
				};
			}

			if (userPageDTO.getSectors() != null && userPageDTO.getSectors().size() > 0) {
				sectorSpec = (root, query, criteriaBuilder) -> criteriaBuilder.in(root.get("sector"))
						.value(userPageDTO.getSectors());
			}

			if (userPageDTO.getStartupStage() != null && !userPageDTO.getStartupStage().isEmpty()) {
				stageSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("startupstage"),
						userPageDTO.getStartupStage());
			}

			if (userPageDTO.getRevenuStage() != null && !userPageDTO.getRevenuStage().isEmpty()) {
				revenueSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("revenustage"),
						userPageDTO.getRevenuStage());
			}

			if (userPageDTO.getCity() != null && !userPageDTO.getCity().isEmpty()) {
				citySpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("city"),
						userPageDTO.getCity());
			}

			combinedSpec = Specification.where(activeSpec).and(applicationStatusSpec).and(searchStringSpec).and(favSpec)
					.and(sectorSpec).and(stageSpec).and(revenueSpec).and(citySpec);

			startupApplicationPageList = startupApplicationRepository.findAll(combinedSpec, paging);

			if (startupApplicationPageList != null && startupApplicationPageList.getContent() != null
					&& startupApplicationPageList.getContent().size() > 0) {
				List<UserDTO> userDTOList = startupApplicationPageList.getContent().stream()
						.map(startupAppModel -> constructStartupResponseModelV2(startupAppModel))
						.collect(Collectors.toList());

				if (userPageDTO.getDownload() != null && userPageDTO.getDownload().equalsIgnoreCase("Yes")
						&& userPageDTO.getEmail() != null && userPageDTO.getEmail().size() > 0) {
					exportStartupsImpl.exportStartupsEmailV2(userDTOList, userPageDTO.getEmail());
				} else {
					userPageDTO.setTotalPages(startupApplicationPageList.getTotalPages());
					userPageDTO.setCount(startupApplicationPageList.getTotalElements());
					userPageDTO.setResponseModelList(userDTOList);
				}

			}
		}
		responseDTO.setResponseStatus("Success");
		userPageDTO.setResponse(responseDTO);
		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> userFavMark(long id, String type) {
		UserFavModel userFavModel = userFavRepository.findByUseridAndActiveAndTypeContains(id, true, type);
		if (userFavModel != null) {
			userFavModel.setFav(true);
			userFavModel.setModifiedby(jwtTokenUtil.getUserName());
			userFavModel.setModifiedtimestamp(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata")));
		} else {
			userFavModel = UserFavModel.builder().active(true).fav(true).userid(id).type(type)
					.createdby(jwtTokenUtil.getUserName())
					.createdtimestamp(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata"))).build();
		}
		userFavRepository.save(userFavModel);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> userFavUnMark(long id, String type) {
		UserFavModel userFavModel = userFavRepository.findByUseridAndActiveAndTypeContains(id, true, type);
		if (userFavModel != null) {
			userFavModel.setFav(false);
			userFavModel.setModifiedby(jwtTokenUtil.getUserName());
			userFavModel.setModifiedtimestamp(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata")));
		} else {
			userFavModel = UserFavModel.builder().active(true).fav(false).userid(id).type(type)
					.createdby(jwtTokenUtil.getUserName())
					.createdtimestamp(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata"))).build();
		}
		userFavRepository.save(userFavModel);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> userCommentSave(long id, String type, String Comments) {
		UserFavModel userFavModel = userFavRepository.findByUseridAndActiveAndTypeContains(id, true, type);
		if (userFavModel != null) {
			userFavModel.setComments(Comments.replace("\"", ""));
			userFavModel.setModifiedby(jwtTokenUtil.getUserName());
			userFavModel.setModifiedtimestamp(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata")));
		} else {
			userFavModel = UserFavModel.builder().active(true).fav(false).userid(id).type(type).comments(Comments)
					.createdby(jwtTokenUtil.getUserName())
					.createdtimestamp(LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata"))).build();
		}
		userFavRepository.save(userFavModel);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupsListDTO> startupList(StartupsListDTO startupsListDTO) {

		List<StartupDetailsListDTO> startupDetailsListDTOList = new ArrayList<>();
		Page<UserModel> userModelPageList = null;
		Pageable paging = null;

		if (startupsListDTO.getStatus() == 0) {
			if (startupsListDTO.getPageNumber() > 0 && startupsListDTO.getListSize() > 0) {
				paging = PageRequest.of(startupsListDTO.getPageNumber() - 1, startupsListDTO.getListSize(),
						Sort.by("createdtimestamp").descending());
			} else {
				paging = PageRequest.of(0, 10, Sort.by("createdtimestamp").descending());
			}
		} else if (startupsListDTO.getStatus() == 1) {
			if (startupsListDTO.getPageNumber() > 0 && startupsListDTO.getListSize() > 0) {

				paging = PageRequest.of(startupsListDTO.getPageNumber() - 1, startupsListDTO.getListSize());
			} else {
				paging = PageRequest.of(0, 10);
			}
		}

		Specification<UserModel> combinedSpec = null;
		Specification<UserModel> searchStringSpec = null;
		Specification<UserModel> sectorSpec = null;
		Specification<UserModel> citySpec = null;
		Specification<UserModel> acceptTermsSpec = null;

		Specification<UserModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		acceptTermsSpec = (root, query, criteriaBuilder) -> {
			Subquery<String> subquery = query.subquery(String.class);
			Root<StartupApplicationModel> subUser = subquery.from(StartupApplicationModel.class);
			subquery.select(subUser.get("userid"))
					.where(criteriaBuilder.and(criteriaBuilder.equal(subUser.get("accepttermsandconditions"), true),
							criteriaBuilder.equal(subUser.get("active"), true)));
			return criteriaBuilder.in(root.get("id")).value(subquery);
		};

		String city = startupsListDTO.getCity();
		if (city != null && !city.isEmpty() && !city.equalsIgnoreCase("ALL")) {
			citySpec = (root, query, criteriaBuilder) -> {
				Subquery<String> subquery = query.subquery(String.class);
				Root<StartupApplicationModel> subUser = subquery.from(StartupApplicationModel.class);
				subquery.select(subUser.get("userid"))
						.where(criteriaBuilder.and(criteriaBuilder.equal(subUser.get("city"), city),
								criteriaBuilder.equal(subUser.get("active"), true)));
				return criteriaBuilder.in(root.get("id")).value(subquery);
			};
		}

		String sector = startupsListDTO.getSector();
		if (sector != null && !sector.isEmpty() && !sector.equalsIgnoreCase("ALL")) {
			sectorSpec = (root, query, criteriaBuilder) -> {
				Subquery<String> subquery = query.subquery(String.class);
				Root<StartupApplicationModel> subUser = subquery.from(StartupApplicationModel.class);
				subquery.select(subUser.get("userid"))
						.where(criteriaBuilder.and(criteriaBuilder.equal(subUser.get("sector"), sector),
								criteriaBuilder.equal(subUser.get("active"), true)));
				return criteriaBuilder.in(root.get("id")).value(subquery);
			};
		}

		if (startupsListDTO.getSearchString() != null && !startupsListDTO.getSearchString().isEmpty()) {
			searchStringSpec = (root, query, criteriaBuilder) -> {
				return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
						"%" + startupsListDTO.getSearchString().toLowerCase() + "%");
			};
		}

		combinedSpec = Specification.where(activeSpec).and(citySpec).and(sectorSpec).and(searchStringSpec)
				.and(acceptTermsSpec);

		userModelPageList = userRepository.findAll(combinedSpec, paging);
		if (userModelPageList != null && userModelPageList.getContent() != null
				&& userModelPageList.getContent().size() > 0) {
			List<UserModel> userModelList = userModelPageList.getContent();
			if (userModelList != null && userModelList.size() > 0) {

				List<UserModel> userModelDetails = userRepository.findAll(combinedSpec);
				List<Long> userIdList = new ArrayList<>();
				if (userModelDetails != null && userModelDetails.size() > 0) {
					for (UserModel userModel : userModelList) {
						userIdList.add(userModel.getId());
					}

					if (userIdList != null && userIdList.size() > 0) {
						userModelPageList = userRepository.getUserDetailsUsingMilestone(true, 0,
								startupsListDTO.getType(), userIdList, paging);
						if (userModelPageList != null && userModelPageList.getNumberOfElements() > 0) {
							startupsListDTO.setNotification(true);
						} else {
							startupsListDTO.setNotification(false);
						}
					}
				}

				if (startupsListDTO.getStatus() == 0) {
					startupDetailsListDTOList = userModelList.stream().map(userModel -> constructStartupList(userModel))
							.collect(Collectors.toList());

				} else if (startupsListDTO.getStatus() == 1
						&& (startupsListDTO.getType() != null && !startupsListDTO.getType().isEmpty())) {

					userModelList = userModelPageList.getContent();
					if (userModelList != null && userModelList.size() > 0) {
						startupDetailsListDTOList = userModelList.stream()
								.map(userModel -> constructStartupList(userModel)).collect(Collectors.toList());
					}
				}

				startupsListDTO.setCount(userModelPageList.getTotalElements());
				startupsListDTO.setTotalPages(userModelPageList.getTotalPages());
				startupsListDTO.setStartups(startupDetailsListDTOList);
			} else {
				startupsListDTO.setCount(0);
				startupsListDTO.setTotalPages(startupsListDTO.getTotalPages());
				startupsListDTO.setStartups(startupDetailsListDTOList);
			}
		} else {
			startupsListDTO.setCount(0);
			startupsListDTO.setTotalPages(startupsListDTO.getTotalPages());
			startupsListDTO.setStartups(startupDetailsListDTOList);
		}
		startupsListDTO.setStartups(startupDetailsListDTOList);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupsListDTO.setResponse(response);

		return new ResponseEntity<StartupsListDTO>(startupsListDTO, HttpStatus.OK);
	}

	private StartupDetailsListDTO constructStartupList(UserModel userModel) {

		StartupDetailsListDTO startupDetailsListDTO = new StartupDetailsListDTO();

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel != null) {
			startupDetailsListDTO = StartupDetailsListDTO.builder().startupId(userModel.getId())
					.name(userModel.getName()).city(startupApplicationModel.getCity()).emailId(userModel.getEmail())
					.phoneNumber(userModel.getPhone()).build();

			startupDetailsListDTO.setSectors(startupApplicationModel.getSector());
		}
		return startupDetailsListDTO;
	}

	public ResponseEntity<StartupsListDTO> startupDropdown() {

		StartupsListDTO startupsListDTO = new StartupsListDTO();
		List<StartupDetailsListDTO> startupDetailsList = new ArrayList<>();

		Pageable paging = PageRequest.of(0, 15, Sort.by("startupname").ascending());
		Page<UserModel> userModelPage = userRepository.findByActive(true, paging);

		if (userModelPage != null && userModelPage.getContent() != null && userModelPage.getContent().size() > 0) {
			for (UserModel userModel : userModelPage) {
				StartupDetailsListDTO startupDetailsListDTO = StartupDetailsListDTO.builder()
						.startupId(userModel.getId()).name(userModel.getName()).build();

				startupDetailsList.add(startupDetailsListDTO);
			}
			startupsListDTO.setStartups(startupDetailsList);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupsListDTO.setResponse(response);

		return new ResponseEntity<StartupsListDTO>(startupsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> startupVerify() {
		ResponseDTO response = new ResponseDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (userModel != null) {
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUserid(userModel.getId());
			if (startupApplicationModel != null && (startupApplicationModel.isAccepttermsandconditions() == true
					|| startupApplicationModel.isAcceptscstterms() == true)) {

				response.setEnable(true);
				response.setResponseStatus("Success");
			} else {
				response.setEnable(false);
				response.setResponseStatus("Application Inprogress");
			}
		} else {
			response.setEnable(false);
			response.setResponseStatus("Failed");
		}

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<EmailLogDTO> errorGet() {
		ZonedDateTime oneMonthAgo = ZonedDateTime.now().minusMonths(1);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm").withZone(ZoneId.of("UTC"));
		String formatted_Date = null;
		EmailLogDTO emailLogDtoObj = new EmailLogDTO();

		EmailLogModel latestFailedEmail = emailLogRepository.findFirstByStatusAndSenttimeAfterOrderBySenttimeDesc(false,
				oneMonthAgo);
		EmailLogModel latestSuccessEmail = emailLogRepository.findFirstByStatusOrderBySenttimeDesc(true);

		if (latestFailedEmail != null) {
			emailLogDtoObj.setError_Message(latestFailedEmail.getMessage());
			formatted_Date = latestFailedEmail.getSenttime().format(formatter);
			emailLogDtoObj.setLatest_EmailFailed_Time(formatted_Date);
		} else {
			emailLogDtoObj.setNotFoundMessage("No recent error email log found");
		}
		if (latestSuccessEmail != null) {
			formatted_Date = latestSuccessEmail.getSenttime().format(formatter);
			emailLogDtoObj.setLatest_EmailSuccess_Time(formatted_Date);
		}

		return ResponseEntity.ok(emailLogDtoObj);
	}

	public ResponseEntity<ErrorLogListDTO> getSearchMessege(ErrorLogListDTO errorLogListDTO) {
		ZonedDateTime oneMonthAgo = ZonedDateTime.now().minusMonths(1);

		Page<ErrorLogModel> page = null;
		Pageable pageable = PageRequest.of(errorLogListDTO.getPage(), errorLogListDTO.getSize());

		List<ErrorLogModel> errorLogModelList = new ArrayList<>();
		List<ErrorLogDTO> errorLogDTOList = new ArrayList<>();

		page = errorLogRepository.findByOccurredtimeAfterAndMessageContainingIgnoreCaseOrderByOccurredtimeDesc(
				oneMonthAgo, errorLogListDTO.getMessage(), pageable);
		errorLogModelList = page.getContent();

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm")
				.withZone(ZoneId.of("Asia/Kolkata"));
		String formatted_Date = null;

		if (errorLogModelList != null && errorLogModelList.size() > 0) {
			for (ErrorLogModel errorLogModel1 : errorLogModelList) {
				formatted_Date = errorLogModel1.getOccurredtime().format(formatter);
				ErrorLogDTO errorLogDtoObj = ErrorLogDTO.builder().id(errorLogModel1.getId())
						.addressed(errorLogModel1.isAddressed()).code(errorLogModel1.getCode())
						.message(errorLogModel1.getMessage()).occurredTime(formatted_Date).build();

				errorLogDTOList.add(errorLogDtoObj);

			}
		}
		ErrorLogListDTO errorLogDtoListObj = ErrorLogListDTO.builder().page(errorLogListDTO.getPage())
				.size(errorLogListDTO.getSize()).message(errorLogListDTO.getMessage()).errorLogs(errorLogDTOList)
				.build();
		return ResponseEntity.ok(errorLogDtoListObj);
	}

	@Override
	public ResponseEntity<TanseedCurrentDTO> tanseedStartupsListV3(TanseedCurrentDTO tanseedCurrentDTO,
			HttpServletResponse response) {
		// TODO Auto-generated method stub
		return null;
	}

}