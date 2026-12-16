package com.startuptn.tanfund.service.implementation;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.CloseTanseedVersionDTO;
import com.startuptn.tanfund.dto.FundReceivedStartupsDTO;
import com.startuptn.tanfund.dto.PanelRoundStartDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.TanseedVersionActionsDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.dto.UserPageDTO;
import com.startuptn.tanfund.dto.startup.StartupApplicationDTO;
import com.startuptn.tanfund.dto.startup.StartupCustomerTestimonialDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.dto.startup.StartupFundDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundHistoryDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingProgramsDTO;
import com.startuptn.tanfund.dto.startup.StartupProductsDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportOrganisationDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionsDTO;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupAdvisoriesTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupApplicationTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupCustomerTestimonialDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupFoundersTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupFundDetailsTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupFundHistoryTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupFundingProgramsTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupOrganizationalSupportTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupProductsTanseedDynamicModel;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupTractionsTanseedDynamicModel;
import com.startuptn.tanfund.entitymodel.ExcelActivityModel;
import com.startuptn.tanfund.entitymodel.FundingProgramVersionConfigModel;
import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialModel;
import com.startuptn.tanfund.entitymodel.StartupFundRecievedModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.entitymodel.VersionAndTablesMappingModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupAdvisoriesTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFoundersTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundDetailsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundHistoryTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundingProgramsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupOrganizationalSupportTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupProductsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupTractionsTanseedModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.ExcelActivityRepository;
import com.startuptn.tanfund.repository.FundingProgramVersionConfigRepository;
import com.startuptn.tanfund.repository.StartupCustomerTestimonialRepository;
import com.startuptn.tanfund.repository.StartupFundRecievedRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.VersionAndTableMappingRepository;
import com.startuptn.tanfund.repository.tanseed.StartupAdvisoriesTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupApplicationTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFoundersTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundDetailsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundHistoryTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundingProgramsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupOrganizationalSupportTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupProductsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupTractionsTanseedRepository;
import com.startuptn.tanfund.service.PartnerTanseedService;
import com.startuptn.tanfund.util.AWSUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletResponse;

