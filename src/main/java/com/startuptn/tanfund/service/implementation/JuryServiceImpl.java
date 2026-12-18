package com.startuptn.tanfund.service.implementation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.ScoreDescriptionDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.StartupGetDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.StartupQuestionsDTO;
import com.startuptn.tanfund.dto.StartupQuestionsListDTO;
import com.startuptn.tanfund.dto.StartupRoundsDTO;
import com.startuptn.tanfund.dto.startup.StartupApplicationDTO;
import com.startuptn.tanfund.dto.startup.StartupCustomerTestimonialDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.dto.startup.StartupFundDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundHistoryDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingProgramsDTO;
import com.startuptn.tanfund.dto.startup.StartupProductsDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportOrganisationDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionsDTO;
import com.startuptn.tanfund.entitymodel.AdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsModel;
import com.startuptn.tanfund.entitymodel.ScoreDescriptionModel;
import com.startuptn.tanfund.entitymodel.StartupAdvisoriesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupFundingProgramsModel;
import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupProductsModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupTractionsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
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
import com.startuptn.tanfund.repository.AdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.PanelRoundJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.ScoreDescriptionRepository;
import com.startuptn.tanfund.repository.StartupAdvisoriesRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupCustomerTestimonialRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupFundDetailsRepository;
import com.startuptn.tanfund.repository.StartupFundHistoryRepository;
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
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.tanseed.StartupAdvisoriesTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupApplicationTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFoundersTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundDetailsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundHistoryTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundingProgramsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupOrganizationalSupportTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupProductsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupTractionsTanseedRepository;
import com.startuptn.tanfund.service.JuryService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.ActivityUtil;
import com.startuptn.tanfund.util.EmailUtilV2;
import com.startuptn.tanfund.util.StartupPartnerUtil;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@Service
public class JuryServiceImpl implements JuryService {

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private StartupFundDetailsRepository startupFundDetailsRepository;

	@Autowired
	private PanelRoundJuryRepository panelRoundJuryRepository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private PanelRoundQuestionsRepository panelRoundQuestionsRepository;

	@Autowired
	private PanelRoundQuestionsJuryRepository panelRoundQuestionsJuryRepository;

	@Autowired
	private StartupPanelRoundQuestionsRepository startupPanelRoundQuestionsRepository;

	@Autowired
	private StartupPanelRoundQuestionsJuryRepository startupPanelRoundQuestionsJuryRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupJuryRepository startupJuryRepository;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private StartupPartnerUtil startupPartnerUtil;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private StartupProductsRepository startupProductsRepository;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupAdvisoriesRepository startupAdvisoriesRepository;

	@Autowired
	private StartupTractionsRepository startupTractionsRepository;

	@Autowired
	private StartupFundHistoryRepository startupFundHistoryRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupFundingProgramsRepository startupFundingProgramsRepository;

	@Autowired
	private StartupSupportOrganisationRepository startupSupportOrganisationRepository;

	@Autowired
	private AdditionalInforHistoryRepository additionalInforHistoryRepository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private ScoreDescriptionRepository scoreDescriptionRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

//	@Autowired
//	private StartupFundRecievedRepository startupFundRecievedRepository;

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

	@Autowired
	private ActivityUtil activityUtil;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ResponseEntity<StartupListDTO> startupList(StartupListDTO startupListDTO) {

		Pageable paging = null;
		List<Long> partnerIdList = null;
		Page<StartupPartnerModel> startupPartnerModelPageList = null;
		List<StartupDTO> startupDTOList = new ArrayList<StartupDTO>();

		paging = PageRequest.of(0, Integer.MAX_VALUE);

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<Long> panelRoundJuryIdList = panelRoundJuryRepository.getByActiveAndjuryid(true, userModel.getId());

		if (panelRoundJuryIdList != null && panelRoundJuryIdList.size() > 0) {
			partnerIdList = panelRoundsRepository.getByActiveAndId(true, panelRoundJuryIdList);
		}
		if (partnerIdList != null && partnerIdList.size() > 0) {

			if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
					&& !startupListDTO.getDistrict().equalsIgnoreCase("All")) {

				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					startupPartnerModelPageList = startupPartnerRepository
							.findByActiveAndPartnerorinvestoridInAndDistrictAndStartupnameContainsIgnoreCaseAndFundContains(
									true, partnerIdList, startupListDTO.getDistrict(), startupListDTO.getSearchString(),
									startupListDTO.getFund(), paging);
				} else {
					startupPartnerModelPageList = startupPartnerRepository
							.findByActiveAndPartnerorinvestoridInAndDistrictAndFundContains(true, partnerIdList,
									startupListDTO.getDistrict(), startupListDTO.getFund(), paging);
				}

			} else {
				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					startupPartnerModelPageList = startupPartnerRepository
							.findByActiveAndPartnerorinvestoridInAndStartupnameContainsIgnoreCaseAndFundContains(true,
									partnerIdList, startupListDTO.getSearchString(), startupListDTO.getFund(), paging);
				} else {
					startupPartnerModelPageList = startupPartnerRepository
							.findByActiveAndPartnerorinvestoridInAndFundContains(true, partnerIdList,
									startupListDTO.getFund(), paging);
				}
			}
		}

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("partnername").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("partnername").ascending());
		}

		List<Long> startupid = new ArrayList<Long>();
		if (startupPartnerModelPageList != null && startupPartnerModelPageList.getContent() != null) {

			if (startupPartnerModelPageList.getContent().size() > 0) {
				for (StartupPartnerModel startupPartnerModel : startupPartnerModelPageList.getContent()) {
					startupid.add(startupPartnerModel.getStartupid());
				}
			}
		}

		Page<StartupJuryModel> startupJuryModelPageList = startupJuryRepository
				.findByStartupidInAndJuryidAndActive(startupid, userModel.getId(), true, paging);

		if (startupJuryModelPageList != null) {
			for (StartupJuryModel startupJuryModel : startupJuryModelPageList.getContent()) {

				StartupDTO startupDTO = StartupDTO.builder().startupName(startupJuryModel.getStartupname())
						.partnerName(startupJuryModel.getPartnername()).id(startupJuryModel.getId())
						.partnerOrInvestorId(startupJuryModel.getPartnerid()).startupId(startupJuryModel.getStartupid())
						.selected(0).build();

				String logoName = startupApplicationRepository.getLogoName(startupJuryModel.getStartupid(), true);
				if (logoName != null && !logoName.isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, logoName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDTO.setLogo(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + logoName);
					}
				}

				Long panelRoundJuryId = panelRoundJuryRepository.getByActiveAndjuryidLimit1(true, userModel.getId());
				if (panelRoundJuryId != null && panelRoundJuryId > 0) {
					StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
							.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryId,
									startupJuryModel.getStartupid(), true);
					if (startupPanelRoundJuryModel != null) {
						startupDTO.setScore(startupPanelRoundJuryModel.getQuestionsavgscore());
						startupDTO.setStatus("" + startupPanelRoundJuryModel.getStatus());
						startupDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
					}
				}

				startupDTOList.add(startupDTO);
			}
			startupListDTO.setCount(startupJuryModelPageList.getTotalElements());
			startupListDTO.setTotalPages(startupJuryModelPageList.getTotalPages());
		}

		startupListDTO.setStartups(startupDTOList);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupListDTO.setResponse(response);
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> tanseedStartupList(StartupListDTO startupListDTO) {

		Specification<StartupPanelRoundJuryModel> combinedSpec = null;
		Specification<StartupPanelRoundJuryModel> searchStringSpec = null;
		Specification<StartupPanelRoundJuryModel> fundSpec = null;

		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPanelRoundJuryModel> startupPanelRoundJuryModelList = null;
		Page<StartupPanelRoundJuryModel> startupPanelRoundJuryModelPage = null;
		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("id").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("id").ascending());
		}
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

