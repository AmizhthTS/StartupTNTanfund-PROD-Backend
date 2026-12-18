package com.startuptn.tanfund.authentication;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.ErrorLogModel;
import com.startuptn.tanfund.entitymodel.UserActivityModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.ErrorLogRepository;
import com.startuptn.tanfund.repository.UserActivityRepository;
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private UserRepository usersRepository;

	@Autowired
	private UserActivityRepository userActivityRepository;

	@Autowired
	private ErrorLogRepository errorLogRepository;

	@Autowired
	private JwtUserDetailsService jwtUserDetailsService;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private AWSUtil awsUtil;

	public ResponseEntity<AuthenticationDTO> login(AuthenticationDTO authenticationDTO, String remoteAddr) {
		UserModel userModel = null;
		if (authenticationDTO.getUserName() == null) {
			throw new TanfundException(ErrorEnum.INVALID_CREDINTIALS);
		} else {
			if (authenticationDTO.getUserName().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_CREDINTIALS);
			}
		}

		if (authenticationDTO.getPassword() == null) {
			throw new TanfundException(ErrorEnum.INVALID_CREDINTIALS);
		} else {
			if (authenticationDTO.getPassword().isEmpty()) {
				throw new TanfundException(ErrorEnum.INVALID_CREDINTIALS);
			}
		}

		userModel = usersRepository.findByUsernameAndActive(authenticationDTO.getUserName(), true);
		if (userModel == null) {
			userModel = usersRepository.findByEmailIgnoreCaseAndActive(authenticationDTO.getUserName(), true);
		}
		if (userModel == null) {
			userModel = usersRepository.findByUsernameAndActive(authenticationDTO.getUserName(), false);
			if (userModel == null) {
				userModel = usersRepository.findByEmailIgnoreCaseAndActive(authenticationDTO.getUserName(), false);
			}
			if (userModel != null) {
				throw new TanfundException(ErrorEnum.INACTIVE_USER, "For Email: " + userModel.getEmail());
			} else {
				throw new TanfundException(ErrorEnum.INVALID_CREDINTIALS,
						"For UserName : " + authenticationDTO.getUserName());
			}
		}

		int failedloginattempt = userModel.getFailedloginattempt();
		if (failedloginattempt >= 10) {
			authenticationDTO = new AuthenticationDTO();
			userModel.setEnabled(false);
			usersRepository.save(userModel);
			throw new TanfundException(ErrorEnum.LOCKED_ACCOUNT, "For Email: " + userModel.getEmail());
		}

		AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
		try {
			authenticate(userModel.getUsername(), aesUtil.decrypt(authenticationDTO.getPassword()));
		} catch (Exception e) {
			userModel.setFailedloginattempt(failedloginattempt + 1);
			usersRepository.save(userModel);
			authenticationDTO.setAttemptsLeft(9 - failedloginattempt);
			throw new TanfundException(ErrorEnum.INVALID_CREDINTIALS, "For Email: " + userModel.getEmail());
		}

		final UserDetails userDetails = jwtUserDetailsService.loadUserByUsername(userModel.getUsername());

		UserDefinedUser userDefinedUser = (UserDefinedUser) userDetails;

		final String token = jwtTokenUtil.generateToken(userDetails);

		ArrayList<String> authorities = (ArrayList<String>) userDetails.getAuthorities().stream()
				.map(s -> s.getAuthority()).collect(Collectors.toList());

		authenticationDTO.setToken(token);
		authenticationDTO.setPrivileges(authorities);
		authenticationDTO.setRole(userDefinedUser.getRole());
		authenticationDTO.setForceChangePassword(userModel.isForcechangepassword());
		authenticationDTO.setName(userModel.getName());
		if (failedloginattempt > 0) {
			userModel.setFailedloginattempt(0);
			userModel.setLastlogintime(ZonedDateTime.now());
		} else {
			userModel.setLastlogintime(ZonedDateTime.now());
		}
		usersRepository.save(userModel);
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

			UserProfileModel userProfileModel = userProfileRepository
					.findByUseridAndOrganizationtypeContainingIgnoreCase(userModel.getId(), "StartupTN TANSEED");
			if (userProfileModel != null) {
				authenticationDTO.setTanseedInvestor(true);
			}
		}
		try {
			UserActivityModel userActivityModel = UserActivityModel.builder().userid(userModel.getId())
					.status("LOGGEDIN").logintime(LocalDateTime.now()).ip(remoteAddr).build();
			userActivityRepository.save(userActivityModel);
		} catch (Exception e) {
			String errorMessage = "General Exception  :: For Login :: " + e.getMessage();
			logger.error(errorMessage);

			try {
				ErrorLogModel errorLogModel = ErrorLogModel.builder().addressed(false).code("1000")
						.message(errorMessage).occurredtime(ZonedDateTime.now()).build();
				errorLogRepository.save(errorLogModel);

				emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorMessage);
			} catch (Exception e1) {
				logger.error("General Exception  :: For Login :: ErrorLogModel " + e1.getMessage());
			}
		}

		if (userModel.getCreatedby().equalsIgnoreCase("Manual_Tanseed_Comp")) {
			authenticationDTO.setRedirects("TanseedCompleted");
		} else {
			authenticationDTO.setRedirects("Application");
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseMessage("Authentication Success");
		authenticationDTO.setResponse(response);
		logger.info("Authentication Success for user :: " + authenticationDTO.getUserName());
		return new ResponseEntity<AuthenticationDTO>(authenticationDTO, HttpStatus.OK);
	}

	private void authenticate(String username, String password) throws Exception {
		Objects.requireNonNull(username);
		Objects.requireNonNull(password);
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
		} catch (DisabledException e) {
			logger.error("DisabledException");
			throw new Exception("User Disabled", e);
		} catch (BadCredentialsException e) {
			logger.error("BadCredentialsException");
			throw new Exception("Incorrect Username or Password", e);
		} catch (Exception e) {
			logger.error("Exception :: " + e.getMessage());
			throw new Exception("Invalid Username or Password", e);
		}
	}

	public Boolean logout(long userid) {

		UserActivityModel userActivityModel = userActivityRepository.getByUserIdAndStatusOrderByIdDesc("LOGGEDIN",
				userid);
		String errorMessage = "";
		try {
			if (userActivityModel != null) {
				userActivityModel.setStatus("LOGGEDOUT");
				userActivityModel.setLogouttime(LocalDateTime.now());
				userActivityRepository.save(userActivityModel);
			}
		} catch (Exception e) {
			errorMessage = "General Exception  :: For logout :: " + e.getMessage();
			logger.error(errorMessage);

			try {
				ErrorLogModel errorLogModel = ErrorLogModel.builder().addressed(false).code("1000")
						.message(errorMessage).occurredtime(ZonedDateTime.now()).build();
				errorLogRepository.save(errorLogModel);

				emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorMessage);
			} catch (Exception e1) {
				logger.error("General Exception  :: For logout :: ErrorLogModel " + e1.getMessage());
			}
		}
		return true;
	}
}