@Service
@EnableAsync
public class PartnerTanseedServiceImpl implements PartnerTanseedService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

	@Autowired
	private ExcelActivityRepository excelActivityRepository;

	@Autowired
	private ExportStartupsImpl exportStartupsImpl;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private FundingProgramVersionConfigRepository fundingProgramVersionConfigRepository;

	@Autowired
	private VersionAndTableMappingRepository versionAndTableMappingRepository;

	@Autowired
	private DataSource dataSource;

	@Autowired
	private StartupFundRecievedRepository startupFundRecievedRepository;

	@Autowired
	private StartupFundHistoryTanseedRepository startupFundHistoryTanseedRepository;

	@Autowired
	private StartupFundingProgramsTanseedRepository startupFundingProgramsTanseedRepository;

	@Autowired
	private StartupFoundersTanseedRepository startupFounderstanseedRepository;

	@Autowired
	private StartupAdvisoriesTanseedRepository startupAdvisoriesTanseedRepository;

	@Autowired
	private StartupOrganizationalSupportTanseedRepository startupOrganizationalSupportTanseedRepository;

	@Autowired
	private StartupProductsTanseedRepository startupProductsTanseedRepository;

	@Autowired
	private StartupTractionsTanseedRepository startupTractionsTanseedRepository;

	@Autowired
	private StartupFundDetailsTanseedRepository startupFundDetailsTanseedRepository;

	@Autowired
	private StartupCustomerTestimonialRepository startupCustomerTestimonialRepository;

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private StartupPanelRoundQuestionsJuryRepository startupPanelRoundQuestionsJuryRepository;

	@Value("${OTPValidatityInSeconds}")
	private int OTPValidatityInSeconds;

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

				startupsList = startupApplicationTanseedRepository
						.getUserIdsByActiveAndAccepttermsandconditionsAndAccepttanseedterms(true, true,
								userPageDTO.getAcceptTanseedTerms());

				userModelPageList = userRepository.findByIdInAndActiveAndNameContainingIgnoreCase(startupsList, true,
						userPageDTO.getSearchString(), paging);
			} else {
				userModelPageList = userRepository.findByActiveAndNameContainingIgnoreCase(true,
						userPageDTO.getSearchString(), paging);
			}
		} else {
			if (userPageDTO.getAcceptTanseedTerms() == null) {
				startupsList = startupApplicationTanseedRepository
						.getUserIdsByActiveAndAccepttermsandconditionsAndAccepttanseedterms(true, true, true);
			} else {
				startupsList = startupApplicationTanseedRepository
						.getUserIdsByActiveAndAccepttermsandconditionsAndAccepttanseedterms(true, true,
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

	private UserDTO constructUserResponseModels(UserModel userModel) {

		UserProfileModel userProfileModel = userProfileRepository.findByUserid(userModel.getId());
		UserDTO userDTO = null;
		if (userProfileModel != null) {
			userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid()).name(userModel.getName())
					.email(userModel.getEmail()).phone(userModel.getPhone()).accountVerified(userModel.isEnabled())
					.active(userModel.isActive()).organizationBrief(userProfileModel.getOrganizationbrief())
					.organizationType(userProfileModel.getOrganizationtype())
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
		} else {
			userDTO = UserDTO.builder().id(userModel.getId()).roleId(userModel.getRoleid()).name(userModel.getName())
					.email(userModel.getEmail()).phone(userModel.getPhone()).accountVerified(userModel.isEnabled())
					.active(userModel.isActive()).build();
		}

		return userDTO;
	}

	public ResponseEntity<ResponseDTO> closeTanseedVersion(CloseTanseedVersionDTO closeTanseedVersionDTO) {
		ResponseDTO responseDTO = new ResponseDTO();
		String username = jwtTokenUtil.getUserName();

		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime currentTime = ZonedDateTime.now(z);
		List<String> tablenameList = new ArrayList<>(
				Arrays.asList("startupadvisoriestanseed", "startupapplicationtanseed", "startupfounderstanseed",
						"startupfunddetailstanseed", "startupfundhistorytanseed", "startupfundingprogramtanseed",
						"startuporganizationalsupporttanseed", "startupproductstanseed", "startuptractionstanseed",
						"workflowactivitytanseed", "startupfundutilization", "startuppartner", "panelroundjury",
						"panelroundquestionsjury", "panelroundquestions", "panelrounds", "partneradminjury",
						"partnerjury", "startupjury", "startuppanelround", "startuppanelroundjury",
						"startuppanelroundquestionsjury", "startuppanelroundquestions", "startupcustomertestimonial"));
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
		if (fundingProgramVersionConfigModel != null) {
			List<VersionAndTablesMappingModel> versionAndTablesMappingModels = versionAndTableMappingRepository
					.findByFundingprogramversionconfigidAndActive(fundingProgramVersionConfigModel.getId(), true);
			if (versionAndTablesMappingModels != null && !versionAndTablesMappingModels.isEmpty()
					&& fundingProgramVersionConfigModel.isVersionclosed()) {
				throw new TanfundException(ErrorEnum.VERSION_ALREADY_CLOSED);
			} else {
				versionAndTablesMappingModels = new ArrayList<>();
				for (String tablename : tablenameList) {
					createTables(tablename, fundingProgramVersionConfigModel.getTablesequence());
					VersionAndTablesMappingModel versionAndTablesMappingModel = VersionAndTablesMappingModel.builder()
							.id(0).active(true).createdby(username)
							.fundingprogramversionconfigid(fundingProgramVersionConfigModel.getId())
							.tablename(tablename + fundingProgramVersionConfigModel.getTablesequence()).type(tablename)
							.createdtimestamp(currentTime).build();
					versionAndTablesMappingModels.add(versionAndTablesMappingModel);
				}
				versionAndTableMappingRepository.saveAll(versionAndTablesMappingModels);
			}
			fundingProgramVersionConfigModel.setVersionclosed(true);
			fundingProgramVersionConfigModel.setModifiedby(username);
			fundingProgramVersionConfigModel.setModifiedtimestamp(currentTime);
			fundingProgramVersionConfigRepository.save(fundingProgramVersionConfigModel);
			responseDTO.setCurrentVersion(fundingProgramVersionConfigModel.getVersion());
		}
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Async
	public void createTables(String tablename, long version) {
		String createTableSQL = "CREATE TABLE " + tablename + version + " (LIKE " + tablename + " INCLUDING ALL)";
		String copyDataSQL = "INSERT INTO " + tablename + version + " SELECT * FROM " + tablename;

		try (Connection connection = dataSource.getConnection(); Statement stmt = connection.createStatement()) {

			connection.setAutoCommit(false);

			stmt.executeUpdate(createTableSQL);

			stmt.executeUpdate(copyDataSQL);

			connection.commit();
		} catch (SQLException ex) {
			logger.warn("Error during table creation or data copy: " + ex.getMessage());
		}
	}

	public ResponseEntity<ResponseDTO> openTanseedVersion(CloseTanseedVersionDTO closeTanseedVersionDTO) {
		ResponseDTO responseDTO = new ResponseDTO();

		if (closeTanseedVersionDTO.getUpComingVersion() == 0) {
			throw new TanfundException(ErrorEnum.INVALID_VERSION);
		}
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
		if (fundingProgramVersionConfigModel != null) {
			if (fundingProgramVersionConfigModel.getVersion()
					.equals(String.valueOf(closeTanseedVersionDTO.getUpComingVersion()))) {
				throw new TanfundException(ErrorEnum.INVALID_VERSION);
			}
			if (!fundingProgramVersionConfigModel.isVersionclosed()) {
				throw new TanfundException(ErrorEnum.EXISTING_VERSION_NOT_CLOSED);
			}
			constructDeactivateTables();
			List<String> tanseedtablenameList = new ArrayList<>(Arrays.asList("startupadvisoriestanseed",
					"startupapplicationtanseed", "startupfounderstanseed", "startupfunddetailstanseed",
					"startupfundhistorytanseed", "startupfundingprogramtanseed", "startuporganizationalsupporttanseed",
					"startupproductstanseed", "startuptractionstanseed", "workflowactivitytanseed"));

			for (String tablename : tanseedtablenameList) {
				truncateTable(tablename);
			}

			if (fundingProgramVersionConfigModel != null) {
				ZoneId z = ZoneId.of("Asia/Calcutta");

				ZonedDateTime registrationEndDate = ZonedDateTime.parse(closeTanseedVersionDTO.getRegistrationEndDate())
						.withZoneSameInstant(z).withHour(23).withMinute(59).withSecond(59)
						.with(ChronoField.MILLI_OF_SECOND, 999);
//				String expirationDateStr = "3024-09-17T20:40:32.979+02:00";
//				DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
//				ZonedDateTime expirationTimestamp = ZonedDateTime.parse(expirationDateStr, formatter);

				fundingProgramVersionConfigModel = FundingProgramVersionConfigModel.builder().id(0).active(true)
						.effectivetimestamp(ZonedDateTime.now()).createdby(jwtTokenUtil.getUserName())
						.tablesequence(fundingProgramVersionConfigModel.getTablesequence() + 1)
						.expirationtimestamp(registrationEndDate).createdtimestamp(ZonedDateTime.now())
						.priority(fundingProgramVersionConfigModel.getPriority() + 1)
						.version(String.valueOf(closeTanseedVersionDTO.getUpComingVersion()))
						.fundingprogramconfigid(fundingProgramVersionConfigModel.getFundingprogramconfigid()).build();
				fundingProgramVersionConfigRepository.save(fundingProgramVersionConfigModel);
			}

		}
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Async
	public void truncateTable(String tableName) {

		String truncateSQL = "TRUNCATE TABLE " + tableName + " RESTART IDENTITY"; // restart the sequence
		String resetSequenceSQL = "ALTER SEQUENCE " + tableName + "_id_seq" + " RESTART WITH 1"; // Reset sequence to 1

		try (Connection connection = dataSource.getConnection(); Statement stmt = connection.createStatement()) {

			stmt.executeUpdate(truncateSQL);
			stmt.executeUpdate(resetSequenceSQL);

		} catch (SQLException ex) {
			logger.warn("Error truncating table: " + ex.getMessage());
		}
	}

	@Async
	public void constructDeactivateTables() {

		startupApplicationTanseedRepository.deactivateStartupPanelRoundQuestions();
		startupApplicationTanseedRepository.deactivateStartupPanelJury();
		startupApplicationTanseedRepository.deactivateStartupJury();
		startupApplicationTanseedRepository.deactivateStartupPanelRound();
		startupApplicationTanseedRepository.deactivateStartupPanelRoundQuestionsJury();
		startupApplicationTanseedRepository.deactivatePanelRoundQuestionsJury();
		startupApplicationTanseedRepository.deactivatePanelRoundJury();
		startupApplicationTanseedRepository.deactivatePanelRoundQuestions();
		startupApplicationTanseedRepository.deactivatePanelRound();
		startupApplicationTanseedRepository.deactivatePartnerAdminJury();
		startupApplicationTanseedRepository.deactivatePartnerJury();
		startupApplicationTanseedRepository.deactivatestartuppartner();

	}

	public ResponseEntity<ResponseDTO> tanseedFundReceivedStartupSave(FundReceivedStartupsDTO fundReceivedStartupsDTO) {
		ResponseDTO responseDTO = new ResponseDTO();
		String username = jwtTokenUtil.getUserName();
		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime currentTime = ZonedDateTime.now(z);
		if (fundReceivedStartupsDTO.getConfigId() < 1) {
			throw new TanfundException(ErrorEnum.INVALID_VERSION);
		}
		long configId = fundReceivedStartupsDTO.getConfigId();
		if (fundReceivedStartupsDTO.getStartupIds() != null && !fundReceivedStartupsDTO.getStartupIds().isEmpty()) {
			List<StartupFundRecievedModel> startupFundRecievedModelList = new ArrayList<StartupFundRecievedModel>();
			for (Long startupId : fundReceivedStartupsDTO.getStartupIds()) {
				StartupFundRecievedModel startupFundRecievedModel = startupFundRecievedRepository
						.findByStartupidAndFundingprogramversionconfigidAndActive(startupId, configId, true);
				if (startupFundRecievedModel == null) {
					startupFundRecievedModel = StartupFundRecievedModel.builder().active(true).createdby(username)
							.createdtimestamp(currentTime).fundingprogramversionconfigid(configId).startupid(startupId)
							.build();
					startupFundRecievedModelList.add(startupFundRecievedModel);
				}
			}
			startupFundRecievedRepository.saveAll(startupFundRecievedModelList);
		}
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupGetDTO> adminStartupGet(FundReceivedStartupsDTO fundReceivedStartupsDTO) {

		StartupGetDTO startupGetDTO = new StartupGetDTO();

		UserModel startupUserModel = userRepository.findByIdAndActive(fundReceivedStartupsDTO.getStartupId(), true);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		if (startupUserModel != null) {
			startupGetDTO = StartupGetDTO.builder().startupName(startupUserModel.getName())
					.date(formatter.format(startupUserModel.getCreatedtimestamp()))
					.startupEmail(startupUserModel.getEmail()).startupPhone(startupUserModel.getPhone()).build();
		}
		if (fundReceivedStartupsDTO.getConfigId() > 0 && fundReceivedStartupsDTO.getStartupId() > 0) {
			List<VersionAndTablesMappingModel> versionAndTablesMappingModels = versionAndTableMappingRepository
					.findByFundingprogramversionconfigidAndActive(fundReceivedStartupsDTO.getConfigId(), true);
			StartupApplicationTanseedDynamicModel startupApplicationModel = new StartupApplicationTanseedDynamicModel();
			List<StartupAdvisoriesTanseedDynamicModel> startupAdvisoriesModelList = new ArrayList<StartupAdvisoriesTanseedDynamicModel>();
			List<StartupFoundersTanseedDynamicModel> startupFoundersModelList = new ArrayList<>();
			List<StartupFundDetailsTanseedDynamicModel> startupFundDetailsList = new ArrayList<>();
			@SuppressWarnings("unused")
			List<StartupFundHistoryTanseedDynamicModel> startupFundHistoryTanseedDynamicModelList = new ArrayList<>();
			List<StartupFundingProgramsTanseedDynamicModel> startupFundingProgramsList = new ArrayList<>();
			List<StartupOrganizationalSupportTanseedDynamicModel> startupOrganizationalSupportList = new ArrayList<>();
			List<StartupProductsTanseedDynamicModel> startupProductsModelList = new ArrayList<>();
			List<StartupTractionsTanseedDynamicModel> startupTractionsList = new ArrayList<>();
			List<StartupCustomerTestimonialDynamicModel> startupCustomerTestimonialList = new ArrayList<>();

			VersionAndTablesMappingModel versionAndTablesMappingApplication = versionAndTableMappingRepository
					.findByTypeEqualsAndFundingprogramversionconfigidAndActive("startupapplicationtanseed",
							fundReceivedStartupsDTO.getConfigId(), true);
			if (versionAndTablesMappingApplication != null
					&& versionAndTablesMappingApplication.getType().equals("startupapplicationtanseed")) {
				startupApplicationModel = contructstartupApplicationTanseedDynamicModel(
						versionAndTablesMappingApplication, fundReceivedStartupsDTO.getStartupId());
			}
			if (startupApplicationModel != null) {
				if (versionAndTablesMappingModels != null && versionAndTablesMappingModels.size() > 0) {
					for (VersionAndTablesMappingModel versionAndTablesMappingModel : versionAndTablesMappingModels) {

						if (versionAndTablesMappingModel.getType().equals("startupadvisoriestanseed")) {
							startupAdvisoriesModelList = contructstartupAdvisoriesTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startupfounderstanseed")) {
							startupFoundersModelList = contructstartupFoundersTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startupfunddetailstanseed")) {
							startupFundDetailsList = contructstartupFundDetailsTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startupfundhistorytanseed")) {
							startupFundHistoryTanseedDynamicModelList = contructstartupFundHistoryTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startupfundingprogramtanseed")) {
							startupFundingProgramsList = contructstartupFundingProgramsTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startuporganizationalsupporttanseed")) {
							startupOrganizationalSupportList = contructstartupOrganizationalSupportTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startupproductstanseed")) {
							startupProductsModelList = contructstartupProductsTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startuptractionstanseed")) {
							startupTractionsList = contructstartupTractionsTanseedDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
						if (versionAndTablesMappingModel.getType().equals("startupcustomertestimonial")) {
							startupCustomerTestimonialList = contructstartupcustomertestimonialDynamicModel(
									versionAndTablesMappingModel, startupApplicationModel.getId());
						}
					}
				}

				// setting dto
				StartupApplicationDTO startupApplicationDTO = StartupApplicationDTO.builder()
						.id(startupApplicationModel.getId())
						.incorporatedDate(startupApplicationModel.getIncorporateddate())
						.entityType(startupApplicationModel.getEntitytype())
						.startupStage(startupApplicationModel.getStartupstage())
						.sector(startupApplicationModel.getSector())
						.briefStartupDescription(startupApplicationModel.getBriefstartupdescription())
						.briefProblemStatement(startupApplicationModel.getBriefproblemstatement())
						.briefProposedSolution(startupApplicationModel.getBriefproposedsolution())
						.website(startupApplicationModel.getWebsite()).linkedIn(startupApplicationModel.getLinkedin())
						.city(startupApplicationModel.getCity()).state(startupApplicationModel.getState())
						.country(startupApplicationModel.getCountry())
						.tentativeValuation(startupApplicationModel.getTentativevaluation())
						.preferredInvestorType(startupApplicationModel.getPrefinvestortype() != null
								? Arrays.asList(startupApplicationModel.getPrefinvestortype().split("#"))
								: null)
						.investTicketSize(startupApplicationModel.getInvestticketsize())
						.investmentInstrumentType(startupApplicationModel.getInvestmentinstrumenttype() != null
								? Arrays.asList(startupApplicationModel.getInvestmentinstrumenttype().split("#"))
								: null)
						.revenueStage(startupApplicationModel.getRevenustage())
						.annualRevenue(startupApplicationModel.getAnnualrevenue())
						.monthlyBurnRate(startupApplicationModel.getMonthlyburnrate())
						.totalFundsRaised(startupApplicationModel.getTotalfundsraised())

						.currentlyIncubated(startupApplicationModel.getCurrentlyincubated())
						.incubationCenterName(startupApplicationModel.getIncubationcentername())
						.receivingSupport(startupApplicationModel.getReceivingsupport())

						.intellectualProps(startupApplicationModel.getIntellectualprops())
						.marketAnalysis(startupApplicationModel.getMarketanalysis())
						.technologyStack(startupApplicationModel.getTechnologystack() != null
								? Arrays.asList(startupApplicationModel.getTechnologystack().split("#"))
								: null)

						.businessModel(startupApplicationModel.getBusinessmodel())
						.revenueGenerationModel(startupApplicationModel.getRevenuegenerationmodel())
						.marketingStrategy(startupApplicationModel.getMarketingstrategy())
						.about(startupApplicationModel.getAbout())
						.noOfCustomers(startupApplicationModel.getNoofcustomers())
						.growthRate(startupApplicationModel.getGrowthrate())
						.majorAchievements(startupApplicationModel.getMajorachievements())
						.testimonial(startupApplicationModel.getTestimonial())

						.previousFundingRounds(startupApplicationModel.getPreviousfundingrounds())
						.elevatorPitch(startupApplicationModel.getElevatorpitch())
						.videoPitchLink(startupApplicationModel.getVideopitchlink())
						.startupCategory(startupApplicationModel.getStartupcategory())

						.dpiitRegistered(startupApplicationModel.getDpiitregistered())
						.dpiitRegNumber(startupApplicationModel.getDpiitregnumber())
						.annualRevenue(startupApplicationModel.getAnnualrevenue()).build();

				if (startupApplicationModel.getStartuplogoname() != null
						&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

					String fileName = startupApplicationModel.getStartuplogoname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setStartupLogoName(preSignedFileUrl);
						startupApplicationDTO.setStartupLogo("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupApplicationModel.getIncorpcertificatename() != null
						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getIncorpcertificatename();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setInCorpCertificateName(preSignedFileUrl);
						startupApplicationDTO.setInCorpCertificate("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

//				List<StartupFundHistoryDTO> startupFundHistoryDTOList = new ArrayList<StartupFundHistoryDTO>();
				List<StartupFundingProgramsDTO> startupFundingProgramsDTOList = new ArrayList<StartupFundingProgramsDTO>();
				if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
					for (StartupFundingProgramsTanseedDynamicModel startupFundingProgramsModel : startupFundingProgramsList) {

						StartupFundingProgramsDTO startupFundingPrograms = StartupFundingProgramsDTO.builder()
								.id(startupFundingProgramsModel.getId()).type(startupFundingProgramsModel.getType())
								.partner(startupFundingProgramsModel.getPartner())
								.Program(startupFundingProgramsModel.getProgram()).build();

						startupFundingProgramsDTOList.add(startupFundingPrograms);
					}
					startupApplicationDTO.setStartupFundingPrograms(startupFundingProgramsDTOList);
				}
				List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();

				if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
					for (StartupFoundersTanseedDynamicModel startupFoundersModel : startupFoundersModelList) {
						StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
								.id(startupFoundersModel.getId()).name(startupFoundersModel.getName())
								.linkedIn(startupFoundersModel.getLinkedin()).brief(startupFoundersModel.getBrief())
								.build();
						startupFoundersDTOList.add(startupFoundersDTO);
					}
					startupApplicationDTO.setStartupFounders(startupFoundersDTOList);
				}

				List<StartupFoundersDTO> startupFounderDTOList = new ArrayList<StartupFoundersDTO>();
				if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
					for (StartupAdvisoriesTanseedDynamicModel startupAdvisoriesModel : startupAdvisoriesModelList) {
						StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
								.id(startupAdvisoriesModel.getId()).name(startupAdvisoriesModel.getName())
								.linkedIn(startupAdvisoriesModel.getLinkedin()).build();

						startupFounderDTOList.add(startupFoundersDTO);
					}
					startupApplicationDTO.setStartupAdvisories(startupFounderDTOList);
				}
				List<StartupSupportOrganisationDTO> organizationalSupportDTOlist = new ArrayList<StartupSupportOrganisationDTO>();
				if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
					for (StartupOrganizationalSupportTanseedDynamicModel startupOrganizationalSupport : startupOrganizationalSupportList) {
						StartupSupportOrganisationDTO startupSupportOrganisationDTO = StartupSupportOrganisationDTO
								.builder().id(startupOrganizationalSupport.getId())
								.natureOfSupport(startupOrganizationalSupport.getNatureofsupport())
								.organisationName(startupOrganizationalSupport.getOrganisationname()).build();

						organizationalSupportDTOlist.add(startupSupportOrganisationDTO);
					}
					startupApplicationDTO.setOrganizationalSupport(organizationalSupportDTOlist);
				}
				List<StartupProductsDTO> startupProductsDTOList = new ArrayList<StartupProductsDTO>();

				if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
					for (StartupProductsTanseedDynamicModel startupProductsModel : startupProductsModelList) {

						StartupProductsDTO startupProductsDTO = StartupProductsDTO.builder()
								.id(startupProductsModel.getId()).name(startupProductsModel.getName())
								.link(startupProductsModel.getLink())
								.productRoadMap(startupProductsModel.getProductroadmap()).build();

						if (startupProductsModel.getProductimagename() != null
								&& !startupProductsModel.getProductimagename().isEmpty()) {

							String fileName = startupProductsModel.getProductimagename();

							String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
							if (!preSignedFileUrl.isEmpty()) {
								startupProductsDTO.setProductImageName(preSignedFileUrl);
								startupProductsDTO.setProductImage("somevalue".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
						startupProductsDTOList.add(startupProductsDTO);
					}
					startupApplicationDTO.setProducts(startupProductsDTOList);
				}
				List<StartupCustomerTestimonialDTO> startupCustomerTestimonialDTOList = new ArrayList<StartupCustomerTestimonialDTO>();

				if (startupCustomerTestimonialList != null && startupCustomerTestimonialList.size() > 0) {
					for (StartupCustomerTestimonialDynamicModel startupCustomerTestimonial : startupCustomerTestimonialList) {
						StartupCustomerTestimonialDTO startupCustomerTestimonialDTO = StartupCustomerTestimonialDTO
								.builder().id(startupCustomerTestimonial.getId())
								.customerName(startupCustomerTestimonial.getCustomerName())
								.testimonial(startupCustomerTestimonial.getTestimonial()).build();
						startupCustomerTestimonialDTOList.add(startupCustomerTestimonialDTO);
					}
					startupApplicationDTO.setCustomerTestimonials(startupCustomerTestimonialDTOList);
				}
				List<StartupTractionsDTO> startupTractionsDTOList = new ArrayList<StartupTractionsDTO>();

				if (startupTractionsList != null && startupTractionsList.size() > 0) {
					for (StartupTractionsTanseedDynamicModel startupTractionsModel : startupTractionsList) {

						StartupTractionsDTO startupTractionsDTO = StartupTractionsDTO.builder()
								.id(startupTractionsModel.getId()).type(startupTractionsModel.getType())
								.name(startupTractionsModel.getName()).build();

						startupTractionsDTOList.add(startupTractionsDTO);
					}
					startupApplicationDTO.setTractions(startupTractionsDTOList);
				}

				List<StartupFundDetailsDTO> StartupFundDetailsDTOList = new ArrayList<StartupFundDetailsDTO>();
				if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
					for (StartupFundDetailsTanseedDynamicModel sartupFundDetailsModel : startupFundDetailsList) {

						StartupFundDetailsDTO startupFundDetailsDTO = StartupFundDetailsDTO.builder()
								.id(sartupFundDetailsModel.getId()).fundAmount(sartupFundDetailsModel.getAmount())
								.purpose(sartupFundDetailsModel.getPurpose()).build();

						StartupFundDetailsDTOList.add(startupFundDetailsDTO);
					}
					startupApplicationDTO.setFundPurposeAmount(StartupFundDetailsDTOList);
				}

				if (startupApplicationModel.getPitchdeckname() != null
						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

					String fileName = startupApplicationModel.getPitchdeckname();
					byte[] bytes = null;
					try {
						bytes = awsUtil.getByteArrayFromImageS3Bucket(fileName);
					} catch (Exception e) {
						logger.warn("Get Image File Byte Array Failed " + fileName);
					}
					if (bytes instanceof byte[] && bytes.length > 0) {
						startupApplicationDTO.setPitchDeck(bytes);
					}
				}

//				if (startupApplicationModel.getPitchdeckname() != null
//						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
//
//					String fileName = startupApplicationModel.getPitchdeckname();
//					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupApplicationDTO.setPitchDeckName(preSignedFileUrl);
//						startupApplicationDTO.setPitchDeck("somevalue".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

				if (startupApplicationModel.getFinancialprojectionsname() != null
						&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {

					String fileName = startupApplicationModel.getFinancialprojectionsname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setFinancialProjectionsName(preSignedFileUrl);
						startupApplicationDTO.setFinancialProjections("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupApplicationModel.getUserdataname() != null
						&& !startupApplicationModel.getUserdataname().isEmpty()) {

					String fileName = startupApplicationModel.getUserdataname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setUserDataName(preSignedFileUrl);
						startupApplicationDTO.setUserData("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupApplicationModel.getAnalysisreportname() != null
						&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {

					String fileName = startupApplicationModel.getAnalysisreportname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setAnalysisReportName(preSignedFileUrl);
						startupApplicationDTO.setAnalysisReport("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupApplicationModel.getSupportingdocname() != null
						&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

					String fileName = startupApplicationModel.getSupportingdocname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setSupportingDocName(preSignedFileUrl);
						startupApplicationDTO.setSupportingDoc("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				startupGetDTO.setApplicationForm(startupApplicationDTO);

			}
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);
	}

	private List<StartupCustomerTestimonialDynamicModel> contructstartupcustomertestimonialDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long id) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupCustomerTestimonialDynamicModel> testimonialsList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupcustomertestimonial")) {
			String query = "SELECT id, startupapplicationid, active, customer_name, testimonial " + "FROM " + tablename
					+ " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", id).getResultList();

				// Map each result row to the model and add to the list
				for (Object[] result : results) {
					StartupCustomerTestimonialDynamicModel testimonialModel = StartupCustomerTestimonialDynamicModel
							.builder().id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.active((Boolean) result[2]) // Mapping active
							.customerName((String) result[3]) // Mapping customerName
							.testimonial((String) result[4]) // Mapping testimonial
							.build();

					testimonialsList.add(testimonialModel); // Add the model to the list
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return new ArrayList<>(); // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);
			}
		}
		return testimonialsList; // Return the list of testimonials
	}

	private List<StartupTractionsTanseedDynamicModel> contructstartupTractionsTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupTractionsTanseedDynamicModel> tractionsList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startuptractionstanseed")) {
			String query = "SELECT id, startupapplicationid, active, name, type " + "FROM " + tablename
					+ " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to the model and add to the list
				for (Object[] result : results) {
					StartupTractionsTanseedDynamicModel tractionsModel = StartupTractionsTanseedDynamicModel.builder()
							.id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.active((Boolean) result[2]) // Mapping active
							.name((String) result[3]) // Mapping name
							.type((String) result[4]) // Mapping type
							.build();

					tractionsList.add(tractionsModel); // Add the model to the list
				}
			} catch (NoResultException e) {
				return null; // Return an empty list
			} catch (Exception e) {
				logger.warn("Error fetching data", e);
			}
		}
		return tractionsList; // Return the list of tractions
	}

	private List<StartupProductsTanseedDynamicModel> contructstartupProductsTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupProductsTanseedDynamicModel> productsList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupproductstanseed")) {
			String query = "SELECT id, startupapplicationid, active, name, link, productimagename, productroadmap "
					+ "FROM " + tablename + " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to the model and add to the list
				for (Object[] result : results) {
					StartupProductsTanseedDynamicModel productsModel = StartupProductsTanseedDynamicModel.builder()
							.id((Integer) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.active((Boolean) result[2]) // Mapping active
							.name((String) result[3]) // Mapping name
							.link((String) result[4]) // Mapping link
							.productimagename((String) result[5]) // Mapping productimagename
							.productroadmap((String) result[6]) // Mapping productroadmap
							.build();

					productsList.add(productsModel); // Add the model to the list
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return null; // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);
			}
		}
		return productsList; // Return the list of products
	}

	private List<StartupOrganizationalSupportTanseedDynamicModel> contructstartupOrganizationalSupportTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupOrganizationalSupportTanseedDynamicModel> organizationalSupportList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startuporganizationalsupporttanseed")) {
			String query = "SELECT id, startupapplicationid, active, organisationname, natureofsupport " + "FROM "
					+ tablename + " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to a model and add to the list
				for (Object[] result : results) {
					StartupOrganizationalSupportTanseedDynamicModel organizationalSupportModel = StartupOrganizationalSupportTanseedDynamicModel
							.builder().id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.active((Boolean) result[2]) // Mapping active
							.organisationname((String) result[3]) // Mapping organisationname
							.natureofsupport((String) result[4]) // Mapping natureofsupport
							.build();

					organizationalSupportList.add(organizationalSupportModel); // Add to the list
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return null; // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
			}
		}
		return organizationalSupportList; // Return the list of organizational support
	}

	private List<StartupFundingProgramsTanseedDynamicModel> contructstartupFundingProgramsTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupFundingProgramsTanseedDynamicModel> fundingProgramsList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupfundingprogramtanseed")) {
			String query = "SELECT id, startupapplicationid, active, type, partner, program " + "FROM " + tablename
					+ " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to a model and add to the list
				for (Object[] result : results) {
					StartupFundingProgramsTanseedDynamicModel fundingProgramsModel = StartupFundingProgramsTanseedDynamicModel
							.builder().id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.active((Boolean) result[2]) // Mapping active
							.type((String) result[3]) // Mapping type
							.partner((String) result[4]) // Mapping partner
							.program((String) result[5]) // Mapping program
							.build();

					fundingProgramsList.add(fundingProgramsModel); // Add the mapped model to the list
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return null; // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);

			}
		}
		return fundingProgramsList; // Return the list of funding programs
	}

	private List<StartupFundHistoryTanseedDynamicModel> contructstartupFundHistoryTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupFundHistoryTanseedDynamicModel> fundHistoryList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupfundhistorytanseed")) {
			String query = "SELECT id, startupapplicationid, fundraised, organisationname, instrumenttype, active "
					+ "FROM " + tablename + " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to a model and add to the list
				for (Object[] result : results) {
					StartupFundHistoryTanseedDynamicModel fundHistoryModel = StartupFundHistoryTanseedDynamicModel
							.builder().id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.fundraised((String) result[2]) // Mapping fundraised
							.organisationname((String) result[3]) // Mapping organisationname
							.instrumenttype((String) result[4]) // Mapping instrumenttype
							.active((Boolean) result[5]) // Mapping active
							.build();

					fundHistoryList.add(fundHistoryModel); // Add the mapped model to the list
				}
			} catch (NoResultException e) {
				return null; // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);
			}
		}
		return fundHistoryList; // Return the list of fund history records
	}

	private List<StartupFundDetailsTanseedDynamicModel> contructstartupFundDetailsTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupFundDetailsTanseedDynamicModel> fundDetailsList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupfunddetailstanseed")) {
			String query = "SELECT id, startupapplicationid, active, amount, purpose " + "FROM " + tablename
					+ " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to a model and add to the list
				for (Object[] result : results) {
					StartupFundDetailsTanseedDynamicModel fundDetailsModel = StartupFundDetailsTanseedDynamicModel
							.builder().id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.active((Boolean) result[2]) // Mapping active
							.amount((String) result[3]) // Mapping amount
							.purpose((String) result[4]) // Mapping purpose
							.build();

					fundDetailsList.add(fundDetailsModel); // Add the mapped model to the list
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return null; // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);
			}
		}
		return fundDetailsList; // Return the list of fund details
	}

	private List<StartupFoundersTanseedDynamicModel> contructstartupFoundersTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		List<StartupFoundersTanseedDynamicModel> foundersList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupfounderstanseed")) {
			String query = "SELECT id, startupapplicationid, name, brief, linkedin, active " + "FROM " + tablename
					+ " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Fetch multiple rows as a List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Map each result row to a model and add to the list
				for (Object[] result : results) {
					StartupFoundersTanseedDynamicModel foundersModel = StartupFoundersTanseedDynamicModel.builder()
							.id((Long) result[0]) // Mapping id
							.startupapplicationid((Long) result[1]) // Mapping startupapplicationid
							.name((String) result[2]) // Mapping name
							.brief((String) result[3]) // Mapping brief
							.linkedin((String) result[4]) // Mapping linkedin
							.active((Boolean) result[5]) // Mapping active
							.build();

					foundersList.add(foundersModel); // Add the mapped model to the list
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return null; // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);
			}
		}
		return foundersList; // Return the list of founders
	}

	private List<StartupAdvisoriesTanseedDynamicModel> contructstartupAdvisoriesTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();

		List<StartupAdvisoriesTanseedDynamicModel> advisoriesList = new ArrayList<>();

		if (versionAndTablesMappingModel.getType().equals("startupadvisoriestanseed")) {
			String query = "SELECT id, startupapplicationid, name, linkedin, active " + "FROM " + tablename
					+ " WHERE active = true AND startupapplicationid = :startupId";

			try {
				// Explicitly cast to List<Object[]>
				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query)
						.setParameter("startupId", startupId).getResultList();

				// Process each result row and map to the model
				for (Object[] result : results) {
					StartupAdvisoriesTanseedDynamicModel advisory = new StartupAdvisoriesTanseedDynamicModel();
					advisory.setId((Long) result[0]); // Mapping id
					advisory.setStartupapplicationid((Long) result[1]); // Mapping startupapplicationid
					advisory.setName((String) result[2]); // Mapping name
					advisory.setLinkedin((String) result[3]); // Mapping linkedin
					advisory.setActive((Boolean) result[4]); // Mapping active

					advisoriesList.add(advisory);
				}
			} catch (NoResultException e) {
				// Handle case when no result is found
				return new ArrayList<>(); // Return an empty list
			} catch (Exception e) {
				// Handle other exceptions
				logger.warn("Error fetching data", e);
			}
		}
		return advisoriesList; // Return the list of advisories
	}

	private StartupApplicationTanseedDynamicModel contructstartupApplicationTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingModel, long startupId) {
		String tablename = versionAndTablesMappingModel.getTablename();
		StartupApplicationTanseedDynamicModel startupApplicationTanseedDynamicModel = null;
		if (versionAndTablesMappingModel.getType().equals("startupapplicationtanseed")) {
			String query = "SELECT id, userid, applicationno, startuplogoname, entitytype, entitytypeother, "
					+ "incorporateddate, incorpcertificatename, startupstage, sector, country, "
					+ "state, city, briefstartupdescription, briefproblemstatement, "
					+ "briefproposedsolution, website, startupcategory, dpiitregistered, "
					+ "dpiitregnumber, linkedin, tentativevaluation, prefinvestortype, "
					+ "investmentinstrumenttype, revenustage, investticketsize, monthlyburnrate, "
					+ "annualrevenue, totalfundsraised, currentlyincubated, incubationcentername, "
					+ "receivingsupport, about, intellectualprops, marketanalysis, technologystack, "
					+ "patented, businessmodel, revenuegenerationmodel, marketingstrategy, "
					+ "noofcustomers, growthrate, majorachievements, testimonial, "
					+ "previousfundingrounds, pitchdeckname, elevatorpitch, videopitchlink, "
					+ "financialprojectionsname, userdataname, analysisreportname, supportingdocname, "
					+ "agreement, tanseedagreement, acceptagreement, accepttermsandconditions, "
					+ "acceptprivacypolicy, accepttanseedterms, tanseedass, edit, active, "
					+ "createdby, modifiedby, modifiedtimestamp, createdtimestamp " + "FROM " + tablename
					+ " WHERE active = true AND userid = :startupId";

			try {
				Object[] result = (Object[]) entityManager.createNativeQuery(query).setParameter("startupId", startupId)
						.getSingleResult();

				startupApplicationTanseedDynamicModel = new StartupApplicationTanseedDynamicModel();
				startupApplicationTanseedDynamicModel.setId((Long) result[0]);
				startupApplicationTanseedDynamicModel.setUserid((Long) result[1]);
				startupApplicationTanseedDynamicModel.setApplicationno((String) result[2]);
				startupApplicationTanseedDynamicModel.setStartuplogoname((String) result[3]);
				startupApplicationTanseedDynamicModel.setEntitytype((String) result[4]);
				startupApplicationTanseedDynamicModel.setEntitytypeother((String) result[5]);
				startupApplicationTanseedDynamicModel.setIncorporateddate((String) result[6]);
				startupApplicationTanseedDynamicModel.setIncorpcertificatename((String) result[7]);
				startupApplicationTanseedDynamicModel.setStartupstage((String) result[8]);
				startupApplicationTanseedDynamicModel.setSector((String) result[9]);
				startupApplicationTanseedDynamicModel.setCountry((String) result[10]);
				startupApplicationTanseedDynamicModel.setState((String) result[11]);
				startupApplicationTanseedDynamicModel.setCity((String) result[12]);
				startupApplicationTanseedDynamicModel.setBriefstartupdescription((String) result[13]);
				startupApplicationTanseedDynamicModel.setBriefproblemstatement((String) result[14]);
				startupApplicationTanseedDynamicModel.setBriefproposedsolution((String) result[15]);
				startupApplicationTanseedDynamicModel.setWebsite((String) result[16]);
				startupApplicationTanseedDynamicModel.setStartupcategory((String) result[17]);
				startupApplicationTanseedDynamicModel.setDpiitregistered((Boolean) result[18]);
				startupApplicationTanseedDynamicModel.setDpiitregnumber((String) result[19]);
				startupApplicationTanseedDynamicModel.setLinkedin((String) result[20]);
				startupApplicationTanseedDynamicModel.setTentativevaluation((String) result[21]);
				startupApplicationTanseedDynamicModel.setPrefinvestortype((String) result[22]);
				startupApplicationTanseedDynamicModel.setInvestmentinstrumenttype((String) result[23]);
				startupApplicationTanseedDynamicModel.setRevenustage((String) result[24]);
				startupApplicationTanseedDynamicModel.setInvestticketsize((String) result[25]);
				startupApplicationTanseedDynamicModel.setMonthlyburnrate((String) result[26]);
				startupApplicationTanseedDynamicModel.setAnnualrevenue((String) result[27]);
				startupApplicationTanseedDynamicModel.setTotalfundsraised((String) result[28]);
				startupApplicationTanseedDynamicModel.setCurrentlyincubated((Boolean) result[29]);
				startupApplicationTanseedDynamicModel.setIncubationcentername((String) result[30]);
				startupApplicationTanseedDynamicModel.setReceivingsupport((Boolean) result[31]);
				startupApplicationTanseedDynamicModel.setAbout((String) result[32]);
				startupApplicationTanseedDynamicModel.setIntellectualprops((Boolean) result[33]);
				startupApplicationTanseedDynamicModel.setMarketanalysis((String) result[34]);
				startupApplicationTanseedDynamicModel.setTechnologystack((String) result[35]);
				startupApplicationTanseedDynamicModel.setPatented((Boolean) result[36]);
				startupApplicationTanseedDynamicModel.setBusinessmodel((String) result[37]);
				startupApplicationTanseedDynamicModel.setRevenuegenerationmodel((String) result[38]);
				startupApplicationTanseedDynamicModel.setMarketingstrategy((String) result[39]);
				startupApplicationTanseedDynamicModel.setNoofcustomers((String) result[40]);
				startupApplicationTanseedDynamicModel.setGrowthrate((String) result[41]);
				startupApplicationTanseedDynamicModel.setMajorachievements((String) result[42]);
				startupApplicationTanseedDynamicModel.setTestimonial((String) result[43]);
				startupApplicationTanseedDynamicModel.setPreviousfundingrounds((String) result[44]);
				startupApplicationTanseedDynamicModel.setPitchdeckname((String) result[45]);
				startupApplicationTanseedDynamicModel.setElevatorpitch((String) result[46]);
				startupApplicationTanseedDynamicModel.setVideopitchlink((String) result[47]);
				startupApplicationTanseedDynamicModel.setFinancialprojectionsname((String) result[48]);
				startupApplicationTanseedDynamicModel.setUserdataname((String) result[49]);
				startupApplicationTanseedDynamicModel.setAnalysisreportname((String) result[50]);
				startupApplicationTanseedDynamicModel.setSupportingdocname((String) result[51]);
				startupApplicationTanseedDynamicModel.setAgreement((String) result[52]);
				startupApplicationTanseedDynamicModel.setTanseedagreement((String) result[53]);
				startupApplicationTanseedDynamicModel.setAcceptagreement((Boolean) result[54]);
				startupApplicationTanseedDynamicModel.setAccepttermsandconditions((Boolean) result[55]);
				startupApplicationTanseedDynamicModel.setAcceptprivacypolicy((Boolean) result[56]);
				startupApplicationTanseedDynamicModel.setAccepttanseedterms((Boolean) result[57]);
				startupApplicationTanseedDynamicModel.setTanseedass((Boolean) result[58]);
				startupApplicationTanseedDynamicModel.setEdit((Boolean) result[59]);
				startupApplicationTanseedDynamicModel.setActive((Boolean) result[60]);
				startupApplicationTanseedDynamicModel.setCreatedby((String) result[61]);
				startupApplicationTanseedDynamicModel.setModifiedby((String) result[62]);

				// Fix: Convert Timestamp to ZonedDateTime
				Timestamp modifiedTimestamp = (Timestamp) result[63];
				ZonedDateTime modifiedZonedDateTime = modifiedTimestamp.toInstant().atZone(ZoneId.systemDefault());
				startupApplicationTanseedDynamicModel.setModifiedtimestamp(modifiedZonedDateTime);

				Timestamp createdTimestamp = (Timestamp) result[64];
				ZonedDateTime createdZonedDateTime = createdTimestamp.toInstant().atZone(ZoneId.systemDefault());
				startupApplicationTanseedDynamicModel.setCreatedtimestamp(createdZonedDateTime);
				return startupApplicationTanseedDynamicModel;
			} catch (NoResultException e) {
				return null;
			} catch (Exception e) {
				logger.warn("Error fetching data", e);
			}

		}

		return startupApplicationTanseedDynamicModel;
	}

	public ResponseEntity<StartupGetDTO> adminCurrentStartupGet(long id) {

		StartupGetDTO startupGetDTO = new StartupGetDTO();

		UserModel startupUserModel = userRepository.findByIdAndActive(id, true);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		startupGetDTO = StartupGetDTO.builder().startupName(startupUserModel.getName())
				.date(formatter.format(startupUserModel.getCreatedtimestamp()))
				.startupEmail(startupUserModel.getEmail()).startupPhone(startupUserModel.getPhone()).build();

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(id, true);

		if (startupApplicationModel != null) {
			StartupApplicationDTO startupApplicationDTO = StartupApplicationDTO.builder()
					.id(startupApplicationModel.getId()).incorporatedDate(startupApplicationModel.getIncorporateddate())
					.entityType(startupApplicationModel.getEntitytype())
					.applicationNo(startupApplicationModel.getApplicationno())
					.startupStage(startupApplicationModel.getStartupstage()).sector(startupApplicationModel.getSector())
					.briefStartupDescription(startupApplicationModel.getBriefstartupdescription())
					.briefProblemStatement(startupApplicationModel.getBriefproblemstatement())
					.briefProposedSolution(startupApplicationModel.getBriefproposedsolution())
					.website(startupApplicationModel.getWebsite()).linkedIn(startupApplicationModel.getLinkedin())
					.city(startupApplicationModel.getCity()).state(startupApplicationModel.getState())
					.country(startupApplicationModel.getCountry())

					.tentativeValuation(startupApplicationModel.getTentativevaluation())
					.preferredInvestorType(startupApplicationModel.getPrefinvestortype() != null
							? Arrays.asList(startupApplicationModel.getPrefinvestortype().split("#"))
							: null)
					.investTicketSize(startupApplicationModel.getInvestticketsize())
					.investmentInstrumentType(startupApplicationModel.getInvestmentinstrumenttype() != null
							? Arrays.asList(startupApplicationModel.getInvestmentinstrumenttype().split("#"))
							: null)
					.revenueStage(startupApplicationModel.getRevenustage())
					.annualRevenue(startupApplicationModel.getAnnualrevenue())
					.monthlyBurnRate(startupApplicationModel.getMonthlyburnrate())
					.totalFundsRaised(startupApplicationModel.getTotalfundsraised())

					.currentlyIncubated(startupApplicationModel.getCurrentlyincubated())
					.incubationCenterName(startupApplicationModel.getIncubationcentername())
					.receivingSupport(startupApplicationModel.getReceivingsupport())

					.intellectualProps(startupApplicationModel.getIntellectualprops())
					.marketAnalysis(startupApplicationModel.getMarketanalysis())
					.technologyStack(startupApplicationModel.getTechnologystack() != null
							? Arrays.asList(startupApplicationModel.getTechnologystack().split("#"))
							: null)

					.businessModel(startupApplicationModel.getBusinessmodel())
					.revenueGenerationModel(startupApplicationModel.getRevenuegenerationmodel())
					.marketingStrategy(startupApplicationModel.getMarketingstrategy())

					.about(startupApplicationModel.getAbout()).noOfCustomers(startupApplicationModel.getNoofcustomers())
					.growthRate(startupApplicationModel.getGrowthrate())
					.majorAchievements(startupApplicationModel.getMajorachievements())
					.testimonial(startupApplicationModel.getTestimonial())

					.previousFundingRounds(startupApplicationModel.getPreviousfundingrounds())

					.elevatorPitch(startupApplicationModel.getElevatorpitch())
					.videoPitchLink(startupApplicationModel.getVideopitchlink())
					.startupCategory(startupApplicationModel.getStartupcategory())

					.dpiitRegistered(startupApplicationModel.getDpiitregistered())
					.dpiitRegNumber(startupApplicationModel.getDpiitregnumber())
					.annualRevenue(startupApplicationModel.getAnnualrevenue()).build();

			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

				String fileName = startupApplicationModel.getStartuplogoname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setStartupLogoName(preSignedFileUrl);
					startupApplicationDTO.setStartupLogo("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getIncorpcertificatename() != null
					&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

				String fileName = startupApplicationModel.getIncorpcertificatename();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setInCorpCertificateName(preSignedFileUrl);
					startupApplicationDTO.setInCorpCertificate("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			List<StartupFundHistoryDTO> startupFundHistoryDTOList = new ArrayList<StartupFundHistoryDTO>();
			List<StartupFundingProgramsDTO> startupFundingProgramsDTOList = new ArrayList<StartupFundingProgramsDTO>();
			List<StartupFundingProgramsTanseedModel> startupFundingProgramsList = startupFundingProgramsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
				for (StartupFundingProgramsTanseedModel startupFundingProgramsModel : startupFundingProgramsList) {

					StartupFundingProgramsDTO startupFundingPrograms = StartupFundingProgramsDTO.builder()
							.id(startupFundingProgramsModel.getId()).type(startupFundingProgramsModel.getType())
							.partner(startupFundingProgramsModel.getPartner())
							.Program(startupFundingProgramsModel.getProgram()).build();

					startupFundingProgramsDTOList.add(startupFundingPrograms);
				}
				startupApplicationDTO.setStartupFundingPrograms(startupFundingProgramsDTOList);
			}

			List<StartupFundHistoryTanseedModel> startupFundHistoryList = startupFundHistoryTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
				for (StartupFundHistoryTanseedModel startupFundHistoryModel : startupFundHistoryList) {
					StartupFundHistoryDTO startupFundHistoryDTO = StartupFundHistoryDTO.builder()
							.id(startupFundHistoryModel.getId()).fundRaised(startupFundHistoryModel.getFundraised())
							.organisationName(startupFundHistoryModel.getOrganisationname())
							.instrumentType(startupFundHistoryModel.getInstrumenttype()).build();

					startupFundHistoryDTOList.add(startupFundHistoryDTO);
				}
				startupApplicationDTO.setFundHistory(startupFundHistoryDTOList);
			}

			List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupFoundersTanseedModel> startupFoundersModelList = startupFounderstanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				for (StartupFoundersTanseedModel startupFoundersModel : startupFoundersModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupFoundersModel.getId()).name(startupFoundersModel.getName())
							.linkedIn(startupFoundersModel.getLinkedin()).brief(startupFoundersModel.getBrief())
							.build();
					startupFoundersDTOList.add(startupFoundersDTO);
				}
				startupApplicationDTO.setStartupFounders(startupFoundersDTOList);
			}

			List<StartupFoundersDTO> startupFounderDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupAdvisoriesTanseedModel> startupAdvisoriesModelList = startupAdvisoriesTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
				for (StartupAdvisoriesTanseedModel startupAdvisoriesModel : startupAdvisoriesModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupAdvisoriesModel.getId()).name(startupAdvisoriesModel.getName())
							.linkedIn(startupAdvisoriesModel.getLinkedin()).build();

					startupFounderDTOList.add(startupFoundersDTO);
				}
				startupApplicationDTO.setStartupAdvisories(startupFounderDTOList);
			}

			List<StartupSupportOrganisationDTO> organizationalSupportDTOlist = new ArrayList<StartupSupportOrganisationDTO>();
			List<StartupOrganizationalSupportTanseedModel> startupOrganizationalSupportList = startupOrganizationalSupportTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
				for (StartupOrganizationalSupportTanseedModel startupOrganizationalSupport : startupOrganizationalSupportList) {
					StartupSupportOrganisationDTO startupSupportOrganisationDTO = StartupSupportOrganisationDTO
							.builder().id(startupOrganizationalSupport.getId())
							.natureOfSupport(startupOrganizationalSupport.getNatureofsupport())
							.organisationName(startupOrganizationalSupport.getOrganisationname()).build();

					organizationalSupportDTOlist.add(startupSupportOrganisationDTO);
				}
				startupApplicationDTO.setOrganizationalSupport(organizationalSupportDTOlist);
			}
			List<StartupProductsDTO> StartupProductsDTOList = new ArrayList<StartupProductsDTO>();
			List<StartupProductsTanseedModel> startupProductsModelList = startupProductsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
				for (StartupProductsTanseedModel startupProductsModel : startupProductsModelList) {

					StartupProductsDTO startupProductsDTO = StartupProductsDTO.builder()
							.id(startupProductsModel.getId()).name(startupProductsModel.getName())
							.link(startupProductsModel.getLink())
							.productRoadMap(startupProductsModel.getProductroadmap()).build();

					if (startupProductsModel.getProductimagename() != null
							&& !startupProductsModel.getProductimagename().isEmpty()) {

						String fileName = startupProductsModel.getProductimagename();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupProductsDTO.setProductImageName(preSignedFileUrl);
							startupProductsDTO.setProductImage("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					StartupProductsDTOList.add(startupProductsDTO);
				}
				startupApplicationDTO.setProducts(StartupProductsDTOList);
			}
			List<StartupCustomerTestimonialDTO> startupCustomerTestimonialDTOList = new ArrayList<StartupCustomerTestimonialDTO>();
			List<StartupCustomerTestimonialModel> StartupCustomerTestimonialList = startupCustomerTestimonialRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (StartupCustomerTestimonialList != null && StartupCustomerTestimonialList.size() > 0) {
				for (StartupCustomerTestimonialModel startupCustomerTestimonial : StartupCustomerTestimonialList) {
					StartupCustomerTestimonialDTO startupCustomerTestimonialDTO = StartupCustomerTestimonialDTO
							.builder().id(startupCustomerTestimonial.getId())
							.customerName(startupCustomerTestimonial.getCustomerName())
							.testimonial(startupCustomerTestimonial.getTestimonial()).build();
					startupCustomerTestimonialDTOList.add(startupCustomerTestimonialDTO);
				}
				startupApplicationDTO.setCustomerTestimonials(startupCustomerTestimonialDTOList);
			}

			List<StartupTractionsDTO> startupTractionsDTOList = new ArrayList<StartupTractionsDTO>();
			List<StartupTractionsTanseedModel> startupTractionsList = startupTractionsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupTractionsList != null && startupTractionsList.size() > 0) {
				for (StartupTractionsTanseedModel startupTractionsModel : startupTractionsList) {

					StartupTractionsDTO startupTractionsDTO = StartupTractionsDTO.builder()
							.id(startupTractionsModel.getId()).type(startupTractionsModel.getType())
							.name(startupTractionsModel.getName()).build();

					startupTractionsDTOList.add(startupTractionsDTO);
				}
				startupApplicationDTO.setTractions(startupTractionsDTOList);
			}

			List<StartupFundDetailsDTO> StartupFundDetailsDTOList = new ArrayList<StartupFundDetailsDTO>();
			List<StartupFundDetailsTanseedModel> startupFundDetailsList = startupFundDetailsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
				for (StartupFundDetailsTanseedModel sartupFundDetailsModel : startupFundDetailsList) {

					StartupFundDetailsDTO startupFundDetailsDTO = StartupFundDetailsDTO.builder()
							.id(sartupFundDetailsModel.getId()).fundAmount(sartupFundDetailsModel.getAmount())
							.purpose(sartupFundDetailsModel.getPurpose()).build();

					StartupFundDetailsDTOList.add(startupFundDetailsDTO);
				}
				startupApplicationDTO.setFundPurposeAmount(StartupFundDetailsDTOList);
			}

			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

				String fileName = startupApplicationModel.getPitchdeckname();
				byte[] bytes = null;
				try {
					bytes = awsUtil.getByteArrayFromImageS3Bucket(fileName);
				} catch (Exception e) {
					logger.warn("Get Image File Byte Array Failed " + fileName);
				}
				if (bytes instanceof byte[] && bytes.length > 0) {
					startupApplicationDTO.setPitchDeck(bytes);
				}
			}

			if (startupApplicationModel.getFinancialprojectionsname() != null
					&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {

				String fileName = startupApplicationModel.getFinancialprojectionsname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setFinancialProjectionsName(preSignedFileUrl);
					startupApplicationDTO.setFinancialProjections("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getUserdataname() != null
					&& !startupApplicationModel.getUserdataname().isEmpty()) {

				String fileName = startupApplicationModel.getUserdataname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setUserDataName(preSignedFileUrl);
					startupApplicationDTO.setUserData("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getAnalysisreportname() != null
					&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {

				String fileName = startupApplicationModel.getAnalysisreportname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setAnalysisReportName(preSignedFileUrl);
					startupApplicationDTO.setAnalysisReport("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getSupportingdocname() != null
					&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

				String fileName = startupApplicationModel.getSupportingdocname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setSupportingDocName(preSignedFileUrl);
					startupApplicationDTO.setSupportingDoc("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
			startupGetDTO.setApplicationNo(startupApplicationModel.getApplicationno());
			startupGetDTO.setApplicationForm(startupApplicationDTO);
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);
	}

	public ResponseEntity<TanseedVersionActionsDTO> versionActions() {

		TanseedVersionActionsDTO tanseedVersionActionsDTO = new TanseedVersionActionsDTO();
		ResponseDTO responseDTO = new ResponseDTO();
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);

		if (fundingProgramVersionConfigModel != null) {
			if (fundingProgramVersionConfigModel.isVersionclosed()) {
				tanseedVersionActionsDTO.setShowOpenVersionButton(true);
			} else {
				tanseedVersionActionsDTO.setShowCloseVersionButton(true);
				tanseedVersionActionsDTO.setShowRegistrationUpdateButton(true);
			}
			tanseedVersionActionsDTO.setCurrentVersion(fundingProgramVersionConfigModel.getVersion());
		}
		responseDTO.setResponseStatus("Success");
		tanseedVersionActionsDTO.setResponseDTO(responseDTO);
		return new ResponseEntity<TanseedVersionActionsDTO>(tanseedVersionActionsDTO, HttpStatus.OK);

	}

	public ResponseEntity<CloseTanseedVersionDTO> lastRegisterationDateGet() {
		CloseTanseedVersionDTO closeTanseedVersionDTO = new CloseTanseedVersionDTO();
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
		if (fundingProgramVersionConfigModel != null) {
			ZonedDateTime registrationEndDate = fundingProgramVersionConfigModel.getExpirationtimestamp();

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

			String formattedDate = registrationEndDate.format(formatter);
			closeTanseedVersionDTO.setRegistrationEndDate(formattedDate);
			closeTanseedVersionDTO.setConfigId(fundingProgramVersionConfigModel.getId());
		}
		return new ResponseEntity<CloseTanseedVersionDTO>(closeTanseedVersionDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> updateRegistrationDate(CloseTanseedVersionDTO closeTanseedVersionDTO) {
		ResponseDTO responseDTO = new ResponseDTO();

		if (closeTanseedVersionDTO.getRegistrationEndDate() != null
				&& !closeTanseedVersionDTO.getRegistrationEndDate().isEmpty()) {
			ZoneId z = ZoneId.of("Asia/Calcutta");

			ZonedDateTime registrationEndDate = ZonedDateTime.parse(closeTanseedVersionDTO.getRegistrationEndDate())
					.withZoneSameInstant(z).withHour(23).withMinute(59).withSecond(59)
					.with(ChronoField.MILLI_OF_SECOND, 999);

			int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
			FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
					.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
			if (fundingProgramVersionConfigModel != null) {
				fundingProgramVersionConfigModel.setExpirationtimestamp(registrationEndDate);
				fundingProgramVersionConfigModel.setModifiedby(jwtTokenUtil.getUserName());
				fundingProgramVersionConfigModel.setModifiedtimestamp(ZonedDateTime.now());
				fundingProgramVersionConfigRepository.save(fundingProgramVersionConfigModel);
			}
		}
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> closeRegistration(CloseTanseedVersionDTO closeTanseedVersionDTO) {
		ResponseDTO responseDTO = new ResponseDTO();
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
		if (fundingProgramVersionConfigModel != null) {
			ZoneId z = ZoneId.of("Asia/Calcutta");
			ZonedDateTime lastRegDateTime = fundingProgramVersionConfigModel.getExpirationtimestamp();
			ZonedDateTime currentDateTime = ZonedDateTime.now(z);

			if (currentDateTime.isAfter(lastRegDateTime)) {
				throw new TanfundException(ErrorEnum.REGISTRATION_CLOSED);
			}

			ZonedDateTime registrationEndDate = ZonedDateTime.now();
			fundingProgramVersionConfigModel.setExpirationtimestamp(registrationEndDate);
			fundingProgramVersionConfigModel.setModifiedby(jwtTokenUtil.getUserName());
			fundingProgramVersionConfigModel.setModifiedtimestamp(ZonedDateTime.now(z));
			fundingProgramVersionConfigRepository.save(fundingProgramVersionConfigModel);
		}
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> juryUnAssign(PanelRoundStartDTO unassignJuryDTO) {
		ResponseDTO responseDTO = new ResponseDTO();

		if (unassignJuryDTO.getStartupId() != null && unassignJuryDTO.getStartupId().size() > 0
				&& unassignJuryDTO.getPanelRoundId() > 0 && unassignJuryDTO.getJuryId() != null
				&& unassignJuryDTO.getJuryId().size() > 0) {
			List<StartupPanelRoundJuryModel> startupPanelRoundJuryModelList = new ArrayList<>();
			List<StartupPanelRoundQuestionsJuryModel> startupPanelRoundQuestionsJuriesModelList = new ArrayList<StartupPanelRoundQuestionsJuryModel>();
			for (long juryid : unassignJuryDTO.getJuryId()) {
				for (long startupid : unassignJuryDTO.getStartupId()) {
					StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
							.getByPanelRoundIdAndJuryIdAndStartupidAndActive(unassignJuryDTO.getPanelRoundId(),
									startupid, juryid, true);
					if (startupPanelRoundJuryModel != null && startupPanelRoundJuryModel.getStatus() == 0) {
						startupPanelRoundJuryModel.setActive(false);
						startupPanelRoundJuryModel.setModifiedby(jwtTokenUtil.getUserName());
						startupPanelRoundJuryModel.setModifiedtimestamp(ZonedDateTime.now());
						startupPanelRoundJuryModelList.add(startupPanelRoundJuryModel);
						List<StartupPanelRoundQuestionsJuryModel> startupPanelRoundQuestionsJuryModelList = startupPanelRoundQuestionsJuryRepository
								.getByPanelRoundQuestionJuryAndStartupidAndActive(unassignJuryDTO.getPanelRoundId(),
										startupPanelRoundJuryModel.getPanelroundjuryid(), startupid, true);
						if (startupPanelRoundQuestionsJuryModelList != null
								&& startupPanelRoundQuestionsJuryModelList.size() > 0) {
							for (StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel : startupPanelRoundQuestionsJuryModelList) {
								startupPanelRoundQuestionsJuryModel.setActive(false);
								startupPanelRoundQuestionsJuryModel.setModifiedby(jwtTokenUtil.getUserName());
								startupPanelRoundQuestionsJuryModel.setModifiedtimestamp(ZonedDateTime.now());
								startupPanelRoundQuestionsJuriesModelList.add(startupPanelRoundQuestionsJuryModel);
							}
						}
					}

				}
			}
			startupPanelRoundJuryRepository.saveAll(startupPanelRoundJuryModelList);
			startupPanelRoundQuestionsJuryRepository.saveAll(startupPanelRoundQuestionsJuriesModelList);
		}
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

}