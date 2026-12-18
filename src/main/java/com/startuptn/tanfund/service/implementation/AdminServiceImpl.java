package com.startuptn.tanfund.service.implementation;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ApplicationStatusDTO;
import com.startuptn.tanfund.dto.ApplicationStatusListDTO;
import com.startuptn.tanfund.dto.BarChartGraphDTO;
import com.startuptn.tanfund.dto.DashboardDTO;
import com.startuptn.tanfund.dto.DashboardGraphDTO;
import com.startuptn.tanfund.dto.DropDownDTO;
import com.startuptn.tanfund.dto.FundingProgramDTO;
import com.startuptn.tanfund.dto.FundingProgramListDTO;
import com.startuptn.tanfund.dto.HubDistrictDTO;
import com.startuptn.tanfund.dto.JuryRoundsDTO;
import com.startuptn.tanfund.dto.NotificationTemplateDTO;
import com.startuptn.tanfund.dto.NotificationTemplateDetailsDTO;
import com.startuptn.tanfund.dto.RecommendationDTO;
import com.startuptn.tanfund.dto.RecommendationEvaluatorDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.ScstDashboardDTO;
import com.startuptn.tanfund.dto.StartupApplicationStatusDTO;
import com.startuptn.tanfund.dto.StartupChronologyListDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.StartupEcoDTO;
import com.startuptn.tanfund.dto.StartupEcoListDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.StartupQuestionsDTO;
import com.startuptn.tanfund.dto.StartupQuestionsListDTO;
import com.startuptn.tanfund.dto.StartupRoundsDTO;
import com.startuptn.tanfund.dto.TanseedCurrentDetailsDTO;
import com.startuptn.tanfund.dto.TanseedNameListDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.dto.UserPageDTO;
import com.startuptn.tanfund.dto.WorkflowActivitiyDTO;
import com.startuptn.tanfund.dto.WorkflowActivityDetailsDTO;
import com.startuptn.tanfund.dto.startup.SCSTStartupListDTO;
import com.startuptn.tanfund.dto.startup.StartupApplicationDTO;
import com.startuptn.tanfund.dto.startup.StartupCustomerTestimonialDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.dto.startup.StartupFundDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundHistoryDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingProgramsDTO;
import com.startuptn.tanfund.dto.startup.StartupProductsDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportOrganisationDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionsDTO;
import com.startuptn.tanfund.dynamicmodel.tanseed.StartupApplicationTanseedDynamicModel;
import com.startuptn.tanfund.entitymodel.AdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.CPAdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.DocumentsModel;
import com.startuptn.tanfund.entitymodel.DropDownConfigModel;
import com.startuptn.tanfund.entitymodel.DropDownJSONB;
import com.startuptn.tanfund.entitymodel.ErrorLogModel;
import com.startuptn.tanfund.entitymodel.ExcelActivityModel;
import com.startuptn.tanfund.entitymodel.FundingProgramConfigModel;
import com.startuptn.tanfund.entitymodel.FundingProgramVersionConfigModel;
import com.startuptn.tanfund.entitymodel.NotificationTemplateModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsModel;
import com.startuptn.tanfund.entitymodel.PartnerJuryModel;
import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.entitymodel.StartupAdvisoriesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBddModel;
import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialModel;
import com.startuptn.tanfund.entitymodel.StartupFddModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupFundRecievedModel;
import com.startuptn.tanfund.entitymodel.StartupFundingProgramsModel;
import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupLddModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupProductsModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupTractionsModel;
import com.startuptn.tanfund.entitymodel.UserFavModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.entitymodel.VersionAndTablesMappingModel;
import com.startuptn.tanfund.entitymodel.WorkflowActivityModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.AdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.DropDownConfigRepository;
import com.startuptn.tanfund.repository.ErrorLogRepository;
import com.startuptn.tanfund.repository.ExcelActivityRepository;
import com.startuptn.tanfund.repository.FundingProgramConfigRepository;
import com.startuptn.tanfund.repository.FundingProgramVersionConfigRepository;
import com.startuptn.tanfund.repository.NotificationTemplateRepository;
import com.startuptn.tanfund.repository.PanelRoundJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.PartnerHubMappingRespository;
import com.startuptn.tanfund.repository.PartnerJuryRepository;
import com.startuptn.tanfund.repository.RolesRepository;
import com.startuptn.tanfund.repository.StartupAdvisoriesRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBddRepository;
import com.startuptn.tanfund.repository.StartupCustomerTestimonialRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupFundDetailsRepository;
import com.startuptn.tanfund.repository.StartupFundHistoryRepository;
import com.startuptn.tanfund.repository.StartupFundRecievedRepository;
import com.startuptn.tanfund.repository.StartupFundingProgramsRepository;
import com.startuptn.tanfund.repository.StartupJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupProductsRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.StartupSupportOrganisationRepository;
import com.startuptn.tanfund.repository.StartupTractionsRepository;
import com.startuptn.tanfund.repository.UserFavRepository;
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.VersionAndTableMappingRepository;
import com.startuptn.tanfund.repository.WorkflowActivityRepository;
import com.startuptn.tanfund.repository.tanseed.StartupApplicationTanseedRepository;
import com.startuptn.tanfund.service.AdminService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.GeneralConfigUtil;
import com.startuptn.tanfund.util.PDFUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AdminServiceImpl implements AdminService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupPanelRoundQuestionsJuryRepository startupPanelRoundQuestionsJuryRepository;

	@Autowired
	private PanelRoundQuestionsJuryRepository panelRoundQuestionsJuryRepository;

	@Autowired
	private PanelRoundQuestionsRepository panelRoundQuestionsRepository;

	@Autowired
	private WorkflowActivityRepository workflowActivityRepository;

	@Autowired
	private NotificationTemplateRepository notificationTemplateRepository;

	@Autowired
	private StartupPanelRoundQuestionsRepository startupPanelRoundQuestionsRepository;

	@Autowired
	private StartupFundDetailsRepository startupFundDetailsRepository;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupFundingProgramsRepository startupFundingProgramsRepository;

	@Autowired
	private StartupTractionsRepository startupTractionsRepository;

	@Autowired
	private GeneralConfigUtil generalConfigUtil;

	@Autowired
	private StartupProductsRepository startupProductsRepository;

	@Autowired
	private StartupAdvisoriesRepository startupAdvisoriesRepository;

	@Autowired
	private StartupJuryRepository startupJuryRepository;

	@Autowired
	private StartupFundHistoryRepository startupFundHistoryRepository;

	@Autowired
	private StartupSupportOrganisationRepository startupSupportOrganisationRepository;

	@Autowired
	private StartupCustomerTestimonialRepository startupCustomerTestimonialRepository;

	@Autowired
	private DropDownConfigRepository dropDownConfigRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private FundingProgramVersionConfigRepository fundingProgramVersionConfigRepository;

	@Autowired
	private FundingProgramConfigRepository fundingProgramConfigRepository;

	@Autowired
	private StartupFundRecievedRepository startupFundRecievedRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private PanelRoundJuryRepository panelRoundJuryRepository;

	@Autowired
	private PartnerHubMappingRespository partnerHubMappingRespository;

	@Autowired
	private ExportTanseedImpl exportTanseedImpl;

	@Autowired
	private ExportStartupsImpl exportStartupsImpl;

	@Autowired
	private PartnerJuryRepository partnerJuryRepository;

	@Autowired
	private ExcelActivityRepository excelActivityRepository;

	@Autowired
	private AdditionalInforHistoryRepository additionalInforHistoryRepository;

	@Autowired
	private StartupBddRepository startupBddRepository;

	@Autowired
	private RolesRepository rolesRepository;

	@Autowired
	private PDFUtil pdfUtil;

	@Autowired
	private ErrorLogRepository errorLogRepository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private VersionAndTableMappingRepository versionAndTableMappingRepository;

	@PersistenceContext
	private EntityManager entityManager;

	@Autowired
	private UserFavRepository userFavRepository;

	public ResponseEntity<StartupListDTO> startupsList() {

		List<StartupDTO> startupDTOList = new ArrayList<StartupDTO>();
		StartupListDTO startupList = new StartupListDTO();

		List<StartupPartnerModel> startupPartnerModelList = startupPartnerRepository
				.findByActiveOrderByStartupname(true);
		if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
			for (StartupPartnerModel startupPartnerModel : startupPartnerModelList) {

				UserModel userModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
				if (userModel != null) {
					StartupDTO startupDTO = StartupDTO.builder().startupName(startupPartnerModel.getStartupname())
							.startupId(startupPartnerModel.getStartupid())
							.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
							.partnerName(startupPartnerModel.getPartnername())
							.selected(startupPartnerModel.getSelected()).build();
					startupDTOList.add(startupDTO);
				}
			}
			startupList.setStartups(startupDTOList);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupList.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupList, HttpStatus.OK);
	}

	public ResponseEntity<DropDownDTO> dropDownValues(String key) {

		DropDownDTO dropDownDTO = new DropDownDTO();

		DropDownConfigModel dropDownConfigModel = dropDownConfigRepository.getJsonByKey(key, true);
		if (dropDownConfigModel != null) {
			DropDownJSONB dropDownJSONB = dropDownConfigModel.getJson();
			dropDownDTO.setDropDownValues(dropDownJSONB);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		dropDownDTO.setResponse(responseDTO);

		return new ResponseEntity<DropDownDTO>(dropDownDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> tanseedStartupsList(StartupListDTO startupListDTO) {

		List<StartupDTO> startupDTOList = new ArrayList<>();
		Page<StartupApplicationTanseedModel> startupApplicationModelPageList = null;
		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize());
		} else {
			paging = PageRequest.of(0, 10);
		}

		boolean download = false;
		if (startupListDTO.getDownload() != null && !startupListDTO.getDownload().isEmpty()) {
			download = true;
		}

		Specification<StartupApplicationTanseedModel> combinedSpec = null;
		Specification<StartupApplicationTanseedModel> searchStringSpec = null;
		Specification<StartupApplicationTanseedModel> startupCategorySpec = null;
		Specification<StartupApplicationTanseedModel> sectorSpec = null;

		Specification<StartupApplicationTanseedModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		Specification<StartupApplicationTanseedModel> termsSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("accepttanseedterms"), true);

		Specification<StartupApplicationTanseedModel> associatedSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("tanseedass"), startupListDTO.isAssociatedList());

		if (startupListDTO.getStartupCategory() != null && !startupListDTO.getStartupCategory().isEmpty()) {
			startupCategorySpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("startupcategory"),
					startupListDTO.getStartupCategory());
		}

		if (startupListDTO.getSectors() != null && startupListDTO.getSectors().size() > 0) {
			sectorSpec = (root, query, criteriaBuilder) -> root.get("sector").in(startupListDTO.getSectors());
		}

		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			searchStringSpec = (root, query, criteriaBuilder) -> {
				Subquery<String> subquery = query.subquery(String.class);
				Root<UserModel> subUser = subquery.from(UserModel.class);
				subquery.select(subUser.get("id"))
						.where(criteriaBuilder.and(
								criteriaBuilder.like(criteriaBuilder.lower(subUser.get("name")),
										"%" + startupListDTO.getSearchString().toLowerCase() + "%"),
								criteriaBuilder.equal(subUser.get("active"), true)));
				return criteriaBuilder.in(root.get("userid")).value(subquery);
			};
		}

		combinedSpec = Specification.where(activeSpec).and(termsSpec).and(associatedSpec).and(startupCategorySpec)
				.and(sectorSpec).and(searchStringSpec);

		List<StartupApplicationTanseedModel> startupApplicationTanseedModelList = new ArrayList<>();
		if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("All")) {
			startupApplicationTanseedModelList = startupApplicationTanseedRepository.findAll(combinedSpec);
		} else {
			startupApplicationModelPageList = startupApplicationTanseedRepository.findAll(combinedSpec, paging);
			if (startupApplicationModelPageList != null && startupApplicationModelPageList.getContent() != null
					&& startupApplicationModelPageList.getContent().size() > 0) {
				startupApplicationTanseedModelList = startupApplicationModelPageList.getContent();
			}

		}
		if (startupApplicationTanseedModelList != null && startupApplicationTanseedModelList.size() > 0) {

			startupDTOList = startupApplicationTanseedModelList.stream()
					.map(model -> constructStartupPartnerModel(model, startupListDTO.isAssociatedList()))
					.collect(Collectors.toList());
			if (download) {
				if (startupListDTO.isAssociatedList()) {
					exportTanseedImpl.exportTanseedStartups(startupApplicationTanseedModelList,
							startupListDTO.getEmail(), true);
				} else {
					exportTanseedImpl.exportTanseedStartups(startupApplicationTanseedModelList,
							startupListDTO.getEmail(), false);
				}
			} else {
				startupListDTO.setStartups(startupDTOList);
				startupListDTO.setCount(startupApplicationModelPageList.getTotalElements());
				startupListDTO.setTotalPages(startupApplicationModelPageList.getTotalPages());
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> tanseedInvestorsStartupList(StartupListDTO startupListDTO) {

		Page<StartupPartnerModel> startupPartnerPageModel = null;
		List<StartupDTO> startupDTOList = new ArrayList<>();
		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("createdtimestamp").descending());
		} else {
			paging = PageRequest.of(0, 25, Sort.by("createdtimestamp").descending());
		}

		UserModel investorUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<Long> startupIdList = startupApplicationRepository.getStartupIdsByAcceptTanseedTermsAndActive(true, true);

		if (startupIdList != null && startupIdList.size() > 0) {

			startupPartnerPageModel = startupPartnerRepository.findByPartnerorinvestoridAndStartupidInAndActive(
					investorUserModel.getId(), startupIdList, true, paging);

			if (startupPartnerPageModel.getContent() != null) {
				List<StartupPartnerModel> startupPartnerModelList = startupPartnerPageModel.getContent();
				if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
					startupDTOList = startupPartnerModelList.stream().map(model -> constructStartupPartnerModel(model))
							.collect(Collectors.toList());
				}
			}
		}
		startupListDTO.setStartups(startupDTOList);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	private StartupDTO constructStartupPartnerModel(StartupApplicationTanseedModel startupApplicationModel,
			boolean associated) {

		StartupDTO startupDTO = new StartupDTO();

		if (associated) {
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.getByActiveAndStartupidAndFundContains(true, startupApplicationModel.getUserid(), "tanseed");
			if (startupPartnerModel != null) {
				startupDTO = StartupDTO.builder().id(startupPartnerModel.getId())
						.startupId(startupPartnerModel.getStartupid()).startupName(startupPartnerModel.getStartupname())
						.score(startupPartnerModel.getScore()).selected(startupPartnerModel.getSelected())
						.active(startupPartnerModel.isActive()).partnerName(startupPartnerModel.getPartnername())
						.associate(true).city(startupApplicationModel.getCity())
						.sector(startupApplicationModel.getSector())
						.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
						.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
						.build();
			}
		} else {
			startupDTO = StartupDTO.builder().id(0).startupId(startupApplicationModel.getUserid())
					.city(startupApplicationModel.getCity()).sector(startupApplicationModel.getSector())
					.startupName(userRepository.getName(startupApplicationModel.getUserid(), true)).build();

			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

				String fileName = startupApplicationModel.getStartuplogoname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupDTO.setImageName(preSignedFileUrl);
					startupDTO.setImage("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

		}
		return startupDTO;
	}

	private StartupDTO constructStartupPartnerModel(StartupPartnerModel startupPartnerModel) {

		StartupDTO startupDTO = new StartupDTO();

		startupDTO = StartupDTO.builder().id(startupPartnerModel.getId()).startupId(startupPartnerModel.getStartupid())
				.startupName(startupPartnerModel.getStartupname()).score(startupPartnerModel.getScore())
				.selected(startupPartnerModel.getSelected()).active(true)
				.partnerName(startupPartnerModel.getPartnername()).associate(true)
				.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
				.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks()).build();

		List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
				.findByPartneridAndActiveOrderById(startupPartnerModel.getPartnerorinvestorid(), true);

		if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
			startupDTO.setTotalRounds(panelRoundsModelList.size());

			int completedRounds = 0;
			int inprogressRounds = 0;
			for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundsModel.getId(),
								startupPartnerModel.getStartupid(), true, true);

				if (startupPanelRoundModel != null) {
					completedRounds = completedRounds + 1;
				} else {
					startupPanelRoundModel = startupPanelRoundRepository.findByPanelroundsidAndStartupidAndActive(
							panelRoundsModel.getId(), startupPartnerModel.getStartupid(), true);
					if (startupPanelRoundModel != null) {
						inprogressRounds = inprogressRounds + 1;
					}
				}
			}
			startupDTO.setInprogressRounds(inprogressRounds);
			startupDTO.setCompletedRounds(completedRounds);
		}

		return startupDTO;
	}

	private StartupDTO constructReportStartupPartnerModel(StartupPartnerModel startupPartnerModel) {

		StartupDTO startupDTO = new StartupDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(startupPartnerModel.getStartupid(), true);

		if (startupApplicationModel != null) {
			startupDTO = StartupDTO.builder().id(startupPartnerModel.getId())
					.startupId(startupPartnerModel.getStartupid()).startupName(startupPartnerModel.getStartupname())
					.score(startupPartnerModel.getScore()).selected(startupPartnerModel.getSelected()).active(true)
					.partnerName(startupPartnerModel.getPartnername()).associate(true)
					.district(startupApplicationModel.getCity())
					.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
					.entityType(startupApplicationModel.getEntitytype())
					.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
					.date(formatter.format(startupApplicationModel.getCreatedtimestamp())).build();

			if (startupApplicationModel.getCreatedby().toLowerCase().contains("amizhth")) {
				startupDTO.setOnboardType(1);
			} else {
				startupDTO.setOnboardType(2);
			}
			if (startupPartnerModel.getStartupid() > 0) {
				String logoName = startupApplicationRepository.getLogoName(startupPartnerModel.getStartupid(), true);
				if (logoName != null && !logoName.isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, logoName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDTO.setLogo(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + logoName);
					}
				}
			}

			StartupPartnerModel startupPartnerModel1 = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupPartnerModel.getStartupid(), 2, "scst",
							true);
			if (startupPartnerModel1 != null) {
				if (startupPartnerModel1.getSelected() == 1) {
					startupDTO.setStatus("Evaluation in Progress");
				} else if (startupPartnerModel1.getSelected() == 3) {
					startupDTO.setStatus("Recommended to BDD");
				} else if (startupPartnerModel1.getSelected() == 4) {
					startupDTO.setStatus("Recommended to Menthorship/Other Schemes");
				} else if (startupPartnerModel1.getSelected() == 5) {
					startupDTO.setStatus("BDD First Connect Details Submitted by Startup");
				} else if (startupPartnerModel1.getSelected() == 6) {
					startupDTO.setStatus("BDD First Connect Report under Review");
				} else if (startupPartnerModel1.getSelected() == 7) {
					startupDTO.setStatus("Approved for BDD Deep Dive");
				} else if (startupPartnerModel1.getSelected() == 8) {
					startupDTO.setStatus("BDD Deep Dive Details Submitted by Startup");
				} else if (startupPartnerModel1.getSelected() == 9) {
					startupDTO.setStatus("BDD First Connect Recommended to Other Schemes");
				} else if (startupPartnerModel1.getSelected() == 10) {
					startupDTO.setStatus("BDD Deep Dive Report under Review");
				} else if (startupPartnerModel1.getSelected() == 11) {
					startupDTO.setStatus("Approved for IC");
				} else if (startupPartnerModel1.getSelected() == 12) {
					startupDTO.setStatus("BDD Deepdive Recommended to Other Schemes");
				} else if (startupPartnerModel1.getSelected() == 13) {
					startupDTO.setStatus("Approved for PSC");
				} else if (startupPartnerModel1.getSelected() == 14) {
					startupDTO.setStatus("IC Recommended to Other Schemes");
				} else if (startupPartnerModel1.getSelected() == 15) {
					startupDTO.setStatus("PSC Rejected");
				} else if (startupPartnerModel1.getSelected() == 16) {
					startupDTO.setStatus("Approved for LDD");
				} else if (startupPartnerModel1.getSelected() == 17) {
					startupDTO.setStatus("LDD Details Submitted by Startup");
				} else {
					startupDTO.setStatus("In Progress");
				}
			} else {
				StartupPartnerModel startupPartnerModel2 = startupPartnerRepository
						.findByStartupidAndRoundAndFundContainsAndActive(startupPartnerModel.getStartupid(), 1, "scst",
								true);
				if (startupPartnerModel2 != null) {
					if (startupPartnerModel2.getSelected() == 0) {
						startupDTO.setStatus("Validation Pending");
					} else if (startupPartnerModel2.getSelected() == 1) {
						startupDTO.setStatus("Approved");
					} else if (startupPartnerModel2.getSelected() == 2) {
						startupDTO.setStatus("Rejected");
					}
				}
			}

		} else {
			UserModel userModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
			if (userModel != null) {
				startupDTO = StartupDTO.builder().id(startupPartnerModel.getId())
						.startupId(startupPartnerModel.getStartupid()).startupName(startupPartnerModel.getStartupname())
						.score(startupPartnerModel.getScore()).selected(startupPartnerModel.getSelected()).active(true)
						.partnerName(startupPartnerModel.getPartnername()).associate(true)
						.district(startupPartnerModel.getDistrict())
						.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
						.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
						.build();
				startupDTO.setDate(formatter.format(userModel.getCreatedtimestamp()));
				startupDTO.setStatus("Application Not Submitted");
			}
		}

		List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
				.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
						startupPartnerModel.getStartupid(), true);
		if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
			startupDTO.setAdditionalInfoRequested(true);
		}

		List<StartupBddModel> starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
				startupPartnerModel.getStartupid(), true, "firstconnect");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			startupDTO.setBddClarificationRequested(true);
		}

		starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
				startupPartnerModel.getStartupid(), true, "deepdive");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			startupDTO.setBddDDClarificationRequested(true);
		}

		return startupDTO;
	}

	public ResponseEntity<ResponseDTO> associateTanseedStartupsV2(StartupDTO startupDTO) {

		List<StartupPartnerModel> startupPartnerModelList = new ArrayList<>();
		List<StartupApplicationTanseedModel> startupApplicationModelList = new ArrayList<>();
		String username = jwtTokenUtil.getUserName();
		UserModel userModel = userRepository.findByUsernameAndActive(username, true);

		if (startupDTO.getStartupIds() != null && startupDTO.getStartupIds().size() > 0) {
			for (long id : startupDTO.getStartupIds()) {
				StartupApplicationTanseedModel startupApplicationModel = null;
				if (startupDTO.isAssociate()) {
					StartupPartnerModel existingStartupPartner = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupid(startupDTO.getPartnerOrInvestorId(), id);
					if (existingStartupPartner != null) {
						if (!existingStartupPartner.isActive()) {
							existingStartupPartner.setActive(true);
							existingStartupPartner.setStartupname(userRepository.getName(id, true));
							existingStartupPartner
									.setPartnername(userRepository.getName(startupDTO.getPartnerOrInvestorId(), true));
						} else {
							existingStartupPartner.setFund("tanfund,tanseed");
							existingStartupPartner.setStartupname(userRepository.getName(id, true));
							existingStartupPartner
									.setPartnername(userRepository.getName(startupDTO.getPartnerOrInvestorId(), true));
						}
						startupPartnerModelList.add(existingStartupPartner);
						startupApplicationModel = startupApplicationTanseedRepository
								.findByUserid(existingStartupPartner.getStartupid());
						if (startupApplicationModel != null) {
							startupApplicationModel.setTanseedass(true);
							startupApplicationModelList.add(startupApplicationModel);
						}
					} else {
						StartupPartnerModel startupPartnerModel = StartupPartnerModel.builder().id(0).startupid(id)
								.startupname(userRepository.getName(id, true)).fund("tanfund,tanseed")
								.partnername(userRepository.getName(startupDTO.getPartnerOrInvestorId(), true))
								.partnerorinvestorid(startupDTO.getPartnerOrInvestorId()).createdby(userModel.getName())
								.createdtimestamp(ZonedDateTime.now()).active(true).build();
						startupPartnerModelList.add(startupPartnerModel);
						startupApplicationModel = startupApplicationTanseedRepository.findByUserid(id);
						if (startupApplicationModel != null) {
							startupApplicationModel.setTanseedass(true);
							startupApplicationModelList.add(startupApplicationModel);
						}
					}
					userRepository.findByIdAndActive(id, true);
					// emailUtil.sendTanseedAssignedMail("", id, startupUserModel.getName(),
					// startupUserModel.getEmail(),
					// userRepository.getName(startupDTO.getPartnerOrInvestorId(), true));
				} else {
					StartupPartnerModel existingStartupPartner = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupidAndActive(startupDTO.getPartnerOrInvestorId(), id,
									true);
					if (existingStartupPartner != null) {
						existingStartupPartner.setActive(false);
						startupApplicationTanseedRepository.deactivateStartupPanelRoundQuestionsByStartupIdAndPartnerId(
								id, existingStartupPartner.getPartnerorinvestorid());
						startupApplicationTanseedRepository.deactivateStartupPanelJuryByStartupIdAndPartnerId(id,
								existingStartupPartner.getPartnerorinvestorid());
						startupApplicationTanseedRepository.deactivateStartupJuryByStartupIdAndPartnerId(id,
								existingStartupPartner.getPartnerorinvestorid());
						startupApplicationTanseedRepository.deactivateStartupPanelRoundByStartupIdAndPartnerId(id,
								existingStartupPartner.getPartnerorinvestorid());
						startupApplicationTanseedRepository
								.deactivateStartupPanelRoundQuestionsJuryByStartupIdAndPartnerId(id,
										existingStartupPartner.getPartnerorinvestorid());

						startupApplicationModel = startupApplicationTanseedRepository
								.findByUserid(existingStartupPartner.getStartupid());
						if (startupApplicationModel != null) {
							startupApplicationModel.setTanseedass(false);
							startupApplicationModelList.add(startupApplicationModel);
						}
					}
					startupPartnerModelList.add(existingStartupPartner);

				}
			}
			startupPartnerRepository.saveAll(startupPartnerModelList);
			startupApplicationTanseedRepository.saveAll(startupApplicationModelList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDTO.setResponseDTO(responseDTO);

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> associateTanseedStartups(StartupDTO startupDTO) {

		List<StartupPartnerModel> startupPartnerModelList = new ArrayList<>();
		List<StartupApplicationTanseedModel> startupApplicationModelList = new ArrayList<>();
		String username = jwtTokenUtil.getUserName();
		UserModel userModel = userRepository.findByUsernameAndActive(username, true);

		if (startupDTO.getStartupIds() != null && startupDTO.getStartupIds().size() > 0) {
			for (Long id : startupDTO.getStartupIds()) {
				StartupApplicationTanseedModel startupApplicationModel = null;
				if (startupDTO.isAssociate()) {
					StartupPartnerModel existingStartupPartner = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupid(startupDTO.getPartnerOrInvestorId(), id);
					if (existingStartupPartner != null) {
						if (!existingStartupPartner.isActive()) {
							existingStartupPartner.setActive(true);
							existingStartupPartner.setStartupname(userRepository.getName(id, true));
							existingStartupPartner
									.setPartnername(userRepository.getName(startupDTO.getPartnerOrInvestorId(), true));
						} else {
							existingStartupPartner.setFund("tanfund,tanseed");
							existingStartupPartner.setStartupname(userRepository.getName(id, true));
							existingStartupPartner
									.setPartnername(userRepository.getName(startupDTO.getPartnerOrInvestorId(), true));
						}
						startupPartnerModelList.add(existingStartupPartner);
						startupApplicationModel = startupApplicationTanseedRepository
								.findByUserid(existingStartupPartner.getStartupid());
						if (startupApplicationModel != null) {
							startupApplicationModel.setTanseedass(true);
							startupApplicationModelList.add(startupApplicationModel);
						}
					} else {
						StartupPartnerModel startupPartnerModel = StartupPartnerModel.builder().id(0).startupid(id)
								.startupname(userRepository.getName(id, true)).fund("tanfund,tanseed")
								.partnername(userRepository.getName(startupDTO.getPartnerOrInvestorId(), true))
								.partnerorinvestorid(startupDTO.getPartnerOrInvestorId()).createdby(userModel.getName())
								.createdtimestamp(ZonedDateTime.now()).active(true).build();
						startupPartnerModelList.add(startupPartnerModel);
						startupApplicationModel = startupApplicationTanseedRepository.findByUserid(id);
						if (startupApplicationModel != null) {
							startupApplicationModel.setTanseedass(true);
							startupApplicationModelList.add(startupApplicationModel);
						}
					}
					userRepository.findByIdAndActive(id, true);
					// emailUtil.sendTanseedAssignedMail("", id, startupUserModel.getName(),
					// startupUserModel.getEmail(),
					// userRepository.getName(startupDTO.getPartnerOrInvestorId(), true));
				} else {
					StartupPartnerModel existingStartupPartner = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupidAndActive(startupDTO.getPartnerOrInvestorId(), id,
									true);
					if (existingStartupPartner != null) {
						existingStartupPartner.setActive(false);
					}
					startupPartnerModelList.add(existingStartupPartner);

					startupApplicationModel = startupApplicationTanseedRepository
							.findByUserid(existingStartupPartner.getStartupid());
					if (startupApplicationModel != null) {
						startupApplicationModel.setTanseedass(false);
						startupApplicationModelList.add(startupApplicationModel);
					}

				}
			}
			startupPartnerRepository.saveAll(startupPartnerModelList);
			startupApplicationTanseedRepository.saveAll(startupApplicationModelList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDTO.setResponseDTO(responseDTO);

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> investorsAssociatedWithTanseed() {

		List<UserProfileModel> userProfileList = userProfileRepository
				.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED 6.0");
		List<TanseedNameListDTO> tanseedNameList = new ArrayList<TanseedNameListDTO>();
		for (UserProfileModel userProfileModel : userProfileList) {
			TanseedNameListDTO tanseedNameListDTO = new TanseedNameListDTO();
			UserModel userModel = userRepository.findByIdAndRoleidAndActive(userProfileModel.getUserid(), 5, true);

			tanseedNameListDTO.setName(userModel.getName());
			tanseedNameListDTO.setId(userModel.getId());

			tanseedNameList.add(tanseedNameListDTO);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		StartupListDTO startupListDTO = new StartupListDTO();
		startupListDTO.setTanseedAppliedDeatils(tanseedNameList);
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> investorsAssociatedWithTanseedV2() {

		List<UserProfileModel> userProfileList = userProfileRepository
				.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
		List<TanseedNameListDTO> tanseedNameList = new ArrayList<TanseedNameListDTO>();
		for (UserProfileModel userProfileModel : userProfileList) {
			TanseedNameListDTO tanseedNameListDTO = new TanseedNameListDTO();
			UserModel userModel = userRepository.findByIdAndRoleidAndActive(userProfileModel.getUserid(), 5, true);

			tanseedNameListDTO.setName(userModel.getName());
			tanseedNameListDTO.setId(userModel.getId());

			tanseedNameList.add(tanseedNameListDTO);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		StartupListDTO startupListDTO = new StartupListDTO();
		startupListDTO.setTanseedAppliedDeatils(tanseedNameList);
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<DashboardDTO> tanseedInvestorDashboard(Long id) {

		DashboardDTO dashboardDTO = new DashboardDTO();

		Pageable paging = PageRequest.of(0, Integer.MAX_VALUE, Sort.by("id").ascending());

		UserModel userModel = userRepository.findByIdAndRoleidAndActive(id, 5, true);
		if (userModel != null) {
			List<Long> startupIdList = startupPartnerRepository.getStartupidList2(true, userModel.getId());
			if (startupIdList != null && startupIdList.size() > 0) {
				dashboardDTO.setTsa(startupIdList.size());

				Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true, userModel.getId());
				if (panelRoundId != null && panelRoundId > 0) {
					Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
							.getBystartupidlistbystatus(true, true, panelRoundId, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getTotalElements() > 0) {
						dashboardDTO.setR1c(startupPanelRoundModelPage.getTotalElements());
					}

					startupPanelRoundModelPage = startupPanelRoundRepository.getBystartupidlistbystatus(true, false,
							panelRoundId, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getTotalElements() > 0) {
						dashboardDTO.setR1np(startupPanelRoundModelPage.getTotalElements());
					}
				}

				Long panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, userModel.getId(), 1);
				if (panelRoundId2 != null && panelRoundId2 > 0) {
					Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
							.getBystartupidlistbystatus(true, true, panelRoundId2, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getTotalElements() > 0) {
						dashboardDTO.setR2c(startupPanelRoundModelPage.getTotalElements());
					}

					startupPanelRoundModelPage = startupPanelRoundRepository.getBystartupidlistbystatus(true, false,
							panelRoundId2, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getTotalElements() > 0) {
						dashboardDTO.setR2np(startupPanelRoundModelPage.getTotalElements());
					}
				}

				Long panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, userModel.getId());

				if (panelRoundId3 != null && panelRoundId3 > 0) {
					if (panelRoundId3 != panelRoundId2 && panelRoundId3 != panelRoundId) {
						Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
								.getBystartupidlistbystatus(true, true, panelRoundId3, startupIdList, paging);
						if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getTotalElements() > 0) {
							dashboardDTO.setR3c(startupPanelRoundModelPage.getTotalElements());
						}

						startupPanelRoundModelPage = startupPanelRoundRepository.getBystartupidlistbystatus(true, false,
								panelRoundId3, startupIdList, paging);
						if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getTotalElements() > 0) {
							dashboardDTO.setR3np(startupPanelRoundModelPage.getTotalElements());
						}

					}
				}
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		dashboardDTO.setResponse(responseDTO);

		return new ResponseEntity<DashboardDTO>(dashboardDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> tanseedStartupsRoundListV2(StartupListDTO startupListDTO,
			HttpServletResponse response) {

		Sort sort = Sort.by("rank").ascending();
		if (startupListDTO.getSort() == 1) {
			sort = Sort.by("rank2").ascending();
		}
		List<StartupDTO> startupDTOList = new ArrayList<>();
		Pageable paging = null;
		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(), sort);
		} else {
			paging = PageRequest.of(0, 10, sort);
		}
		Page<StartupPanelRoundModel> startupPanelRoundModelPage = null;
		Specification<StartupPanelRoundModel> combinedSpec = null;
		Specification<StartupPanelRoundModel> sectorSpec = null;
		Specification<StartupPanelRoundModel> categorySpec = null;
		Specification<StartupPanelRoundModel> partnerSpec = null;
		Specification<StartupPanelRoundModel> panelroundsSpec = null;
		Specification<StartupPanelRoundModel> searchStringSpec = null;

		if (startupListDTO.getInvestorId() > 0) {
			partnerSpec = (root, query, criteriaBuilder) -> {
				query.distinct(true);

				Subquery<String> subquery = query.subquery(String.class);

				Root<StartupPartnerModel> subPartner = subquery.from(StartupPartnerModel.class);

				// Select the startups based on jury id from startupJury
				subquery.select(subPartner.get("startupid")).distinct(true)
						.where(criteriaBuilder.and(criteriaBuilder.equal(subPartner.get("partnerorinvestorid"),
								startupListDTO.getInvestorId())),
								criteriaBuilder.equal(subPartner.get("active"), true));
				// Select startups that matches above criteria
				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};
		}
		if (startupListDTO.getStartupCategory() != null && !startupListDTO.getStartupCategory().isEmpty()) {

			categorySpec = (root, query, criteriaBuilder) -> {
				query.distinct(true); // Ensure distinct results on the main query

				Subquery<String> subquery = query.subquery(String.class);

				Root<StartupApplicationTanseedModel> subCategory = subquery.from(StartupApplicationTanseedModel.class);

				// Select the startups based on jury id from startupJury
				subquery.select(subCategory.get("userid")).distinct(true)
						.where(criteriaBuilder.and(criteriaBuilder.equal(subCategory.get("startupcategory"),
								startupListDTO.getStartupCategory())),
								criteriaBuilder.equal(subCategory.get("active"), true));
				// Select startups that matches above criteria
				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};
//			categorySpec = Specification.where(categorySpec).and(partnerSpec);
		}

		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {

			searchStringSpec = (root, query, criteriaBuilder) -> {
				query.distinct(true); // Ensure distinct results on the main query

				Subquery<String> subquery = query.subquery(String.class);

				Root<StartupPartnerModel> subSearchString = subquery.from(StartupPartnerModel.class);

				// Select the startups based on jury id from startupJury
				subquery.select(subSearchString.get("startupid")).distinct(true)
						.where(criteriaBuilder.like(criteriaBuilder.lower(subSearchString.get("startupname")),
								"%" + startupListDTO.getSearchString().toLowerCase() + "%"),
								criteriaBuilder.equal(subSearchString.get("active"), true));
				// Select startups that matches above criteria
				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};
		}

		if (startupListDTO.getSectors() != null && startupListDTO.getSectors().size() > 0) {

			sectorSpec = (root, query, criteriaBuilder) -> {
				query.distinct(true); // Ensure distinct results on the main query

				Subquery<String> subquery = query.subquery(String.class);

				Root<StartupApplicationTanseedModel> subSector = subquery.from(StartupApplicationTanseedModel.class);

				subquery.select(subSector.get("userid")).distinct(true)
						.where(criteriaBuilder.and(subSector.get("sector").in(startupListDTO.getSectors()),
								criteriaBuilder.equal(subSector.get("active"), true)));
				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};
		}
		if (startupListDTO.getRound() > 0) {
			boolean status = false;
			long panelroundId = 0;
			List<Long> panelRoundsIds = panelRoundsRepository.getPanelRoundId(true, startupListDTO.getInvestorId());
			if (panelRoundsIds != null && panelRoundsIds.size() > 0) {
				if (startupListDTO.getRound() == 1) {
					status = true;
					panelroundId = panelRoundsIds.get(0);
				} else if (startupListDTO.getRound() == 2) {
					status = true;
					panelroundId = panelRoundsIds.size() > 1 ? panelRoundsIds.get(1) : 0;
				} else if (startupListDTO.getRound() == 3) {
					status = true;
					panelroundId = panelRoundsIds.size() > 2 ? panelRoundsIds.get(2) : 0;
				} else if (startupListDTO.getRound() == 4) {
					status = false;
					panelroundId = panelRoundsIds.get(0);

				} else if (startupListDTO.getRound() == 5) {
					status = false;
					panelroundId = panelRoundsIds.size() > 1 ? panelRoundsIds.get(1) : 0;

				} else if (startupListDTO.getRound() == 6) {
					status = false;
					panelroundId = panelRoundsIds.size() > 2 ? panelRoundsIds.get(2) : 0;
				}
				startupListDTO.setPanelRoundId(panelroundId);
				final long finalpanelroundsId = panelroundId;
				final boolean finalStatus = status;
				panelroundsSpec = (root, query, cb) -> {
					query.distinct(true);

					Predicate completedPredicate = cb.equal(root.get("completed"), finalStatus);
					Predicate panelRoundIdPredicate = cb.equal(root.get("panelroundsid"), finalpanelroundsId);
					Predicate activePredicate = cb.equal(root.get("active"), true);

					return cb.and(completedPredicate, panelRoundIdPredicate, activePredicate);
				};

				combinedSpec = Specification.where(sectorSpec).and(categorySpec).and(partnerSpec).and(panelroundsSpec)
						.and(searchStringSpec);
				startupPanelRoundModelPage = startupPanelRoundRepository.findAll(combinedSpec, paging);
				List<Long> idsPaged = new ArrayList<Long>();
				if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getContent() != null
						&& startupPanelRoundModelPage.getContent().size() > 0) {
					idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid()).distinct()
							.collect(Collectors.toList());
					startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
					startupListDTO.setTotalPages(startupPanelRoundModelPage.getTotalPages());
				}
				if (idsPaged.size() > 0) {
					startupDTOList = idsPaged.stream().map(model -> constrctStartupResponseV2(model,
							startupListDTO.getInvestorId(), startupListDTO.getRound())).collect(Collectors.toList());
					if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("Yes")) {
						ExcelActivityModel excelActivityModel = new ExcelActivityModel();
						UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
						excelActivityModel.setUserid(userModel.getId());
						excelActivityModel.setExcel("tanseedStartupsRoundList");
						excelActivityModel.setDownloadedtime(ZonedDateTime.now());
						excelActivityRepository.save(excelActivityModel);

						exportTanseedImpl.exportTanseedStartupRound(startupDTOList, response);
					} else {
						startupListDTO.setStartups(startupDTOList);
					}
				}
			}

		}

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> tanseedStartupsRoundList(StartupListDTO startupListDTO,
			HttpServletResponse response) {

		List<StartupDTO> startupDTOList = new ArrayList<>();
		Long panelRoundId = 0l;

		Sort sort = Sort.by("rank").ascending();
		if (startupListDTO.getSort() == 1) {
			sort = Sort.by("rank2").ascending();
		}

		Pageable paging = null;
		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(), sort);
		} else {
			paging = PageRequest.of(0, 10, sort);
		}

		List<Long> startupIdListBeforeFilter = startupPartnerRepository.getStartupidList2(true,
				startupListDTO.getInvestorId());
		List<Long> startupIdList = null;
		if (startupIdListBeforeFilter != null && startupIdListBeforeFilter.size() > 0) {
			if (startupListDTO.getStartupCategory() != null && !startupListDTO.getStartupCategory().isEmpty()) {

				if (startupListDTO.getSectors() != null && startupListDTO.getSectors().size() > 0) {
					startupIdList = startupApplicationRepository.getStartupIdsByCategoryAndSector(true,
							startupListDTO.getStartupCategory(), startupListDTO.getSectors(),
							startupIdListBeforeFilter);
				} else {
					startupIdList = startupApplicationRepository.getStartupIdsByCategory(true,
							startupListDTO.getStartupCategory(), startupIdListBeforeFilter);
				}

			} else if (startupListDTO.getSectors() != null && startupListDTO.getSectors().size() > 0) {
				startupIdList = startupApplicationRepository.getStartupIdsBySector(true, startupListDTO.getSectors(),
						startupIdListBeforeFilter);
			} else {
				startupIdList = startupIdListBeforeFilter;
			}
		}

		List<Long> idsPaged = new ArrayList<Long>();
		if (startupIdList != null && startupIdList.size() > 0) {
			Long panelRoundId1 = 0l;
			Long panelRoundId2 = 0l;
			Long panelRoundId3 = 0l;

			// Round 1 Completed
			if (startupListDTO.getRound() == 1) {
				panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, startupListDTO.getInvestorId());
				panelRoundId = panelRoundId1;
				if (panelRoundId1 != null && panelRoundId1 > 0) {
					Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
							.getBystartupidlistbystatus(true, true, panelRoundId1, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getContent() != null
							&& startupPanelRoundModelPage.getContent().size() > 0) {
						idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid())
								.collect(Collectors.toList());
						startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
						startupListDTO.setPageNumber(startupPanelRoundModelPage.getTotalPages());
					}
				}
			}

			// Round 2 Completed
			if (startupListDTO.getRound() == 2) {
				panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, startupListDTO.getInvestorId(), 1);
				panelRoundId = panelRoundId2;
				if (panelRoundId2 != null && panelRoundId2 > 0) {
					Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
							.getBystartupidlistbystatus(true, true, panelRoundId2, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getContent() != null
							&& startupPanelRoundModelPage.getContent().size() > 0) {
						idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid())
								.collect(Collectors.toList());
						startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
						startupListDTO.setPageNumber(startupPanelRoundModelPage.getTotalPages());
					}
				}
			}

			// Round 3 Completed
			if (startupListDTO.getRound() == 3) {
				panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, startupListDTO.getInvestorId());
				panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, startupListDTO.getInvestorId());
				panelRoundId = panelRoundId3;
				if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
					if (panelRoundId3 != panelRoundId1) {
						panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, startupListDTO.getInvestorId(),
								1);
						if (panelRoundId2 != null && panelRoundId2 > 0) {
							if (panelRoundId3 != panelRoundId2) {
								Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
										.getBystartupidlistbystatus(true, true, panelRoundId3, startupIdList, paging);
								if (startupPanelRoundModelPage != null
										&& startupPanelRoundModelPage.getContent() != null
										&& startupPanelRoundModelPage.getContent().size() > 0) {
									idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid())
											.collect(Collectors.toList());
									startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
									startupListDTO.setPageNumber(startupPanelRoundModelPage.getTotalPages());
								}
							}
						}
					}
				}
			}

			// Round 1 Not Promoted
			if (startupListDTO.getRound() == 4) {
				panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, startupListDTO.getInvestorId());
				panelRoundId = panelRoundId1;
				if (panelRoundId1 != null && panelRoundId1 > 0) {
					Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
							.getBystartupidlistbystatus(true, false, panelRoundId1, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getContent() != null
							&& startupPanelRoundModelPage.getContent().size() > 0) {
						idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid())
								.collect(Collectors.toList());
						startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
						startupListDTO.setPageNumber(startupPanelRoundModelPage.getTotalPages());
					}
				}
			}

			// Round 2 Not Promoted
			if (startupListDTO.getRound() == 5) {
				panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, startupListDTO.getInvestorId(), 1);
				panelRoundId = panelRoundId2;
				if (panelRoundId2 != null && panelRoundId2 > 0) {
					Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
							.getBystartupidlistbystatus(true, false, panelRoundId2, startupIdList, paging);
					if (startupPanelRoundModelPage != null && startupPanelRoundModelPage.getContent() != null
							&& startupPanelRoundModelPage.getContent().size() > 0) {
						idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid())
								.collect(Collectors.toList());
						startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
						startupListDTO.setPageNumber(startupPanelRoundModelPage.getTotalPages());
					}
				}
			}

			// Round 3 Not Promoted
			if (startupListDTO.getRound() == 6) {
				panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, startupListDTO.getInvestorId());
				panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, startupListDTO.getInvestorId());
				panelRoundId = panelRoundId3;
				if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
					if (panelRoundId3 != panelRoundId1) {
						panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, startupListDTO.getInvestorId(),
								1);
						if (panelRoundId2 != null && panelRoundId2 > 0) {
							if (panelRoundId3 != panelRoundId2) {
								Page<StartupPanelRoundModel> startupPanelRoundModelPage = startupPanelRoundRepository
										.getBystartupidlistbystatus(true, false, panelRoundId3, startupIdList, paging);
								if (startupPanelRoundModelPage != null
										&& startupPanelRoundModelPage.getContent() != null
										&& startupPanelRoundModelPage.getContent().size() > 0) {
									idsPaged = startupPanelRoundModelPage.stream().map(e -> e.getStartupid())
											.collect(Collectors.toList());
									startupListDTO.setCount(startupPanelRoundModelPage.getTotalElements());
									startupListDTO.setPageNumber(startupPanelRoundModelPage.getTotalPages());
								}
							}
						}
					}
				}
			}

		}

		if (idsPaged.size() > 0) {
			startupDTOList = idsPaged.stream().map(
					model -> constrctStartupResponse(model, startupListDTO.getInvestorId(), startupListDTO.getRound()))
					.collect(Collectors.toList());
			if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("Yes")) {
				ExcelActivityModel excelActivityModel = new ExcelActivityModel();
				UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
				excelActivityModel.setUserid(userModel.getId());
				excelActivityModel.setExcel("tanseedStartupsRoundList");
				excelActivityModel.setDownloadedtime(ZonedDateTime.now());
				excelActivityRepository.save(excelActivityModel);

				exportTanseedImpl.exportTanseedStartupRound(startupDTOList, response);
			} else {
				startupListDTO.setStartups(startupDTOList);
			}
		}
		startupListDTO.setPanelRoundId(panelRoundId);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	private StartupDTO constrctStartupResponseV2(long id, long investorid, long round) {

		StartupDTO StartupDTO = new StartupDTO();

		UserModel userModel = userRepository.findById(id);
		StartupDTO.setStartupId(id);
		StartupDTO.setPartnerOrInvestorId(investorid);
		StartupDTO.setStartupName(userModel.getName());

		// For Rank
		Long panelRoundId1 = 0l;
		Long panelRoundId2 = 0l;
		Long panelRoundId3 = 0l;
		long panelRoundId = 0;
		// Round 1 Completed
		if (round == 1) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId = panelRoundId1 != null ? panelRoundId1 : 0;
			if (panelRoundId1 != null && panelRoundId1 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id, true, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 2 Completed
		if (round == 2) {
			panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
			panelRoundId = panelRoundId2 != null ? panelRoundId2 : 0;
			if (panelRoundId2 != null && panelRoundId2 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id, true, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 3 Completed
		if (round == 3) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
			panelRoundId = panelRoundId3 != null ? panelRoundId3 : 0;
			if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId1) {
					panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3, id, true,
											true);
							if (startupPanelRoundModel != null) {
								StartupDTO.setRank(startupPanelRoundModel.getRank());
								StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
								StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
								StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean2());
							}
						}
					}
				}
			}
		}

		// Round 1 Not Promoted
		if (round == 4) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId = panelRoundId1 != null ? panelRoundId1 : 0;
			if (panelRoundId1 != null && panelRoundId1 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id, false, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 2 Not Promoted
		if (round == 5) {
			panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
			panelRoundId = panelRoundId2 != null ? panelRoundId2 : 0;
			if (panelRoundId2 != null && panelRoundId2 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id, false, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 3 Not Promoted
		if (round == 6) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
			panelRoundId = panelRoundId3 != null ? panelRoundId3 : 0;
			if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId1) {
					panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3, id, false,
											true);
							if (startupPanelRoundModel != null) {
								StartupDTO.setRank(startupPanelRoundModel.getRank());
								StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
								StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
								StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean2());
							}
						}
					}
				}
			}
		}

		int totalJury = 0;
		int reviewed = 0;
		List<JuryRoundsDTO> juryList = new ArrayList<JuryRoundsDTO>();
		List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
				.findByPanelroundsidAndActiveOrderById(panelRoundId, true);
		if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
			int domainExpertCount = 0;
			int investorCount = 0;
			int successfulEntrepreneurCount = 0;
			int incubationHeadCount = 0;
			int missionDirectorCount = 0;
			int financeCount = 0;
			for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {

				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(), id, true);
				if (startupPanelRoundJuryModel != null) {
					JuryRoundsDTO juryRoundsDTO = JuryRoundsDTO.builder().name(panelRoundJuryModel.getJuryname())
							.score((int) startupPanelRoundJuryModel.getQuestionsavgscore())
							.status(startupPanelRoundJuryModel.getStatus())
							.remarks(startupPanelRoundJuryModel.getRemarks() != null
									? startupPanelRoundJuryModel.getRemarks().trim()
									: "NA")
							.build();
					juryList.add(juryRoundsDTO);
					totalJury = totalJury + 1;

					if (startupPanelRoundJuryModel.getStatus() > 0) {
						reviewed = reviewed + 1;
					}

					if (startupPanelRoundJuryModel.getStatus() > 0) {

						UserProfileModel userProfileModel = userProfileRepository
								.findByUserid(panelRoundJuryModel.getJuryid());
						if (userProfileModel != null) {
							if (userProfileModel.getOrganizationtype() != null) {
								if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Domain Expert")) {
									domainExpertCount = domainExpertCount + 1;
								} else if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Investor")) {
									investorCount = investorCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Successful Entrepreneur")) {
									successfulEntrepreneurCount = successfulEntrepreneurCount + 1;
								} else if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Incubation Head")) {
									incubationHeadCount = incubationHeadCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Mission Director")) {
									missionDirectorCount = missionDirectorCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Finance Department")) {
									financeCount = financeCount + 1;
								}
							}
						}
					}
				}
			}

			int jurySize = 0;
			if (domainExpertCount > 0) {
				jurySize = jurySize + 1;
			}
			if (investorCount > 0) {
				jurySize = jurySize + 1;
			}
			if (successfulEntrepreneurCount > 0) {
				jurySize = jurySize + 1;
			}
			if (incubationHeadCount > 0) {
				jurySize = jurySize + 1;
			}
			if (missionDirectorCount > 0) {
				jurySize = jurySize + 1;
			}
			if (financeCount > 0) {
				jurySize = jurySize + 1;
			}
			StartupDTO.setCategoryJuries(jurySize);
			StartupDTO.setJury(juryList);
		}

		StartupDTO.setTotalJury(totalJury);
		StartupDTO.setReviewed(reviewed);

		StartupApplicationTanseedModel startupApplication = startupApplicationTanseedRepository
				.findByUseridAndActive(id, true);
		if (startupApplication != null) {
			StartupDTO.setSector(startupApplication.getSector());
			StartupDTO.setCategory(startupApplication.getStartupcategory());
		}
		return StartupDTO;

	}

	private StartupDTO constrctStartupResponse(long id, long investorid, long round) {
		StartupDTO StartupDTO = new StartupDTO();

		UserModel userModel = userRepository.findById(id);
		StartupDTO.setStartupId(id);
		StartupDTO.setPartnerOrInvestorId(investorid);
		StartupDTO.setStartupName(userModel.getName());

		// For Rank
		Long panelRoundId1 = 0l;
		Long panelRoundId2 = 0l;
		Long panelRoundId3 = 0l;
		long panelRoundId = 0;
		// Round 1 Completed
		if (round == 1) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId = panelRoundId1;
			if (panelRoundId1 != null && panelRoundId1 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id, true, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 2 Completed
		if (round == 2) {
			panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
			panelRoundId = panelRoundId2;
			if (panelRoundId2 != null && panelRoundId2 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id, true, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 3 Completed
		if (round == 3) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
			panelRoundId = panelRoundId3;
			if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId1) {
					panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3, id, true,
											true);
							if (startupPanelRoundModel != null) {
								StartupDTO.setRank(startupPanelRoundModel.getRank());
								StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
								StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
								StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean2());
							}
						}
					}
				}
			}
		}

		// Round 1 Not Promoted
		if (round == 4) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId = panelRoundId1;
			if (panelRoundId1 != null && panelRoundId1 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id, false, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 2 Not Promoted
		if (round == 5) {
			panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
			panelRoundId = panelRoundId2;
			if (panelRoundId2 != null && panelRoundId2 > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id, false, true);
				if (startupPanelRoundModel != null) {
					StartupDTO.setRank(startupPanelRoundModel.getRank());
					StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
					StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
					StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean());
				}
			}
		}

		// Round 3 Not Promoted
		if (round == 6) {
			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
			panelRoundId = panelRoundId3;
			if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId1) {
					panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3, id, false,
											true);
							if (startupPanelRoundModel != null) {
								StartupDTO.setRank(startupPanelRoundModel.getRank());
								StartupDTO.setWeightedRank(startupPanelRoundModel.getRank2());
								StartupDTO.setScore(startupPanelRoundModel.getAvgscore());
								StartupDTO.setWeightedScore(startupPanelRoundModel.getWeightedmean2());
							}
						}
					}
				}
			}
		}

		int totalJury = 0;
		int reviewed = 0;
		List<JuryRoundsDTO> juryList = new ArrayList<JuryRoundsDTO>();
		List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
				.findByPanelroundsidAndActiveOrderById(panelRoundId, true);
		if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
			int domainExpertCount = 0;
			int investorCount = 0;
			int successfulEntrepreneurCount = 0;
			int incubationHeadCount = 0;
			int missionDirectorCount = 0;
			int financeCount = 0;
			for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {

				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(), id, true);
				if (startupPanelRoundJuryModel != null) {
					JuryRoundsDTO juryRoundsDTO = JuryRoundsDTO.builder().name(panelRoundJuryModel.getJuryname())
							.score((int) startupPanelRoundJuryModel.getQuestionsavgscore())
							.status(startupPanelRoundJuryModel.getStatus())
							.remarks(startupPanelRoundJuryModel.getRemarks() != null
									? startupPanelRoundJuryModel.getRemarks().trim()
									: "NA")
							.build();
					juryList.add(juryRoundsDTO);
					totalJury = totalJury + 1;

					if (startupPanelRoundJuryModel.getStatus() > 0) {
						reviewed = reviewed + 1;
					}

					if (startupPanelRoundJuryModel.getStatus() > 0) {

						UserProfileModel userProfileModel = userProfileRepository
								.findByUserid(panelRoundJuryModel.getJuryid());
						if (userProfileModel != null) {
							if (userProfileModel.getOrganizationtype() != null) {
								if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Domain Expert")) {
									domainExpertCount = domainExpertCount + 1;
								} else if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Investor")) {
									investorCount = investorCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Successful Entrepreneur")) {
									successfulEntrepreneurCount = successfulEntrepreneurCount + 1;
								} else if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Incubation Head")) {
									incubationHeadCount = incubationHeadCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Mission Director")) {
									missionDirectorCount = missionDirectorCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Finance Department")) {
									financeCount = financeCount + 1;
								}
							}
						}
					}
				}
			}

			int jurySize = 0;
			if (domainExpertCount > 0) {
				jurySize = jurySize + 1;
			}
			if (investorCount > 0) {
				jurySize = jurySize + 1;
			}
			if (successfulEntrepreneurCount > 0) {
				jurySize = jurySize + 1;
			}
			if (incubationHeadCount > 0) {
				jurySize = jurySize + 1;
			}
			if (missionDirectorCount > 0) {
				jurySize = jurySize + 1;
			}
			if (financeCount > 0) {
				jurySize = jurySize + 1;
			}
			StartupDTO.setCategoryJuries(jurySize);
			StartupDTO.setJury(juryList);
		}

		StartupDTO.setTotalJury(totalJury);
		StartupDTO.setReviewed(reviewed);

		StartupApplicationModel startupApplication = startupApplicationRepository.findByUseridAndActive(id, true);
		if (startupApplication != null) {
			StartupDTO.setSector(startupApplication.getSector());
			StartupDTO.setCategory(startupApplication.getStartupcategory());
		}
		return StartupDTO;
	}

	public ResponseEntity<StartupGetDTO> startupGetV2(long id) {

		StartupGetDTO startupGetDTO = new StartupGetDTO();

		UserModel startupUserModel = userRepository.findByIdAndActive(id, true);

		startupGetDTO = StartupGetDTO.builder().startupName(startupUserModel.getName())
				.startupEmail(startupUserModel.getEmail()).startupPhone(startupUserModel.getPhone()).build();

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(id, true);
		if (startupApplicationModel != null) {
			StartupApplicationDTO startupApplicationDTO = StartupApplicationDTO.builder()
					.id(startupApplicationModel.getId()).incorporatedDate(startupApplicationModel.getIncorporateddate())
					.entityType(startupApplicationModel.getEntitytype())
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
			List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
				for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsList) {

					StartupFundingProgramsDTO startupFundingPrograms = StartupFundingProgramsDTO.builder()
							.id(startupFundingProgramsModel.getId()).type(startupFundingProgramsModel.getType())
							.partner(startupFundingProgramsModel.getPartner())
							.Program(startupFundingProgramsModel.getProgram()).build();

					startupFundingProgramsDTOList.add(startupFundingPrograms);
				}
				startupApplicationDTO.setStartupFundingPrograms(startupFundingProgramsDTOList);
			}

			List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
				for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {
					StartupFundHistoryDTO startupFundHistoryDTO = StartupFundHistoryDTO.builder()
							.id(startupFundHistoryModel.getId()).fundRaised(startupFundHistoryModel.getFundraised())
							.organisationName(startupFundHistoryModel.getOrganisationname())
							.instrumentType(startupFundHistoryModel.getInstrumenttype()).build();

					startupFundHistoryDTOList.add(startupFundHistoryDTO);
				}
				startupApplicationDTO.setFundHistory(startupFundHistoryDTOList);
			}

			List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupFoundersModel.getId()).name(startupFoundersModel.getName())
							.linkedIn(startupFoundersModel.getLinkedin()).brief(startupFoundersModel.getBrief())
							.email(startupFoundersModel.getEmail()).phone(startupFoundersModel.getPhone())
							.community(startupFoundersModel.getCommunity()).caste(startupFoundersModel.getCaste())
							.holdingSharegt50(startupFoundersModel.isHoldingsharegt50())
							.gender(startupFoundersModel.getGender())
							.aadharConcern(startupFoundersModel.isAadharconcern())
							.panNumber(startupFoundersModel.getPannumber())
							.panConcern(startupFoundersModel.isPanconcern())
							.aadhaarNumber(startupFoundersModel.getAadhaarnumber())
							.cumulativePercent(startupFoundersModel.getCumulativepercent())
							.casteOthers(startupFoundersModel.getCasteothers())
							.communityCertificateNo(startupFoundersModel.getCommunitycertificateno())
							.nri(startupFoundersModel.isNri()).passport(startupFoundersModel.getPassport()).build();

					if (startupFoundersModel.getCommunitycertificate() != null
							&& !startupFoundersModel.getCommunitycertificate().isEmpty()) {

						String fileName = startupFoundersModel.getCommunitycertificate();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setCommunityCertificateName(preSignedFileUrl);
							startupFoundersDTO.setCommunityCertificate("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					if (startupFoundersModel.getAadharcertificate() != null
							&& !startupFoundersModel.getAadharcertificate().isEmpty()) {

						String fileName = startupFoundersModel.getAadharcertificate();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setAadharCertificateName(preSignedFileUrl);
							startupFoundersDTO.setAadharCertificate("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					if (startupFoundersModel.getPandocname() != null
							&& !startupFoundersModel.getPandocname().isEmpty()) {

						String fileName = startupFoundersModel.getPandocname();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setPanDocName(preSignedFileUrl);
							startupFoundersDTO.setPanDoc("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					if (startupFoundersModel.getPassportdocname() != null
							&& !startupFoundersModel.getPassportdocname().isEmpty()) {

						String fileName = startupFoundersModel.getPassportdocname();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setPassportDocName(preSignedFileUrl);
							startupFoundersDTO.setPassportDoc("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					startupFoundersDTOList.add(startupFoundersDTO);
				}
				startupApplicationDTO.setStartupFounders(startupFoundersDTOList);
			}

			List<StartupFoundersDTO> startupFounderDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupAdvisoriesModel> startupAdvisoriesModelList = startupAdvisoriesRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
				for (StartupAdvisoriesModel startupAdvisoriesModel : startupAdvisoriesModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupAdvisoriesModel.getId()).name(startupAdvisoriesModel.getName())
							.linkedIn(startupAdvisoriesModel.getLinkedin()).build();

					startupFounderDTOList.add(startupFoundersDTO);
				}
				startupApplicationDTO.setStartupAdvisories(startupFounderDTOList);
			}

			List<StartupSupportOrganisationDTO> organizationalSupportDTOlist = new ArrayList<StartupSupportOrganisationDTO>();
			List<StartupOrganizationalSupportModel> startupOrganizationalSupportList = startupSupportOrganisationRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
				for (StartupOrganizationalSupportModel startupOrganizationalSupport : startupOrganizationalSupportList) {
					StartupSupportOrganisationDTO startupSupportOrganisationDTO = StartupSupportOrganisationDTO
							.builder().id(startupOrganizationalSupport.getId())
							.natureOfSupport(startupOrganizationalSupport.getNatureofsupport())
							.organisationName(startupOrganizationalSupport.getOrganisationname()).build();

					organizationalSupportDTOlist.add(startupSupportOrganisationDTO);
				}
				startupApplicationDTO.setOrganizationalSupport(organizationalSupportDTOlist);
			}
			List<StartupProductsDTO> StartupProductsDTOList = new ArrayList<StartupProductsDTO>();
			List<StartupProductsModel> startupProductsModelList = startupProductsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
				for (StartupProductsModel startupProductsModel : startupProductsModelList) {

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
			List<StartupTractionsModel> startupTractionsList = startupTractionsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupTractionsList != null && startupTractionsList.size() > 0) {
				for (StartupTractionsModel startupTractionsModel : startupTractionsList) {

					StartupTractionsDTO startupTractionsDTO = StartupTractionsDTO.builder()
							.id(startupTractionsModel.getId()).type(startupTractionsModel.getType())
							.name(startupTractionsModel.getName()).build();

					startupTractionsDTOList.add(startupTractionsDTO);
				}
				startupApplicationDTO.setTractions(startupTractionsDTOList);
			}

			List<StartupFundDetailsDTO> StartupFundDetailsDTOList = new ArrayList<StartupFundDetailsDTO>();
			List<StartupFundDetailsModel> startupFundDetailsList = startupFundDetailsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
				for (StartupFundDetailsModel sartupFundDetailsModel : startupFundDetailsList) {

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

			startupGetDTO.setApplicationForm(startupApplicationDTO);
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);

	}

	public ResponseEntity<StartupGetDTO> startupGet(long id) {

		StartupGetDTO startupGetDTO = new StartupGetDTO();

		UserModel startupUserModel = userRepository.findByIdAndActive(id, true);

		startupGetDTO = StartupGetDTO.builder().startupName(startupUserModel.getName())
				.startupEmail(startupUserModel.getEmail()).startupPhone(startupUserModel.getPhone()).build();

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);
		if (startupApplicationModel != null) {
			StartupApplicationDTO startupApplicationDTO = StartupApplicationDTO.builder()
					.id(startupApplicationModel.getId()).incorporatedDate(startupApplicationModel.getIncorporateddate())
					.entityType(startupApplicationModel.getEntitytype())
					.startupStage(startupApplicationModel.getStartupstage()).sector(startupApplicationModel.getSector())
					.briefStartupDescription(startupApplicationModel.getBriefstartupdescription())
					.briefProblemStatement(startupApplicationModel.getBriefproblemstatement())
					.briefProposedSolution(startupApplicationModel.getBriefproposedsolution())
					.website(startupApplicationModel.getWebsite()).linkedIn(startupApplicationModel.getLinkedin())
					.city(startupApplicationModel.getCity()).state(startupApplicationModel.getState())
					.country(startupApplicationModel.getCountry()).uniqueDesc(startupApplicationModel.getUniquedesc())
					.fundProjection(startupApplicationModel.getFundprojection())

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
					.customerAcquisitionCost(startupApplicationModel.getCustomeracquisitioncost())
					.lifeTimeValue(startupApplicationModel.getLifetimevalue())

					.about(startupApplicationModel.getAbout()).noOfCustomers(startupApplicationModel.getNoofcustomers())
					.growthRate(startupApplicationModel.getGrowthrate())
					.majorAchievements(startupApplicationModel.getMajorachievements())
					.testimonial(startupApplicationModel.getTestimonial())

					.previousFundingRounds(startupApplicationModel.getPreviousfundingrounds())
					.fundingRequest(startupApplicationModel.getFundingrequest())

					.elevatorPitch(startupApplicationModel.getElevatorpitch())
					.videoPitchLink(startupApplicationModel.getVideopitchlink())
					.startupCategory(startupApplicationModel.getStartupcategory())

					.dpiitRegistered(startupApplicationModel.getDpiitregistered())
					.dpiitRegNumber(startupApplicationModel.getDpiitregnumber())
					.certificateNumber(startupApplicationModel.getCertificatenumber())
					.address(startupApplicationModel.getAddress()).pincode(startupApplicationModel.getPincode())
					.uniqueness(startupApplicationModel.getUniqueness())
					.annualRevenue(startupApplicationModel.getAnnualrevenue())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc()).build();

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

			if (startupApplicationModel.getDpiitregistered() != null
					&& startupApplicationModel.getDpiitregistered() == true) {
				if (startupApplicationModel.getDpiitcertificatename() != null
						&& !startupApplicationModel.getDpiitcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getDpiitcertificatename();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupApplicationDTO.setDpiitCertificateName(preSignedFileUrl);
						startupApplicationDTO.setDpiitCertificate("somevalue".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}
			List<StartupFundHistoryDTO> startupFundHistoryDTOList = new ArrayList<StartupFundHistoryDTO>();
			List<StartupFundingProgramsDTO> startupFundingProgramsDTOList = new ArrayList<StartupFundingProgramsDTO>();
			List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
				for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsList) {

					StartupFundingProgramsDTO startupFundingPrograms = StartupFundingProgramsDTO.builder()
							.id(startupFundingProgramsModel.getId()).type(startupFundingProgramsModel.getType())
							.partner(startupFundingProgramsModel.getPartner())
							.Program(startupFundingProgramsModel.getProgram()).build();

					startupFundingProgramsDTOList.add(startupFundingPrograms);
				}
				startupApplicationDTO.setStartupFundingPrograms(startupFundingProgramsDTOList);
			}

			List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
				for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {
					StartupFundHistoryDTO startupFundHistoryDTO = StartupFundHistoryDTO.builder()
							.id(startupFundHistoryModel.getId()).fundRaised(startupFundHistoryModel.getFundraised())
							.organisationName(startupFundHistoryModel.getOrganisationname())
							.instrumentType(startupFundHistoryModel.getInstrumenttype()).build();

					startupFundHistoryDTOList.add(startupFundHistoryDTO);
				}
				startupApplicationDTO.setFundHistory(startupFundHistoryDTOList);
			}

			List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupFoundersModel.getId()).name(startupFoundersModel.getName())
							.linkedIn(startupFoundersModel.getLinkedin()).brief(startupFoundersModel.getBrief())
							.email(startupFoundersModel.getEmail()).phone(startupFoundersModel.getPhone())
							.community(startupFoundersModel.getCommunity()).caste(startupFoundersModel.getCaste())
							.holdingSharegt50(startupFoundersModel.isHoldingsharegt50())
							.gender(startupFoundersModel.getGender())
							.aadharConcern(startupFoundersModel.isAadharconcern())
							.panNumber(startupFoundersModel.getPannumber())
							.panConcern(startupFoundersModel.isPanconcern())
							.aadhaarNumber(startupFoundersModel.getAadhaarnumber())
							.cumulativePercent(startupFoundersModel.getCumulativepercent())
							.casteOthers(startupFoundersModel.getCasteothers())
							.communityCertificateNo(startupFoundersModel.getCommunitycertificateno())
							.nri(startupFoundersModel.isNri()).passport(startupFoundersModel.getPassport()).build();

					if (startupFoundersModel.getCommunitycertificate() != null
							&& !startupFoundersModel.getCommunitycertificate().isEmpty()) {

						String fileName = startupFoundersModel.getCommunitycertificate();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setCommunityCertificateName(preSignedFileUrl);
							startupFoundersDTO.setCommunityCertificate("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					if (startupFoundersModel.getAadharcertificate() != null
							&& !startupFoundersModel.getAadharcertificate().isEmpty()) {

						String fileName = startupFoundersModel.getAadharcertificate();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setAadharCertificateName(preSignedFileUrl);
							startupFoundersDTO.setAadharCertificate("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					if (startupFoundersModel.getPandocname() != null
							&& !startupFoundersModel.getPandocname().isEmpty()) {

						String fileName = startupFoundersModel.getPandocname();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setPanDocName(preSignedFileUrl);
							startupFoundersDTO.setPanDoc("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					if (startupFoundersModel.getPassportdocname() != null
							&& !startupFoundersModel.getPassportdocname().isEmpty()) {

						String fileName = startupFoundersModel.getPassportdocname();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setPassportDocName(preSignedFileUrl);
							startupFoundersDTO.setPassportDoc("somevalue".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					startupFoundersDTOList.add(startupFoundersDTO);
				}
				startupApplicationDTO.setStartupFounders(startupFoundersDTOList);
			}

			List<StartupFoundersDTO> startupFounderDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupAdvisoriesModel> startupAdvisoriesModelList = startupAdvisoriesRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
				for (StartupAdvisoriesModel startupAdvisoriesModel : startupAdvisoriesModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupAdvisoriesModel.getId()).name(startupAdvisoriesModel.getName())
							.linkedIn(startupAdvisoriesModel.getLinkedin()).build();

					startupFounderDTOList.add(startupFoundersDTO);
				}
				startupApplicationDTO.setStartupAdvisories(startupFounderDTOList);
			}

			List<StartupSupportOrganisationDTO> organizationalSupportDTOlist = new ArrayList<StartupSupportOrganisationDTO>();
			List<StartupOrganizationalSupportModel> startupOrganizationalSupportList = startupSupportOrganisationRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
				for (StartupOrganizationalSupportModel startupOrganizationalSupport : startupOrganizationalSupportList) {
					StartupSupportOrganisationDTO startupSupportOrganisationDTO = StartupSupportOrganisationDTO
							.builder().id(startupOrganizationalSupport.getId())
							.natureOfSupport(startupOrganizationalSupport.getNatureofsupport())
							.organisationName(startupOrganizationalSupport.getOrganisationname()).build();

					organizationalSupportDTOlist.add(startupSupportOrganisationDTO);
				}
				startupApplicationDTO.setOrganizationalSupport(organizationalSupportDTOlist);
			}
			List<StartupProductsDTO> StartupProductsDTOList = new ArrayList<StartupProductsDTO>();
			List<StartupProductsModel> startupProductsModelList = startupProductsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
				for (StartupProductsModel startupProductsModel : startupProductsModelList) {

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
			List<StartupTractionsModel> startupTractionsList = startupTractionsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupTractionsList != null && startupTractionsList.size() > 0) {
				for (StartupTractionsModel startupTractionsModel : startupTractionsList) {

					StartupTractionsDTO startupTractionsDTO = StartupTractionsDTO.builder()
							.id(startupTractionsModel.getId()).type(startupTractionsModel.getType())
							.name(startupTractionsModel.getName()).build();

					startupTractionsDTOList.add(startupTractionsDTO);
				}
				startupApplicationDTO.setTractions(startupTractionsDTOList);
			}

			List<StartupFundDetailsDTO> StartupFundDetailsDTOList = new ArrayList<StartupFundDetailsDTO>();
			List<StartupFundDetailsModel> startupFundDetailsList = startupFundDetailsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
				for (StartupFundDetailsModel sartupFundDetailsModel : startupFundDetailsList) {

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

			UserFavModel userFavModel = userFavRepository.findByUseridAndActiveAndTypeContains(id, true, "TANFUND");
			if (userFavModel != null) {
				startupApplicationDTO.setFav(userFavModel.isFav());
				startupApplicationDTO.setComments(userFavModel.getComments());
			}
			startupGetDTO.setApplicationForm(startupApplicationDTO);
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(long startupid, long investorid) {
		StartupQuestionsListDTO startupQuestionsListDTO = new StartupQuestionsListDTO();

		List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
				.findByPartneridAndActiveOrderById(investorid, true);
		if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
			List<StartupRoundsDTO> startupRoundsList = new ArrayList<StartupRoundsDTO>();
			double roundAvgScore = 0;
			for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
				StartupRoundsDTO startupRoundsDTO = new StartupRoundsDTO();
				startupRoundsDTO.setRoundName(panelRoundsModel.getName());
				startupRoundsDTO.setPanelRoundId(panelRoundsModel.getId());
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByPanelroundsidAndStartupidAndActive(panelRoundsModel.getId(), startupid, true);
				if (startupPanelRoundModel != null) {

					Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true, investorid);
					int round = 0;
					if (panelRoundId == startupPanelRoundModel.getPanelroundsid()) {
						round = 1;
					} else {
						panelRoundId = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
						if (panelRoundId == startupPanelRoundModel.getPanelroundsid()) {
							round = 2;
						} else {
							round = 3;
						}
					}
					startupRoundsDTO.setRoundNo(round);
					startupRoundsDTO.setId(startupPanelRoundModel.getId());
					startupRoundsDTO.setRemarks(startupPanelRoundModel.getRemarks());
					startupRoundsDTO.setStatus(startupPanelRoundModel.getStatus());

					List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
							.findByPanelroundsidAndActiveOrderById(panelRoundsModel.getId(), true);
					if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
						for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
							List<StartupPanelRoundJuryModel> startupPanelRoundJuryModelList = startupPanelRoundJuryRepository
									.findByPanelroundjuryidAndActive(panelRoundJuryModel.getId(), true);
							if (startupPanelRoundJuryModelList != null && startupPanelRoundJuryModelList.size() > 0) {
								for (StartupPanelRoundJuryModel startupPanelRoundJuryModel : startupPanelRoundJuryModelList) {
									startupRoundsDTO.setPanelRoundJuryStatus(startupPanelRoundJuryModel.getStatus());
								}
							}
						}
					}

					List<StartupJuryModel> startupJuryModelList = startupJuryRepository
							.findByStartupidAndPartneridAndActive(startupPanelRoundModel.getStartupid(), investorid,
									true);

					List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
							.findByPanelroundsidAndActive(panelRoundsModel.getId(), true);

					if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
						List<StartupQuestionsDTO> startupQuestionsDTOList = new ArrayList<StartupQuestionsDTO>();
						int questionsAvgScore = 0;
						for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

							StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
									.findByStartupidAndPanelroundquestionsidAndActive(
											startupPanelRoundModel.getStartupid(), panelRoundQuestionsModel.getId(),
											true);
							StartupQuestionsDTO startupQuestionsDTO = new StartupQuestionsDTO();
							startupQuestionsDTO.setId(startupPanelRoundQuestionsModel.getId());
							startupQuestionsDTO.setQuestion(panelRoundQuestionsModel.getQuestion());
							startupQuestionsDTO.setQuestionType(panelRoundQuestionsModel.getQuestionType());
							startupQuestionsDTO.setScore(startupPanelRoundQuestionsModel.getScore());
							startupQuestionsDTO.setAnswer(startupPanelRoundQuestionsModel.getAnswer());
							startupQuestionsDTOList.add(startupQuestionsDTO);
							questionsAvgScore = questionsAvgScore + startupPanelRoundQuestionsModel.getScore();
						}

						if (questionsAvgScore > 0) {
							questionsAvgScore = questionsAvgScore / panelRoundQuestionsModelList.size();
						}
						startupRoundsDTO.setStartupQuestions(startupQuestionsDTOList);
						startupRoundsDTO.setAvgScore(questionsAvgScore);
					}

					if (startupJuryModelList != null && startupJuryModelList.size() > 0) {
						int juryAvgScore = 0;
						List<JuryRoundsDTO> juryRoundsDTOList = new ArrayList<JuryRoundsDTO>();
						for (StartupJuryModel startupJuryModel : startupJuryModelList) {
							JuryRoundsDTO juryRoundsDTO = new JuryRoundsDTO();
							juryRoundsDTO.setName(startupJuryModel.getJuryname());
							juryRoundsDTO.setMentorTheStartup(startupJuryModel.getMentorthestartup());
							juryRoundsDTO.setRecommended(startupJuryModel.getRecommend());

							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(startupJuryModel.getJuryid(),
											panelRoundsModel.getId(), true);
							if (panelRoundJuryModel != null) {
								StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
										.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(),
												startupJuryModel.getStartupid(), true);
								if (startupPanelRoundJuryModel != null) {
									juryRoundsDTO.setStatus(startupPanelRoundJuryModel.getStatus());
									juryRoundsDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
									juryRoundsDTO.setSuggestions(startupPanelRoundJuryModel.getSuggestions() != null
											? Arrays.asList(startupPanelRoundJuryModel.getSuggestions().split("#"))
											: null);
								}
							}

							List<StartupQuestionsDTO> startupQuestionsDTOList = new ArrayList<StartupQuestionsDTO>();
							if (panelRoundJuryModel != null && panelRoundQuestionsModelList != null
									&& panelRoundQuestionsModelList.size() > 0) {
								int questionsAvgScore = 0;
								for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

									PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
											.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
													panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(),
													true);
									if (panelRoundQuestionsJuryModel != null) {

										StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
												.findByPanelroundquestionsjuryidAndStartupidAndActive(
														panelRoundQuestionsJuryModel.getId(),
														startupPanelRoundModel.getStartupid(), true);

										if (startupPanelRoundQuestionsJuryModel != null) {
											StartupQuestionsDTO startupQuestionsDTO = new StartupQuestionsDTO();
											startupQuestionsDTO.setQuestion(panelRoundQuestionsModel.getQuestion());
											startupQuestionsDTO
													.setQuestionType(panelRoundQuestionsModel.getQuestionType());
											startupQuestionsDTO
													.setScore(startupPanelRoundQuestionsJuryModel.getScore());
											startupQuestionsDTO
													.setAnswer(startupPanelRoundQuestionsJuryModel.getAnswer());
											startupQuestionsDTO
													.setRemarks(startupPanelRoundQuestionsJuryModel.getRemarks());
											startupQuestionsDTOList.add(startupQuestionsDTO);
											questionsAvgScore = questionsAvgScore
													+ startupPanelRoundQuestionsJuryModel.getScore();
										}
									}
								}
								if (questionsAvgScore > 0) {
									questionsAvgScore = questionsAvgScore / panelRoundQuestionsModelList.size();
								}
								juryRoundsDTO.setScore(questionsAvgScore);
								juryRoundsDTO.setStartupQuestions(startupQuestionsDTOList);
							}
							if (startupQuestionsDTOList.size() > 0) {
								juryRoundsDTOList.add(juryRoundsDTO);
								juryAvgScore = juryAvgScore + juryRoundsDTO.getScore();
							}
						}
						startupRoundsDTO.setJury(juryRoundsDTOList);
						if (juryAvgScore > 0) {
							juryAvgScore = juryAvgScore / startupJuryModelList.size();
						}
						startupRoundsDTO.setAvgScore(juryAvgScore);
					}
					startupRoundsList.add(startupRoundsDTO);
					roundAvgScore = roundAvgScore + startupRoundsDTO.getAvgScore();
				}
			}
			if (roundAvgScore > 0) {
				roundAvgScore = roundAvgScore / panelRoundsModelList.size();
			}
			startupQuestionsListDTO.setFinalscore(roundAvgScore);
			startupQuestionsListDTO.setStartupRounds(startupRoundsList);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		startupQuestionsListDTO.setResponse(response);

		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> previouslist(StartupListDTO startupListDTO, HttpServletResponse response) {
		VersionAndTablesMappingModel versionAndTablesMappingApplication = versionAndTableMappingRepository
				.findByTypeEqualsAndFundingprogramversionconfigidAndActive("startupapplicationtanseed",
						startupListDTO.getFundVersionId(), true);

		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize());
		} else {
			paging = PageRequest.of(0, 25);
		}

		if (versionAndTablesMappingApplication != null) {
			String tablename = versionAndTablesMappingApplication.getTablename();
			String query = "";

			List<StartupDTO> startupDTOList = new ArrayList<>();

			if (startupListDTO.isCohorts()) {
				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					query = "SELECT users.id, users.email, users.\"name\", users.phone, "
							+ "users.email, startupapplication.city, startupapplication.sector " + "FROM users "
							+ "JOIN startupfundrecieved startupfundrecieved ON startupfundrecieved.startupid = users.id "
							+ "JOIN " + tablename + " startupapplication ON users.id = startupapplication.userid "
							+ "WHERE users.active = true AND startupfundrecieved.active = true "
							+ "AND startupfundrecieved.fundingprogramversionconfigid = "
							+ startupListDTO.getFundVersionId() + " " + "AND LOWER(users.name) LIKE '"
							+ startupListDTO.getSearchString() + "%'" + " AND startupapplication.active = true"
							+ " LIMIT " + paging.getPageSize() + " OFFSET " + paging.getOffset();
				} else {
					query = "SELECT users.id, users.email, users.\"name\", users.phone, "
							+ "users.email, startupapplication.city, startupapplication.sector " + "FROM users "
							+ "JOIN startupfundrecieved startupfundrecieved ON startupfundrecieved.startupid = users.id "
							+ "JOIN " + tablename + " startupapplication ON users.id = startupapplication.userid "
							+ "WHERE users.active = true AND startupfundrecieved.active = true "
							+ "AND startupfundrecieved.fundingprogramversionconfigid = "
							+ startupListDTO.getFundVersionId() + " " + "AND startupapplication.active = true"
							+ " LIMIT " + paging.getPageSize() + " OFFSET " + paging.getOffset();
				}
			} else {
				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					query = "SELECT users.id, users.email, users.\"name\", users.phone, "
							+ "users.email, startupapplication.city, startupapplication.sector " + "FROM users "
							+ "JOIN " + tablename + " startupapplication ON users.id = startupapplication.userid "
							+ "WHERE users.active = true " + "AND LOWER(users.name) LIKE '"
							+ startupListDTO.getSearchString() + "%'" + " AND startupapplication.active = true"
							+ " LIMIT " + paging.getPageSize() + " OFFSET " + paging.getOffset();
				} else {
					query = "SELECT users.id, users.email, users.\"name\", users.phone, "
							+ "users.email, startupapplication.city, startupapplication.sector " + "FROM users "
							+ "JOIN " + tablename + " startupapplication ON users.id = startupapplication.userid "
							+ "WHERE users.active = true " + "AND startupapplication.active = true" + " LIMIT "
							+ paging.getPageSize() + " OFFSET " + paging.getOffset();
				}
			}

			try {

				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query).getResultList();
				if (results != null && results.size() > 0) {
				}
				for (Object[] result : results) {
					StartupDTO startupDTO = new StartupDTO();
					startupDTO.setStartupId(((Number) result[0]).longValue()); // Ensure casting
					startupDTO.setEmail((String) result[1]);
					startupDTO.setStartupName((String) result[2]);
					startupDTO.setPhone((String) result[3]);
					startupDTO.setSector((String) result[4]);
					startupDTO.setCity((String) result[5]);
					StartupFundRecievedModel startupFundRecievedModel = startupFundRecievedRepository
							.findByStartupidAndFundingprogramversionconfigidAndActive(startupDTO.getStartupId(),
									startupListDTO.getFundVersionId(), true);
					if (startupFundRecievedModel != null) {
						startupDTO.setCohorts(true);
					}
					startupDTOList.add(startupDTO);

				}
				startupListDTO.setCount(results.size());

			} catch (NoResultException e) {
				logger.info("No results found for the query");
			} catch (Exception e) {
				logger.warn("Error fetching data", e);
			}

			// If download is requested for all results, export the data
			if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("All")
					&& startupListDTO != null && startupListDTO.getListSize() > 0) {
				exportTanseedImpl.exportTanseedEmail(startupDTOList, startupListDTO.getEmail());
			}

			// Set the result into the response DTO
			startupListDTO.setStartups(startupDTOList);
		}

		// Return the response with the populated startup list DTO
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> previouslistV2(StartupListDTO startupListDTO, HttpServletResponse response) {
		VersionAndTablesMappingModel versionAndTablesMappingApplication = versionAndTableMappingRepository
				.findByTypeEqualsAndFundingprogramversionconfigidAndActive("startupapplicationtanseed",
						startupListDTO.getFundVersionId(), true);

		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize());
		} else {
			paging = PageRequest.of(0, 25);
		}

		if (versionAndTablesMappingApplication != null) {
			String tablename = versionAndTablesMappingApplication.getTablename();
			String query = "";

			List<StartupDTO> startupDTOList = new ArrayList<>();
			int totalPages = 0;
			if (startupListDTO.isCohorts()) {
				query = "SELECT users.id, users.email, users.\"name\", users.phone, "
						+ "startupapplication.city, startupapplication.sector, " + "COUNT(*) OVER() AS total_count "
						+ "FROM users "
						+ "JOIN startupfundrecieved startupfundrecieved ON startupfundrecieved.startupid = users.id "
						+ "JOIN " + tablename + " startupapplication ON users.id = startupapplication.userid "
						+ "WHERE users.active = true " + "AND startupfundrecieved.active = true "
						+ "AND startupfundrecieved.fundingprogramversionconfigid = " + startupListDTO.getFundVersionId()
						+ " " + "AND startupapplication.active = true "
						+ "AND startupapplication.accepttanseedterms = true ";

				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					query += "AND LOWER(users.\"name\") LIKE '" + startupListDTO.getSearchString().toLowerCase()
							+ "%' ";
				}

				query += "LIMIT " + paging.getPageSize() + " OFFSET " + paging.getOffset();
			} else {
				query = "SELECT users.id, users.email, users.\"name\", users.phone, "
						+ "startupapplication.city, startupapplication.sector, " + "COUNT(*) OVER() AS total_count "
						+ "FROM users " + "JOIN " + tablename
						+ " startupapplication ON users.id = startupapplication.userid " + "WHERE users.active = true "
						+ "AND startupapplication.active = true " + "AND startupapplication.accepttanseedterms = true ";

				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					query += "AND LOWER(users.\"name\") LIKE '" + startupListDTO.getSearchString().toLowerCase()
							+ "%' ";
				}

				query += "LIMIT " + paging.getPageSize() + " OFFSET " + paging.getOffset();
			}

			try {

				@SuppressWarnings("unchecked")
				List<Object[]> results = (List<Object[]>) entityManager.createNativeQuery(query).getResultList();
				if (results != null && results.size() > 0) {
				}
				long totalCountNumber = 0;

				for (int i = 0; i < results.size(); i++) {
					Object[] result = results.get(i);
					StartupDTO startupDTO = new StartupDTO();
					startupDTO.setStartupId(((Number) result[0]).longValue()); // cast to Number then long
					startupDTO.setEmail((String) result[1]);
					startupDTO.setStartupName((String) result[2]);
					startupDTO.setPhone((String) result[3]);
					startupDTO.setSector((String) result[4]);
					startupDTO.setCity((String) result[5]);

					if (i == 0) { // get totalCountNumber only once
						totalCountNumber = ((Number) result[6]).longValue();
					}

					StartupFundRecievedModel startupFundRecievedModel = startupFundRecievedRepository
							.findByStartupidAndFundingprogramversionconfigidAndActive(startupDTO.getStartupId(),
									startupListDTO.getFundVersionId(), true);

					if (startupFundRecievedModel != null) {
						startupDTO.setCohorts(true);
					}

					startupDTOList.add(startupDTO);
				}

				// Then calculate total pages
				totalPages = (int) Math.ceil((double) totalCountNumber / paging.getPageSize());
				startupListDTO.setCount(totalCountNumber);
				startupListDTO.setTotalPages(totalPages);

				// startupListDTO.setCount(results.size());

			} catch (NoResultException e) {
				logger.info("No results found for the query");
			} catch (Exception e) {
				logger.warn("Error fetching data", e);
			}

			// If download is requested for all results, export the data
			if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("All")
					&& startupListDTO != null && startupListDTO.getListSize() > 0) {
				exportTanseedImpl.exportTanseedEmail(startupDTOList, startupListDTO.getEmail());
			}

			// Set the result into the response DTO
			startupListDTO.setStartups(startupDTOList);
		}

		// Return the response with the populated startup list DTO
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> startupsFundRecievedList(StartupListDTO startupListDTO,
			HttpServletResponse response) {

		try {
			List<StartupDTO> startupDTOList = new ArrayList<>();
			Page<StartupFundRecievedModel> startupFundRecievedPageList = null;
			Pageable paging = null;

			if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
				paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize());
			} else {
				paging = PageRequest.of(0, 25);
			}

			Specification<StartupFundRecievedModel> combinedSpec = null;
			Specification<StartupFundRecievedModel> searchStringSpec = null;
			Specification<StartupFundRecievedModel> fundVersionIdSpec = null;

			Specification<StartupFundRecievedModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
					.equal(root.get("active"), true);

			if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
				searchStringSpec = (root, query, criteriaBuilder) -> {
					Subquery<String> subquery = query.subquery(String.class);
					Root<UserModel> subUser = subquery.from(UserModel.class);
					subquery.select(subUser.get("id"))
							.where(criteriaBuilder.and(
									criteriaBuilder.like(criteriaBuilder.lower(subUser.get("name")),
											"%" + startupListDTO.getSearchString().toLowerCase() + "%"),
									criteriaBuilder.equal(subUser.get("active"), true)));
					return criteriaBuilder.in(root.get("startupid")).value(subquery);
				};
			}

			if (startupListDTO.getFundVersionId() > 0) {
				fundVersionIdSpec = (root, query, criteriaBuilder) -> criteriaBuilder
						.equal(root.get("fundingprogramversionconfigid"), startupListDTO.getFundVersionId());
			} else {
				if (startupListDTO.getFundId() > 0) {

					fundVersionIdSpec = (root, query, criteriaBuilder) -> {
						Subquery<String> subquery = query.subquery(String.class);
						Root<FundingProgramVersionConfigModel> subUser = subquery
								.from(FundingProgramVersionConfigModel.class);
						subquery.select(subUser.get("id"))
								.where(criteriaBuilder.and(
										criteriaBuilder.equal(subUser.get("fundingprogramconfigid"),
												startupListDTO.getFundId()),
										criteriaBuilder.equal(subUser.get("active"), true)));
						return criteriaBuilder.in(root.get("fundingprogramversionconfigid")).value(subquery);
					};
				}
			}
			combinedSpec = Specification.where(activeSpec).and(searchStringSpec).and(fundVersionIdSpec);

			startupFundRecievedPageList = startupFundRecievedRepository.findAll(combinedSpec, paging);

			if (startupFundRecievedPageList != null && startupFundRecievedPageList.getContent() != null
					&& startupFundRecievedPageList.getContent().size() > 0) {

				startupDTOList = startupFundRecievedPageList.getContent().stream()
						.map(model -> constructStartupFundRecievedModel(model)).collect(Collectors.toList());

				if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("All")) {
					exportTanseedImpl.exportTanseedEmail(startupDTOList, startupListDTO.getEmail());
				} else if (startupListDTO.getDownload() != null && !startupListDTO.getDownload().isEmpty()) {
					ExcelActivityModel excelActivityModel = new ExcelActivityModel();
					UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
					excelActivityModel.setUserid(userModel.getId());
					excelActivityModel.setExcel("startupsFundRecievedList");
					excelActivityModel.setDownloadedtime(ZonedDateTime.now());
					excelActivityRepository.save(excelActivityModel);

					exportTanseedImpl.exportTanseed(startupDTOList, response);
				} else {
					startupListDTO.setCount(startupFundRecievedPageList.getTotalElements());
					startupListDTO.setTotalPages(startupFundRecievedPageList.getTotalPages());
					startupListDTO.setStartups(startupDTOList);
				}
			}
			startupListDTO.setStartups(startupDTOList);

			ResponseDTO responseDTO = new ResponseDTO();
			responseDTO.setResponseStatus("Success");
			startupListDTO.setResponse(responseDTO);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	private StartupDTO constructStartupFundRecievedModel(StartupFundRecievedModel startupFundRecievedModel) {

		StartupDTO startupDTO = new StartupDTO();
		UserModel userModel = userRepository.findByIdAndActive(startupFundRecievedModel.getStartupid(), true);
		if (userModel != null) {

			String fundName = fundingProgramVersionConfigRepository.getFundName(true,
					startupFundRecievedModel.getFundingprogramversionconfigid()) + " "
					+ fundingProgramVersionConfigRepository.getVersion(true,
							startupFundRecievedModel.getFundingprogramversionconfigid());
			startupDTO = StartupDTO.builder().startupId(startupFundRecievedModel.getStartupid())
					.startupName(userModel.getName()).fund(fundName).email(userModel.getEmail())
					.phone(userModel.getPhone()).build();

			StartupApplicationTanseedModel startupApplication = startupApplicationTanseedRepository
					.findByUserid(userModel.getId());
			if (startupApplication != null) {
				startupDTO.setSector(startupApplication.getSector());
				startupDTO.setCity(startupApplication.getCity());
			}
		}
		return startupDTO;
	}

	public ResponseEntity<StartupEcoListDTO> startupsFundRecievedListForEcosystem(StartupEcoListDTO startupEcoListDTO) {

		List<StartupEcoDTO> startupEcoDTOList = new ArrayList<>();
		Page<StartupFundRecievedModel> startupFundRecievedPageList = null;
		Pageable paging = null;

		if (startupEcoListDTO.getPageNumber() > 0 && startupEcoListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupEcoListDTO.getPageNumber() - 1, startupEcoListDTO.getListSize(),
					Sort.by("createdtimestamp").descending());
		} else {
			paging = PageRequest.of(0, 25, Sort.by("createdtimestamp").descending());
		}

		if (startupEcoListDTO.getFundId() > 0) {
			if (startupEcoListDTO.getFundVersionId() > 0) {
				startupFundRecievedPageList = startupFundRecievedRepository
						.findByFundingprogramversionconfigidAndActive(startupEcoListDTO.getFundVersionId(), true,
								paging);
			} else {
				List<Long> fundVersionIdList = fundingProgramVersionConfigRepository.getByPartner(true,
						startupEcoListDTO.getFundId());
				if (fundVersionIdList != null) {
					startupFundRecievedPageList = startupFundRecievedRepository
							.findByFundingprogramversionconfigidInAndActive(fundVersionIdList, true, paging);
				}
			}
		} else {
			startupFundRecievedPageList = startupFundRecievedRepository.findByActive(true, paging);
		}

		if (startupFundRecievedPageList != null && startupFundRecievedPageList.getContent() != null
				&& startupFundRecievedPageList.getContent().size() > 0) {

			startupEcoDTOList = startupFundRecievedPageList.getContent().stream()
					.map(model -> constructStartupFundReceivedEcoModel(model)).collect(Collectors.toList());

			if (startupEcoDTOList != null && startupEcoDTOList.size() > 0) {
				startupEcoListDTO.setCount(startupFundRecievedPageList.getTotalElements());
				startupEcoListDTO.setTotalPages(startupFundRecievedPageList.getTotalPages());
				startupEcoListDTO.setStartupFundReceived(startupEcoDTOList);
			} else {
				startupEcoListDTO.setStartupFundReceived(startupEcoDTOList);
			}
		} else {
			startupEcoListDTO.setStartupFundReceived(startupEcoDTOList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupEcoListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupEcoListDTO>(startupEcoListDTO, HttpStatus.OK);
	}

	private StartupEcoDTO constructStartupFundReceivedEcoModel(StartupFundRecievedModel startupFundRecievedModel) {

		StartupEcoDTO startupEcoDTO = new StartupEcoDTO();
		UserModel userModel = userRepository.findByIdAndActive(startupFundRecievedModel.getStartupid(), true);
		if (userModel != null) {
			startupEcoDTO.setStartupName(userModel.getName());
			if (userModel.getRoleid() == 4) {
				StartupApplicationTanseedDynamicModel startupApplicationModel = new StartupApplicationTanseedDynamicModel();
				VersionAndTablesMappingModel versionAndTablesMappingApplication = versionAndTableMappingRepository
						.findByTypeEqualsAndFundingprogramversionconfigidAndActive("startupapplicationtanseed",
								startupFundRecievedModel.getFundingprogramversionconfigid(), true);
				if (versionAndTablesMappingApplication != null
						&& versionAndTablesMappingApplication.getType().equals("startupapplicationtanseed")) {
					startupApplicationModel = contructstartupApplicationTanseedDynamicModel(
							versionAndTablesMappingApplication, startupFundRecievedModel.getStartupid());
				}
				if (startupApplicationModel != null) {
					if (startupApplicationModel.getStartuplogoname() != null
							&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

						String fileName = startupApplicationModel.getStartuplogoname();
						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupEcoDTO.setLogo(preSignedFileUrl);
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
				}
			}

			UserProfileModel userProfile = userProfileRepository.findByUserid(userModel.getId());
			if (userProfile != null) {
				if (userProfile.getOrganizationlogo() != null && !userProfile.getOrganizationlogo().isEmpty()) {
					String fileName = userProfile.getOrganizationlogo();
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupEcoDTO.setLogo(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}
		}
		return startupEcoDTO;
	}

	private StartupApplicationTanseedDynamicModel contructstartupApplicationTanseedDynamicModel(
			VersionAndTablesMappingModel versionAndTablesMappingApplication, long startupId) {
		String tablename = versionAndTablesMappingApplication.getTablename();
		StartupApplicationTanseedDynamicModel startupApplicationTanseedDynamicModel = null;
		if (versionAndTablesMappingApplication.getType().equals("startupapplicationtanseed")) {
			String query = "SELECT id, userid, startuplogoname FROM " + tablename
					+ " WHERE active = true AND userid = :startupId";
			try {
				Object[] result = (Object[]) entityManager.createNativeQuery(query).setParameter("startupId", startupId)
						.getSingleResult();

				startupApplicationTanseedDynamicModel = new StartupApplicationTanseedDynamicModel();
				startupApplicationTanseedDynamicModel.setId((Long) result[0]);
				startupApplicationTanseedDynamicModel.setUserid((Long) result[1]);
				startupApplicationTanseedDynamicModel.setStartuplogoname((String) result[2]);
				return startupApplicationTanseedDynamicModel;
			} catch (NoResultException e) {
				return null;
			} catch (Exception e) {
				logger.warn("Error fetching data", e);
			}

		}

		return startupApplicationTanseedDynamicModel;

	}

	public ResponseEntity<StartupEcoListDTO> investorProfileForEcosystem(StartupEcoListDTO startupEcoListDTO) {

		List<StartupEcoDTO> startupEcoDTOList = new ArrayList<>();
		Page<UserModel> userModelPageList = null;
		Pageable paging = null;

		if (startupEcoListDTO.getPageNumber() > 0 && startupEcoListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupEcoListDTO.getPageNumber() - 1, startupEcoListDTO.getListSize(),
					Sort.by("createdtimestamp").descending());
		} else {
			paging = PageRequest.of(0, 25, Sort.by("createdtimestamp").descending());
		}

		userModelPageList = userRepository.findByRoleidAndActive(5, true, paging);

		if (userModelPageList != null && userModelPageList.getContent() != null
				&& userModelPageList.getContent().size() > 0) {

			startupEcoDTOList = userModelPageList.getContent().stream().map(model -> constructStartupEcoModel(model))
					.collect(Collectors.toList());

			if (startupEcoDTOList != null && startupEcoDTOList.size() > 0) {
				startupEcoListDTO.setCount(userModelPageList.getTotalElements());
				startupEcoListDTO.setTotalPages(userModelPageList.getTotalPages());
				startupEcoListDTO.setStartupFundReceived(startupEcoDTOList);
			} else {
				startupEcoListDTO.setStartupFundReceived(startupEcoDTOList);
			}
		} else {
			startupEcoListDTO.setStartupFundReceived(startupEcoDTOList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupEcoListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupEcoListDTO>(startupEcoListDTO, HttpStatus.OK);
	}

	private StartupEcoDTO constructStartupEcoModel(UserModel userModel) {

		StartupEcoDTO startupEcoDTO = new StartupEcoDTO();
		startupEcoDTO.setStartupName(userModel.getName());

		UserProfileModel userProfile = userProfileRepository.findByUserid(userModel.getId());
		if (userProfile != null) {
			startupEcoDTO.setStartupName(userModel.getName());

			if (userProfile.getOrganizationlogo() != null && !userProfile.getOrganizationlogo().isEmpty()) {
				String fileName = userProfile.getOrganizationlogo();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupEcoDTO.setLogo(preSignedFileUrl);
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
		}
		return startupEcoDTO;
	}

	public ResponseEntity<FundingProgramListDTO> fundList() {
		FundingProgramListDTO fundingProgramListDTO = new FundingProgramListDTO();

		List<String> fundsToDisplay = generalConfigUtil.tanseedFund();
		List<FundingProgramConfigModel> FundingProgramConfigModelList = fundingProgramConfigRepository
				.findByPartnerInAndActive(fundsToDisplay, true);
		List<FundingProgramDTO> fundingProgramsList = new ArrayList<FundingProgramDTO>();
		if (FundingProgramConfigModelList != null && FundingProgramConfigModelList.size() > 0) {
			for (FundingProgramConfigModel fundingProgramConfigModel : FundingProgramConfigModelList) {
				FundingProgramDTO fundingProgramDTO = new FundingProgramDTO();
				fundingProgramDTO.setId(fundingProgramConfigModel.getId());
				fundingProgramDTO.setFund(fundingProgramConfigModel.getPartner());
				fundingProgramsList.add(fundingProgramDTO);
			}
			fundingProgramListDTO.setFundingPrograms(fundingProgramsList);
		}
		return new ResponseEntity<FundingProgramListDTO>(fundingProgramListDTO, HttpStatus.OK);
	}

	public ResponseEntity<FundingProgramListDTO> fundVersionList(long id) {
		FundingProgramListDTO fundingProgramListDTO = new FundingProgramListDTO();

		List<FundingProgramVersionConfigModel> fundingProgramVersionConfigModelList = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveOrderByVersionDesc(id, true);
		if (fundingProgramVersionConfigModelList != null && fundingProgramVersionConfigModelList.size() > 0) {
			List<FundingProgramDTO> fundingProgramsList = new ArrayList<FundingProgramDTO>();
			for (FundingProgramVersionConfigModel fundingProgramVersionConfigModel : fundingProgramVersionConfigModelList) {
				if (!fundingProgramVersionConfigModel.getVersion().equals("6.0")) {
					FundingProgramDTO fundingProgramDTO = new FundingProgramDTO();
					fundingProgramDTO.setId(fundingProgramVersionConfigModel.getId());
					fundingProgramDTO.setVersion(fundingProgramVersionConfigModel.getVersion());
					fundingProgramsList.add(fundingProgramDTO);
				}
			}
			fundingProgramListDTO.setFundingPrograms(fundingProgramsList);
		}
		return new ResponseEntity<FundingProgramListDTO>(fundingProgramListDTO, HttpStatus.OK);
	}

	public ResponseEntity<FundingProgramListDTO> fundVersionListV2(long id) {
		FundingProgramListDTO fundingProgramListDTO = new FundingProgramListDTO();

		List<FundingProgramVersionConfigModel> fundingProgramVersionConfigModelList = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveOrderByVersionDesc(id, true);
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(id);
		if (fundingProgramVersionConfigModelList != null && fundingProgramVersionConfigModelList.size() > 0) {
			List<FundingProgramDTO> fundingProgramsList = new ArrayList<FundingProgramDTO>();
			for (FundingProgramVersionConfigModel fundingProgramVersionConfigModel : fundingProgramVersionConfigModelList) {
				if (!(fundingProgramVersionConfigModel.getPriority() == maxPriority)) {
					FundingProgramDTO fundingProgramDTO = new FundingProgramDTO();
					fundingProgramDTO.setId(fundingProgramVersionConfigModel.getId());
					fundingProgramDTO.setVersion(fundingProgramVersionConfigModel.getVersion());
					fundingProgramsList.add(fundingProgramDTO);
				}
			}
			fundingProgramListDTO.setFundingPrograms(fundingProgramsList);
		}
		return new ResponseEntity<FundingProgramListDTO>(fundingProgramListDTO, HttpStatus.OK);
	}

	public ResponseEntity<NotificationTemplateDTO> notificationTemplateList(String template, String mode) {
		NotificationTemplateDTO notificationTemplateDTO = new NotificationTemplateDTO();

		List<NotificationTemplateModel> notificationTemplateModelList = notificationTemplateRepository
				.getTemplateList(mode, template, true);

		if (notificationTemplateModelList != null && notificationTemplateModelList.size() > 0) {
			List<NotificationTemplateDetailsDTO> notificationTemplateDetailsDTOList = new ArrayList<NotificationTemplateDetailsDTO>();
			for (NotificationTemplateModel notificationTemplateModel : notificationTemplateModelList) {
				NotificationTemplateDetailsDTO notificationTemplateDetailsDTO = NotificationTemplateDetailsDTO.builder()
						.name(notificationTemplateModel.getDisplayName())
						.subject(notificationTemplateModel.getSubject()).message(notificationTemplateModel.getMessage())
						.build();
				notificationTemplateDetailsDTOList.add(notificationTemplateDetailsDTO);
			}
			notificationTemplateDTO.setTemplates(notificationTemplateDetailsDTOList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		notificationTemplateDTO.setResponse(responseDTO);
		return new ResponseEntity<NotificationTemplateDTO>(notificationTemplateDTO, HttpStatus.OK);
	}

	public ResponseEntity<WorkflowActivitiyDTO> workflowActivityList(WorkflowActivitiyDTO workflowActivitiyDTO) {

		Pageable paging = null;
		if (workflowActivitiyDTO.getPageNumber() > 0 && workflowActivitiyDTO.getListSize() > 0) {
			paging = PageRequest.of(workflowActivitiyDTO.getPageNumber() - 1, workflowActivitiyDTO.getListSize(),
					Sort.by("createdtimestamp").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtimestamp").descending());
		}

		Page<WorkflowActivityModel> workflowActivityModelPage = workflowActivityRepository
				.findByStartupidAndActive(workflowActivitiyDTO.getStartupId(), true, paging);

		if (workflowActivityModelPage != null && workflowActivityModelPage.getContent() != null
				&& workflowActivityModelPage.getContent().size() > 0) {
			List<WorkflowActivityDetailsDTO> workflowActivitiyDetailsListDTO = new ArrayList<WorkflowActivityDetailsDTO>();
			for (WorkflowActivityModel workflowActivityModel : workflowActivityModelPage.getContent()) {
				WorkflowActivityDetailsDTO workflowActivityDetailsDTO = WorkflowActivityDetailsDTO.builder()
						.message(workflowActivityModel.getMessage()).activity(workflowActivityModel.getActivity())
						.time(workflowActivityModel.getTime()).build();
				workflowActivitiyDetailsListDTO.add(workflowActivityDetailsDTO);
			}
			workflowActivitiyDTO.setCount(workflowActivityModelPage.getTotalElements());
			workflowActivitiyDTO.setTotalPages(workflowActivityModelPage.getTotalPages());
			workflowActivitiyDTO.setActivity(workflowActivitiyDetailsListDTO);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		workflowActivitiyDTO.setResponse(responseDTO);

		return new ResponseEntity<WorkflowActivitiyDTO>(workflowActivitiyDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> emailSend(NotificationTemplateDetailsDTO notificationTemplateDetailsDTO) {

		if (notificationTemplateDetailsDTO.getStartupId() != null
				&& notificationTemplateDetailsDTO.getStartupId().size() > 0) {

			for (Long id : notificationTemplateDetailsDTO.getStartupId()) {
				UserModel startupUserModel = userRepository.findByIdAndActive(id, true);
				if (startupUserModel != null) {
					emailUtil.sendAdminCustomMail(id, startupUserModel.getName(), startupUserModel.getEmail(),
							notificationTemplateDetailsDTO.getSubject(), notificationTemplateDetailsDTO.getMessage());

					ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
					DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
					WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
							.createdby("Admin").time(zdt.format(dft)).startupid(id).activity("Email Sent by Admin")
							.createdtimestamp(zdt).message(notificationTemplateDetailsDTO.getMessage()).build();
					workflowActivityRepository.save(workflowActivityModel);
				}
			}

		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<UserPageDTO> startupsICList(UserPageDTO userPageDTO, HttpServletResponse response) {

		List<UserDTO> userDTOList = new ArrayList<>();
		Page<StartupApplicationModel> startupApplicationModelPageList = null;
		Pageable paging = null;

		if (userPageDTO.getPageNumber() > 0 && userPageDTO.getListSize() > 0) {
			paging = PageRequest.of(userPageDTO.getPageNumber() - 1, userPageDTO.getListSize());
		} else {
			paging = PageRequest.of(0, 25);
		}
		List<Long> userids = null;

		if (userPageDTO.getSearchString() != null && !userPageDTO.getSearchString().isEmpty()) {
			userids = userRepository.getUsersIdByActiveAndNameContainsIgnoreCase(true,
					userPageDTO.getSearchString().toLowerCase());
		}
		if (userPageDTO.getSectors() != null && !userPageDTO.getSectors().isEmpty()) {
			// with search string and sector
			if (userids != null && !userids.isEmpty()) {
				startupApplicationModelPageList = startupApplicationRepository
						.findByUseridInAndThroughinvestorconnectAndSectorInAndActive(userids, true,
								userPageDTO.getSectors(), true, paging);
			}
			// with sector ,without search string
			else {
				startupApplicationModelPageList = startupApplicationRepository
						.findBySectorInAndThroughinvestorconnectAndActive(userPageDTO.getSectors(), true, true, paging);
			}
		} else {
			// with search string ,without sector
			if (userids != null && !userids.isEmpty()) {
				startupApplicationModelPageList = startupApplicationRepository
						.findByUseridInAndThroughinvestorconnectAndActive(userids, true, true, paging);
			} else {
				// without both search string and sectors
				startupApplicationModelPageList = startupApplicationRepository
						.findByThroughinvestorconnectAndActive(true, true, paging);
			}
		}

		if (startupApplicationModelPageList != null && startupApplicationModelPageList.getContent() != null
				&& startupApplicationModelPageList.getContent().size() > 0) {
			userDTOList = startupApplicationModelPageList.getContent().stream()
					.map(model -> constructStartupApplicationModel(model)).collect(Collectors.toList());

			if (userPageDTO.getDownload() != null && userPageDTO.getDownload().equalsIgnoreCase("Yes")) {

				ExcelActivityModel excelActivityModel = new ExcelActivityModel();
				UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
				excelActivityModel.setUserid(userModel.getId());
				excelActivityModel.setExcel("startupsICList");
				excelActivityModel.setDownloadedtime(ZonedDateTime.now());
				excelActivityRepository.save(excelActivityModel);

				exportStartupsImpl.exportStartupsICList(userDTOList, response);
			} else {
				userPageDTO.setCount(startupApplicationModelPageList.getTotalElements());
				userPageDTO.setTotalPages(startupApplicationModelPageList.getTotalPages());
				userPageDTO.setResponseModelList(userDTOList);
			}
		}

		startupApplicationModelPageList = startupApplicationRepository.findByThroughinvestorconnectAndActive(true, true,
				paging);
		if (startupApplicationModelPageList != null && startupApplicationModelPageList.getContent() != null
				&& startupApplicationModelPageList.getContent().size() > 0) {
			List<Long> startupIds = startupApplicationModelPageList.getContent().stream()
					.map(model -> model.getUserid()).collect(Collectors.toList());
			userPageDTO
					.setTotalInvestorsAssigned(startupPartnerRepository.getInvestorCountByStartupId(startupIds, true));
			userPageDTO.setTotalStartupsAssigned(startupPartnerRepository.getStartupCountByStartupId(startupIds, true));
//			userPageDTO.setTotalStartups(startupIds.size());
			userPageDTO.setTotalStartups(startupApplicationModelPageList.getTotalElements());

		}

		return new ResponseEntity<UserPageDTO>(userPageDTO, HttpStatus.OK);
	}

	private UserDTO constructStartupApplicationModel(StartupApplicationModel startupApplicationModel) {
		UserDTO userDTO = UserDTO.builder().name(userRepository.getName(startupApplicationModel.getUserid(), true))
				.id(startupApplicationModel.getUserid()).sector(startupApplicationModel.getSector())
				.comments(startupApplicationModel.getRemarks()).build();

		List<String> partnerNames = startupPartnerRepository.getPartnerNamesByStartupid(true,
				startupApplicationModel.getUserid());
		if (partnerNames != null && !partnerNames.isEmpty()) {
			userDTO.setInvestmentCharacterstics(partnerNames);
		}

		if (startupApplicationModel.getPitchdeckname() != null
				&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
			userDTO.setPortfolio(startupApplicationModel.getPitchdeckname());
		}
		return userDTO;
	}

	public ResponseEntity<ResponseDTO> associateICStartups(StartupDTO startupDTO) {
		List<StartupPartnerModel> startupPartnerModelList = new ArrayList<>();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		Set<Long> startupIdList = new HashSet<Long>();
		Set<Long> partnerIdList = new HashSet<Long>();

		if (startupDTO.getStartupIds() != null && startupDTO.getPartnerOrInvestorIds() != null
				&& startupDTO.getStartupIds().size() > 0 && startupDTO.getPartnerOrInvestorIds().size() > 0) {
			for (Long startupid : startupDTO.getStartupIds()) {
				for (Long partnerid : startupDTO.getPartnerOrInvestorIds()) {
					StartupPartnerModel existingStartupPartner = startupPartnerRepository
							.findByPartnerorinvestoridAndStartupidAndActive(partnerid, startupid, true);
					if (existingStartupPartner == null && startupDTO.isAssociate()) {
						StartupPartnerModel startupPartnerModel = StartupPartnerModel.builder().id(0)
								.startupid(startupid).partnerorinvestorid(partnerid)
								.startupname(userRepository.getName(startupid, true)).fund("tanfund")
								.partnername(userRepository.getName(partnerid, true)).createdby(userModel.getName())
								.createdtimestamp(ZonedDateTime.now()).active(true).build();
						startupPartnerModelList.add(startupPartnerModel);
						startupIdList.add(startupid);
						partnerIdList.add(partnerid);
					} else if (existingStartupPartner != null && !startupDTO.isAssociate()) {
						existingStartupPartner.setActive(false);
						existingStartupPartner.setModifiedby(userModel.getName());
						existingStartupPartner.setModifiedtimestamp(ZonedDateTime.now());
						startupPartnerModelList.add(existingStartupPartner);
					}
				}
			}
			startupPartnerRepository.saveAll(startupPartnerModelList);
		}

		if (startupDTO.isAssociate() && partnerIdList.size() > 0 && startupIdList.size() > 0) {
			List<String> emailList = userRepository.getEmailListByIdList(new ArrayList<Long>(partnerIdList), true);

			XSSFWorkbook workbook = new XSSFWorkbook();
			XSSFSheet spreadsheet = workbook.createSheet("Startups");
			Row row = spreadsheet.createRow(0);

			CellStyle style = workbook.createCellStyle();
			XSSFFont font = workbook.createFont();
			font.setBold(true);
			font.setFontHeight(12);
			font.setColor(IndexedColors.BLUE1.getIndex());
			style.setFont(font);
			style.setAlignment(HorizontalAlignment.CENTER);
			style.setBorderBottom(BorderStyle.THIN);
			style.setBorderTop(BorderStyle.THIN);
			style.setBorderLeft(BorderStyle.THIN);
			style.setBorderRight(BorderStyle.THIN);
			style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
			style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
			style.setRightBorderColor(IndexedColors.BLACK.getIndex());
			style.setTopBorderColor(IndexedColors.BLACK.getIndex());

			createCell(row, 0, "Name", style, spreadsheet);
			createCell(row, 1, "PhoneNumber", style, spreadsheet);
			createCell(row, 2, "Email", style, spreadsheet);
			createCell(row, 3, "Sector", style, spreadsheet);
			createCell(row, 4, "Brief", style, spreadsheet);
			createCell(row, 5, "Remarks by Assigner", style, spreadsheet);

			style.setAlignment(HorizontalAlignment.LEFT);
			createCell(row, 6, "Pitchdeck", style, spreadsheet);

			CellStyle style2 = workbook.createCellStyle();
			XSSFFont font2 = workbook.createFont();
			font2.setFontHeight(10);
			style2.setFont(font2);
			style2.setAlignment(HorizontalAlignment.CENTER);
			style2.setBorderBottom(BorderStyle.THIN);
			style2.setBorderTop(BorderStyle.THIN);
			style2.setBorderLeft(BorderStyle.THIN);
			style2.setBorderRight(BorderStyle.THIN);

			int rowCount = 1;

			if (startupIdList != null && startupIdList.size() > 0) {
				for (long startupId : startupIdList) {

					int columnCount = 0;
					Row row2 = spreadsheet.createRow(rowCount++);

					StartupApplicationModel startupApplicationModel = startupApplicationRepository
							.findByUseridAndActive(startupId, true);
					if (startupApplicationModel != null) {

						UserModel startupUserModel = userRepository.findByIdAndActive(startupId, true);

						createCell(row2, columnCount++, "" + startupUserModel.getName(), style2, spreadsheet);
						createCell(row2, columnCount++, "" + startupUserModel.getPhone(), style2, spreadsheet);
						createCell(row2, columnCount++, "" + startupUserModel.getEmail(), style2, spreadsheet);
						createCell(row2, columnCount++, "" + startupApplicationModel.getSector(), style2, spreadsheet);
						createCell(row2, columnCount++, "" + startupApplicationModel.getBriefstartupdescription(),
								style2, spreadsheet);
						createCell(row2, columnCount++, "" + startupApplicationModel.getRemarks(), style2, spreadsheet);

						if (startupApplicationModel.getPitchdeckname() != null
								&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

							String fileName = startupApplicationModel.getPitchdeckname();

							String preSignedFileUrl = awsUtil.getpreSignedFile(144, fileName);
							if (!preSignedFileUrl.isEmpty()) {
								createCell(row2, columnCount++, "" + preSignedFileUrl, style2, spreadsheet);
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
					}
				}
			}

			for (int i = 0; i < row.getLastCellNum(); i++)
				workbook.getSheetAt(0).autoSizeColumn(i);

			emailUtil.sendInvestorConnectMail(userModel.getId(), workbook, emailList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDTO.setResponseDTO(responseDTO);

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	private void createCell(Row row, int columnCount, Object valueOfCell, CellStyle style, XSSFSheet spreadsheet) {
		spreadsheet.autoSizeColumn(columnCount);
		Cell cell = row.createCell(columnCount);
		if (valueOfCell == null) {
			cell.setCellValue("NA");
		} else {
			String val = "" + valueOfCell;
			if (val.isEmpty() || val.equalsIgnoreCase("null")) {
				val = "NA";
			}
			cell.setCellValue(val);
		}
		cell.setCellStyle(style);
	}

	public ResponseEntity<StartupListDTO> investorList(long startupid) {
		List<StartupPartnerModel> partners = startupPartnerRepository.findByStartupidAndActive(startupid, true);
		StartupListDTO startupListDTO = new StartupListDTO();
		List<StartupDTO> startupDTOList = new ArrayList<>();

		for (StartupPartnerModel partner : partners) {
			StartupDTO startupDTO = new StartupDTO();
			startupDTO.setStartupId(partner.getStartupid());
			startupDTO.setPartnerOrInvestorId(partner.getPartnerorinvestorid());
			startupDTO.setPartnerName(partner.getPartnername());
			startupDTOList.add(startupDTO);
		}

		startupListDTO.setStartups(startupDTOList);
		return ResponseEntity.ok(startupListDTO);
	}

	public List<String> districtGet() {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<String> districtList = partnerHubMappingRespository.getByUseridAndActive(userModel.getId(), true);

		if (districtList == null) {
			districtList = new ArrayList<String>();
		}
		return districtList;
	}

	public HubDistrictDTO hubGet() {

		HubDistrictDTO hubDistrictDTO = new HubDistrictDTO();

		List<UserModel> userModelList = userRepository.findByActiveAndRoleidOrderByName(true, 7);
		if (userModelList != null && userModelList.size() > 0) {
			List<String> hubList = new ArrayList<>();
			for (UserModel userModel : userModelList) {
				String hub = userModel.getName();
				hubList.add(hub);
			}
			hubDistrictDTO.setHubs(hubList);
		}
		return hubDistrictDTO;
	}

	public HubDistrictDTO hubDistrictsGet(String hub) {

		HubDistrictDTO hubDistrictDTO = new HubDistrictDTO();

		if (!hub.equalsIgnoreCase("ALL")) {
			List<UserModel> userModelList = userRepository.findByActiveAndRoleidOrderByName(true, 7);
			if (userModelList != null && userModelList.size() > 0) {
				List<String> hubDistrictList = new ArrayList<>();

				for (UserModel userModel : userModelList) {
					if (userModel.getName() != null && userModel.getName().equalsIgnoreCase(hub)) {
						hubDistrictList = partnerHubMappingRespository.getByUseridAndActive(userModel.getId(), true);
					}
				}
				hubDistrictDTO.setDistricts(hubDistrictList);
			}
		} else {
			List<String> allDistrictList = partnerHubMappingRespository.getByActive(true);
			hubDistrictDTO.setDistricts(allDistrictList);
		}
		return hubDistrictDTO;
	}

	public ResponseEntity<StartupListDTO> juriesAssociatedWithTanseed() {

		List<UserProfileModel> userProfileList = userProfileRepository
				.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
		List<Long> investorsIdList = userProfileList.stream().map(profileList -> profileList.getUserid())
				.collect(Collectors.toList());
		List<PartnerJuryModel> partnerJuryModelList = partnerJuryRepository
				.findByPartnerorinvestoridInAndActive(investorsIdList, true);

		List<TanseedNameListDTO> tanseedNameList = partnerJuryModelList.stream()
				.map(model -> TanseedNameListDTO.builder().id(model.getJuryid()).name(model.getJuryname()).build()) // Create
																													// DTO
																													// object
				.distinct() // Ensure distinctness based on 'juryid'
				.collect(Collectors.toList()); // Collect into a list

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		StartupListDTO startupListDTO = new StartupListDTO();
		startupListDTO.setTanseedAppliedDeatils(tanseedNameList);
		startupListDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> juriesAssociatedWithTanseedV2() {

		List<UserProfileModel> userProfileList = userProfileRepository
				.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
		List<Long> investorsIdList = userProfileList.stream().map(profileList -> profileList.getUserid())
				.collect(Collectors.toList());
		List<PartnerJuryModel> partnerJuryModelList = partnerJuryRepository
				.findByPartnerorinvestoridInAndActive(investorsIdList, true);

		List<TanseedNameListDTO> tanseedNameList = partnerJuryModelList.stream().map(model -> {
			TanseedNameListDTO tanseedNameListDTO = TanseedNameListDTO.builder().id(model.getJuryid())
					.name(model.getJuryname()).build();
			return tanseedNameListDTO;
		}).collect(Collectors.toList());

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		StartupListDTO startupListDTO = new StartupListDTO();
		startupListDTO.setTanseedAppliedDeatils(tanseedNameList);
		startupListDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<DashboardDTO> tanseedJuryDashboard(Long id) {

		DashboardDTO dashboardDTO = new DashboardDTO();

		Pageable paging = PageRequest.of(0, Integer.MAX_VALUE, Sort.by("id").ascending());

		UserModel userModel = userRepository.findByIdAndRoleidAndActive(id, 3, true);
		if (userModel != null) {
			List<Long> startupIdList = startupJuryRepository.getStartupidList(true, userModel.getId());
			if (startupIdList != null && startupIdList.size() > 0) {
				dashboardDTO.setTsa(startupIdList.size());

				List<UserProfileModel> userProfileList = userProfileRepository
						.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
				List<Long> investorsIdList = userProfileList.stream().map(profileList -> profileList.getUserid())
						.collect(Collectors.toList());

				long r1c = 0;
				long r1np = 0;
				long r2c = 0;
				long r2np = 0;
				long r3c = 0;
				long r3np = 0;

				for (Long investorid : investorsIdList) {
					Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true, investorid);
					PanelRoundJuryModel panelRoundJuryModel = new PanelRoundJuryModel();
					if (panelRoundId != null && panelRoundId > 0) {
						panelRoundJuryModel = panelRoundJuryRepository.findByJuryidAndPanelroundsidAndActive(id,
								panelRoundId, true);
					}
					if (panelRoundJuryModel != null) {
						if (panelRoundId != null && panelRoundId > 0) {
							Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r1c = r1c + startupPanelRoundJuryModelPage.getTotalElements();
							}

							startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus2(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r1np = r1np + startupPanelRoundJuryModelPage.getTotalElements();
							}
						}
					}

					Long panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						panelRoundJuryModel = panelRoundJuryRepository.findByJuryidAndPanelroundsidAndActive(id,
								panelRoundId2, true);
					}
					if (panelRoundJuryModel != null) {
						if (panelRoundId2 != null && panelRoundId2 > 0) {
							Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r2c = r2c + startupPanelRoundJuryModelPage.getTotalElements();
							}

							startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus2(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r2np = r2np + startupPanelRoundJuryModelPage.getTotalElements();
							}
						}
					}

					Long panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
					if (panelRoundId3 != null && panelRoundId3 > 0) {
						panelRoundJuryModel = panelRoundJuryRepository.findByJuryidAndPanelroundsidAndActive(id,
								panelRoundId3, true);
					}
					if (panelRoundJuryModel != null) {
						if (panelRoundId3 != null && panelRoundId3 > 0) {
							Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r3c = r3c + startupPanelRoundJuryModelPage.getTotalElements();
							}

							startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus2(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r3np = r3np + startupPanelRoundJuryModelPage.getTotalElements();
							}
						}
					}

				}

				dashboardDTO.setR1c(r1c);
				dashboardDTO.setR1np(r1np);
				dashboardDTO.setR2c(r2c);
				dashboardDTO.setR2np(r2np);
				dashboardDTO.setR3c(r3c);
				dashboardDTO.setR3np(r3np);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		dashboardDTO.setResponse(responseDTO);

		return new ResponseEntity<DashboardDTO>(dashboardDTO, HttpStatus.OK);
	}

	public ResponseEntity<DashboardDTO> tanseedJuryDashboardV2(Long id) {

		DashboardDTO dashboardDTO = new DashboardDTO();

		Pageable paging = PageRequest.of(0, Integer.MAX_VALUE, Sort.by("id").ascending());

		UserModel userModel = userRepository.findByIdAndRoleidAndActive(id, 3, true);
		if (userModel != null) {
			List<Long> startupIdList = startupJuryRepository.getStartupidListV2(true, userModel.getId());
			if (startupIdList != null && startupIdList.size() > 0) {
				dashboardDTO.setTsa(startupIdList.size());

				List<UserProfileModel> userProfileList = userProfileRepository
						.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
				List<Long> investorsIdList = userProfileList.stream().map(profileList -> profileList.getUserid())
						.collect(Collectors.toList());

				long r1c = 0;
				long r1np = 0;
				long r2c = 0;
				long r2np = 0;
				long r3c = 0;
				long r3np = 0;

				for (Long investorid : investorsIdList) {
					Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true, investorid);
					PanelRoundJuryModel panelRoundJuryModel = new PanelRoundJuryModel();
					if (panelRoundId != null && panelRoundId > 0) {
						panelRoundJuryModel = panelRoundJuryRepository.findByJuryidAndPanelroundsidAndActive(id,
								panelRoundId, true);
					}
					if (panelRoundJuryModel != null) {
						if (panelRoundId != null && panelRoundId > 0) {
							Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r1c = r1c + startupPanelRoundJuryModelPage.getTotalElements();
							}

							startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus2(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r1np = r1np + startupPanelRoundJuryModelPage.getTotalElements();
							}
						}
					}

					Long panelRoundId2 = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						panelRoundJuryModel = panelRoundJuryRepository.findByJuryidAndPanelroundsidAndActive(id,
								panelRoundId2, true);
					}
					if (panelRoundJuryModel != null) {
						if (panelRoundId2 != null && panelRoundId2 > 0) {
							Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r2c = r2c + startupPanelRoundJuryModelPage.getTotalElements();
							}

							startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus2(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r2np = r2np + startupPanelRoundJuryModelPage.getTotalElements();
							}
						}
					}

					Long panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
					if (panelRoundId3 != null && panelRoundId3 > 0) {
						panelRoundJuryModel = panelRoundJuryRepository.findByJuryidAndPanelroundsidAndActive(id,
								panelRoundId3, true);
					}
					if (panelRoundJuryModel != null) {
						if (panelRoundId3 != null && panelRoundId3 > 0) {
							Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r3c = r3c + startupPanelRoundJuryModelPage.getTotalElements();
							}

							startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
									.getBystartupidlistbystatus2(true, 0, startupIdList, panelRoundJuryModel.getId(),
											paging);
							if (startupPanelRoundJuryModelPage != null
									&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
								r3np = r3np + startupPanelRoundJuryModelPage.getTotalElements();
							}
						}
					}

				}

				dashboardDTO.setR1c(r1c);
				dashboardDTO.setR1np(r1np);
				dashboardDTO.setR2c(r2c);
				dashboardDTO.setR2np(r2np);
				dashboardDTO.setR3c(r3c);
				dashboardDTO.setR3np(r3np);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		dashboardDTO.setResponse(responseDTO);

		return new ResponseEntity<DashboardDTO>(dashboardDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> tanseedJuryStartupsRoundList(StartupListDTO startupListDTO,
			HttpServletResponse response) {

		List<StartupDTO> startupDTOList = new ArrayList<>();
		Pageable paging = PageRequest.of(0, Integer.MAX_VALUE);

		UserModel userModel = userRepository.findByIdAndActive(startupListDTO.getJuryId(), true);
		if (userModel != null) {
			List<Long> startupIdListBeforeFilter = startupJuryRepository.getStartupidList(true, userModel.getId());
			if (startupIdListBeforeFilter != null && startupIdListBeforeFilter.size() > 0) {
				List<Long> startupIdList = null;
				if (startupListDTO.getStartupCategory() != null && !startupListDTO.getStartupCategory().isEmpty()) {

					if (startupListDTO.getSectors() != null && startupListDTO.getSectors().size() > 0) {
						startupIdList = startupApplicationTanseedRepository.getStartupIdsByCategoryAndSector(true,
								startupListDTO.getStartupCategory(), startupListDTO.getSectors(),
								startupIdListBeforeFilter);
					} else {
						startupIdList = startupApplicationTanseedRepository.getStartupIdsByCategory(true,
								startupListDTO.getStartupCategory(), startupIdListBeforeFilter);
					}

				} else if (startupListDTO.getSectors() != null && startupListDTO.getSectors().size() > 0) {
					startupIdList = startupApplicationTanseedRepository.getStartupIdsBySector(true,
							startupListDTO.getSectors(), startupIdListBeforeFilter);
				} else {
					startupIdList = startupIdListBeforeFilter;
				}

				List<Long> investorsIdList = null;
				if (startupListDTO.getInvestorId() > 0) {
					investorsIdList = new ArrayList<Long>();
					investorsIdList.add(startupListDTO.getInvestorId());
				} else {

					List<UserProfileModel> userProfileList = userProfileRepository
							.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
					investorsIdList = userProfileList.stream().map(profileList -> profileList.getUserid())
							.collect(Collectors.toList());
				}
				List<Long> overallIds = new ArrayList<Long>();
				List<Long> idsPaged = new ArrayList<Long>();
				for (Long investorid : investorsIdList) {
					if (startupListDTO.getRound() == 1) {
						Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true, investorid);
						if (panelRoundId != null) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(userModel.getId(), panelRoundId, true);
							if (panelRoundJuryModel != null) {
								if (panelRoundId != null && panelRoundId > 0) {
									Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
											.getBystartupidlistbystatus(true, 0, startupIdList,
													panelRoundJuryModel.getId(), paging);
									if (startupPanelRoundJuryModelPage != null
											&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
										idsPaged = startupPanelRoundJuryModelPage.stream().map(e -> e.getStartupid())
												.collect(Collectors.toList());
										overallIds.addAll(idsPaged);
									}
								}
							}
						}
					}

					if (startupListDTO.getRound() == 2) {
						Long panelRoundId = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
						if (panelRoundId != null) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(userModel.getId(), panelRoundId, true);
							if (panelRoundJuryModel != null) {
								if (panelRoundId != null && panelRoundId > 0) {
									Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
											.getBystartupidlistbystatus(true, 0, startupIdList,
													panelRoundJuryModel.getId(), paging);
									if (startupPanelRoundJuryModelPage != null
											&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
										idsPaged = startupPanelRoundJuryModelPage.stream().map(e -> e.getStartupid())
												.collect(Collectors.toList());
										overallIds.addAll(idsPaged);
									}
								}
							}
						}
					}

					if (startupListDTO.getRound() == 3) {
						Long panelRoundId = panelRoundsRepository.getLastPanelRound(true, investorid);
						if (panelRoundId != null) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(userModel.getId(), panelRoundId, true);
							if (panelRoundJuryModel != null) {
								if (panelRoundId != null && panelRoundId > 0) {
									Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
											.getBystartupidlistbystatus(true, 0, startupIdList,
													panelRoundJuryModel.getId(), paging);
									if (startupPanelRoundJuryModelPage != null
											&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
										idsPaged = startupPanelRoundJuryModelPage.stream().map(e -> e.getStartupid())
												.collect(Collectors.toList());
										overallIds.addAll(idsPaged);
									}
								}
							}
						}
					}

					if (startupListDTO.getRound() == 4) {
						Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true, investorid);
						if (panelRoundId != null) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(userModel.getId(), panelRoundId, true);
							if (panelRoundJuryModel != null) {
								if (panelRoundId != null && panelRoundId > 0) {
									Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
											.getBystartupidlistbystatus2(true, 0, startupIdList,
													panelRoundJuryModel.getId(), paging);
									if (startupPanelRoundJuryModelPage != null
											&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
										idsPaged = startupPanelRoundJuryModelPage.stream().map(e -> e.getStartupid())
												.collect(Collectors.toList());
										overallIds.addAll(idsPaged);
									}
								}
							}
						}
					}

					if (startupListDTO.getRound() == 5) {
						Long panelRoundId = panelRoundsRepository.getNextPanelRound(true, investorid, 1);
						if (panelRoundId != null) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(userModel.getId(), panelRoundId, true);
							if (panelRoundJuryModel != null) {
								if (panelRoundId != null && panelRoundId > 0) {
									Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
											.getBystartupidlistbystatus2(true, 0, startupIdList,
													panelRoundJuryModel.getId(), paging);
									if (startupPanelRoundJuryModelPage != null
											&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
										idsPaged = startupPanelRoundJuryModelPage.stream().map(e -> e.getStartupid())
												.collect(Collectors.toList());
										overallIds.addAll(idsPaged);
									}
								}
							}
						}
					}

					if (startupListDTO.getRound() == 6) {
						Long panelRoundId = panelRoundsRepository.getLastPanelRound(true, investorid);
						if (panelRoundId != null) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(userModel.getId(), panelRoundId, true);
							if (panelRoundJuryModel != null) {
								if (panelRoundId != null && panelRoundId > 0) {
									Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository
											.getBystartupidlistbystatus2(true, 0, startupIdList,
													panelRoundJuryModel.getId(), paging);
									if (startupPanelRoundJuryModelPage != null
											&& startupPanelRoundJuryModelPage.getTotalElements() > 0) {
										idsPaged = startupPanelRoundJuryModelPage.stream().map(e -> e.getStartupid())
												.collect(Collectors.toList());
										overallIds.addAll(idsPaged);
									}
								}
							}
						}
					}
				}
				if (overallIds.size() > 0) {
					int pagenumber = 0;
					int listSize = 10;
					if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
						pagenumber = startupListDTO.getPageNumber() - 1;
						listSize = startupListDTO.getListSize();
					}
					List<Long> pagedIds = pagedResponse(overallIds, pagenumber, listSize);

					startupDTOList = pagedIds.stream().map(model -> constrctJuryStartupResponse(model,
							startupListDTO.getJuryId(), startupListDTO.getRound())).collect(Collectors.toList());
					startupListDTO.setStartups(startupDTOList);

					int totalPages = overallIds.size() / listSize;
					startupListDTO.setTotalPages(totalPages > 0 ? totalPages : 1);
					startupListDTO.setCount(overallIds.size());
				}

			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	private StartupDTO constrctJuryStartupResponse(long id, long juryid, long round) {
		StartupDTO StartupDTO = new StartupDTO();

		UserModel userModel = userRepository.findById(id);
		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByActiveAndStartupidAndFundContains(true,
				id, "tanseed");
		StartupDTO.setStartupId(id);
		StartupDTO.setPartnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid());
		StartupDTO.setStartupName(userModel.getName());

		// For Rank
		Long panelRoundId = 0l;
		// Round 1 Completed
		if (round == 1) {
			panelRoundId = panelRoundsRepository.getFirstPanelRound(true, startupPartnerModel.getPartnerorinvestorid());
			PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
					.findByJuryidAndPanelroundsidAndActive(juryid, panelRoundId, true);
			if (panelRoundJuryModel != null) {
				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActiveAndStatusGreaterThan(panelRoundJuryModel.getId(),
								id, true, 0);
				if (startupPanelRoundJuryModel != null) {
					StartupDTO.setScore(startupPanelRoundJuryModel.getQuestionsavgscore());
					StartupDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
					if (startupPanelRoundJuryModel.getStatus() == 1) {
						StartupDTO.setStatus("No");
					} else if (startupPanelRoundJuryModel.getStatus() == 2) {
						StartupDTO.setStatus("Maybe");
					} else if (startupPanelRoundJuryModel.getStatus() == 3) {
						StartupDTO.setStatus("Yes");
					} else {
						StartupDTO.setStatus("Pending");
					}
				}
			}
		}

		// Round 2 Completed
		if (round == 2) {
			panelRoundId = panelRoundsRepository.getNextPanelRound(true, startupPartnerModel.getPartnerorinvestorid(),
					1);
			PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
					.findByJuryidAndPanelroundsidAndActive(juryid, panelRoundId, true);
			if (panelRoundJuryModel != null) {
				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActiveAndStatusGreaterThan(panelRoundJuryModel.getId(),
								id, true, 0);
				if (startupPanelRoundJuryModel != null) {
					StartupDTO.setScore(startupPanelRoundJuryModel.getQuestionsavgscore());
					StartupDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
					if (startupPanelRoundJuryModel.getStatus() == 1) {
						StartupDTO.setStatus("No");
					} else if (startupPanelRoundJuryModel.getStatus() == 2) {
						StartupDTO.setStatus("Maybe");
					} else if (startupPanelRoundJuryModel.getStatus() == 3) {
						StartupDTO.setStatus("Yes");
					} else {
						StartupDTO.setStatus("Pending");
					}
				}
			}
		}

		// Round 3 Completed
		if (round == 3) {
			panelRoundId = panelRoundsRepository.getFirstPanelRound(true, startupPartnerModel.getPartnerorinvestorid());
			Long panelRoundId3 = panelRoundsRepository.getLastPanelRound(true,
					startupPartnerModel.getPartnerorinvestorid());
			if (panelRoundId != null && panelRoundId > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId) {
					Long panelRoundId2 = panelRoundsRepository.getNextPanelRound(true,
							startupPartnerModel.getPartnerorinvestorid(), 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(juryid, panelRoundId3, true);
							if (panelRoundJuryModel != null) {
								StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
										.findByPanelroundjuryidAndStartupidAndActiveAndStatusGreaterThan(
												panelRoundJuryModel.getId(), id, true, 0);
								if (startupPanelRoundJuryModel != null) {
									StartupDTO.setScore(startupPanelRoundJuryModel.getQuestionsavgscore());
									StartupDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
									if (startupPanelRoundJuryModel.getStatus() == 1) {
										StartupDTO.setStatus("No");
									} else if (startupPanelRoundJuryModel.getStatus() == 2) {
										StartupDTO.setStatus("Maybe");
									} else if (startupPanelRoundJuryModel.getStatus() == 3) {
										StartupDTO.setStatus("Yes");
									} else {
										StartupDTO.setStatus("Pending");
									}
								}
							}
						}
					}
				}
			}
		}

		// Round 1 Not Completed
		if (round == 4) {
			panelRoundId = panelRoundsRepository.getFirstPanelRound(true, startupPartnerModel.getPartnerorinvestorid());
			PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
					.findByJuryidAndPanelroundsidAndActive(juryid, panelRoundId, true);
			if (panelRoundJuryModel != null) {
				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActiveAndStatus(panelRoundJuryModel.getId(), id, true, 0);
				if (startupPanelRoundJuryModel != null) {
					StartupDTO.setStatus("Pending");
				}
			}
		}

		// Round 2 Not Completed
		if (round == 5) {
			panelRoundId = panelRoundsRepository.getNextPanelRound(true, startupPartnerModel.getPartnerorinvestorid(),
					1);
			PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
					.findByJuryidAndPanelroundsidAndActive(juryid, panelRoundId, true);
			if (panelRoundJuryModel != null) {
				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActiveAndStatus(panelRoundJuryModel.getId(), id, true, 0);
				if (startupPanelRoundJuryModel != null) {
					StartupDTO.setStatus("Pending");
				}
			}
		}

		// Round 3 Completed
		if (round == 6) {
			panelRoundId = panelRoundsRepository.getFirstPanelRound(true, startupPartnerModel.getPartnerorinvestorid());
			Long panelRoundId3 = panelRoundsRepository.getLastPanelRound(true,
					startupPartnerModel.getPartnerorinvestorid());
			if (panelRoundId != null && panelRoundId > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId) {
					Long panelRoundId2 = panelRoundsRepository.getNextPanelRound(true,
							startupPartnerModel.getPartnerorinvestorid(), 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
									.findByJuryidAndPanelroundsidAndActive(juryid, panelRoundId3, true);
							if (panelRoundJuryModel != null) {
								StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
										.findByPanelroundjuryidAndStartupidAndActiveAndStatus(
												panelRoundJuryModel.getId(), id, true, 0);
								if (startupPanelRoundJuryModel != null) {
									StartupDTO.setStatus("Pending");
								}
							}
						}
					}
				}
			}
		}

		StartupApplicationTanseedModel startupApplication = startupApplicationTanseedRepository
				.findByUseridAndActive(id, true);
		if (startupApplication != null) {
			StartupDTO.setSector(startupApplication.getSector());
			StartupDTO.setCategory(startupApplication.getStartupcategory());
		}
		return StartupDTO;
	}

	public List<Long> pagedResponse(List<Long> allItems, int page, int limit) {
		int totalItems = allItems.size();
		int fromIndex = page * limit;
		int toIndex = fromIndex + limit;
		if (fromIndex <= totalItems) {
			if (toIndex > totalItems) {
				toIndex = totalItems;
			}
			return allItems.subList(fromIndex, toIndex);
		} else {
			return Collections.emptyList();
		}
	}

	public ResponseEntity<StartupListDTO> hubAndSCSTAdminReportList(StartupListDTO startupListDTO) {
		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		List<Long> startupIdList = new ArrayList<>();
		List<Long> userIdList = new ArrayList<>();
		List<Long> userIdFromUserprofile = new ArrayList<>();
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		ZoneId zoneId = ZoneId.of("Asia/Calcutta");

		// StartDate
		if (startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty()) {

			LocalDate startDate = LocalDate.parse(startupListDTO.getStartDate(), formatter);
			LocalTime localTime = LocalTime.MIDNIGHT;
			LocalDateTime localDateTime = LocalDateTime.of(startDate, localTime);
			Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
			zdtstart = instant.atZone(zoneId);
		}

		// EndDate
		if (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty()) {

			LocalDate endDate = LocalDate.parse(startupListDTO.getEndDate(), formatter);
			LocalTime localTime = LocalTime.of(23, 59, 59);
			LocalDateTime localDateTime = LocalDateTime.of(endDate, localTime);
			Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
			zdtend = instant.atZone(zoneId);
		}

		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			userIdList = userRepository.getUsersIdByActiveAndNameContainsIgnoreCase(true,
					startupListDTO.getSearchString().toLowerCase());

			if (userIdList != null && userIdList.size() > 0 && startupListDTO.getPreferredSectors() != null
					&& !startupListDTO.getPreferredSectors().isEmpty()) {
				userIdFromUserprofile = userProfileRepository
						.getByPreferredsectorsAndUserid(startupListDTO.getPreferredSectors(), userIdList);

				userIdList.addAll(userIdFromUserprofile);
			}
		} else {
			if (startupListDTO.getPreferredSectors() != null && !startupListDTO.getPreferredSectors().isEmpty()) {
				userIdFromUserprofile = userProfileRepository
						.getByPreferredsectorsAndUserid(startupListDTO.getPreferredSectors(), userIdList);

				userIdList.addAll(userIdFromUserprofile);
			} else {
				userIdList = userRepository.getUsersIdListByActive(true);
			}
		}

		if (userIdList != null && userIdList.size() > 0) {
			if ((startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty())
					&& (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty())) {
				userIdList = userRepository.getUsersIdListBydateAndId(true, userIdList, zdtstart, zdtend);
			} else {
				if (startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty()) {
					userIdList = userRepository.getUsersIdListByStartDateAndId(true, userIdList, zdtstart);
				} else if (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty()) {
					userIdList = userRepository.getUsersIdListByEndDateAndId(true, userIdList, zdtend);
				}
			}
		} else if ((startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty())
				&& (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty())) {
			userIdList = userRepository.getUsersIdListBydate(true, zdtstart, zdtend);
		} else {
			if (startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty()) {
				userIdList = userRepository.getUsersIdListByStartDate(true, zdtstart);
			} else if (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty()) {
				userIdList = userRepository.getUsersIdListByEndDate(true, zdtend);
			}
		}

		if (userIdList != null && userIdList.size() > 0) {
			if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()) {
				if (startupListDTO.getHub().equalsIgnoreCase("All")) {
					List<Long> hubUsersIds = userRepository.getUsersIdListByRoleAndActive(7, true);

					if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
							&& startupListDTO.getDistrict().equalsIgnoreCase("All")) {
						startupIdList = startupPartnerRepository.getStartupidByDistrictAll(true, hubUsersIds, "scst",
								userIdList);
					} else {
						startupIdList = startupPartnerRepository.getStartupidByDistrict(true,
								startupListDTO.getDistrict(), "scst", userIdList);
					}
				} else {
					UserModel hubUserModel = userRepository.findByNameAndActive(startupListDTO.getHub(), true);
					if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()) {
						if (startupListDTO.getDistrict().equalsIgnoreCase("All")) {
							startupIdList = startupPartnerRepository.getStartupidByDistrictAllV2(true,
									hubUserModel.getId(), "scst", userIdList);
						} else {
							if (hubUserModel != null) {
								startupIdList = startupPartnerRepository.getStartupidByDistrictAndHub(true,
										startupListDTO.getDistrict(), "scst", userIdList, hubUserModel.getId());
							} else {
								startupIdList = startupPartnerRepository.getStartupidByDistrict(true,
										startupListDTO.getDistrict(), "scst", userIdList);
							}
						}
					} else {
						if (hubUserModel != null) {
							startupIdList = startupPartnerRepository.getStartupidByFundAndUserId(true, "scst",
									userIdList, hubUserModel.getId());
						} else {
							startupIdList = startupPartnerRepository.getStartupidByFund(true, "scst", userIdList);
						}
					}
				}
			} else {
				if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()) {
					if (startupListDTO.getDistrict().equalsIgnoreCase("All")) {
						startupIdList = startupPartnerRepository.getStartupidByDistrictAllV3(true, "scst", userIdList);
					} else {
						startupIdList = startupPartnerRepository.getStartupidByDistrict(true,
								startupListDTO.getDistrict(), "scst", userIdList);
					}
				} else {
					startupIdList = startupPartnerRepository.getStartupidByFund(true, "scst", userIdList);
				}
			}
		}

		if (startupIdList != null && startupIdList.size() > 0) {
			startupPartnerModelPage = startupPartnerRepository.findByStartupidInAndFundContains(startupIdList, "scst",
					paging);
		}

		if (startupPartnerModelPage != null && startupPartnerModelPage.getContent() != null
				&& startupPartnerModelPage.getContent().size() > 0) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (startupPartnerModelList.size() > 0) {

				startupDTOList = startupPartnerModelList.stream()
						.map(model -> constructReportStartupPartnerModel(model)).collect(Collectors.toList());
				if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("Yes")) {

					constructPdfReport(startupDTOList);

				} else {
					startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
					startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
					startupListDTO.setStartups(startupDTOList);
				}
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	private void constructPdfReport(List<StartupDTO> startupDTOList) {

		if (startupDTOList != null && startupDTOList.size() > 0) {
//			for (StartupDTO startupDTO : startupDTOList) {
//
//			}
		}
	}

//	public ResponseEntity<ScstDashboardDTO> scstDashboard(ScstDashboardDTO scstDashboardDTO) {
//
//		Long totalStartups = 0L;
//
//		Long validationPending = 0L;
//		Long validationApproved = 0L;
//		Long validationRejected = 0L;
//
//		Long evaluationPendingJury = 0L;
//		Long evaluationPendingAdmin = 0L;
//		Long evaluationPendingJuryAdmin = 0L;
//		Long evaluationBDD = 0L;
//		Long evaluationMentoring = 0L;
//
//		Long recommendedToBDD = 0L;
//		Long bddSubmittedByStartup = 0L;
//		Long bddReportUnderReview = 0L;
//		Long bddFirstConnectPending = 0L;
//		Long bddFirstConnectApproved = 0L;
//		Long bddFirstConnectRejected = 0L;
//
//		Long approvedForBDDDeepDive = 0L;
//		Long bddDeepDeatilsSubBySatrtup = 0L;
//		Long bddDeepDiveReportUnderReview = 0L;
//		Long bddDeepDivePending = 0L;
//		Long bddDeepDiveApproved = 0L;
//		Long bddDeepDiveRejected = 0L;
//
//		Long approvedForIc = 0L;
//		Long approvedForPSC = 0L;
//		Long icRecomToOtherSchemes = 0L;
//
//		Long approvedForPSCPending = 0L;
//		Long approvedForLDD = 0L;
//		Long pscRejected = 0L;
//
//		Long lddDetailsSubByStartup = 0L;
//		Long lddReportunderReview = 0L;
//		Long approvedForLDDPending = 0L;
//		Long lddPending = 0L;
//		Long approvedForFDD = 0L;
//		Long lddRecomToOtherSchemes = 0L;
//
//		Long approvedForFDDPending = 0L;
//		Long fddDetailsSubByStartup = 0L;
//		Long fddReportUnderReview = 0L;
//		Long fddPending = 0L;
//		Long movedToCPStage = 0L;
//		Long fddRecomToOtherSchemes = 0L;
//
//		Long movedToCPStagePending = 0L;
//		Long fundSanctionedApproved = 0L;
//
//		Long fundSanctionedPending = 0L;
//		Long fundDisbursedApproved = 0L;
//
//		List<Long> validationCount = new ArrayList<>();
//		List<Long> evaluationJuryCount = new ArrayList<>();
//		List<Long> bddFirstCount = new ArrayList<>();
//		List<Long> bddDeepDiveCount = new ArrayList<>();
//		List<Long> icCount = new ArrayList<>();
//		List<Long> pscCount = new ArrayList<>();
//		List<Long> lddCount = new ArrayList<>();
//		List<Long> fddCount = new ArrayList<>();
//		List<Long> fsCount = new ArrayList<>();
//		List<Long> fdCount = new ArrayList<>();
//
//		List<String> validationLabels = new ArrayList<>();
//		List<String> evaluationLabels = new ArrayList<>();
//		List<String> bddFirstLabels = new ArrayList<>();
//		List<String> bddDeepDiveLabels = new ArrayList<>();
//		List<String> icLabels = new ArrayList<>();
//		List<String> pscLabels = new ArrayList<>();
//		List<String> lddLabels = new ArrayList<>();
//		List<String> fddLabels = new ArrayList<>();
//		List<String> fsLabels = new ArrayList<>();
//		List<String> fdLabels = new ArrayList<>();
//
//		List<Long> startupPartnerIdList = new ArrayList<>();
//
//		DashboardGraphDTO dashboardGraphDTO = new DashboardGraphDTO();
//		BarChartGraphDTO pendingBarChart = new BarChartGraphDTO();
//		BarChartGraphDTO approvedBarChart = new BarChartGraphDTO();
//		BarChartGraphDTO rejectedBarChart = new BarChartGraphDTO();
//		BarChartGraphDTO submissionRejectedBarChart = new BarChartGraphDTO();
//		List<BarChartGraphDTO> barChartGraphDTOList = new ArrayList<>();
//		List<Long> dataPendingList = new ArrayList<>();
//		List<Long> dataApprovedList = new ArrayList<>();
//		List<Long> dataRejectedList = new ArrayList<>();
//		List<Long> dataSubmissionRejectedList = new ArrayList<>();
//		Map<String, Long> countMap = new HashMap<>();
//		List<Object[]> objectList = null;
//		List<String> categoryList = Arrays.asList("Screening/Validation", "Evaluation - Jury", "Evaluation - Admin",
//				"BDD - First Connect", "BDD - Deep Dive", "IC", "PSC", "LDD", "FDD", "FS", "FD");
//		ZonedDateTime zonedStartDate = null;
//		ZonedDateTime zonedEndDate = null;
//		LocalDate startDate = null;
//		LocalDate endDate = null;
//
//		if (scstDashboardDTO.getStartYear() > 0) {
//			ZoneId zone = ZoneId.of("Asia/Kolkata");
//			Year startYear = Year.of(scstDashboardDTO.getStartYear());
//			startDate = LocalDate.of(startYear.getValue(), 4, 1);
//			LocalTime startTime = LocalTime.of(0, 00); // Hour, Minute
//			zonedStartDate = ZonedDateTime.of(startDate, startTime, zone);
//			Year endYear = Year.of(scstDashboardDTO.getStartYear() + 1);
//			endDate = LocalDate.of(endYear.getValue(), 3, 31);
//			LocalTime endTime = LocalTime.of(23, 59); // Hour, Minute
//			zonedEndDate = ZonedDateTime.of(endDate, endTime, zone);
//
//		}
//
//		Specification<StartupPartnerModel> combinedSpec = null;
//		Specification<StartupPartnerModel> districtSpec = null;
//		Specification<StartupPartnerModel> hubSpec = null;
//		Specification<StartupPartnerModel> dateSpec = null;
//
//		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
//				.like(root.get("fund"), "%scst%");
//
//		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
//				.equal(root.get("active"), true);
//
//		if (zonedStartDate != null && zonedEndDate != null) {
//			final ZonedDateTime finalZdtstart = zonedStartDate;
//
//			ZonedDateTime finalZdtend = zonedEndDate;
//			dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
//					finalZdtstart, finalZdtend);
//
//		}
//		if (!scstDashboardDTO.getDistrict().isEmpty() && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
//			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
//					"%" + scstDashboardDTO.getDistrict() + "%");
//		}
//		if (!scstDashboardDTO.getHub().isEmpty() && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
//			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
//					"%" + scstDashboardDTO.getHub() + "%");
//		}
//
//		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec).and(dateSpec);
//		totalStartups = startupPartnerRepository.count(combinedSpec);
//
//		if (scstDashboardDTO.getStartYear() > 0) {
//			if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
//				// Specific District with timeline
//
//				objectList = startupPartnerRepository
//						.getCountByRoundandStatusFundContainsAndActiveAndDistrictAndCreatedtimestampBetween("scst",
//								true, scstDashboardDTO.getDistrict(), startDate, endDate);
//
//			} else if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
//				// Specific Hub with timeline
//
//				UserModel hubUser = userRepository.findByNameAndActive(scstDashboardDTO.getHub(), true);
//
//				if (hubUser != null) {
//
//					objectList = startupPartnerRepository
//							.getCountByRoundandStatusFundContainsAndActiveAndPartneridAndCreatedtimestampBetween("scst",
//									true, hubUser.getId(), startDate, endDate);
//				}
//			} else {
//
//				objectList = startupPartnerRepository
//						.getCountByRoundandStatusFundContainsAndActiveAndCreatedtimestampBetween("scst", true,
//								startDate, endDate);
//			}
//		} else {
//			// Specific District without timeline
//			if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
//				// Specific District with timeline
//
//				objectList = startupPartnerRepository.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst",
//						true, scstDashboardDTO.getDistrict());
//
//			} else if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
//				// Specific Hub without timeline- need to code
//				UserModel hubUser = userRepository.findByNameAndActive(scstDashboardDTO.getHub(), true);
//
//				if (hubUser != null) {
//
//					objectList = startupPartnerRepository
//							.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst", true, hubUser.getId());
//				}
//			} else {
//				// All Hubs without timeline
//
//				objectList = startupPartnerRepository.getCountByRoundandStatusFundContainsAndActive("scst", true);
//			}
//		}
//		if (objectList != null && objectList.size() > 0) {
//			for (Object[] objectArray : objectList) {
//				countMap.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
//						objectArray[2] instanceof Long ? (Long) objectArray[2] : 0L);
//
//			}
//		}
//
//		if (totalStartups > 0 && countMap != null) {
//			scstDashboardDTO.setTotalStartups(totalStartups);
//
//			// Screening/Validation
//			validationPending = countMap.get("1-0") != null ? countMap.get("1-0") : 0L;
//
//			dataPendingList.add(validationPending);
//			validationCount.add(validationPending);
//
//			validationApproved = countMap.get("2-1") != null ? countMap.get("2-1") : 0L;
//			validationApproved = validationApproved + (countMap.get("1-1") != null ? countMap.get("1-1") : 0L);
//
//			dataApprovedList.add(validationApproved);
//			validationCount.add(validationApproved);
//
//			validationRejected = countMap.get("1-2") != null ? countMap.get("1-2") : 0L;
//			dataRejectedList.add(0L);
//			dataSubmissionRejectedList
//					.addAll(Arrays.asList(validationRejected, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L));
//			validationCount.add(validationRejected);
//
//			// Evaluation Jury
//			evaluationPendingJury = countMap.get("2-1") != null ? countMap.get("2-1") : 0L;
//			evaluationPendingJury = evaluationPendingJury + (countMap.get("1-1") != null ? countMap.get("1-1") : 0L);
//			dataPendingList.add(evaluationPendingJury);
//
//			evaluationPendingAdmin = countMap.get("2-28") != null ? countMap.get("2-28") : 0L;
//			dataApprovedList.add(evaluationPendingAdmin);
//			dataRejectedList.add(0L);
//			
//			evaluationPendingJuryAdmin = evaluationPendingJury + evaluationPendingAdmin;
//			evaluationJuryCount.add(evaluationPendingJuryAdmin);
//
//			// Evaluation Admin
//			evaluationPendingAdmin = countMap.get("2-28") != null ? countMap.get("2-28") : 0L;
//			dataPendingList.add(evaluationPendingAdmin);
//
//			evaluationBDD = countMap.get("2-3") != null ? countMap.get("2-3") : 0L;
//			dataApprovedList.add(evaluationBDD);
//			evaluationJuryCount.add(evaluationBDD);
//
//			evaluationMentoring = countMap.get("2-4") != null ? countMap.get("2-4") : 0L;
//			dataRejectedList.add(evaluationMentoring);
//			evaluationJuryCount.add(evaluationMentoring);
//
//			// BDD - First Connect
//			recommendedToBDD = countMap.get("2-3") != null ? countMap.get("2-3") : 0L;
//			bddFirstCount.add(recommendedToBDD);
//
//			bddSubmittedByStartup = countMap.get("2-5") != null ? countMap.get("2-5") : 0L;
//			bddFirstCount.add(bddSubmittedByStartup);
//
//			bddReportUnderReview = countMap.get("2-6") != null ? countMap.get("2-6") : 0L;
//			bddFirstCount.add(bddReportUnderReview);
//
//			bddFirstConnectPending = recommendedToBDD + bddSubmittedByStartup + bddReportUnderReview;
//			dataPendingList.add(bddFirstConnectPending);
//
//			bddFirstConnectApproved = countMap.get("2-7") != null ? countMap.get("2-7") : 0L;
//			dataApprovedList.add(bddFirstConnectApproved);
//			bddFirstCount.add(bddFirstConnectApproved);
//
//			bddFirstConnectRejected = countMap.get("2-9") != null ? countMap.get("2-9") : 0L;
//			dataRejectedList.add(bddFirstConnectRejected);
//			bddFirstCount.add(bddFirstConnectRejected);
//
//			// BDD - Deep Dive
//			approvedForBDDDeepDive = countMap.get("2-7") != null ? countMap.get("2-7") : 0L;
//			bddDeepDiveCount.add(approvedForBDDDeepDive);
//
//			bddDeepDeatilsSubBySatrtup = countMap.get("2-8") != null ? countMap.get("2-8") : 0L;
//			bddDeepDiveCount.add(bddDeepDeatilsSubBySatrtup);
//
//			bddDeepDiveReportUnderReview = countMap.get("2-10") != null ? countMap.get("2-10") : 0L;
//			bddDeepDiveCount.add(bddDeepDiveReportUnderReview);
//
//			bddDeepDivePending = approvedForBDDDeepDive + bddDeepDeatilsSubBySatrtup + bddDeepDiveReportUnderReview;
//			dataPendingList.add(bddDeepDivePending);
//
//			bddDeepDiveApproved = countMap.get("2-11") != null ? countMap.get("2-11") : 0L;
//			dataApprovedList.add(bddDeepDiveApproved);
//			bddDeepDiveCount.add(bddDeepDiveApproved);
//
//			bddDeepDiveRejected = countMap.get("2-12") != null ? countMap.get("2-12") : 0L;
//			dataRejectedList.add(bddDeepDiveRejected);
//			bddDeepDiveCount.add(bddDeepDiveRejected);
//
//			// IC
//			approvedForIc = countMap.get("2-11") != null ? countMap.get("2-11") : 0L;
//			dataPendingList.add(approvedForIc);
//			icCount.add(approvedForIc);
//
//			approvedForPSC = countMap.get("2-13") != null ? countMap.get("2-13") : 0L;
//			dataApprovedList.add(approvedForPSC);
//			icCount.add(approvedForPSC);
//
//			icRecomToOtherSchemes = countMap.get("2-14") != null ? countMap.get("2-14") : 0L;
//			dataRejectedList.add(icRecomToOtherSchemes);
//			icCount.add(icRecomToOtherSchemes);
//
//			// PSC
//			approvedForPSCPending = countMap.get("2-13") != null ? countMap.get("2-13") : 0L;
//			dataPendingList.add(approvedForPSCPending);
//			pscCount.add(approvedForPSCPending);
//
//			approvedForLDD = countMap.get("2-16") != null ? countMap.get("2-16") : 0L;
//			dataApprovedList.add(approvedForLDD);
//			pscCount.add(approvedForLDD);
//
//			pscRejected = countMap.get("2-15") != null ? countMap.get("2-15") : 0L;
//			dataRejectedList.add(pscRejected);
//			pscCount.add(pscRejected);
//
//			// LDD
//			lddDetailsSubByStartup = countMap.get("2-17") != null ? countMap.get("2-17") : 0L;
//			lddCount.add(lddDetailsSubByStartup);
//
//			lddReportunderReview = countMap.get("2-18") != null ? countMap.get("2-18") : 0L;
//			lddCount.add(lddReportunderReview);
//
//			approvedForLDDPending = countMap.get("2-16") != null ? countMap.get("2-16") : 0L;
//			lddCount.add(approvedForLDDPending);
//
//			lddPending = lddDetailsSubByStartup + lddReportunderReview + approvedForLDDPending;
//			dataPendingList.add(lddPending);
//
//			approvedForFDD = countMap.get("2-20") != null ? countMap.get("2-20") : 0L;
//			dataApprovedList.add(approvedForFDD);
//			lddCount.add(approvedForFDD);
//
//			lddRecomToOtherSchemes = countMap.get("2-19") != null ? countMap.get("2-19") : 0L;
//			dataRejectedList.add(lddRecomToOtherSchemes);
//			lddCount.add(lddRecomToOtherSchemes);
//
//			// FDD
//			approvedForFDDPending = countMap.get("2-20") != null ? countMap.get("2-20") : 0L;
//			fddCount.add(approvedForFDDPending);
//
//			fddDetailsSubByStartup = countMap.get("2-21") != null ? countMap.get("2-21") : 0L;
//			fddCount.add(fddDetailsSubByStartup);
//
//			fddReportUnderReview = countMap.get("2-22") != null ? countMap.get("2-22") : 0L;
//			fddCount.add(fddReportUnderReview);
//
//			fddPending = lddDetailsSubByStartup + lddReportunderReview + approvedForLDDPending;
//			dataPendingList.add(fddPending);
//
//			movedToCPStage = countMap.get("2-24") != null ? countMap.get("2-24") : 0L;
//			dataApprovedList.add(movedToCPStage);
//			fddCount.add(movedToCPStage);
//
//			fddRecomToOtherSchemes = countMap.get("2-23") != null ? countMap.get("2-23") : 0L;
//			dataRejectedList.add(fddRecomToOtherSchemes);
//			fddCount.add(fddRecomToOtherSchemes);
//
//			// FS
//			movedToCPStagePending = countMap.get("2-24") != null ? countMap.get("2-24") : 0L;
//			dataPendingList.add(movedToCPStagePending);
//			fsCount.add(movedToCPStagePending);
//
//			fundSanctionedApproved = countMap.get("2-25") != null ? countMap.get("2-25") : 0L;
//			dataApprovedList.add(fundSanctionedApproved);
//			fsCount.add(fundSanctionedApproved);
//
//			dataRejectedList.add(0L);
//
//			// FD
//			fundSanctionedPending = countMap.get("2-25") != null ? countMap.get("2-25") : 0L;
//			dataPendingList.add(fundSanctionedPending);
//			fdCount.add(fundSanctionedPending);
//
//			fundDisbursedApproved = countMap.get("2-26") != null ? countMap.get("2-26") : 0L;
//			dataApprovedList.add(fundDisbursedApproved);
//			fdCount.add(fundDisbursedApproved);
//
//			dataRejectedList.add(0L);
//
//			pendingBarChart.setName("Inprogress");
//			pendingBarChart.setData(dataPendingList);
//			barChartGraphDTOList.add(pendingBarChart);
//
//			approvedBarChart.setName("Approved");
//			approvedBarChart.setData(dataApprovedList);
//			barChartGraphDTOList.add(approvedBarChart);
//
//			rejectedBarChart.setName("Recommended to other schemes");
//			rejectedBarChart.setData(dataRejectedList);
//			barChartGraphDTOList.add(rejectedBarChart);
//
//			submissionRejectedBarChart.setName("Rejected");
//			submissionRejectedBarChart.setData(dataSubmissionRejectedList);
//			barChartGraphDTOList.add(submissionRejectedBarChart);
//
//			dashboardGraphDTO.setSeries(barChartGraphDTOList);
//			dashboardGraphDTO.setCategories(categoryList);
//
//			scstDashboardDTO.setBarChart(dashboardGraphDTO);
//
//			scstDashboardDTO.setValidation(validationCount);
//			scstDashboardDTO.setEvaluation(evaluationJuryCount);
//			scstDashboardDTO.setBddFirstConnect(bddFirstCount);
//			scstDashboardDTO.setBddDeepDive(bddDeepDiveCount);
//			scstDashboardDTO.setIc(icCount);
//			scstDashboardDTO.setPsc(pscCount);
//			scstDashboardDTO.setLdd(lddCount);
//			scstDashboardDTO.setFdd(fddCount);
//			scstDashboardDTO.setFs(fsCount);
//			scstDashboardDTO.setFd(fdCount);
//
//		}
//
//		else {
//
//			scstDashboardDTO.setTotalStartups(0L);
//			List<Long> setTwoZero = Arrays.asList(0L, 0L);
//			List<Long> setThreeZero = Arrays.asList(0L, 0L, 0L);
//			List<Long> setFiveZero = Arrays.asList(0L, 0L, 0L, 0L, 0L);
//			List<Long> setTenZero = Arrays.asList(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
//
//			pendingBarChart.setName("Inprogress");
//			pendingBarChart.setData(setTenZero);
//			barChartGraphDTOList.add(pendingBarChart);
//
//			approvedBarChart.setName("Approved");
//			approvedBarChart.setData(setTenZero);
//			barChartGraphDTOList.add(approvedBarChart);
//
//			rejectedBarChart.setName("Rejected");
//			rejectedBarChart.setData(setTenZero);
//			barChartGraphDTOList.add(rejectedBarChart);
//
//			dashboardGraphDTO.setSeries(barChartGraphDTOList);
//			dashboardGraphDTO.setCategories(categoryList);
//
//			scstDashboardDTO.setBarChart(dashboardGraphDTO);
//
//			scstDashboardDTO.setValidation(setThreeZero);
//			scstDashboardDTO.setEvaluation(setThreeZero);
//			scstDashboardDTO.setBddFirstConnect(setFiveZero);
//			scstDashboardDTO.setBddDeepDive(setFiveZero);
//			scstDashboardDTO.setIc(setThreeZero);
//			scstDashboardDTO.setPsc(setThreeZero);
//			scstDashboardDTO.setLdd(setFiveZero);
//			scstDashboardDTO.setFdd(setFiveZero);
//			scstDashboardDTO.setFs(setTwoZero);
//			scstDashboardDTO.setFd(setTwoZero);
//
//		}
//
//		validationLabels.add("Inprogress-" + validationPending);
//		validationLabels.add("Approved-" + validationApproved);
//		validationLabels.add("Rejected-" + validationRejected);
//		evaluationLabels.add("Inprogress-" + evaluationPendingJuryAdmin);
//		evaluationLabels.add("BDD-" + evaluationBDD);
//		evaluationLabels.add("Mentoring-" + evaluationMentoring);
//		bddFirstLabels.add("Recommended to BDD-" + recommendedToBDD);
//		bddFirstLabels.add("Submitted by Startup-" + bddSubmittedByStartup);
//		bddFirstLabels.add("Report Under Review-" + bddReportUnderReview);
//		bddFirstLabels.add("First Connect Approved-" + bddFirstConnectApproved);
//		bddFirstLabels.add("First Connect Rejected-" + bddFirstConnectRejected);
//		bddDeepDiveLabels.add("Approved for BDD Deep Dive-" + approvedForBDDDeepDive);
//		bddDeepDiveLabels.add("Details Submitted by Startup-" + bddDeepDeatilsSubBySatrtup);
//		bddDeepDiveLabels.add("Report under Review-" + bddDeepDiveReportUnderReview);
//		bddDeepDiveLabels.add("Approved for IC-" + bddDeepDiveApproved);
//		bddDeepDiveLabels.add("Recommended to Other Schemes-" + bddDeepDiveRejected);
//		icLabels.add("Inprogress-" + approvedForIc);
//		icLabels.add("Approved-" + approvedForPSC);
//		icLabels.add("Rejected-" + icRecomToOtherSchemes);
//		pscLabels.add("Inprogress-" + approvedForPSCPending);
//		pscLabels.add("Approved-" + approvedForLDD);
//		pscLabels.add("Rejected-" + pscRejected);
//		lddLabels.add("Details Submitted by Startup-" + lddDetailsSubByStartup);
//		lddLabels.add("Report under Review-" + lddReportunderReview);
//		lddLabels.add("Approved for LDD-" + approvedForLDDPending);
//		lddLabels.add("Approved for FDD-" + approvedForFDD);
//		lddLabels.add("Recommended to Other Schemes-" + lddRecomToOtherSchemes);
//		fddLabels.add("Approved for FDD-" + approvedForFDDPending);
//		fddLabels.add("Details Submitted by Startup-" + fddDetailsSubByStartup);
//		fddLabels.add("Report under Review-" + fddReportUnderReview);
//		fddLabels.add("Moved to CP Stage-" + movedToCPStage);
//		fddLabels.add("Recommended to Other Schemes-" + fddRecomToOtherSchemes);
//		fsLabels.add("Inprogress-" + movedToCPStagePending);
//		fsLabels.add("Approved-" + fundSanctionedApproved);
//		fdLabels.add("Inprogress-" + fundSanctionedPending);
//		fdLabels.add("Approved-" + fundDisbursedApproved);
//
//		scstDashboardDTO.setValidationLabels(validationLabels);
//		scstDashboardDTO.setEvaluationLabels(evaluationLabels);
//		scstDashboardDTO.setBddFirstConnectLabels(bddFirstLabels);
//		scstDashboardDTO.setBddDeepDiveLabels(bddDeepDiveLabels);
//		scstDashboardDTO.setIcLabels(icLabels);
//		scstDashboardDTO.setPscLabels(pscLabels);
//		scstDashboardDTO.setLddLabels(lddLabels);
//		scstDashboardDTO.setFddLabels(fddLabels);
//		scstDashboardDTO.setFsLabels(fsLabels);
//		scstDashboardDTO.setFdLabels(fdLabels);
//
//		ResponseDTO response = new ResponseDTO();
//		response.setResponseStatus("Success");
//		scstDashboardDTO.setResponse(response);
//		return new ResponseEntity<ScstDashboardDTO>(scstDashboardDTO, HttpStatus.OK);
//	}

	public ResponseEntity<ScstDashboardDTO> scstDashboardV2(ScstDashboardDTO scstDashboardDTO) {

		Long totalStartups = 0L;

		Long validationPending = 0L;
		Long validationApproved = 0L;
		Long validationRejected = 0L;

		Long validationPendingUnder7Days = 0L;
		Long validationApprovedUnder7Days = 0L;
		Long validationRejectedUnder7Days = 0L;

		Long validationPendingGreater7Days = 0L;
		Long validationApprovedGreater7Days = 0L;
		Long validationRejectedGreater7Days = 0L;

		Long evaluationPendingJury = 0L;
		Long evaluationPendingAdmin = 0L;
		Long evaluationBDD = 0L;
		Long evaluationMentoring = 0L;

		Long evaluationPendingJuryUnder7Days = 0L;
		Long evaluationPendingAdminUnder7Days = 0L;
		Long evaluationPendingJuryAdminUnder7Days = 0L;
		Long evaluationBDDUnder7Days = 0L;
		Long evaluationMentoringUnder7Days = 0L;

		Long evaluationPendingJuryGreater7Days = 0L;
		Long evaluationPendingAdminGreater7Days = 0L;
		Long evaluationPendingJuryAdminGreater7Days = 0L;
		Long evaluationBDDGreater7Days = 0L;
		Long evaluationMentoringGreater7Days = 0L;

		Long recommendedToBDD = 0L;
		Long bddSubmittedByStartup = 0L;
		Long bddReportUnderReview = 0L;
		Long bddFirstConnectPending = 0L;
		Long bddFirstConnectApproved = 0L;
		Long bddFirstConnectRejected = 0L;

		Long recommendedToBDDUnder7Days = 0L;
		Long bddSubmittedByStartupUnder7Days = 0L;
		Long bddReportUnderReviewUnder7Days = 0L;
		Long bddFirstConnectApprovedUnder7Days = 0L;
		Long bddFirstConnectRejectedUnder7Days = 0L;

		Long recommendedToBDDGreater7Days = 0L;
		Long bddSubmittedByStartupGreater7Days = 0L;
		Long bddReportUnderReviewGreater7Days = 0L;
		Long bddFirstConnectApprovedGreater7Days = 0L;
		Long bddFirstConnectRejectedGreater7Days = 0L;

		Long approvedForBDDDeepDive = 0L;
		Long bddDeepDetailsSubByStartup = 0L;
		Long bddDeepDiveReportUnderReview = 0L;
		Long bddDeepDivePending = 0L;
		Long bddDeepDiveApproved = 0L;
		Long bddDeepDiveRejected = 0L;

		Long approvedForBDDDeepDiveUnder7Days = 0L;
		Long bddDeepDetailsSubByStartupUnder7Days = 0L;
		Long bddDeepDiveReportUnderReviewUnder7Days = 0L;
		Long bddDeepDiveApprovedUnder7Days = 0L;
		Long bddDeepDiveRejectedUnder7Days = 0L;

		Long approvedForBDDDeepDiveGreater7Days = 0L;
		Long bddDeepDetailsSubByStartupGreater7Days = 0L;
		Long bddDeepDiveReportUnderReviewGreater7Days = 0L;
		Long bddDeepDiveApprovedGreater7Days = 0L;
		Long bddDeepDiveRejectedGreater7Days = 0L;

		Long approvedForIc = 0L;
		Long approvedForPSC = 0L;
		Long icRecomToOtherSchema = 0L;
		Long icRejected = 0L;

		Long approvedForIcUnder7Days = 0L;
		Long approvedForPSCUnder7Days = 0L;
		Long icRecomToOtherSchemaUnder7Days = 0L;
		Long icRejectedUnder7Days = 0L;

		Long approvedForIcGreater7Days = 0L;
		Long approvedForPSCGreater7Days = 0L;
		Long icRecomToOtherSchemaGreater7Days = 0L;
		Long icRejectedGreater7Days = 0L;

		Long approvedForPSCPending = 0L;
		Long approvedForDD = 0L;
		Long pscRejected = 0L;
		Long pscRecomToOtherSchema = 0L;

		Long approvedForCP = 0L;
		Long approvedForCPPendingUnder7Days = 0L;
		Long approvedForCPPendingGreater7Days = 0L;

		Long cpDetailsSubByStartup = 0L;
		Long cpDetailsSubByStartupUnder7Days = 0L;
		Long cpDetailsSubByStartupGreater7Days = 0L;

		Long approvedForPSCPendingUnder7Days = 0L;
		Long approvedForDDUnder7Days = 0L;
		Long pscRejectedUnder7Days = 0L;
		Long pscRecomToOtherSchemaUnder7Days = 0L;

		Long approvedForPSCPendingGreater7Days = 0L;
		Long approvedForDDGreater7Days = 0L;
		Long pscRejectedGreater7Days = 0L;
		Long pscRecomToOtherSchemaGreater7Days = 0L;

		Long ddDetailsSubByStartup = 0L;
		Long ddReportUnderReview = 0L;
		Long cpReportUnderReview = 0L;
//		Long approvedForLDDPending = 0L;
		Long ddPending = 0L;
		Long cpPending = 0L;
//		Long approvedForFDD = 0L;
		Long ddRecomToOtherSchema = 0L;
		Long cpRecomToOtherSchema = 0L;

		Long ddDetailsSubByStartupUnder7Days = 0L;
		Long ddReportUnderReviewUnder7Days = 0L;
		Long cpReportUnderReviewGreater7Days = 0L;
		Long cpReportUnderReviewUnder7Days = 0L;
		Long fddcpReportUnderReviewGreater7Days = 0L;
		Long fddCpReportUnderReviewUnder7Days = 0L;
		Long approvedForDDPendingUnder7Days = 0L;
//		Long approvedForFDDUnder7Days = 0L;
		Long ddRecomToOtherSchemaUnder7Days = 0L;
		Long cpRecomToOtherSchemaUnder7Days = 0L;

		Long ddDetailsSubByStartupGreater7Days = 0L;
		Long ddReportUnderReviewGreater7Days = 0L;
		Long approvedForDDPendingGreater7Days = 0L;
//		Long approvedForFDDGreater7Days = 0L;
		Long ddRecomToOtherSchemaGreater7Days = 0L;
		Long cpRecomToOtherSchemaGreater7Days = 0L;

//		Long approvedForFDDPending = 0L;
//		Long fddDetailsSubByStartup = 0L;
//		Long fddReportUnderReview = 0L;
//		Long fddPending = 0L;
//		Long movedToCPStage = 0L;
//		Long fddRecomToOtherSchema = 0L;

//		Long approvedForFDDPendingUnder7Days = 0L;
//		Long fddDetailsSubByStartupUnder7Days = 0L;
		Long fddReportUnderReviewUnder7Days = 0L;
//		Long movedToCPStageUnder7Days = 0L;
//		Long fddRecomToOtherSchemaUnder7Days = 0L;

//		Long approvedForFDDPendingGreater7Days = 0L;
//		Long fddDetailsSubByStartupGreater7Days = 0L;
		Long fddReportUnderReviewGreater7Days = 0L;
//		Long movedToCPStageGreater7Days = 0L;
//		Long fddRecomToOtherSchemaGreater7Days = 0L;

		Long movedToCPStagePending = 0L;
//		Long fundSanctionedApproved = 0L;

		Long movedToCPStagePendingUnder7Days = 0L;
		Long fundSanctionedApprovedUnder7Days = 0L;

		Long movedToCPStagePendingGreater7Days = 0L;
		Long fundSanctionedApprovedGreater7Days = 0L;

		Long fundSanctionedPending = 0L;
//		Long fundDisbursedApproved = 0L;
		Long approvedforcs = 0L;
		Long csDetailsSubmitted = 0L;
		Long csUploaded = 0L;

		Long fundSanctionedPendingUnder7Days = 0L;
//		Long fundDisbursedApprovedUnder7Days = 0L;
		Long csApprovedUnder7Days = 0L;
		Long csDetailsSubmittedUnder7Days = 0L;
		Long csLddSubmittedUnder7Days = 0L;
		Long csFddSubmittedUnder7Days = 0L;
		Long csUploadedUnder7Days = 0L;

		Long fundSanctionedPendingGreater7Days = 0L;
//		Long fundDisbursedApprovedGreater7Days = 0L;
		Long csApprovedGreater7Days = 0L;
		Long csDetailsSubmittedGreater7Days = 0L;
		Long csLddSubmittedGreater7Days = 0L;
		Long csFddSubmittedGreater7Days = 0L;
		Long csUploadedGreater7Days = 0L;

		List<String> validationLabelsUnder7Days = new ArrayList<>();
		List<String> evaluationLabelsUnder7Days = new ArrayList<>();
		List<String> bddFirstLabelsUnder7Days = new ArrayList<>();
		List<String> bddDeepDiveLabelsUnder7Days = new ArrayList<>();
		List<String> icLabelsUnder7Days = new ArrayList<>();
		List<String> pscLabelsUnder7Days = new ArrayList<>();
		List<String> cpLabelsUnder7Days = new ArrayList<>();
		List<String> cpLabelsGreater7Days = new ArrayList<>();
		List<String> csLabelsUnder7Days = new ArrayList<>();
		List<String> csLabelsGreater7Days = new ArrayList<>();

		List<String> ddLabelsUnder7Days = new ArrayList<>();
//		List<String> fddLabelsUnder7Days = new ArrayList<>();
		List<String> fsLabelsUnder7Days = new ArrayList<>();
		List<String> fdLabelsUnder7Days = new ArrayList<>();

		List<String> validationLabelsGreater7Days = new ArrayList<>();
		List<String> evaluationLabelsGreater7Days = new ArrayList<>();
		List<String> bddFirstLabelsGreater7Days = new ArrayList<>();
		List<String> bddDeepDiveLabelsGreater7Days = new ArrayList<>();
		List<String> icLabelsGreater7Days = new ArrayList<>();
		List<String> pscLabelsGreater7Days = new ArrayList<>();
		List<String> ddLabelsGreater7Days = new ArrayList<>();
//		List<String> fddLabelsGreater7Days = new ArrayList<>();
		List<String> fsLabelsGreater7Days = new ArrayList<>();
		List<String> fdLabelsGreater7Days = new ArrayList<>();

		List<Long> validationCountUnder7Days = new ArrayList<>();
		List<Long> evaluationJuryCountUnder7Days = new ArrayList<>();
		List<Long> bddFirstCountUnder7Days = new ArrayList<>();
		List<Long> bddDeepDiveCountUnder7Days = new ArrayList<>();
		List<Long> icCountUnder7Days = new ArrayList<>();
		List<Long> pscCountUnder7Days = new ArrayList<>();
		List<Long> ddCountUnder7Days = new ArrayList<>();
		List<Long> cpCountUnder7Days = new ArrayList<>();

		List<Long> fddCountUnder7Days = new ArrayList<>();
		List<Long> fsCountUnder7Days = new ArrayList<>();
		List<Long> fdCountUnder7Days = new ArrayList<>();

		List<Long> validationCountGreater7Days = new ArrayList<>();
		List<Long> evaluationJuryCountGreater7Days = new ArrayList<>();
		List<Long> bddFirstCountGreater7Days = new ArrayList<>();
		List<Long> bddDeepDiveCountGreater7Days = new ArrayList<>();
		List<Long> icCountGreater7Days = new ArrayList<>();
		List<Long> pscCountGreater7Days = new ArrayList<>();
		List<Long> ddCountGreater7Days = new ArrayList<>();
		List<Long> cpCountGreater7Days = new ArrayList<>();
		List<Long> fddCountGreater7Days = new ArrayList<>();
		List<Long> fsCountGreater7Days = new ArrayList<>();
		List<Long> fdCountGreater7Days = new ArrayList<>();
		List<Long> csCountUnder7Days = new ArrayList<>();
		List<Long> csCountGreater7Days = new ArrayList<>();

		DashboardGraphDTO dashboardGraphDTO = new DashboardGraphDTO();
		BarChartGraphDTO pendingBarChart = new BarChartGraphDTO();
		BarChartGraphDTO approvedBarChart = new BarChartGraphDTO();
		BarChartGraphDTO rejectedBarChart = new BarChartGraphDTO();
		BarChartGraphDTO submissionRejectedBarChart = new BarChartGraphDTO();
		List<BarChartGraphDTO> barChartGraphDTOList = new ArrayList<>();
		List<Long> dataPendingList = new ArrayList<>();
		List<Long> dataApprovedList = new ArrayList<>();
		List<Long> dataRejectedList = new ArrayList<>();
		List<Long> dataSubmissionRejectedList = new ArrayList<>();
		List<Object[]> objectList = null;
		List<Object[]> barchartObjectList = null;
		List<String> categoryList = Arrays.asList("Screening/Validation", "Evaluation - Jury", "Evaluation - Admin",
				"BDD - First Connect", "BDD - Deep Dive", "IC", "PSC", "LDD & FDD", "LDD & FDD CP", "FS", "FD", "CS");
		ZonedDateTime zonedStartDate = null;
		ZonedDateTime zonedEndDate = null;
		LocalDate startDate = null;
		LocalDate endDate = null;

		if (scstDashboardDTO.getStartYear() > 0) {
			ZoneId zone = ZoneId.of("Asia/Kolkata");

			Year startYear = Year.of(scstDashboardDTO.getStartYear());
			startDate = LocalDate.of(startYear.getValue(), 4, 1);
			LocalTime startTime = LocalTime.of(0, 00); // Hour, Minute
			zonedStartDate = ZonedDateTime.of(startDate, startTime, zone);

			Year endYear = Year.of(scstDashboardDTO.getStartYear() + 1);
			endDate = LocalDate.of(endYear.getValue(), 3, 31);
			LocalTime endTime = LocalTime.of(23, 59); // Hour, Minute
			zonedEndDate = ZonedDateTime.of(endDate, endTime, zone);
		}

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;

		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.like(root.get("fund"), "%scst%");

		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		if (zonedStartDate != null && zonedEndDate != null) {
			final ZonedDateTime finalZdtstart = zonedStartDate;

			ZonedDateTime finalZdtend = zonedEndDate;
			dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
					finalZdtstart, finalZdtend);

		}
		if (!scstDashboardDTO.getDistrict().isEmpty() && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
					"%" + scstDashboardDTO.getDistrict() + "%");
		}
		if (!scstDashboardDTO.getHub().isEmpty() && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
					"%" + scstDashboardDTO.getHub() + "%");
		}
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec).and(dateSpec);
		totalStartups = startupPartnerRepository.count(combinedSpec);

		if (scstDashboardDTO.getStartYear() > 0) {
			if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
				// Specific District with timeline
				objectList = startupPartnerRepository.getCountByFundAndActiveAndHubAndCreatedtimestampBetween("scst",
						true, scstDashboardDTO.getDistrict(), startDate, endDate);
				barchartObjectList = startupPartnerRepository
						.getCountByFundAndActiveAndHubAndCreatedtimestampBetweenForBarChart("scst", true,
								scstDashboardDTO.getDistrict(), startDate, endDate);

			} else if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
				// Specific Hub with timeline
				UserModel hubUser = userRepository.findByNameAndActive(scstDashboardDTO.getHub(), true);

				if (hubUser != null) {
					objectList = startupPartnerRepository.getCountByFundAndActiveAndPartneridAndCreatedtimestampBetween(
							"scst", true, hubUser.getId(), startDate, endDate);
					barchartObjectList = startupPartnerRepository
							.getCountByFundAndActiveAndPartneridAndCreatedtimestampBetweenForBarChart("scst", true,
									hubUser.getId(), startDate, endDate);
				}
			} else {
				objectList = startupPartnerRepository.getCountByFundAndActiveAndCreatedtimestampBetween("scst", true,
						startDate, endDate);
				barchartObjectList = startupPartnerRepository
						.getCountByFundAndActiveAndCreatedtimestampBetweenForBarChart("scst", true, startDate, endDate);
			}
		} else {
			// Specific District without timeline
			if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
				// Specific District with timeline
				objectList = startupPartnerRepository.getCountByFundAndActiveAndDistrict("scst", true,
						scstDashboardDTO.getDistrict());
				barchartObjectList = startupPartnerRepository.getCountByFundAndActiveAndDistrictForBarChart("scst",
						true, scstDashboardDTO.getDistrict());

			} else if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
				// Specific Hub without timeline- need to code
				UserModel hubUser = userRepository.findByNameAndActive(scstDashboardDTO.getHub(), true);

				if (hubUser != null) {
					objectList = startupPartnerRepository.getCountByFundAndActiveAndInvestorId("scst", true,
							hubUser.getId());
					barchartObjectList = startupPartnerRepository
							.getCountByFundAndActiveAndInvestorIdForBarChart("scst", true, hubUser.getId());
				}
			} else {
				// All Hubs without timeline
				objectList = startupPartnerRepository.getCountByFundAndActive("scst", true);
				barchartObjectList = startupPartnerRepository.getCountByFundAndActiveForBarChart("scst", true);
			}
		}

		Map<String, Long[]> countMap = new HashMap<>();
		if (objectList != null && objectList.size() > 0) {
			String roundSelected = null;
			Long lesser7Days = 0L;
			Long greater7Days = 0L;
			for (Object[] objectArray : objectList) {
				roundSelected = (String) objectArray[0];
				lesser7Days = (Long) objectArray[1];
				greater7Days = (Long) objectArray[2];

				countMap.put(roundSelected, new Long[] { lesser7Days, greater7Days });
			}
		}
		Map<String, Long[]> barchartCountMap = new HashMap<>();
		if (barchartObjectList != null && barchartObjectList.size() > 0) {
			String roundSelected = null;
			for (Object[] objectArray : barchartObjectList) {
				roundSelected = (String) objectArray[0];
				Long startupCount = 0L;
				startupCount = (Long) objectArray[1];
				barchartCountMap.put(roundSelected, new Long[] { startupCount });
			}
		}
		if (totalStartups > 0 && countMap != null && barchartCountMap != null) {
			scstDashboardDTO.setTotalStartups(totalStartups);

			// Screening/Validation
			// Validation Pending
			validationPending = barchartCountMap.get("1-0") != null ? barchartCountMap.get("1-0")[0] : 0L;
			validationPendingUnder7Days = countMap.get("1-0") != null ? countMap.get("1-0")[0] : 0L;
			validationPendingGreater7Days = countMap.get("1-0") != null ? countMap.get("1-0")[1] : 0L;

			dataPendingList.add(validationPending);
			validationCountUnder7Days.add(validationPendingUnder7Days);
			validationCountGreater7Days.add(validationPendingGreater7Days);

			// Validation Approved

			validationApprovedUnder7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[0] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[0] : 0L);
			validationApprovedGreater7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[1] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[1] : 0L);

//			dataApprovedList.add(validationApproved);
			validationCountUnder7Days.add(validationApprovedUnder7Days);
			validationCountGreater7Days.add(validationApprovedGreater7Days);

			// Validation Rejected
			validationRejected = (barchartCountMap.get("1-2") != null ? barchartCountMap.get("1-2")[0] : 0L);

			validationRejectedUnder7Days = countMap.get("1-2") != null ? countMap.get("1-2")[0] : 0L;
			validationRejectedGreater7Days = countMap.get("1-2") != null ? countMap.get("1-2")[1] : 0L;
			dataRejectedList.add(0L);

			validationCountUnder7Days.add(validationRejectedUnder7Days);
			validationCountGreater7Days.add(validationRejectedGreater7Days);

			// Evaluation Jury
			evaluationPendingJury = barchartCountMap.get("2-1") != null ? barchartCountMap.get("2-1")[0] : 0L;

			evaluationPendingJuryUnder7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[0] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[0] : 0L);
			evaluationPendingJuryGreater7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[1] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[1] : 0L);

			dataPendingList.add(evaluationPendingJury);

			evaluationPendingAdmin = countMap.get("2-28") != null ? countMap.get("2-28")[0] + countMap.get("2-28")[1]
					: 0L;
			evaluationPendingAdminUnder7Days = countMap.get("2-28") != null ? countMap.get("2-28")[0] : 0L;
			evaluationPendingAdminGreater7Days = countMap.get("2-28") != null ? countMap.get("2-28")[1] : 0L;

//			dataApprovedList.add(evaluationPendingAdmin);
			dataRejectedList.add(0L);

			// Evaluation Pending Jury Admin
			evaluationPendingJuryAdminUnder7Days = evaluationPendingJuryUnder7Days + evaluationPendingAdminUnder7Days;
			evaluationPendingJuryAdminGreater7Days = evaluationPendingJuryGreater7Days
					+ evaluationPendingAdminGreater7Days;

			evaluationJuryCountUnder7Days.add(evaluationPendingJuryAdminUnder7Days);
			evaluationJuryCountGreater7Days.add(evaluationPendingJuryAdminGreater7Days);

			// Evaluation Admin
			evaluationPendingAdmin = barchartCountMap.get("2-28") != null ? barchartCountMap.get("2-28")[0] : 0L;
			evaluationPendingAdminUnder7Days = countMap.get("2-28") != null ? countMap.get("2-28")[0] : 0L;
			evaluationPendingAdminGreater7Days = countMap.get("2-28") != null ? countMap.get("2-28")[1] : 0L;
			dataPendingList.add(evaluationPendingAdmin);

			// Evaluvation BDD
			evaluationBDD = barchartCountMap.get("2-3") != null ? barchartCountMap.get("2-3")[0] : 0L;
			evaluationBDDUnder7Days = countMap.get("2-3") != null ? countMap.get("2-3")[0] : 0L;
			evaluationBDDGreater7Days = countMap.get("2-3") != null ? countMap.get("2-3")[1] : 0L;

//			dataApprovedList.add(evaluationBDD);
			evaluationJuryCountUnder7Days.add(evaluationBDDUnder7Days);
			evaluationJuryCountGreater7Days.add(evaluationBDDGreater7Days);

			// Evaluvation Mentoring
			evaluationMentoring = barchartCountMap.get("2-4") != null ? barchartCountMap.get("2-4")[0] : 0L;

			evaluationMentoringUnder7Days = countMap.get("2-4") != null ? countMap.get("2-4")[0] : 0L;
			evaluationMentoringGreater7Days = countMap.get("2-4") != null ? countMap.get("2-4")[1] : 0L;

			dataRejectedList.add(evaluationMentoring);
			evaluationJuryCountUnder7Days.add(evaluationMentoringUnder7Days);
			evaluationJuryCountGreater7Days.add(evaluationMentoringGreater7Days);

			// BDD - First Connect
			// Recommended To BDD
			recommendedToBDD = barchartCountMap.get("2-3") != null ? barchartCountMap.get("2-3")[0] : 0L;
			recommendedToBDDUnder7Days = countMap.get("2-3") != null ? countMap.get("2-3")[0] : 0L;
			recommendedToBDDGreater7Days = countMap.get("2-3") != null ? countMap.get("2-3")[1] : 0L;

			bddFirstCountUnder7Days.add(recommendedToBDDUnder7Days);
			bddFirstCountGreater7Days.add(recommendedToBDDGreater7Days);

			// Submitted By Startup
			bddSubmittedByStartup = barchartCountMap.get("2-5") != null ? barchartCountMap.get("2-5")[0] : 0L;
			bddSubmittedByStartupUnder7Days = countMap.get("2-5") != null ? countMap.get("2-5")[0] : 0L;
			bddSubmittedByStartupGreater7Days = countMap.get("2-5") != null ? countMap.get("2-5")[1] : 0L;

			bddFirstCountUnder7Days.add(bddSubmittedByStartupUnder7Days);
			bddFirstCountGreater7Days.add(bddSubmittedByStartupGreater7Days);

			// Report Under Review
			bddReportUnderReview = barchartCountMap.get("2-6") != null ? barchartCountMap.get("2-6")[0] : 0L;
			bddReportUnderReviewUnder7Days = countMap.get("2-6") != null ? countMap.get("2-6")[0] : 0L;
			bddReportUnderReviewGreater7Days = countMap.get("2-6") != null ? countMap.get("2-6")[1] : 0L;

			bddFirstCountUnder7Days.add(bddReportUnderReviewUnder7Days);
			bddFirstCountGreater7Days.add(bddReportUnderReviewGreater7Days);

			bddFirstConnectPending = recommendedToBDD + bddSubmittedByStartup + bddReportUnderReview;
			dataPendingList.add(bddFirstConnectPending);

			// Approved
			bddFirstConnectApproved = barchartCountMap.get("2-7") != null ? barchartCountMap.get("2-7")[0] : 0L;
			bddFirstConnectApprovedUnder7Days = countMap.get("2-7") != null ? countMap.get("2-7")[0] : 0L;
			bddFirstConnectApprovedGreater7Days = countMap.get("2-7") != null ? countMap.get("2-7")[1] : 0L;

//			dataApprovedList.add(bddFirstConnectApproved);
			bddFirstCountUnder7Days.add(bddFirstConnectApprovedUnder7Days);
			bddFirstCountGreater7Days.add(bddFirstConnectApprovedGreater7Days);

			// Rejected
			bddFirstConnectRejected = barchartCountMap.get("2-9") != null ? barchartCountMap.get("2-9")[0] : 0L;
			bddFirstConnectRejectedUnder7Days = countMap.get("2-9") != null ? countMap.get("2-9")[0] : 0L;
			bddFirstConnectRejectedGreater7Days = countMap.get("2-9") != null ? countMap.get("2-9")[1] : 0L;

			dataRejectedList.add(bddFirstConnectRejected);
			bddFirstCountUnder7Days.add(bddFirstConnectRejectedUnder7Days);
			bddFirstCountGreater7Days.add(bddFirstConnectRejectedGreater7Days);

			// BDD - Deep Dive
			approvedForBDDDeepDive = barchartCountMap.get("2-7") != null ? barchartCountMap.get("2-7")[0] : 0L;
			approvedForBDDDeepDiveUnder7Days = countMap.get("2-7") != null ? countMap.get("2-7")[0] : 0L;
			approvedForBDDDeepDiveGreater7Days = countMap.get("2-7") != null ? countMap.get("2-7")[1] : 0L;

			bddDeepDiveCountUnder7Days.add(approvedForBDDDeepDiveUnder7Days);
			bddDeepDiveCountGreater7Days.add(approvedForBDDDeepDiveGreater7Days);

			// BDD DeepDive
			bddDeepDetailsSubByStartup = barchartCountMap.get("2-8") != null ? barchartCountMap.get("2-8")[0] : 0L;
			bddDeepDetailsSubByStartupUnder7Days = countMap.get("2-8") != null ? countMap.get("2-8")[0] : 0L;
			bddDeepDetailsSubByStartupGreater7Days = countMap.get("2-8") != null ? countMap.get("2-8")[1] : 0L;

			bddDeepDiveCountUnder7Days.add(bddDeepDetailsSubByStartupUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDetailsSubByStartupGreater7Days);

			// Report Under Review
			bddDeepDiveReportUnderReview = barchartCountMap.get("2-10") != null ? barchartCountMap.get("2-10")[0] : 0L;
			bddDeepDiveReportUnderReviewUnder7Days = countMap.get("2-10") != null ? countMap.get("2-10")[0] : 0L;
			bddDeepDiveReportUnderReviewGreater7Days = countMap.get("2-10") != null ? countMap.get("2-10")[1] : 0L;

			bddDeepDiveCountUnder7Days.add(bddDeepDiveReportUnderReviewUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDiveReportUnderReviewGreater7Days);

			bddDeepDivePending = approvedForBDDDeepDive + bddDeepDetailsSubByStartup + bddDeepDiveReportUnderReview;
			dataPendingList.add(bddDeepDivePending);

			// Approved
			bddDeepDiveApproved = countMap.get("2-11") != null ? countMap.get("2-11")[0] + countMap.get("2-11")[1] : 0L;
			bddDeepDiveApprovedUnder7Days = countMap.get("2-11") != null ? countMap.get("2-11")[0] : 0L;
			bddDeepDiveApprovedGreater7Days = countMap.get("2-11") != null ? countMap.get("2-11")[1] : 0L;

//			dataApprovedList.add(bddDeepDiveApproved);
			bddDeepDiveCountUnder7Days.add(bddDeepDiveApprovedUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDiveApprovedGreater7Days);

			// Rejected
			bddDeepDiveRejected = barchartCountMap.get("2-12") != null ? barchartCountMap.get("2-12")[0] : 0L;
			bddDeepDiveRejectedUnder7Days = countMap.get("2-12") != null ? countMap.get("2-12")[0] : 0L;
			bddDeepDiveRejectedGreater7Days = countMap.get("2-12") != null ? countMap.get("2-12")[1] : 0L;

			dataRejectedList.add(bddDeepDiveRejected);
			bddDeepDiveCountUnder7Days.add(bddDeepDiveRejectedUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDiveRejectedGreater7Days);

			// IC
			// Approved For IC
			approvedForIc = barchartCountMap.get("2-11") != null ? barchartCountMap.get("2-11")[0] : 0L;
			approvedForIcUnder7Days = countMap.get("2-11") != null ? countMap.get("2-11")[0] : 0L;
			approvedForIcGreater7Days = countMap.get("2-11") != null ? countMap.get("2-11")[1] : 0L;

			dataPendingList.add(approvedForIc);
			icCountUnder7Days.add(approvedForIcUnder7Days);
			icCountGreater7Days.add(approvedForIcGreater7Days);

			// Approved For PSC
			approvedForPSC = barchartCountMap.get("2-13") != null ? barchartCountMap.get("2-13")[0] : 0L;
			approvedForPSCUnder7Days = countMap.get("2-13") != null ? countMap.get("2-13")[0] : 0L;
			approvedForPSCGreater7Days = countMap.get("2-13") != null ? countMap.get("2-13")[1] : 0L;

//			dataApprovedList.add(approvedForPSC);
			icCountUnder7Days.add(approvedForPSCUnder7Days);
			icCountGreater7Days.add(approvedForPSCGreater7Days);

			// IC Recommended To Other Schema
			icRecomToOtherSchema = barchartCountMap.get("2-14") != null ? barchartCountMap.get("2-14")[0] : 0L;
			icRecomToOtherSchemaUnder7Days = countMap.get("2-14") != null ? countMap.get("2-14")[0] : 0L;
			icRecomToOtherSchemaGreater7Days = countMap.get("2-14") != null ? countMap.get("2-14")[1] : 0L;

			dataRejectedList.add(icRecomToOtherSchema);
			icCountUnder7Days.add(icRecomToOtherSchemaUnder7Days);
			icCountGreater7Days.add(icRecomToOtherSchemaGreater7Days);

			// PSC Rejected
			icRejected = barchartCountMap.get("2-29") != null ? barchartCountMap.get("2-29")[0] : 0L;
			icRejectedUnder7Days = countMap.get("2-15") != null ? countMap.get("2-15")[0] : 0L;
			icRejectedGreater7Days = countMap.get("2-15") != null ? countMap.get("2-15")[1] : 0L;

//			dataSubmissionRejectedList.add(pscRejected);
			icCountUnder7Days.add(icRejectedUnder7Days);
			icCountGreater7Days.add(icRejectedGreater7Days);

			// PSC
			// Approved For PSC
			approvedForPSCPending = barchartCountMap.get("2-13") != null ? barchartCountMap.get("2-13")[0] : 0L;
			approvedForPSCPendingUnder7Days = countMap.get("2-13") != null ? countMap.get("2-13")[0] : 0L;
			approvedForPSCPendingGreater7Days = countMap.get("2-13") != null ? countMap.get("2-13")[1] : 0L;

			dataPendingList.add(approvedForPSCPending);
			pscCountUnder7Days.add(approvedForPSCPendingUnder7Days);
			pscCountGreater7Days.add(approvedForPSCPendingGreater7Days);

			// Approved For LDD
			approvedForDD = barchartCountMap.get("2-16") != null ? barchartCountMap.get("2-16")[0] : 0L;
			approvedForDDUnder7Days = countMap.get("2-16") != null ? countMap.get("2-16")[0] : 0L;
			approvedForDDGreater7Days = countMap.get("2-16") != null ? countMap.get("2-16")[1] : 0L;

//			dataApprovedList.add(approvedForDD);
			pscCountUnder7Days.add(approvedForDDUnder7Days);
			pscCountGreater7Days.add(approvedForDDGreater7Days);

			// PSC Recommended to Other Schemes
			pscRecomToOtherSchema = barchartCountMap.get("2-30") != null ? barchartCountMap.get("2-30")[0] : 0L;
			pscRecomToOtherSchemaUnder7Days = countMap.get("2-30") != null ? countMap.get("2-30")[0] : 0L;
			pscRecomToOtherSchemaGreater7Days = countMap.get("2-30") != null ? countMap.get("2-30")[1] : 0L;

			dataRejectedList.add(pscRecomToOtherSchema);
			pscCountUnder7Days.add(pscRecomToOtherSchemaUnder7Days);
			pscCountGreater7Days.add(pscRecomToOtherSchemaGreater7Days);

			// PSC Rejected
			pscRejected = barchartCountMap.get("2-15") != null ? barchartCountMap.get("2-15")[0] : 0L;
			pscRejectedUnder7Days = countMap.get("2-15") != null ? countMap.get("2-15")[0] : 0L;
			pscRejectedGreater7Days = countMap.get("2-15") != null ? countMap.get("2-15")[1] : 0L;

			pscCountUnder7Days.add(pscRejectedUnder7Days);
			pscCountGreater7Days.add(pscRejectedGreater7Days);

			// LDD & FDD
			approvedForDD = barchartCountMap.get("2-16") != null ? barchartCountMap.get("2-16")[0] : 0L;
			approvedForDDPendingUnder7Days = countMap.get("2-16") != null ? countMap.get("2-16")[0] : 0L;
			approvedForDDPendingGreater7Days = countMap.get("2-16") != null ? countMap.get("2-16")[1] : 0L;

			ddCountUnder7Days.add(approvedForDDPendingUnder7Days);
			ddCountGreater7Days.add(approvedForDDPendingGreater7Days);

			// LDD && FDD
			// Details Submitted By Startup
			ddDetailsSubByStartup = barchartCountMap.get("2-17") != null ? barchartCountMap.get("2-17")[0] : 0L;
			ddDetailsSubByStartupUnder7Days = countMap.get("2-17") != null ? countMap.get("2-17")[0] : 0L;
			ddDetailsSubByStartupGreater7Days = countMap.get("2-17") != null ? countMap.get("2-17")[1] : 0L;

			ddCountUnder7Days.add(ddDetailsSubByStartupUnder7Days);
			ddCountGreater7Days.add(ddDetailsSubByStartupGreater7Days);

			// Report Under Review
			ddReportUnderReview = barchartCountMap.get("2-18") != null ? barchartCountMap.get("2-18")[0] : 0L;
			ddReportUnderReviewUnder7Days = countMap.get("2-18") != null ? countMap.get("2-18")[0] : 0L;
			ddReportUnderReviewGreater7Days = countMap.get("2-18") != null ? countMap.get("2-18")[1] : 0L;
			ddCountUnder7Days.add(ddReportUnderReviewUnder7Days);
			ddCountGreater7Days.add(ddReportUnderReviewGreater7Days);
			// Ldd Report Under Review
			ddReportUnderReviewUnder7Days = ddReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "LDD-REPORT", 17, false);
			ddReportUnderReviewGreater7Days = ddReportUnderReviewGreater7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "LDD-REPORT", 17, true);

			ddCountUnder7Days.add(ddReportUnderReviewUnder7Days);
			ddCountGreater7Days.add(ddReportUnderReviewGreater7Days);

			// LDD report under review
			ddReportUnderReviewUnder7Days = countMap.get("2-18") != null ? countMap.get("2-18")[0] : 0L;
			ddReportUnderReviewGreater7Days = countMap.get("2-18") != null ? countMap.get("2-18")[1] : 0L;

			fddReportUnderReviewUnder7Days = ddReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "FDD-REPORT", 17, false);
			fddReportUnderReviewGreater7Days = ddReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "FDD-REPORT", 17, true);

			ddCountUnder7Days.add(fddReportUnderReviewUnder7Days);
			ddCountGreater7Days.add(fddReportUnderReviewGreater7Days);

			ddPending = approvedForDD + ddDetailsSubByStartup + ddReportUnderReview;
			dataPendingList.add(ddPending);

			// recommended to other scheme
			ddRecomToOtherSchema = barchartCountMap.get("2-19") != null ? barchartCountMap.get("2-19")[0] : 0L;
			ddRecomToOtherSchemaUnder7Days = countMap.get("2-19") != null ? countMap.get("2-19")[0] : 0L;
			ddRecomToOtherSchemaGreater7Days = countMap.get("2-19") != null ? countMap.get("2-19")[1] : 0L;

			dataRejectedList.add(ddRecomToOtherSchema);
			ddCountUnder7Days.add(ddRecomToOtherSchemaUnder7Days);
			ddCountGreater7Days.add(ddRecomToOtherSchemaGreater7Days);

			// LDD & FDD CP
			approvedForCP = barchartCountMap.get("2-20") != null ? barchartCountMap.get("2-20")[0] : 0L;
			approvedForCPPendingUnder7Days = countMap.get("2-20") != null ? countMap.get("2-20")[0] : 0L;
			approvedForCPPendingGreater7Days = countMap.get("2-20") != null ? countMap.get("2-20")[1] : 0L;

			cpCountUnder7Days.add(approvedForCPPendingUnder7Days);
			cpCountGreater7Days.add(approvedForCPPendingGreater7Days);

			cpDetailsSubByStartup = barchartCountMap.get("2-31") != null ? barchartCountMap.get("2-31")[0] : 0L;
			cpDetailsSubByStartupUnder7Days = countMap.get("2-31") != null ? countMap.get("2-31")[0] : 0L;
			cpDetailsSubByStartupGreater7Days = countMap.get("2-31") != null ? countMap.get("2-31")[1] : 0L;
			cpCountUnder7Days.add(cpDetailsSubByStartupUnder7Days);
			cpCountGreater7Days.add(cpDetailsSubByStartupGreater7Days);

			// Report Under Review
			cpReportUnderReview = barchartCountMap.get("2-21") != null ? barchartCountMap.get("2-21")[0] : 0L;
			cpReportUnderReviewUnder7Days = countMap.get("2-21") != null ? countMap.get("2-21")[0] : 0L;
			cpReportUnderReviewGreater7Days = countMap.get("2-21") != null ? countMap.get("2-21")[1] : 0L;
			cpCountUnder7Days.add(cpReportUnderReviewUnder7Days);
			cpCountGreater7Days.add(cpReportUnderReviewGreater7Days);
			// ldd cp
			cpReportUnderReviewUnder7Days = cpReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CP-LDD-REPORT", 31, false);
			cpReportUnderReviewGreater7Days = cpReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CP-LDD-REPORT", 31, true);
			cpCountUnder7Days.add(cpReportUnderReviewUnder7Days);
			cpCountGreater7Days.add(cpReportUnderReviewGreater7Days);

			cpReportUnderReviewUnder7Days = countMap.get("2-21") != null ? countMap.get("2-21")[0] : 0L;
			cpReportUnderReviewGreater7Days = countMap.get("2-21") != null ? countMap.get("2-21")[1] : 0L;
			// fdd cp
			fddCpReportUnderReviewUnder7Days = cpReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CP-FDD-REPORT", 31, false);
			fddcpReportUnderReviewGreater7Days = cpReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CP-FDD-REPORT", 31, true);

			cpCountUnder7Days.add(fddCpReportUnderReviewUnder7Days);
			cpCountGreater7Days.add(fddcpReportUnderReviewGreater7Days);

			cpPending = approvedForCP + cpReportUnderReview + cpDetailsSubByStartup;
			dataPendingList.add(cpPending);

			// recommended to other scheme
			cpRecomToOtherSchema = barchartCountMap.get("2-23") != null ? barchartCountMap.get("2-23")[0] : 0L;
			cpRecomToOtherSchemaUnder7Days = countMap.get("2-23") != null ? countMap.get("2-23")[0] : 0L;
			cpRecomToOtherSchemaGreater7Days = countMap.get("2-23") != null ? countMap.get("2-23")[1] : 0L;

			dataRejectedList.add(cpRecomToOtherSchema);
			cpCountUnder7Days.add(cpRecomToOtherSchemaUnder7Days);
			cpCountGreater7Days.add(cpRecomToOtherSchemaGreater7Days);

			// FS
			// Moved To CP Stage
			movedToCPStagePending = barchartCountMap.get("2-22") != null ? barchartCountMap.get("2-22")[0] : 0L;
			movedToCPStagePendingUnder7Days = countMap.get("2-22") != null ? countMap.get("2-22")[0] : 0L;
			movedToCPStagePendingGreater7Days = countMap.get("2-22") != null ? countMap.get("2-22")[1] : 0L;

			dataPendingList.add(movedToCPStagePending);
			fsCountUnder7Days.add(movedToCPStagePendingUnder7Days);
			fsCountGreater7Days.add(movedToCPStagePendingGreater7Days);

			// FS Approved
//			fundSanctionedApproved = barchartCountMap.get("2-24") != null ? barchartCountMap.get("2-24")[0] : 0L;
			fundSanctionedApprovedUnder7Days = countMap.get("2-24") != null ? countMap.get("2-24")[0] : 0L;
			fundSanctionedApprovedGreater7Days = countMap.get("2-24") != null ? countMap.get("2-24")[1] : 0L;

			fdCountUnder7Days.add(fundSanctionedApprovedUnder7Days);
			fdCountGreater7Days.add(fundSanctionedApprovedGreater7Days);
			// FD
			// FD Pending
			fundSanctionedPending = barchartCountMap.get("2-24") != null ? barchartCountMap.get("2-24")[0] : 0L;
			fundSanctionedPendingUnder7Days = countMap.get("2-24") != null ? countMap.get("2-24")[0] : 0L;
			fundSanctionedPendingGreater7Days = countMap.get("2-24") != null ? countMap.get("2-24")[1] : 0L;

			dataPendingList.add(fundSanctionedPending);

			// FD Approved cs
//			fundDisbursedApproved = barchartCountMap.get("2-26") != null ? barchartCountMap.get("2-26")[0] : 0L;
//			fundDisbursedApprovedUnder7Days = countMap.get("2-26") != null ? countMap.get("2-26")[0] : 0L;
//			fundDisbursedApprovedGreater7Days = countMap.get("2-26") != null ? countMap.get("2-26")[1] : 0L;

			// cs
			approvedforcs = barchartCountMap.get("2-26") != null ? barchartCountMap.get("2-26")[0] : 0L;
			csApprovedUnder7Days = countMap.get("2-26") != null ? countMap.get("2-26")[0] : 0L;
			csApprovedGreater7Days = countMap.get("2-26") != null ? countMap.get("2-26")[1] : 0L;
			csCountUnder7Days.add(csApprovedUnder7Days);
			csCountGreater7Days.add(csApprovedGreater7Days);

			// cs details sumbitted
			csDetailsSubmitted = barchartCountMap.get("2-32") != null ? barchartCountMap.get("2-32")[0] : 0L;
			csDetailsSubmittedUnder7Days = countMap.get("2-32") != null ? countMap.get("2-32")[0] : 0L;
			csDetailsSubmittedGreater7Days = countMap.get("2-32") != null ? countMap.get("2-32")[1] : 0L;
			csCountUnder7Days.add(csDetailsSubmittedUnder7Days);
			csCountGreater7Days.add(csDetailsSubmittedGreater7Days);

			// cs report submitted
			csUploaded = barchartCountMap.get("2-27") != null ? barchartCountMap.get("2-27")[0] : 0L;
			csUploadedUnder7Days = countMap.get("2-27") != null ? countMap.get("2-27")[0] : 0L;
			csUploadedGreater7Days = countMap.get("2-27") != null ? countMap.get("2-27")[1] : 0L;
			csCountUnder7Days.add(csUploadedUnder7Days);
			csCountGreater7Days.add(csUploadedGreater7Days);
			// Report Under Review
			csUploadedUnder7Days = countMap.get("2-27") != null ? countMap.get("2-27")[0] : 0L;
			csUploadedGreater7Days = countMap.get("2-27") != null ? countMap.get("2-27")[1] : 0L;
			csLddSubmittedUnder7Days = csUploadedUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CS-LDD-REPORT", 32, false);
			csLddSubmittedGreater7Days = csUploadedGreater7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CS-LDD-REPORT", 32, true);

			csCountUnder7Days.add(csLddSubmittedUnder7Days);
			csCountGreater7Days.add(csLddSubmittedGreater7Days);

			csUploaded = barchartCountMap.get("2-27") != null ? barchartCountMap.get("2-27")[0] : 0L;
			csUploadedUnder7Days = countMap.get("2-27") != null ? countMap.get("2-27")[0] : 0L;
			csUploadedGreater7Days = countMap.get("2-27") != null ? countMap.get("2-27")[1] : 0L;

			// fdd cp
			csFddSubmittedUnder7Days = csUploaded
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CP-FDD-REPORT", 32, false);
			csFddSubmittedGreater7Days = csUploaded
					+ getUnderReviewStartupsCount(scstDashboardDTO, "CP-FDD-REPORT", 32, true);

			csCountUnder7Days.add(csFddSubmittedUnder7Days);
			csCountGreater7Days.add(csFddSubmittedGreater7Days);

			dataPendingList.add(approvedforcs + csDetailsSubmitted + csUploaded);
			dataApprovedList.addAll(Arrays.asList(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L,
					(approvedforcs + csDetailsSubmitted + csUploaded), 0L));
			dataSubmissionRejectedList.addAll(
					Arrays.asList(validationRejected, 0L, 0L, 0L, 0L, icRejected, pscRejected, 0L, 0L, 0L, 0L, 0L));

			dataRejectedList.addAll(Arrays.asList(0L, 0L, 0L));

			pendingBarChart.setName("Inprogress");
			pendingBarChart.setData(dataPendingList);
			barChartGraphDTOList.add(pendingBarChart);

			rejectedBarChart.setName("Recommended to other Schemes");
			rejectedBarChart.setData(dataRejectedList);
			barChartGraphDTOList.add(rejectedBarChart);

			submissionRejectedBarChart.setName("Rejected");
			submissionRejectedBarChart.setData(dataSubmissionRejectedList);
			barChartGraphDTOList.add(submissionRejectedBarChart);

			approvedBarChart.setName("Approved");
			approvedBarChart.setData(dataApprovedList);
			barChartGraphDTOList.add(approvedBarChart);

			dashboardGraphDTO.setSeries(barChartGraphDTOList);
			dashboardGraphDTO.setCategories(categoryList);

			scstDashboardDTO.setBarChart(dashboardGraphDTO);

			scstDashboardDTO.setValidationUnder7Days(validationCountUnder7Days);
			scstDashboardDTO.setValidationGreater7Days(validationCountGreater7Days);

			scstDashboardDTO.setEvaluationUnder7Days(evaluationJuryCountUnder7Days);
			scstDashboardDTO.setEvaluationGreater7Days(evaluationJuryCountGreater7Days);

			scstDashboardDTO.setBddFirstConnectUnder7Days(bddFirstCountUnder7Days);
			scstDashboardDTO.setBddFirstConnectGreater7Days(bddFirstCountGreater7Days);

			scstDashboardDTO.setBddDeepDiveUnder7Days(bddDeepDiveCountUnder7Days);
			scstDashboardDTO.setBddDeepDiveGreater7Days(bddDeepDiveCountGreater7Days);

			scstDashboardDTO.setIcUnder7Days(icCountUnder7Days);
			scstDashboardDTO.setIcGreater7Days(icCountGreater7Days);

			scstDashboardDTO.setPscUnder7Days(pscCountUnder7Days);
			scstDashboardDTO.setPscGreater7Days(pscCountGreater7Days);

			scstDashboardDTO.setDdUnder7Days(ddCountUnder7Days);
			scstDashboardDTO.setDdGreater7Days(ddCountGreater7Days);

			scstDashboardDTO.setCpUnder7Days(cpCountUnder7Days);
			scstDashboardDTO.setCpGreater7Days(cpCountGreater7Days);

			scstDashboardDTO.setFddUnder7Days(fddCountUnder7Days);
			scstDashboardDTO.setFddGreater7Days(fddCountGreater7Days);

			scstDashboardDTO.setFsUnder7Days(fsCountUnder7Days);
			scstDashboardDTO.setFsGreater7Days(fsCountGreater7Days);

			scstDashboardDTO.setFdUnder7Days(fdCountUnder7Days);
			scstDashboardDTO.setFdGreater7Days(fdCountGreater7Days);

			scstDashboardDTO.setCsUnder7Days(csCountUnder7Days);
			scstDashboardDTO.setCsGreater7Days(csCountGreater7Days);

		} else {
			scstDashboardDTO.setTotalStartups(0L);
			List<Long> setTwoZero = Arrays.asList(0L, 0L);
			List<Long> setThreeZero = Arrays.asList(0L, 0L, 0L);
			List<Long> setFiveZero = Arrays.asList(0L, 0L, 0L, 0L, 0L);
			List<Long> setElevenZero = Arrays.asList(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);

			pendingBarChart.setName("Inprogress");
			pendingBarChart.setData(setElevenZero);
			barChartGraphDTOList.add(pendingBarChart);

			approvedBarChart.setName("Approved");
			approvedBarChart.setData(setElevenZero);
			barChartGraphDTOList.add(approvedBarChart);

			rejectedBarChart.setName("Rejected");
			rejectedBarChart.setData(setElevenZero);
			barChartGraphDTOList.add(rejectedBarChart);

			dashboardGraphDTO.setSeries(barChartGraphDTOList);
			dashboardGraphDTO.setCategories(categoryList);

			scstDashboardDTO.setBarChart(dashboardGraphDTO);

			scstDashboardDTO.setValidationUnder7Days(setThreeZero);
			scstDashboardDTO.setValidationGreater7Days(setThreeZero);

			scstDashboardDTO.setEvaluationUnder7Days(setThreeZero);
			scstDashboardDTO.setEvaluationGreater7Days(setThreeZero);

			scstDashboardDTO.setBddFirstConnectUnder7Days(setFiveZero);
			scstDashboardDTO.setBddFirstConnectGreater7Days(setFiveZero);

			scstDashboardDTO.setBddDeepDiveUnder7Days(setFiveZero);
			scstDashboardDTO.setBddDeepDiveGreater7Days(setFiveZero);

			scstDashboardDTO.setIcUnder7Days(setThreeZero);
			scstDashboardDTO.setIcGreater7Days(setThreeZero);

			scstDashboardDTO.setPscUnder7Days(setThreeZero);
			scstDashboardDTO.setPscGreater7Days(setThreeZero);

			scstDashboardDTO.setDdUnder7Days(setFiveZero);
			scstDashboardDTO.setDdGreater7Days(setFiveZero);

			scstDashboardDTO.setFsUnder7Days(setTwoZero);
			scstDashboardDTO.setFsGreater7Days(setTwoZero);

			scstDashboardDTO.setFdUnder7Days(setTwoZero);
			scstDashboardDTO.setFdGreater7Days(setTwoZero);
		}

		validationLabelsUnder7Days.add("Inprogress");
		validationLabelsUnder7Days.add("Approved");
		validationLabelsUnder7Days.add("Rejected");

		validationLabelsGreater7Days.add("Inprogress");
		validationLabelsGreater7Days.add("Approved");
		validationLabelsGreater7Days.add("Rejected");

		evaluationLabelsUnder7Days.add("Inprogress");
		evaluationLabelsUnder7Days.add("BDD");
		evaluationLabelsUnder7Days.add("Mentoring");

		evaluationLabelsGreater7Days.add("Inprogress");
		evaluationLabelsGreater7Days.add("BDD");
		evaluationLabelsGreater7Days.add("Mentoring");

		bddFirstLabelsUnder7Days.add("Recommended to BDD");
		bddFirstLabelsUnder7Days.add("Submitted by Startup");
		bddFirstLabelsUnder7Days.add("Report Under Review");
		bddFirstLabelsUnder7Days.add("First Connect Approved");
		bddFirstLabelsUnder7Days.add("Recommended to Mentorship");

		bddFirstLabelsGreater7Days.add("Recommended to BDD");
		bddFirstLabelsGreater7Days.add("Submitted by Startup");
		bddFirstLabelsGreater7Days.add("Report Under Review");
		bddFirstLabelsGreater7Days.add("First Connect Approved");
		bddFirstLabelsGreater7Days.add("Recommended to Mentorship");

		bddDeepDiveLabelsUnder7Days.add("Approved for BDD Deep Dive");
		bddDeepDiveLabelsUnder7Days.add("Details Submitted by Startup");
		bddDeepDiveLabelsUnder7Days.add("Report under Review");
		bddDeepDiveLabelsUnder7Days.add("Approved for IC");
		bddDeepDiveLabelsUnder7Days.add("Recommended to Mentorship");

		bddDeepDiveLabelsGreater7Days.add("Approved for BDD Deep Dive");
		bddDeepDiveLabelsGreater7Days.add("Details Submitted by Startup");
		bddDeepDiveLabelsGreater7Days.add("Report under Review");
		bddDeepDiveLabelsGreater7Days.add("Approved for IC");
		bddDeepDiveLabelsGreater7Days.add("Recommended to Mentorship");

		icLabelsUnder7Days.add("Inprogress");
		icLabelsUnder7Days.add("Approved");
		icLabelsUnder7Days.add("Recommended to Mentorship");
		icLabelsUnder7Days.add("Rejected");

		icLabelsGreater7Days.add("Inprogress");
		icLabelsGreater7Days.add("Approved");
		icLabelsGreater7Days.add("Recommended to Mentorship");
		icLabelsGreater7Days.add("Rejected");

		pscLabelsUnder7Days.add("Inprogress");
		pscLabelsUnder7Days.add("Approved");
		pscLabelsUnder7Days.add("Recommended to Mentorship");
		pscLabelsUnder7Days.add("Rejected");

		pscLabelsGreater7Days.add("Inprogress");
		pscLabelsGreater7Days.add("Approved");
		pscLabelsGreater7Days.add("Recommended to Mentorship");
		pscLabelsGreater7Days.add("Rejected");

		ddLabelsUnder7Days.add("Approved for LDD & FDD");
		ddLabelsUnder7Days.add("Details Submitted by Startup");
		ddLabelsUnder7Days.add("LDD & FDD Report under review");
		ddLabelsUnder7Days.add("LDD Report Submitted");
		ddLabelsUnder7Days.add("FDD Report Submitted");
		ddLabelsUnder7Days.add("Recommended to Mentorship");

		ddLabelsGreater7Days.add("Approved for LDD & FDD");
		ddLabelsGreater7Days.add("Details Submitted by Startup");
		ddLabelsGreater7Days.add("LDD & FDD Report under review");
		ddLabelsGreater7Days.add("LDD Report Submitted");
		ddLabelsGreater7Days.add("FDD Report Submitted");
		ddLabelsGreater7Days.add("Recommended to Mentorship");

		fsLabelsUnder7Days.add("Inprogress");
		fsLabelsUnder7Days.add("Approved");

		fsLabelsGreater7Days.add("Inprogress");
		fsLabelsGreater7Days.add("Approved");

		fdLabelsUnder7Days.add("Inprogress");
		fdLabelsUnder7Days.add("Approved");

		fdLabelsGreater7Days.add("Inprogress");
		fdLabelsGreater7Days.add("Approved");

		cpLabelsUnder7Days.add("Approved for CP");
		cpLabelsUnder7Days.add("Details Submitted by Startup");
		cpLabelsUnder7Days.add("LDD & FDD CP Report Under Review");
		cpLabelsUnder7Days.add("LDD CP Report Submitted");
		cpLabelsUnder7Days.add("FDD CP Report Submitted");
		cpLabelsUnder7Days.add("Recommended to Mentorship");

		cpLabelsGreater7Days.add("Approved for CP");
		cpLabelsGreater7Days.add("Details Submitted by Startup");
		cpLabelsGreater7Days.add("LDD & FDD CP Report Under Review");
		cpLabelsGreater7Days.add("LDD CP Report Submitted");
		cpLabelsGreater7Days.add("FDD CP Report Submitted");
		cpLabelsGreater7Days.add("Recommended to Mentorship");

		csLabelsUnder7Days.add("Approved for CS");
		csLabelsUnder7Days.add("Details Submitted by Startup");
		csLabelsUnder7Days.add("CS Uploaded");
		csLabelsUnder7Days.add("LDD CS Report Submitted");
		csLabelsUnder7Days.add("FDD CS Report Submitted");

		csLabelsGreater7Days.add("Approved for CS");
		csLabelsGreater7Days.add("Details Submitted by Startup");
		csLabelsGreater7Days.add("CS Uploaded");
		csLabelsGreater7Days.add("LDD CS Report Submitted");
		csLabelsGreater7Days.add("LDD CS Report Submitted");

		scstDashboardDTO.setValidationUnder7DaysLabels(validationLabelsUnder7Days);
		scstDashboardDTO.setValidationGreater7DaysLabels(validationLabelsGreater7Days);

		scstDashboardDTO.setEvaluationUnder7DaysLabels(evaluationLabelsUnder7Days);
		scstDashboardDTO.setEvaluationGreater7DaysLabels(evaluationLabelsGreater7Days);

		scstDashboardDTO.setBddFirstConnectUnder7DaysLabels(bddFirstLabelsUnder7Days);
		scstDashboardDTO.setBddFirstConnectGreater7DaysLabels(bddFirstLabelsGreater7Days);

		scstDashboardDTO.setBddDeepDiveUnder7DaysLabels(bddDeepDiveLabelsUnder7Days);
		scstDashboardDTO.setBddDeepDiveGreater7DaysLabels(bddDeepDiveLabelsGreater7Days);

		scstDashboardDTO.setIcUnder7DaysLabels(icLabelsUnder7Days);
		scstDashboardDTO.setIcGreater7DaysLabels(icLabelsGreater7Days);

		scstDashboardDTO.setPscUnder7DaysLabels(pscLabelsUnder7Days);
		scstDashboardDTO.setPscGreater7DaysLabels(pscLabelsGreater7Days);

		scstDashboardDTO.setDdUnder7DaysLabels(ddLabelsUnder7Days);
		scstDashboardDTO.setDdGreater7DaysLabels(ddLabelsGreater7Days);

//		scstDashboardDTO.setFddUnder7DaysLabels(fddLabelsUnder7Days);
//		scstDashboardDTO.setFddGreater7DaysLabels(fddLabelsGreater7Days);

		scstDashboardDTO.setCpUnder7DaysLabels(cpLabelsUnder7Days);
		scstDashboardDTO.setCpGreater7DaysLabels(cpLabelsGreater7Days);

		scstDashboardDTO.setFsUnder7DaysLabels(fsLabelsUnder7Days);
		scstDashboardDTO.setFsGreater7DaysLabels(fsLabelsGreater7Days);

		scstDashboardDTO.setFdUnder7DaysLabels(fdLabelsUnder7Days);
		scstDashboardDTO.setFdGreater7DaysLabels(fdLabelsGreater7Days);

		scstDashboardDTO.setCsUnder7DaysLabels(csLabelsUnder7Days);
		scstDashboardDTO.setCsGreater7DaysLabels(csLabelsGreater7Days);
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		scstDashboardDTO.setResponse(response);
		return new ResponseEntity<ScstDashboardDTO>(scstDashboardDTO, HttpStatus.OK);

	}

	public ResponseEntity<ScstDashboardDTO> scstDashboard(ScstDashboardDTO scstDashboardDTO) {

		Long totalStartups = 0L;

		Long validationPending = 0L;
		Long validationApproved = 0L;
		Long validationRejected = 0L;

		Long validationPendingUnder7Days = 0L;
		Long validationApprovedUnder7Days = 0L;
		Long validationRejectedUnder7Days = 0L;

		Long validationPendingGreater7Days = 0L;
		Long validationApprovedGreater7Days = 0L;
		Long validationRejectedGreater7Days = 0L;

		Long evaluationPendingJury = 0L;
		Long evaluationPendingAdmin = 0L;
		Long evaluationBDD = 0L;
		Long evaluationMentoring = 0L;

		Long evaluationPendingJuryUnder7Days = 0L;
		Long evaluationPendingAdminUnder7Days = 0L;
		Long evaluationPendingJuryAdminUnder7Days = 0L;
		Long evaluationBDDUnder7Days = 0L;
		Long evaluationMentoringUnder7Days = 0L;

		Long evaluationPendingJuryGreater7Days = 0L;
		Long evaluationPendingAdminGreater7Days = 0L;
		Long evaluationPendingJuryAdminGreater7Days = 0L;
		Long evaluationBDDGreater7Days = 0L;
		Long evaluationMentoringGreater7Days = 0L;

		Long recommendedToBDD = 0L;
		Long bddSubmittedByStartup = 0L;
		Long bddReportUnderReview = 0L;
		Long bddFirstConnectPending = 0L;
		Long bddFirstConnectApproved = 0L;
		Long bddFirstConnectRejected = 0L;

		Long recommendedToBDDUnder7Days = 0L;
		Long bddSubmittedByStartupUnder7Days = 0L;
		Long bddReportUnderReviewUnder7Days = 0L;
		Long bddFirstConnectApprovedUnder7Days = 0L;
		Long bddFirstConnectRejectedUnder7Days = 0L;

		Long recommendedToBDDGreater7Days = 0L;
		Long bddSubmittedByStartupGreater7Days = 0L;
		Long bddReportUnderReviewGreater7Days = 0L;
		Long bddFirstConnectApprovedGreater7Days = 0L;
		Long bddFirstConnectRejectedGreater7Days = 0L;

		Long approvedForBDDDeepDive = 0L;
		Long bddDeepDetailsSubByStartup = 0L;
		Long bddDeepDiveReportUnderReview = 0L;
		Long bddDeepDivePending = 0L;
		Long bddDeepDiveApproved = 0L;
		Long bddDeepDiveRejected = 0L;

		Long approvedForBDDDeepDiveUnder7Days = 0L;
		Long bddDeepDetailsSubByStartupUnder7Days = 0L;
		Long bddDeepDiveReportUnderReviewUnder7Days = 0L;
		Long bddDeepDiveApprovedUnder7Days = 0L;
		Long bddDeepDiveRejectedUnder7Days = 0L;

		Long approvedForBDDDeepDiveGreater7Days = 0L;
		Long bddDeepDetailsSubByStartupGreater7Days = 0L;
		Long bddDeepDiveReportUnderReviewGreater7Days = 0L;
		Long bddDeepDiveApprovedGreater7Days = 0L;
		Long bddDeepDiveRejectedGreater7Days = 0L;

		Long approvedForIc = 0L;
		Long approvedForPSC = 0L;
		Long icRecomToOtherSchema = 0L;
		Long icRejected = 0L;

		Long approvedForIcUnder7Days = 0L;
		Long approvedForPSCUnder7Days = 0L;
		Long icRecomToOtherSchemaUnder7Days = 0L;
		Long icRejectedUnder7Days = 0L;

		Long approvedForIcGreater7Days = 0L;
		Long approvedForPSCGreater7Days = 0L;
		Long icRecomToOtherSchemaGreater7Days = 0L;
		Long icRejectedGreater7Days = 0L;

		Long approvedForPSCPending = 0L;
		Long approvedForLDD = 0L;
		Long pscRejected = 0L;
		Long pscRecomToOtherSchema = 0L;

		Long approvedForPSCPendingUnder7Days = 0L;
		Long approvedForLDDUnder7Days = 0L;
		Long pscRejectedUnder7Days = 0L;
		Long pscRecomToOtherSchemaUnder7Days = 0L;

		Long approvedForPSCPendingGreater7Days = 0L;
		Long approvedForLDDGreater7Days = 0L;
		Long pscRejectedGreater7Days = 0L;
		Long pscRecomToOtherSchemaGreater7Days = 0L;

		Long lddDetailsSubByStartup = 0L;
		Long lddReportUnderReview = 0L;
		Long approvedForLDDPending = 0L;
		Long lddPending = 0L;
		Long approvedForFDD = 0L;
		Long lddRecomToOtherSchema = 0L;

		Long lddDetailsSubByStartupUnder7Days = 0L;
		Long lddReportUnderReviewUnder7Days = 0L;
		Long approvedForLDDPendingUnder7Days = 0L;
		Long approvedForFDDUnder7Days = 0L;
		Long lddRecomToOtherSchemaUnder7Days = 0L;

		Long lddDetailsSubByStartupGreater7Days = 0L;
		Long lddReportUnderReviewGreater7Days = 0L;
		Long approvedForLDDPendingGreater7Days = 0L;
		Long approvedForFDDGreater7Days = 0L;
		Long lddRecomToOtherSchemaGreater7Days = 0L;

		Long approvedForFDDPending = 0L;
		Long fddDetailsSubByStartup = 0L;
		Long fddReportUnderReview = 0L;
		Long fddPending = 0L;
		Long movedToCPStage = 0L;
		Long fddRecomToOtherSchema = 0L;

		Long approvedForFDDPendingUnder7Days = 0L;
		Long fddDetailsSubByStartupUnder7Days = 0L;
		Long fddReportUnderReviewUnder7Days = 0L;
		Long movedToCPStageUnder7Days = 0L;
		Long fddRecomToOtherSchemaUnder7Days = 0L;

		Long approvedForFDDPendingGreater7Days = 0L;
		Long fddDetailsSubByStartupGreater7Days = 0L;
		Long fddReportUnderReviewGreater7Days = 0L;
		Long movedToCPStageGreater7Days = 0L;
		Long fddRecomToOtherSchemaGreater7Days = 0L;

		Long movedToCPStagePending = 0L;
		Long fundSanctionedApproved = 0L;

		Long movedToCPStagePendingUnder7Days = 0L;
		Long fundSanctionedApprovedUnder7Days = 0L;

		Long movedToCPStagePendingGreater7Days = 0L;
		Long fundSanctionedApprovedGreater7Days = 0L;

		Long fundSanctionedPending = 0L;
		Long fundDisbursedApproved = 0L;

		Long fundSanctionedPendingUnder7Days = 0L;
		Long fundDisbursedApprovedUnder7Days = 0L;

		Long fundSanctionedPendingGreater7Days = 0L;
		Long fundDisbursedApprovedGreater7Days = 0L;

		List<String> validationLabelsUnder7Days = new ArrayList<>();
		List<String> evaluationLabelsUnder7Days = new ArrayList<>();
		List<String> bddFirstLabelsUnder7Days = new ArrayList<>();
		List<String> bddDeepDiveLabelsUnder7Days = new ArrayList<>();
		List<String> icLabelsUnder7Days = new ArrayList<>();
		List<String> pscLabelsUnder7Days = new ArrayList<>();
		List<String> lddLabelsUnder7Days = new ArrayList<>();
		List<String> fddLabelsUnder7Days = new ArrayList<>();
		List<String> fsLabelsUnder7Days = new ArrayList<>();
		List<String> fdLabelsUnder7Days = new ArrayList<>();

		List<String> validationLabelsGreater7Days = new ArrayList<>();
		List<String> evaluationLabelsGreater7Days = new ArrayList<>();
		List<String> bddFirstLabelsGreater7Days = new ArrayList<>();
		List<String> bddDeepDiveLabelsGreater7Days = new ArrayList<>();
		List<String> icLabelsGreater7Days = new ArrayList<>();
		List<String> pscLabelsGreater7Days = new ArrayList<>();
		List<String> lddLabelsGreater7Days = new ArrayList<>();
		List<String> fddLabelsGreater7Days = new ArrayList<>();
		List<String> fsLabelsGreater7Days = new ArrayList<>();
		List<String> fdLabelsGreater7Days = new ArrayList<>();

		List<Long> validationCountUnder7Days = new ArrayList<>();
		List<Long> evaluationJuryCountUnder7Days = new ArrayList<>();
		List<Long> bddFirstCountUnder7Days = new ArrayList<>();
		List<Long> bddDeepDiveCountUnder7Days = new ArrayList<>();
		List<Long> icCountUnder7Days = new ArrayList<>();
		List<Long> pscCountUnder7Days = new ArrayList<>();
		List<Long> lddCountUnder7Days = new ArrayList<>();
		List<Long> fddCountUnder7Days = new ArrayList<>();
		List<Long> fsCountUnder7Days = new ArrayList<>();
		List<Long> fdCountUnder7Days = new ArrayList<>();

		List<Long> validationCountGreater7Days = new ArrayList<>();
		List<Long> evaluationJuryCountGreater7Days = new ArrayList<>();
		List<Long> bddFirstCountGreater7Days = new ArrayList<>();
		List<Long> bddDeepDiveCountGreater7Days = new ArrayList<>();
		List<Long> icCountGreater7Days = new ArrayList<>();
		List<Long> pscCountGreater7Days = new ArrayList<>();
		List<Long> lddCountGreater7Days = new ArrayList<>();
		List<Long> fddCountGreater7Days = new ArrayList<>();
		List<Long> fsCountGreater7Days = new ArrayList<>();
		List<Long> fdCountGreater7Days = new ArrayList<>();

		DashboardGraphDTO dashboardGraphDTO = new DashboardGraphDTO();
		BarChartGraphDTO pendingBarChart = new BarChartGraphDTO();
		BarChartGraphDTO approvedBarChart = new BarChartGraphDTO();
		BarChartGraphDTO rejectedBarChart = new BarChartGraphDTO();
		BarChartGraphDTO submissionRejectedBarChart = new BarChartGraphDTO();
		List<BarChartGraphDTO> barChartGraphDTOList = new ArrayList<>();
		List<Long> dataPendingList = new ArrayList<>();
		List<Long> dataApprovedList = new ArrayList<>();
		List<Long> dataRejectedList = new ArrayList<>();
		List<Long> dataSubmissionRejectedList = new ArrayList<>();
		List<Object[]> objectList = null;
		List<Object[]> barchartObjectList = null;
		List<String> categoryList = Arrays.asList("Screening/Validation", "Evaluation - Jury", "Evaluation - Admin",
				"BDD - First Connect", "BDD - Deep Dive", "IC", "PSC", "LDD & FDD", "LDD & FDD CP", "FS", "FD", "CS");
		ZonedDateTime zonedStartDate = null;
		ZonedDateTime zonedEndDate = null;
		LocalDate startDate = null;
		LocalDate endDate = null;

		if (scstDashboardDTO.getStartYear() > 0) {
			ZoneId zone = ZoneId.of("Asia/Kolkata");

			Year startYear = Year.of(scstDashboardDTO.getStartYear());
			startDate = LocalDate.of(startYear.getValue(), 4, 1);
			LocalTime startTime = LocalTime.of(0, 00); // Hour, Minute
			zonedStartDate = ZonedDateTime.of(startDate, startTime, zone);

			Year endYear = Year.of(scstDashboardDTO.getStartYear() + 1);
			endDate = LocalDate.of(endYear.getValue(), 3, 31);
			LocalTime endTime = LocalTime.of(23, 59); // Hour, Minute
			zonedEndDate = ZonedDateTime.of(endDate, endTime, zone);
		}

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;

		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.like(root.get("fund"), "%scst%");

		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		if (zonedStartDate != null && zonedEndDate != null) {
			final ZonedDateTime finalZdtstart = zonedStartDate;

			ZonedDateTime finalZdtend = zonedEndDate;
			dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
					finalZdtstart, finalZdtend);

		}
		if (!scstDashboardDTO.getDistrict().isEmpty() && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
					"%" + scstDashboardDTO.getDistrict() + "%");
		}
		if (!scstDashboardDTO.getHub().isEmpty() && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
					"%" + scstDashboardDTO.getHub() + "%");
		}
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec).and(dateSpec);
		totalStartups = startupPartnerRepository.count(combinedSpec);

		if (scstDashboardDTO.getStartYear() > 0) {
			if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
				// Specific District with timeline
				objectList = startupPartnerRepository.getCountByFundAndActiveAndHubAndCreatedtimestampBetween("scst",
						true, scstDashboardDTO.getDistrict(), startDate, endDate);
				barchartObjectList = startupPartnerRepository
						.getCountByFundAndActiveAndHubAndCreatedtimestampBetweenForBarChart("scst", true,
								scstDashboardDTO.getDistrict(), startDate, endDate);

			} else if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
				// Specific Hub with timeline
				UserModel hubUser = userRepository.findByNameAndActive(scstDashboardDTO.getHub(), true);

				if (hubUser != null) {
					objectList = startupPartnerRepository.getCountByFundAndActiveAndPartneridAndCreatedtimestampBetween(
							"scst", true, hubUser.getId(), startDate, endDate);
					barchartObjectList = startupPartnerRepository
							.getCountByFundAndActiveAndPartneridAndCreatedtimestampBetweenForBarChart("scst", true,
									hubUser.getId(), startDate, endDate);
				}
			} else {
				objectList = startupPartnerRepository.getCountByFundAndActiveAndCreatedtimestampBetween("scst", true,
						startDate, endDate);
				barchartObjectList = startupPartnerRepository
						.getCountByFundAndActiveAndCreatedtimestampBetweenForBarChart("scst", true, startDate, endDate);
			}
		} else {
			// Specific District without timeline
			if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
				// Specific District with timeline
				objectList = startupPartnerRepository.getCountByFundAndActiveAndDistrict("scst", true,
						scstDashboardDTO.getDistrict());
				barchartObjectList = startupPartnerRepository.getCountByFundAndActiveAndDistrictForBarChart("scst",
						true, scstDashboardDTO.getDistrict());

			} else if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
				// Specific Hub without timeline- need to code
				UserModel hubUser = userRepository.findByNameAndActive(scstDashboardDTO.getHub(), true);

				if (hubUser != null) {
					objectList = startupPartnerRepository.getCountByFundAndActiveAndInvestorId("scst", true,
							hubUser.getId());
					barchartObjectList = startupPartnerRepository
							.getCountByFundAndActiveAndInvestorIdForBarChart("scst", true, hubUser.getId());
				}
			} else {
				// All Hubs without timeline
				objectList = startupPartnerRepository.getCountByFundAndActive("scst", true);
				barchartObjectList = startupPartnerRepository.getCountByFundAndActiveForBarChart("scst", true);
			}
		}

		Map<String, Long[]> countMap = new HashMap<>();
		if (objectList != null && objectList.size() > 0) {
			String roundSelected = null;
			Long lesser7Days = 0L;
			Long greater7Days = 0L;
			for (Object[] objectArray : objectList) {
				roundSelected = (String) objectArray[0];
				lesser7Days = (Long) objectArray[1];
				greater7Days = (Long) objectArray[2];

				countMap.put(roundSelected, new Long[] { lesser7Days, greater7Days });
			}
		}
		Map<String, Long[]> barchartCountMap = new HashMap<>();
		if (barchartObjectList != null && barchartObjectList.size() > 0) {
			String roundSelected = null;
			for (Object[] objectArray : barchartObjectList) {
				roundSelected = (String) objectArray[0];
				Long startupCount = 0L;
				startupCount = (Long) objectArray[1];
				barchartCountMap.put(roundSelected, new Long[] { startupCount });
			}
		}
		if (totalStartups > 0 && countMap != null && barchartCountMap != null) {
			scstDashboardDTO.setTotalStartups(totalStartups);

			// Screening/Validation
			// Validation Pending
//			validationPending = countMap.get("1-0") != null ? countMap.get("1-0")[0] + countMap.get("1-0")[1] : 0L;
			validationPending = barchartCountMap.get("1-0") != null ? barchartCountMap.get("1-0")[0] : 0L;
			validationPendingUnder7Days = countMap.get("1-0") != null ? countMap.get("1-0")[0] : 0L;
			validationPendingGreater7Days = countMap.get("1-0") != null ? countMap.get("1-0")[1] : 0L;

			dataPendingList.add(validationPending);
			validationCountUnder7Days.add(validationPendingUnder7Days);
			validationCountGreater7Days.add(validationPendingGreater7Days);

			// Validation Approved
//			validationApproved = (countMap.get("2-1") != null ? countMap.get("2-1")[0] + countMap.get("2-1")[1] : 0L)
//					+ (countMap.get("1-1") != null ? countMap.get("1-1")[0] + countMap.get("1-1")[1] : 0L);

			validationApprovedUnder7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[0] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[0] : 0L);
			validationApprovedGreater7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[1] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[1] : 0L);

			dataApprovedList.add(validationApproved);
			validationCountUnder7Days.add(validationApprovedUnder7Days);
			validationCountGreater7Days.add(validationApprovedGreater7Days);

			// Validation Rejected
//			validationRejected = (countMap.get("1-2") != null ? countMap.get("1-2")[0] : 0L)
//					+ (countMap.get("1-2") != null ? countMap.get("1-2")[1] : 0L);
			validationRejected = (barchartCountMap.get("1-2") != null ? barchartCountMap.get("1-2")[0] : 0L);

			validationRejectedUnder7Days = countMap.get("1-2") != null ? countMap.get("1-2")[0] : 0L;
			validationRejectedGreater7Days = countMap.get("1-2") != null ? countMap.get("1-2")[1] : 0L;
			dataRejectedList.add(0L);

			validationCountUnder7Days.add(validationRejectedUnder7Days);
			validationCountGreater7Days.add(validationRejectedGreater7Days);

			// Evaluation Jury
//			evaluationPendingJury = (barchartCountMap.get("2-1") != null ? barchartCountMap.get("2-1")[0] : 0L)
//					+ (countMap.get("1-1") != null ? countMap.get("1-1")[0] + countMap.get("1-1")[1] : 0L);
			evaluationPendingJury = barchartCountMap.get("2-1") != null ? barchartCountMap.get("2-1")[0] : 0L;

			evaluationPendingJuryUnder7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[0] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[0] : 0L);
			evaluationPendingJuryGreater7Days = (countMap.get("2-1") != null ? countMap.get("2-1")[1] : 0L)
					+ (countMap.get("1-1") != null ? countMap.get("1-1")[1] : 0L);

			dataPendingList.add(evaluationPendingJury);

			evaluationPendingAdmin = countMap.get("2-28") != null ? countMap.get("2-28")[0] + countMap.get("2-28")[1]
					: 0L;
			evaluationPendingAdminUnder7Days = countMap.get("2-28") != null ? countMap.get("2-28")[0] : 0L;
			evaluationPendingAdminGreater7Days = countMap.get("2-28") != null ? countMap.get("2-28")[1] : 0L;

			dataApprovedList.add(evaluationPendingAdmin);
			dataRejectedList.add(0L);

			// Evaluation Pending Jury Admin
			evaluationPendingJuryAdminUnder7Days = evaluationPendingJuryUnder7Days + evaluationPendingAdminUnder7Days;
			evaluationPendingJuryAdminGreater7Days = evaluationPendingJuryGreater7Days
					+ evaluationPendingAdminGreater7Days;

			evaluationJuryCountUnder7Days.add(evaluationPendingJuryAdminUnder7Days);
			evaluationJuryCountGreater7Days.add(evaluationPendingJuryAdminGreater7Days);

			// Evaluation Admin
//			evaluationPendingAdmin = countMap.get("2-28") != null ? countMap.get("2-28")[0] + countMap.get("2-28")[1]
//					: 0L;
			evaluationPendingAdmin = barchartCountMap.get("2-28") != null ? barchartCountMap.get("2-28")[0] : 0L;
			evaluationPendingAdminUnder7Days = countMap.get("2-28") != null ? countMap.get("2-28")[0] : 0L;
			evaluationPendingAdminGreater7Days = countMap.get("2-28") != null ? countMap.get("2-28")[1] : 0L;
			dataPendingList.add(evaluationPendingAdmin);

			// Evaluvation BDD
//			evaluationBDD = countMap.get("2-3") != null ? countMap.get("2-3")[0] + countMap.get("2-3")[1] : 0L;
			evaluationBDD = barchartCountMap.get("2-3") != null ? barchartCountMap.get("2-3")[0] : 0L;
			evaluationBDDUnder7Days = countMap.get("2-3") != null ? countMap.get("2-3")[0] : 0L;
			evaluationBDDGreater7Days = countMap.get("2-3") != null ? countMap.get("2-3")[1] : 0L;

			dataApprovedList.add(evaluationBDD);
			evaluationJuryCountUnder7Days.add(evaluationBDDUnder7Days);
			evaluationJuryCountGreater7Days.add(evaluationBDDGreater7Days);

			// Evaluvation Mentoring
//			evaluationMentoring = countMap.get("2-4") != null ? countMap.get("2-4")[0] + countMap.get("2-4")[1] : 0L;
			evaluationMentoring = barchartCountMap.get("2-4") != null ? barchartCountMap.get("2-4")[0] : 0L;

			evaluationMentoringUnder7Days = countMap.get("2-4") != null ? countMap.get("2-4")[0] : 0L;
			evaluationMentoringGreater7Days = countMap.get("2-4") != null ? countMap.get("2-4")[1] : 0L;

			dataRejectedList.add(evaluationMentoring);
			evaluationJuryCountUnder7Days.add(evaluationMentoringUnder7Days);
			evaluationJuryCountGreater7Days.add(evaluationMentoringGreater7Days);

			// BDD - First Connect
			// Recommended To BDD
//			recommendedToBDD = countMap.get("2-3") != null ? countMap.get("2-3")[0] + countMap.get("2-3")[1] : 0L;
			recommendedToBDD = barchartCountMap.get("2-3") != null ? barchartCountMap.get("2-3")[0] : 0L;
			recommendedToBDDUnder7Days = countMap.get("2-3") != null ? countMap.get("2-3")[0] : 0L;
			recommendedToBDDGreater7Days = countMap.get("2-3") != null ? countMap.get("2-3")[1] : 0L;

			bddFirstCountUnder7Days.add(recommendedToBDDUnder7Days);
			bddFirstCountGreater7Days.add(recommendedToBDDGreater7Days);

			// Submitted By Startup
//			bddSubmittedByStartup = countMap.get("2-5") != null ? countMap.get("2-5")[0] + countMap.get("2-5")[1] : 0L;
			bddSubmittedByStartup = barchartCountMap.get("2-5") != null ? barchartCountMap.get("2-5")[0] : 0L;
			bddSubmittedByStartupUnder7Days = countMap.get("2-5") != null ? countMap.get("2-5")[0] : 0L;
			bddSubmittedByStartupGreater7Days = countMap.get("2-5") != null ? countMap.get("2-5")[1] : 0L;

			bddFirstCountUnder7Days.add(bddSubmittedByStartupUnder7Days);
			bddFirstCountGreater7Days.add(bddSubmittedByStartupGreater7Days);

			// Report Under Review
//			bddReportUnderReview = countMap.get("2-6") != null ? countMap.get("2-6")[0] + countMap.get("2-6")[1] : 0L;
			bddReportUnderReview = barchartCountMap.get("2-6") != null ? barchartCountMap.get("2-6")[0] : 0L;
			bddReportUnderReviewUnder7Days = countMap.get("2-6") != null ? countMap.get("2-6")[0] : 0L;
			bddReportUnderReviewGreater7Days = countMap.get("2-6") != null ? countMap.get("2-6")[1] : 0L;

			bddFirstCountUnder7Days.add(bddReportUnderReviewUnder7Days);
			bddFirstCountGreater7Days.add(bddReportUnderReviewGreater7Days);

			bddFirstConnectPending = recommendedToBDD + bddSubmittedByStartup + bddReportUnderReview;
			dataPendingList.add(bddFirstConnectPending);

			// Approved
//			bddFirstConnectApproved = countMap.get("2-7") != null ? countMap.get("2-7")[0] + countMap.get("2-7")[1]
//					: 0L;
			bddFirstConnectApproved = barchartCountMap.get("2-7") != null ? barchartCountMap.get("2-7")[0] : 0L;
			bddFirstConnectApprovedUnder7Days = countMap.get("2-7") != null ? countMap.get("2-7")[0] : 0L;
			bddFirstConnectApprovedGreater7Days = countMap.get("2-7") != null ? countMap.get("2-7")[1] : 0L;

			dataApprovedList.add(bddFirstConnectApproved);
			bddFirstCountUnder7Days.add(bddFirstConnectApprovedUnder7Days);
			bddFirstCountGreater7Days.add(bddFirstConnectApprovedGreater7Days);

			// Rejected
//			bddFirstConnectRejected = countMap.get("2-9") != null ? countMap.get("2-9")[0] + countMap.get("2-9")[1]
//					: 0L;
			bddFirstConnectRejected = barchartCountMap.get("2-9") != null ? barchartCountMap.get("2-9")[0] : 0L;
			bddFirstConnectRejectedUnder7Days = countMap.get("2-9") != null ? countMap.get("2-9")[0] : 0L;
			bddFirstConnectRejectedGreater7Days = countMap.get("2-9") != null ? countMap.get("2-9")[1] : 0L;

			dataRejectedList.add(bddFirstConnectRejected);
			bddFirstCountUnder7Days.add(bddFirstConnectRejectedUnder7Days);
			bddFirstCountGreater7Days.add(bddFirstConnectRejectedGreater7Days);

			// BDD - Deep Dive
			// Approved For BDD DeepDive
//			approvedForBDDDeepDive = countMap.get("2-7") != null ? countMap.get("2-7")[0] + countMap.get("2-7")[1] : 0L;
			approvedForBDDDeepDive = barchartCountMap.get("2-7") != null ? barchartCountMap.get("2-7")[0] : 0L;
			approvedForBDDDeepDiveUnder7Days = countMap.get("2-7") != null ? countMap.get("2-7")[0] : 0L;
			approvedForBDDDeepDiveGreater7Days = countMap.get("2-7") != null ? countMap.get("2-7")[1] : 0L;

			bddDeepDiveCountUnder7Days.add(approvedForBDDDeepDiveUnder7Days);
			bddDeepDiveCountGreater7Days.add(approvedForBDDDeepDiveGreater7Days);

			// BDD DeepDive
			// Details Submitted By Startup
//			bddDeepDetailsSubByStartup = countMap.get("2-8") != null ? countMap.get("2-8")[0] + countMap.get("2-8")[1]
//					: 0L;
			bddDeepDetailsSubByStartup = barchartCountMap.get("2-8") != null ? barchartCountMap.get("2-8")[0] : 0L;
			bddDeepDetailsSubByStartupUnder7Days = countMap.get("2-8") != null ? countMap.get("2-8")[0] : 0L;
			bddDeepDetailsSubByStartupGreater7Days = countMap.get("2-8") != null ? countMap.get("2-8")[1] : 0L;

			bddDeepDiveCountUnder7Days.add(bddDeepDetailsSubByStartupUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDetailsSubByStartupGreater7Days);

			// Report Under Review
//			bddDeepDiveReportUnderReview = countMap.get("2-10") != null
//					? countMap.get("2-10")[0] + countMap.get("2-10")[1]
//					: 0L;
			bddDeepDiveReportUnderReview = barchartCountMap.get("2-10") != null ? barchartCountMap.get("2-10")[0] : 0L;
			bddDeepDiveReportUnderReviewUnder7Days = countMap.get("2-10") != null ? countMap.get("2-10")[0] : 0L;
			bddDeepDiveReportUnderReviewGreater7Days = countMap.get("2-10") != null ? countMap.get("2-10")[1] : 0L;

			bddDeepDiveCountUnder7Days.add(bddDeepDiveReportUnderReviewUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDiveReportUnderReviewGreater7Days);

			bddDeepDivePending = approvedForBDDDeepDive + bddDeepDetailsSubByStartup + bddDeepDiveReportUnderReview;
			dataPendingList.add(bddDeepDivePending);

			// Approved
			bddDeepDiveApproved = countMap.get("2-11") != null ? countMap.get("2-11")[0] + countMap.get("2-11")[1] : 0L;
			bddDeepDiveApprovedUnder7Days = countMap.get("2-11") != null ? countMap.get("2-11")[0] : 0L;
			bddDeepDiveApprovedGreater7Days = countMap.get("2-11") != null ? countMap.get("2-11")[1] : 0L;

			dataApprovedList.add(bddDeepDiveApproved);
			bddDeepDiveCountUnder7Days.add(bddDeepDiveApprovedUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDiveApprovedGreater7Days);

			// Rejected
//			bddDeepDiveRejected = countMap.get("2-12") != null ? countMap.get("2-12")[0] + countMap.get("2-12")[1] : 0L;
			bddDeepDiveRejected = barchartCountMap.get("2-12") != null ? barchartCountMap.get("2-12")[0] : 0L;
			bddDeepDiveRejectedUnder7Days = countMap.get("2-12") != null ? countMap.get("2-12")[0] : 0L;
			bddDeepDiveRejectedGreater7Days = countMap.get("2-12") != null ? countMap.get("2-12")[1] : 0L;

			dataRejectedList.add(bddDeepDiveRejected);
			bddDeepDiveCountUnder7Days.add(bddDeepDiveRejectedUnder7Days);
			bddDeepDiveCountGreater7Days.add(bddDeepDiveRejectedGreater7Days);

			// IC
			// Approved For IC
//			approvedForIc = countMap.get("2-11") != null ? countMap.get("2-11")[0] + countMap.get("2-11")[1] : 0L;
			approvedForIc = barchartCountMap.get("2-11") != null ? barchartCountMap.get("2-11")[0] : 0L;
			approvedForIcUnder7Days = countMap.get("2-11") != null ? countMap.get("2-11")[0] : 0L;
			approvedForIcGreater7Days = countMap.get("2-11") != null ? countMap.get("2-11")[1] : 0L;

			dataPendingList.add(approvedForIc);
			icCountUnder7Days.add(approvedForIcUnder7Days);
			icCountGreater7Days.add(approvedForIcGreater7Days);

			// Approved For PSC
//			approvedForPSC = countMap.get("2-13") != null ? countMap.get("2-13")[0] + countMap.get("2-13")[1] : 0L;
			approvedForPSC = barchartCountMap.get("2-13") != null ? barchartCountMap.get("2-13")[0] : 0L;
			approvedForPSCUnder7Days = countMap.get("2-13") != null ? countMap.get("2-13")[0] : 0L;
			approvedForPSCGreater7Days = countMap.get("2-13") != null ? countMap.get("2-13")[1] : 0L;

			dataApprovedList.add(approvedForPSC);
			icCountUnder7Days.add(approvedForPSCUnder7Days);
			icCountGreater7Days.add(approvedForPSCGreater7Days);

			// IC Recommended To Other Schema
//			icRecomToOtherSchema = countMap.get("2-14") != null ? countMap.get("2-14")[0] + countMap.get("2-14")[1]
//					: 0L;
			icRecomToOtherSchema = barchartCountMap.get("2-14") != null ? barchartCountMap.get("2-14")[0] : 0L;
			icRecomToOtherSchemaUnder7Days = countMap.get("2-14") != null ? countMap.get("2-14")[0] : 0L;
			icRecomToOtherSchemaGreater7Days = countMap.get("2-14") != null ? countMap.get("2-14")[1] : 0L;

			dataRejectedList.add(icRecomToOtherSchema);
			icCountUnder7Days.add(icRecomToOtherSchemaUnder7Days);
			icCountGreater7Days.add(icRecomToOtherSchemaGreater7Days);

			// PSC Rejected
//			icRejected = countMap.get("2-15") != null ? countMap.get("2-15")[0] + countMap.get("2-15")[1] : 0L;
			icRejected = barchartCountMap.get("2-29") != null ? barchartCountMap.get("2-29")[0] : 0L;
			icRejectedUnder7Days = countMap.get("2-15") != null ? countMap.get("2-15")[0] : 0L;
			icRejectedGreater7Days = countMap.get("2-15") != null ? countMap.get("2-15")[1] : 0L;

//			dataSubmissionRejectedList.add(pscRejected);
			icCountUnder7Days.add(icRejectedUnder7Days);
			icCountGreater7Days.add(icRejectedGreater7Days);

			// PSC
			// Approved For PSC
//			approvedForPSCPending = countMap.get("2-13") != null ? countMap.get("2-13")[0] + countMap.get("2-13")[1]
//					: 0L;
			approvedForPSCPending = barchartCountMap.get("2-13") != null ? barchartCountMap.get("2-13")[0] : 0L;
			approvedForPSCPendingUnder7Days = countMap.get("2-13") != null ? countMap.get("2-13")[0] : 0L;
			approvedForPSCPendingGreater7Days = countMap.get("2-13") != null ? countMap.get("2-13")[1] : 0L;

			dataPendingList.add(approvedForPSCPending);
			pscCountUnder7Days.add(approvedForPSCPendingUnder7Days);
			pscCountGreater7Days.add(approvedForPSCPendingGreater7Days);

			// Approved For LDD
//			approvedForLDD = countMap.get("2-16") != null ? countMap.get("2-16")[0] + countMap.get("2-16")[1] : 0L;
			approvedForLDD = barchartCountMap.get("2-16") != null ? barchartCountMap.get("2-16")[0] : 0L;
			approvedForLDDUnder7Days = countMap.get("2-16") != null ? countMap.get("2-16")[0] : 0L;
			approvedForLDDGreater7Days = countMap.get("2-16") != null ? countMap.get("2-16")[1] : 0L;

			dataApprovedList.add(approvedForLDD);
			pscCountUnder7Days.add(approvedForLDDUnder7Days);
			pscCountGreater7Days.add(approvedForLDDGreater7Days);

			// PSC Recommended to Other Schemes
//			pscRecomToOtherSchema = countMap.get("2-30") != null ? countMap.get("2-30")[0] + countMap.get("2-30")[1]
//					: 0L;
			pscRecomToOtherSchema = barchartCountMap.get("2-30") != null ? barchartCountMap.get("2-30")[0] : 0L;
			pscRecomToOtherSchemaUnder7Days = countMap.get("2-30") != null ? countMap.get("2-30")[0] : 0L;
			pscRecomToOtherSchemaGreater7Days = countMap.get("2-30") != null ? countMap.get("2-30")[1] : 0L;

			dataRejectedList.add(pscRecomToOtherSchema);
			pscCountUnder7Days.add(pscRecomToOtherSchemaUnder7Days);
			pscCountGreater7Days.add(pscRecomToOtherSchemaGreater7Days);

			// PSC Rejected
//			pscRejected = countMap.get("2-15") != null ? countMap.get("2-15")[0] + countMap.get("2-15")[1] : 0L;
			pscRejected = barchartCountMap.get("2-15") != null ? barchartCountMap.get("2-15")[0] : 0L;
			pscRejectedUnder7Days = countMap.get("2-15") != null ? countMap.get("2-15")[0] : 0L;
			pscRejectedGreater7Days = countMap.get("2-15") != null ? countMap.get("2-15")[1] : 0L;

//			dataSubmissionRejectedList.add(pscRejected);
			pscCountUnder7Days.add(pscRejectedUnder7Days);
			pscCountGreater7Days.add(pscRejectedGreater7Days);

			dataSubmissionRejectedList.addAll(
					Arrays.asList(validationRejected, 0L, 0L, 0L, 0L, icRejected, pscRejected, 0l, 0L, 0L, 0L, 0L));

			// LDD
			// LDD Details Submitted By Startup
			lddDetailsSubByStartup = countMap.get("2-17") != null ? countMap.get("2-17")[0] + countMap.get("2-17")[1]
					: 0L;
			lddDetailsSubByStartupUnder7Days = countMap.get("2-17") != null ? countMap.get("2-17")[0] : 0L;
			lddDetailsSubByStartupGreater7Days = countMap.get("2-17") != null ? countMap.get("2-17")[1] : 0L;

			lddCountUnder7Days.add(lddDetailsSubByStartupUnder7Days);
			lddCountGreater7Days.add(lddDetailsSubByStartupGreater7Days);

			// LDD Report Under Review
			lddReportUnderReview = countMap.get("2-18") != null ? countMap.get("2-18")[0] + countMap.get("2-18")[1]
					: 0L;
			lddReportUnderReviewUnder7Days = countMap.get("2-18") != null ? countMap.get("2-18")[0] : 0L;
			lddReportUnderReviewGreater7Days = countMap.get("2-18") != null ? countMap.get("2-18")[1] : 0L;

			fddReportUnderReviewUnder7Days = countMap.get("2-18") != null ? countMap.get("2-18")[0] : 0L;
			fddReportUnderReviewGreater7Days = countMap.get("2-18") != null ? countMap.get("2-18")[1] : 0L;

			lddReportUnderReviewUnder7Days = lddReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "LDD-REPORT", 17, false);
			lddReportUnderReviewGreater7Days = lddReportUnderReviewGreater7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "LDD-REPORT", 17, true);

			fddReportUnderReviewUnder7Days = fddReportUnderReviewUnder7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "LDD-REPORT", 17, false);
			fddReportUnderReviewGreater7Days = fddReportUnderReviewGreater7Days
					+ getUnderReviewStartupsCount(scstDashboardDTO, "LDD-REPORT", 17, true);

			lddCountUnder7Days.add(lddReportUnderReviewUnder7Days);
			lddCountGreater7Days.add(lddReportUnderReviewGreater7Days);
			lddCountUnder7Days.add(fddReportUnderReviewUnder7Days);
			lddCountGreater7Days.add(fddReportUnderReviewGreater7Days);

			// Approved For LDD
			approvedForLDDPending = countMap.get("2-16") != null ? countMap.get("2-16")[0] + countMap.get("2-16")[1]
					: 0L;
			approvedForLDDPendingUnder7Days = countMap.get("2-16") != null ? countMap.get("2-16")[0] : 0L;
			approvedForLDDPendingGreater7Days = countMap.get("2-16") != null ? countMap.get("2-16")[1] : 0L;

			lddCountUnder7Days.add(approvedForLDDPendingUnder7Days);
			lddCountGreater7Days.add(approvedForLDDPendingGreater7Days);

			lddPending = lddDetailsSubByStartup + lddReportUnderReview + approvedForLDDPending;
			dataPendingList.add(lddPending);

			// Approved For FDD
			approvedForFDD = countMap.get("2-20") != null ? countMap.get("2-20")[0] + countMap.get("2-20")[1] : 0L;
			approvedForFDDUnder7Days = countMap.get("2-20") != null ? countMap.get("2-20")[0] : 0L;
			approvedForFDDGreater7Days = countMap.get("2-20") != null ? countMap.get("2-20")[1] : 0L;

			dataApprovedList.add(approvedForFDD);
			lddCountUnder7Days.add(approvedForFDDUnder7Days);
			lddCountGreater7Days.add(approvedForFDDGreater7Days);

			// LDD Recommended to Other Schema
			lddRecomToOtherSchema = countMap.get("2-19") != null ? countMap.get("2-19")[0] + countMap.get("2-19")[1]
					: 0L;
			lddRecomToOtherSchemaUnder7Days = countMap.get("2-19") != null ? countMap.get("2-19")[0] : 0L;
			lddRecomToOtherSchemaGreater7Days = countMap.get("2-19") != null ? countMap.get("2-19")[1] : 0L;

			dataRejectedList.add(lddRecomToOtherSchema);
			lddCountUnder7Days.add(lddRecomToOtherSchemaUnder7Days);
			lddCountGreater7Days.add(lddRecomToOtherSchemaGreater7Days);

			// FDD
			// Approved For FDD
			approvedForFDDPending = countMap.get("2-20") != null ? countMap.get("2-20")[0] + countMap.get("2-20")[1]
					: 0L;
			approvedForFDDPendingUnder7Days = countMap.get("2-20") != null ? countMap.get("2-20")[0] : 0L;
			approvedForFDDPendingGreater7Days = countMap.get("2-20") != null ? countMap.get("2-20")[1] : 0L;

			fddCountUnder7Days.add(approvedForFDDPendingUnder7Days);
			fddCountGreater7Days.add(approvedForFDDPendingGreater7Days);

			// FDD Details Submitted By Startup
			fddDetailsSubByStartup = countMap.get("2-21") != null ? countMap.get("2-21")[0] + countMap.get("2-21")[1]
					: 0L;
			fddDetailsSubByStartupUnder7Days = countMap.get("2-21") != null ? countMap.get("2-21")[0] : 0L;
			fddDetailsSubByStartupGreater7Days = countMap.get("2-21") != null ? countMap.get("2-21")[1] : 0L;

			fddCountUnder7Days.add(fddDetailsSubByStartupUnder7Days);
			fddCountGreater7Days.add(fddDetailsSubByStartupGreater7Days);

			// FDD Report Under Review
			fddReportUnderReview = countMap.get("2-22") != null ? countMap.get("2-22")[0] + countMap.get("2-22")[1]
					: 0L;
			fddReportUnderReviewUnder7Days = countMap.get("2-22") != null ? countMap.get("2-22")[0] : 0L;
			fddReportUnderReviewGreater7Days = countMap.get("2-22") != null ? countMap.get("2-22")[1] : 0L;

			fddCountUnder7Days.add(fddReportUnderReviewUnder7Days);
			fddCountGreater7Days.add(fddReportUnderReviewGreater7Days);

			fddPending = approvedForFDDPending + fddDetailsSubByStartup + fddReportUnderReview;
			dataPendingList.add(fddPending);

			// Moved to CP Stage
			movedToCPStage = countMap.get("2-24") != null ? countMap.get("2-24")[0] + countMap.get("2-24")[1] : 0L;
			movedToCPStageUnder7Days = countMap.get("2-24") != null ? countMap.get("2-24")[0] : 0L;
			movedToCPStageGreater7Days = countMap.get("2-24") != null ? countMap.get("2-24")[1] : 0L;

			dataApprovedList.add(movedToCPStage);
			fddCountUnder7Days.add(movedToCPStageUnder7Days);
			fddCountGreater7Days.add(movedToCPStageGreater7Days);

			// FDD Recommended to Other Schema
			fddRecomToOtherSchema = countMap.get("2-23") != null ? countMap.get("2-23")[0] + countMap.get("2-23")[1]
					: 0L;
			fddRecomToOtherSchemaUnder7Days = countMap.get("2-23") != null ? countMap.get("2-23")[0] : 0L;
			fddRecomToOtherSchemaGreater7Days = countMap.get("2-23") != null ? countMap.get("2-23")[1] : 0L;

			dataRejectedList.add(fddRecomToOtherSchema);
			fddCountUnder7Days.add(fddRecomToOtherSchemaUnder7Days);
			fddCountGreater7Days.add(fddRecomToOtherSchemaGreater7Days);

			// FS
			// Moved To CP Stage
			movedToCPStagePending = countMap.get("2-24") != null ? countMap.get("2-24")[0] + countMap.get("2-24")[1]
					: 0L;
			movedToCPStagePendingUnder7Days = countMap.get("2-24") != null ? countMap.get("2-24")[0] : 0L;
			movedToCPStagePendingGreater7Days = countMap.get("2-24") != null ? countMap.get("2-24")[1] : 0L;

			dataPendingList.add(movedToCPStagePending);
			fsCountUnder7Days.add(movedToCPStagePendingUnder7Days);
			fsCountGreater7Days.add(movedToCPStagePendingGreater7Days);

			// FS Approved
			fundSanctionedApproved = countMap.get("2-25") != null ? countMap.get("2-25")[0] + countMap.get("2-25")[1]
					: 0L;
			fundSanctionedApprovedUnder7Days = countMap.get("2-25") != null ? countMap.get("2-25")[0] : 0L;
			fundSanctionedApprovedGreater7Days = countMap.get("2-25") != null ? countMap.get("2-25")[1] : 0L;

			dataApprovedList.add(fundSanctionedApproved);
			fsCountUnder7Days.add(fundSanctionedApprovedUnder7Days);
			fsCountGreater7Days.add(fundSanctionedApprovedGreater7Days);

			dataRejectedList.add(0L);

			// FD
			// FD Pending
			fundSanctionedPending = countMap.get("2-25") != null ? countMap.get("2-25")[0] + countMap.get("2-25")[1]
					: 0L;
			fundSanctionedPendingUnder7Days = countMap.get("2-25") != null ? countMap.get("2-25")[0] : 0L;
			fundSanctionedPendingGreater7Days = countMap.get("2-25") != null ? countMap.get("2-25")[1] : 0L;

			dataPendingList.add(fundSanctionedPending);
			fdCountUnder7Days.add(fundSanctionedPendingUnder7Days);
			fdCountGreater7Days.add(fundSanctionedPendingGreater7Days);

			// FD Approved
			fundDisbursedApproved = countMap.get("2-26") != null ? countMap.get("2-26")[0] + countMap.get("2-26")[1]
					: 0L;
			fundDisbursedApprovedUnder7Days = countMap.get("2-26") != null ? countMap.get("2-26")[0] : 0L;
			fundDisbursedApprovedGreater7Days = countMap.get("2-26") != null ? countMap.get("2-26")[1] : 0L;

			dataApprovedList.add(fundDisbursedApproved);
			fdCountUnder7Days.add(fundDisbursedApprovedUnder7Days);
			fdCountGreater7Days.add(fundDisbursedApprovedGreater7Days);

			dataRejectedList.add(0L);

			dataRejectedList.addAll(Arrays.asList(0L, 0L, 0L, 0L, 0L));
			dataPendingList.addAll(Arrays.asList(0L, 0L, 0L, 0L, 0L));

			pendingBarChart.setName("Inprogress");
			pendingBarChart.setData(dataPendingList);
			barChartGraphDTOList.add(pendingBarChart);

//			approvedBarChart.setName("Approved");
//			approvedBarChart.setData(dataApprovedList);
//			barChartGraphDTOList.add(approvedBarChart);

			rejectedBarChart.setName("Recommended to other Schemes");
			rejectedBarChart.setData(dataRejectedList);
			barChartGraphDTOList.add(rejectedBarChart);

			submissionRejectedBarChart.setName("Rejected");
			submissionRejectedBarChart.setData(dataSubmissionRejectedList);
			barChartGraphDTOList.add(submissionRejectedBarChart);

			dashboardGraphDTO.setSeries(barChartGraphDTOList);
			dashboardGraphDTO.setCategories(categoryList);

			// Combined Two List For BDD
//			List<Long> bddUnder7DaysCounts = new ArrayList<>(bddFirstCountUnder7Days);
//			bddUnder7DaysCounts.addAll(bddDeepDiveCountUnder7Days);
//
//			List<Long> bddGreater7DaysCounts = new ArrayList<>(bddFirstCountGreater7Days);
//			bddGreater7DaysCounts.addAll(bddDeepDiveCountGreater7Days);

			scstDashboardDTO.setBarChart(dashboardGraphDTO);

			scstDashboardDTO.setValidationUnder7Days(validationCountUnder7Days);
			scstDashboardDTO.setValidationGreater7Days(validationCountGreater7Days);

			scstDashboardDTO.setEvaluationUnder7Days(evaluationJuryCountUnder7Days);
			scstDashboardDTO.setEvaluationGreater7Days(evaluationJuryCountGreater7Days);

			scstDashboardDTO.setBddFirstConnectUnder7Days(bddFirstCountUnder7Days);
			scstDashboardDTO.setBddFirstConnectGreater7Days(bddFirstCountGreater7Days);

			scstDashboardDTO.setBddDeepDiveUnder7Days(bddDeepDiveCountUnder7Days);
			scstDashboardDTO.setBddDeepDiveGreater7Days(bddDeepDiveCountGreater7Days);

			scstDashboardDTO.setIcUnder7Days(icCountUnder7Days);
			scstDashboardDTO.setIcGreater7Days(icCountGreater7Days);

			scstDashboardDTO.setPscUnder7Days(pscCountUnder7Days);
			scstDashboardDTO.setPscGreater7Days(pscCountGreater7Days);

			scstDashboardDTO.setLddUnder7Days(lddCountUnder7Days);
			scstDashboardDTO.setLddGreater7Days(lddCountGreater7Days);

			scstDashboardDTO.setFddUnder7Days(fddCountUnder7Days);
			scstDashboardDTO.setFddGreater7Days(fddCountGreater7Days);

			scstDashboardDTO.setFsUnder7Days(fsCountUnder7Days);
			scstDashboardDTO.setFsGreater7Days(fsCountGreater7Days);

			scstDashboardDTO.setFdUnder7Days(fdCountUnder7Days);
			scstDashboardDTO.setFdGreater7Days(fdCountGreater7Days);

		} else {
			scstDashboardDTO.setTotalStartups(0L);
			List<Long> setTwoZero = Arrays.asList(0L, 0L);
			List<Long> setThreeZero = Arrays.asList(0L, 0L, 0L);
			List<Long> setFiveZero = Arrays.asList(0L, 0L, 0L, 0L, 0L);
//			List<Long> setNineZero = Arrays.asList(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
			List<Long> setElevenZero = Arrays.asList(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);

			pendingBarChart.setName("Inprogress");
			pendingBarChart.setData(setElevenZero);
			barChartGraphDTOList.add(pendingBarChart);

			approvedBarChart.setName("Approved");
			approvedBarChart.setData(setElevenZero);
			barChartGraphDTOList.add(approvedBarChart);

			rejectedBarChart.setName("Rejected");
			rejectedBarChart.setData(setElevenZero);
			barChartGraphDTOList.add(rejectedBarChart);

			dashboardGraphDTO.setSeries(barChartGraphDTOList);
			dashboardGraphDTO.setCategories(categoryList);

			scstDashboardDTO.setBarChart(dashboardGraphDTO);

			scstDashboardDTO.setValidationUnder7Days(setThreeZero);
			scstDashboardDTO.setValidationGreater7Days(setThreeZero);

			scstDashboardDTO.setEvaluationUnder7Days(setThreeZero);
			scstDashboardDTO.setEvaluationGreater7Days(setThreeZero);

			scstDashboardDTO.setBddFirstConnectUnder7Days(setFiveZero);
			scstDashboardDTO.setBddFirstConnectGreater7Days(setFiveZero);

			scstDashboardDTO.setBddDeepDiveUnder7Days(setFiveZero);
			scstDashboardDTO.setBddDeepDiveGreater7Days(setFiveZero);

			scstDashboardDTO.setIcUnder7Days(setThreeZero);
			scstDashboardDTO.setIcGreater7Days(setThreeZero);

			scstDashboardDTO.setPscUnder7Days(setThreeZero);
			scstDashboardDTO.setPscGreater7Days(setThreeZero);

			scstDashboardDTO.setLddUnder7Days(setFiveZero);
			scstDashboardDTO.setLddGreater7Days(setFiveZero);

			scstDashboardDTO.setFddUnder7Days(setFiveZero);
			scstDashboardDTO.setFddGreater7Days(setFiveZero);

			scstDashboardDTO.setFsUnder7Days(setTwoZero);
			scstDashboardDTO.setFsGreater7Days(setTwoZero);

			scstDashboardDTO.setFdUnder7Days(setTwoZero);
			scstDashboardDTO.setFdGreater7Days(setTwoZero);
		}

		validationLabelsUnder7Days.add("Inprogress");
		validationLabelsUnder7Days.add("Approved");
		validationLabelsUnder7Days.add("Rejected");

		validationLabelsGreater7Days.add("Inprogress");
		validationLabelsGreater7Days.add("Approved");
		validationLabelsGreater7Days.add("Rejected");

		evaluationLabelsUnder7Days.add("Inprogress");
		evaluationLabelsUnder7Days.add("BDD");
		evaluationLabelsUnder7Days.add("Mentoring");

		evaluationLabelsGreater7Days.add("Inprogress");
		evaluationLabelsGreater7Days.add("BDD");
		evaluationLabelsGreater7Days.add("Mentoring");

		bddFirstLabelsUnder7Days.add("Recommended to BDD");
		bddFirstLabelsUnder7Days.add("Submitted by Startup");
		bddFirstLabelsUnder7Days.add("Report Under Review");
		bddFirstLabelsUnder7Days.add("First Connect Approved");
		bddFirstLabelsUnder7Days.add("Recommended to Other Schemes");

		bddFirstLabelsGreater7Days.add("Recommended to BDD");
		bddFirstLabelsGreater7Days.add("Submitted by Startup");
		bddFirstLabelsGreater7Days.add("Report Under Review");
		bddFirstLabelsGreater7Days.add("First Connect Approved");
		bddFirstLabelsGreater7Days.add("Recommended to Other Schemes");

		bddDeepDiveLabelsUnder7Days.add("Approved for BDD Deep Dive");
		bddDeepDiveLabelsUnder7Days.add("Details Submitted by Startup");
		bddDeepDiveLabelsUnder7Days.add("Report under Review");
		bddDeepDiveLabelsUnder7Days.add("Approved for IC");
		bddDeepDiveLabelsUnder7Days.add("Recommended to Other Schemes");

		bddDeepDiveLabelsGreater7Days.add("Approved for BDD Deep Dive");
		bddDeepDiveLabelsGreater7Days.add("Details Submitted by Startup");
		bddDeepDiveLabelsGreater7Days.add("Report under Review");
		bddDeepDiveLabelsGreater7Days.add("Approved for IC");
		bddDeepDiveLabelsGreater7Days.add("Recommended to Other Schemes");

		icLabelsUnder7Days.add("Inprogress");
		icLabelsUnder7Days.add("Approved");
		icLabelsUnder7Days.add("Recommended to Other Schemes");
		icLabelsUnder7Days.add("Rejected");

		icLabelsGreater7Days.add("Inprogress");
		icLabelsGreater7Days.add("Approved");
		icLabelsGreater7Days.add("Recommended to Other Schemes");
		icLabelsGreater7Days.add("Rejected");

		pscLabelsUnder7Days.add("Inprogress");
		pscLabelsUnder7Days.add("Approved");
		pscLabelsUnder7Days.add("Recommended to Other Schemes");
		pscLabelsUnder7Days.add("Rejected");

		pscLabelsGreater7Days.add("Inprogress");
		pscLabelsGreater7Days.add("Approved");
		pscLabelsGreater7Days.add("Recommended to Other Schemes");
		pscLabelsGreater7Days.add("Rejected");

		lddLabelsUnder7Days.add("Details Submitted by Startup");
		lddLabelsUnder7Days.add("Report under Review");
		lddLabelsUnder7Days.add("Approved for LDD");
		lddLabelsUnder7Days.add("Approved for FDD");
		lddLabelsUnder7Days.add("Recommended to Other Schemes");

		lddLabelsGreater7Days.add("Details Submitted by Startup");
		lddLabelsGreater7Days.add("Report under Review");
		lddLabelsGreater7Days.add("Approved for LDD");
		lddLabelsGreater7Days.add("Approved for FDD");
		lddLabelsGreater7Days.add("Recommended to Other Schemes");

		fddLabelsUnder7Days.add("Approved for FDD");
		fddLabelsUnder7Days.add("Details Submitted by Startup");
		fddLabelsUnder7Days.add("Report under Review");
		fddLabelsUnder7Days.add("Moved to CP Stage");
		fddLabelsUnder7Days.add("Recommended to Other Schemes");

		fddLabelsGreater7Days.add("Approved for FDD");
		fddLabelsGreater7Days.add("Details Submitted by Startup");
		fddLabelsGreater7Days.add("Report under Review");
		fddLabelsGreater7Days.add("Moved to CP Stage");
		fddLabelsGreater7Days.add("Recommended to Other Schemes");

		fsLabelsUnder7Days.add("Inprogress");
		fsLabelsUnder7Days.add("Approved");

		fsLabelsGreater7Days.add("Inprogress");
		fsLabelsGreater7Days.add("Approved");

		fdLabelsUnder7Days.add("Inprogress");
		fdLabelsUnder7Days.add("Approved");

		fdLabelsGreater7Days.add("Inprogress");
		fdLabelsGreater7Days.add("Approved");

		// Combined Two List For BDD
//		List<String> bddUnder7DaysLabels = new ArrayList<>(bddFirstLabelsUnder7Days);
//		bddUnder7DaysLabels.addAll(bddDeepDiveLabelsUnder7Days);
//
//		List<String> bddGreater7DaysLabels = new ArrayList<>(bddFirstLabelsGreater7Days);
//		bddGreater7DaysLabels.addAll(bddDeepDiveLabelsGreater7Days);

		scstDashboardDTO.setValidationUnder7DaysLabels(validationLabelsUnder7Days);
		scstDashboardDTO.setValidationGreater7DaysLabels(validationLabelsGreater7Days);

		scstDashboardDTO.setEvaluationUnder7DaysLabels(evaluationLabelsUnder7Days);
		scstDashboardDTO.setEvaluationGreater7DaysLabels(evaluationLabelsGreater7Days);

		scstDashboardDTO.setBddFirstConnectUnder7DaysLabels(bddFirstLabelsUnder7Days);
		scstDashboardDTO.setBddFirstConnectGreater7DaysLabels(bddFirstLabelsGreater7Days);

		scstDashboardDTO.setBddDeepDiveUnder7DaysLabels(bddDeepDiveLabelsUnder7Days);
		scstDashboardDTO.setBddDeepDiveGreater7DaysLabels(bddDeepDiveLabelsGreater7Days);

		scstDashboardDTO.setIcUnder7DaysLabels(icLabelsUnder7Days);
		scstDashboardDTO.setIcGreater7DaysLabels(icLabelsGreater7Days);

		scstDashboardDTO.setPscUnder7DaysLabels(pscLabelsUnder7Days);
		scstDashboardDTO.setPscGreater7DaysLabels(pscLabelsGreater7Days);

		scstDashboardDTO.setLddUnder7DaysLabels(lddLabelsUnder7Days);
		scstDashboardDTO.setLddGreater7DaysLabels(lddLabelsGreater7Days);

		scstDashboardDTO.setFddUnder7DaysLabels(fddLabelsUnder7Days);
		scstDashboardDTO.setFddGreater7DaysLabels(fddLabelsGreater7Days);

		scstDashboardDTO.setFsUnder7DaysLabels(fsLabelsUnder7Days);
		scstDashboardDTO.setFsGreater7DaysLabels(fsLabelsGreater7Days);

		scstDashboardDTO.setFdUnder7DaysLabels(fdLabelsUnder7Days);
		scstDashboardDTO.setFdGreater7DaysLabels(fdLabelsGreater7Days);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		scstDashboardDTO.setResponse(response);
		return new ResponseEntity<ScstDashboardDTO>(scstDashboardDTO, HttpStatus.OK);
	}

	private Long getUnderReviewStartupsCount(ScstDashboardDTO scstDashboardDTO, String report, int status,
			boolean greaterthan7) {
		// TODO Auto-generated method stub
		ZonedDateTime zonedStartDate = null;
		ZonedDateTime zonedEndDate = null;
		LocalDate startDate = null;
		LocalDate endDate = null;
		long count = 0;

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> statusSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;
		Specification<StartupPartnerModel> reportSpec = null;
		Specification<StartupPartnerModel> statushistoryspec = null;

		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		activeSpec = (root, query, criteriaBuilder) -> {
			query.select(root.get("startupid")); // Select startupid
			return criteriaBuilder.equal(root.get("active"), true);
		};

		if (scstDashboardDTO.getStartYear() > 0) {
			ZoneId zone = ZoneId.of("Asia/Kolkata");

			Year startYear = Year.of(scstDashboardDTO.getStartYear());
			startDate = LocalDate.of(startYear.getValue(), 4, 1);
			LocalTime startTime = LocalTime.of(0, 00); // Hour, Minute
			zonedStartDate = ZonedDateTime.of(startDate, startTime, zone);

			Year endYear = Year.of(scstDashboardDTO.getStartYear() + 1);
			endDate = LocalDate.of(endYear.getValue(), 3, 31);
			LocalTime endTime = LocalTime.of(23, 59); // Hour, Minute
			zonedEndDate = ZonedDateTime.of(endDate, endTime, zone);

			if (zonedStartDate != null) {
				final ZonedDateTime finalZdtstart = zonedStartDate;
				if (zonedEndDate != null) {
					// Both start and end dates are provided
					final ZonedDateTime finalzonedEndDate = zonedStartDate;

					dateSpec = (root, query, criteriaBuilder) -> {
						query.select(root.get("startupid")); // Select startupid
						return criteriaBuilder.between(root.get("createdtimestamp"), finalZdtstart, finalzonedEndDate);
					};
				} else {
					// Only start date is provided, filter for greater than or equal to start date
					dateSpec = (root, query, criteriaBuilder) -> {
						query.select(root.get("startupid")); // Select startupid
						return criteriaBuilder.greaterThanOrEqualTo(root.get("createdtimestamp"), finalZdtstart);
					};
				}
			}

		}
		if (scstDashboardDTO.getDistrict() != null && !scstDashboardDTO.getDistrict().isEmpty()
				&& !scstDashboardDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> {
				query.select(root.get("startupid")); // Select startupid
				return criteriaBuilder.like(root.get("district"), "%" + scstDashboardDTO.getDistrict() + "%");
			};
		}

		if (scstDashboardDTO.getHub() != null && !scstDashboardDTO.getHub().isEmpty()
				&& !scstDashboardDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> {
				query.select(root.get("startupid")); // Select startupid
				return criteriaBuilder.like(root.get("partnername"), "%" + scstDashboardDTO.getHub() + "%");
			};
		}

		if (report != null) {
			reportSpec = (root, query, criteriaBuilder) -> {

				// First Subquery: Fetch parent IDs from DocumentsModel where type = report
				Subquery<Long> subquery = query.subquery(Long.class);
				Root<DocumentsModel> subReport = subquery.from(DocumentsModel.class);

				subquery.select(subReport.get("parentid")).where(criteriaBuilder.equal(subReport.get("type"), report),
						criteriaBuilder.equal(subReport.get("active"), true));

				// Second Subquery: Fetch user IDs from StartupApplicationModel where id is in
//				// subquery results
//				Subquery<Long> subquery1 = query.subquery(Long.class);
//				Root<StartupApplicationModel> subApp = subquery1.from(StartupApplicationModel.class);
//
//				subquery1.select(subApp.get("userid")).where(subApp.get("id").in(subquery),
//						criteriaBuilder.equal(subApp.get("active"), true));

				// Main query: Match startup ID with user ID results from subquery1
				return root.get("id").in(subquery);
			};
		}

		if (greaterthan7) {
			if (greaterthan7) {
				statushistoryspec = (root, query, criteriaBuilder) -> {

					Subquery<Long> subquery = query.subquery(Long.class);
					Root<StartupStatusHistoryModel> subReport = subquery.from(StartupStatusHistoryModel.class);

					Path<ZonedDateTime> createdTimePath = subReport.get("createdtime");

					Predicate timeCondition = criteriaBuilder.greaterThanOrEqualTo(createdTimePath,
							ZonedDateTime.now().minusDays(7));
					Predicate activeCondition = criteriaBuilder.equal(subReport.get("active"), true);

					subquery.select(subReport.get("startupId"))
							.where(criteriaBuilder.and(timeCondition, activeCondition));

					return criteriaBuilder.in(root.get("startupid")).value(subquery); // Corrected syntax
				};
			}
		} else {
			statushistoryspec = (root, query, criteriaBuilder) -> {
				Subquery<Long> subquery = query.subquery(Long.class);
				Root<StartupStatusHistoryModel> subReport = subquery.from(StartupStatusHistoryModel.class);

				Predicate timeCondition = criteriaBuilder.lessThan(subReport.get("createdtime"),
						ZonedDateTime.now().minusDays(7));
				Predicate activeCondition = criteriaBuilder.equal(subReport.get("active"), true); // Check active status

				subquery.select(subReport.get("startupId")).where(criteriaBuilder.and(timeCondition, activeCondition));

				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};

		}

		if (status > 0) {
			statusSpec = (root, query, criteriaBuilder) -> {
				query.select(root.get("startupid"));
				return criteriaBuilder.equal(root.get("selected"), status);
			};
		}
		combinedSpec = Specification.where(activeSpec).and(districtSpec).and(hubSpec).and(statusSpec).and(dateSpec)
				.and(statushistoryspec).and(reportSpec);
		count = startupPartnerRepository.count(combinedSpec);

		return count;
	}

	public ResponseEntity<StartupListDTO> hubAndSCSTAdminReportList(StartupListDTO startupListDTO,
			HttpServletResponse response) {
		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		List<Long> startupIdList = new ArrayList<>();
		List<Long> userIdList = new ArrayList<>();
		List<Long> userIdFromUserprofile = new ArrayList<>();
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		ZoneId zoneId = ZoneId.of("Asia/Calcutta");

		// StartDate
		if (startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty()) {

			LocalDate startDate = LocalDate.parse(startupListDTO.getStartDate(), formatter);
			LocalTime localTime = LocalTime.MIDNIGHT;
			LocalDateTime localDateTime = LocalDateTime.of(startDate, localTime);
			Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
			zdtstart = instant.atZone(zoneId);
		}

		// EndDate
		if (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty()) {

			LocalDate endDate = LocalDate.parse(startupListDTO.getEndDate(), formatter);
			LocalTime localTime = LocalTime.of(23, 59, 59);
			LocalDateTime localDateTime = LocalDateTime.of(endDate, localTime);
			Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
			zdtend = instant.atZone(zoneId);
		}

		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			userIdList = userRepository.getUsersIdByActiveAndNameContainsIgnoreCase(true,
					startupListDTO.getSearchString().toLowerCase());

			if (userIdList != null && userIdList.size() > 0 && startupListDTO.getPreferredSectors() != null
					&& !startupListDTO.getPreferredSectors().isEmpty()) {
				userIdFromUserprofile = userProfileRepository
						.getByPreferredsectorsAndUserid(startupListDTO.getPreferredSectors(), userIdList);

				userIdList.addAll(userIdFromUserprofile);
			}
		} else {
			if (startupListDTO.getPreferredSectors() != null && !startupListDTO.getPreferredSectors().isEmpty()) {
				userIdFromUserprofile = userProfileRepository
						.getByPreferredsectorsAndUserid(startupListDTO.getPreferredSectors(), userIdList);

				userIdList.addAll(userIdFromUserprofile);
			} else {
				userIdList = userRepository.getUsersIdListByActive(true);
			}
		}

		if (userIdList != null && userIdList.size() > 0) {
			if ((startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty())
					&& (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty())) {
				userIdList = userRepository.getUsersIdListBydateAndId(true, userIdList, zdtstart, zdtend);
			} else {
				if (startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty()) {
					userIdList = userRepository.getUsersIdListByStartDateAndId(true, userIdList, zdtstart);
				} else if (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty()) {
					userIdList = userRepository.getUsersIdListByEndDateAndId(true, userIdList, zdtend);
				}
			}
		} else if ((startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty())
				&& (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty())) {
			userIdList = userRepository.getUsersIdListBydate(true, zdtstart, zdtend);
		} else {
			if (startupListDTO.getStartDate() != null && !startupListDTO.getStartDate().isEmpty()) {
				userIdList = userRepository.getUsersIdListByStartDate(true, zdtstart);
			} else if (startupListDTO.getEndDate() != null && !startupListDTO.getEndDate().isEmpty()) {
				userIdList = userRepository.getUsersIdListByEndDate(true, zdtend);
			}
		}

		if (userIdList != null && userIdList.size() > 0) {
			if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()) {
				if (startupListDTO.getHub().equalsIgnoreCase("All")) {
					List<Long> hubUsersIds = userRepository.getUsersIdListByRoleAndActive(7, true);

					if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
							&& startupListDTO.getDistrict().equalsIgnoreCase("All")) {
						startupIdList = startupPartnerRepository.getStartupidByDistrictAll(true, hubUsersIds, "scst",
								userIdList);
					} else {
						startupIdList = startupPartnerRepository.getStartupidByDistrict(true,
								startupListDTO.getDistrict(), "scst", userIdList);
					}
				} else {
					UserModel hubUserModel = userRepository.findByNameAndActive(startupListDTO.getHub(), true);
					if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()) {
						if (startupListDTO.getDistrict().equalsIgnoreCase("All")) {
							startupIdList = startupPartnerRepository.getStartupidByDistrictAllV2(true,
									hubUserModel.getId(), "scst", userIdList);
						} else {
							if (hubUserModel != null) {
								startupIdList = startupPartnerRepository.getStartupidByDistrictAndHub(true,
										startupListDTO.getDistrict(), "scst", userIdList, hubUserModel.getId());
							} else {
								startupIdList = startupPartnerRepository.getStartupidByDistrict(true,
										startupListDTO.getDistrict(), "scst", userIdList);
							}
						}
					} else {
						if (hubUserModel != null) {
							startupIdList = startupPartnerRepository.getStartupidByFundAndUserId(true, "scst",
									userIdList, hubUserModel.getId());
						} else {
							startupIdList = startupPartnerRepository.getStartupidByFund(true, "scst", userIdList);
						}
					}
				}
			} else {
				if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()) {
					if (startupListDTO.getDistrict().equalsIgnoreCase("All")) {
						startupIdList = startupPartnerRepository.getStartupidByDistrictAllV3(true, "scst", userIdList);
					} else {
						startupIdList = startupPartnerRepository.getStartupidByDistrict(true,
								startupListDTO.getDistrict(), "scst", userIdList);
					}
				} else {
					startupIdList = startupPartnerRepository.getStartupidByFund(true, "scst", userIdList);
				}
			}
		}

		if (startupIdList != null && startupIdList.size() > 0) {
			startupPartnerModelPage = startupPartnerRepository.findByStartupidInAndFundContains(startupIdList, "scst",
					paging);
		}

		if (startupPartnerModelPage != null && startupPartnerModelPage.getContent() != null
				&& startupPartnerModelPage.getContent().size() > 0) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (startupPartnerModelList.size() > 0) {

				startupDTOList = startupPartnerModelList.stream()
						.map(model -> constructReportStartupPartnerModel(model)).collect(Collectors.toList());
				if (startupListDTO.getDownload() != null && startupListDTO.getDownload().equalsIgnoreCase("Yes")) {
					UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
					RolesModel rolesModel = rolesRepository.findByIdAndActive(userModel.getRoleid(), true);
					pdfUtil.reportPdf(startupDTOList, rolesModel.getRole(), response);
				} else {
					startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
					startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
					startupListDTO.setStartups(startupDTOList);
				}
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public void exportSCSTDetails(List<Long> startupId, HttpServletResponse response) {

		exportStartupsImpl.exportSCSTDetails(startupId, response);
	}

	public ResponseEntity<byte[]> scstAndHubAdminReportAsPdf(HttpServletResponse response) {

		byte[] returnValue = null;

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		RolesModel rolesModel = rolesRepository.findByIdAndActive(userModel.getRoleid(), true);

		List<StartupPartnerModel> startupPartnerModelList = startupPartnerRepository
				.getListUsingFundContainsAndActive("scst", true);

		if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {

			List<StartupDTO> startupDTOList = startupPartnerModelList.stream()
					.map(model -> constructReportStartupPartnerModel(model)).collect(Collectors.toList());
			returnValue = pdfUtil.reportPdf(startupDTOList, rolesModel.getRole(), response);
		}

		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
		String currentDateTime = dateFormatter.format(new Date());

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Report" + currentDateTime + ".pdf")
				.contentType(MediaType.APPLICATION_PDF).body(returnValue);
	}

	public void scstAdminMailScheduleOn8thOfEveryMonth() {

		Map<String, Long> countMap = new HashMap<>();
		Map<String, Long> countMap7Day = new HashMap<>();
		Map<String, Long> countMap15day = new HashMap<>();

		try {
			List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 7);
			if (userModelList != null && userModelList.size() > 0) {
				for (UserModel userModel : userModelList) {

					List<Object[]> objectList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst", true,
									userModel.getId());

					if (objectList != null && objectList.size() > 0) {
						for (Object[] objectArray : objectList) {
							countMap.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object7DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd7Days("scst", true, userModel.getId());

					if (object7DayList != null && object7DayList.size() > 0) {
						for (Object[] objectArray : object7DayList) {
							countMap7Day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object15DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd15Days("scst", true, userModel.getId());

					if (object15DayList != null && object15DayList.size() > 0) {
						for (Object[] objectArray : object15DayList) {
							countMap15day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					if (countMap != null && countMap7Day != null && countMap15day != null) {
						pdfUtil.scheduleReportAsPdf(userModel, 0, countMap, countMap7Day, countMap15day);
					}
				}
			}
		} catch (Exception ex) {
			ErrorLogModel errorLogModel = ErrorLogModel.builder().code("1000").message(ex.getMessage()).build();
			errorLogRepository.save(errorLogModel);
		}
	}

	public void scstAdminMailScheduleOn20thOfEveryMonth() {

		Map<String, Long> countMap = new HashMap<>();
		Map<String, Long> countMap7Day = new HashMap<>();
		Map<String, Long> countMap15day = new HashMap<>();

		try {
			List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 7);
			if (userModelList != null && userModelList.size() > 0) {
				for (UserModel userModel : userModelList) {

					List<Object[]> objectList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst", true,
									userModel.getId());

					if (objectList != null && objectList.size() > 0) {
						for (Object[] objectArray : objectList) {
							countMap.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object7DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd7Days("scst", true, userModel.getId());

					if (object7DayList != null && object7DayList.size() > 0) {
						for (Object[] objectArray : object7DayList) {
							countMap7Day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object15DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd15Days("scst", true, userModel.getId());

					if (object15DayList != null && object15DayList.size() > 0) {
						for (Object[] objectArray : object15DayList) {
							countMap15day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					if (countMap != null && countMap7Day != null && countMap15day != null) {
						pdfUtil.scheduleReportAsPdf(userModel, 0, countMap, countMap7Day, countMap15day);
					}
				}
			}
		} catch (Exception ex) {
			ErrorLogModel errorLogModel = ErrorLogModel.builder().code("1000").message(ex.getMessage()).build();
			errorLogRepository.save(errorLogModel);
		}
	}

	public void hubAdminMailScheduleOn8thOfEveryMonth() {

		Map<String, Long> countMap = new HashMap<>();
		Map<String, Long> countMap7Day = new HashMap<>();
		Map<String, Long> countMap15day = new HashMap<>();

		try {
			List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 7);
			if (userModelList != null && userModelList.size() > 0) {
				for (UserModel userModel : userModelList) {

					List<Object[]> objectList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst", true,
									userModel.getId());

					if (objectList != null && objectList.size() > 0) {
						for (Object[] objectArray : objectList) {
							countMap.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object7DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd7Days("scst", true, userModel.getId());

					if (object7DayList != null && object7DayList.size() > 0) {
						for (Object[] objectArray : object7DayList) {
							countMap7Day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object15DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd15Days("scst", true, userModel.getId());

					if (object15DayList != null && object15DayList.size() > 0) {
						for (Object[] objectArray : object15DayList) {
							countMap15day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					if (countMap != null && countMap7Day != null && countMap15day != null) {
						pdfUtil.scheduleReportAsPdf(userModel, 0, countMap, countMap7Day, countMap15day);
					}
				}
			}
		} catch (Exception ex) {
			ErrorLogModel errorLogModel = ErrorLogModel.builder().code("1000").message(ex.getMessage()).build();
			errorLogRepository.save(errorLogModel);
		}
	}

	public void hubAdminMailScheduleOn20thOfEveryMonth() {

		Map<String, Long> countMap = new HashMap<>();
		Map<String, Long> countMap7Day = new HashMap<>();
		Map<String, Long> countMap15day = new HashMap<>();

		try {
			List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 7);
			if (userModelList != null && userModelList.size() > 0) {
				for (UserModel userModel : userModelList) {

					List<Object[]> objectList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst", true,
									userModel.getId());

					if (objectList != null && objectList.size() > 0) {
						for (Object[] objectArray : objectList) {
							countMap.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object7DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd7Days("scst", true, userModel.getId());

					if (object7DayList != null && object7DayList.size() > 0) {
						for (Object[] objectArray : object7DayList) {
							countMap7Day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object15DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd15Days("scst", true, userModel.getId());

					if (object15DayList != null && object15DayList.size() > 0) {
						for (Object[] objectArray : object15DayList) {
							countMap15day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					if (countMap != null && countMap7Day != null && countMap15day != null) {
						pdfUtil.scheduleReportAsPdf(userModel, 0, countMap, countMap7Day, countMap15day);
					}
				}
			}
		} catch (Exception ex) {
			ErrorLogModel errorLogModel = ErrorLogModel.builder().code("1000").message(ex.getMessage()).build();
			errorLogRepository.save(errorLogModel);
		}
	}

	public void hubAdminMailScheduleOnEveryWeekMonday() {

		Map<String, Long> countMap = new HashMap<>();
		Map<String, Long> countMap7Day = new HashMap<>();
		Map<String, Long> countMap15day = new HashMap<>();

		try {
			List<UserModel> userModelList = userRepository.findByActiveAndRoleid(true, 7);
			if (userModelList != null && userModelList.size() > 0) {
				for (UserModel userModel : userModelList) {

					List<Object[]> objectList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAndInvestorId("scst", true,
									userModel.getId());

					if (objectList != null && objectList.size() > 0) {
						for (Object[] objectArray : objectList) {
							countMap.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object7DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd7Days("scst", true, userModel.getId());

					if (object7DayList != null && object7DayList.size() > 0) {
						for (Object[] objectArray : object7DayList) {
							countMap7Day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					List<Object[]> object15DayList = startupPartnerRepository
							.getCountByRoundandStatusFundContainsAndActiveAnd15Days("scst", true, userModel.getId());

					if (object15DayList != null && object15DayList.size() > 0) {
						for (Object[] objectArray : object15DayList) {
							countMap15day.put(objectArray[0].toString() + "-" + objectArray[1].toString(),
									objectArray[2] instanceof Long ? (Long) objectArray[2] : 0);
						}
					}

					if (countMap != null && countMap7Day != null && countMap15day != null) {
						pdfUtil.scheduleReportAsPdf(userModel, 0, countMap, countMap7Day, countMap15day);
					}
				}
			}
		} catch (Exception ex) {
			ErrorLogModel errorLogModel = ErrorLogModel.builder().code("1000").message(ex.getMessage()).build();
			errorLogRepository.save(errorLogModel);
		}
	}

	public void adminReportExport(SCSTStartupListDTO startupListDTO, HttpServletResponse response) {

		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, Integer.MAX_VALUE, Sort.by("startupname").ascending());
		}

		if (startupListDTO.getFromYear() > 0) {
			if (startupListDTO.getFromMonth() > 0) {
				zdtstart = ZonedDateTime.of(
						LocalDate.of(startupListDTO.getFromYear(), startupListDTO.getFromMonth(), 1),
						LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
				// zdtend = zdtstart.plusMonths(1);
			} else {
				zdtstart = ZonedDateTime.of(LocalDate.of(startupListDTO.getFromYear(), 1, 1), LocalTime.of(0, 1),
						ZoneId.of("Asia/Calcutta"));
				// zdtend = zdtstart.plusMonths(11).plusDays(30);
			}
		} else {
			zdtstart = ZonedDateTime.of(LocalDate.of(2022, 1, 1), LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
			java.time.temporal.ChronoUnit.YEARS.between(zdtstart, ZonedDateTime.now());
			// zdtend = zdtstart.plusMonths(11).plusYears(years).plusDays(30);
		}

		if (startupListDTO.getToYear() > 0) {
			if (startupListDTO.getToMonthName() >= 0) {
				int toMonth = 0;
				if (startupListDTO.getToMonthName() >= 12)
					toMonth = 11;
				else
					toMonth = startupListDTO.getToMonthName();
				YearMonth date = YearMonth.of(startupListDTO.getToYear(), toMonth + 1);
				zdtend = ZonedDateTime.of(
						LocalDate.of(startupListDTO.getToYear(), toMonth + 1, date.atEndOfMonth().getDayOfMonth()),
						LocalTime.of(23, 59), ZoneId.of("Asia/Calcutta"));
			} else {
				zdtend = ZonedDateTime.of(LocalDate.of(startupListDTO.getToYear(), 12, 31), LocalTime.of(23, 59),
						ZoneId.of("Asia/Calcutta"));
				// zdtend = zdtstart.plusMonths(11).plusDays(30);
			}
		}

		List<Integer> selectedIds = null;
		if (startupListDTO.getStatus() > 50) {

			if (startupListDTO.getStatus() == 51) {
				selectedIds = Arrays.asList(0, 1, 2);
			} else if (startupListDTO.getStatus() == 52) {
				selectedIds = Arrays.asList(1, 3, 4, 28, 5, 6, 7, 8, 9, 20, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21,
						22, 23, 24, 25, 26, 27);
			} else if (startupListDTO.getStatus() == 53) {
				selectedIds = Arrays.asList(5, 6, 9);
			} else if (startupListDTO.getStatus() == 54) {
				selectedIds = Arrays.asList(7, 8, 10, 11, 12);
			} else if (startupListDTO.getStatus() == 55) {
				selectedIds = Arrays.asList(11, 13, 14, 12, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27);
			} else if (startupListDTO.getStatus() == 56) {
				selectedIds = Arrays.asList(13, 15, 16, 14, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27);
			} else if (startupListDTO.getStatus() == 57) {
				selectedIds = Arrays.asList(17, 18, 19, 20, 26, 27, 21, 22, 23, 24, 25);
			} else if (startupListDTO.getStatus() == 58) {
				selectedIds = Arrays.asList(20, 21, 22, 23, 24);
			} else if (startupListDTO.getStatus() == 101) {
				selectedIds = Arrays.asList(5, 6, 9, 7, 8, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24,
						25, 26, 27);
			}
		} else {
			selectedIds = List.of(startupListDTO.getStatus());
		}

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> searchStringSpec = null;
		Specification<StartupPartnerModel> onboardTypeSpec = null;
		Specification<StartupPartnerModel> statusSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;
		Specification<StartupPartnerModel> jurySpec = null;

		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.like(root.get("fund"), "%scst%");

		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		if (startupListDTO.getFromYear() > 0) {
			final ZonedDateTime finalZdtstart = zdtstart;
			if (startupListDTO.getToYear() > 0) {
				ZonedDateTime finalZdtend = zdtend;
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
						finalZdtstart, finalZdtend);
			} else
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder
						.greaterThanOrEqualTo(root.get("createdtimestamp"), finalZdtstart);

		}
		if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
				&& !startupListDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
					"%" + startupListDTO.getDistrict() + "%");
		}
		if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()
				&& !startupListDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
					"%" + startupListDTO.getHub() + "%");
		}
		if (startupListDTO.getOnboardType() != 0) {
			if (startupListDTO.getOnboardType() == 1)
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("imported"), true);
			else
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get("imported"),
						true);
		}
		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			searchStringSpec = (root, query, criteriaBuilder) -> {
				return criteriaBuilder.like(criteriaBuilder.lower(root.get("startupname")),
						"%" + startupListDTO.getSearchString().toLowerCase() + "%");
			};
		}
		if (startupListDTO.getStatus() != 100) {
			final List<Integer> statusList = selectedIds;
			if (statusList != null)
				statusSpec = (root, query, criteriaBuilder) -> root.get("selected").in(statusList);
		}

		if (startupListDTO.getJuryID() != 0) {
			jurySpec = (root, query, criteriaBuilder) -> {

				Subquery<String> subquery = query.subquery(String.class);

				Root<StartupJuryModel> subJury = subquery.from(StartupJuryModel.class);

				// Select the startups based on jury id from startupJury
				subquery.select(subJury.get("startupid"))
						.where(criteriaBuilder.equal(subJury.get("juryid"), startupListDTO.getJuryID()));

				// Select startups that matches above criteria
				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};
		}
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec).and(onboardTypeSpec)
				.and(searchStringSpec).and(statusSpec).and(dateSpec).and(jurySpec);

		startupPartnerModelPage = startupPartnerRepository.findAll(combinedSpec, paging);

		if (!startupPartnerModelPage.getContent().isEmpty()) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (!startupPartnerModelList.isEmpty()) {

				startupDTOList = startupPartnerModelList.stream()
						.map(this::constructSCSTStartupDTOfromStartupPartnerModel).collect(Collectors.toList());
				if (startupDTOList != null && startupDTOList.size() > 0) {
					UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
					exportStartupsImpl.exportStartupsListForAdmin(startupDTOList, userModel, response);
				}
			}
		}
	}

	public void adminReportExportV2(SCSTStartupListDTO startupListDTO, HttpServletResponse response) {
		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}
		if (userModel != null) {
			if (startupListDTO.getFromYear() > 0) {
				if (startupListDTO.getFromMonth() > 0) {
					zdtstart = ZonedDateTime.of(
							LocalDate.of(startupListDTO.getFromYear(), startupListDTO.getFromMonth(), 1),
							LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
					// zdtend = zdtstart.plusMonths(1);
				} else {
					zdtstart = ZonedDateTime.of(LocalDate.of(startupListDTO.getFromYear(), 1, 1), LocalTime.of(0, 1),
							ZoneId.of("Asia/Calcutta"));
					// zdtend = zdtstart.plusMonths(11).plusDays(30);
				}
			} else {
				zdtstart = ZonedDateTime.of(LocalDate.of(2022, 1, 1), LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
				java.time.temporal.ChronoUnit.YEARS.between(zdtstart, ZonedDateTime.now());
				// zdtend = zdtstart.plusMonths(11).plusYears(years).plusDays(30);
			}

			if (startupListDTO.getToYear() > 0) {
				if (startupListDTO.getToMonthName() >= 0) {
					int toMonth = 0;
					if (startupListDTO.getToMonthName() >= 12)
						toMonth = 11;
					else
						toMonth = startupListDTO.getToMonthName();
					YearMonth date = YearMonth.of(startupListDTO.getToYear(), toMonth + 1);
					zdtend = ZonedDateTime.of(
							LocalDate.of(startupListDTO.getToYear(), toMonth + 1, date.atEndOfMonth().getDayOfMonth()),
							LocalTime.of(23, 59), ZoneId.of("Asia/Calcutta"));
				} else {
					zdtend = ZonedDateTime.of(LocalDate.of(startupListDTO.getToYear(), 12, 31), LocalTime.of(23, 59),
							ZoneId.of("Asia/Calcutta"));
					// zdtend = zdtstart.plusMonths(11).plusDays(30);
				}
			}
			Sort sort = Sort.by("startupname").ascending();

			List<Integer> selectedIds = null;
			if (startupListDTO.getStatus() > 50) {
				if (userModel.getRoleid() == 8 || userModel.getRoleid() == 9) {
					if (startupListDTO.isClarificationPendingWithstartup()
							|| startupListDTO.isClarificationPendingWithStakeholder()) {
						if (startupListDTO.getStatus() == 51) {
							selectedIds = Arrays.asList(0);
						} else if (startupListDTO.getStatus() == 52) {
							selectedIds = Arrays.asList(1);
						} else if (startupListDTO.getStatus() == 53) {
							selectedIds = Arrays.asList(5);
						} else if (startupListDTO.getStatus() == 54) {
							selectedIds = Arrays.asList(8);
						} else if (startupListDTO.getStatus() == 57) {
							selectedIds = Arrays.asList(17);
						} else if (startupListDTO.getStatus() == 58) {
							selectedIds = Arrays.asList(31, 20);
						} else if (startupListDTO.getStatus() == 100) {
							selectedIds = Arrays.asList(0, 1, 5, 8, 17, 31);
						}
					} else {
						if (startupListDTO.getStatus() == 51) {
							selectedIds = Arrays.asList(0, 1, 2);
						} else if (startupListDTO.getStatus() == 52) {
							selectedIds = Arrays.asList(1, 28, 3, 4);
						} else if (startupListDTO.getStatus() == 53) {
							selectedIds = Arrays.asList(3, 5, 6, 9);
						} else if (startupListDTO.getStatus() == 54) {
							selectedIds = Arrays.asList(7, 8, 10, 11, 12);
						} else if (startupListDTO.getStatus() == 55) {
							selectedIds = Arrays.asList(11, 13, 14, 29);
						} else if (startupListDTO.getStatus() == 56) {
							selectedIds = Arrays.asList(13, 15, 16, 30);
						} else if (startupListDTO.getStatus() == 57) {
							selectedIds = Arrays.asList(16, 17, 18, 19, 20);
						} else if (startupListDTO.getStatus() == 58) {
							// cp
							selectedIds = Arrays.asList(20, 21, 31, 23);
						} else if (startupListDTO.getStatus() == 59) {
							// fd
							selectedIds = Arrays.asList(22, 24);
						} else if (startupListDTO.getStatus() == 60) {
							// cs
							selectedIds = Arrays.asList(26, 27, 32);
						} else if (startupListDTO.getStatus() == 101) {
							selectedIds = Arrays.asList(5, 6, 9, 7, 8, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21,
									22, 23, 24, 25, 26, 27, 30, 31, 32);
						}
					}
				} else {
					if (startupListDTO.isClarificationPendingWithstartup()
							|| startupListDTO.isClarificationPendingWithStakeholder()) {
						if (startupListDTO.getStatus() == 51) {
							selectedIds = Arrays.asList(0);
						} else if (startupListDTO.getStatus() == 52) {
							selectedIds = Arrays.asList(1);
						} else if (startupListDTO.getStatus() == 53) {
							selectedIds = Arrays.asList(5);
						} else if (startupListDTO.getStatus() == 54) {
							selectedIds = Arrays.asList(8);
						} else if (startupListDTO.getStatus() == 57) {
							selectedIds = Arrays.asList(17, 31, 20);
						} else if (startupListDTO.getStatus() == 101) {
							selectedIds = Arrays.asList(5, 8);
						}
					} else {
						if (startupListDTO.getStatus() == 51) {
							selectedIds = Arrays.asList(0, 1, 2);
						} else if (startupListDTO.getStatus() == 52) {
							if (userModel.getRoleid() == 3) {
								selectedIds = Arrays.asList(1, 3, 4, 28, 5, 6, 7, 8, 9, 20, 11, 12, 13, 14, 15, 16, 17,
										18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 30, 31, 32);
							} else {
								selectedIds = Arrays.asList(1, 28, 3, 4);
							}
						} else if (startupListDTO.getStatus() == 53) {
							selectedIds = Arrays.asList(3, 5, 6, 9);
						} else if (startupListDTO.getStatus() == 54) {
							selectedIds = Arrays.asList(7, 8, 10, 11, 12);
						} else if (startupListDTO.getStatus() == 55) {
							selectedIds = Arrays.asList(11, 13, 14, 12, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26,
									27, 29);
						} else if (startupListDTO.getStatus() == 56) {
							selectedIds = Arrays.asList(13, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 30);
						} else if (startupListDTO.getStatus() == 57) {
							selectedIds = Arrays.asList(16, 17, 18, 19, 20, 26, 27, 21, 22, 23, 24, 25, 27, 30, 31, 32);
						} else if (startupListDTO.getStatus() == 58) {
							// cp
							selectedIds = Arrays.asList(21, 31, 23, 22);
						} else if (startupListDTO.getStatus() == 59) {
							// fd
							selectedIds = Arrays.asList(22, 24);
						} else if (startupListDTO.getStatus() == 60) {
							// cs
							selectedIds = Arrays.asList(26, 27, 32);
						} else if (startupListDTO.getStatus() == 101) {
							selectedIds = Arrays.asList(5, 6, 9, 7, 8, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21,
									22, 23, 24, 25, 26, 27, 3, 30, 31, 32);
						}
					}
				}
			} else {
				selectedIds = List.of(startupListDTO.getStatus());
			}

			Specification<StartupPartnerModel> combinedSpec = null;
			Specification<StartupPartnerModel> districtSpec = null;
			Specification<StartupPartnerModel> hubSpec = null;
			Specification<StartupPartnerModel> searchStringSpec = null;
			Specification<StartupPartnerModel> onboardTypeSpec = null;
			Specification<StartupPartnerModel> statusSpec = null;
			Specification<StartupPartnerModel> dateSpec = null;
			Specification<StartupPartnerModel> jurySpec = null;
			Specification<StartupPartnerModel> juryPresentSpec = null;
//			Specification<StartupPartnerModel> statushistorySpec = null;
			Specification<StartupPartnerModel> appNoSearchString = null;
			Specification<StartupPartnerModel> reportsubmittedSpec = null;
			Specification<StartupPartnerModel> clarificationSpec = null;

			Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
					.like(root.get("fund"), "%scst%");

			Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
					.equal(root.get("active"), true);

			// bdd

			if (startupListDTO.isNotificationAlert()) {
				if (userModel.getRoleid() == 14) {
					if (startupListDTO.getStatus() == 17) {

						reportsubmittedSpec = (root, query, criteriaBuilder) -> {

							Subquery<Long> subquery = query.subquery(Long.class);
							Root<DocumentsModel> subReport = subquery.from(DocumentsModel.class);

							subquery.select(subReport.get("parentid")).where(
									criteriaBuilder.equal(subReport.get("type"), "LDD-REPORT"),
									criteriaBuilder.equal(subReport.get("active"), true));
							return criteriaBuilder.not(root.get("id").in(subquery));
						};

					} else if (startupListDTO.getStatus() == 31) {

						reportsubmittedSpec = (root, query, criteriaBuilder) -> {

							Subquery<Long> subquery = query.subquery(Long.class);
							Root<DocumentsModel> subReport = subquery.from(DocumentsModel.class);

							subquery.select(subReport.get("parentid")).where(
									criteriaBuilder.equal(subReport.get("type"), "CP-LDD-REPORT"),
									criteriaBuilder.equal(subReport.get("active"), true));
							return criteriaBuilder.not(root.get("id").in(subquery));
						};

					} else if (startupListDTO.getStatus() == 32) {

						reportsubmittedSpec = (root, query, criteriaBuilder) -> {

							Subquery<Long> subquery = query.subquery(Long.class);
							Root<DocumentsModel> subReport = subquery.from(DocumentsModel.class);

							subquery.select(subReport.get("parentid")).where(
									criteriaBuilder.equal(subReport.get("type"), "CS-LDD-REPORT"),
									criteriaBuilder.equal(subReport.get("active"), true));
							return criteriaBuilder.not(root.get("id").in(subquery));
						};

					}
				} else if (userModel.getRoleid() == 15) {
					if (startupListDTO.getStatus() == 17) {

						reportsubmittedSpec = (root, query, criteriaBuilder) -> {

							Subquery<Long> subquery = query.subquery(Long.class);
							Root<DocumentsModel> subReport = subquery.from(DocumentsModel.class);

							subquery.select(subReport.get("parentid")).where(
									criteriaBuilder.equal(subReport.get("type"), "FDD-REPORT"),
									criteriaBuilder.equal(subReport.get("active"), true));
							return criteriaBuilder.not(root.get("id").in(subquery));
						};

					} else if (startupListDTO.getStatus() == 31) {

						reportsubmittedSpec = (root, query, criteriaBuilder) -> {

							// Subquery to fetch startupapplicationid from DocumentsModel where type =
							// 'LDD-REPORT'
							Subquery<Long> subquery = query.subquery(Long.class);
							Root<DocumentsModel> subRoot = subquery.from(DocumentsModel.class);

							subquery.select(subRoot.get("parentid"))
									.where(criteriaBuilder.equal(subRoot.get("type"), "CP-FDD-REPORT"));

							// Main query: Fetch startupid from StartupPartnerTable where no matching record
							// exists in DocumentsModel
							return criteriaBuilder.not(root.get("id").in(subquery));
						};

					} else if (startupListDTO.getStatus() == 32) {

						reportsubmittedSpec = (root, query, criteriaBuilder) -> {

							// Subquery to fetch startupapplicationid from DocumentsModel where type =
							// 'LDD-REPORT'
							Subquery<Long> subquery = query.subquery(Long.class);
							Root<DocumentsModel> subRoot = subquery.from(DocumentsModel.class);

							subquery.select(subRoot.get("parentid"))
									.where(criteriaBuilder.equal(subRoot.get("type"), "CS-FDD-REPORT"));

							// Main query: Fetch startupid from StartupPartnerTable where no matching record
							// exists in DocumentsModel
							return criteriaBuilder.not(root.get("id").in(subquery));
						};

					}
				}
			}
			if (startupListDTO.getFromYear() > 0) {
				final ZonedDateTime finalZdtstart = zdtstart;
				if (startupListDTO.getToYear() > 0) {
					ZonedDateTime finalZdtend = zdtend;
					dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
							finalZdtstart, finalZdtend);
				} else
					dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder
							.greaterThanOrEqualTo(root.get("createdtimestamp"), finalZdtstart);

			}
			if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
					&& !startupListDTO.getDistrict().equalsIgnoreCase("ALL")) {
				districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
						"%" + startupListDTO.getDistrict() + "%");
			}
			if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()
					&& !startupListDTO.getHub().equalsIgnoreCase("ALL")) {
				hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
						"%" + startupListDTO.getHub() + "%");
			}
			if (startupListDTO.getOnboardType() != 0) {
				if (startupListDTO.getOnboardType() == 1)
					onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("imported"),
							true);
				else
					onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get("imported"),
							true);
			}
			if (startupListDTO.getAppNoSearchString() != null && !startupListDTO.getAppNoSearchString().isEmpty()) {
				appNoSearchString = (root, query, criteriaBuilder) -> {

					Subquery<String> subquery = query.subquery(String.class);

					Root<StartupApplicationModel> subString = subquery.from(StartupApplicationModel.class);

					subquery.select(subString.get("userid"))
							.where(criteriaBuilder.and(
									criteriaBuilder.like(criteriaBuilder.lower(subString.get("applicationno")),
											"%" + startupListDTO.getAppNoSearchString().toLowerCase() + "%"),
									criteriaBuilder.equal(subString.get("active"), true)));
					return criteriaBuilder.in(root.get("startupid")).value(subquery);
				};
			} else {
				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					searchStringSpec = (root, query, criteriaBuilder) -> {
						return criteriaBuilder.like(criteriaBuilder.lower(root.get("startupname")),
								"%" + startupListDTO.getSearchString().toLowerCase() + "%");
					};
				}
			}
			if (startupListDTO.isClarificationPendingWithstartup()
					|| startupListDTO.isClarificationPendingWithStakeholder()) {
				if (userModel.getRoleid() == 7
						&& (startupListDTO.getStatus() == 100 || startupListDTO.getStatus() == 1)) {
					selectedIds = Arrays.asList(0);
				}
				if ((userModel.getRoleid() == 8 || userModel.getRoleid() == 9)
						&& (startupListDTO.getPhaseValue().equalsIgnoreCase("Screening")
								&& startupListDTO.getStatus() == 1)) {
					selectedIds = Arrays.asList(0);
				}
				final List<Integer> statusList = selectedIds;
				if (statusList != null)
					statusSpec = (root, query, criteriaBuilder) -> root.get("selected").in(statusList);
			} else {
				if (startupListDTO.getStatus() != 100) {
					final List<Integer> statusList = selectedIds;
					if (statusList != null)
						statusSpec = (root, query, criteriaBuilder) -> root.get("selected").in(statusList);
				}
			}
			if (startupListDTO.getJuryID() != 0) {
				jurySpec = (root, query, criteriaBuilder) -> {
					Subquery<String> subquery = query.subquery(String.class);
					Root<StartupJuryModel> subJury = subquery.from(StartupJuryModel.class);
					subquery.select(subJury.get("startupid"))
							.where(criteriaBuilder.and(
									criteriaBuilder.equal(subJury.get("juryid"), startupListDTO.getJuryID()),
									criteriaBuilder.equal(subJury.get("active"), true)));
					return criteriaBuilder.in(root.get("startupid")).value(subquery);
				};
			}
			if (userModel.getRoleid() == 3) {
				List<UserModel> hubList = userRepository.findByActiveAndRoleidOrderByName(true, 7);
				List<Long> secoundPanelroundList = new ArrayList<>();
				List<Long> panelRoundJuryIdList = new ArrayList<>();
				for (UserModel hub : hubList) {
					long secondPanelRound = panelRoundsRepository.getNextPanelRound(true, hub.getId(), 1);
					secoundPanelroundList.add(secondPanelRound);
				}
				if (secoundPanelroundList != null && secoundPanelroundList.size() > 0) {
					for (long secondPanelRound : secoundPanelroundList) {
						PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
								.findByJuryidAndPanelroundsidAndActive(userModel.getId(), secondPanelRound, true);
						if (panelRoundJuryModel != null) {
							panelRoundJuryIdList.add(panelRoundJuryModel.getId());
						}
					}
				}
				juryPresentSpec = (root, query, criteriaBuilder) -> {
					Subquery<String> subquery = query.subquery(String.class);
					Root<StartupPanelRoundJuryModel> subJury = subquery.from(StartupPanelRoundJuryModel.class);

					Predicate absentFalse = criteriaBuilder.equal(subJury.get("absent"), false);
					Predicate activeTrue = criteriaBuilder.equal(subJury.get("active"), true);

					Predicate panelRoundJuryFilter = panelRoundJuryIdList != null && !panelRoundJuryIdList.isEmpty()
							? subJury.get("panelroundjuryid").in(panelRoundJuryIdList)
							: criteriaBuilder.conjunction();

					subquery.select(subJury.get("startupid"))
							.where(criteriaBuilder.and(absentFalse, activeTrue, panelRoundJuryFilter)).distinct(true); // Prevent
																														// duplicates

					return criteriaBuilder.in(root.get("startupid")).value(subquery);
				};

			}

			if (startupListDTO.isClarificationPendingWithStakeholder()
					|| startupListDTO.isClarificationPendingWithstartup()) {
				clarificationSpec = constructClarificationSpec(clarificationSpec, userModel, startupListDTO);
			}

			combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec)
					.and(juryPresentSpec).and(onboardTypeSpec).and(searchStringSpec).and(statusSpec).and(dateSpec)
					.and(clarificationSpec).and(appNoSearchString).and(jurySpec).and(reportsubmittedSpec);

			if (startupListDTO.getExportType().equalsIgnoreCase("All")) {
				combinedSpec = Specification.where(activeSpec).and(fundSpec);
				startupPartnerModelList = startupPartnerRepository.findAll(combinedSpec, sort);
			} else if (startupListDTO.getExportType().equalsIgnoreCase("Filtered")) {
				combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec)
						.and(clarificationSpec).and(juryPresentSpec).and(onboardTypeSpec).and(searchStringSpec)
						.and(statusSpec).and(dateSpec).and(appNoSearchString).and(jurySpec).and(reportsubmittedSpec);
				startupPartnerModelList = startupPartnerRepository.findAll(combinedSpec, sort);
			} else if (startupListDTO.getExportType().equalsIgnoreCase("CurrentPage")) {
				combinedSpec = Specification.where(fundSpec).and(activeSpec).and(districtSpec).and(hubSpec)
						.and(clarificationSpec).and(juryPresentSpec).and(onboardTypeSpec).and(searchStringSpec)
						.and(statusSpec).and(dateSpec).and(appNoSearchString).and(jurySpec).and(reportsubmittedSpec);
				startupPartnerModelPage = startupPartnerRepository.findAll(combinedSpec, paging);
				startupPartnerModelList = startupPartnerModelPage.getContent();

			}

			if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
				if (!startupPartnerModelList.isEmpty()) {

					startupDTOList = startupPartnerModelList.stream()
							.map(this::constructSCSTStartupDTOfromStartupPartnerModel).collect(Collectors.toList());
					if (startupDTOList != null && startupDTOList.size() > 0) {
						exportStartupsImpl.exportStartupsListForAdmin(startupDTOList, userModel, response);
					}
				}
			}
		}
	}

	private Specification<StartupPartnerModel> constructClarificationSpec(
			Specification<StartupPartnerModel> clarificationSpec, UserModel userModel,
			SCSTStartupListDTO startupListDTO) {

		long roleId = userModel.getRoleid();
		long status = startupListDTO.getStatus();
		if (startupListDTO.isClarificationPendingWithstartup()
				&& !startupListDTO.isClarificationPendingWithStakeholder()) {

			if (roleId == 9 || roleId == 8) {
				clarificationSpec = (root, query, criteriaBuilder) -> {
					List<Predicate> predicates = new ArrayList<>();

					// From StartupBddModel
					Subquery<Long> bddSubquery = query.subquery(Long.class);
					Root<StartupBddModel> bddRoot = bddSubquery.from(StartupBddModel.class);
					bddSubquery.select(bddRoot.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(bddRoot.get("status"), 2),
							criteriaBuilder.equal(bddRoot.get("active"), true));
					predicates.add(root.get("startupid").in(bddSubquery));

					// From StartupLddModel
					Subquery<Long> lddSubquery = query.subquery(Long.class);
					Root<StartupLddModel> lddRoot = lddSubquery.from(StartupLddModel.class);
					lddSubquery.select(lddRoot.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(lddRoot.get("status"), 2),
							criteriaBuilder.equal(lddRoot.get("active"), true));
					predicates.add(root.get("startupid").in(lddSubquery));

					// From StartupFddModel
					Subquery<Long> fddSubquery = query.subquery(Long.class);
					Root<StartupFddModel> fddRoot = fddSubquery.from(StartupFddModel.class);
					fddSubquery.select(fddRoot.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(fddRoot.get("status"), 2),
							criteriaBuilder.equal(fddRoot.get("active"), true));
					predicates.add(root.get("startupid").in(fddSubquery));

					// From CPAdditionalInfoHistoryModel - type LDD
					Subquery<Long> cpLddSubquery = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> cpLddRoot = cpLddSubquery
							.from(CPAdditionalInfoHistoryModel.class);
					cpLddSubquery.select(cpLddRoot.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(cpLddRoot.get("status"), 0),
							criteriaBuilder.equal(cpLddRoot.get("type"), "LDD"),
							criteriaBuilder.equal(cpLddRoot.get("active"), true));
					predicates.add(root.get("startupid").in(cpLddSubquery));

					// From CPAdditionalInfoHistoryModel - type FDD
					Subquery<Long> cpFddSubquery = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> cpFddRoot = cpFddSubquery
							.from(CPAdditionalInfoHistoryModel.class);
					cpFddSubquery.select(cpFddRoot.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(cpFddRoot.get("status"), 0),
							criteriaBuilder.equal(cpFddRoot.get("type"), "FDD"),
							criteriaBuilder.equal(cpFddRoot.get("active"), true));
					predicates.add(root.get("startupid").in(cpFddSubquery));

					// --- Hub Clarification with selected = 0 or 1 ---
					Subquery<Long> hubSelectedSubquery = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> aiHub = hubSelectedSubquery.from(AdditionalInfoHistoryModel.class);
					Root<StartupPartnerModel> partnerHub = hubSelectedSubquery.from(StartupPartnerModel.class);

					// Base condition: status = 0 and active = true
					Predicate baseHubPredicate = criteriaBuilder.and(criteriaBuilder.equal(aiHub.get("status"), 0),
							criteriaBuilder.equal(aiHub.get("active"), true),
							criteriaBuilder.equal(aiHub.get("startupid"), partnerHub.get("startupid")));

					// Case 1: selected = 0 AND userid = partnerid
					Predicate selected0 = criteriaBuilder.and(criteriaBuilder.equal(partnerHub.get("selected"), 0),
							criteriaBuilder.equal(aiHub.get("userid"), partnerHub.get("partnerorinvestorid")));

					// Case 2: selected = 1 AND userid != partnerid
					Predicate selected1 = criteriaBuilder.and(criteriaBuilder.equal(partnerHub.get("selected"), 1),
							criteriaBuilder.notEqual(aiHub.get("userid"), partnerHub.get("partnerorinvestorid")));

					// Combine both selected=0 and selected=1 cases
					hubSelectedSubquery.select(aiHub.get("startupid")).distinct(true)
							.where(criteriaBuilder.and(baseHubPredicate, criteriaBuilder.or(selected0, selected1)));

					// Add to predicates
					predicates.add(root.get("startupid").in(hubSelectedSubquery));

					return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
				};
			}
		}
		if (startupListDTO.isClarificationPendingWithStakeholder()
				&& !startupListDTO.isClarificationPendingWithstartup()) {
			// bdd

			if (roleId == 9 || roleId == 8) {
				clarificationSpec = (root, query, criteriaBuilder) -> {
					query.distinct(true);

					// --- BDD Part ---
					Subquery<Long> bddStatus3 = query.subquery(Long.class);
					Root<StartupBddModel> bdd3 = bddStatus3.from(StartupBddModel.class);
					bddStatus3.select(bdd3.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(bdd3.get("status"), 3),
							criteriaBuilder.equal(bdd3.get("active"), true));

					Subquery<Long> bddStatus2 = query.subquery(Long.class);
					Root<StartupBddModel> bdd2 = bddStatus2.from(StartupBddModel.class);
					bddStatus2.select(bdd2.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(bdd2.get("status"), 2),
							criteriaBuilder.equal(bdd2.get("active"), true));

					Predicate bddOnlyStatus3 = criteriaBuilder.and(root.get("startupid").in(bddStatus3),
							criteriaBuilder.not(root.get("startupid").in(bddStatus2)));

					// --- AdditionalInfoHistory with selected = 0 ---
					Subquery<Long> selectedZeroSubquery = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> aiRoot0 = selectedZeroSubquery
							.from(AdditionalInfoHistoryModel.class);
					Root<StartupPartnerModel> partnerRoot0 = selectedZeroSubquery.from(StartupPartnerModel.class);

					Subquery<Long> zeroStatus1 = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> status1_0 = zeroStatus1.from(AdditionalInfoHistoryModel.class);
					zeroStatus1.select(status1_0.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(status1_0.get("status"), 1),
							criteriaBuilder.equal(status1_0.get("active"), true));

					Subquery<Long> zeroStatus0 = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> status0_0 = zeroStatus0.from(AdditionalInfoHistoryModel.class);
					zeroStatus0.select(status0_0.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(status0_0.get("status"), 0),
							criteriaBuilder.equal(status0_0.get("active"), true));

					selectedZeroSubquery.select(aiRoot0.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(partnerRoot0.get("selected"), 0),
							criteriaBuilder.equal(aiRoot0.get("userid"), partnerRoot0.get("partnerorinvestorid")),
							criteriaBuilder.equal(aiRoot0.get("startupid"), partnerRoot0.get("startupid")),
							aiRoot0.get("startupid").in(zeroStatus1),
							criteriaBuilder.not(aiRoot0.get("startupid").in(zeroStatus0)),
							criteriaBuilder.equal(aiRoot0.get("active"), true));

					// --- AdditionalInfoHistory with selected = 1 ---
					Subquery<Long> selectedOneSubquery = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> aiRoot1 = selectedOneSubquery
							.from(AdditionalInfoHistoryModel.class);
					Root<StartupPartnerModel> partnerRoot1 = selectedOneSubquery.from(StartupPartnerModel.class);

					Subquery<Long> oneStatus1 = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> status1_1 = oneStatus1.from(AdditionalInfoHistoryModel.class);
					oneStatus1.select(status1_1.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(status1_1.get("status"), 1),
							criteriaBuilder.equal(status1_1.get("active"), true));

					Subquery<Long> oneStatus0 = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> status0_1 = oneStatus0.from(AdditionalInfoHistoryModel.class);
					oneStatus0.select(status0_1.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(status0_1.get("status"), 0),
							criteriaBuilder.equal(status0_1.get("active"), true));

					selectedOneSubquery.select(aiRoot1.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(partnerRoot1.get("selected"), 1),
							criteriaBuilder.notEqual(aiRoot1.get("userid"), partnerRoot1.get("partnerorinvestorid")),
							criteriaBuilder.equal(aiRoot1.get("startupid"), partnerRoot1.get("startupid")),
							aiRoot1.get("startupid").in(oneStatus1),
							criteriaBuilder.not(aiRoot1.get("startupid").in(oneStatus0)),
							criteriaBuilder.equal(aiRoot1.get("active"), true));

					Predicate additionalInfoOnlyStatus1 = criteriaBuilder.or(
							root.get("startupid").in(selectedZeroSubquery),
							root.get("startupid").in(selectedOneSubquery));

					// --- LDD Part ---
					Subquery<Long> lddStatus3 = query.subquery(Long.class);
					Root<StartupLddModel> ldd3 = lddStatus3.from(StartupLddModel.class);
					lddStatus3.select(ldd3.get("startupid")).where(criteriaBuilder.equal(ldd3.get("status"), 3),
							criteriaBuilder.equal(ldd3.get("active"), true),
							criteriaBuilder.isNotNull(ldd3.get("startupid")));

					Subquery<Long> lddStatus2 = query.subquery(Long.class);
					Root<StartupLddModel> ldd2 = lddStatus2.from(StartupLddModel.class);
					lddStatus2.select(ldd2.get("startupid")).where(criteriaBuilder.equal(ldd2.get("status"), 2),
							criteriaBuilder.equal(ldd2.get("active"), true),
							criteriaBuilder.isNotNull(ldd2.get("startupid")));

					Predicate lddOnlyStatus3 = criteriaBuilder.and(root.get("startupid").in(lddStatus3),
							criteriaBuilder.not(root.get("startupid").in(lddStatus2)));

					// --- FDD Part ---
					Subquery<Long> fddStatus3 = query.subquery(Long.class);
					Root<StartupFddModel> fdd3 = fddStatus3.from(StartupFddModel.class);
					fddStatus3.select(fdd3.get("startupid")).where(criteriaBuilder.equal(fdd3.get("status"), 3),
							criteriaBuilder.equal(fdd3.get("active"), true),
							criteriaBuilder.isNotNull(fdd3.get("startupid")));

					Subquery<Long> fddStatus2 = query.subquery(Long.class);
					Root<StartupFddModel> fdd2 = fddStatus2.from(StartupFddModel.class);
					fddStatus2.select(fdd2.get("startupid")).where(criteriaBuilder.equal(fdd2.get("status"), 2),
							criteriaBuilder.equal(fdd2.get("active"), true),
							criteriaBuilder.isNotNull(fdd2.get("startupid")));

					Predicate fddOnlyStatus3 = criteriaBuilder.and(root.get("startupid").in(fddStatus3),
							criteriaBuilder.not(root.get("startupid").in(fddStatus2)));

					// --- CPAdditionalInfoHistory for LDD ---
					Subquery<Long> cpLddStatus134 = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> cpLdd134 = cpLddStatus134
							.from(CPAdditionalInfoHistoryModel.class);
					cpLddStatus134.select(cpLdd134.get("startupid")).where(cpLdd134.get("status").in(1, 3, 4),
							criteriaBuilder.equal(cpLdd134.get("type"), "LDD"),
							criteriaBuilder.equal(cpLdd134.get("active"), true),
							criteriaBuilder.isNotNull(cpLdd134.get("startupid")));

					Subquery<Long> cpLddStatus0 = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> cpLdd0 = cpLddStatus0.from(CPAdditionalInfoHistoryModel.class);
					cpLddStatus0.select(cpLdd0.get("startupid")).where(criteriaBuilder.equal(cpLdd0.get("status"), 0),
							criteriaBuilder.equal(cpLdd0.get("type"), "LDD"),
							criteriaBuilder.equal(cpLdd0.get("active"), true),
							criteriaBuilder.isNotNull(cpLdd0.get("startupid")));

					Predicate cpLddOnlyStatus = criteriaBuilder.and(root.get("startupid").in(cpLddStatus134),
							criteriaBuilder.not(root.get("startupid").in(cpLddStatus0)));

					// --- CPAdditionalInfoHistory for FDD ---
					Subquery<Long> cpFddStatus134 = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> cpFdd134 = cpFddStatus134
							.from(CPAdditionalInfoHistoryModel.class);
					cpFddStatus134.select(cpFdd134.get("startupid")).where(cpFdd134.get("status").in(1, 3, 4),
							criteriaBuilder.equal(cpFdd134.get("type"), "FDD"),
							criteriaBuilder.equal(cpFdd134.get("active"), true),
							criteriaBuilder.isNotNull(cpFdd134.get("startupid")));

					Subquery<Long> cpFddStatus0 = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> cpFdd0 = cpFddStatus0.from(CPAdditionalInfoHistoryModel.class);
					cpFddStatus0.select(cpFdd0.get("startupid")).where(criteriaBuilder.equal(cpFdd0.get("status"), 0),
							criteriaBuilder.equal(cpFdd0.get("type"), "FDD"),
							criteriaBuilder.equal(cpFdd0.get("active"), true),
							criteriaBuilder.isNotNull(cpFdd0.get("startupid")));

					Predicate cpFddOnlyStatus = criteriaBuilder.and(root.get("startupid").in(cpFddStatus134),
							criteriaBuilder.not(root.get("startupid").in(cpFddStatus0)));

					return criteriaBuilder.or(bddOnlyStatus3, additionalInfoOnlyStatus1, lddOnlyStatus3, fddOnlyStatus3,
							cpLddOnlyStatus, cpFddOnlyStatus);
				};
			}

		}
		if (startupListDTO.isClarificationPendingWithStakeholder()
				&& startupListDTO.isClarificationPendingWithstartup()) {
			if (roleId == 9 || roleId == 8) {
				clarificationSpec = (root, query, criteriaBuilder) -> {
					query.distinct(true);

					List<Predicate> allPredicates = new ArrayList<>();

					// --- BDD ---
					Subquery<Long> bddSubquery = query.subquery(Long.class);
					Root<StartupBddModel> bddRoot = bddSubquery.from(StartupBddModel.class);
					bddSubquery.select(bddRoot.get("startupid")).distinct(true).where(bddRoot.get("status").in(2, 3),
							criteriaBuilder.equal(bddRoot.get("active"), true));
					allPredicates.add(root.get("startupid").in(bddSubquery));

					// --- LDD ---
					Subquery<Long> lddSubquery = query.subquery(Long.class);
					Root<StartupLddModel> lddRoot = lddSubquery.from(StartupLddModel.class);
					lddSubquery.select(lddRoot.get("startupid")).where(
							criteriaBuilder.equal(lddRoot.get("active"), true), lddRoot.get("status").in(2, 3),
							criteriaBuilder.isNotNull(lddRoot.get("startupid")));
					allPredicates.add(root.get("startupid").in(lddSubquery));

					Subquery<Long> lddCpSubquery = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> lddCpRoot = lddCpSubquery
							.from(CPAdditionalInfoHistoryModel.class);
					lddCpSubquery.select(lddCpRoot.get("startupid")).where(
							criteriaBuilder.equal(lddCpRoot.get("active"), true),
							criteriaBuilder.equal(lddCpRoot.get("type"), "LDD"), lddCpRoot.get("status").in(0, 1, 3, 4),
							criteriaBuilder.isNotNull(lddCpRoot.get("startupid")));
					allPredicates.add(root.get("startupid").in(lddCpSubquery));

					// --- FDD ---
					Subquery<Long> fddSubquery = query.subquery(Long.class);
					Root<StartupFddModel> fddRoot = fddSubquery.from(StartupFddModel.class);
					fddSubquery.select(fddRoot.get("startupid")).where(
							criteriaBuilder.equal(fddRoot.get("active"), true), fddRoot.get("status").in(2, 3),
							criteriaBuilder.isNotNull(fddRoot.get("startupid")));
					allPredicates.add(root.get("startupid").in(fddSubquery));

					Subquery<Long> fddCpSubquery = query.subquery(Long.class);
					Root<CPAdditionalInfoHistoryModel> fddCpRoot = fddCpSubquery
							.from(CPAdditionalInfoHistoryModel.class);
					fddCpSubquery.select(fddCpRoot.get("startupid")).where(
							criteriaBuilder.equal(fddCpRoot.get("active"), true),
							criteriaBuilder.equal(fddCpRoot.get("type"), "FDD"), fddCpRoot.get("status").in(0, 1, 3, 4),
							criteriaBuilder.isNotNull(fddCpRoot.get("startupid")));
					allPredicates.add(root.get("startupid").in(fddCpSubquery));

					// --- HUB ---
					// --- Subquery for selected = 0 and userid == partnerid ---
					Subquery<Long> selectedZeroSubquery = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> aiRoot0 = selectedZeroSubquery
							.from(AdditionalInfoHistoryModel.class);
					Root<StartupPartnerModel> partnerRoot0 = selectedZeroSubquery.from(StartupPartnerModel.class);

					selectedZeroSubquery.select(aiRoot0.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(partnerRoot0.get("selected"), 0),
							criteriaBuilder.equal(aiRoot0.get("userid"), partnerRoot0.get("partnerorinvestorid")),
							criteriaBuilder.equal(aiRoot0.get("startupid"), partnerRoot0.get("startupid")),
							aiRoot0.get("status").in(0, 1), criteriaBuilder.equal(aiRoot0.get("active"), true));

					// --- Subquery for selected = 1 and userid != partnerid ---
					Subquery<Long> selectedOneSubquery = query.subquery(Long.class);
					Root<AdditionalInfoHistoryModel> aiRoot1 = selectedOneSubquery
							.from(AdditionalInfoHistoryModel.class);
					Root<StartupPartnerModel> partnerRoot1 = selectedOneSubquery.from(StartupPartnerModel.class);

					selectedOneSubquery.select(aiRoot1.get("startupid")).distinct(true).where(
							criteriaBuilder.equal(partnerRoot1.get("selected"), 1),
							criteriaBuilder.notEqual(aiRoot1.get("userid"), partnerRoot1.get("partnerorinvestorid")),
							criteriaBuilder.equal(aiRoot1.get("startupid"), partnerRoot1.get("startupid")),
							aiRoot1.get("status").in(0, 1), criteriaBuilder.equal(aiRoot1.get("active"), true));

					// --- Add both subqueries to main predicate ---
					Predicate selectedZeroPredicate = root.get("startupid").in(selectedZeroSubquery);
					Predicate selectedOnePredicate = root.get("startupid").in(selectedOneSubquery);

					allPredicates.add(criteriaBuilder.or(selectedZeroPredicate, selectedOnePredicate));

					return criteriaBuilder.or(allPredicates.toArray(new Predicate[0]));
				};
			}
		}
		return clarificationSpec;
	}

	private StartupDTO constructSCSTStartupDTOfromStartupPartnerModel(StartupPartnerModel startupPartnerModel) {

		StartupDTO startupDTO = new StartupDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		startupDTO = StartupDTO.builder().id(startupPartnerModel.getId()).startupId(startupPartnerModel.getStartupid())
				.startupName(startupPartnerModel.getStartupname()).selected(startupPartnerModel.getSelected())
				.active(true).district(startupPartnerModel.getDistrict())
				.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
				.entityType(startupPartnerModel.getEntitytype()).partnerName(startupPartnerModel.getPartnername())
				.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
				.date(formatter.format(startupPartnerModel.getCreatedtimestamp())).build();

		if (startupPartnerModel.isImported()) {
			startupDTO.setOnboardType(1);
		} else {
			startupDTO.setOnboardType(2);
		}

		if (startupPartnerModel.getSelected() == 0) {
			startupDTO.setStatus("Validation Pending");
		} else if (startupPartnerModel.getSelected() == 1) {
			startupDTO.setStatus("Validation Approved");
		} else if (startupPartnerModel.getSelected() == 2) {
			startupDTO.setStatus("Validation Rejected");
		} else if (startupPartnerModel.getSelected() == 3) {
			startupDTO.setStatus("Recommended to BDD");
		} else if (startupPartnerModel.getSelected() == 4) {
			startupDTO.setStatus("Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 5) {
			startupDTO.setStatus("BDD First Connect Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 6) {
			startupDTO.setStatus("BDD First Connect Report under Review");
		} else if (startupPartnerModel.getSelected() == 7) {
			startupDTO.setStatus("Approved for BDD Deep Dive");
		} else if (startupPartnerModel.getSelected() == 8) {
			startupDTO.setStatus("BDD Deep Dive Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 9) {
			startupDTO.setStatus("BDD First Connect Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 10) {
			startupDTO.setStatus("BDD Deep Dive Report under Review");
		} else if (startupPartnerModel.getSelected() == 11) {
			startupDTO.setStatus("Approved for IC");
		} else if (startupPartnerModel.getSelected() == 12) {
			startupDTO.setStatus("BDD Deepdive Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 13) {
			startupDTO.setStatus("Approved for PSC");
		} else if (startupPartnerModel.getSelected() == 14) {
			startupDTO.setStatus("IC Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 15) {
			startupDTO.setStatus("PSC Rejected");
		} else if (startupPartnerModel.getSelected() == 16) {
			startupDTO.setStatus("Approved for LDD");
		} else if (startupPartnerModel.getSelected() == 17) {
			startupDTO.setStatus("DD Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 18) {
			startupDTO.setStatus("DD Report under Review");
		} else if (startupPartnerModel.getSelected() == 19) {
			startupDTO.setStatus("DD Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 20) {
			startupDTO.setStatus("Approved for CP");
		} else if (startupPartnerModel.getSelected() == 21) {
			startupDTO.setStatus("CP Report under Review");
		} else if (startupPartnerModel.getSelected() == 22) {
			startupDTO.setStatus("Approved for Fund Sanction");
		} else if (startupPartnerModel.getSelected() == 23) {
			startupDTO.setStatus("CP Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 24) {
			startupDTO.setStatus("Approved for Fund Disbursement");
		} else if (startupPartnerModel.getSelected() == 25) {
			startupDTO.setStatus("FS Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 26) {
			startupDTO.setStatus("Approved for CS Stage");
		} else if (startupPartnerModel.getSelected() == 27) {
			startupDTO.setStatus("CS Report Uploaded");
		} else if (startupPartnerModel.getSelected() == 28) {
			startupDTO.setStatus("BDD Approval Pending");
		} else if (startupPartnerModel.getSelected() == 30) {
			startupDTO.setStatus("PSC Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 28) {
			startupDTO.setStatus("BDD Approval Pending");
		} else if (startupPartnerModel.getSelected() == 29) {
			startupDTO.setStatus("IC Rejected");
		} else if (startupPartnerModel.getSelected() == 30) {
			startupDTO.setStatus("PSC Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 31) {
			startupDTO.setStatus("CP Details Submitted By Startup");
		} else if (startupPartnerModel.getSelected() == 32) {
			startupDTO.setStatus("CS Details Submitted By Startup");
		} else {
			startupDTO.setStatus("In Progress");
		}

		UserModel userModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
		if (userModel != null) {
			startupDTO.setPhone(userModel.getPhone());
			startupDTO.setEmail(userModel.getEmail());

		}
		return startupDTO;
	}

	public void scstAdminCriteriaReportExport(StartupListDTO startupListDTO) {

		List<Object[]> dataList = new ArrayList<>();
		LocalDateTime fromDateTime = null;
		LocalDateTime toDateTime = null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

		if (startupListDTO.getStartYear() > 0) {
			Year endYear = Year.of(startupListDTO.getStartYear());

			String fromDate = startupListDTO.getStartYear() + "-04-01 00:00:50.000";
			String toDate = endYear.plusYears(1) + "-03-31 23:59:59.000";

			fromDateTime = LocalDateTime.parse(fromDate, formatter);
			toDateTime = LocalDateTime.parse(toDate, formatter);
		}

		if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()) {
			if (!startupListDTO.getHub().equalsIgnoreCase("ALL")) {
				if (startupListDTO.getStartYear() > 0) {
					dataList = userRepository.getDataUsingHubAndYear(true, ZonedDateTime.now(), startupListDTO.getHub(),
							fromDateTime, toDateTime);
				} else {
					dataList = userRepository.getDataUsingHub(true, ZonedDateTime.now(), startupListDTO.getHub());
				}
			} else {
				if (startupListDTO.getStartYear() > 0) {
					dataList = userRepository.getDataUsingHubAllAndYear(true, ZonedDateTime.now(), fromDateTime,
							toDateTime);
				} else {
					dataList = userRepository.getDataUsingHubAll(true, ZonedDateTime.now());
				}
			}
		}

		if (dataList != null && dataList.size() > 0) {
			UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
			exportStartupsImpl.exportStartupsListForCriteriaReport(startupListDTO.getHub(), dataList, userModel);
		}
	}

	public void scstAdminChecklistForSelectionReportExport(StartupListDTO startupListDTO) {

		List<Object[]> dataList = new ArrayList<>();
		LocalDateTime fromDateTime = null;
		LocalDateTime toDateTime = null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

		if (startupListDTO.getStartYear() > 0) {
			Year endYear = Year.of(startupListDTO.getStartYear());

			String fromDate = startupListDTO.getStartYear() + "-04-01 00:00:50.000";
			String toDate = endYear.plusYears(1) + "-03-31 23:59:59.000";

			fromDateTime = LocalDateTime.parse(fromDate, formatter);
			toDateTime = LocalDateTime.parse(toDate, formatter);
		}

		if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()
				&& !startupListDTO.getHub().equalsIgnoreCase("ALL")) {

			if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
					&& !startupListDTO.getDistrict().equalsIgnoreCase("ALL")) {
				if (startupListDTO.getStartYear() > 0) {
					dataList = userRepository.getRecommendationListUsingHubAndDistrictAndYear(true,
							startupListDTO.getHub(), startupListDTO.getDistrict(), fromDateTime, toDateTime);
				} else {
					dataList = userRepository.getRecommendationListUsingHubAndDistrict(true, startupListDTO.getHub(),
							startupListDTO.getDistrict());
				}
			} else {
				if (startupListDTO.getStartYear() > 0) {
					dataList = userRepository.getRecommendationListUsingHubAndYear(true, startupListDTO.getHub(),
							fromDateTime, toDateTime);
				} else {
					dataList = userRepository.getRecommendationListUsingHub(true, startupListDTO.getHub());
				}
			}
		} else {
			if (startupListDTO.getStartYear() > 0) {
				dataList = userRepository.getRecommendationListUsingYear(true, fromDateTime, toDateTime);
			} else {
				dataList = userRepository.getRecommendationListUsingActive(true);
			}
		}

		if (dataList != null && dataList.size() > 0) {
			UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

			exportStartupsImpl.exportStartupsListForChecklistForSelection(startupListDTO.getHub(), dataList, userModel);
		}
	}

	public ResponseEntity<ResponseDTO> updatePasswordByAdmin(UserDTO userDTO) {

		AesUtil Util = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (userDTO.getEmail() != null && !userDTO.getEmail().isEmpty()) {
			String decryptEmail = Util.decrypt(userDTO.getEmail());
			UserModel passwordUpdateUser = userRepository.findByEmailIgnoreCaseAndActive(decryptEmail, true);
			if (passwordUpdateUser != null) {

				String decrypt = Util.decrypt(userDTO.getNewPassword());
				String encodedPassword = passwordEncoder.encode(decrypt);
				passwordUpdateUser.setPassword(encodedPassword);
				passwordUpdateUser.setEnabled(true);
				passwordUpdateUser.setFailedloginattempt(0);
				passwordUpdateUser.setModifiedby(userModel.getUsername());
				passwordUpdateUser.setModifiedtimestamp(ZonedDateTime.now());
				userRepository.save(passwordUpdateUser);

				emailUtil.updatePasswordAdminEmail("", userModel, passwordUpdateUser.getEmail());
				emailUtil.updatePasswordStartupEmail("", userModel.getName(), passwordUpdateUser, decrypt);
			} else {
				throw new TanfundException(ErrorEnum.INVALID_EMAIL);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupApplicationStatusDTO> startupApplicationProgress(
			StartupApplicationStatusDTO applicationStatusDTO) {

		if (applicationStatusDTO.getStartupId() > 0) {

			long startupId = applicationStatusDTO.getStartupId();

			// Screening
			applicationStatusDTO
					.setScreening(startupStatusHistoryRepository.getDaysofStartupApplication(true, 0, 1, startupId));

			// Evaluation
			applicationStatusDTO
					.setEvaluation(startupStatusHistoryRepository.getDaysofStartupApplication(true, 1, 28, startupId));

			// BDD
			applicationStatusDTO
					.setBdd(startupStatusHistoryRepository.getDaysofStartupApplication(true, 28, 10, startupId));

			// IC
			applicationStatusDTO
					.setIc(startupStatusHistoryRepository.getDaysofStartupApplication(true, 10, 13, startupId));

			// PSC
			applicationStatusDTO
					.setPsc(startupStatusHistoryRepository.getDaysofStartupApplication(true, 13, 16, startupId));

			// LDD
			applicationStatusDTO.setLdd(startupStatusHistoryRepository.getDaysofLddAndFddStartupApplication(true, 17,
					startupId, "LDD-REPORT"));

			// FDD
			applicationStatusDTO.setFdd(startupStatusHistoryRepository.getDaysofLddAndFddStartupApplication(true, 17,
					startupId, "FDD-REPORT"));

			// CP
			applicationStatusDTO
					.setCp(startupStatusHistoryRepository.getDaysofStartupApplication(true, 18, 20, startupId));

			// FS
			applicationStatusDTO
					.setFs(startupStatusHistoryRepository.getDaysofStartupApplication(true, 20, 22, startupId));

			// FD
			applicationStatusDTO
					.setFd(startupStatusHistoryRepository.getDaysofStartupApplication(true, 22, 24, startupId));

		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		applicationStatusDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupApplicationStatusDTO>(applicationStatusDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupApplicationStatusDTO> startupApplicationProgressV2(
			StartupApplicationStatusDTO applicationStatusDTO) {

		if (applicationStatusDTO.getStartupId() > 0) {

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByActiveAndStartupidAndFundContains(true, applicationStatusDTO.getStartupId(), "scst");

			List<StartupStatusHistoryModel> startupStatusHistoryModelList = startupStatusHistoryRepository
					.findByStartupIdAndActiveOrderByCreatedtimeAsc(applicationStatusDTO.getStartupId(), true);
			StartupChronologyListDTO validationPhase = new StartupChronologyListDTO();
			StartupChronologyListDTO evaluationPhase = new StartupChronologyListDTO();
			StartupChronologyListDTO bddfirstconnect = new StartupChronologyListDTO();
			StartupChronologyListDTO bdddeepdive = new StartupChronologyListDTO();
			StartupChronologyListDTO ic = new StartupChronologyListDTO();
			StartupChronologyListDTO psc = new StartupChronologyListDTO();
			StartupChronologyListDTO lddfdd = new StartupChronologyListDTO();
			StartupChronologyListDTO cp = new StartupChronologyListDTO();
			StartupChronologyListDTO fs = new StartupChronologyListDTO();
			StartupChronologyListDTO fd = new StartupChronologyListDTO();
			StartupChronologyListDTO cs = new StartupChronologyListDTO();

			validationPhase.setPhase("Screening");
			evaluationPhase.setPhase("Evaluation");
			bddfirstconnect.setPhase("BDD First Connect");
			bdddeepdive.setPhase("BDD Deep Dive");
			ic.setPhase("IC");
			psc.setPhase("PSC");
			lddfdd.setPhase("LDD & FDD");
			fs.setPhase("FS");
			fd.setPhase("FD");
			cs.setPhase("CS");

			if (startupPartnerModel != null) {
				if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
					for (StartupStatusHistoryModel startupStatusHistoryModel : startupStatusHistoryModelList) {
						if (startupStatusHistoryModel.getToStatus() == 0) {
							if (validationPhase.getStartDate() == null) {
								validationPhase
										.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 1) {
							if (validationPhase.getStartDate() != null) {
								if (validationPhase.getEndDate() == null) {
									validationPhase
											.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
								}
							}
							if (evaluationPhase.getStartDate() == null) {
								evaluationPhase
										.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 2) {
							if (validationPhase.getStartDate() != null) {
								if (validationPhase.getEndDate() == null) {
									validationPhase
											.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
								}
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 3) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() == null) {
								bddfirstconnect
										.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 4) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}

						if (startupStatusHistoryModel.getToStatus() == 7) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}

							if (bdddeepdive.getStartDate() == null) {
								bdddeepdive.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}

						if (startupStatusHistoryModel.getToStatus() == 9) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}

						if (startupStatusHistoryModel.getToStatus() == 11) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() == null) {
								ic.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 12) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 13) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() == null) {
								psc.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 30
								|| startupStatusHistoryModel.getToStatus() == 15) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 14
								|| startupStatusHistoryModel.getToStatus() == 29) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 16) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() == null) {
								lddfdd.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 19) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 20) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cp.getStartDate() == null) {
								cp.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 22) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {
								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cp.getStartDate() != null && cp.getEndDate() == null) {
								cp.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fs.getStartDate() == null) {
								fs.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 23) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cp.getStartDate() != null && cp.getEndDate() == null) {
								cp.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}

						if (startupStatusHistoryModel.getToStatus() == 24) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cp.getStartDate() != null && cp.getEndDate() == null) {
								cp.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fs.getStartDate() != null && fs.getEndDate() == null) {
								fs.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fd.getStartDate() == null) {
								fd.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}

						if (startupStatusHistoryModel.getToStatus() == 26) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cp.getStartDate() != null && cp.getEndDate() == null) {
								cp.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fs.getStartDate() != null && fs.getEndDate() == null) {
								fs.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fd.getStartDate() != null && fd.getEndDate() == null) {
								fd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cs.getStartDate() == null) {
								cs.setStartDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}
						if (startupStatusHistoryModel.getToStatus() == 27) {
							if (validationPhase.getStartDate() != null && validationPhase.getEndDate() == null) {
								validationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() == null) {

								evaluationPhase
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() == null) {

								bddfirstconnect
										.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() == null) {

								bdddeepdive.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (ic.getStartDate() != null && ic.getEndDate() == null) {

								ic.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (psc.getStartDate() != null && psc.getEndDate() == null) {

								psc.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (lddfdd.getStartDate() != null && lddfdd.getEndDate() == null) {

								lddfdd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cp.getStartDate() != null && cp.getEndDate() == null) {
								cp.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fs.getStartDate() != null && fs.getEndDate() == null) {
								fs.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (fd.getStartDate() != null && fd.getEndDate() == null) {
								fd.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
							if (cs.getStartDate() != null && cs.getEndDate() == null) {
								cs.setEndDate(formatter.format(startupStatusHistoryModel.getCreatedtime()));
							}
						}

					}
				}
				if (validationPhase.getStartDate() != null && validationPhase.getEndDate() != null) {
					LocalDate start = LocalDate.parse(validationPhase.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(validationPhase.getEndDate(), formatter);
					applicationStatusDTO.setScreening((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setScreening(0); // Default to 0 if no valid range
				}
				if (evaluationPhase.getStartDate() != null && evaluationPhase.getEndDate() != null) {
					LocalDate start = LocalDate.parse(evaluationPhase.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(evaluationPhase.getEndDate(), formatter);
					applicationStatusDTO.setEvaluation((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setEvaluation(0); // Default to 0 if no valid range
				}
				if (bddfirstconnect.getStartDate() != null && bddfirstconnect.getEndDate() != null) {
					LocalDate start = LocalDate.parse(bddfirstconnect.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(bddfirstconnect.getEndDate(), formatter);
					bddfirstconnect.setDays((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					bddfirstconnect.setDays(0); // Default to 0 if no valid range
				}
				if (bdddeepdive.getStartDate() != null && bdddeepdive.getEndDate() != null) {
					LocalDate start = LocalDate.parse(bdddeepdive.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(bdddeepdive.getEndDate(), formatter);
					bdddeepdive.setDays((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					bdddeepdive.setDays(0); // Default to 0 if no valid range
				}
				applicationStatusDTO.setBdd((int) (bddfirstconnect.getDays() + bdddeepdive.getDays()));
				if (ic.getStartDate() != null && ic.getEndDate() != null) {
					LocalDate start = LocalDate.parse(ic.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(ic.getEndDate(), formatter);
					applicationStatusDTO.setIc((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setIc(0); // Default to 0 if no valid range
				}
				if (psc.getStartDate() != null && psc.getEndDate() != null) {
					LocalDate start = LocalDate.parse(psc.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(psc.getEndDate(), formatter);
					applicationStatusDTO.setPsc((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setPsc(0); // Default to 0 if no valid range
				}
				if (lddfdd.getStartDate() != null && lddfdd.getEndDate() != null) {
					LocalDate start = LocalDate.parse(lddfdd.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(lddfdd.getEndDate(), formatter);
					applicationStatusDTO.setLdd((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setLdd(0); // Default to 0 if no valid range
				}
				if (cp.getStartDate() != null && cp.getEndDate() != null) {
					LocalDate start = LocalDate.parse(cp.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(cp.getEndDate(), formatter);
					applicationStatusDTO.setCp((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setCp(0); // Default to 0 if no valid range
				}

				if (fs.getStartDate() != null && fs.getEndDate() != null) {
					LocalDate start = LocalDate.parse(fs.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(fs.getEndDate(), formatter);
					applicationStatusDTO.setFs((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setFs(0); // Default to 0 if no valid range
				}
				if (fd.getStartDate() != null && fd.getEndDate() != null) {
					LocalDate start = LocalDate.parse(fd.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(fd.getEndDate(), formatter);
					applicationStatusDTO.setFd((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setFd(0); // Default to 0 if no valid range
				}

				if (cs.getStartDate() != null && cs.getEndDate() != null) {
					LocalDate start = LocalDate.parse(cs.getStartDate(), formatter);
					LocalDate end = LocalDate.parse(cs.getEndDate(), formatter);
					applicationStatusDTO.setCs((int) ChronoUnit.DAYS.between(start, end) + 1);
				} else {
					applicationStatusDTO.setCs(0); // Default to 0 if no valid range
				}

			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		applicationStatusDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupApplicationStatusDTO>(applicationStatusDTO, HttpStatus.OK);
	}

	public ResponseEntity<FundingProgramDTO> currentFundProgramVersionGet(long id) {
		FundingProgramDTO fundingProgram = new FundingProgramDTO();
		if (id > 0) {
			int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(id);
			if (maxPriority > 0) {
				FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
						.findByFundingprogramconfigidAndActiveAndPriority(id, true, maxPriority);
				if (fundingProgramVersionConfigModel != null) {
					fundingProgram = FundingProgramDTO.builder().version(fundingProgramVersionConfigModel.getVersion())
							.id(fundingProgramVersionConfigModel.getId()).build();
				}
			}
		}
		return new ResponseEntity<FundingProgramDTO>(fundingProgram, HttpStatus.OK);

	}

	public ResponseEntity<StartupApplicationStatusDTO> startupClarificationProgress(
			StartupApplicationStatusDTO applicationStatusDTO) {

		if (applicationStatusDTO.getStartupId() > 0) {

			long startupId = applicationStatusDTO.getStartupId();

			// Screening
			applicationStatusDTO
					.setScreening(startupStatusHistoryRepository.getDaysofStartupClarification(true, 0, startupId));

			// Evaluation
			applicationStatusDTO
					.setEvaluation(startupStatusHistoryRepository.getDaysofStartupClarification(true, 1, startupId));

			// BDD
			int firstConnect = startupStatusHistoryRepository.getDaysofStartupClarification(true, 5, startupId);
			int deepDive = startupStatusHistoryRepository.getDaysofStartupClarification(true, 8, startupId);

			applicationStatusDTO.setBdd(firstConnect + deepDive);
//
//			// IC
//			applicationStatusDTO
//					.setIc(startupStatusHistoryRepository.getDaysofStartupClarification(true, 11, startupId));
//
//			// PSC
//			applicationStatusDTO
//					.setPsc(startupStatusHistoryRepository.getDaysofStartupClarification(true, 13, startupId));

			// LDD
			applicationStatusDTO.setLdd(
					startupStatusHistoryRepository.getDaysofStartupClarificationUsingType(true, 17, startupId, "LDD"));

			// FDD
			applicationStatusDTO.setFdd(
					startupStatusHistoryRepository.getDaysofStartupClarificationUsingType(true, 17, startupId, "FDD"));

			int lddcp = startupStatusHistoryRepository.getDaysofStartupClarificationUsingType(true, 20, startupId,
					"LDD");
			int fddcp = startupStatusHistoryRepository.getDaysofStartupClarificationUsingType(true, 20, startupId,
					"FDD");

			// CP
			applicationStatusDTO.setCp(lddcp + fddcp);

//			// FS
//			applicationStatusDTO
//					.setFs(startupStatusHistoryRepository.getDaysofStartupClarification(true, 21, startupId));
//
//			// FD
//			applicationStatusDTO
//					.setFd(startupStatusHistoryRepository.getDaysofStartupClarification(true, 22, startupId));
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		applicationStatusDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupApplicationStatusDTO>(applicationStatusDTO, HttpStatus.OK);
	}

	public ResponseEntity<RecommendationDTO> recommendationGet(String email) {

		RecommendationDTO recommendationDTO = new RecommendationDTO();
		RecommendationEvaluatorDTO recommendationEvaluatorDTO = new RecommendationEvaluatorDTO();
		if (email != null && !email.isEmpty()) {

			recommendationDTO.setFund(null);
			recommendationDTO.setInvestor(null);

			recommendationEvaluatorDTO.setName(null);
			recommendationEvaluatorDTO.setRemarks(null);
		}
		return new ResponseEntity<RecommendationDTO>(recommendationDTO, HttpStatus.OK);

	}

	public ResponseEntity<ApplicationStatusListDTO> applicationStatus(String email) {

		ApplicationStatusListDTO applicationStatusListDTO = new ApplicationStatusListDTO();

		if (email != null && !email.isEmpty()) {
			List<ApplicationStatusDTO> applicationStatusDTOList = new ArrayList<ApplicationStatusDTO>();
			if (applicationStatusDTOList != null && applicationStatusDTOList.size() > 0) {
				for (ApplicationStatusDTO applicationStatusDTOs : applicationStatusDTOList) {
					ApplicationStatusDTO applicationStatusDTO = new ApplicationStatusDTO();
					applicationStatusDTO.setFund(applicationStatusDTOs.getFund());
					applicationStatusDTO.setApplied(null);
					applicationStatusDTO.setStatus(null);
					applicationStatusDTOList.add(applicationStatusDTO);
				}
			}
		}
		return new ResponseEntity<ApplicationStatusListDTO>(applicationStatusListDTO, HttpStatus.OK);
	}
}