//		Specification<StartupPanelRoundJuryModel> distinctStartupIdSpec = (root, query, cb) -> {
//			Subquery<Long> subquery = query.subquery(Long.class);
//			Root<StartupPanelRoundJuryModel> subRoot = subquery.from(StartupPanelRoundJuryModel.class);
//			subquery.select(cb.max(subRoot.get("id"))).groupBy(subRoot.get("startupid"));
//			return root.get("id").in(subquery);
//		};

		fundSpec = (root, query, cb) -> {
			// Step 1: Get partnerorinvestorid from StartupPartnerModel
			Subquery<Long> partnerIdSubquery = query.subquery(Long.class);
			Root<StartupPartnerModel> partnerRoot = partnerIdSubquery.from(StartupPartnerModel.class);
			partnerIdSubquery.select(partnerRoot.get("partnerorinvestorid"))
					.where(cb.and(cb.like(partnerRoot.get("fund"), "%tanseed%"), cb.isTrue(partnerRoot.get("active"))));

			// Step 2: Get PanelRoundsModel.id where partnerid ∈ Step 1
			Subquery<Long> panelRoundsIdSubquery = query.subquery(Long.class);
			Root<PanelRoundsModel> panelRoundsRoot = panelRoundsIdSubquery.from(PanelRoundsModel.class);
			panelRoundsIdSubquery.select(panelRoundsRoot.get("id")).where(cb.and(
					panelRoundsRoot.get("partnerid").in(partnerIdSubquery), cb.isTrue(panelRoundsRoot.get("active"))));

			// Step 3: Get PanelRoundJuryModel.id where panelroundsid ∈ Step 2 and juryid =
			// userId
			Subquery<Long> panelRoundJuryIdSubquery = query.subquery(Long.class);
			Root<PanelRoundJuryModel> juryRoot = panelRoundJuryIdSubquery.from(PanelRoundJuryModel.class);
			panelRoundJuryIdSubquery.select(juryRoot.get("id"))
					.where(cb.and(juryRoot.get("panelroundsid").in(panelRoundsIdSubquery),
							cb.equal(juryRoot.get("juryid"), userModel.getId()), cb.isTrue(juryRoot.get("active"))));

			// Step 4: Subquery to get latest id per startupid filtered by panelroundjuryid
			// from Step 3 and active = true
			Subquery<Long> distinctIdSubquery = query.subquery(Long.class);
			Root<StartupPanelRoundJuryModel> subRoot = distinctIdSubquery.from(StartupPanelRoundJuryModel.class);

			Predicate panelRoundJuryPredicate = subRoot.get("panelroundjuryid").in(panelRoundJuryIdSubquery);
			Predicate activePredicate = cb.isTrue(subRoot.get("active"));

			distinctIdSubquery.select(cb.max(subRoot.get("id"))).where(cb.and(panelRoundJuryPredicate, activePredicate))
					.groupBy(subRoot.get("startupid"));

			// Final predicate: only those StartupPanelRoundJuryModel rows whose id is in
			// the above distinct subquery
			return root.get("id").in(distinctIdSubquery);
		};

		// Active Status Specification
		Specification<StartupPanelRoundJuryModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			String search = startupListDTO.getSearchString().toLowerCase();

			searchStringSpec = (root, query, criteriaBuilder) -> {
				// Subquery to get user IDs where name like search string
				Subquery<Long> userIdSubquery = query.subquery(Long.class);
				Root<UserModel> userRoot = userIdSubquery.from(UserModel.class);
				userIdSubquery.select(userRoot.get("id"))
						.where(criteriaBuilder.like(criteriaBuilder.lower(userRoot.get("name")), "%" + search + "%"));

				// Filter startups whose userid is in that subquery
				return root.get("startupid").in(userIdSubquery);
			};
		}

		// Combine all specifications
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(searchStringSpec);
		startupPanelRoundJuryModelPage = startupPanelRoundJuryRepository.findAll(combinedSpec, paging);
		if (startupPanelRoundJuryModelPage != null && startupPanelRoundJuryModelPage.hasContent()) {

			startupPanelRoundJuryModelList = startupPanelRoundJuryModelPage.getContent();
			startupDTOList = startupPanelRoundJuryModelList.stream().map(this::constructTanseedStartupPanelRoundJury)
					.collect(Collectors.toList());

			startupListDTO.setCount(startupPanelRoundJuryModelPage.getTotalElements());
			startupListDTO.setTotalPages(startupPanelRoundJuryModelPage.getTotalPages());
			startupListDTO.setStartups(startupDTOList);

		}
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public StartupDTO constructTanseedStartupPanelRoundJury(StartupPanelRoundJuryModel model) {
		StartupDTO startupDTO = new StartupDTO();
		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByActiveAndStartupidAndFundContains(true,
				model.getStartupid(), "tanseed");
		PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
				.findByIdAndActive(model.getPanelroundjuryid(), true);
		StartupJuryModel startupJuryModel = new StartupJuryModel();
		if (startupPartnerModel != null && panelRoundJuryModel != null) {
			startupJuryModel = startupJuryRepository.findByStartupidAndPartneridAndJuryidAndActive(model.getStartupid(),
					startupPartnerModel.getPartnerorinvestorid(), panelRoundJuryModel.getJuryid(), true);
		}
		if (startupJuryModel != null) {
			startupDTO = StartupDTO.builder().startupName(startupJuryModel.getStartupname())
					.partnerName(startupJuryModel.getPartnername()).id(startupJuryModel.getId())
					.partnerOrInvestorId(startupJuryModel.getPartnerid()).startupId(startupJuryModel.getStartupid())
					.build();

			String logoName = startupApplicationRepository.getLogoName(startupJuryModel.getStartupid(), true);
			if (logoName != null && !logoName.isEmpty()) {
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, logoName);
				if (!preSignedFileUrl.isEmpty()) {
					startupDTO.setLogo(preSignedFileUrl);
				} else {
					logger.warn("Get Image File URL Failed " + logoName);
				}
			}
		}
		return startupDTO;
	}

	public ResponseEntity<StartupListDTO> scstStartupList(StartupListDTO startupListDTO) {

		Pageable paging = null;
		List<Long> partnerIdList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		List<StartupDTO> startupDTOList = new ArrayList<StartupDTO>();

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<Long> panelRoundIdList = panelRoundJuryRepository.getByActiveAndjuryid(true, userModel.getId());
		if (panelRoundIdList != null && panelRoundIdList.size() > 0) {
			partnerIdList = panelRoundsRepository.getByActiveAndId(true, panelRoundIdList);
		}
		List<Long> startupIdList = null;
		if (partnerIdList != null && partnerIdList.size() > 0) {
			List<StartupPartnerModel> startupPartnerModelList = new ArrayList<>();

			if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()) {
				if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()) {
					if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {

						startupPartnerModelList = startupPartnerRepository
								.findByPartnerorinvestoridInAndDistrictAndStartupnameContainsIgnoreCaseAndFundContainsAndActiveAndPartnername(
										partnerIdList, startupListDTO.getDistrict(), startupListDTO.getSearchString(),
										startupListDTO.getFund(), true, startupListDTO.getHub());
					} else {
						startupPartnerModelList = startupPartnerRepository
								.findByPartnerorinvestoridInAndDistrictAndFundContainsAndActiveAndPartnername(
										partnerIdList, startupListDTO.getDistrict(), startupListDTO.getFund(), true,
										startupListDTO.getHub());
					}
				} else {
					if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
						startupPartnerModelList = startupPartnerRepository
								.findByPartnerorinvestoridInAndStartupnameContainsIgnoreCaseAndFundContainsAndActiveAndPartnername(
										partnerIdList, startupListDTO.getSearchString(), startupListDTO.getFund(), true,
										startupListDTO.getHub());
					} else {
						startupPartnerModelList = startupPartnerRepository
								.findByPartnerorinvestoridInAndFundContainsAndActiveAndPartnername(partnerIdList,
										startupListDTO.getFund(), true, startupListDTO.getHub());
					}
				}
			} else {
				if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
					startupPartnerModelList = startupPartnerRepository
							.findByPartnerorinvestoridInAndStartupnameContainsIgnoreCaseAndFundContainsAndActive(
									partnerIdList, startupListDTO.getSearchString(), startupListDTO.getFund(), true);
				} else {
					startupPartnerModelList = startupPartnerRepository
							.findByPartnerorinvestoridInAndFundContainsAndActive(partnerIdList,
									startupListDTO.getFund(), true);
				}
			}

			if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
				startupIdList = startupPartnerModelList.stream().map(model -> model.getStartupid())
						.collect(Collectors.toList());

				if (startupIdList != null && startupIdList.size() > 0) {

					List<StartupJuryModel> startupJuryModelList = startupJuryRepository
							.findByStartupidInAndPartneridInAndJuryidAndActive(startupIdList, partnerIdList,
									userModel.getId(), true);
					if (startupJuryModelList != null && startupJuryModelList.size() > 0) {
						startupIdList = startupJuryModelList.stream().map(model -> model.getStartupid())
								.collect(Collectors.toList());

						if (startupIdList != null && startupIdList.size() > 0) {
							List<StartupPartnerModel> startupPartnerList = startupPartnerRepository
									.findByPartnerorinvestoridInAndStartupidInAndActiveAndRound(partnerIdList,
											startupIdList, true, 2);

							if (startupPartnerList != null && startupPartnerList.size() > 0) {
								startupIdList = new ArrayList<Long>();
								for (StartupPartnerModel startupPartnerModel : startupPartnerList) {
									Long nextPanelRoundId = panelRoundsRepository.getNextPanelRound(true,
											startupPartnerModel.getPartnerorinvestorid(), 1);
									if (nextPanelRoundId != null) {
										PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
												.findByJuryidAndPanelroundsidAndActive(userModel.getId(),
														nextPanelRoundId, true);
										if (panelRoundJuryModel != null) {
											int status = 0;
											if (startupListDTO.getStatus() == 3) {
												status = 1;
											} else if (startupListDTO.getStatus() == 4) {
												status = 2;
											}
											StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
													.findByPanelroundjuryidAndStartupidAndActiveAndStatus(
															panelRoundJuryModel.getId(),
															startupPartnerModel.getStartupid(), true, status);
											if (startupPanelRoundJuryModel != null) {
												startupIdList.add(startupPanelRoundJuryModel.getStartupid());
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}

		if (startupIdList != null && startupIdList.size() > 0) {
			startupPartnerModelPage = startupPartnerRepository.findByStartupidIn(startupIdList, paging);
		}
		if (startupPartnerModelPage != null && startupPartnerModelPage.getContent() != null
				&& startupPartnerModelPage.getContent().size() > 0) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			for (StartupPartnerModel startupPartnerModel : startupPartnerModelPage.getContent()) {

				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByUseridAndActive(startupPartnerModel.getStartupid(), true);

				StartupDTO startupDTO = StartupDTO.builder().startupName(startupPartnerModel.getStartupname())
						.partnerName(startupPartnerModel.getPartnername()).id(startupPartnerModel.getId())
						.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
						.district(startupPartnerModel.getDistrict()).entityType(startupApplicationModel.getEntitytype())
						.date(formatter.format(startupApplicationModel.getCreatedtimestamp()))
						.startupId(startupPartnerModel.getStartupid()).selected(0).build();

				String logoName = startupApplicationRepository.getLogoName(startupPartnerModel.getStartupid(), true);
				if (logoName != null && !logoName.isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, logoName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDTO.setLogo(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + logoName);
					}
				}

				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
					startupDTO.setAdditionalInfoRequested(true);
				}

				Long nextPanelRoundId = panelRoundsRepository.getNextPanelRound(true,
						startupPartnerModel.getPartnerorinvestorid(), 1);
				if (nextPanelRoundId != null) {
					PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
							.findByJuryidAndPanelroundsidAndActive(userModel.getId(), nextPanelRoundId, true);
					if (panelRoundJuryModel != null) {
						StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
								.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(),
										startupPartnerModel.getStartupid(), true);
						if (startupPanelRoundJuryModel != null) {
							if (startupPanelRoundJuryModel.getStatus() == 0) {
								startupDTO.setStatus("Pending Evaluation");
							} else if (startupPanelRoundJuryModel.getStatus() == 1) {
								startupDTO.setStatus("Recommeded to BDD");
							} else if (startupPanelRoundJuryModel.getStatus() == 2) {
								startupDTO.setStatus("Recommended to Mentorship");
							} else {
								startupDTO.setStatus("NA");
							}
						} else {
							startupDTO.setStatus("NA");
						}
					}
				}

				startupDTOList.add(startupDTO);
			}
			startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
			startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
		}

		startupListDTO.setStartups(startupDTOList);
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupListDTO.setResponse(response);
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupGetDTO> startupGet(StartupDTO startupDTO) {

//		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupGetDTO startupGetDTO = new StartupGetDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByPartnerorinvestoridAndStartupidAndActive(startupDTO.getPartnerOrInvestorId(),
						startupDTO.getStartupId(), true);
		if (startupPartnerModel != null) {

			int completedRounds = startupPanelRoundRepository.getCompletedRoundCount(true,
					startupPartnerModel.getStartupid());

			UserModel startupUserModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
			startupGetDTO = StartupGetDTO.builder().score(startupPartnerModel.getScore())
					.startupName(startupPartnerModel.getStartupname()).remarks(startupPartnerModel.getRemarks())
					.selected(startupPartnerModel.getSelected()).startupEmail(startupUserModel.getEmail())
					.roundNo(completedRounds + 1).startupPhone(startupUserModel.getPhone())
					.partnerName(startupPartnerModel.getPartnername())
					.date(formatter.format(startupUserModel.getCreatedtimestamp())).build();

			Long panelRoundId = panelRoundsRepository.getNextPanelRound(true,
					startupPartnerModel.getPartnerorinvestorid(), 1);
			if (panelRoundId != null && panelRoundId > 0) {
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByStartupidAndPanelroundsidAndActive(startupPartnerModel.getStartupid(), panelRoundId,
								true);
				if (startupPanelRoundModel != null) {
					if (startupPanelRoundModel.getStatus() == 1 || startupPanelRoundModel.getStatus() == 2) {
						// BDD
						if (startupPartnerModel.getSelected() == 28) {
							startupGetDTO.setStatus(28);
						} else if (startupPartnerModel.getSelected() == 4) {
							startupGetDTO.setStatus(4);
						} else if (startupPartnerModel.getSelected() == 3) {
							startupGetDTO.setStatus(3);
						} else {
							startupGetDTO.setStatus(1);
						}
					}
//					else if (startupPanelRoundModel.getStatus() == 2) {
//						// Mentorship
//						startupGetDTO.setStatus(4);
//					} 
					else {
						// Evaluation not completed
						startupGetDTO.setStatus(1);
					}

				} else {
					panelRoundId = panelRoundsRepository.getFirstPanelRound(true,
							startupPartnerModel.getPartnerorinvestorid());
					if (panelRoundId != null && panelRoundId > 0) {
						startupPanelRoundModel = startupPanelRoundRepository.findByStartupidAndPanelroundsidAndActive(
								startupPartnerModel.getStartupid(), panelRoundId, true);
						if (startupPanelRoundModel != null) {
							startupGetDTO.setStatus(startupPanelRoundModel.getStatus());
						}
					}
				}
			}
		}

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(startupDTO.getStartupId(), true);
		if (startupApplicationModel != null) {

			boolean enableValidation = true;
			List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
					.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
							startupPartnerModel.getStartupid(), true);
			if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
				startupGetDTO.setAdditionalInfoRequested(true);
				enableValidation = false;
			} else {
				additionalInfoHistoryModelList = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(0, startupPartnerModel.getPartnerorinvestorid(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
					enableValidation = false;
				}
			}
			startupGetDTO.setEnableValidation(enableValidation);
			startupGetDTO.setApplicationNo(startupApplicationModel.getApplicationno());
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
					.panNumber(startupApplicationModel.getPannumber()).country(startupApplicationModel.getCountry())
					.uniqueDesc(startupApplicationModel.getUniquedesc())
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
					.companyRegisteredName(startupApplicationModel.getCompanyregisteredname())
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

			if (startupApplicationModel.getMoadocname() != null && !startupApplicationModel.getMoadocname().isEmpty()) {

				String fileName = startupApplicationModel.getMoadocname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setMoaDocName(preSignedFileUrl);
					startupApplicationDTO.setMoaDoc("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getUdayamcertificatename() != null
					&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {

				String fileName = startupApplicationModel.getUdayamcertificatename();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setUdayamCertificateName(preSignedFileUrl);
					startupApplicationDTO.setUdayamCertificate("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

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

			if (startupApplicationModel.getPartnershipdeedname() != null
					&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {

				String fileName = startupApplicationModel.getPartnershipdeedname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupApplicationDTO.setPartnershipDeedName(preSignedFileUrl);
					startupApplicationDTO.setPartnershipDeed("something".getBytes());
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
							.cumulativePercent(startupFoundersModel.getCumulativepercent())
							.gender(startupFoundersModel.getGender())
							.aadharConcern(startupFoundersModel.isAadharconcern())
							.panNumber(startupFoundersModel.getPannumber())
							.panConcern(startupFoundersModel.isPanconcern())
							.differentlyAbled(startupFoundersModel.isDifferentlyabled())
							.aadhaarNumber(startupFoundersModel.getAadhaarnumber())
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

			List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
					.findByPartneridAndActiveOrderById(startupPartnerModel.getPartnerorinvestorid(), true);
			if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
				startupGetDTO.setShowRounds(true);
				for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
					List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
							.findByPanelroundsidAndActive(panelRoundsModel.getId(), true);
					if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
						startupGetDTO.setShowQuestions(true);
						break;
					}
				}
			} else {
				startupGetDTO.setShowRounds(false);
				startupGetDTO.setShowQuestions(false);
			}
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);

	}

	public ResponseEntity<StartupGetDTO> tanseedStartupGet(StartupDTO startupDTO) {

//		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupGetDTO startupGetDTO = new StartupGetDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByPartnerorinvestoridAndStartupidAndActive(startupDTO.getPartnerOrInvestorId(),
						startupDTO.getStartupId(), true);
		if (startupPartnerModel != null) {

			Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true,
					startupPartnerModel.getPartnerorinvestorid());
			if (panelRoundId != null) {
				int completedRounds = startupPanelRoundRepository.getCompletedRoundCountV3(true,
						startupPartnerModel.getStartupid(), panelRoundId);
				UserModel startupUserModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
				startupGetDTO = StartupGetDTO.builder().score(startupPartnerModel.getScore())
						.startupName(startupPartnerModel.getStartupname()).remarks(startupPartnerModel.getRemarks())
						.selected(startupPartnerModel.getSelected()).startupEmail(startupUserModel.getEmail())
						.roundNo(completedRounds + 1).startupPhone(startupUserModel.getPhone())
						.partnerName(startupPartnerModel.getPartnername())
						.date(formatter.format(startupUserModel.getCreatedtimestamp())).build();

				panelRoundId = panelRoundsRepository.getNextPanelRound(true,
						startupPartnerModel.getPartnerorinvestorid(), 1);
				if (panelRoundId != null && panelRoundId > 0) {
					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByStartupidAndPanelroundsidAndActive(startupPartnerModel.getStartupid(), panelRoundId,
									true);
					if (startupPanelRoundModel != null) {
						if (startupPanelRoundModel.getStatus() == 1 || startupPanelRoundModel.getStatus() == 2) {
							// BDD
							if (startupPartnerModel.getSelected() == 28) {
								startupGetDTO.setStatus(28);
							} else if (startupPartnerModel.getSelected() == 4) {
								startupGetDTO.setStatus(4);
							} else {
								startupGetDTO.setStatus(3);
							}
						}
//					else if (startupPanelRoundModel.getStatus() == 2) {
//						// Mentorship
//						startupGetDTO.setStatus(4);
//					} 
						else {
							// Evaluation not completed
							startupGetDTO.setStatus(1);
						}

					} else {
						panelRoundId = panelRoundsRepository.getFirstPanelRound(true,
								startupPartnerModel.getPartnerorinvestorid());
						if (panelRoundId != null && panelRoundId > 0) {
							startupPanelRoundModel = startupPanelRoundRepository
									.findByStartupidAndPanelroundsidAndActive(startupPartnerModel.getStartupid(),
											panelRoundId, true);
							if (startupPanelRoundModel != null) {
								startupGetDTO.setStatus(startupPanelRoundModel.getStatus());
							}
						}
					}
				}
			}
		}

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(startupDTO.getStartupId(), true);
		if (startupApplicationModel != null) {

			boolean enableValidation = true;
			if (startupPartnerModel != null) {
				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
					startupGetDTO.setAdditionalInfoRequested(true);
					enableValidation = false;
				} else {
					additionalInfoHistoryModelList = additionalInforHistoryRepository
							.findByStatusAndUseridAndStartupidAndActive(0, startupPartnerModel.getPartnerorinvestorid(),
									startupPartnerModel.getStartupid(), true);
					if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
						enableValidation = false;
					}
				}
			}
			startupGetDTO.setEnableValidation(enableValidation);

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
			startupGetDTO.setApplicationForm(startupApplicationDTO);
			if (startupPartnerModel != null) {

				List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
						.findByPartneridAndActiveOrderById(startupPartnerModel.getPartnerorinvestorid(), true);
				if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
					startupGetDTO.setShowRounds(true);
					for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
						List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
								.findByPanelroundsidAndActive(panelRoundsModel.getId(), true);
						if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
							startupGetDTO.setShowQuestions(true);
							break;
						}
					}
				} else {
					startupGetDTO.setShowRounds(false);
					startupGetDTO.setShowQuestions(false);
				}
			}
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupGetDTO> tanseedStartupGetV2(StartupDTO startupDTO) {

//		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupGetDTO startupGetDTO = new StartupGetDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByPartnerorinvestoridAndStartupidAndActive(startupDTO.getPartnerOrInvestorId(),
						startupDTO.getStartupId(), true);
		if (startupPartnerModel != null) {
			List<Long> panelroundsIdList = panelRoundsRepository
					.getPanelRoundsIdByPartnerId(startupDTO.getPartnerOrInvestorId(), true);
			if (panelroundsIdList != null && panelroundsIdList.size() > 0) {
				int completedRounds = startupPanelRoundRepository.getCompletedRoundCountV4(true,
						startupPartnerModel.getStartupid(), panelroundsIdList);
				UserModel startupUserModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
				startupGetDTO = StartupGetDTO.builder().score(startupPartnerModel.getScore())
						.startupName(startupPartnerModel.getStartupname()).remarks(startupPartnerModel.getRemarks())
						.selected(startupPartnerModel.getSelected()).startupEmail(startupUserModel.getEmail())
						.roundNo(completedRounds + 1).startupPhone(startupUserModel.getPhone())
						.partnerName(startupPartnerModel.getPartnername())
						.date(formatter.format(startupUserModel.getCreatedtimestamp())).build();

				Long panelRoundId = panelRoundsRepository.getNextPanelRound(true,
						startupPartnerModel.getPartnerorinvestorid(), 1);
				if (panelRoundId != null && panelRoundId > 0) {
					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByStartupidAndPanelroundsidAndActive(startupPartnerModel.getStartupid(), panelRoundId,
									true);
					if (startupPanelRoundModel != null) {
						if (startupPanelRoundModel.getStatus() == 1 || startupPanelRoundModel.getStatus() == 2) {
							// BDD
							if (startupPartnerModel.getSelected() == 28) {
								startupGetDTO.setStatus(28);
							} else if (startupPartnerModel.getSelected() == 4) {
								startupGetDTO.setStatus(4);
							} else {
								startupGetDTO.setStatus(3);
							}
						}
//					else if (startupPanelRoundModel.getStatus() == 2) {
//						// Mentorship
//						startupGetDTO.setStatus(4);
//					} 
						else {
							// Evaluation not completed
							startupGetDTO.setStatus(1);
						}

					} else {
						panelRoundId = panelRoundsRepository.getFirstPanelRound(true,
								startupPartnerModel.getPartnerorinvestorid());
						if (panelRoundId != null && panelRoundId > 0) {
							startupPanelRoundModel = startupPanelRoundRepository
									.findByStartupidAndPanelroundsidAndActive(startupPartnerModel.getStartupid(),
											panelRoundId, true);
							if (startupPanelRoundModel != null) {
								startupGetDTO.setStatus(startupPanelRoundModel.getStatus());
							}
						}
					}
				}
			}
		}

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(startupDTO.getStartupId(), true);
		if (startupApplicationModel != null) {

			boolean enableValidation = true;
			if (startupPartnerModel != null) {
				List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
						.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
								startupPartnerModel.getStartupid(), true);
				if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
					startupGetDTO.setAdditionalInfoRequested(true);
					enableValidation = false;
				} else {
					additionalInfoHistoryModelList = additionalInforHistoryRepository
							.findByStatusAndUseridAndStartupidAndActive(0, startupPartnerModel.getPartnerorinvestorid(),
									startupPartnerModel.getStartupid(), true);
					if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
						enableValidation = false;
					}
				}
			}
			startupGetDTO.setEnableValidation(enableValidation);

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
			if (startupPartnerModel != null) {

				List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
						.findByPartneridAndActiveOrderById(startupPartnerModel.getPartnerorinvestorid(), true);
				if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
					startupGetDTO.setShowRounds(true);
					for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
						List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
								.findByPanelroundsidAndActive(panelRoundsModel.getId(), true);
						if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
							startupGetDTO.setShowQuestions(true);
							break;
						}
					}
				} else {
					startupGetDTO.setShowRounds(false);
					startupGetDTO.setShowQuestions(false);
				}
			}
		}
		return new ResponseEntity<StartupGetDTO>(startupGetDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> startupRoundsGet(StartupQuestionsListDTO startupQuestionsListDTO) {

		UserModel juryUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupJuryModel startupJuryModel = startupJuryRepository.findByStartupidAndPartneridAndJuryidAndActive(
				startupQuestionsListDTO.getStartupId(), startupQuestionsListDTO.getPartnerOrInvestorId(),
				juryUserModel.getId(), true);

		if (startupJuryModel != null) {
			startupQuestionsListDTO.setId(startupJuryModel.getId());
			startupQuestionsListDTO.setFinalscore(startupJuryModel.getFinalscore());
			startupQuestionsListDTO.setMentorthestartup(startupJuryModel.getMentorthestartup());
			startupQuestionsListDTO.setRecommend(startupJuryModel.getRecommend());
			startupQuestionsListDTO.setRemarks(startupJuryModel.getRemarks());
			startupQuestionsListDTO.setEdit(startupJuryModel.isEdit());

			List<StartupRoundsDTO> startupRoundsDTOList = new ArrayList<StartupRoundsDTO>();

			List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
					.findByPartneridAndActiveOrderById(startupQuestionsListDTO.getPartnerOrInvestorId(), true);
			for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {

				PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
						.findByJuryidAndPanelroundsidAndActive(juryUserModel.getId(), panelRoundsModel.getId(), true);
				if (panelRoundJuryModel != null) {
					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByStartupidAndPanelroundsidAndActive(startupQuestionsListDTO.getStartupId(),
									panelRoundsModel.getId(), true);

					if (startupPanelRoundModel != null) {
						Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true,
								startupQuestionsListDTO.getPartnerOrInvestorId());
						int round = 0;
						if (panelRoundId == startupPanelRoundModel.getPanelroundsid()) {
							round = 1;
						} else {
							panelRoundId = panelRoundsRepository.getNextPanelRound(true,
									startupQuestionsListDTO.getPartnerOrInvestorId(), 1);
							if (panelRoundId == startupPanelRoundModel.getPanelroundsid()) {
								round = 2;
							} else {
								round = 3;
							}
						}

						List<StartupQuestionsDTO> startupQuestionsDTOList = new ArrayList<>();
						StartupRoundsDTO startupRoundsDTO = StartupRoundsDTO.builder().avgScore(0)
								.completed(startupPanelRoundModel.isCompleted()).roundName(panelRoundsModel.getName())
								.roundNo(round).build();
						StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
								.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(),
										startupQuestionsListDTO.getStartupId(), true);

						if (startupPanelRoundJuryModel != null) {
							startupRoundsDTO.setAvgScore(startupPanelRoundJuryModel.getQuestionsavgscore());
							startupRoundsDTO.setId(startupPanelRoundJuryModel.getId());
							startupRoundsDTO.setStatus(startupPanelRoundJuryModel.getStatus());
							startupRoundsDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
							startupRoundsDTO.setSuggestions(startupPanelRoundJuryModel.getSuggestions() != null
									? Arrays.asList(startupPanelRoundJuryModel.getSuggestions().split("#"))
									: null);
						}

						List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
								.findByPanelroundsidAndActiveOrderByIdAsc(panelRoundsModel.getId(), true);

						if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
							for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {
								StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
										.findByStartupidAndPanelroundquestionsidAndActive(
												startupQuestionsListDTO.getStartupId(),
												panelRoundQuestionsModel.getId(), true);
								if (startupPanelRoundQuestionsModel != null) {
									StartupQuestionsDTO startupQuestionsDTO = StartupQuestionsDTO.builder()
											.questionType(panelRoundQuestionsModel.getQuestionType())
											.question(panelRoundQuestionsModel.getQuestion()).score(0).build();

									PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
											.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
													panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(),
													true);
									if (panelRoundQuestionsJuryModel != null) {
										StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
												.findByPanelroundquestionsjuryidAndStartupidAndActive(
														panelRoundQuestionsJuryModel.getId(),
														startupQuestionsListDTO.getStartupId(), true);
										if (startupPanelRoundQuestionsJuryModel != null) {
											startupQuestionsDTO.setId(startupPanelRoundQuestionsJuryModel.getId());
											startupQuestionsDTO
													.setScore(startupPanelRoundQuestionsJuryModel.getScore());
											startupQuestionsDTO
													.setRemarks(startupPanelRoundQuestionsJuryModel.getRemarks());
											startupQuestionsDTO
													.setAnswer(startupPanelRoundQuestionsJuryModel.getAnswer());
										}

										List<ScoreDescriptionModel> scoreDescriptionList = scoreDescriptionRepository
												.findByActiveAndPanelroundquestionsidOrderByRatingAsc(true,
														panelRoundQuestionsModel.getId());
										if (scoreDescriptionList != null && scoreDescriptionList.size() > 0
												&& round == 2) {

											List<ScoreDescriptionDTO> scoreDescriptionDTOList = new ArrayList<>();
											for (ScoreDescriptionModel scoreDescription : scoreDescriptionList) {
												ScoreDescriptionDTO scoreDescriptionDTO = ScoreDescriptionDTO.builder()
														.id(scoreDescription.getId())
														.panelroundquestionsid(
																scoreDescription.getPanelroundquestionsid())
														.rating(scoreDescription.getRating())
														.description(scoreDescription.getDescription()).build();

												scoreDescriptionDTOList.add(scoreDescriptionDTO);
											}
											startupQuestionsDTO.setScoreDescription(scoreDescriptionDTOList);
										}
									}
									startupQuestionsDTOList.add(startupQuestionsDTO);
								}
							}
							startupRoundsDTO.setStartupQuestions(startupQuestionsDTOList);
						}
						startupRoundsDTOList.add(startupRoundsDTO);
					}
				}
			}
			startupQuestionsListDTO.setStartupRounds(startupRoundsDTOList);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupQuestionsListDTO.setResponse(response);

		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> tanseedStartupRoundsGet(
			StartupQuestionsListDTO startupQuestionsListDTO) {

		UserModel juryUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupJuryModel startupJuryModel = startupJuryRepository.findByStartupidAndPartneridAndJuryidAndActive(
				startupQuestionsListDTO.getStartupId(), startupQuestionsListDTO.getPartnerOrInvestorId(),
				juryUserModel.getId(), true);

		if (startupJuryModel != null) {
			startupQuestionsListDTO.setId(startupJuryModel.getId());
			startupQuestionsListDTO.setFinalscore(startupJuryModel.getFinalscore());
			startupQuestionsListDTO.setMentorthestartup(startupJuryModel.getMentorthestartup());
			startupQuestionsListDTO.setRecommend(startupJuryModel.getRecommend());
			startupQuestionsListDTO.setRemarks(startupJuryModel.getRemarks());
			startupQuestionsListDTO.setEdit(startupJuryModel.isEdit());

			List<StartupRoundsDTO> startupRoundsDTOList = new ArrayList<StartupRoundsDTO>();

			List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
					.findByPartneridAndActiveOrderById(startupQuestionsListDTO.getPartnerOrInvestorId(), true);
			for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {

				PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
						.findByJuryidAndPanelroundsidAndActive(juryUserModel.getId(), panelRoundsModel.getId(), true);
				if (panelRoundJuryModel != null) {
					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByStartupidAndPanelroundsidAndActive(startupQuestionsListDTO.getStartupId(),
									panelRoundsModel.getId(), true);

					if (startupPanelRoundModel != null) {
						Long panelRoundId = panelRoundsRepository.getFirstPanelRound(true,
								startupQuestionsListDTO.getPartnerOrInvestorId());
						int round = 0;
						if (panelRoundId == startupPanelRoundModel.getPanelroundsid()) {
							round = 1;
						} else {
							panelRoundId = panelRoundsRepository.getNextPanelRound(true,
									startupQuestionsListDTO.getPartnerOrInvestorId(), 1);
							if (panelRoundId == startupPanelRoundModel.getPanelroundsid()) {
								round = 2;
							} else {
								round = 3;
							}
						}

						List<StartupQuestionsDTO> startupQuestionsDTOList = new ArrayList<>();
						StartupRoundsDTO startupRoundsDTO = StartupRoundsDTO.builder().avgScore(0)
								.completed(startupPanelRoundModel.isCompleted()).roundName(panelRoundsModel.getName())
								.roundNo(round).build();

						List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
								.findByPanelroundsidAndActiveOrderByIdAsc(panelRoundsModel.getId(), true);

						if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
							for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {
								StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
										.findByStartupidAndPanelroundquestionsidAndActive(
												startupQuestionsListDTO.getStartupId(),
												panelRoundQuestionsModel.getId(), true);
								if (startupPanelRoundQuestionsModel != null) {
									StartupQuestionsDTO startupQuestionsDTO = StartupQuestionsDTO.builder()
											.questionType(panelRoundQuestionsModel.getQuestionType())
											.question(panelRoundQuestionsModel.getQuestion()).score(0).build();

									PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
											.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
													panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(),
													true);
									if (panelRoundQuestionsJuryModel != null) {
										StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
												.findByPanelroundquestionsjuryidAndStartupidAndActive(
														panelRoundQuestionsJuryModel.getId(),
														startupQuestionsListDTO.getStartupId(), true);
										if (startupPanelRoundQuestionsJuryModel != null) {
											startupQuestionsDTO.setId(startupPanelRoundQuestionsJuryModel.getId());
											startupQuestionsDTO
													.setScore(startupPanelRoundQuestionsJuryModel.getScore());
											startupQuestionsDTO
													.setRemarks(startupPanelRoundQuestionsJuryModel.getRemarks());
											startupQuestionsDTO
													.setAnswer(startupPanelRoundQuestionsJuryModel.getAnswer());
										}

										List<ScoreDescriptionModel> scoreDescriptionList = scoreDescriptionRepository
												.findByActiveAndPanelroundquestionsidOrderByRatingAsc(true,
														panelRoundQuestionsModel.getId());
										if (scoreDescriptionList != null && scoreDescriptionList.size() > 0
												&& round == 2) {

											List<ScoreDescriptionDTO> scoreDescriptionDTOList = new ArrayList<>();
											for (ScoreDescriptionModel scoreDescription : scoreDescriptionList) {
												ScoreDescriptionDTO scoreDescriptionDTO = ScoreDescriptionDTO.builder()
														.id(scoreDescription.getId())
														.panelroundquestionsid(
																scoreDescription.getPanelroundquestionsid())
														.rating(scoreDescription.getRating())
														.description(scoreDescription.getDescription()).build();

												scoreDescriptionDTOList.add(scoreDescriptionDTO);
											}
											startupQuestionsDTO.setScoreDescription(scoreDescriptionDTOList);
										}
									}
									startupQuestionsDTOList.add(startupQuestionsDTO);
								}
							}
							startupRoundsDTO.setStartupQuestions(startupQuestionsDTOList);
							StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
									.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(),
											startupQuestionsListDTO.getStartupId(), true);

							if (startupPanelRoundJuryModel != null) {
								startupRoundsDTO.setAvgScore(startupPanelRoundJuryModel.getQuestionsavgscore());
								startupRoundsDTO.setId(startupPanelRoundJuryModel.getId());
								startupRoundsDTO.setStatus(startupPanelRoundJuryModel.getStatus());
								startupRoundsDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
								startupRoundsDTO.setSuggestions(startupPanelRoundJuryModel.getSuggestions() != null
										? Arrays.asList(startupPanelRoundJuryModel.getSuggestions().split("#"))
										: null);
								startupRoundsDTOList.add(startupRoundsDTO);
							}
						}
					}
				}
			}
			startupQuestionsListDTO.setStartupRounds(startupRoundsDTOList);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupQuestionsListDTO.setResponse(response);

		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupRoundsDTO> startupRoundScoreSave(StartupRoundsDTO startupRoundsDTO) {

		StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
				.findByIdAndActive(startupRoundsDTO.getId(), true);
		if (startupPanelRoundJuryModel != null) {
			startupPanelRoundJuryModel.setQuestionsavgscore(startupRoundsDTO.getAvgScore());
			startupPanelRoundJuryModel.setRemarks(startupRoundsDTO.getRemarks());
			startupPanelRoundJuryModel.setModifiedby(jwtTokenUtil.getUserName());
			startupPanelRoundJuryModel.setModifiedtimestamp(ZonedDateTime.now());
			startupPanelRoundJuryModel = startupPanelRoundJuryRepository.save(startupPanelRoundJuryModel);
			activityUtil.startupPanelRoundJuryActivitySave(startupPanelRoundJuryModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");
		startupRoundsDTO.setResponse(response);

		return new ResponseEntity<StartupRoundsDTO>(startupRoundsDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> startupRecommendSave(
			StartupQuestionsListDTO startupQuestionsListDTO) {
		StartupJuryModel startupJuryModel = startupJuryRepository.findByIdAndActive(startupQuestionsListDTO.getId(),
				true);
		if (startupJuryModel != null) {
			startupJuryModel.setRecommend(startupQuestionsListDTO.getRecommend());
			startupJuryModel.setModifiedby(jwtTokenUtil.getUserName());
			startupJuryModel.setModifiedtimestamp(ZonedDateTime.now());
			startupJuryModel = startupJuryRepository.save(startupJuryModel);
			activityUtil.StartupJuryActivitySave(startupJuryModel);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");
		startupQuestionsListDTO.setResponse(response);

		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> startupMentorSave(StartupQuestionsListDTO startupQuestionsListDTO) {
		StartupJuryModel startupJuryModel = startupJuryRepository.findByIdAndActive(startupQuestionsListDTO.getId(),
				true);
		if (startupJuryModel != null) {
			startupJuryModel.setMentorthestartup(startupQuestionsListDTO.getMentorthestartup());
			startupJuryModel.setModifiedby(jwtTokenUtil.getUserName());
			startupJuryModel.setModifiedtimestamp(ZonedDateTime.now());
			startupJuryModel = startupJuryRepository.save(startupJuryModel);
			activityUtil.StartupJuryActivitySave(startupJuryModel);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");
		startupQuestionsListDTO.setResponse(response);

		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupRoundsDTO> startupScoreSave(StartupRoundsDTO startupRoundsDTO) {
		StartupJuryModel startupJuryModel = startupJuryRepository.findByIdAndActive(startupRoundsDTO.getId(), true);
		if (startupJuryModel != null) {
			startupJuryModel.setFinalscore((int) startupRoundsDTO.getAvgScore());
			startupJuryModel.setRemarks(startupRoundsDTO.getRemarks());
			startupJuryModel.setModifiedby(jwtTokenUtil.getUserName());
			startupJuryModel.setModifiedtimestamp(ZonedDateTime.now());
			startupJuryModel = startupJuryRepository.save(startupJuryModel);
			activityUtil.StartupJuryActivitySave(startupJuryModel);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");
		startupRoundsDTO.setResponse(response);

		return new ResponseEntity<StartupRoundsDTO>(startupRoundsDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> startupSubmit(long id) {
		StartupJuryModel startupJuryModel = startupJuryRepository.findByIdAndActive(id, true);
		if (startupJuryModel != null) {

			int finalScore = 0;
			List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
					.findByPartneridAndActiveOrderById(startupJuryModel.getPartnerid(), true);

			if (panelRoundsModelList != null && panelRoundsModelList.size() > 0) {
				int roundsScore = 0;
				for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
					PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
							.findByJuryidAndPanelroundsidAndActive(startupJuryModel.getJuryid(),
									panelRoundsModel.getId(), true);

					if (panelRoundJuryModel != null) {
						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByStartupidAndPanelroundsidAndActive(startupJuryModel.getStartupid(),
										panelRoundsModel.getId(), true);

						if (startupPanelRoundModel != null) {

							StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
									.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(),
											startupJuryModel.getStartupid(), true);

							List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
									.findByPanelroundsidAndActive(panelRoundsModel.getId(), true);
							if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
								int questionScore = 0;
								for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {
									StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
											.findByStartupidAndPanelroundquestionsidAndActive(
													startupJuryModel.getStartupid(), panelRoundQuestionsModel.getId(),
													true);
									if (startupPanelRoundQuestionsModel != null) {

										PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
												.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
														panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(),
														true);
										if (panelRoundQuestionsJuryModel != null) {
											StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
													.findByPanelroundquestionsjuryidAndStartupidAndActive(
															panelRoundQuestionsJuryModel.getId(),
															startupJuryModel.getStartupid(), true);

											if (startupPanelRoundQuestionsJuryModel != null) {
												questionScore = questionScore
														+ startupPanelRoundQuestionsJuryModel.getScore();
											}
										}
									}
								}
								startupPanelRoundJuryModel
										.setQuestionsavgscore(questionScore / panelRoundQuestionsModelList.size());
								roundsScore = roundsScore + questionScore / panelRoundQuestionsModelList.size();
								startupPanelRoundJuryModel = startupPanelRoundJuryRepository
										.save(startupPanelRoundJuryModel);
								activityUtil.startupPanelRoundJuryActivitySave(startupPanelRoundJuryModel);
							} else {
								roundsScore = (int) (roundsScore + startupPanelRoundJuryModel.getQuestionsavgscore());
							}
						} else {
							roundsScore = startupJuryModel.getFinalscore();
						}
						startupPanelRoundModel.setAvgscore(roundsScore);
						startupPanelRoundModel = startupPanelRoundRepository.save(startupPanelRoundModel);
						activityUtil.startupPanelRoundActivitySave(startupPanelRoundModel);
					}
				}
				finalScore = roundsScore / panelRoundsModelList.size();
			}
			startupJuryModel.setFinalscore(finalScore);
			startupJuryModel.setEdit(false);
			startupJuryModel.setModifiedby(jwtTokenUtil.getUserName());
			startupJuryModel.setModifiedtimestamp(ZonedDateTime.now());
			startupJuryModel = startupJuryRepository.save(startupJuryModel);
			activityUtil.StartupJuryActivitySave(startupJuryModel);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Submitted Successfully");
		StartupQuestionsListDTO startupQuestionsListDTO = StartupQuestionsListDTO.builder().response(response).build();
		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> startupAnswersSave(StartupQuestionsListDTO startupQuestionsListDTO) {

		@SuppressWarnings("unused")
		String status = null;
		int fromStatus = 0;
		int toStatus = 0;

		if (startupQuestionsListDTO.getStartupRounds() != null
				&& startupQuestionsListDTO.getStartupRounds().size() > 0) {
			for (StartupRoundsDTO startupRoundsDTO : startupQuestionsListDTO.getStartupRounds()) {
				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByIdAndActive(startupRoundsDTO.getId(), true);
				if (startupPanelRoundJuryModel != null) {
					startupPanelRoundJuryModel.setRemarks(startupRoundsDTO.getRemarks());
					startupPanelRoundJuryModel.setStatus(startupRoundsDTO.getStatus());
					startupPanelRoundJuryModel.setModifiedby(jwtTokenUtil.getUserName());
					startupPanelRoundJuryModel.setModifiedtimestamp(ZonedDateTime.now());
					startupPanelRoundJuryModel = startupPanelRoundJuryRepository.save(startupPanelRoundJuryModel);
					activityUtil.startupPanelRoundJuryActivitySave(startupPanelRoundJuryModel);

					if (startupRoundsDTO.getStartupQuestions() != null
							&& startupRoundsDTO.getStartupQuestions().size() > 0) {

						List<StartupPanelRoundQuestionsJuryModel> startupPanelRoundQuestionsJuryModelList = new ArrayList<>();
						for (StartupQuestionsDTO startupQuestionsDTO : startupRoundsDTO.getStartupQuestions()) {
							StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
									.findByIdAndActive(startupQuestionsDTO.getId(), true);
							if (startupPanelRoundQuestionsJuryModel != null) {
								startupPanelRoundQuestionsJuryModel.setAnswer(startupQuestionsDTO.getAnswer());
								startupPanelRoundQuestionsJuryModel.setScore(startupQuestionsDTO.getScore());
								startupPanelRoundQuestionsJuryModel.setRemarks(startupQuestionsDTO.getRemarks());
								startupPanelRoundQuestionsJuryModel.setModifiedby(jwtTokenUtil.getUserName());
								startupPanelRoundQuestionsJuryModel.setModifiedtimestamp(ZonedDateTime.now());
								startupPanelRoundQuestionsJuryModelList.add(startupPanelRoundQuestionsJuryModel);
							}
						}
						startupPanelRoundQuestionsJuryModelList = startupPanelRoundQuestionsJuryRepository
								.saveAll(startupPanelRoundQuestionsJuryModelList);
						activityUtil.startupPanelRoundQuestionsJuryActivityListSave(
								startupPanelRoundQuestionsJuryModelList);
					}

					StartupPartnerModel startupPartnerModel = startupPartnerRepository
							.findByStartupidAndRoundAndFundContainsAndActive(startupPanelRoundJuryModel.getStartupid(),
									2, "scst", true);

					StartupPartnerModel startupPartnerModel2 = startupPartnerRepository
							.findByStartupidAndRoundAndFundContainsAndActive(startupPanelRoundJuryModel.getStartupid(),
									1, "scst", true);

					StartupStatusHistoryModel startupStatusHistory = new StartupStatusHistoryModel();

					if (startupPartnerModel != null) {

						fromStatus = startupPartnerModel.getSelected();
						Long secondPanelroundid = panelRoundsRepository.getNextPanelRound(true,
								startupPartnerModel.getPartnerorinvestorid(), 1);
						int bdd = 0;
						int mentorship = 0;
						int total = 0;
						if (secondPanelroundid != null) {
							List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
									.findByPanelroundsidAndActiveOrderById(secondPanelroundid, true);

							if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
								for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
									StartupPanelRoundJuryModel startupPanelRoundJuryModel2 = startupPanelRoundJuryRepository
											.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(),
													startupPanelRoundJuryModel.getStartupid(), true);
									if (startupPanelRoundJuryModel2 != null) {
										total = total + 1;
										if (startupPanelRoundJuryModel2.getStatus() == 1) {
											bdd = bdd + 1;
										} else if (startupPanelRoundJuryModel2.getStatus() == 2) {
											mentorship = mentorship + 1;
										}
									}
								}
							}
						}
						StartupPanelRoundModel startupPanelRoundsecond = startupPanelRoundRepository
								.findByStartupidAndPanelroundsidAndActive(startupPanelRoundJuryModel.getStartupid(),
										secondPanelroundid, true);

						if (total > 1 && total % 2 != 0) {
							if (bdd > 1 || mentorship > 1) {
								if (bdd > mentorship) {
									StartupApplicationModel startupApplicationModel = startupApplicationRepository
											.findByUseridAndActive(startupPanelRoundJuryModel.getStartupid(), true);
									if (startupApplicationModel != null) {
										startupApplicationModel.setEdit(true);
										startupApplicationModel.setModifiedby(jwtTokenUtil.getUserName());
										startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
										startupApplicationRepository.save(startupApplicationModel);
									}
									// for BDD
									startupPartnerModel.setSelected(3);
									toStatus = 3;

									if (startupPartnerModel2 != null) {
										startupPartnerModel2.setSelected(3);
										toStatus = 3;
									}

									if (startupPanelRoundsecond != null && total > 2) {
										startupPanelRoundsecond.setStatus(1);
										startupPanelRoundRepository.save(startupPanelRoundsecond);
									}

									UserModel startupUserModel = userRepository
											.findByIdAndActive(startupApplicationModel.getUserid(), true);
									HashMap<String, String> hashmap = new HashMap<>();
									hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
									hashmap.put("startupname", startupUserModel.getName());
									hashmap.put("status", "Approved");
									hashmap.put("round", "BDD-First Connect");
									emailUtilV2.sendEmail(startupUserModel.getEmail(), hashmap, "APPLICATION_STATUS",
											"scst");

								} else {
									// for Mentorship
									startupPartnerModel.setSelected(4);
									toStatus = 4;
									if (startupPanelRoundsecond != null && total > 2) {
										startupPanelRoundsecond.setStatus(2);
										startupPanelRoundRepository.save(startupPanelRoundsecond);
									}
									if (startupPartnerModel2 != null) {
										startupPartnerModel2.setSelected(4);
										toStatus = 4;
									}
								}

							}
							startupPartnerRepository.save(startupPartnerModel);
							if (startupPartnerModel2 != null) {
								startupPartnerRepository.save(startupPartnerModel2);
							}
						} else {
							startupPartnerModel.setSelected(1);
							toStatus = 1;
							startupPartnerRepository.save(startupPartnerModel);

							if (startupPartnerModel2 != null) {
								startupPartnerModel2.setSelected(1);
								toStatus = 1;
								startupPartnerRepository.save(startupPartnerModel2);
							}
						}

						if (startupPartnerModel2 != null) {
							startupStatusHistory = StartupStatusHistoryModel.builder().active(true).toStatus(toStatus)
									.startupId(startupPartnerModel.getStartupid()).fromStatus(fromStatus)
									.createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now()).build();

							activityUtil.startupStatusHistoryActivitySave(startupStatusHistory);
						} else {
							startupStatusHistory = StartupStatusHistoryModel.builder().active(true).toStatus(toStatus)
									.startupId(startupPartnerModel.getStartupid()).fromStatus(fromStatus)
									.createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now()).build();

							activityUtil.startupStatusHistoryActivitySave(startupStatusHistory);
						}
						if (startupStatusHistory.getFromStatus() != startupStatusHistory.getToStatus()) {
							startupStatusHistoryRepository.save(startupStatusHistory);
						}
					}
				}

				if (startupRoundsDTO.getStatus() > 0) {
					if (startupRoundsDTO.getStatus() == 1) {
						status = "Recommended to BDD";
					} else if (startupRoundsDTO.getStatus() == 2) {
						status = "Recommended to Mentorship";
					} else if (startupRoundsDTO.getStatus() == 3) {
						status = "Rejected";
					} else {
						status = "In Progress";
					}
				}

			}
		}

//		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
//		// emailUtil.startupProgressMail("scst", userModel.getId(), status,
//		// userModel.getEmail(), userModel.getName());

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupQuestionsListDTO> getCurrentRound(long startupid) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupQuestionsListDTO startupQuestionsListDTO = new StartupQuestionsListDTO();
		List<StartupQuestionsDTO> startupQuestionsDTOList = new ArrayList<StartupQuestionsDTO>();

		List<StartupPanelRoundModel> startupPanelRoundModelList = startupPanelRoundRepository
				.findByCompletedAndStartupidAndActive(false, startupid, true);
		if (startupPanelRoundModelList != null && startupPanelRoundModelList.size() > 0) {
			for (StartupPanelRoundModel startupPanelRoundModel : startupPanelRoundModelList) {
				if (startupPanelRoundModel != null) {
					startupQuestionsListDTO.setPanelRoundId(startupPanelRoundModel.getPanelroundsid());
					PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
							.findByJuryidAndPanelroundsidAndActive(userModel.getId(),
									startupPanelRoundModel.getPanelroundsid(), true);
					if (panelRoundJuryModel != null) {
						// Startup Panel Round Questions

						StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
								.findByPanelroundjuryidAndStartupidAndActiveAndStatus(panelRoundJuryModel.getId(),
										startupid, true, 0);

						if (startupPanelRoundJuryModel != null) {

							startupQuestionsListDTO.setId(startupPanelRoundJuryModel.getId());
							startupQuestionsListDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
							startupQuestionsListDTO.setStatus(startupPanelRoundJuryModel.getStatus());
							if (startupPanelRoundJuryModel.getSuggestions() != null
									&& !startupPanelRoundJuryModel.getSuggestions().isEmpty()) {
								startupQuestionsListDTO.setSuggestions(
										Arrays.asList(startupPanelRoundJuryModel.getSuggestions().split("#")));
							} else {
								startupQuestionsListDTO.setSuggestions(new ArrayList<String>());
							}
							List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
									.findByPanelroundsidAndActive(panelRoundJuryModel.getPanelroundsid(), true);
							if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
								for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {
									StartupQuestionsDTO StartupQuestionsDTO = new StartupQuestionsDTO();

									StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
											.findByStartupidAndPanelroundquestionsidAndActive(startupid,
													panelRoundQuestionsModel.getId(), true);
									if (startupPanelRoundQuestionsModel != null) {

										StartupQuestionsDTO.setQuestion(panelRoundQuestionsModel.getQuestion());
										StartupQuestionsDTO.setQuestionType(panelRoundQuestionsModel.getQuestionType());
										StartupQuestionsDTO.setStartupPanelRoundQuestionsId(
												startupPanelRoundQuestionsModel.getId());

										PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
												.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
														panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(),
														true);
										if (panelRoundQuestionsJuryModel != null) {
											StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
													.findByPanelroundquestionsjuryidAndStartupidAndActive(
															panelRoundQuestionsJuryModel.getId(), startupid, true);
											if (startupPanelRoundQuestionsJuryModel != null) {
												StartupQuestionsDTO.setId(startupPanelRoundQuestionsJuryModel.getId());
												StartupQuestionsDTO
														.setAnswer(startupPanelRoundQuestionsJuryModel.getAnswer());
												StartupQuestionsDTO
														.setScore(startupPanelRoundQuestionsJuryModel.getScore());
												StartupQuestionsDTO
														.setRemarks(startupPanelRoundQuestionsJuryModel.getRemarks());
											}
										}
										startupQuestionsDTOList.add(StartupQuestionsDTO);
									}
								}
							}
						}
					}
				}
			}

		}
		startupQuestionsListDTO.setStartupQuestions(startupQuestionsDTOList);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupQuestionsListDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> saveCurrentRound(StartupQuestionsListDTO startupQuestionsListDTO) {

//		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<Long> startupIds = new ArrayList<>();

		StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
				.findByIdAndActive(startupQuestionsListDTO.getId(), true);

		if (startupPanelRoundJuryModel != null) {
			startupIds.add(startupPanelRoundJuryModel.getStartupid());
			int total = 0;
			if (startupQuestionsListDTO.getSuggestions() != null
					&& startupQuestionsListDTO.getSuggestions().size() > 0) {
				startupPanelRoundJuryModel.setSuggestions(String.join("#", startupQuestionsListDTO.getSuggestions()));
			}
			startupPanelRoundJuryModel.setRemarks(startupQuestionsListDTO.getRemarks());
			startupPanelRoundJuryModel.setStatus(startupQuestionsListDTO.getStatus());
			startupPanelRoundJuryModel.setModifiedby(jwtTokenUtil.getUserName());
			startupPanelRoundJuryModel.setModifiedtimestamp(ZonedDateTime.now());

			if (startupQuestionsListDTO.getStartupQuestions() != null
					&& startupQuestionsListDTO.getStartupQuestions().size() > 0) {
				for (StartupQuestionsDTO startupQuestionsDTO : startupQuestionsListDTO.getStartupQuestions()) {

					StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
							.findByIdAndActive(startupQuestionsDTO.getId(), true);
					if (startupPanelRoundQuestionsJuryModel != null) {
						startupPanelRoundQuestionsJuryModel.setAnswer(startupQuestionsDTO.getAnswer());
						startupPanelRoundQuestionsJuryModel.setScore(startupQuestionsDTO.getScore());
						startupPanelRoundQuestionsJuryModel.setRemarks(startupQuestionsDTO.getRemarks());
						startupPanelRoundQuestionsJuryModel.setModifiedby(jwtTokenUtil.getUserName());
						startupPanelRoundQuestionsJuryModel.setModifiedtimestamp(ZonedDateTime.now());
						startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
								.save(startupPanelRoundQuestionsJuryModel);
						activityUtil.startupPanelRoundQuestionsJuryActivitySave(startupPanelRoundQuestionsJuryModel);

						total = total + startupQuestionsDTO.getScore();
					}
				}
			}
			startupPanelRoundJuryModel.setQuestionsavgscore(total * startupQuestionsListDTO.getStatus());
			startupPanelRoundJuryModel = startupPanelRoundJuryRepository.save(startupPanelRoundJuryModel);
			activityUtil.startupPanelRoundJuryActivitySave(startupPanelRoundJuryModel);
			UserModel startupUserModel = userRepository.findByIdAndActive(startupPanelRoundJuryModel.getStartupid(),
					true);

			calculateJuryAverage(startupQuestionsListDTO.getPanelRoundId(), startupUserModel.getId());

//			if (startupQuestionsListDTO.getStatus() == 1) {
//				String status = "recommended by the evaluator to next level of round";
//				 emailUtil.startupProgressMail("", userModel.getId(), status,
//				 startupUserModel.getEmail(),
//				 startupUserModel.getName());
//			} else if (startupQuestionsListDTO.getStatus() == 2) {
//				String status = "not recommended by the evaluator to next level of round. Login to the portal for further information";
//				 emailUtil.startupProgressMail("", userModel.getId(), status,
//				 startupUserModel.getEmail(),
//				 startupUserModel.getName());
//			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupQuestionsListDTO> getCurrentRoundV2(long startupid) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupQuestionsListDTO startupQuestionsListDTO = new StartupQuestionsListDTO();
		List<StartupQuestionsDTO> startupQuestionsDTOList = new ArrayList<StartupQuestionsDTO>();

		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByActiveAndStartupidAndFundContains(true,
				startupid, "tanseed");

		List<Long> panelroundsIdList = new ArrayList<Long>();
		if (startupPartnerModel != null) {
			panelroundsIdList = panelRoundsRepository
					.getPanelRoundsIdByPartnerId(startupPartnerModel.getPartnerorinvestorid(), true);
		}
		List<StartupPanelRoundModel> startupPanelRoundModelList = startupPanelRoundRepository
				.getStartupPanelRoundByCompletedRound(true, false, startupid, panelroundsIdList);

		if (startupPanelRoundModelList != null && startupPanelRoundModelList.size() > 0) {
			for (StartupPanelRoundModel startupPanelRoundModel : startupPanelRoundModelList) {
				if (startupPanelRoundModel != null) {
					startupQuestionsListDTO.setPanelRoundId(startupPanelRoundModel.getPanelroundsid());
					PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
							.findByJuryidAndPanelroundsidAndActive(userModel.getId(),
									startupPanelRoundModel.getPanelroundsid(), true);
					if (panelRoundJuryModel != null) {
						// Startup Panel Round Questions
						StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
								.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(), startupid,
										true);

						if (startupPanelRoundJuryModel != null) {

							startupQuestionsListDTO.setId(startupPanelRoundJuryModel.getId());
							startupQuestionsListDTO.setRemarks(startupPanelRoundJuryModel.getRemarks());
							startupQuestionsListDTO.setStatus(startupPanelRoundJuryModel.getStatus());
							if (startupPanelRoundJuryModel.getSuggestions() != null
									&& !startupPanelRoundJuryModel.getSuggestions().isEmpty()) {
								startupQuestionsListDTO.setSuggestions(
										Arrays.asList(startupPanelRoundJuryModel.getSuggestions().split("#")));
							} else {
								startupQuestionsListDTO.setSuggestions(new ArrayList<String>());
							}
							List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
									.findByPanelroundsidAndActive(panelRoundJuryModel.getPanelroundsid(), true);
							if (panelRoundQuestionsModelList != null && panelRoundQuestionsModelList.size() > 0) {
								for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {
									StartupQuestionsDTO StartupQuestionsDTO = new StartupQuestionsDTO();

									StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
											.findByStartupidAndPanelroundquestionsidAndActive(startupid,
													panelRoundQuestionsModel.getId(), true);
									if (startupPanelRoundQuestionsModel != null) {

										StartupQuestionsDTO.setQuestion(panelRoundQuestionsModel.getQuestion());
										StartupQuestionsDTO.setQuestionType(panelRoundQuestionsModel.getQuestionType());
										StartupQuestionsDTO.setStartupPanelRoundQuestionsId(
												startupPanelRoundQuestionsModel.getId());

										PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
												.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
														panelRoundQuestionsModel.getId(), panelRoundJuryModel.getId(),
														true);

										if (panelRoundQuestionsJuryModel != null) {
											StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
													.findByPanelroundquestionsjuryidAndStartupidAndActive(
															panelRoundQuestionsJuryModel.getId(), startupid, true);
											if (startupPanelRoundQuestionsJuryModel != null) {
												StartupQuestionsDTO.setId(startupPanelRoundQuestionsJuryModel.getId());
												StartupQuestionsDTO
														.setAnswer(startupPanelRoundQuestionsJuryModel.getAnswer());
												StartupQuestionsDTO
														.setScore(startupPanelRoundQuestionsJuryModel.getScore());
												StartupQuestionsDTO
														.setRemarks(startupPanelRoundQuestionsJuryModel.getRemarks());
											}
										}
										startupQuestionsDTOList.add(StartupQuestionsDTO);
									}
								}
							}
						}
					}
				}
			}

		}
		startupQuestionsListDTO.setStartupQuestions(startupQuestionsDTOList);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupQuestionsListDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupQuestionsListDTO>(startupQuestionsListDTO, HttpStatus.OK);
	}

	private void calculateJuryAverage(long panelRoundId, long startupId) {


		List<PanelRoundJuryModel> panelRoundJuryModelList = panelRoundJuryRepository
				.findByPanelroundsidAndActiveOrderById(panelRoundId, true);

		double domainExpert = 0;
		int domainExpertCount = 0;
		double investor = 0;
		int investorCount = 0;
		double successfulEntrepreneur = 0;
		int successfulEntrepreneurCount = 0;
		double incubationHead = 0;
		int incubationHeadCount = 0;
		double missionDirector = 0;
		int missionDirectorCount = 0;
		double finance = 0;
		int financeCount = 0;

		if (panelRoundJuryModelList != null && panelRoundJuryModelList.size() > 0) {
			double total = 0;
			double avg = 0;
			int jurySize = 0;

			for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
				StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
						.findByPanelroundjuryidAndStartupidAndActive(panelRoundJuryModel.getId(), startupId, true);
				if (startupPanelRoundJuryModel != null) {
					if (startupPanelRoundJuryModel.getStatus() > 0) {
						UserProfileModel userProfileModel = userProfileRepository
								.findByUserid(panelRoundJuryModel.getJuryid());
						if (userProfileModel != null) {
							if (userProfileModel.getOrganizationtype() != null) {
								if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Domain Expert")) {
									domainExpert = domainExpert + startupPanelRoundJuryModel.getQuestionsavgscore();
									domainExpertCount = domainExpertCount + 1;
								} else if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Investor")) {
									investor = investor + startupPanelRoundJuryModel.getQuestionsavgscore();
									investorCount = investorCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Successful Entrepreneur")) {
									successfulEntrepreneur = successfulEntrepreneur
											+ startupPanelRoundJuryModel.getQuestionsavgscore();
									successfulEntrepreneurCount = successfulEntrepreneurCount + 1;
								} else if (userProfileModel.getOrganizationtype().equalsIgnoreCase("Incubation Head")) {
									incubationHead = incubationHead + startupPanelRoundJuryModel.getQuestionsavgscore();
									incubationHeadCount = incubationHeadCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Mission Director")) {
									missionDirector = missionDirector
											+ startupPanelRoundJuryModel.getQuestionsavgscore();
									missionDirectorCount = missionDirectorCount + 1;
								} else if (userProfileModel.getOrganizationtype()
										.equalsIgnoreCase("Finance Department")) {
									finance = finance + startupPanelRoundJuryModel.getQuestionsavgscore();
									financeCount = financeCount + 1;
								}

							}
						}
						jurySize = jurySize + 1;
					}
					total = total + startupPanelRoundJuryModel.getQuestionsavgscore();
				}
			}

			int percentWeightCount = 0;
			if (domainExpertCount > 0) {
				percentWeightCount = percentWeightCount + 1;
			}
			if (investorCount > 0) {
				percentWeightCount = percentWeightCount + 1;
			}
			if (successfulEntrepreneurCount > 0) {
				percentWeightCount = percentWeightCount + 1;
			}
			if (incubationHeadCount > 0) {
				percentWeightCount = percentWeightCount + 1;
			}
			if (missionDirectorCount > 0) {
				percentWeightCount = percentWeightCount + 1;
			}
			if (financeCount > 0) {
				percentWeightCount = percentWeightCount + 1;
			}

			double percentWeight = 0;
			if (percentWeightCount > 0) {
				percentWeight = round((100 / percentWeightCount), 2);
				if (domainExpertCount > 0) {
					domainExpert = domainExpert / domainExpertCount;
					domainExpert = (domainExpert * percentWeight) / 100;
				}
				if (investorCount > 0) {
					investor = investor / investorCount;
					investor = (investor * percentWeight) / 100;
				}
				if (successfulEntrepreneurCount > 0) {
					successfulEntrepreneur = successfulEntrepreneur / successfulEntrepreneurCount;
					successfulEntrepreneur = (successfulEntrepreneur * percentWeight) / 100;
				}
				if (incubationHeadCount > 0) {
					incubationHead = incubationHead / incubationHeadCount;
					incubationHead = (incubationHead * percentWeight) / 100;
				}
				if (missionDirectorCount > 0) {
					missionDirector = missionDirector / missionDirectorCount;
					missionDirector = (missionDirector * percentWeight) / 100;
				}
				if (financeCount > 0) {
					finance = finance / financeCount;
					finance = (finance * percentWeight) / 100;
				}
			}
			double newWeightedMean = round(domainExpert, 2) + round(investor, 2) + round(successfulEntrepreneur, 2)
					+ round(incubationHead, 2) + round(missionDirector, 2) + round(finance, 2);

			if (jurySize > 0) {
				avg = total / jurySize;
				double juryWeight = (jurySize * 0.1) + 0.5;
				double juryWeightedAvgScore = avg * juryWeight;
				StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
						.findByStartupidAndPanelroundsidAndActive(startupId, panelRoundId, true);
				if (startupPanelRoundModel != null) {
					startupPanelRoundModel.setWeightedmean(round(juryWeightedAvgScore, 2));
					startupPanelRoundModel.setWeightedmean2(round(newWeightedMean, 2));
					startupPanelRoundModel.setAvgscore(round(avg, 2));
					startupPanelRoundRepository.save(startupPanelRoundModel);
					regenerateRank(panelRoundId);
				}
			}
		}
	
	}

	public void regenerateRank(long panelRoundId) {

		boolean firstPanelRound = false;
		@SuppressWarnings("unused")
		boolean secondPanelRound = false;
		@SuppressWarnings("unused")
		boolean finalPanelRound = false;
		PanelRoundsModel panelRoundsModel = panelRoundsRepository.findByIdAndActive(panelRoundId, true);
		List<PanelRoundsModel> panelRoundList = panelRoundsRepository
				.findByPartneridAndActiveOrderById(panelRoundsModel.getPartnerid(), true);

		if (panelRoundList != null && panelRoundList.size() > 1) {
			Long lastPanelRoundId = panelRoundsRepository.getLastPanelRound(true, panelRoundsModel.getPartnerid());
			if (lastPanelRoundId != null && lastPanelRoundId == panelRoundId) {
				finalPanelRound = true;
			} else {
				Long firstPanelRoundId = panelRoundsRepository.getFirstPanelRound(true,
						panelRoundsModel.getPartnerid());
				if (firstPanelRoundId != null && firstPanelRoundId == panelRoundId) {
					firstPanelRound = true;
				} else {
					secondPanelRound = true;
				}
			}
		} else {
			firstPanelRound = true;
		}

		if (!firstPanelRound) {
			List<StartupPanelRoundModel> startupPanelRoundModelList = startupPanelRoundRepository
					.findByPanelroundsidAndActiveOrderByAvgscoreDesc(panelRoundId, true);
			int rank = 0;
			double avgscore = 0;
			if (startupPanelRoundModelList != null && startupPanelRoundModelList.size() > 0) {

				for (StartupPanelRoundModel startupPanelRoundModel : startupPanelRoundModelList) {
					if (avgscore != startupPanelRoundModel.getAvgscore()) {
						rank = rank + 1;
					}
					startupPanelRoundModel.setRank(rank);
					avgscore = startupPanelRoundModel.getAvgscore();
				}
				startupPanelRoundModelList = startupPanelRoundRepository.saveAll(startupPanelRoundModelList);
				activityUtil.startupPanelRoundActivitySaveList(startupPanelRoundModelList);
			}

			startupPanelRoundModelList = startupPanelRoundRepository
					.findByPanelroundsidAndActiveOrderByWeightedmean2Desc(panelRoundId, true);
			rank = 0;
			double weightedMean = 0;
			if (startupPanelRoundModelList != null && startupPanelRoundModelList.size() > 0) {

				for (StartupPanelRoundModel startupPanelRoundModel : startupPanelRoundModelList) {
					if (weightedMean != startupPanelRoundModel.getWeightedmean2()) {
						rank = rank + 1;
					}
					startupPanelRoundModel.setRank2(rank);
					weightedMean = startupPanelRoundModel.getWeightedmean2();
				}
				startupPanelRoundModelList = startupPanelRoundRepository.saveAll(startupPanelRoundModelList);
				activityUtil.startupPanelRoundActivitySaveList(startupPanelRoundModelList);

			}
		}
	}

	public static double round(double value, int places) {
		if (places < 0)
			throw new IllegalArgumentException();

		BigDecimal bd = BigDecimal.valueOf(value);
		bd = bd.setScale(places, RoundingMode.HALF_UP);
		return bd.doubleValue();
	}

	public ResponseEntity<ResponseDTO> startupAnswersSaveV2(StartupQuestionsListDTO startupQuestionsListDTO) {

		if (startupQuestionsListDTO.getStartupRounds() != null
				&& startupQuestionsListDTO.getStartupRounds().size() > 0) {
			StartupRoundsDTO startupRoundsDTO = startupQuestionsListDTO.getStartupRounds().get(0);
			StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
					.findByIdAndActive(startupRoundsDTO.getId(), true);

			// Save Score and remarks
			if (startupPanelRoundJuryModel != null) {
				startupPanelRoundJuryModel.setRemarks(startupRoundsDTO.getRemarks());
				startupPanelRoundJuryModel.setStatus(startupRoundsDTO.getStatus());
				startupPanelRoundJuryModel.setModifiedby(jwtTokenUtil.getUserName());
				startupPanelRoundJuryModel.setModifiedtimestamp(ZonedDateTime.now());
				startupPanelRoundJuryRepository.save(startupPanelRoundJuryModel);

				if (startupRoundsDTO.getStartupQuestions() != null
						&& startupRoundsDTO.getStartupQuestions().size() > 0) {

					List<StartupPanelRoundQuestionsJuryModel> startupPanelRoundQuestionsJuryModelList = new ArrayList<>();
					for (StartupQuestionsDTO startupQuestionsDTO : startupRoundsDTO.getStartupQuestions()) {
						StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
								.findByIdAndActive(startupQuestionsDTO.getId(), true);
						if (startupPanelRoundQuestionsJuryModel != null) {
							startupPanelRoundQuestionsJuryModel.setAnswer(startupQuestionsDTO.getAnswer());
							startupPanelRoundQuestionsJuryModel.setScore(startupQuestionsDTO.getScore());
							startupPanelRoundQuestionsJuryModel.setRemarks(startupQuestionsDTO.getRemarks());
							startupPanelRoundQuestionsJuryModel.setModifiedby(jwtTokenUtil.getUserName());
							startupPanelRoundQuestionsJuryModel.setModifiedtimestamp(ZonedDateTime.now());
							startupPanelRoundQuestionsJuryModelList.add(startupPanelRoundQuestionsJuryModel);
						}
					}
					startupPanelRoundQuestionsJuryModelList = startupPanelRoundQuestionsJuryRepository
							.saveAll(startupPanelRoundQuestionsJuryModelList);
					activityUtil
							.startupPanelRoundQuestionsJuryActivityListSave(startupPanelRoundQuestionsJuryModelList);
				}

				// Check Overall Recommended to BDD or Mentorship and promote startup
			} else {
				throw new TanfundException(ErrorEnum.INVALID_ID);
			}

			startupPartnerUtil.promoteScstStartupFromEvaluationRoundV2(startupPanelRoundJuryModel.getStartupid(),
					jwtTokenUtil.getUserName());
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}
}