package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.AdditionalInfoDTO;
import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.AnnualFilingsLast3YearsDTO;
import com.startuptn.tanfund.dto.AwardsDTO;
import com.startuptn.tanfund.dto.BusinessSpecificLicenseDTO;
import com.startuptn.tanfund.dto.ClarificationDetailsDTO;
import com.startuptn.tanfund.dto.ClarificationListDTO;
import com.startuptn.tanfund.dto.CompanyInsurancePolicyDTO;
import com.startuptn.tanfund.dto.CompanyMeetingsDTO;
import com.startuptn.tanfund.dto.CompanyRocFiledDTO;
import com.startuptn.tanfund.dto.CompanyStatutoryRegisterDTO;
import com.startuptn.tanfund.dto.ExistingAuditorAppointmentDTO;
import com.startuptn.tanfund.dto.LeaseRentalAgreementsDTO;
import com.startuptn.tanfund.dto.PanelRoundJuryDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupAllDetailsDTO;
import com.startuptn.tanfund.dto.StartupBusinessCustomerDTO;
import com.startuptn.tanfund.dto.StartupCompetitorsDTO;
import com.startuptn.tanfund.dto.StartupDinDTO;
import com.startuptn.tanfund.dto.StartupDocumentsDTO;
import com.startuptn.tanfund.dto.StartupFundUtilisationDTO;
import com.startuptn.tanfund.dto.StartupOrganizationChartDTO;
import com.startuptn.tanfund.dto.StartupPartnerGetDTO;
import com.startuptn.tanfund.dto.StartupPartnersGetDTO;
import com.startuptn.tanfund.dto.StartupPatentsDTO;
import com.startuptn.tanfund.dto.StartupSCSTProgressStatusDTO;
import com.startuptn.tanfund.dto.StartupUpdateDTO;
import com.startuptn.tanfund.dto.VendorDTO;
import com.startuptn.tanfund.dto.startup.CompanyInvestmentsOrLoanDTO;
import com.startuptn.tanfund.dto.startup.ComplaintsAndLitigationDTO;
import com.startuptn.tanfund.dto.startup.DetailsOfBorrowingsDTO;
import com.startuptn.tanfund.dto.startup.ImmovablePropertiesDTO;
import com.startuptn.tanfund.dto.startup.IntellectualPropertyDTO;
import com.startuptn.tanfund.dto.startup.MaterialAgreementsDTO;
import com.startuptn.tanfund.dto.startup.RelatedPartyTransactionsDTO;
import com.startuptn.tanfund.dto.startup.RemunerationPaidToDirectorsDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.dto.startup.StartupApplicationDTO;
import com.startuptn.tanfund.dto.startup.StartupBranchesDTO;
import com.startuptn.tanfund.dto.startup.StartupBusinessStrategyDTO;
import com.startuptn.tanfund.dto.startup.StartupDeclarationDTO;
import com.startuptn.tanfund.dto.startup.StartupDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupDirectorsIntCompaniesDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.dto.startup.StartupFundDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundHistoryDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingAndFinancialsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingProgramsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingUtilisationDTO;
import com.startuptn.tanfund.dto.startup.StartupIncubationAccProgramDTO;
import com.startuptn.tanfund.dto.startup.StartupLabourLawDTO;
import com.startuptn.tanfund.dto.startup.StartupLddDetailsOneDTO;
import com.startuptn.tanfund.dto.startup.StartupLddDetailsTwoDTO;
import com.startuptn.tanfund.dto.startup.StartupMarketCompetitorsDTO;
import com.startuptn.tanfund.dto.startup.StartupPolicyDTO;
import com.startuptn.tanfund.dto.startup.StartupProductAndMarketDTO;
import com.startuptn.tanfund.dto.startup.StartupProductsDTO;
import com.startuptn.tanfund.dto.startup.StartupShareHoldPatternDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportOrganisationDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportingDocDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionAndAchievementDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionsDTO;
import com.startuptn.tanfund.entitymodel.AdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.AnnualFilingsLast3YearsModel;
import com.startuptn.tanfund.entitymodel.AwardsModel;
import com.startuptn.tanfund.entitymodel.BddConfigModel;
import com.startuptn.tanfund.entitymodel.BusinessSpecificLicenseModel;
import com.startuptn.tanfund.entitymodel.CPAdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.CompanyInsurancePolicyModel;
import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanModel;
import com.startuptn.tanfund.entitymodel.CompanyMeetingsModel;
import com.startuptn.tanfund.entitymodel.CompanyRocFiledModel;
import com.startuptn.tanfund.entitymodel.CompanyStatutoryRegisterModel;
import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationModel;
import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsModel;
import com.startuptn.tanfund.entitymodel.EmailLogModel;
import com.startuptn.tanfund.entitymodel.ExistingAuditorAppointmentModel;
import com.startuptn.tanfund.entitymodel.FddConfigModel;
import com.startuptn.tanfund.entitymodel.ImmovablePropertyModel;
import com.startuptn.tanfund.entitymodel.IntellectualPropertyModel;
import com.startuptn.tanfund.entitymodel.InvestmentCPDocumentsModel;
import com.startuptn.tanfund.entitymodel.InvestmentCSDocumentsModel;
import com.startuptn.tanfund.entitymodel.LddConfigModel;
import com.startuptn.tanfund.entitymodel.LeaseRentalAgreementsModel;
import com.startuptn.tanfund.entitymodel.MaterialAgreementsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsModel;
import com.startuptn.tanfund.entitymodel.PartnerHubMappingModel;
import com.startuptn.tanfund.entitymodel.PartnerJuryModel;
import com.startuptn.tanfund.entitymodel.RelatedPartyTransactionsModel;
import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsModel;
import com.startuptn.tanfund.entitymodel.ScheduledJobLogModel;
import com.startuptn.tanfund.entitymodel.StartupAdvisoriesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBddModel;
import com.startuptn.tanfund.entitymodel.StartupBorrowingsModel;
import com.startuptn.tanfund.entitymodel.StartupBranchesModel;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerModel;
import com.startuptn.tanfund.entitymodel.StartupCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupDinDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupDirecIntCompaniesModel;
import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupFddModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupFundUtilizationModel;
import com.startuptn.tanfund.entitymodel.StartupFundingProgramsModel;
import com.startuptn.tanfund.entitymodel.StartupInsurancePoliciesModel;
import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupLabourLawModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupLddModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationChartModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.StartupPolicyModel;
import com.startuptn.tanfund.entitymodel.StartupProductsModel;
import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupTractionsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.entitymodel.VendorModel;
import com.startuptn.tanfund.entitymodel.WorkflowActivityModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupPriorityDocuments;
import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.AdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.AnnualFilingsLast3YearsRepository;
import com.startuptn.tanfund.repository.AwardsRepository;
import com.startuptn.tanfund.repository.BddConfigRepository;
import com.startuptn.tanfund.repository.BusinessSpecificLicenseRepository;
import com.startuptn.tanfund.repository.CPAdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.CompanyInsurancePolicyRepository;
import com.startuptn.tanfund.repository.CompanyInvestmentsOrLoanRepository;
import com.startuptn.tanfund.repository.CompanyMeetingsRepository;
import com.startuptn.tanfund.repository.CompanyRocFiledRepository;
import com.startuptn.tanfund.repository.CompanyStatutoryRegisterRepository;
import com.startuptn.tanfund.repository.ComplaintsAndLitigationRepository;
import com.startuptn.tanfund.repository.DetailsOfBorrowingsRepository;
import com.startuptn.tanfund.repository.EmailLogRepository;
import com.startuptn.tanfund.repository.ExistingAuditorAppointmentRepository;
import com.startuptn.tanfund.repository.FddConfigRepository;
import com.startuptn.tanfund.repository.ImmovablePropertyRepository;
import com.startuptn.tanfund.repository.IntellectualPropertyRepository;
import com.startuptn.tanfund.repository.InvestmentCPDocumentsRepository;
import com.startuptn.tanfund.repository.InvestmentCSDocumentsRepository;
import com.startuptn.tanfund.repository.LddConfigRepository;
import com.startuptn.tanfund.repository.LeaseRentalAgreementsRepository;
import com.startuptn.tanfund.repository.MaterialAgreementsRepository;
import com.startuptn.tanfund.repository.PanelRoundJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.PartnerHubMappingRespository;
import com.startuptn.tanfund.repository.PartnerJuryRepository;
import com.startuptn.tanfund.repository.RelatedPartyTransactionsRepository;
import com.startuptn.tanfund.repository.RemunerationDirectorsRepository;
import com.startuptn.tanfund.repository.ScheduledJobLogRepository;
import com.startuptn.tanfund.repository.ShareHoldingPatternsRepository;
import com.startuptn.tanfund.repository.StartupAdvisoriesRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBddRepository;
import com.startuptn.tanfund.repository.StartupBorrowingsRepository;
import com.startuptn.tanfund.repository.StartupBranchesRepository;
import com.startuptn.tanfund.repository.StartupBusinessCustomerRepository;
import com.startuptn.tanfund.repository.StartupCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupCustomerTestimonialRepository;
import com.startuptn.tanfund.repository.StartupDinDetailsRepository;
import com.startuptn.tanfund.repository.StartupDirecIntCompaniesRepository;
import com.startuptn.tanfund.repository.StartupDirectorsIntCompaniesRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupFddDetailsRepository;
import com.startuptn.tanfund.repository.StartupFddRepository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupFundDetailsRepository;
import com.startuptn.tanfund.repository.StartupFundHistoryRepository;
import com.startuptn.tanfund.repository.StartupFundUtilizationRepository;
import com.startuptn.tanfund.repository.StartupFundingProgramsRepository;
import com.startuptn.tanfund.repository.StartupInsurancePoliciesRepository;
import com.startuptn.tanfund.repository.StartupJuryRepository;
import com.startuptn.tanfund.repository.StartupLabourLawRepository;
import com.startuptn.tanfund.repository.StartupLddDetailsRepository;
import com.startuptn.tanfund.repository.StartupLddRepository;
import com.startuptn.tanfund.repository.StartupMarketCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupOrganizationChartRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupPatentsRepository;
import com.startuptn.tanfund.repository.StartupPolicyRepository;
import com.startuptn.tanfund.repository.StartupPriorityDocumentsRepository;
import com.startuptn.tanfund.repository.StartupProductsRepository;
import com.startuptn.tanfund.repository.StartupShareHoldingPatternRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryDetailsRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.StartupSupportOrganisationRepository;
import com.startuptn.tanfund.repository.StartupTeamDetailsRepository;
import com.startuptn.tanfund.repository.StartupTractionsRepository;
import com.startuptn.tanfund.repository.UserProfileRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.VendorRepository;
import com.startuptn.tanfund.repository.WorkflowActivityRepository;
import com.startuptn.tanfund.repository.tanseed.StartupApplicationTanseedRepository;
import com.startuptn.tanfund.service.StartupService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.ActivityUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.EmailUtilV2;
import com.startuptn.tanfund.util.GeneralConfigUtil;
import com.startuptn.tanfund.util.StartupPartnerUtil;

@Service
@EnableAsync
public class StartupServiceImpl implements StartupService {

	@Autowired
	private StartupProductsRepository startupProductsRepository;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private BddConfigRepository bddConfigRepository;

	@Autowired
	private FddConfigRepository fddConfigRepository;

	@Autowired
	private StartupMarketCompetitorsRepository startupMarketCompetitorsRepository;

	@Autowired
	private StartupFddRepository startupFddRepository;

	@Autowired
	private LddConfigRepository lddConfigRepository;

	@Autowired
	private StartupLddRepository startupLddRepository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private StartupAdvisoriesRepository startupAdvisoriesRepository;

	@Autowired
	private StartupFundDetailsRepository startupFundDetailsRepository;

	@Autowired
	private StartupTractionsRepository startupTractionsRepository;

	@Autowired
	private WorkflowActivityRepository workflowActivityRepository;

	@Autowired
	private StartupFundHistoryRepository startupFundHistoryRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

	@Autowired
	private StartupFundingProgramsRepository startupFundingProgramsRepository;

	@Autowired
	private StartupSupportOrganisationRepository startupSupportOrganisationRepository;

	@Autowired
	private StartupCustomerTestimonialRepository startupCustomerTestimonialRepository;

	@Autowired
	private StartupBddRepository startupBddRepository;

	@Autowired
	private StartupPartnerUtil startupPartnerUtil;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private GeneralConfigUtil generalConfigUtil;

	@Autowired
	private EmailLogRepository emailLogRepository;

	@Autowired
	private ScheduledJobLogRepository scheduledJobLogRepository;

	@Autowired
	private ActivityUtil activityUtil;

	@Autowired
	private AdditionalInforHistoryRepository additionalInforHistoryRepository;

	@Autowired
	private StartupFundUtilizationRepository startupFundUtilizationRepository;

	@Autowired
	private StartupCompetitorsRepository startupCompetitorsRepository;

	@Autowired
	private StartupPatentsRepository startupPatentsRepository;

	@Autowired
	private StartupTeamDetailsRepository startupTeamDetailsRepository;

	@Autowired
	private PartnerJuryRepository partnerJuryRepository;

	@Autowired
	private StartupBusinessCustomerRepository startupBusinessCustomerRepository;

	@Autowired
	private AwardsRepository awardsRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private VendorRepository vendorRepository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private StartupDinDetailsRepository startupDinDetailsRepository;

	@Autowired
	private StartupLddDetailsRepository startupLddDetailsRepository;

	@Autowired
	private StartupDirecIntCompaniesRepository startupDirecIntCompaniesRepository;

	@Autowired
	private StartupShareHoldingPatternRepository startupShareHoldingPatternRepository;

	@Autowired
	private StartupBorrowingsRepository startupBorrowingsRepository;

	@Autowired
	private StartupInsurancePoliciesRepository startupInsurancePoliciesRepository;

	@Autowired
	private StartupPriorityDocumentsRepository fDDPriorityDocumentsRepository;

	@Autowired
	private ShareHoldingPatternsRepository shareHoldingPatternsRepository;

	@Autowired
	private StartupDirectorsIntCompaniesRepository startupDirectorsIntCompaniesRepository;

	@Autowired
	private RemunerationDirectorsRepository remunerationDirectorsRepository;

	@Autowired
	private RelatedPartyTransactionsRepository relatedPartyTransactionsRepository;

	@Autowired
	private CompanyInvestmentsOrLoanRepository companyInvestmentsOrLoanRepository;

	@Autowired
	private DetailsOfBorrowingsRepository detailsOfBorrowingsRepository;

	@Autowired
	private MaterialAgreementsRepository materialAgreementsRepository;

	@Autowired
	private ComplaintsAndLitigationRepository complaintsAndLitigationRepository;

	@Autowired
	private ImmovablePropertyRepository immovablePropertyRepository;

	@Autowired
	private IntellectualPropertyRepository intellectualPropertyRepository;

	@Autowired
	private StartupLabourLawRepository startupLabourLawRepository;

	@Autowired
	private StartupPolicyRepository startupPolicyRepository;

	@Autowired
	private StartupBranchesRepository startupBranchesRepository;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private StartupOrganizationChartRepository startupOrganizationChartRepository;

	@Autowired
	private StartupFddDetailsRepository startupFddDetailsRepository;

	@Autowired
	private StartupStatusHistoryDetailsRepository startupStatusHistoryDetailsRepository;

	@Autowired
	private PartnerHubMappingRespository partnerHubMappingRespository;

//	@Autowired
//	private PartnerHubParentMappingRespository partnerHubParentMappingRespository;

	@Autowired
	private StartupPanelRoundQuestionsJuryRepository startupPanelRoundQuestionsJuryRepository;

	@Autowired
	private PanelRoundQuestionsJuryRepository panelRoundQuestionsJuryRepository;

	@Autowired
	private PanelRoundJuryRepository panelRoundJuryRepository;

	@Autowired
	private StartupJuryRepository startupJuryRepository;

	@Autowired
	private StartupPanelRoundQuestionsRepository startupPanelRoundQuestionsRepository;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private PanelRoundQuestionsRepository panelRoundQuestionsRepository;

	@Autowired
	private LeaseRentalAgreementsRepository leaseRentalAgreementsRepository;

	@Autowired
	private BusinessSpecificLicenseRepository businessSpecificLicenseRepository;

	@Autowired
	private CPAdditionalInforHistoryRepository cpAdditionalInforHistoryRepository;

	@Autowired
	private CompanyInsurancePolicyRepository companyInsurancePolicyRepository;

	@Autowired
	private CompanyStatutoryRegisterRepository companyStatutoryRegisterRepository;

	@Autowired
	private CompanyRocFiledRepository companyRocFiledRepository;

	@Autowired
	private CompanyMeetingsRepository companyMeetingsRepository;

	@Autowired
	private ExistingAuditorAppointmentRepository existingAuditorAppointmentRepository;

	@Autowired
	private AnnualFilingsLast3YearsRepository annualFilingsLast3YearsRepository;

	@Autowired
	private InvestmentCPDocumentsRepository investmentCPDocumentsRepository;

	@Autowired
	private InvestmentCSDocumentsRepository investmentCSDocumentsRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ResponseEntity<ResponseDTO> startupDetailsSave(StartupDetailsDTO startupDetailsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (!userModel.getPhone().equals(startupDetailsDTO.getStartupPhone())
				|| !userModel.getName().equals(startupDetailsDTO.getStartupName())) {
			userModel.setPhone(startupDetailsDTO.getStartupPhone());
			userModel.setName(startupDetailsDTO.getStartupName());
			userRepository.save(userModel);
		}
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		String startupLogoFileName = "";
		if (startupDetailsDTO.getStartupLogo() != null && startupDetailsDTO.getStartupLogo() instanceof byte[]
				&& startupDetailsDTO.getStartupLogo().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getStartupLogo(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getStartupLogo());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getStartupLogoName().isEmpty()
						|| !startupDetailsDTO.getStartupLogoName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getStartupLogoName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					startupLogoFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (startupLogoFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getStartuplogoname() != null
								&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getStartuplogoname(),
										startupApplicationModel.getStartuplogoname(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getStartuplogoname());
							}
						}
					}
				}
			} else {
				startupLogoFileName = startupApplicationModel.getStartuplogoname();
			}
		}

		String incorpCertFileName = "";
		if (startupDetailsDTO.getInCorpCertificate() != null
				&& startupDetailsDTO.getInCorpCertificate() instanceof byte[]
				&& startupDetailsDTO.getInCorpCertificate().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getInCorpCertificate(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getInCorpCertificate());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getInCorpCertificateName().isEmpty()
						|| !startupDetailsDTO.getInCorpCertificateName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getInCorpCertificateName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					incorpCertFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (incorpCertFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getIncorpcertificatename() != null
								&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getIncorpcertificatename(),
										startupApplicationModel.getIncorpcertificatename(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getIncorpcertificatename());
							}
						}
					}
				}
			} else {
				incorpCertFileName = startupApplicationModel.getIncorpcertificatename();
			}
		}

		String dpiItCertFileName = "";
		if (startupDetailsDTO.getDpiitCertificate() != null && startupDetailsDTO.getDpiitCertificate() instanceof byte[]
				&& startupDetailsDTO.getDpiitCertificate().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getDpiitCertificate(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getDpiitCertificate());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getDpiitCertificateName().isEmpty()
						|| !startupDetailsDTO.getDpiitCertificateName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getDpiitCertificateName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					dpiItCertFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (dpiItCertFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getDpiitcertificatename() != null
								&& !startupApplicationModel.getDpiitcertificatename().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getDpiitcertificatename(),
										startupApplicationModel.getDpiitcertificatename(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getDpiitcertificatename());
							}
						}
					}
				}
			} else {
				dpiItCertFileName = startupApplicationModel.getDpiitcertificatename();
			}
		}

		String moaAndAoaCertificateName = "";
		if (startupDetailsDTO.getMoaDoc() != null && startupDetailsDTO.getMoaDoc() instanceof byte[]
				&& startupDetailsDTO.getMoaDoc().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getMoaDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getMoaDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getMoaDocName().isEmpty() || !startupDetailsDTO.getMoaDocName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getMoaDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					moaAndAoaCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (moaAndAoaCertificateName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getMoadocname() != null
								&& !startupApplicationModel.getMoadocname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getMoadocname(),
										startupApplicationModel.getMoadocname(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getMoadocname());
							}
						}
					}
				}
			} else {
				moaAndAoaCertificateName = startupApplicationModel.getMoadocname();
			}
		}

		String udayamCertificateName = "";
		if (startupDetailsDTO.getUdayamCertificate() != null
				&& startupDetailsDTO.getUdayamCertificate() instanceof byte[]
				&& startupDetailsDTO.getUdayamCertificate().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getUdayamCertificate(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getUdayamCertificate());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getUdayamCertificateName().isEmpty()
						|| !startupDetailsDTO.getUdayamCertificateName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getUdayamCertificateName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					udayamCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (udayamCertificateName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getUdayamcertificatename() != null
								&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getUdayamcertificatename(),
										startupApplicationModel.getUdayamcertificatename(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getUdayamcertificatename());
							}
						}
					}
				}
			} else {
				udayamCertificateName = startupApplicationModel.getUdayamcertificatename();
			}
		}

		String partnershipDeedName = "";
		if (startupDetailsDTO.getPartnershipDeed() != null && startupDetailsDTO.getPartnershipDeed() instanceof byte[]
				&& startupDetailsDTO.getPartnershipDeed().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getPartnershipDeed(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getPartnershipDeed());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getPartnershipDeedName().isEmpty()
						|| !startupDetailsDTO.getPartnershipDeedName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getPartnershipDeedName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					partnershipDeedName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (partnershipDeedName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getPartnershipdeedname() != null
								&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getPartnershipdeedname(),
										startupApplicationModel.getPartnershipdeedname(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getPartnershipdeedname());
							}
						}
					}
				}
			} else {
				partnershipDeedName = startupApplicationModel.getPartnershipdeedname();
			}
		}

		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder()
					.id(startupApplicationModel != null ? startupApplicationModel.getId() : 0).userid(userModel.getId())
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).startuplogoname(startupLogoFileName)
					.entitytype(startupDetailsDTO.getEntityType())
					.entitytypeother(startupDetailsDTO.getEntityTypeOther())
					.incorporateddate(startupDetailsDTO.getIncorporatedDate()).incorpcertificatename(incorpCertFileName)
					.sector(startupDetailsDTO.getSector()).website(startupDetailsDTO.getWebsite())
					.linkedin(startupDetailsDTO.getLinkedIn()).country(startupDetailsDTO.getCountry())
					.state(startupDetailsDTO.getState()).city(startupDetailsDTO.getCity())
					.startupstage(startupDetailsDTO.getStartupStage()).edit(true)
					.briefproposedsolution(startupDetailsDTO.getBriefProposedSolution())
					.briefproblemstatement(startupDetailsDTO.getBriefProblemStatement())
					.briefstartupdescription(startupDetailsDTO.getBriefStartupDescription())
					.startupcategory(startupDetailsDTO.getStartupCategory()).pincode(startupDetailsDTO.getPincode())
					.dpiitregistered(startupDetailsDTO.getDpiitRegistered()).address(startupDetailsDTO.getAddress())
					.dpiitregnumber(startupDetailsDTO.getDpiitRegNumber()).dpiitcertificatename(dpiItCertFileName)
					.certificatenumber(startupDetailsDTO.getCertificateNumber())
					.uniquedesc(startupDetailsDTO.getUniqueDesc()).fundprojection(startupDetailsDTO.getFundProjection())
					.tanseedcohort(startupDetailsDTO.isTanseedCohort())
					.tanseedcohortdata(startupDetailsDTO.getTanseedCohortData())
					.supportrequired(startupDetailsDTO.getSupportRequired())
					.furthersupport(startupDetailsDTO.getFurtherSupport()).moadocname(startupDetailsDTO.getMoaDocName())
					.moadocname(moaAndAoaCertificateName).udayamcertificatename(udayamCertificateName)
					.partnershipdeedname(startupDetailsDTO.getPartnershipDeedName())
					.partnershipdeedname(partnershipDeedName).pannumber(startupDetailsDTO.getPanNumber())
					.currentgrowthstage(startupDetailsDTO.getCurrentgrowthStage())
					.companyregisteredname(startupDetailsDTO.getCompanyRegisteredName()).build();
		} else {

			activityUtil.startupApplicationActivitySave(startupApplicationModel);

			startupApplicationModel.setStartuplogoname(startupLogoFileName);
			startupApplicationModel.setEntitytype(startupDetailsDTO.getEntityType());
			startupApplicationModel.setEntitytypeother(startupDetailsDTO.getEntityTypeOther());
			startupApplicationModel.setIncorporateddate(startupDetailsDTO.getIncorporatedDate());
			startupApplicationModel.setIncorpcertificatename(incorpCertFileName);
			startupApplicationModel.setSector(startupDetailsDTO.getSector());
			startupApplicationModel.setWebsite(startupDetailsDTO.getWebsite());
			startupApplicationModel.setLinkedin(startupDetailsDTO.getLinkedIn());
			startupApplicationModel.setCountry(startupDetailsDTO.getCountry());
			startupApplicationModel.setState(startupDetailsDTO.getState());
			startupApplicationModel.setCity(startupDetailsDTO.getCity());
			startupApplicationModel.setStartupstage(startupDetailsDTO.getStartupStage());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setBriefproposedsolution(startupDetailsDTO.getBriefProposedSolution());
			startupApplicationModel.setBriefproblemstatement(startupDetailsDTO.getBriefProblemStatement());
			startupApplicationModel.setBriefstartupdescription(startupDetailsDTO.getBriefStartupDescription());
			startupApplicationModel.setStartupcategory(startupDetailsDTO.getStartupCategory());
			startupApplicationModel.setDpiitregistered(startupDetailsDTO.getDpiitRegistered());
			startupApplicationModel.setDpiitregnumber(startupDetailsDTO.getDpiitRegNumber());
			startupApplicationModel.setUniqueness(startupDetailsDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupDetailsDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupDetailsDTO.getUtilizationDesc());
			startupApplicationModel.setAddress(startupDetailsDTO.getAddress());
			startupApplicationModel.setPincode(startupDetailsDTO.getPincode());
			startupApplicationModel.setCertificatenumber(startupDetailsDTO.getCertificateNumber());
			startupApplicationModel.setDpiitcertificatename(dpiItCertFileName);
			startupApplicationModel.setUniquedesc(startupDetailsDTO.getUniqueDesc());
			startupApplicationModel.setFundprojection(startupDetailsDTO.getFundProjection());
			startupApplicationModel.setTanseedcohort(startupDetailsDTO.isTanseedCohort());
			startupApplicationModel.setTanseedcohortdata(startupDetailsDTO.getTanseedCohortData());
			startupApplicationModel.setSupportrequired(startupDetailsDTO.getSupportRequired());
			startupApplicationModel.setFurthersupport(startupDetailsDTO.getFurtherSupport());
			startupApplicationModel.setCurrentgrowthstage(startupDetailsDTO.getCurrentgrowthStage());
			startupApplicationModel.setMoadocname(moaAndAoaCertificateName);
			startupApplicationModel.setPartnershipdeedname(partnershipDeedName);
			startupApplicationModel.setUdayamcertificatename(udayamCertificateName);
			startupApplicationModel.setPannumber(startupDetailsDTO.getPanNumber());
			startupApplicationModel.setCompanyregisteredname(startupDetailsDTO.getCompanyRegisteredName());
		}
		startupApplicationRepository.save(startupApplicationModel);

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Application Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> fundingAndFinancialsSave(
			StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		String pitchDeckName = "";
		if (startupApplicationModel != null && startupFundingAndFinancialsDTO.getPitchDeck() != null
				&& startupFundingAndFinancialsDTO.getPitchDeck() instanceof byte[]
				&& startupFundingAndFinancialsDTO.getPitchDeck().length > 0) {

			if (!Arrays.equals(startupFundingAndFinancialsDTO.getPitchDeck(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupFundingAndFinancialsDTO.getPitchDeck());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupFundingAndFinancialsDTO.getPitchDeckName() != null) {
					if (startupFundingAndFinancialsDTO.getPitchDeckName().isEmpty()
							|| !startupFundingAndFinancialsDTO.getPitchDeckName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupFundingAndFinancialsDTO.getPitchDeckName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					pitchDeckName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (pitchDeckName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getPitchdeckname() != null
							&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getPitchdeckname(),
									startupApplicationModel.getPitchdeckname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getPitchdeckname());
						}
					}
				}
			} else {
				pitchDeckName = startupApplicationModel.getPitchdeckname();
			}
		}

		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId())
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).tentativevaluation(startupFundingAndFinancialsDTO.getTentativeValuation())
					.prefinvestortype(startupFundingAndFinancialsDTO.getPreferredInvestorType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getPreferredInvestorType())
							: null)
					.investticketsize(startupFundingAndFinancialsDTO.getInvestTicketSize())
					.investmentinstrumenttype(startupFundingAndFinancialsDTO.getInvestmentInstrumentType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getInvestmentInstrumentType())
							: null)
					.revenueturnover(startupFundingAndFinancialsDTO.getRevenueTurnover())
					.revenustage(startupFundingAndFinancialsDTO.getRevenueStage())
					.annualrevenue(startupFundingAndFinancialsDTO.getAnnualRevenue())
					.monthlyburnrate(startupFundingAndFinancialsDTO.getMonthlyBurnRate())
					.totalfundsraised(startupFundingAndFinancialsDTO.getTotalFundsRaised()).edit(true)
					.pitchdeckname(pitchDeckName).uniqueness(startupFundingAndFinancialsDTO.getUniqueness())
					.expectedfunding(startupFundingAndFinancialsDTO.getExpectedFunding())
					.roundsfinancing(startupFundingAndFinancialsDTO.getRoundsfinancing() != null
							? String.join("#", startupFundingAndFinancialsDTO.getRoundsfinancing())
							: null)
					.partofaccprog(startupFundingAndFinancialsDTO.isPartofAccProg())
					.accprogname(startupFundingAndFinancialsDTO.getAccProgName())
					.fundAmount(startupFundingAndFinancialsDTO.getFundAmount())
					.utilizationdesc(startupFundingAndFinancialsDTO.getUtilizationDesc())
					.currentgrowthstage(startupFundingAndFinancialsDTO.getCurrentGrowthStage()).build();
		} else {
			startupApplicationModel.setRevenueturnover(startupFundingAndFinancialsDTO.getRevenueTurnover());
			startupApplicationModel.setTentativevaluation(startupFundingAndFinancialsDTO.getTentativeValuation());
			startupApplicationModel
					.setPrefinvestortype(startupFundingAndFinancialsDTO.getPreferredInvestorType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getPreferredInvestorType())
							: null);
			startupApplicationModel.setInvestticketsize(startupFundingAndFinancialsDTO.getInvestTicketSize());
			startupApplicationModel
					.setInvestmentinstrumenttype(startupFundingAndFinancialsDTO.getInvestmentInstrumentType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getInvestmentInstrumentType())
							: null);
			startupApplicationModel.setRoundsfinancing(startupFundingAndFinancialsDTO.getRoundsfinancing() != null
					? String.join("#", startupFundingAndFinancialsDTO.getRoundsfinancing())
					: null);
			startupApplicationModel.setRevenustage(startupFundingAndFinancialsDTO.getRevenueStage());
			startupApplicationModel.setAnnualrevenue(startupFundingAndFinancialsDTO.getAnnualRevenue());
			startupApplicationModel.setMonthlyburnrate(startupFundingAndFinancialsDTO.getMonthlyBurnRate());
			startupApplicationModel.setTotalfundsraised(startupFundingAndFinancialsDTO.getTotalFundsRaised());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setUniqueness(startupFundingAndFinancialsDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupFundingAndFinancialsDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupFundingAndFinancialsDTO.getUtilizationDesc());
			startupApplicationModel.setPitchdeckname(pitchDeckName);
			startupApplicationModel.setPartofaccprog(startupFundingAndFinancialsDTO.isPartofAccProg());
			startupApplicationModel.setAccprogname(startupFundingAndFinancialsDTO.getAccProgName());
			startupApplicationModel.setFundAmount(startupFundingAndFinancialsDTO.getFundAmount());
			startupApplicationModel.setCurrentgrowthstage(startupFundingAndFinancialsDTO.getCurrentGrowthStage());
		}
		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		if (startupFundingAndFinancialsDTO.getStartupFundingPrograms() != null
				&& startupFundingAndFinancialsDTO.getStartupFundingPrograms().size() > 0) {

			List<StartupFundingProgramsModel> startupFundingProgramsModelList = new ArrayList<StartupFundingProgramsModel>();
			for (StartupFundingProgramsDTO startupFundingProgramsDTO : startupFundingAndFinancialsDTO
					.getStartupFundingPrograms()) {

				StartupFundingProgramsModel startupFundingProgramsModel = StartupFundingProgramsModel.builder()
						.startupapplicationid(startupApplicationModel.getId()).id(startupFundingProgramsDTO.getId())
						.type(startupFundingProgramsDTO.getType()).partner(startupFundingProgramsDTO.getPartner())
						.active(true).program(startupFundingProgramsDTO.getProgram()).build();
				startupFundingProgramsModelList.add(startupFundingProgramsModel);
			}
			List<StartupFundingProgramsModel> existingStartupFundingProgramsModelList = startupFundingProgramsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupFundingProgramsActivitySave(existingStartupFundingProgramsModelList);

			startupFundingProgramsRepository.saveAll(startupFundingProgramsModelList);

			ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
			DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
			WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
					.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
					.activity("Funding and Financial Details Updated by " + userModel.getName()).createdtimestamp(zdt)
					.build();
			workflowActivityRepository.save(workflowActivityModel);
		}

		if (startupFundingAndFinancialsDTO.getFundHistory() != null
				&& startupFundingAndFinancialsDTO.getFundHistory().size() > 0) {

			List<StartupFundHistoryModel> startupFundHistoryModelList = new ArrayList<StartupFundHistoryModel>();
			for (StartupFundHistoryDTO startupFundHistoryDTO : startupFundingAndFinancialsDTO.getFundHistory()) {

				StartupFundHistoryModel startupFundHistoryModel = StartupFundHistoryModel.builder()
						.startupapplicationid(startupApplicationModel.getId()).id(startupFundHistoryDTO.getId())
						.active(true).fundraised(startupFundHistoryDTO.getFundRaised())
						.instrumenttype(startupFundHistoryDTO.getInstrumentType())
						.organisationname(startupFundHistoryDTO.getOrganisationName())
						.remarks(startupFundHistoryDTO.getRemarks())
						.externalfunding(startupFundHistoryDTO.getExternalFunding()).build();
				startupFundHistoryModelList.add(startupFundHistoryModel);
			}
			List<StartupFundHistoryModel> existingStartupFundHistoryModelList = startupFundHistoryRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupFundHistoryActivitySave(existingStartupFundHistoryModelList);

			startupFundHistoryRepository.saveAll(startupFundHistoryModelList);
		}

		// save fund utilization

		if (startupFundingAndFinancialsDTO.getStartupfundutilization() != null
				&& !startupFundingAndFinancialsDTO.getStartupfundutilization().isEmpty()) {

			List<StartupFundUtilizationModel> startupFundUtilizationModelList = new ArrayList<>();
			for (StartupFundUtilisationDTO startupFundUtilizationDTO : startupFundingAndFinancialsDTO
					.getStartupfundutilization()) {
				StartupFundUtilizationModel startupFundUtilizationModel = StartupFundUtilizationModel.builder()
						.id(startupFundUtilizationDTO.getId()).startupapplicationid(startupApplicationModel.getId())
						.expenses(startupFundUtilizationDTO.getExpenses()).amount(startupFundUtilizationDTO.getAmount())
						.active(true).createdby(userModel.getName()).createdtime(ZonedDateTime.now()).build();
				startupFundUtilizationModelList.add(startupFundUtilizationModel);
			}
			startupFundUtilizationRepository.saveAll(startupFundUtilizationModelList);
			activityUtil.startupFundUtilizationSave(startupFundUtilizationModelList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> teamSave(StartupTeamDTO startupTeamDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).active(true)
					.currentemployeepresent(startupTeamDTO.getCurrentEmployeePresent())
					.holdingsharegt50(startupTeamDTO.getHoldingSharegt50())
					.teammemebers(startupTeamDTO.getTeamMemebers()).build();
		} else {
			startupApplicationModel.setCurrentemployeepresent(startupTeamDTO.getCurrentEmployeePresent());
			startupApplicationModel.setTeammemebers(startupTeamDTO.getTeamMemebers());
			startupApplicationModel.setHoldingsharegt50(startupTeamDTO.getHoldingSharegt50());
		}

		if (startupTeamDTO.getEmployeeRoles() != null && startupTeamDTO.getEmployeeRoles().size() > 0) {
			startupApplicationModel.setEmployeeroles(
					startupTeamDTO.getEmployeeRoles() != null ? String.join(",", startupTeamDTO.getEmployeeRoles())
							: null);
		}
		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		if (startupTeamDTO.getStartupFounders() != null && startupTeamDTO.getStartupFounders().size() > 0) {

			boolean uniqueEmails = startupTeamDTO.getStartupFounders().stream().map(StartupFoundersDTO::getEmail)
					.distinct().count() == startupTeamDTO.getStartupFounders().size();

			if (!uniqueEmails) {
				List<String> brief = startupTeamDTO.getStartupFounders().stream().map(StartupFoundersDTO::getBrief)
						.filter(Objects::nonNull).filter(str -> !str.isEmpty()).collect(Collectors.toList());
				if (brief == null || brief.size() == 0) {
					throw new TanfundException("Email cannot be the same");
				}
			}

			long sumOfShareHoldingPercent = startupTeamDTO.getStartupFounders().stream()
					.map(StartupFoundersDTO::getCumulativePercent).filter(Objects::nonNull)
					.filter(s -> !s.trim().isEmpty()).mapToLong(s -> {
						try {
							return Long.parseLong(s.trim());
						} catch (NumberFormatException e) {
							return 0L;
						}
					}).sum();

			if (sumOfShareHoldingPercent > 100) {
				throw new TanfundException("SCST Founders cumulative percentage cannot exceed 100");
			}

			List<String> panNumbers = startupTeamDTO.getStartupFounders().stream().map(StartupFoundersDTO::getPanNumber)
					.filter(Objects::nonNull).filter(str -> !str.isEmpty()).collect(Collectors.toList());

			List<String> passportNumbers = startupTeamDTO.getStartupFounders().stream()
					.map(StartupFoundersDTO::getPassport).filter(Objects::nonNull).filter(str -> !str.isEmpty())
					.collect(Collectors.toList());

			boolean uniquePan = (passportNumbers.stream().distinct().count()
					+ panNumbers.stream().distinct().count()) == startupTeamDTO.getStartupFounders().size();

			if (!uniquePan) {
				List<String> brief = startupTeamDTO.getStartupFounders().stream().map(StartupFoundersDTO::getBrief)
						.filter(Objects::nonNull).filter(str -> !str.isEmpty()).collect(Collectors.toList());
				if (brief == null || brief.size() == 0) {
					List<String> designation = startupTeamDTO.getStartupFounders().stream()
							.map(StartupFoundersDTO::getDesignation).filter(Objects::nonNull)
							.filter(str -> !str.isEmpty()).collect(Collectors.toList());
					if (designation == null || designation.size() == 0) {
						throw new TanfundException(
								"PAN Number / Passport Number cannot have duplicates across founders");
					}
				}
			}

			List<StartupFoundersModel> startupFoundersModelList = new ArrayList<StartupFoundersModel>();

			for (StartupFoundersDTO startupFoundersDTO : startupTeamDTO.getStartupFounders()) {
				StartupFoundersModel existingStartupFoundersModel = startupFoundersRepository
						.findByIdAndActive(startupFoundersDTO.getId(), true);

				StartupFoundersModel startupFoundersModel = StartupFoundersModel.builder()
						.id(startupFoundersDTO.getId()).name(startupFoundersDTO.getName())
						.education(startupFoundersDTO.getEducation()).experience(startupFoundersDTO.getExperience())
						.designation(startupFoundersDTO.getDesignation()).linkedin(startupFoundersDTO.getLinkedIn())
						.brief(startupFoundersDTO.getBrief()).active(true).email(startupFoundersDTO.getEmail())
						.phone(startupFoundersDTO.getPhone()).community(startupFoundersDTO.getCommunity())
						.caste(startupFoundersDTO.getCaste()).holdingsharegt50(startupFoundersDTO.isHoldingSharegt50())
						.aadharconcern(startupFoundersDTO.isAadharConcern()).gender(startupFoundersDTO.getGender())
						.startupapplicationid(startupApplicationModel.getId())
						.mentorname(startupFoundersDTO.getMentorName()).pannumber(startupFoundersDTO.getPanNumber())
						.panconcern(startupFoundersDTO.isPanConcern())
						.aadhaarnumber(startupFoundersDTO.getAadhaarNumber())
						.communitycertificateno(startupFoundersDTO.getCommunityCertificateNo())
						.casteothers(startupFoundersDTO.getCasteOthers())
						.differentlyabled(startupFoundersDTO.isDifferentlyAbled())
						.companiesowned(startupFoundersDTO.getCompaniesOwned())
						.cumulativepercent(startupFoundersDTO.getCumulativePercent())
						.createdby(existingStartupFoundersModel != null ? existingStartupFoundersModel.getCreatedby()
								: userModel.getName())
						.createdtimestamp(existingStartupFoundersModel != null
								? existingStartupFoundersModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(existingStartupFoundersModel != null ? userModel.getName() : null)
						.modifiedtimestamp(existingStartupFoundersModel != null ? ZonedDateTime.now() : null)
						.nri(startupFoundersDTO.isNri()).passport(startupFoundersDTO.getPassport()).build();

//				if (startupFoundersDTO.getCommunity() != null && !startupFoundersDTO.getCommunity().isEmpty()) {
//					if (startupFoundersDTO.getCommunity().equalsIgnoreCase("SC")
//							|| startupFoundersDTO.getCommunity().equalsIgnoreCase("ST")) {
//
//						startupFoundersModel.setCumulativepercent(startupFoundersDTO.getCumulativePercent());
//					}
//				}

				String profilePictureName = "";
				if (startupFoundersDTO.getProfilePicture() != null && startupFoundersDTO.getProfilePicture().length > 0
						&& startupFoundersDTO.getProfilePicture() instanceof byte[]) {

					if (!Arrays.equals(startupFoundersDTO.getProfilePicture(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupFoundersDTO.getProfilePicture());
						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupFoundersDTO.getProfilePictureName().isEmpty()
								|| !startupFoundersDTO.getProfilePictureName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupFoundersDTO.getProfilePictureName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							profilePictureName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}
						if (profilePictureName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupFoundersModel != null) {
								if (existingStartupFoundersModel.getProfilepicture() != null
										&& !existingStartupFoundersModel.getProfilepicture().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(
												existingStartupFoundersModel.getProfilepicture(),
												existingStartupFoundersModel.getProfilepicture(), "profile");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ existingStartupFoundersModel.getProfilepicture());
									}
								}
							}
							startupFoundersModel.setProfilepicture(profilePictureName);
						}
					} else {
						if (existingStartupFoundersModel != null) {
							startupFoundersModel.setProfilepicture(existingStartupFoundersModel.getProfilepicture());
						}
					}
				}

				String communityCertificateName = "";
				if (startupFoundersDTO.getCommunityCertificate() != null
						&& startupFoundersDTO.getCommunityCertificate().length > 0
						&& startupFoundersDTO.getCommunityCertificate() instanceof byte[]) {

					if (!Arrays.equals(startupFoundersDTO.getCommunityCertificate(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupFoundersDTO.getCommunityCertificate());
						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupFoundersDTO.getCommunityCertificateName().isEmpty()
								|| !startupFoundersDTO.getCommunityCertificateName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupFoundersDTO.getCommunityCertificateName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							communityCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}
						if (communityCertificateName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupFoundersModel != null) {
								if (existingStartupFoundersModel.getCommunitycertificate() != null
										&& !existingStartupFoundersModel.getCommunitycertificate().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(
												existingStartupFoundersModel.getCommunitycertificate(),
												existingStartupFoundersModel.getCommunitycertificate(), "profile");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ existingStartupFoundersModel.getCommunitycertificate());
									}
								}
							}
							startupFoundersModel.setCommunitycertificate(communityCertificateName);
						}
					} else {
						if (existingStartupFoundersModel != null) {
							startupFoundersModel
									.setCommunitycertificate(existingStartupFoundersModel.getCommunitycertificate());
						}
					}
				}

				String aadhaarCertificateName = "";
				if (startupFoundersDTO.getAadharCertificate() != null
						&& startupFoundersDTO.getAadharCertificate().length > 0
						&& startupFoundersDTO.getAadharCertificate() instanceof byte[]) {

					if (!Arrays.equals(startupFoundersDTO.getCommunityCertificate(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupFoundersDTO.getAadharCertificate());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupFoundersDTO.getAadharCertificateName().isEmpty()
								|| !startupFoundersDTO.getAadharCertificateName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupFoundersDTO.getAadharCertificateName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							aadhaarCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (aadhaarCertificateName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupFoundersModel != null) {
								if (existingStartupFoundersModel.getAadharcertificate() != null
										&& !existingStartupFoundersModel.getAadharcertificate().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(
												existingStartupFoundersModel.getAadharcertificate(),
												existingStartupFoundersModel.getAadharcertificate(), "profile");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ existingStartupFoundersModel.getAadharcertificate());
									}
								}
							}
							startupFoundersModel.setAadharcertificate(aadhaarCertificateName);
						}
					} else {
						if (existingStartupFoundersModel != null) {
							startupFoundersModel
									.setAadharcertificate(existingStartupFoundersModel.getAadharcertificate());
						}
					}
				}

				String panDocCertificateName = "";
				if (startupFoundersDTO.getPanDoc() != null && startupFoundersDTO.getPanDoc().length > 0
						&& startupFoundersDTO.getPanDoc() instanceof byte[]) {

					if (!Arrays.equals(startupFoundersDTO.getPanDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(startupFoundersDTO.getPanDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupFoundersDTO.getPanDocName().isEmpty()
								|| !startupFoundersDTO.getPanDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupFoundersDTO.getPanDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							panDocCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (panDocCertificateName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupFoundersModel != null) {
								if (existingStartupFoundersModel.getPandocname() != null
										&& !existingStartupFoundersModel.getPandocname().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(existingStartupFoundersModel.getPandocname(),
												existingStartupFoundersModel.getPandocname(), "profile");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ existingStartupFoundersModel.getPandocname());
									}
								}
							}
							startupFoundersModel.setPandocname(panDocCertificateName);
						}
					} else {
						if (existingStartupFoundersModel != null) {
							startupFoundersModel.setPandocname(existingStartupFoundersModel.getPandocname());
						}
					}
				}

				String passportDocCertificateName = "";
				if (startupFoundersDTO.getPassportDoc() != null && startupFoundersDTO.getPassportDoc().length > 0
						&& startupFoundersDTO.getPassportDoc() instanceof byte[]) {

					if (!Arrays.equals(startupFoundersDTO.getPassportDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupFoundersDTO.getPassportDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupFoundersDTO.getPassportDocName().isEmpty()
								|| !startupFoundersDTO.getPassportDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupFoundersDTO.getPassportDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							passportDocCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (passportDocCertificateName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupFoundersModel != null) {
								if (existingStartupFoundersModel.getPassportdocname() != null
										&& !existingStartupFoundersModel.getPassportdocname().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(
												existingStartupFoundersModel.getPassportdocname(),
												existingStartupFoundersModel.getPassportdocname(), "profile");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ existingStartupFoundersModel.getPassportdocname());
									}
								}
							}
							startupFoundersModel.setPassportdocname(passportDocCertificateName);
						}
					} else {
						if (existingStartupFoundersModel != null) {
							startupFoundersModel.setPassportdocname(existingStartupFoundersModel.getPassportdocname());
						}
					}
				}
				startupFoundersModelList.add(startupFoundersModel);
			}
			List<StartupFoundersModel> existingStartupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupFoundersActivitySave(existingStartupFoundersModelList);

			startupFoundersRepository.saveAll(startupFoundersModelList);
		}

		if (startupTeamDTO.getStartupAdvisories() != null && startupTeamDTO.getStartupAdvisories().size() > 0)

		{
			List<StartupAdvisoriesModel> startupAdvisoriesModelList = new ArrayList<StartupAdvisoriesModel>();
			for (StartupFoundersDTO startupAdvisories : startupTeamDTO.getStartupAdvisories()) {
				StartupAdvisoriesModel startupAdvisoriesModel = StartupAdvisoriesModel.builder()
						.id(startupAdvisories.getId()).name(startupAdvisories.getName()).active(true)
						.linkedin(startupAdvisories.getLinkedIn()).startupapplicationid(startupApplicationModel.getId())
						.build();
				startupAdvisoriesModelList.add(startupAdvisoriesModel);
			}
			List<StartupAdvisoriesModel> existingStartupAdvisoriesModelList = startupAdvisoriesRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupAdvisoriesActivitySave(existingStartupAdvisoriesModelList);

			startupAdvisoriesRepository.saveAll(startupAdvisoriesModelList);
		}

		if (startupTeamDTO.getStartupTeams() != null && startupTeamDTO.getStartupTeams().size() > 0) {
			List<StartupTeamDetailsModel> startupTeamDetailsModelList = new ArrayList<StartupTeamDetailsModel>();
			for (StartupTeamDetailsDTO startupTeamDetailsDTO : startupTeamDTO.getStartupTeams()) {
				StartupTeamDetailsModel existingStartupTeamDetailsModel = startupTeamDetailsRepository
						.findByIdAndActive(startupTeamDetailsDTO.getId(), true);
				StartupTeamDetailsModel startupTeamDetailsModel = StartupTeamDetailsModel.builder()
						.id(existingStartupTeamDetailsModel != null ? existingStartupTeamDetailsModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId()).name(startupTeamDetailsDTO.getName())
						.role(startupTeamDetailsDTO.getRole()).responsibility(startupTeamDetailsDTO.getResponsibility())
						.education(startupTeamDetailsDTO.getEducation()).type(startupTeamDetailsDTO.getType())
						.coveredunderpf(startupTeamDetailsDTO.getCoveredUnderPF())
						.professionalexperience(startupTeamDetailsDTO.getProfessionalExperience())
						.relevantexperience(startupTeamDetailsDTO.getRelevantExperience()).active(true)
						.createdby(
								existingStartupTeamDetailsModel != null ? existingStartupTeamDetailsModel.getCreatedby()
										: userModel.getName())
						.createdtimestamp(existingStartupTeamDetailsModel != null
								? existingStartupTeamDetailsModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(existingStartupTeamDetailsModel != null ? userModel.getName() : null)
						.modifiedtimestamp(existingStartupTeamDetailsModel != null ? ZonedDateTime.now() : null)
						.build();
				startupTeamDetailsModelList.add(startupTeamDetailsModel);
			}
			startupTeamDetailsModelList = startupTeamDetailsRepository.saveAll(startupTeamDetailsModelList);
			activityUtil.startupteamdetailsActivitySave(startupTeamDetailsModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Team Details Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> incubationAccProgramSave(
			StartupIncubationAccProgramDTO startupIncubationAccProgramDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).currentlyincubated(startupIncubationAccProgramDTO.getCurrentlyIncubated())
					.patented(startupIncubationAccProgramDTO.getPatented())
					.incubationcentername(startupIncubationAccProgramDTO.getIncubationCenterName())
					.receivingsupport(startupIncubationAccProgramDTO.getReceivingSupport()).build();
		} else {
			startupApplicationModel.setCurrentlyincubated(startupIncubationAccProgramDTO.getCurrentlyIncubated());
			startupApplicationModel.setIncubationcentername(startupIncubationAccProgramDTO.getIncubationCenterName());
			startupApplicationModel.setReceivingsupport(startupIncubationAccProgramDTO.getReceivingSupport());
			startupApplicationModel.setPatented(startupIncubationAccProgramDTO.getPatented());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setUniqueness(startupIncubationAccProgramDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupIncubationAccProgramDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupIncubationAccProgramDTO.getUtilizationDesc());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
		}

		String incubationAgreement = "";
		if (startupIncubationAccProgramDTO.getIncubationAgreement() != null
				&& startupIncubationAccProgramDTO.getIncubationAgreement() instanceof byte[]
				&& startupIncubationAccProgramDTO.getIncubationAgreement().length > 0) {

			if (!Arrays.equals(startupIncubationAccProgramDTO.getIncubationAgreement(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupIncubationAccProgramDTO.getIncubationAgreement());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupIncubationAccProgramDTO.getIncubationAgreementName().isEmpty()
						|| !startupIncubationAccProgramDTO.getIncubationAgreementName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupIncubationAccProgramDTO.getIncubationAgreementName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					incubationAgreement = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (incubationAgreement.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getIncubationagreement() != null
								&& !startupApplicationModel.getIncubationagreement().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getIncubationagreement(),
										startupApplicationModel.getIncubationagreement(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getIncubationagreement());
							}
						}
					}
				}
			} else {
				incubationAgreement = startupApplicationModel.getIncubationagreement();
			}
			startupApplicationModel.setIncubationagreement(incubationAgreement);
		}

		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);
		if (startupIncubationAccProgramDTO.getOrganizationalSupport() != null
				&& startupIncubationAccProgramDTO.getOrganizationalSupport().size() > 0) {

			List<StartupOrganizationalSupportModel> startupOrganizationalSupportModelList = new ArrayList<StartupOrganizationalSupportModel>();
			for (StartupSupportOrganisationDTO startupSupportOrganisationDTO : startupIncubationAccProgramDTO
					.getOrganizationalSupport()) {

				StartupOrganizationalSupportModel startupOrganizationalSupportModel = StartupOrganizationalSupportModel
						.builder().startupapplicationid(startupApplicationModel.getId())
						.id(startupSupportOrganisationDTO.getId()).active(true)
						.organisationname(startupSupportOrganisationDTO.getOrganisationName())
						.natureofsupport(startupSupportOrganisationDTO.getNatureOfSupport()).build();
				startupOrganizationalSupportModelList.add(startupOrganizationalSupportModel);
			}
			List<StartupOrganizationalSupportModel> existingStartupOrganizationalSupportModelList = startupSupportOrganisationRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupOrganizationalSupportActivitySave(existingStartupOrganizationalSupportModelList);

			startupSupportOrganisationRepository.saveAll(startupOrganizationalSupportModelList);
		}

		if (startupIncubationAccProgramDTO.getPatents() != null
				&& startupIncubationAccProgramDTO.getPatents().size() > 0) {

			List<StartupPatentsModel> startupPatentsModelList = new ArrayList<>();
			for (StartupPatentsDTO startupPatentsDTO : startupIncubationAccProgramDTO.getPatents()) {

				StartupPatentsModel startupPatentsModel = StartupPatentsModel.builder()
						.startupapplicationid(startupApplicationModel.getId()).id(startupPatentsDTO.getId())
						.active(true).name(startupPatentsDTO.getName()).stage(startupPatentsDTO.getStage())
						.number(startupPatentsDTO.getNumber()).build();

				StartupPatentsModel existingStartupPatentsModel = startupPatentsRepository
						.findByIdAndActive(startupPatentsDTO.getId(), true);
				String document = "";
				if (startupPatentsDTO.getDoc() != null && startupPatentsDTO.getDoc().length > 0) {
					if (!Arrays.equals(startupPatentsDTO.getDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(startupPatentsDTO.getDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupPatentsDTO.getDocname().isEmpty() || !startupPatentsDTO.getDocname().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupPatentsDTO.getDocname();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							document = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (document.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupPatentsModel != null) {
								if (existingStartupPatentsModel.getDocname() != null
										&& !existingStartupPatentsModel.getDocname().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(existingStartupPatentsModel.getDocname(),
												startupApplicationModel.getPatentdocname(), "profile");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ existingStartupPatentsModel.getDocname());
									}
								}
							}
						}
					} else {
						document = existingStartupPatentsModel.getDocname();
					}
					startupPatentsModel.setDocname(document);
				}
				startupPatentsModelList.add(startupPatentsModel);
			}
			startupPatentsModelList = startupPatentsRepository.saveAll(startupPatentsModelList);
			activityUtil.startupPatentsActivitySave(startupPatentsModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Incubation / Acceleration Details Updated by " + userModel.getName()).createdtimestamp(zdt)
				.build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> productAndMarketSave(StartupProductAndMarketDTO startupProductAndMarketDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).about(startupProductAndMarketDTO.getAbout())
					.intellectualprops(startupProductAndMarketDTO.getIntellectualProps())
					.marketanalysis(startupProductAndMarketDTO.getMarketAnalysis())
					.technologystack(startupProductAndMarketDTO.getTechnologyStack() != null
							? String.join(",", startupProductAndMarketDTO.getTechnologyStack())
							: null)
					.overviewofproduct(startupProductAndMarketDTO.getOverviewOfProduct())
					.productorservicetested(startupProductAndMarketDTO.getProductOrServiceTested())
					.solutionaddressproblem(startupProductAndMarketDTO.getSolutionProcessDiagName())
					.productorservicetesteddesc(startupProductAndMarketDTO.getProductOrServiceTestedDesc())
					.productorserviceunique(startupProductAndMarketDTO.getProductOrServiceUnique()).build();
		} else {
			startupApplicationModel.setAbout(startupProductAndMarketDTO.getAbout());
			startupApplicationModel.setIntellectualprops(startupProductAndMarketDTO.getIntellectualProps());
			startupApplicationModel.setMarketanalysis(startupProductAndMarketDTO.getMarketAnalysis());
			startupApplicationModel.setTechnologystack(startupProductAndMarketDTO.getTechnologyStack() != null
					? String.join(",", startupProductAndMarketDTO.getTechnologyStack())
					: null);
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setUniqueness(startupProductAndMarketDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupProductAndMarketDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupProductAndMarketDTO.getUtilizationDesc());
			startupApplicationModel.setOverviewofproduct(startupProductAndMarketDTO.getOverviewOfProduct());
			startupApplicationModel.setProductorservicetested(startupProductAndMarketDTO.getProductOrServiceTested());
			startupApplicationModel
					.setProductorservicetesteddesc(startupProductAndMarketDTO.getProductOrServiceTestedDesc());
			startupApplicationModel.setProductorserviceunique(startupProductAndMarketDTO.getProductOrServiceUnique());
		}

		if (startupApplicationModel.getProductorservicetested() != null
				&& startupApplicationModel.getProductorservicetested() == true) {
			String testingReport = "";
			if (startupProductAndMarketDTO.getTestingReport() != null
					&& startupProductAndMarketDTO.getTestingReport() instanceof byte[]
					&& startupProductAndMarketDTO.getTestingReport().length > 0) {

				if (!Arrays.equals(startupProductAndMarketDTO.getTestingReport(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							startupProductAndMarketDTO.getTestingReport());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (startupProductAndMarketDTO.getTestingReportName().isEmpty()
							|| !startupProductAndMarketDTO.getTestingReportName().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = startupProductAndMarketDTO.getTestingReportName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];
					try {
						testingReport = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"profile");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (testingReport.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (startupApplicationModel != null) {
							if (startupApplicationModel.getTestingreports() != null
									&& !startupApplicationModel.getTestingreports().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(startupApplicationModel.getTestingreports(),
											startupApplicationModel.getTestingreports(), "profile");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ startupApplicationModel.getTestingreports());
								}
							}
						}
					}
				} else {
					testingReport = startupApplicationModel.getTestingreports();
				}
				startupApplicationModel.setTestingreports(testingReport);
			}
		} else {
			if (startupApplicationModel != null) {
				if (startupApplicationModel.getTestingreports() != null
						&& !startupApplicationModel.getTestingreports().isEmpty()) {
					try {
						awsUtil.copyAndTrashBucketObject(startupApplicationModel.getTestingreports(),
								startupApplicationModel.getTestingreports(), "profile");
					} catch (Exception e) {
						logger.warn(
								"File Not Found to remove from AWS :: " + startupApplicationModel.getTestingreports());
					}
				}
			}
		}

		String productOverview = "";
		if (startupProductAndMarketDTO.getProductOverview() != null
				&& startupProductAndMarketDTO.getProductOverview() instanceof byte[]
				&& startupProductAndMarketDTO.getProductOverview().length > 0) {

			if (!Arrays.equals(startupProductAndMarketDTO.getProductOverview(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupProductAndMarketDTO.getProductOverview());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupProductAndMarketDTO.getProductOverviewName().isEmpty()
						|| !startupProductAndMarketDTO.getProductOverviewName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupProductAndMarketDTO.getProductOverviewName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					productOverview = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (productOverview.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getProductoverview() != null
								&& !startupApplicationModel.getProductoverview().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getProductoverview(),
										startupApplicationModel.getProductoverview(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getProductoverview());
							}
						}
					}
				}
			} else {
				productOverview = startupApplicationModel.getProductoverview();
			}
			startupApplicationModel.setProductoverview(productOverview);
		}

		String solutionProcessDiagName = "";
		if (startupProductAndMarketDTO.getSolutionProcessDiag() != null
				&& startupProductAndMarketDTO.getSolutionProcessDiag() instanceof byte[]
				&& startupProductAndMarketDTO.getSolutionProcessDiag().length > 0) {

			if (!Arrays.equals(startupProductAndMarketDTO.getSolutionProcessDiag(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupProductAndMarketDTO.getSolutionProcessDiag());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupProductAndMarketDTO.getSolutionProcessDiagName().isEmpty()
						|| !startupProductAndMarketDTO.getSolutionProcessDiagName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupProductAndMarketDTO.getSolutionProcessDiagName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					solutionProcessDiagName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (solutionProcessDiagName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getSolutionprocessdiag() != null
								&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getSolutionprocessdiag(),
										startupApplicationModel.getSolutionprocessdiag(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getSolutionprocessdiag());
							}
						}
					}
				}
			} else {
				solutionProcessDiagName = startupApplicationModel.getSolutionprocessdiag();
			}
			startupApplicationModel.setSolutionprocessdiag(solutionProcessDiagName);
		}
		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		if (startupProductAndMarketDTO.getProducts() != null && startupProductAndMarketDTO.getProducts().size() > 0) {
			List<StartupProductsModel> startupProductsModelList = new ArrayList<StartupProductsModel>();
			for (StartupProductsDTO startupProductsDTO : startupProductAndMarketDTO.getProducts()) {

				StartupProductsModel existingStartupProductsModel = startupProductsRepository
						.findByIdAndActive(startupProductsDTO.getId(), true);

				String productFileName = "";
				if (startupProductsDTO.getProductImage() != null
						&& startupProductsDTO.getProductImage() instanceof byte[]
						&& startupProductsDTO.getProductImage().length > 0) {

					if (!Arrays.equals(startupProductsDTO.getProductImage(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupProductsDTO.getProductImage());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupProductsDTO.getProductImageName() != null) {
							if (startupProductsDTO.getProductImageName().isEmpty()
									|| !startupProductsDTO.getProductImageName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}

						String fullFileName = startupProductsDTO.getProductImageName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];

						try {
							productFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}
						if (productFileName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupProductsModel != null
									&& existingStartupProductsModel.getProductimagename() != null
									&& !existingStartupProductsModel.getProductimagename().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(existingStartupProductsModel.getProductimagename(),
											existingStartupProductsModel.getProductimagename(), "profile");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ existingStartupProductsModel.getProductimagename());
								}
							}
						}
					} else {
						if (existingStartupProductsModel.getProductimagename() != null
								&& !existingStartupProductsModel.getProductimagename().isEmpty()) {
							productFileName = existingStartupProductsModel.getProductimagename();
						}
					}
				}

				StartupProductsModel startupProductsModel = StartupProductsModel.builder()
						.id(startupProductsDTO.getId()).name(startupProductsDTO.getName()).active(true)
						.startupapplicationid(startupApplicationModel.getId()).link(startupProductsDTO.getLink())
						.productimagename(productFileName).productroadmap(startupProductsDTO.getProductRoadMap())
						.build();
				startupProductsModelList.add(startupProductsModel);
			}
			List<StartupProductsModel> existingStartupProductsModelList = startupProductsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupProductsActivitySave(existingStartupProductsModelList);

			startupProductsRepository.saveAll(startupProductsModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Product and Market Fit Details Updated by " + userModel.getName()).createdtimestamp(zdt)
				.build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> businessStrategySave(StartupBusinessStrategyDTO startupBusinessStrategyDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).businessmodel(startupBusinessStrategyDTO.getBusinessModel())
					.existingcustomerpresent(startupBusinessStrategyDTO.getExistingCustomerPresent())
					.customerdetails(startupBusinessStrategyDTO.getCustomerDetails())
					.problemidentified(startupBusinessStrategyDTO.getProblemIdentified())
					.revenuegenerationmodel(startupBusinessStrategyDTO.getRevenueGenerationModel())
					.marketingstrategy(startupBusinessStrategyDTO.getMarketingStrategy())
					.customeracquisitioncost(startupBusinessStrategyDTO.getCustomerAcquisitionCost())
					.lifetimevalue(startupBusinessStrategyDTO.getLifeTimeValue())
					.problemaffectcustomers(startupBusinessStrategyDTO.getProblemAffectCustomers())
					.customeracquisitiontimeline(startupBusinessStrategyDTO.getCustomerAcquisitionTimeline())
					.deliveryoronetimesalespart(startupBusinessStrategyDTO.isDeliveryOrOneTimeSalespart())
					.manufacturecomponents(startupBusinessStrategyDTO.isManufactureComponents())
					.unitcosts(startupBusinessStrategyDTO.getUnitCosts())
					.validationpurposes(startupBusinessStrategyDTO.getValidationPurposes())
					.briefproblemstatement(startupBusinessStrategyDTO.getBriefProblemStatement())
					.solutionaddressproblem(startupBusinessStrategyDTO.getSolutionAddressProblem())
					.lettersfrompotentialcustomers(startupBusinessStrategyDTO.getLettersFromPotentialCustomers())
					.briefproposedsolution(startupBusinessStrategyDTO.getBriefProposedSolution()).build();
		} else {
			startupApplicationModel.setBusinessmodel(startupBusinessStrategyDTO.getBusinessModel());
			startupApplicationModel.setRevenuegenerationmodel(startupBusinessStrategyDTO.getRevenueGenerationModel());
			startupApplicationModel.setMarketingstrategy(startupBusinessStrategyDTO.getMarketingStrategy());
			startupApplicationModel.setCustomeracquisitioncost(startupBusinessStrategyDTO.getCustomerAcquisitionCost());
			startupApplicationModel.setLifetimevalue(startupBusinessStrategyDTO.getLifeTimeValue());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setUniqueness(startupBusinessStrategyDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupBusinessStrategyDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupBusinessStrategyDTO.getUtilizationDesc());
			startupApplicationModel.setProblemaffectcustomers(startupBusinessStrategyDTO.getProblemAffectCustomers());
			startupApplicationModel
					.setCustomeracquisitiontimeline(startupBusinessStrategyDTO.getCustomerAcquisitionTimeline());
			startupApplicationModel
					.setDeliveryoronetimesalespart(startupBusinessStrategyDTO.isDeliveryOrOneTimeSalespart());
			startupApplicationModel.setManufacturecomponents(startupBusinessStrategyDTO.isManufactureComponents());
			startupApplicationModel.setUnitcosts(startupBusinessStrategyDTO.getUnitCosts());
			startupApplicationModel.setValidationpurposes(startupBusinessStrategyDTO.getValidationPurposes());
			startupApplicationModel.setExistingcustomerpresent(startupBusinessStrategyDTO.getExistingCustomerPresent());
			startupApplicationModel.setCustomerdetails(startupBusinessStrategyDTO.getCustomerDetails());
			startupApplicationModel.setBriefproblemstatement(startupBusinessStrategyDTO.getBriefProblemStatement());
			startupApplicationModel.setBriefproposedsolution(startupBusinessStrategyDTO.getBriefProposedSolution());
			startupApplicationModel.setSolutionaddressproblem(startupBusinessStrategyDTO.getSolutionAddressProblem());
			startupApplicationModel.setProblemidentified(startupBusinessStrategyDTO.getProblemIdentified());
			startupApplicationModel
					.setLettersfrompotentialcustomers(startupBusinessStrategyDTO.getLettersFromPotentialCustomers());
		}
		String letterOfIntent = "";
		if (startupBusinessStrategyDTO.getLetterOfIntent() != null
				&& startupBusinessStrategyDTO.getLetterOfIntent() instanceof byte[]
				&& startupBusinessStrategyDTO.getLetterOfIntent().length > 0) {

			if (!Arrays.equals(startupBusinessStrategyDTO.getLetterOfIntent(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupBusinessStrategyDTO.getLetterOfIntent());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupBusinessStrategyDTO.getLetterOfIntentName().isEmpty()
						|| !startupBusinessStrategyDTO.getLetterOfIntentName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupBusinessStrategyDTO.getLetterOfIntentName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					letterOfIntent = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (letterOfIntent.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getLetterofintent() != null
								&& !startupApplicationModel.getLetterofintent().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getLetterofintent(),
										startupApplicationModel.getLetterofintent(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getLetterofintent());
							}
						}
					}
				}
			} else {
				letterOfIntent = startupApplicationModel.getLetterofintent();
			}
			startupApplicationModel.setLetterofintent(letterOfIntent);
		}

		String solutionprocessdiag = "";
		if (startupBusinessStrategyDTO.getSolutionProcessDiag() != null
				&& startupBusinessStrategyDTO.getSolutionProcessDiag() instanceof byte[]
				&& startupBusinessStrategyDTO.getSolutionProcessDiag().length > 0) {

			if (!Arrays.equals(startupBusinessStrategyDTO.getSolutionProcessDiag(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupBusinessStrategyDTO.getSolutionProcessDiag());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupBusinessStrategyDTO.getSolutionProcessDiagName().isEmpty()
						|| !startupBusinessStrategyDTO.getSolutionProcessDiagName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupBusinessStrategyDTO.getSolutionProcessDiagName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					solutionprocessdiag = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (solutionprocessdiag.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getSolutionprocessdiag() != null
								&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getSolutionprocessdiag(),
										startupApplicationModel.getSolutionprocessdiag(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getSolutionprocessdiag());
							}
						}
					}
				}
			} else {
				solutionprocessdiag = startupApplicationModel.getSolutionprocessdiag();
			}
			startupApplicationModel.setSolutionprocessdiag(solutionprocessdiag);
		}

		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		List<StartupBusinessCustomerModel> startupBusinessCustomerModelList = new ArrayList<>();
		List<StartupBusinessCustomerDTO> startupBusinessCustomerDTOList = startupBusinessStrategyDTO
				.getStartupBusinessCustomers();
		if (startupBusinessCustomerDTOList != null && startupBusinessCustomerDTOList.size() > 0) {
			for (StartupBusinessCustomerDTO startupBusinessDTO : startupBusinessCustomerDTOList) {
				StartupBusinessCustomerModel startupBusinessCustomerModel = startupBusinessCustomerRepository
						.findByIdAndActive(startupBusinessDTO.getId(), true);
				if (startupBusinessCustomerModel == null) {
					startupBusinessCustomerModel = StartupBusinessCustomerModel.builder().active(true).id(0)
							.name(startupBusinessDTO.getName()).email(startupBusinessDTO.getEmail())
							.phone(startupBusinessDTO.getPhone()).cancontact(startupBusinessDTO.getCanContact())
							.location(startupBusinessDTO.getLocation()).createdby(userModel.getUsername())
							.startupapplicationid(startupApplicationModel.getId()).createdtimestamp(ZonedDateTime.now())
							.build();
				} else {
					startupBusinessCustomerModel.setName(startupBusinessDTO.getName());
					startupBusinessCustomerModel.setCancontact(startupBusinessDTO.getCanContact());
					startupBusinessCustomerModel.setEmail(startupBusinessDTO.getEmail());
					startupBusinessCustomerModel.setPhone(startupBusinessDTO.getPhone());
					startupBusinessCustomerModel.setLocation(startupBusinessDTO.getLocation());
					startupBusinessCustomerModel.setModifiedby(userModel.getUsername());
					startupBusinessCustomerModel.setModifiedtimestamp(ZonedDateTime.now());

				}
				startupBusinessCustomerModelList.add(startupBusinessCustomerModel);
			}
			startupBusinessCustomerRepository.saveAll(startupBusinessCustomerModelList);
			activityUtil.startupBusinessCustomerActivityListSave(startupBusinessCustomerModelList);
		}
		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Business Strategy Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> tractionAndAchievementSave(
			StartupTractionAndAchievementDTO startupTractionAndAchievementDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).noofcustomers(startupTractionAndAchievementDTO.getNoOfCustomers())
					.growthrate(startupTractionAndAchievementDTO.getGrowthRate())
					.majorachievements(startupTractionAndAchievementDTO.getMajorAchievements())
					.testimonial(startupTractionAndAchievementDTO.getTestimonial())
					.parttimeemployee(startupTractionAndAchievementDTO.getPartTimeEmployee())
					.fulltimeemployee(startupTractionAndAchievementDTO.getFullTimeEmployee())
					.currentlyaccelator(startupTractionAndAchievementDTO.isCurrentlyAccelator())
					.accelatorprogramname(startupTractionAndAchievementDTO.getAccelatorProgramName())
					.linktomedia(startupTractionAndAchievementDTO.getLinkToMedia())
					.linktolinkedin(startupTractionAndAchievementDTO.getLinkToLinkedIn()).build();
		} else {
			startupApplicationModel.setNoofcustomers(startupTractionAndAchievementDTO.getNoOfCustomers());
			startupApplicationModel.setGrowthrate(startupTractionAndAchievementDTO.getGrowthRate());
			startupApplicationModel.setMajorachievements(startupTractionAndAchievementDTO.getMajorAchievements());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setTestimonial(startupTractionAndAchievementDTO.getTestimonial());
			startupApplicationModel.setUniqueness(startupTractionAndAchievementDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupTractionAndAchievementDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupTractionAndAchievementDTO.getUtilizationDesc());
			startupApplicationModel.setParttimeemployee(startupTractionAndAchievementDTO.getPartTimeEmployee());
			startupApplicationModel.setFulltimeemployee(startupTractionAndAchievementDTO.getFullTimeEmployee());
			startupApplicationModel.setCurrentlyaccelator(startupTractionAndAchievementDTO.isCurrentlyAccelator());
			startupApplicationModel.setAccelatorprogramname(startupTractionAndAchievementDTO.getAccelatorProgramName());
			startupApplicationModel.setLinktomedia(startupTractionAndAchievementDTO.getLinkToMedia());
			startupApplicationModel.setLinktolinkedin(startupTractionAndAchievementDTO.getLinkToLinkedIn());
		}
		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		/*
		 * if (startupTractionAndAchievementDTO.getCustomerTestimonials() != null &&
		 * startupTractionAndAchievementDTO.getCustomerTestimonials().size() > 0) {
		 * 
		 * List<StartupCustomerTestimonialModel> startupCustomerTestimonialModelList =
		 * new ArrayList<StartupCustomerTestimonialModel>(); for
		 * (StartupCustomerTestimonialDTO startupCustomerTestimonialDTO :
		 * startupTractionAndAchievementDTO .getCustomerTestimonials()) {
		 * 
		 * StartupCustomerTestimonialModel startupCustomerTestimonialModel =
		 * StartupCustomerTestimonialModel
		 * .builder().startupapplicationid(startupApplicationModel.getId())
		 * .id(startupCustomerTestimonialDTO.getId()).active(true)
		 * .customerName(startupCustomerTestimonialDTO.getCustomerName())
		 * .testimonial(startupCustomerTestimonialDTO.getTestimonial()).build();
		 * startupCustomerTestimonialModelList.add(startupCustomerTestimonialModel); }
		 * startupCustomerTestimonialRepository.saveAll(
		 * startupCustomerTestimonialModelList); }
		 */

		if (startupTractionAndAchievementDTO.getTractions() != null
				&& startupTractionAndAchievementDTO.getTractions().size() > 0) {
			List<StartupTractionsModel> startupTractionsModelList = new ArrayList<StartupTractionsModel>();
			for (StartupTractionsDTO startupTractions : startupTractionAndAchievementDTO.getTractions()) {
				StartupTractionsModel startupTractionsModel = StartupTractionsModel.builder().active(true)
						.id(startupTractions.getId()).name(startupTractions.getName()).type(startupTractions.getType())
						.startupapplicationid(startupApplicationModel.getId()).build();
				startupTractionsModelList.add(startupTractionsModel);
			}
			List<StartupTractionsModel> existingStartupTractionsModelList = startupTractionsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupTractionsActivitySave(existingStartupTractionsModelList);

			startupTractionsRepository.saveAll(startupTractionsModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Traction and Achievement Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> fundingUtilisationSave(
			StartupFundingUtilisationDTO startupFundingUtilisationDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).fundingrequest(startupFundingUtilisationDTO.getFundingRequest())
					.previousfundingrounds(startupFundingUtilisationDTO.getPreviousFundingRounds()).build();
		} else {
			startupApplicationModel.setFundingrequest(startupFundingUtilisationDTO.getFundingRequest());
			startupApplicationModel
					.setPreviousfundingrounds(startupFundingUtilisationDTO.getPreviousFundingRounds() != null
							? String.join("#", startupFundingUtilisationDTO.getPreviousFundingRounds())
							: null);
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setUniqueness(startupFundingUtilisationDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupFundingUtilisationDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupFundingUtilisationDTO.getUtilizationDesc());
		}
		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		if (startupFundingUtilisationDTO.getFundPurposeAmount() != null
				&& startupFundingUtilisationDTO.getFundPurposeAmount().size() > 0) {

			List<StartupFundDetailsModel> startupFundDetailsModelList = new ArrayList<StartupFundDetailsModel>();
			for (StartupFundDetailsDTO startupFundDetailsDTO : startupFundingUtilisationDTO.getFundPurposeAmount()) {

				StartupFundDetailsModel startupFundDetailsModel = StartupFundDetailsModel.builder()
						.startupapplicationid(startupApplicationModel.getId()).id(startupFundDetailsDTO.getId())
						.active(true).purpose(startupFundDetailsDTO.getPurpose())
						// .purpose(startupFundDetailsDTO.getPurpose() != null
						// ? String.join("#", startupFundDetailsDTO.getPurpose())
						// : null)
						.amount(startupFundDetailsDTO.getFundAmount()).build();
				startupFundDetailsModelList.add(startupFundDetailsModel);
			}
			List<StartupFundDetailsModel> existingStartupFundDetailsModelList = startupFundDetailsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			activityUtil.startupFundDetailsActivitySave(existingStartupFundDetailsModelList);

			startupFundDetailsRepository.saveAll(startupFundDetailsModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Funding Utilization Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> supportingDocsSave(StartupSupportingDocDTO startupSupportingDocDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		String pitchDeckName = "";
		if (startupApplicationModel != null && startupSupportingDocDTO.getPitchDeck() != null
				&& startupSupportingDocDTO.getPitchDeck() instanceof byte[]
				&& startupSupportingDocDTO.getPitchDeck().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getPitchDeck(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupSupportingDocDTO.getPitchDeck());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getPitchDeckName() != null) {
					if (startupSupportingDocDTO.getPitchDeckName().isEmpty()
							|| !startupSupportingDocDTO.getPitchDeckName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupSupportingDocDTO.getPitchDeckName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					pitchDeckName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (pitchDeckName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getPitchdeckname() != null
							&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getPitchdeckname(),
									startupApplicationModel.getPitchdeckname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getPitchdeckname());
						}
					}
				}
			} else {
				pitchDeckName = startupApplicationModel.getPitchdeckname();
			}
		}

		String financialProjections = "";
		if (startupApplicationModel != null && startupSupportingDocDTO.getFinancialProjections() != null
				&& startupSupportingDocDTO.getFinancialProjections() instanceof byte[]
				&& startupSupportingDocDTO.getFinancialProjections().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getFinancialProjections(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getFinancialProjections());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getFinancialProjectionsName() != null) {
					if (startupSupportingDocDTO.getFinancialProjectionsName().isEmpty()
							|| !startupSupportingDocDTO.getFinancialProjectionsName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getFinancialProjectionsName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					financialProjections = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (financialProjections.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getFinancialprojectionsname() != null
							&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getFinancialprojectionsname(),
									startupApplicationModel.getFinancialprojectionsname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getFinancialprojectionsname());
						}
					}
				}
			} else {
				if (startupApplicationModel != null && startupApplicationModel.getFinancialprojectionsname() != null
						&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
					financialProjections = startupApplicationModel.getFinancialprojectionsname();
				}
			}
		}

		String userData = "";
		if (startupApplicationModel != null && startupSupportingDocDTO.getUserData() != null
				&& startupSupportingDocDTO.getUserData() instanceof byte[]
				&& startupSupportingDocDTO.getUserData().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getUserData(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupSupportingDocDTO.getUserData());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getUserDataName() != null) {
					if (startupSupportingDocDTO.getUserDataName().isEmpty()
							|| !startupSupportingDocDTO.getUserDataName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getUserDataName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					userData = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (userData.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getUserdataname() != null
							&& !startupApplicationModel.getUserdataname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getUserdataname(),
									startupApplicationModel.getUserdataname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getUserdataname());
						}
					}
				}
			} else {
				if (startupApplicationModel != null && startupApplicationModel.getUserdataname() != null
						&& !startupApplicationModel.getUserdataname().isEmpty()) {
					userData = startupApplicationModel.getUserdataname();
				}
			}
		}

		String analysisReport = "";
		if (startupApplicationModel != null && startupSupportingDocDTO.getAnalysisReport() != null
				&& startupSupportingDocDTO.getAnalysisReport() instanceof byte[]
				&& startupSupportingDocDTO.getAnalysisReport().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getAnalysisReport(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getAnalysisReport());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getAnalysisReportName() != null) {
					if (startupSupportingDocDTO.getAnalysisReportName().isEmpty()
							|| !startupSupportingDocDTO.getAnalysisReportName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getAnalysisReportName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					analysisReport = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (analysisReport.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getAnalysisreportname() != null
							&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getAnalysisreportname(),
									startupApplicationModel.getAnalysisreportname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getAnalysisreportname());
						}
					}
				}
			} else {
				if (startupApplicationModel != null && startupApplicationModel.getAnalysisreportname() != null
						&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
					analysisReport = startupApplicationModel.getAnalysisreportname();
				}
			}
		}

		String supportingDoc = "";
		if (startupApplicationModel != null && startupSupportingDocDTO.getSupportingDoc() != null
				&& startupSupportingDocDTO.getSupportingDoc() instanceof byte[]
				&& startupSupportingDocDTO.getSupportingDoc().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getSupportingDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getSupportingDoc());
				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getSupportingDocName() != null) {
					if (startupSupportingDocDTO.getSupportingDocName().isEmpty()
							|| !startupSupportingDocDTO.getSupportingDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getSupportingDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					supportingDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (supportingDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getSupportingdocname() != null
							&& !startupApplicationModel.getSupportingdocname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getSupportingdocname(),
									startupApplicationModel.getSupportingdocname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getSupportingdocname());
						}
					}
				}
			} else {
				if (startupApplicationModel != null && startupApplicationModel.getSupportingdocname() != null
						&& !startupApplicationModel.getSupportingdocname().isEmpty()) {
					supportingDoc = startupApplicationModel.getSupportingdocname();
				}
			}
		}

		String ipCertificateName = "";
		if (startupApplicationModel != null && startupSupportingDocDTO.getIpCertificate() != null
				&& startupSupportingDocDTO.getIpCertificate() instanceof byte[]
				&& startupSupportingDocDTO.getIpCertificate().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getIpCertificate(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getIpCertificate());
				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getIpCertificateName() != null) {
					if (startupSupportingDocDTO.getIpCertificateName().isEmpty()
							|| !startupSupportingDocDTO.getIpCertificateName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getIpCertificateName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					ipCertificateName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (ipCertificateName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel.getIpcertificatename() != null
							&& !startupApplicationModel.getIpcertificatename().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationModel.getIpcertificatename(),
									startupApplicationModel.getIpcertificatename(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationModel.getIpcertificatename());
						}
					}
				}
			} else {
				if (startupApplicationModel != null && startupApplicationModel.getIpcertificatename() != null
						&& !startupApplicationModel.getIpcertificatename().isEmpty()) {
					ipCertificateName = startupApplicationModel.getIpcertificatename();
				}
			}
		}

		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).pitchdeckname(pitchDeckName).holdip(startupSupportingDocDTO.isHoldIP())
					.elevatorpitch(startupSupportingDocDTO.getElevatorPitch())
					.videopitchlink(startupSupportingDocDTO.getVideoPitchLink()).ipcertificatename(ipCertificateName)
					.financialprojectionsname(financialProjections).userdataname(userData)
					.supportrequired(startupSupportingDocDTO.getSupportRequired())
					.furthersupport(startupSupportingDocDTO.getFurtherSupport()).analysisreportname(analysisReport)
					.supportingdocname(supportingDoc).build();
		} else {
			startupApplicationModel.setPitchdeckname(pitchDeckName);
			startupApplicationModel.setElevatorpitch(startupSupportingDocDTO.getElevatorPitch());
			startupApplicationModel.setVideopitchlink(startupSupportingDocDTO.getVideoPitchLink());
			startupApplicationModel.setFinancialprojectionsname(financialProjections);
			startupApplicationModel.setUserdataname(userData);
			startupApplicationModel.setAnalysisreportname(analysisReport);
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setSupportingdocname(supportingDoc);
			startupApplicationModel.setUniqueness(startupSupportingDocDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupSupportingDocDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupSupportingDocDTO.getUtilizationDesc());
			startupApplicationModel.setHoldip(startupSupportingDocDTO.isHoldIP());
			startupApplicationModel.setIpcertificatename(ipCertificateName);
			startupApplicationModel.setFurthersupport(startupSupportingDocDTO.getFurtherSupport());
			startupApplicationModel.setSupportrequired(startupSupportingDocDTO.getSupportRequired());

		}
		startupApplicationRepository.save(startupApplicationModel);

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Documents Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> startupDeclarationSave(StartupDeclarationDTO startupDeclarationDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId())
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null)
					.accepttermsandconditions(startupDeclarationDTO.isAcceptTermsAndConditions())
					.acceptagreement(startupDeclarationDTO.isAcceptAgreement())
					.acceptprivacypolicy(startupDeclarationDTO.isAcceptPrivacyPolicy())
					.acceptscstterms(startupDeclarationDTO.isAcceptscstTerms())
					.throughinvestorconnect(startupDeclarationDTO.isThroughInvestorConnect())
					.acceptndaterms(startupDeclarationDTO.isAcceptNDATerms())
					.accepttanseedterms(startupDeclarationDTO.isAcceptTanseedTerms()).build();
		} else {
			startupApplicationModel.setAccepttermsandconditions(startupDeclarationDTO.isAcceptTermsAndConditions());
			startupApplicationModel.setAcceptagreement(startupDeclarationDTO.isAcceptAgreement());
			startupApplicationModel.setAcceptprivacypolicy(startupDeclarationDTO.isAcceptPrivacyPolicy());
			startupApplicationModel.setAccepttanseedterms(startupDeclarationDTO.isAcceptTanseedTerms());
			startupApplicationModel.setAcceptscstterms(startupDeclarationDTO.isAcceptscstTerms());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setUniqueness(startupDeclarationDTO.getUniqueness());
			startupApplicationModel.setExpectedfunding(startupDeclarationDTO.getExpectedFunding());
			startupApplicationModel.setUtilizationdesc(startupDeclarationDTO.getUtilizationDesc());
			startupApplicationModel.setThroughinvestorconnect(startupDeclarationDTO.isThroughInvestorConnect());
			startupApplicationModel.setAcceptndaterms(startupDeclarationDTO.isAcceptNDATerms());
		}
		if (startupDeclarationDTO.isAcceptscstTerms()) {
			startupApplicationModel.setEdit(false);
		}

		List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		boolean tanseedApplied = false;
		if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
			for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsList) {
				if (startupFundingProgramsModel.getProgram() != null
						&& !startupFundingProgramsModel.getProgram().isEmpty()) {
					if (startupFundingProgramsModel.getProgram().equalsIgnoreCase("TANSEED 6.0")) {
						tanseedApplied = true;
						break;
					}
				}
			}
		}

		if (startupApplicationModel.getApplicationno() == null) {
			startupApplicationModel.setApplicationno("STNFAPNO" + startupApplicationModel.getId());
		} else {
			if (startupApplicationModel.getApplicationno().isEmpty()) {
				startupApplicationModel.setApplicationno("STNFAPNO" + startupApplicationModel.getId());
			}
		}

		startupApplicationModel.setSuperedit(false);
		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		if (startupDeclarationDTO.isInitialSubmit()) {
			if (tanseedApplied) {
				// startupPartnerUtil.assignTanseedPartnerToStartup(userModel);
				// Assigning Manually By Tanseed Admin
			} else if (startupDeclarationDTO.isAcceptscstTerms()) {
				startupPartnerUtil.assignScstHubToStartup(startupApplicationModel);
			} else if (!startupDeclarationDTO.isThroughInvestorConnect()) {
				startupPartnerUtil.assignPartnerToStartup(userModel);
			}
		}

		int fromStatus = 0;
		int toStatus = 0;

		if (startupDeclarationDTO.getScstStatus() > 0) {
			StartupPartnerModel startupPartnerModel2 = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			StartupStatusHistoryModel startupStatusHistory = new StartupStatusHistoryModel();

			HashMap<String, String> hashmap = new HashMap<>();
			hashmap.put("startupname", userModel.getName());
			hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
			hashmap.put("date", "" + LocalDate.now());
			hashmap.put("phone", userModel.getPhone());
			if (startupPartnerModel2 != null) {
				fromStatus = startupPartnerModel2.getSelected();

				List<String> teamEmails = new ArrayList<>();
				String team = "";
				String round = "";
				String applicationNumber = "";
				String application = "";
				if (startupDeclarationDTO.getScstStatus() == 1) {
					startupPartnerModel2.setSelected(5);
					toStatus = 5;
					// bdd
					team = "Business Advisory Partner";
					round = "Business Advisory and support service";
					applicationNumber = startupApplicationModel.getApplicationno();
					application = "BDD First connect Details";
					hashmap.put("team", team);
					hashmap.put("round", round);
					hashmap.put("applicationNumber", applicationNumber);
					hashmap.put("application", application);
					teamEmails = userRepository.getEmailListByRole(true, 10);
					if (teamEmails != null && teamEmails.size() > 0) {
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "APPLICATION_FIRST_CONNECT_DETAILS_SUBMITTED",
								"scst");
					}
				} else if (startupDeclarationDTO.getScstStatus() == 2) {
					team = "BDD team";
					round = "Deep Dive Business Advisory and support service";
					application = "BDD Deep Dive Details";
					hashmap.put("team", team);
					hashmap.put("round", round);
					applicationNumber = startupApplicationModel.getApplicationno();
					hashmap.put("applicationNumber", applicationNumber);
					hashmap.put("application", application);
					startupPartnerModel2.setSelected(8);
					toStatus = 8;
					// bdd
					teamEmails = userRepository.getEmailListByRole(true, 10);
					if (teamEmails != null && teamEmails.size() > 0) {
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "APPLICATION_DEEPDIVE_DETAILS_SUBMITTED",
								"scst");
					}
				} else if (startupDeclarationDTO.getScstStatus() == 3) {
					toStatus = 17;
					// ldd fdd

					applicationNumber = startupApplicationModel.getApplicationno();
					startupPartnerModel2.setSelected(17);

					List<String> ddEmails = userRepository.getEmailListByRole(true, 14);
					List<String> fddEmails = userRepository.getEmailListByRole(true, 15);

					if (ddEmails != null && ddEmails.size() > 0) {
						HashMap<String, String> lddhashmap = new HashMap<>();
						team = "Legal Due Diligence Partner";
						round = "Legal Due Diligence services";
						application = "DD Details";

						lddhashmap.put("team", team);
						lddhashmap.put("round", round);
						lddhashmap.put("applicationNumber", applicationNumber);
						lddhashmap.put("startupname", userModel.getName());

						emailUtilV2.sendEmailAsList(ddEmails, lddhashmap, "APPLICATION_DD_DETAILS_SUBMITTED", "scst");
					}
					if (fddEmails != null && fddEmails.size() > 0) {
						HashMap<String, String> fddhashmap = new HashMap<>();

						team = "Financial Due Diligence Partner";
						round = "Financial Due Diligence services";
						application = "DD Details";

						fddhashmap.put("team", team);
						fddhashmap.put("round", round);
						fddhashmap.put("applicationNumber", applicationNumber);
						fddhashmap.put("startupname", userModel.getName());

						emailUtilV2.sendEmailAsList(fddEmails, fddhashmap, "APPLICATION_DD_DETAILS_SUBMITTED", "scst");
					}
				} else if (startupDeclarationDTO.getScstStatus() == 4) {
					startupPartnerModel2.setSelected(21);
					toStatus = 21;
				} else if (startupDeclarationDTO.getScstStatus() == 30) {
					applicationNumber = startupApplicationModel.getApplicationno();
					hashmap.put("team", team);
					hashmap.put("round", round);
					hashmap.put("applicationNumber", applicationNumber);
					if (startupPartnerModel2.getSelected() == 4) {
						teamEmails = userRepository.getEmailListByRole(true, 11);
						startupApplicationModel.setEdit(true);
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "NOTIFY_MENTOR", "scst");
					} else if (startupPartnerModel2.getSelected() == 9 || startupPartnerModel2.getSelected() == 12
							|| startupPartnerModel2.getSelected() == 14 || startupPartnerModel2.getSelected() == 23
							|| startupPartnerModel2.getSelected() == 30) {
						teamEmails = userRepository.getEmailListByRole(true, 11);
						startupApplicationModel.setEdit(true);
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "NOTIFY_MENTOR", "scst");
					}
				} else if (startupDeclarationDTO.getScstStatus() == 31) {
					toStatus = 31;
					startupApplicationModel.setEdit(false);
					// ldd fdd

					applicationNumber = startupApplicationModel.getApplicationno();
					startupPartnerModel2.setSelected(31);
					List<String> ddEmails = userRepository.getEmailListByRole(true, 14);
					List<String> fddEmails = userRepository.getEmailListByRole(true, 15);

					if (ddEmails != null && ddEmails.size() > 0) {
						HashMap<String, String> lddhashmap = new HashMap<>();
						team = "Legal Due Diligence Partner";
						round = "Legal Due Diligence CP(Condition Precedent) services";
						application = "DD Details";

						lddhashmap.put("team", team);
						lddhashmap.put("round", round);
						lddhashmap.put("applicationNumber", applicationNumber);
						lddhashmap.put("startupname", userModel.getName());

						emailUtilV2.sendEmailAsList(ddEmails, lddhashmap, "APPLICATION_CP_DETAILS_SUBMITTED", "scst");
					}
					if (fddEmails != null && fddEmails.size() > 0) {
						HashMap<String, String> fddhashmap = new HashMap<>();

						team = "Financial Due Diligence Partner";
						round = "Financial Due Diligence CP(Condition Precedent) services";
						application = "DD Details";

						fddhashmap.put("team", team);
						fddhashmap.put("round", round);
						fddhashmap.put("applicationNumber", applicationNumber);
						fddhashmap.put("startupname", userModel.getName());

						emailUtilV2.sendEmailAsList(fddEmails, fddhashmap, "APPLICATION_CP_DETAILS_SUBMITTED", "scst");
					}
				} else if (startupDeclarationDTO.getScstStatus() == 32) {
					toStatus = 32;
					startupApplicationModel.setEdit(false);
					startupPartnerModel2.setSelected(32);

					// CS

				} else if (startupDeclarationDTO.getScstStatus() == 29) {
					startupPartnerModel2.setStartupname(userModel.getName());
					startupPartnerModel2.setEntitytype(startupApplicationModel.getEntitytype());

				}
				startupPartnerModel2.setModifiedby(jwtTokenUtil.getUserName());
				startupPartnerModel2.setModifiedtimestamp(ZonedDateTime.now());
				startupPartnerModel2 = startupPartnerRepository.save(startupPartnerModel2);

				startupStatusHistory = StartupStatusHistoryModel.builder().fromStatus(fromStatus).toStatus(toStatus)
						.startupId(startupPartnerModel2.getStartupid()).active(true)
						.createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now()).build();

				if (startupStatusHistory.getFromStatus() != startupStatusHistory.getToStatus()) {
					startupStatusHistoryRepository.save(startupStatusHistory);
				}
				activityUtil.startupStatusHistoryActivitySave(startupStatusHistory);
			} else {
				StartupPartnerModel startupPartnerModelround1 = startupPartnerRepository
						.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 1, "scst",
								true);
				if (startupPartnerModelround1 != null) {
					if (startupDeclarationDTO.getScstStatus() == 29) {
						startupPartnerModelround1.setStartupname(userModel.getName());
						startupPartnerModelround1.setEntitytype(startupApplicationModel.getEntitytype());
						startupPartnerModelround1.setModifiedby(jwtTokenUtil.getUserName());
						startupPartnerModelround1.setModifiedtimestamp(ZonedDateTime.now());
						startupPartnerRepository.save(startupPartnerModelround1);
					}
				}
			}
			startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);
		}
		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowActivityModel workflowActivityModel = WorkflowActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Application Submitted by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowActivityRepository.save(workflowActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupDetailsDTO> startupDetailsGet() {

		StartupDetailsDTO startupDetailsDTO = new StartupDetailsDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupDetailsDTO = StartupDetailsDTO.builder().id(startupApplicationModel.getId())
					.userId(startupApplicationModel.getUserid()).entityType(startupApplicationModel.getEntitytype())
					.startupName(userModel.getName()).startupPhone(userModel.getPhone())
					.startupEmail(userModel.getEmail()).entityTypeOther(startupApplicationModel.getEntitytypeother())
					.incorporatedDate(startupApplicationModel.getIncorporateddate())
					.applicationNo(startupApplicationModel.getApplicationno())
					.sector(startupApplicationModel.getSector()).website(startupApplicationModel.getWebsite())
					.linkedIn(startupApplicationModel.getLinkedin()).country(startupApplicationModel.getCountry())
					.city(startupApplicationModel.getCity()).state(startupApplicationModel.getState())
					.startupStage(startupApplicationModel.getStartupstage())
					.briefProposedSolution(startupApplicationModel.getBriefproposedsolution())
					.briefProblemStatement(startupApplicationModel.getBriefproblemstatement())
					.briefStartupDescription(startupApplicationModel.getBriefstartupdescription())
					.startupCategory(startupApplicationModel.getStartupcategory())
					.dpiitRegistered(startupApplicationModel.getDpiitregistered())
					.dpiitRegNumber(startupApplicationModel.getDpiitregnumber())
					.address(startupApplicationModel.getAddress()).pincode(startupApplicationModel.getPincode())
					.certificateNumber(startupApplicationModel.getCertificatenumber())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc())
					.uniqueDesc(startupApplicationModel.getUniquedesc())
					.fundProjection(startupApplicationModel.getFundprojection())
					.tanseedCohortData(startupApplicationModel.getTanseedcohortdata())
					.supportRequired(startupApplicationModel.getSupportrequired())
					.furtherSupport(startupApplicationModel.getFurthersupport())
					.moaDocName(startupApplicationModel.getMoadocname())
					.panNumber(startupApplicationModel.getPannumber())
					.partnershipDeedName(startupApplicationModel.getPartnershipdeedname())
					.currentgrowthStage(startupApplicationModel.getCurrentgrowthstage())
					.superEdit(startupApplicationModel.isSuperedit())
					.companyRegisteredName(startupApplicationModel.getCompanyregisteredname()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				startupDetailsDTO.setStatus(startupPartnerModel.getSelected());
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupDetailsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupDetailsDTO.setEditForm(startupApplicationModel.isEdit());
			}
			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

				String fileName = startupApplicationModel.getStartuplogoname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupDetailsDTO.setStartupLogoName(preSignedFileUrl);
					startupDetailsDTO.setStartupLogo("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()
					&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {

				if (startupApplicationModel.getMoadocname() != null
						&& !startupApplicationModel.getMoadocname().isEmpty()) {

					String fileName = startupApplicationModel.getMoadocname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDetailsDTO.setMoaDocName(preSignedFileUrl);
						startupDetailsDTO.setMoaDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupApplicationModel.getIncorpcertificatename() != null
						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getIncorpcertificatename();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDetailsDTO.setInCorpCertificateName(preSignedFileUrl);
						startupDetailsDTO.setInCorpCertificate("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}

			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()
					&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {

				if (startupApplicationModel.getPartnershipdeedname() != null
						&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {

					String fileName = startupApplicationModel.getPartnershipdeedname();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDetailsDTO.setPartnershipDeedName(preSignedFileUrl);
						startupDetailsDTO.setPartnershipDeed("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}

			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()
					&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Proprietorship")) {

				if (startupApplicationModel.getUdayamcertificatename() != null
						&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getUdayamcertificatename();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDetailsDTO.setUdayamCertificateName(preSignedFileUrl);
						startupDetailsDTO.setUdayamCertificate("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}

			if (startupApplicationModel.getDpiitregistered() != null
					&& startupApplicationModel.getDpiitregistered() == true) {
				if (startupApplicationModel.getDpiitcertificatename() != null
						&& !startupApplicationModel.getDpiitcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getDpiitcertificatename();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDetailsDTO.setDpiitCertificateName(preSignedFileUrl);
						startupDetailsDTO.setDpiitCertificate("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}

		} else {
			startupDetailsDTO = StartupDetailsDTO.builder().startupName(userModel.getName()).editForm(true)
					.startupPhone(userModel.getPhone()).startupEmail(userModel.getEmail()).id(0)
					.userId(userModel.getId()).build();
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDetailsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupDetailsDTO>(startupDetailsDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupFundingAndFinancialsDTO> fundingAndFinancialsGet() {

		StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO = new StartupFundingAndFinancialsDTO();
		List<StartupFundHistoryDTO> startupFundHistoryDTOList = new ArrayList<StartupFundHistoryDTO>();
		List<StartupFundingProgramsDTO> startupFundingProgramsDTOList = new ArrayList<StartupFundingProgramsDTO>();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {

			startupFundingAndFinancialsDTO = StartupFundingAndFinancialsDTO.builder()
					.id(startupApplicationModel.getId()).userId(startupApplicationModel.getUserid())
					.revenueTurnover(startupApplicationModel.getRevenueturnover())
					.tentativeValuation(startupApplicationModel.getTentativevaluation())
					.preferredInvestorType(startupApplicationModel.getPrefinvestortype() != null
							? Arrays.asList(startupApplicationModel.getPrefinvestortype().split("#"))
							: null)
					.investTicketSize(startupApplicationModel.getInvestticketsize())
					.investmentInstrumentType(startupApplicationModel.getInvestmentinstrumenttype() != null
							? Arrays.asList(startupApplicationModel.getInvestmentinstrumenttype().split("#"))
							: null)
					.roundsfinancing(startupApplicationModel.getRoundsfinancing() != null
							? Arrays.asList(startupApplicationModel.getRoundsfinancing().split("#"))
							: null)
					.revenueStage(startupApplicationModel.getRevenustage())
					.annualRevenue(startupApplicationModel.getAnnualrevenue())
					.monthlyBurnRate(startupApplicationModel.getMonthlyburnrate())
					.totalFundsRaised(startupApplicationModel.getTotalfundsraised())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc())
					.partofAccProg(startupApplicationModel.isPartofaccprog())
					.accProgName(startupApplicationModel.getAccprogname())
					.fundAmount(startupApplicationModel.getFundAmount())
					.fundProjection(startupApplicationModel.getFundprojection())
					.superEdit(startupApplicationModel.isSuperedit())
					.currentGrowthStage(startupApplicationModel.getCurrentgrowthstage()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupFundingAndFinancialsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupFundingAndFinancialsDTO.setEditForm(startupApplicationModel.isEdit());
			}

			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

				String fileName = startupApplicationModel.getPitchdeckname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupFundingAndFinancialsDTO.setPitchDeckName(preSignedFileUrl);
					startupFundingAndFinancialsDTO.setPitchDeck("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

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
				startupFundingAndFinancialsDTO.setStartupFundingPrograms(startupFundingProgramsDTOList);
			}

			List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
				for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {
					StartupFundHistoryDTO startupFundHistoryDTO = StartupFundHistoryDTO.builder()
							.id(startupFundHistoryModel.getId()).fundRaised(startupFundHistoryModel.getFundraised())
							.organisationName(startupFundHistoryModel.getOrganisationname())
							.remarks(startupFundHistoryModel.getRemarks())
							.instrumentType(startupFundHistoryModel.getInstrumenttype())
							.externalFunding(startupFundHistoryModel.getExternalfunding()).build();

					startupFundHistoryDTOList.add(startupFundHistoryDTO);
				}
				startupFundingAndFinancialsDTO.setFundHistory(startupFundHistoryDTOList);
			}

			List<StartupFundUtilizationModel> startupFundUtilizationModelList = startupFundUtilizationRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundUtilizationModelList != null && startupFundUtilizationModelList.size() > 0) {
				List<StartupFundUtilisationDTO> startupFundUtilisationDTOList = startupFundUtilizationModelList.stream()
						.map(model -> {
							StartupFundUtilisationDTO startupFundUtilisationDTO = StartupFundUtilisationDTO.builder()
									.id(model.getId()).amount(model.getAmount()).expenses(model.getExpenses()).build();
							return startupFundUtilisationDTO;
						}).collect(Collectors.toList());

				startupFundingAndFinancialsDTO.setStartupfundutilization(startupFundUtilisationDTOList);
			}
		} else {
			startupFundingAndFinancialsDTO.setEditForm(true);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupFundingAndFinancialsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupFundingAndFinancialsDTO>(startupFundingAndFinancialsDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupTeamDTO> teamGet() {

		StartupTeamDTO startupTeamDTO = new StartupTeamDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupTeamDTO = StartupTeamDTO.builder().id(startupApplicationModel.getId())
					.userid(startupApplicationModel.getUserid())
					.currentEmployeePresent(startupApplicationModel.getCurrentemployeepresent())
					.superEdit(startupApplicationModel.isSuperedit())
					.holdingSharegt50(startupApplicationModel.getHoldingsharegt50())
					.teamMemebers(startupApplicationModel.getTeammemebers()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupTeamDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupTeamDTO.setEditForm(startupApplicationModel.isEdit());
			}

			if (startupApplicationModel.getEmployeeroles() != null
					&& !startupApplicationModel.getEmployeeroles().isEmpty()) {
				startupTeamDTO.setEmployeeRoles(Stream.of(startupApplicationModel.getEmployeeroles().split(","))
						.map(String::valueOf).collect(Collectors.toList()));
			}

			List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.experience(startupFoundersModel.getExperience())
							.education(startupFoundersModel.getEducation()).id(startupFoundersModel.getId())
							.name(startupFoundersModel.getName()).linkedIn(startupFoundersModel.getLinkedin())
							.brief(startupFoundersModel.getBrief()).email(startupFoundersModel.getEmail())
							.phone(startupFoundersModel.getPhone()).community(startupFoundersModel.getCommunity())
							.caste(startupFoundersModel.getCaste())
							.holdingSharegt50(startupFoundersModel.isHoldingsharegt50())
							.gender(startupFoundersModel.getGender()).mentorName(startupFoundersModel.getMentorname())
							.aadharConcern(startupFoundersModel.isAadharconcern())
							.aadhaarNumber(startupFoundersModel.getAadhaarnumber())
							.panConcern(startupFoundersModel.isPanconcern())
							.differentlyAbled(startupFoundersModel.isDifferentlyabled())
							.panNumber(startupFoundersModel.getPannumber())
							.cumulativePercent(startupFoundersModel.getCumulativepercent())
							.casteOthers(startupFoundersModel.getCasteothers())
							.designation(startupFoundersModel.getDesignation())
							.companiesOwned(startupFoundersModel.getCompaniesowned())
							.communityCertificateNo(startupFoundersModel.getCommunitycertificateno())
							.nri(startupFoundersModel.isNri()).passport(startupFoundersModel.getPassport()).build();

					if (startupFoundersModel.getProfilepicture() != null
							&& !startupFoundersModel.getProfilepicture().isEmpty()) {

						String fileName = startupFoundersModel.getProfilepicture();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setProfilePictureName(preSignedFileUrl);
							startupFoundersDTO.setProfilePicture("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}

					if (startupFoundersModel.getCommunitycertificate() != null
							&& !startupFoundersModel.getCommunitycertificate().isEmpty()) {

						String fileName = startupFoundersModel.getCommunitycertificate();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupFoundersDTO.setCommunityCertificateName(preSignedFileUrl);
							startupFoundersDTO.setCommunityCertificate("something".getBytes());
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
							startupFoundersDTO.setAadharCertificate("something".getBytes());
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
							startupFoundersDTO.setPanDoc("something".getBytes());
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
				startupTeamDTO.setStartupFounders(startupFoundersDTOList);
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
				startupTeamDTO.setStartupAdvisories(startupFounderDTOList);
			}
			List<StartupTeamDetailsDTO> startupTeamDetailsDTOList = new ArrayList<StartupTeamDetailsDTO>();
			List<StartupTeamDetailsModel> startupTeamDetailsModelList = startupTeamDetailsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupTeamDetailsModelList != null && startupTeamDetailsModelList.size() > 0) {
				for (StartupTeamDetailsModel startupTeamDetailsModel : startupTeamDetailsModelList) {
					StartupTeamDetailsDTO startupTeamDetailsDTO = StartupTeamDetailsDTO.builder()
							.id(startupTeamDetailsModel.getId()).name(startupTeamDetailsModel.getName())
							.role(startupTeamDetailsModel.getRole())
							.responsibility(startupTeamDetailsModel.getResponsibility())
							.education(startupTeamDetailsModel.getEducation())
							.professionalExperience(startupTeamDetailsModel.getProfessionalexperience())
							.relevantExperience(startupTeamDetailsModel.getRelevantexperience()).build();
					startupTeamDetailsDTOList.add(startupTeamDetailsDTO);
				}
				startupTeamDTO.setStartupTeams(startupTeamDetailsDTOList);
			}
		} else {
			startupTeamDTO.setEditForm(true);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupTeamDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupTeamDTO>(startupTeamDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupIncubationAccProgramDTO> incubationAccProgramGet() {

		StartupIncubationAccProgramDTO startupIncubationAccProgram = new StartupIncubationAccProgramDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupIncubationAccProgram = StartupIncubationAccProgramDTO.builder().id(startupApplicationModel.getId())
					.userId(startupApplicationModel.getUserid())
					.currentlyIncubated(startupApplicationModel.getCurrentlyincubated())
					.incubationCenterName(startupApplicationModel.getIncubationcentername())
					.patented(startupApplicationModel.getPatented())
					.receivingSupport(startupApplicationModel.getReceivingsupport())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.superEdit(startupApplicationModel.isSuperedit())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupIncubationAccProgram.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupIncubationAccProgram.setEditForm(startupApplicationModel.isEdit());
			}

			if (startupApplicationModel.getIncubationagreement() != null
					&& !startupApplicationModel.getIncubationagreement().isEmpty()) {
				String fileName = startupApplicationModel.getIncubationagreement();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupIncubationAccProgram.setIncubationAgreementName(preSignedFileUrl);
					startupIncubationAccProgram.setIncubationAgreement("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			List<StartupPatentsModel> startupPatentsModelList = startupPatentsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupPatentsModelList != null && startupPatentsModelList.size() > 0) {

				List<StartupPatentsDTO> startupPatentsDTOList = startupPatentsModelList.stream().map(model -> {
					StartupPatentsDTO startupPatentsDTO = StartupPatentsDTO.builder().id(model.getId())
							.name(model.getName()).number(model.getNumber()).stage(model.getStage()).build();

					if (model.getDocname() != null && !model.getDocname().isEmpty()) {

						String fileName = model.getDocname();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupPatentsDTO.setDocname(preSignedFileUrl);
							startupPatentsDTO.setDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					return startupPatentsDTO;
				}).collect(Collectors.toList());

				startupIncubationAccProgram.setPatents(startupPatentsDTOList);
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
				startupIncubationAccProgram.setOrganizationalSupport(organizationalSupportDTOlist);
			}
		} else {
			startupIncubationAccProgram.setEditForm(true);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupIncubationAccProgram.setResponse(responseDTO);

		return new ResponseEntity<StartupIncubationAccProgramDTO>(startupIncubationAccProgram, HttpStatus.OK);
	}

	public ResponseEntity<StartupProductAndMarketDTO> productAndMarketGet() {

		StartupProductAndMarketDTO startupProductAndMarketDTO = new StartupProductAndMarketDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupProductAndMarketDTO = StartupProductAndMarketDTO.builder().id(startupApplicationModel.getId())
					.userid(startupApplicationModel.getUserid()).about(startupApplicationModel.getAbout())
					.intellectualProps(startupApplicationModel.getIntellectualprops())
					.marketAnalysis(startupApplicationModel.getMarketanalysis())
					.technologyStack(startupApplicationModel.getTechnologystack() != null
							? Arrays.asList(startupApplicationModel.getTechnologystack().split("#"))
							: null)
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc())
					.overviewOfProduct(startupApplicationModel.getOverviewofproduct())
					.productOrServiceTested(startupApplicationModel.getProductorservicetested())
					.productOrServiceTestedDesc(startupApplicationModel.getProductorservicetesteddesc())
					.superEdit(startupApplicationModel.isSuperedit())
					.productOrServiceUnique(startupApplicationModel.getProductorserviceunique()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupProductAndMarketDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupProductAndMarketDTO.setEditForm(startupApplicationModel.isEdit());
			}

			if (startupApplicationModel.getProductorservicetested() != null
					&& startupApplicationModel.getProductorservicetested() == true) {
				if (startupApplicationModel.getTestingreports() != null
						&& !startupApplicationModel.getTestingreports().isEmpty()) {

					String fileName = startupApplicationModel.getTestingreports();

					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupProductAndMarketDTO.setTestingReportName(preSignedFileUrl);
						startupProductAndMarketDTO.setTestingReport("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}

			if (startupApplicationModel.getProductoverview() != null
					&& !startupApplicationModel.getProductoverview().isEmpty()) {

				String fileName = startupApplicationModel.getProductoverview();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupProductAndMarketDTO.setProductOverviewName(preSignedFileUrl);
					startupProductAndMarketDTO.setProductOverview("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getSolutionprocessdiag() != null
					&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {

				String fileName = startupApplicationModel.getSolutionprocessdiag();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupProductAndMarketDTO.setSolutionProcessDiagName(preSignedFileUrl);
					startupProductAndMarketDTO.setSolutionProcessDiag("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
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
							startupProductsDTO.setProductImage("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					StartupProductsDTOList.add(startupProductsDTO);
				}
				startupProductAndMarketDTO.setProducts(StartupProductsDTOList);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupProductAndMarketDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupProductAndMarketDTO>(startupProductAndMarketDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupBusinessStrategyDTO> businessStrategyGet() {

		StartupBusinessStrategyDTO startupBusinessStrategyDTO = new StartupBusinessStrategyDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupBusinessStrategyDTO = StartupBusinessStrategyDTO.builder().id(startupApplicationModel.getId())
					.userid(startupApplicationModel.getUserid())
					.businessModel(startupApplicationModel.getBusinessmodel())
					.revenueGenerationModel(startupApplicationModel.getRevenuegenerationmodel())
					.marketingStrategy(startupApplicationModel.getMarketingstrategy())
					.customerAcquisitionCost(startupApplicationModel.getCustomeracquisitioncost())
					.lifeTimeValue(startupApplicationModel.getLifetimevalue())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc())
					.problemAffectCustomers(startupApplicationModel.getProblemaffectcustomers())
					.customerAcquisitionTimeline(startupApplicationModel.getCustomeracquisitiontimeline())
					.deliveryOrOneTimeSalespart(startupApplicationModel.isDeliveryoronetimesalespart())
					.manufactureComponents(startupApplicationModel.isManufacturecomponents())
					.validationPurposes(startupApplicationModel.getValidationpurposes())
					.existingCustomerPresent(startupApplicationModel.getExistingcustomerpresent())
					.briefProblemStatement(startupApplicationModel.getBriefproblemstatement())
					.unitCosts(startupApplicationModel.getUnitcosts())
					.problemIdentified(startupApplicationModel.getProblemidentified())
					.solutionAddressProblem(startupApplicationModel.getSolutionaddressproblem())
					.briefProposedSolution(startupApplicationModel.getBriefproposedsolution())
					.lettersFromPotentialCustomers(startupApplicationModel.getLettersfrompotentialcustomers() != null
							? startupApplicationModel.getLettersfrompotentialcustomers()
							: null)
					.superEdit(startupApplicationModel.isSuperedit())
					.customerDetails(startupApplicationModel.getCustomerdetails()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupBusinessStrategyDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupBusinessStrategyDTO.setEditForm(startupApplicationModel.isEdit());
			}

			if (startupApplicationModel.getLetterofintent() != null
					&& !startupApplicationModel.getLetterofintent().isEmpty()) {

				String fileName = startupApplicationModel.getLetterofintent();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupBusinessStrategyDTO.setLetterOfIntentName(preSignedFileUrl);
					startupBusinessStrategyDTO.setLetterOfIntent("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getSolutionprocessdiag() != null
					&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {

				String fileName = startupApplicationModel.getSolutionprocessdiag();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupBusinessStrategyDTO.setSolutionProcessDiagName(preSignedFileUrl);
					startupBusinessStrategyDTO.setSolutionProcessDiag("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			List<StartupBusinessCustomerModel> startupBusinessCustomerModelList = startupBusinessCustomerRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			List<StartupBusinessCustomerDTO> startupBusinessCustomerDTOList = new ArrayList<>();
			if (startupBusinessCustomerModelList != null) {
				for (StartupBusinessCustomerModel startupBusinessModel : startupBusinessCustomerModelList) {
					StartupBusinessCustomerDTO startupBusinessCustomerDTO = StartupBusinessCustomerDTO.builder()
							.id(startupBusinessModel.getId()).name(startupBusinessModel.getName())
							.email(startupBusinessModel.getEmail()).phone(startupBusinessModel.getPhone())
							.canContact(startupBusinessModel.getCancontact())
							.location(startupBusinessModel.getLocation()).build();
					startupBusinessCustomerDTOList.add(startupBusinessCustomerDTO);
				}
				startupBusinessStrategyDTO.setStartupBusinessCustomers(startupBusinessCustomerDTOList);
			}

			/*
			 * if (startupApplicationModel.getOverviewdocument() != null &&
			 * !startupApplicationModel.getOverviewdocument().isEmpty()) {
			 * 
			 * String fileName = startupApplicationModel.getOverviewdocument();
			 * 
			 * String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName); if
			 * (!preSignedFileUrl.isEmpty()) {
			 * startupBusinessStrategyDTO.setOverviweDocumentName(preSignedFileUrl);
			 * startupBusinessStrategyDTO.setOverviweDocument("something".getBytes()); }
			 * else { logger.warn("Get Image File URL Failed " + fileName); } }
			 */
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupBusinessStrategyDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupBusinessStrategyDTO>(startupBusinessStrategyDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupTractionAndAchievementDTO> tractionAndAchievementGet() {

		StartupTractionAndAchievementDTO startupTractionAndAchievementDTO = new StartupTractionAndAchievementDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupTractionAndAchievementDTO = StartupTractionAndAchievementDTO.builder()
					.id(startupApplicationModel.getId()).userId(startupApplicationModel.getUserid())
					.noOfCustomers(startupApplicationModel.getNoofcustomers())
					.growthRate(startupApplicationModel.getGrowthrate())
					.majorAchievements(startupApplicationModel.getMajorachievements())
					.testimonial(startupApplicationModel.getTestimonial())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc())
					.PartTimeEmployee(startupApplicationModel.getParttimeemployee())
					.fullTimeEmployee(startupApplicationModel.getFulltimeemployee())
					.accelatorProgramName(startupApplicationModel.getAccelatorprogramname())
					.currentlyAccelator(startupApplicationModel.isCurrentlyaccelator())
					.linkToLinkedIn(startupApplicationModel.getLinktolinkedin())
					.superEdit(startupApplicationModel.isSuperedit())
					.linkToMedia(startupApplicationModel.getLinktomedia()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9)
						|| (startupPartnerModel.getSelected() == 12) || (startupPartnerModel.getSelected() == 19))
						&& startupApplicationModel.isEdit()) {
					startupTractionAndAchievementDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupTractionAndAchievementDTO.setEditForm(startupApplicationModel.isEdit());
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
				startupTractionAndAchievementDTO.setTractions(startupTractionsDTOList);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupTractionAndAchievementDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupTractionAndAchievementDTO>(startupTractionAndAchievementDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupFundingUtilisationDTO> fundingUtilisationGet() {

		StartupFundingUtilisationDTO startupFundingUtilisationDTO = new StartupFundingUtilisationDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupFundingUtilisationDTO = StartupFundingUtilisationDTO.builder().id(startupApplicationModel.getId())
					.userId(startupApplicationModel.getUserid())
					.previousFundingRounds(startupApplicationModel.getPreviousfundingrounds())
					.fundingRequest(startupApplicationModel.getFundingrequest())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.superEdit(startupApplicationModel.isSuperedit())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9)
						|| (startupPartnerModel.getSelected() == 12) || (startupPartnerModel.getSelected() == 19))
						&& startupApplicationModel.isEdit()) {
					startupFundingUtilisationDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupFundingUtilisationDTO.setEditForm(startupApplicationModel.isEdit());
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
				startupFundingUtilisationDTO.setFundPurposeAmount(StartupFundDetailsDTOList);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupFundingUtilisationDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupFundingUtilisationDTO>(startupFundingUtilisationDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupSupportingDocDTO> supportingDocGet() {

		StartupSupportingDocDTO startupSupportingDocDTO = new StartupSupportingDocDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupSupportingDocDTO = StartupSupportingDocDTO.builder().id(startupApplicationModel.getId())
					.userid(startupApplicationModel.getUserid())
					.elevatorPitch(startupApplicationModel.getElevatorpitch())
					.videoPitchLink(startupApplicationModel.getVideopitchlink())
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.supportRequired(startupApplicationModel.getSupportrequired())
					.furtherSupport(startupApplicationModel.getFurthersupport())
					.holdIP(startupApplicationModel.isHoldip()).superEdit(startupApplicationModel.isSuperedit())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc()).build();

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9)
						|| (startupPartnerModel.getSelected() == 12) || (startupPartnerModel.getSelected() == 19))
						&& startupApplicationModel.isEdit()) {
					startupSupportingDocDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupSupportingDocDTO.setEditForm(startupApplicationModel.isEdit());
			}

			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

				String fileName = startupApplicationModel.getPitchdeckname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setPitchDeckName(preSignedFileUrl);
					startupSupportingDocDTO.setPitchDeck("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getFinancialprojectionsname() != null
					&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {

				String fileName = startupApplicationModel.getFinancialprojectionsname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setFinancialProjectionsName(preSignedFileUrl);
					startupSupportingDocDTO.setFinancialProjections("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getUserdataname() != null
					&& !startupApplicationModel.getUserdataname().isEmpty()) {

				String fileName = startupApplicationModel.getUserdataname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setUserDataName(preSignedFileUrl);
					startupSupportingDocDTO.setUserData("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getAnalysisreportname() != null
					&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {

				String fileName = startupApplicationModel.getAnalysisreportname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setAnalysisReportName(preSignedFileUrl);
					startupSupportingDocDTO.setAnalysisReport("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getSupportingdocname() != null
					&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

				String fileName = startupApplicationModel.getSupportingdocname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setSupportingDocName(preSignedFileUrl);
					startupSupportingDocDTO.setSupportingDoc("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getIpcertificatename() != null
					&& !startupApplicationModel.getIpcertificatename().isEmpty()) {

				String fileName = startupApplicationModel.getIpcertificatename();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setIpCertificateName(preSignedFileUrl);
					startupSupportingDocDTO.setIpCertificate("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupSupportingDocDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupSupportingDocDTO>(startupSupportingDocDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupDeclarationDTO> startupDeclarationGet() {

		StartupDeclarationDTO startupDeclarationDTO = new StartupDeclarationDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		boolean tanseedApplied = false;

		if (startupApplicationModel != null) {

			List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
				for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsList) {
					if (startupFundingProgramsModel.getProgram() != null
							&& !startupFundingProgramsModel.getProgram().isEmpty()) {
						if (startupFundingProgramsModel.getProgram().equalsIgnoreCase("TANSEED 6.0")) {
							tanseedApplied = true;
							break;
						}
					}
				}
			}
			startupDeclarationDTO = StartupDeclarationDTO.builder().id(startupApplicationModel.getId())
					.userId(startupApplicationModel.getUserid()).editForm(startupApplicationModel.isEdit())
					.superEdit(startupApplicationModel.isSuperedit())
					.acceptTermsAndConditions(startupApplicationModel.isAccepttermsandconditions())
					.acceptAgreement(startupApplicationModel.isAcceptagreement())
					.acceptPrivacyPolicy(startupApplicationModel.isAcceptprivacypolicy())
					.acceptTanseedTerms(startupApplicationModel.isAccepttanseedterms()).optedForTanseed(tanseedApplied)
					.uniqueness(startupApplicationModel.getUniqueness())
					.expectedFunding(startupApplicationModel.getExpectedfunding())
					.utilizationDesc(startupApplicationModel.getUtilizationdesc())
					.acceptscstTerms(startupApplicationModel.isAcceptscstterms())
					.acceptNDATerms(startupApplicationModel.isAcceptndaterms()).build();

			List<StartupFoundersModel> startupFoundersModels = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModels != null && startupFoundersModels.size() > 0) {

				Integer totalSharePercentage = startupFoundersRepository.getFoundersTotalPercentage(true,
						startupApplicationModel.getId());
				if (totalSharePercentage != null && totalSharePercentage > 0) {
					if (totalSharePercentage > 100 || totalSharePercentage < 100) {
						throw new TanfundException(ErrorEnum.FOUNDER_SHARE_PERCENTAGE_NOT_EXIST);
					}
				}
			}
		} else {
			startupDeclarationDTO = StartupDeclarationDTO.builder().id(0).userId(0).editForm(true)
					.acceptTermsAndConditions(false).acceptAgreement(false).acceptPrivacyPolicy(false)
					.acceptscstTerms(false).acceptTanseedTerms(false).build();
		}

		if (startupApplicationModel.isAcceptscstterms()) {
			startupDeclarationDTO.setEditForm(false);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDeclarationDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupDeclarationDTO>(startupDeclarationDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupPartnersGetDTO> partnerList(StartupPartnersGetDTO startupPartnersGetDTO) {

		UserModel usersModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		Page<StartupPartnerModel> startupPartnerModelPageList = null;
		Pageable paging = null;
		List<Long> userIdList = null;

		if (startupPartnersGetDTO.getPageNumber() > 0 && startupPartnersGetDTO.getListSize() > 0) {
			paging = PageRequest.of(startupPartnersGetDTO.getPageNumber() - 1, startupPartnersGetDTO.getListSize(),
					Sort.by("partnername").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("partnername").ascending());
		}

		if (startupPartnersGetDTO.getFund().equals("tanfund")) {

			userIdList = userProfileRepository.getUserIdListByProfileNot(5, "StartupTN TANSEED 6.0", true);

		} else if (startupPartnersGetDTO.getFund().equals("tanseed")) {

			userIdList = userProfileRepository.getUserIdListByProfile(5, "StartupTN TANSEED", true);

		} else if (startupPartnersGetDTO.getFund().equals("scst")) {
			userIdList = userRepository.getUsersIdListByRoleAndActive(7, true);
		}

		if (userIdList != null) {

			startupPartnerModelPageList = startupPartnerRepository
					.findByActiveAndStartupidAndPartnerorinvestoridIn(true, usersModel.getId(), userIdList, paging);

			if (startupPartnerModelPageList != null && startupPartnerModelPageList.getContent() != null
					&& startupPartnerModelPageList.getContent().size() > 0) {
				List<StartupPartnerGetDTO> startupPartnerGetDTOList = null;
				if (startupPartnersGetDTO.getFund().equals("scst")) {
					startupPartnerGetDTOList = startupPartnerModelPageList.getContent().stream()
							.map(model -> constructSCSTStartupPartnerModel(model)).collect(Collectors.toList());

					List<StartupBddModel> starutpBDDList = startupBddRepository
							.findByStatusAndStartupidAndActiveAndRound(2,
									startupPartnerModelPageList.getContent().get(0).getStartupid(), true,
									"firstconnect");
					if (starutpBDDList != null && starutpBDDList.size() > 0) {
						startupPartnersGetDTO.setBddClarificationRequested(true);
					}

					starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(2,
							startupPartnerModelPageList.getContent().get(0).getStartupid(), true, "deepdive");
					if (starutpBDDList != null && starutpBDDList.size() > 0) {
						startupPartnersGetDTO.setBddDDClarificationRequested(true);
					}

					List<StartupLddModel> starutpLDDList = startupLddRepository
							.findByStatusAndStartupidAndActiveAndRound(2,
									startupPartnerModelPageList.getContent().get(0).getStartupid(), true, "ldd");
					starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(2,
							startupPartnerModelPageList.getContent().get(0).getStartupid(), true, "ldd");
					if (starutpLDDList != null && starutpLDDList.size() > 0) {
						startupPartnersGetDTO.setLddClarificationRequested(true);
					}

					List<StartupFddModel> starutpFDDList = startupFddRepository
							.findByStatusAndStartupidAndActiveAndRound(2,
									startupPartnerModelPageList.getContent().get(0).getStartupid(), true, "fdd");
					if (starutpFDDList != null && starutpFDDList.size() > 0) {
						startupPartnersGetDTO.setFddClarificationRequested(true);
					}
					List<CPAdditionalInfoHistoryModel> fddCpAdditionalinfohistorymodel = cpAdditionalInforHistoryRepository
							.findByStatusAndStartupidAndTypeAndActive(0,
									startupPartnerModelPageList.getContent().get(0).getStartupid(), "FDD", true);
					if (fddCpAdditionalinfohistorymodel != null && fddCpAdditionalinfohistorymodel.size() > 0) {
						startupPartnersGetDTO.setFddCpClarificationRequested(true);
					} else {
						fddCpAdditionalinfohistorymodel = cpAdditionalInforHistoryRepository
								.findByStatusAndStartupidAndTypeAndActive(4,
										startupPartnerModelPageList.getContent().get(0).getStartupid(), "FDD", true);
						if (fddCpAdditionalinfohistorymodel != null && fddCpAdditionalinfohistorymodel.size() > 0) {
							startupPartnersGetDTO.setFddCpClarificationRequested(true);
						}
					}

					List<CPAdditionalInfoHistoryModel> lddCpAdditionalinfohistorymodel = cpAdditionalInforHistoryRepository
							.findByStatusAndStartupidAndTypeAndActive(0,
									startupPartnerModelPageList.getContent().get(0).getStartupid(), "LDD", true);
					if (lddCpAdditionalinfohistorymodel != null && lddCpAdditionalinfohistorymodel.size() > 0) {
						startupPartnersGetDTO.setLddCpClarificationRequested(true);
					}
					starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(2,
							startupPartnerModelPageList.getContent().get(0).getStartupid(), true, "ldd");
					if (starutpLDDList != null && starutpLDDList.size() > 0) {
						startupPartnersGetDTO.setLddClarificationRequested(true);
					}
				} else {
					startupPartnerGetDTOList = startupPartnerModelPageList.getContent().stream()
							.map(model -> constructStartupPartnerModel(model, startupPartnersGetDTO.getFund()))
							.collect(Collectors.toList());
				}

				startupPartnersGetDTO.setCount(startupPartnerModelPageList.getTotalElements());
				startupPartnersGetDTO.setTotalPages(startupPartnerModelPageList.getTotalPages());
				startupPartnersGetDTO.setStartupPartner(startupPartnerGetDTOList);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<StartupPartnersGetDTO>(startupPartnersGetDTO, HttpStatus.OK);
	}

	private StartupPartnerGetDTO constructSCSTStartupPartnerModel(StartupPartnerModel startupPartner) {

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(startupPartner.getStartupid(), true);

		LocalDate localDate = startupApplicationModel.getCreatedtimestamp().toLocalDate();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		String formattedDate = localDate.format(formatter);

		StartupPartnerGetDTO startupPartnerGetDTO = StartupPartnerGetDTO.builder().id(startupPartner.getId())
				.partnerorInvestorId(startupPartner.getPartnerorinvestorid())
				.partnerComments(startupPartner.getRemarks()).partnerName(startupPartner.getPartnername())
				.selected(startupPartner.getSelected()).additionalInfo(startupPartner.isAdditionalinfo())
				.applicationNo(startupApplicationModel.getApplicationno()).date(formattedDate).build();

		startupPartnerGetDTO.setStatus("In Progress");
		if (startupPartner.getRound() == 1) {
			if (startupPartner.getSelected() == 0) {
				startupPartnerGetDTO.setStatus("Validation Under Process");
			} else if (startupPartner.getSelected() == 2) {
				startupPartnerGetDTO.setStatus("Validation Rejected");
			}
		} else if (startupPartner.getRound() == 2) {
			if (startupPartner.getSelected() == 1) {
				startupPartnerGetDTO.setStatus("Evaluation Under Process");
			} else if (startupPartner.getSelected() == 3) {
				startupPartnerGetDTO
						.setStatus("Recommended to BDD First Connect, Additional Details Input Enabled in Application");
			} else if (startupPartner.getSelected() == 4) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship / Other Schemes");
			} else if (startupPartner.getSelected() == 5) {
				startupPartnerGetDTO.setStatus("BDD First Connect Details Submitted to team");
			} else if (startupPartner.getSelected() == 6) {
				startupPartnerGetDTO.setStatus("BDD First Connect Details Verification Under Process");
			} else if (startupPartner.getSelected() == 7) {
				startupPartnerGetDTO
						.setStatus("Approved for BDD Deep Dive, Additional Details Input Enabled in Application");
			} else if (startupPartner.getSelected() == 8) {
				startupPartnerGetDTO.setStatus("BDD Deep Dive Details Submitted to team");
			} else if (startupPartner.getSelected() == 9) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 10) {
				startupPartnerGetDTO.setStatus("BDD Deep Dive Details Verification Under Process");
			} else if (startupPartner.getSelected() == 11) {
				startupPartnerGetDTO.setStatus("Approved to IC");
			} else if (startupPartner.getSelected() == 12) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 13) {
				startupPartnerGetDTO.setStatus("Approved to PSC");
			} else if (startupPartner.getSelected() == 14) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 15) {
				startupPartnerGetDTO.setStatus("Your Application has been not approved for further process");
			} else if (startupPartner.getSelected() == 16) {
				startupPartnerGetDTO.setStatus("Approved for DD, Additional Details Input Enabled in Application");
			} else if (startupPartner.getSelected() == 17) {
				startupPartnerGetDTO.setStatus("DD Details Submitted by Startup");
			} else if (startupPartner.getSelected() == 18) {
				startupPartnerGetDTO.setStatus("DD Details Verification Under Process");
			} else if (startupPartner.getSelected() == 19) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 20) {
				startupPartnerGetDTO.setStatus("Approved for CP");
			} else if (startupPartner.getSelected() == 28) {
				startupPartnerGetDTO.setStatus("BDD Approval Pending");
			} else if (startupPartner.getSelected() == 21) {
				startupPartnerGetDTO.setStatus("CP Report under Review");
			} else if (startupPartner.getSelected() == 22) {
				startupPartnerGetDTO.setStatus("Approved for Fund Sanction");
			} else if (startupPartner.getSelected() == 24) {
				startupPartnerGetDTO.setStatus("Approved for Fund Disbursement");
			} else if (startupPartner.getSelected() == 25) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 26) {
				startupPartnerGetDTO.setStatus("Approved for CS Stage");
			} else if (startupPartner.getSelected() == 27) {
				startupPartnerGetDTO.setStatus("CS Report Uploaded");
			} else if (startupPartner.getSelected() == 29) {
				startupPartnerGetDTO.setStatus("Your Application has been not approved for further process");
			} else if (startupPartner.getSelected() == 30) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 23) {
				startupPartnerGetDTO.setStatus("You have been Recommended to Mentorship");
			} else if (startupPartner.getSelected() == 31) {
				startupPartnerGetDTO.setStatus("CP Details Submitted");
			} else if (startupPartner.getSelected() == 32) {
				startupPartnerGetDTO.setStatus("CS Details Submitted");
			} else {
				startupPartnerGetDTO.setStatus("In Progress");
			}
		}
		return startupPartnerGetDTO;
	}

	private StartupPartnerGetDTO constructStartupPartnerModel(StartupPartnerModel startupPartner, String fund) {

		StartupPartnerGetDTO startupPartnerGetDTO = StartupPartnerGetDTO.builder().id(startupPartner.getId())
				.partnerorInvestorId(startupPartner.getPartnerorinvestorid())
				.partnerComments(startupPartner.getRemarks()).partnerName(startupPartner.getPartnername())
				.selected(startupPartner.getSelected()).additionalInfo(startupPartner.isAdditionalinfo()).build();
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByIdAndActive(startupPartner.getStartupid(), true);
		if (startupApplicationModel != null) {
			startupPartnerGetDTO.setApplicationNo(startupApplicationModel.getApplicationno());
		}
		;
		List<Long> startupIdList = startupPartnerRepository.getStartupidList2(true,
				startupPartner.getPartnerorinvestorid());
		if (startupIdList != null && startupIdList.size() > 0) {
			if (fund.equalsIgnoreCase("tanfund")) {
				startupPartnerGetDTO.setStatus("Under Review");
			} else if (fund.equalsIgnoreCase("tanseed")) {
				Long panelRoundId1 = 0l;
				Long panelRoundId2 = 0l;
				Long panelRoundId3 = 0l;

				boolean invoke = true;
				// Round 3 Not Promoted
				panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, startupPartner.getPartnerorinvestorid());
				panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, startupPartner.getPartnerorinvestorid());
				if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
					if (panelRoundId3 != panelRoundId1) {
						panelRoundId2 = panelRoundsRepository.getNextPanelRound(true,
								startupPartner.getPartnerorinvestorid(), 1);
						if (panelRoundId2 != null && panelRoundId2 > 0) {
							if (panelRoundId3 != panelRoundId2) {
								StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
										.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3,
												startupPartner.getStartupid(), true, true);
								if (startupPanelRoundModel != null) {
									startupPartnerGetDTO.setStatus("Round 3 Completed");
									invoke = false;
								} else {
									startupPanelRoundModel = startupPanelRoundRepository
											.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3,
													startupPartner.getStartupid(), false, true);
									if (startupPanelRoundModel != null) {
										startupPartnerGetDTO.setStatus("Round 3 Inprogress");
										invoke = false;
									}
								}
							}
						}
					}
				}

				// Round 2
				if (invoke) {
					panelRoundId2 = panelRoundsRepository.getNextPanelRound(true,
							startupPartner.getPartnerorinvestorid(), 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2,
										startupPartner.getStartupid(), true, true);
						if (startupPanelRoundModel != null) {
							startupPartnerGetDTO.setStatus("Round 2 Completed");
							invoke = false;
						} else {
							startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2,
											startupPartner.getStartupid(), false, true);
							if (startupPanelRoundModel != null) {
								startupPartnerGetDTO.setStatus("Round 2 Inprogress");
								invoke = false;
							}
						}
					}
				}

				// Round 1
				if (invoke) {
					panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true,
							startupPartner.getPartnerorinvestorid());
					if (panelRoundId1 != null && panelRoundId1 > 0) {
						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1,
										startupPartner.getStartupid(), true, true);
						if (startupPanelRoundModel != null) {
							startupPartnerGetDTO.setStatus("Round 1 Completed");
							invoke = false;
						} else {
							startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1,
											startupPartner.getStartupid(), false, true);
							if (startupPanelRoundModel != null) {
								startupPartnerGetDTO.setStatus("Round 1 Inprogress");
								invoke = false;
							}
						}
					}
				}
				if (invoke) {
					startupPartnerGetDTO.setStatus("Round 1 Inprogress");
				}
			}
		}
		return startupPartnerGetDTO;
	}

	public ResponseEntity<ResponseDTO> feedback(Long id) {

		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByIdAndActive(id, true);
		UserModel startupDetails = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
		UserModel partnerDetails = userRepository.findByIdAndActive(startupPartnerModel.getPartnerorinvestorid(), true);

		emailUtil.partnerMail("", id, partnerDetails.getEmail(), startupPartnerModel.getPartnername(),
				startupDetails.getEmail(), startupDetails.getName());

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> additionalInfoSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		UserModel startupUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		LinkedHashMap<String, byte[]> pdfHash = new LinkedHashMap<String, byte[]>();
		String docName = "";
		int status = 0;
		boolean resubmit = false;
		AdditionalInfoHistoryModel additionalInfoHistoryModel = additionalInforHistoryRepository
				.findByIdAndActive(startupAdditionalInfoDTO.getId(), true);

		if (additionalInfoHistoryModel != null) {
			if (additionalInfoHistoryModel.getSubmittedtime() != null) {
				resubmit = true;
			}
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByActiveAndStartupidAndFundContains(true, additionalInfoHistoryModel.getStartupid(), "scst");
			if (startupPartnerModel != null) {
				status = additionalInfoHistoryModel.getStatus();
				String existingDocName = additionalInfoHistoryModel.getDocumentName();

				if (!Arrays.equals(startupAdditionalInfoDTO.getAdditionalDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							startupAdditionalInfoDTO.getAdditionalDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (startupAdditionalInfoDTO.getAdditionalDocName().isEmpty()
							|| !startupAdditionalInfoDTO.getAdditionalDocName().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = startupAdditionalInfoDTO.getAdditionalDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

					try {
						docName = awsUtil.saveFile(targetStream, fileName, fileFormat, startupUserModel.getId(),
								"profile");

					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}
					if (docName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (existingDocName != null && !existingDocName.isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(existingDocName, existingDocName, "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + existingDocName);
							}
						}
					}

					additionalInfoHistoryModel.setStatus(startupAdditionalInfoDTO.getStatus());
					additionalInfoHistoryModel.setDocumentName(docName);
					additionalInfoHistoryModel.setSubmittedtime(ZonedDateTime.now());
					additionalInforHistoryRepository.save(additionalInfoHistoryModel);

					UserModel partnerUserModel = userRepository
							.findByIdAndActive(additionalInfoHistoryModel.getUserid(), true);

					StartupStatusHistoryDetailsModel startupStatusHistoryDetails = startupStatusHistoryDetailsRepository
							.getByActiveAndStartupIdAndStatusAndClarification(true,
									additionalInfoHistoryModel.getStartupid(), startupPartnerModel.getSelected(), true,
									additionalInfoHistoryModel.getUserid(), false);
					if (startupStatusHistoryDetails != null) {

						startupStatusHistoryDetails.setResponded(true);
						startupStatusHistoryDetails.setRespondedby(startupUserModel.getUsername());
						startupStatusHistoryDetails.setRespondedtime(ZonedDateTime.now());

						startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
					}

					StartupApplicationModel startupApplicationModel = startupApplicationRepository
							.findByUseridAndActive(startupUserModel.getId(), true);
					if (additionalInfoHistoryModel.getDocumentName() != null
							&& !additionalInfoHistoryModel.getDocumentName().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									additionalInfoHistoryModel.getDocumentName(), "profile");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName1 = additionalInfoHistoryModel.getDocumentName();
							pdfHash.put(fileName1, fileBytes);
						}
					}
					if (startupApplicationModel != null) {
						HashMap<String, String> hashmap = new HashMap<>();
						hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
						hashmap.put("startupname", startupUserModel.getName());

						if (resubmit) {
							if (pdfHash != null && !pdfHash.isEmpty()) {
								emailUtilV2.sendStartupAppPDFMail(partnerUserModel.getEmail(), hashmap, pdfHash,
										"ADDITIONALINFO_REQUESTED_TEAM", "scst");
							} else {
								emailUtilV2.sendEmail(partnerUserModel.getEmail(), hashmap,
										"ADDITIONALINFO_REQUESTED_TEAM", "scst");
							}
						} else {
							if (pdfHash != null && !pdfHash.isEmpty()) {
								emailUtilV2.sendStartupAppPDFMail(partnerUserModel.getEmail(), hashmap, pdfHash,
										"CLARIFICATION_SUBMITTED_TEAM", "scst");
							} else {
								emailUtilV2.sendEmail(partnerUserModel.getEmail(), hashmap,
										"CLARIFICATION_SUBMITTED_TEAM", "scst");
							}

						}
					}
				}
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupAdditionalInfoDTO> additionalInfoGet(Long id) {

		StartupAdditionalInfoDTO startupsSaveDTO = new StartupAdditionalInfoDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByPartnerorinvestoridAndStartupidAndActive(id, userModel.getId(), true);
		if (startupPartnerModel != null) {
			startupsSaveDTO.setComments(startupPartnerModel.getComments());
			startupsSaveDTO.setStartupComments(startupPartnerModel.getStartupcomments());
			startupsSaveDTO.setAdditionalInfo(startupPartnerModel.isAdditionalinfo());

			if (startupPartnerModel.getAdditionaldocname() != null
					&& !startupPartnerModel.getAdditionaldocname().isEmpty()) {
				String fileName = startupPartnerModel.getAdditionaldocname();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupsSaveDTO.setAdditionalDocName(preSignedFileUrl);
					startupsSaveDTO.setAdditionalDoc("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			startupsSaveDTO.setStartupId(startupPartnerModel.getStartupid());
			// startupsSaveDTO.setPartnerorInvestorId(startupPartnerModel.getPartnerorinvestorid());

		} else {
			startupsSaveDTO.setAdditionalInfo(false);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupsSaveDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupAdditionalInfoDTO>(startupsSaveDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupTractionsRemove(Long id) {

		startupTractionsRepository.deleteStartupTractions(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupCustomerTestimonialRemove(Long id) {

		startupCustomerTestimonialRepository.deleteStartupCustomerTestimonial(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFoundersRemove(Long id) {

		startupFoundersRepository.deleteStartupFounders(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupAdvisoriesRemove(Long id) {

		startupAdvisoriesRepository.deleteStartupAdvisories(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupProductsRemove(Long id) {

		startupProductsRepository.deleteStartupProducts(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupSupportOrganisationRemove(Long id) {

		startupSupportOrganisationRepository.deleteStartupOrganizationalSupport(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFundingProgramsRemove(Long id) {

		startupFundingProgramsRepository.deleteStartupFundingPrograms(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFundHistoryRemove(Long id) {

		startupFundHistoryRepository.deleteStartupFundHistory(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFundDetailsRemove(Long id) {

		startupFundDetailsRepository.deleteStartupFundDetails(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupAllDetailsDTO> startupGetAllDetails() {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupAllDetailsDTO startupAllDetailsDTO = getApplicationProgress(userModel.getId());

		if (startupAllDetailsDTO == null) {
			startupAllDetailsDTO = new StartupAllDetailsDTO();
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupAllDetailsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupAllDetailsDTO>(startupAllDetailsDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupAllDetailsDTO> startupAllDetailsICGet() {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupAllDetailsDTO startupAllDetailsDTO = getApplicationProgressIC(userModel.getId());

		if (startupAllDetailsDTO == null) {
			startupAllDetailsDTO = new StartupAllDetailsDTO();
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupAllDetailsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupAllDetailsDTO>(startupAllDetailsDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> startupAppProgressNotification() {
		int total = 0;
		double totalPercent = 0;
		int finalProgress = 0;
		double dividentValue = 9;

		ResponseDTO responseDTO = new ResponseDTO();
		String methodName = "startupAppProgressNotification";

		EmailLogModel emailLogModel = emailLogRepository.getLatestProgressNotifiedMail("OverallProgress");
		if (emailLogModel != null) {
			if (emailLogModel.getSenttime().plusHours(1).isAfter(ZonedDateTime.now())) {
				long minutes = ChronoUnit.MINUTES.between(ZonedDateTime.now(),
						emailLogModel.getSenttime().plusHours(1));
				throw new TanfundException(
						"Email has been sent recently, Please wait for " + minutes + " minutes to send again");
			}
		}

		ScheduledJobLogModel scheduledJobLogModel = ScheduledJobLogModel.builder().initiatedTime(ZonedDateTime.now())
				.build();
		try {
			List<Long> startupUserIdlist = startupApplicationRepository.getIdsByAccepttermsandconditionsAndActive(false,
					true);
			if (startupUserIdlist != null && startupUserIdlist.size() > 0) {
				ArrayList<HashMap<String, Object>> startupsList = new ArrayList<>();

				for (Long userId : startupUserIdlist) {

					StartupAllDetailsDTO startupAllDetailsDTO = getApplicationProgress(userId);

					total = startupAllDetailsDTO.getDetailsPercent()
							+ startupAllDetailsDTO.getFundingFinancialsPercent()
							+ startupAllDetailsDTO.getTeamInfoPercent() + startupAllDetailsDTO.getIncAccDetailsPercent()
							+ startupAllDetailsDTO.getProductMarketPercent()
							+ startupAllDetailsDTO.getBusinessStrategyPercent()
							+ startupAllDetailsDTO.getTractionPercent() + startupAllDetailsDTO.getFundingUtilPercent()
							+ startupAllDetailsDTO.getDocumentsPercent();

					totalPercent = total / dividentValue;
					finalProgress = (int) Math.round(totalPercent);
					UserModel userModel = userRepository.findByIdAndActive(userId, true);
					if (userModel != null) {
						HashMap<String, Object> startupsMap = new HashMap<>();
						startupsMap.put("id", userId);
						startupsMap.put("email", userModel.getEmail());
						startupsMap.put("username", userModel.getUsername());
						startupsMap.put("progress", finalProgress);
						startupsList.add(startupsMap);
					}
				}

				emailUtil.sendStartupProgressEmail("", startupsList);
				scheduledJobLogModel.setName("Scheduled Job");
				scheduledJobLogModel.setCompletionTime(ZonedDateTime.now());
				scheduledJobLogModel.setStatus(true);
				scheduledJobLogModel.setMessage("Email Sent");
			}
		} catch (Exception e) {
			logger.error("Exception in " + " :: " + methodName + " :: " + e.getMessage());
			scheduledJobLogModel.setName("Scheduled Job");
			scheduledJobLogModel.setCompletionTime(ZonedDateTime.now());
			scheduledJobLogModel.setStatus(false);
			scheduledJobLogModel.setMessage("Email Not Sent due to error :: " + e.getMessage());
			responseDTO.setResponseStatus("Success");
		}
		scheduledJobLogRepository.save(scheduledJobLogModel);
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public StartupAllDetailsDTO getApplicationProgress(long id) {

		StartupAllDetailsDTO startupAllDetailsDTO = new StartupAllDetailsDTO();

		int detailsPercent = 0;
		int fundingFinancialsPercent = 0;
		int teamInfoPercent = 0;
		int incAccDetailsPercent = 0;
		int productMarketPercent = 0;
		int businessStrategyPercent = 0;
		int tractionPercent = 0;
		int fundingUtilPercent = 0;
		int documentsPercent = 0;
		double dividentValue = 0;
		double moduleDividentValue = 0;
		int enableSubmitButton = 0;

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);

		if (startupApplicationModel != null) {

			if (startupApplicationModel.isEdit()) {
				if (startupApplicationModel.isAccepttermsandconditions()) {
					enableSubmitButton = 2;
				} else {
					enableSubmitButton = 1;
				}
			}
			// Startup Details
			dividentValue = 6.25;

			if (startupApplicationModel.getIncorporateddate() != null
					&& !startupApplicationModel.getIncorporateddate().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getStartupstage() != null
					&& !startupApplicationModel.getStartupstage().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getSector() != null && !startupApplicationModel.getSector().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getBriefstartupdescription() != null
					&& !startupApplicationModel.getBriefstartupdescription().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getBriefproblemstatement() != null
					&& !startupApplicationModel.getBriefproblemstatement().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getBriefproposedsolution() != null
					&& !startupApplicationModel.getBriefproposedsolution().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getIncorpcertificatename() != null
					&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getWebsite() != null && !startupApplicationModel.getWebsite().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getLinkedin() != null && !startupApplicationModel.getLinkedin().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getCity() != null && !startupApplicationModel.getCity().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getState() != null && !startupApplicationModel.getState().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getCountry() != null && !startupApplicationModel.getCountry().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getSector() != null && !startupApplicationModel.getSector().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getStartupcategory() != null
					&& !startupApplicationModel.getStartupcategory().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			detailsPercent = (int) Math.round(moduleDividentValue);

			// Funding And Financials
			dividentValue = 11.11;
			moduleDividentValue = 0;
			/*
			 * if (startupApplicationModel.getTentativevaluation() != null &&
			 * !startupApplicationModel.getTentativevaluation().isEmpty()) {
			 * moduleDividentValue = moduleDividentValue + dividentValue; } else { if
			 * (enableSubmitButton) { enableSubmitButton = 0; } }
			 */
			if (startupApplicationModel.getPrefinvestortype() != null
					&& !startupApplicationModel.getPrefinvestortype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getInvestticketsize() != null
					&& !startupApplicationModel.getInvestticketsize().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getInvestmentinstrumenttype() != null
					&& !startupApplicationModel.getInvestmentinstrumenttype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getRevenustage() != null
					&& !startupApplicationModel.getRevenustage().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getAnnualrevenue() != null
					&& !startupApplicationModel.getAnnualrevenue().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMonthlyburnrate() != null
					&& !startupApplicationModel.getMonthlyburnrate().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getTotalfundsraised() != null
					&& !startupApplicationModel.getTotalfundsraised().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}

			List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			fundingFinancialsPercent = (int) Math.round(moduleDividentValue);

			// Team Info
			dividentValue = 50;
			moduleDividentValue = 0;
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			List<StartupAdvisoriesModel> startupAdvisoriesModelList = startupAdvisoriesRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			teamInfoPercent = (int) Math.round(moduleDividentValue);

			// Incubator Acc Program
			dividentValue = 50;
			moduleDividentValue = 0;
			/*
			 * if (startupApplicationModel.isCurrentlyincubated()) { moduleDividentValue =
			 * moduleDividentValue + dividentValue; } else { moduleDividentValue =
			 * moduleDividentValue + dividentValue; } if
			 * (startupApplicationModel.isReceivingsupport()) { moduleDividentValue =
			 * moduleDividentValue + dividentValue; } else { moduleDividentValue =
			 * moduleDividentValue + dividentValue; }
			 */
			incAccDetailsPercent = (int) Math.round(100);

			// Product and Market
			dividentValue = 25;
			moduleDividentValue = 0;
			if (startupApplicationModel.getAbout() != null && !startupApplicationModel.getAbout().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getTechnologystack() != null
					&& !startupApplicationModel.getTechnologystack().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getMarketanalysis() != null
					&& !startupApplicationModel.getMarketanalysis().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			List<StartupProductsModel> startupProductsModelList = startupProductsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			productMarketPercent = (int) Math.round(moduleDividentValue);

			// business model
			dividentValue = 33.33;
			moduleDividentValue = 0;
			if (startupApplicationModel.getBusinessmodel() != null
					&& !startupApplicationModel.getBusinessmodel().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getRevenuegenerationmodel() != null
					&& !startupApplicationModel.getRevenuegenerationmodel().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMarketingstrategy() != null
					&& !startupApplicationModel.getMarketingstrategy().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			businessStrategyPercent = (int) Math.round(moduleDividentValue);

			// traction
			dividentValue = 20;
			moduleDividentValue = 0;
			if (startupApplicationModel.getNoofcustomers() != null
					&& !startupApplicationModel.getNoofcustomers().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getGrowthrate() != null && !startupApplicationModel.getGrowthrate().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMajorachievements() != null
					&& !startupApplicationModel.getMajorachievements().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getTestimonial() != null
					&& !startupApplicationModel.getTestimonial().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}

			List<StartupTractionsModel> startupTractionsList = startupTractionsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupTractionsList != null && startupTractionsList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			tractionPercent = (int) Math.round(moduleDividentValue);

			// funding utilization
			dividentValue = 50;
			moduleDividentValue = 0;
			if (startupApplicationModel.getPreviousfundingrounds() != null
					&& !startupApplicationModel.getPreviousfundingrounds().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			List<StartupFundDetailsModel> startupFundDetailsList = startupFundDetailsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			fundingUtilPercent = (int) Math.round(moduleDividentValue);

			// supporting docs
			dividentValue = 14.28;
			moduleDividentValue = 0;
			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getFinancialprojectionsname() != null
					&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getUserdataname() != null
					&& !startupApplicationModel.getUserdataname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getAnalysisreportname() != null
					&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getSupportingdocname() != null
					&& !startupApplicationModel.getSupportingdocname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getElevatorpitch() != null
					&& !startupApplicationModel.getElevatorpitch().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getVideopitchlink() != null
					&& !startupApplicationModel.getVideopitchlink().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			documentsPercent = (int) Math.round(moduleDividentValue);
		}
		startupAllDetailsDTO = StartupAllDetailsDTO.builder().detailsPercent(detailsPercent)
				.fundingFinancialsPercent(fundingFinancialsPercent).teamInfoPercent(teamInfoPercent)
				.incAccDetailsPercent(incAccDetailsPercent).productMarketPercent(productMarketPercent)
				.businessStrategyPercent(businessStrategyPercent).tractionPercent(tractionPercent)
				.fundingUtilPercent(fundingUtilPercent).documentsPercent(documentsPercent)
				.enableSubmitButton(enableSubmitButton).build();

		boolean tanseedApplied = false;
		if (startupApplicationModel != null) {
			List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
				for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsList) {
					if (startupFundingProgramsModel.getProgram() != null
							&& !startupFundingProgramsModel.getProgram().isEmpty()) {
						if (startupFundingProgramsModel.getProgram().equalsIgnoreCase("TANSEED 6.0")) {
							tanseedApplied = true;
							break;
						}
					}
				}
			}
			if (tanseedApplied) {
				/*
				 * if (startupApplicationModel.isEdit()) { if
				 * (startupApplicationModel.isAccepttermsandconditions()) {
				 * startupAllDetailsDTO.setEnableTanseedButton(0); } else {
				 * startupAllDetailsDTO.setEnableTanseedButton(1); } } else {
				 * startupAllDetailsDTO.setEnableTanseedButton(2); }
				 */
				if (startupApplicationModel.isAccepttermsandconditions()) {
					startupAllDetailsDTO.setEnableTanseedButton(2);
				} else {
					startupAllDetailsDTO.setEnableTanseedButton(1);
				}
			} else {
				/*
				 * if (startupApplicationModel.isEdit()) { if
				 * (startupApplicationModel.isAccepttermsandconditions()) {
				 * startupAllDetailsDTO.setEnableTanseedButton(0); } else {
				 * startupAllDetailsDTO.setEnableTanseedButton(1); } } else {
				 * startupAllDetailsDTO.setEnableTanseedButton(0); }
				 */

				if (startupApplicationModel.isAccepttermsandconditions()) {
					startupAllDetailsDTO.setEnableTanseedButton(0);
				} else {
					startupAllDetailsDTO.setEnableTanseedButton(1);
				}
			}
		} else {
			startupAllDetailsDTO.setEnableTanseedButton(1);
		}
		startupAllDetailsDTO.setOptedForTanseed(tanseedApplied);

		return startupAllDetailsDTO;
	}

	public ResponseEntity<ResponseDTO> applyTANSEED() {

		ResponseDTO responseDTO = new ResponseDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		boolean tanseedApplied = false;
		if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
			for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsList) {
				if (startupFundingProgramsModel.getProgram() != null
						&& !startupFundingProgramsModel.getProgram().isEmpty()) {
					if (startupFundingProgramsModel.getProgram().equalsIgnoreCase("TANSEED 6.0")) {
						tanseedApplied = true;
						break;
					}
				}
			}
		}

		if (!tanseedApplied) {
			StartupFundingProgramsModel startupFundingProgramsModel = StartupFundingProgramsModel.builder().active(true)
					.startupapplicationid(startupApplicationModel.getId()).partner("StartupTN").program("TANSEED 6.0")
					.type("Government Schemes").build();
			startupFundingProgramsRepository.save(startupFundingProgramsModel);

			startupApplicationModel.setAccepttanseedterms(true);
			// startupApplicationModel.setEdit(false);
			startupApplicationModel.setEdit(true);
			startupApplicationRepository.save(startupApplicationModel);
			emailUtil.sendTanseedMail("", userModel.getId(), userModel.getUsername(), userModel.getEmail());
			startupPartnerUtil.assignTanseedPartnerToStartup(userModel);
			responseDTO.setResponseStatus("Success");
			responseDTO.setResponseMessage("Application Successfully Submitted for TANSEED");
		} else {
			throw new TanfundException(ErrorEnum.TANSEED_ALREADY_APPLIED);
		}

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupPartnersGetDTO> partnerTanseedGet() {

		List<StartupPartnerGetDTO> startupPartnerGetDTOList = new ArrayList<StartupPartnerGetDTO>();

		UserModel usersModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		List<StartupPartnerModel> startupPartnerListTemp = startupPartnerRepository
				.findByStartupidAndActive(usersModel.getId(), true);
		List<StartupPartnerModel> startupPartnerList = new ArrayList<StartupPartnerModel>();

		for (StartupPartnerModel startupPartnerModel : startupPartnerListTemp) {
			UserProfileModel userProfileModel = userProfileRepository.findByUseridAndOrganizationtypeContainsIgnoreCase(
					startupPartnerModel.getPartnerorinvestorid(), generalConfigUtil.tanseedInvestorKey());
			if (userProfileModel != null) {
				startupPartnerList.add(startupPartnerModel);
			}
		}
		if (startupPartnerList.size() > 0)

			for (StartupPartnerModel startupPartner : startupPartnerList) {
				StartupPartnerGetDTO startupPartnerGetDTO = StartupPartnerGetDTO.builder().id(startupPartner.getId())
						.partnerorInvestorId(startupPartner.getPartnerorinvestorid())
						.partnerComments(startupPartner.getRemarks()).partnerName(startupPartner.getPartnername())
						.selected(startupPartner.getSelected()).additionalInfo(startupPartner.isAdditionalinfo())
						.build();

				startupPartnerGetDTOList.add(startupPartnerGetDTO);
			}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		StartupPartnersGetDTO startupPartnersGetDTO = StartupPartnersGetDTO.builder()
				.startupPartner(startupPartnerGetDTOList).response(responseDTO).build();

		return new ResponseEntity<StartupPartnersGetDTO>(startupPartnersGetDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupAllDetailsDTO> startupGetScstAllDetails() {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupAllDetailsDTO startupAllDetailsDTO = getScStApplicationProgressV2(userModel.getId());

		if (startupAllDetailsDTO == null) {
			startupAllDetailsDTO = new StartupAllDetailsDTO();
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupAllDetailsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupAllDetailsDTO>(startupAllDetailsDTO, HttpStatus.OK);
	}

	public StartupAllDetailsDTO getScStApplicationProgress(long id) {

		StartupAllDetailsDTO startupAllDetailsDTO = new StartupAllDetailsDTO();

		int detailsPercent = 0;
		int fundingFinancialsPercent = 0;
		int teamInfoPercent = 0;
		int incAccDetailsPercent = 0;
		int enableSubmitButton = 0;
		double dividentValue = 0;
		double moduleDividentValue = 0;

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);

		if (startupApplicationModel != null) {

			if (startupApplicationModel.isAcceptscstterms()) {
				enableSubmitButton = 0;
			} else {
				enableSubmitButton = 1;
			}

			// Startup Details
			dividentValue = 8.33;

			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getUniquedesc() != null && !startupApplicationModel.getUniquedesc().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getCertificatenumber() != null
					&& !startupApplicationModel.getCertificatenumber().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}

			if (startupApplicationModel.getBriefstartupdescription() != null
					&& !startupApplicationModel.getBriefstartupdescription().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getIncorpcertificatename() != null
					&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
			}
			if (startupApplicationModel.getWebsite() != null && !startupApplicationModel.getWebsite().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getAddress() != null && !startupApplicationModel.getAddress().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getCity() != null && !startupApplicationModel.getCity().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getState() != null && !startupApplicationModel.getState().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getCountry() != null && !startupApplicationModel.getCountry().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getPincode() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			detailsPercent = (int) Math.round(moduleDividentValue);

			// Funding And Financials
			dividentValue = 20;
			moduleDividentValue = 0;
			if (startupApplicationModel.getUniquedesc() != null && !startupApplicationModel.getUniquedesc().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getAnnualrevenue() != null
					&& !startupApplicationModel.getAnnualrevenue().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getExpectedfunding() != null
					&& !startupApplicationModel.getExpectedfunding().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getUtilizationdesc() != null
					&& !startupApplicationModel.getUtilizationdesc().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			fundingFinancialsPercent = (int) Math.round(moduleDividentValue);

			// Team Info
			dividentValue = 100;
			moduleDividentValue = 0;
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			teamInfoPercent = (int) Math.round(moduleDividentValue);

			// Incubator Acc Program
			dividentValue = 100;
			moduleDividentValue = 0;

			if (startupApplicationModel.getCurrentlyincubated() != null) {
				if (startupApplicationModel.getCurrentlyincubated() == true) {
					if (startupApplicationModel.getIncubationcentername() != null
							&& !startupApplicationModel.getIncubationcentername().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				} else {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}
			} else {
				enableSubmitButton = 0;
			}
			incAccDetailsPercent = (int) Math.round(100);
		}
		startupAllDetailsDTO = StartupAllDetailsDTO.builder().detailsPercent(detailsPercent)
				.fundingFinancialsPercent(fundingFinancialsPercent).teamInfoPercent(teamInfoPercent)
				.incAccDetailsPercent(incAccDetailsPercent).enableSubmitButton(enableSubmitButton).build();

		return startupAllDetailsDTO;
	}

	public StartupAllDetailsDTO getScStApplicationProgressV2(long id) {
		StartupAllDetailsDTO startupAllDetailsDTO = new StartupAllDetailsDTO();

		int detailsPercent = 0;
		int fundingFinancialsPercent = 0;
		int marketAndCompetitorsPercent = 0;
		int productMarketPercent = 0;
		int businessStrategyPercent = 0;
		int teamInfoPercent = 0;
		int documentsPercent = 0;
		int incAccDetailsPercent = 0;
		int lddSectionOnePercent = 0;
		int lddSectionTwoPercent = 0;
		int enableSubmitButton = 1;
		double dividentValue = 0;
		double moduleDividentValue = 0;
		boolean showDeepDiveInfo = false;
		boolean showAdditionalInfo = false;
		boolean showLddInfo = false;
		boolean showCpInfo = false;
		boolean showCsInfo = false;

		boolean showFddInfo = false;
		int fddPriorityDocumentsPercent = 0;
		int fddSectionOnepercent = 0;
		int fddSectionTwopercent = 0;
		int investmentCPDocumentsPercent = 0;
		int investmentCSDocumentsPercent = 0;

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);
		StartupPartnerModel startupPartnerModel2 = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(id, 2, "scst", true);

		if (startupPartnerModel2 == null) {
			startupPartnerModel2 = startupPartnerRepository.findByStartupidAndRoundAndFundContainsAndActive(id, 1,
					"scst", true);
		}

		if (startupPartnerModel2 != null) {
			if (startupPartnerModel2.getSelected() != 4 && startupPartnerModel2.getSelected() > 2
					&& startupPartnerModel2.getSelected() != 28) {
				showAdditionalInfo = true;
			}
			if (startupPartnerModel2.getSelected() > 6 && startupPartnerModel2.getSelected() != 28) {
				showDeepDiveInfo = true;
			}
			if (startupPartnerModel2.getSelected() > 15 && startupPartnerModel2.getSelected() != 28
					&& startupPartnerModel2.getSelected() != 30 && startupPartnerModel2.getSelected() != 29) {
				showLddInfo = true;
				showFddInfo = true;
			}
			if (startupPartnerModel2.getSelected() > 19 && startupPartnerModel2.getSelected() != 28
					&& startupPartnerModel2.getSelected() != 30 && startupPartnerModel2.getSelected() != 29) {
				showCpInfo = true;
			}
			if (startupPartnerModel2.getSelected() > 25 && startupPartnerModel2.getSelected() != 28
					&& startupPartnerModel2.getSelected() != 30 && startupPartnerModel2.getSelected() != 29
					&& startupPartnerModel2.getSelected() != 31) {
				showCsInfo = true;
			}
		}
		if (startupApplicationModel != null) {

			// Startup Details
			if (showAdditionalInfo) {
				dividentValue = 7.69;
			} else {
				dividentValue = 8.33;
			}

			if (startupApplicationModel.getPannumber() != null && !startupApplicationModel.getPannumber().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getAddress() != null && !startupApplicationModel.getAddress().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getCity() != null && !startupApplicationModel.getCity().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getState() != null && !startupApplicationModel.getState().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getPincode() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getWebsite() != null && !startupApplicationModel.getWebsite().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getLinkedin() != null && !startupApplicationModel.getLinkedin().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getUniquedesc() != null && !startupApplicationModel.getUniquedesc().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getBriefstartupdescription() != null
					&& !startupApplicationModel.getBriefstartupdescription().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getCompanyregisteredname() != null
					&& !startupApplicationModel.getCompanyregisteredname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (showAdditionalInfo) {
				if (startupApplicationModel.getCurrentgrowthstage() != null
						&& !startupApplicationModel.getCurrentgrowthstage().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					if (enableSubmitButton > 0) {
						enableSubmitButton = 0;
					}
				}
			}
			detailsPercent = (int) Math.round(moduleDividentValue);

			// Funding And Financials
			if (showAdditionalInfo) {
				dividentValue = 16.66;
			} else {
				dividentValue = 33.33;
			}
			moduleDividentValue = 0;

			if (startupApplicationModel.getAnnualrevenue() != null
					&& !startupApplicationModel.getAnnualrevenue().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getExpectedfunding() != null
					&& !startupApplicationModel.getExpectedfunding().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (showAdditionalInfo) {

				if (startupApplicationModel.getRevenueturnover() != null
						&& !startupApplicationModel.getRevenueturnover().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					if (enableSubmitButton > 0) {
						enableSubmitButton = 0;
					}
				}
				List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				List<StartupFundUtilizationModel> startupFundUtilizationModelist = startupFundUtilizationRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundUtilizationModelist != null && startupFundUtilizationModelist.size() > 0) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}
			}

			fundingFinancialsPercent = (int) Math.round(moduleDividentValue);

			// Team Info
			if (showAdditionalInfo) {
				if (startupApplicationModel.getCurrentemployeepresent() != null) {
					dividentValue = 6.66;
				} else {
					dividentValue = 7.14;
				}
			} else {
				dividentValue = 9.09;
			}
			moduleDividentValue = 0;

			if (startupApplicationModel.getHoldingsharegt50() != null) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				if (enableSubmitButton > 0) {
					enableSubmitButton = 0;
				}
			}
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				StartupFoundersModel startupFoundersModel = startupFoundersModelList.get(0);

				if (startupFoundersModel.getName() != null && !startupFoundersModel.getName().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}
				if (startupFoundersModel.getEmail() != null && !startupFoundersModel.getEmail().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (startupFoundersModel.getPhone() != null && !startupFoundersModel.getPhone().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (startupFoundersModel.getGender() != null && !startupFoundersModel.getGender().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (startupFoundersModel.isNri()) {
					if (startupFoundersModel.getPassport() != null && !startupFoundersModel.getPassport().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFoundersModel.getPassportdocname() != null
							&& !startupFoundersModel.getPassportdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				} else {
					if (startupFoundersModel.getPannumber() != null && !startupFoundersModel.getPannumber().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFoundersModel.getPandocname() != null
							&& !startupFoundersModel.getPandocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				}

				if (startupFoundersModel.getCommunity() != null && !startupFoundersModel.getCommunity().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (startupFoundersModel.getCommunitycertificateno() != null
						&& !startupFoundersModel.getCommunitycertificateno().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (startupFoundersModel.getCommunitycertificate() != null
						&& !startupFoundersModel.getCommunitycertificate().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (startupFoundersModel.getCumulativepercent() != null
						&& !startupFoundersModel.getCumulativepercent().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}

				if (showAdditionalInfo) {
					if (startupFoundersModel.getEducation() != null && !startupFoundersModel.getEducation().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupFoundersModel.getExperience() != null
							&& !startupFoundersModel.getExperience().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupFoundersModel.getCompaniesowned() != null
							&& !startupFoundersModel.getCompaniesowned().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				}
			} else {
				enableSubmitButton = 0;
			}
			if (showAdditionalInfo) {
				if (startupApplicationModel.getCurrentemployeepresent() != null) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				}
			}
			teamInfoPercent = (int) Math.round(moduleDividentValue);

			Integer totalSharePercentage = startupFoundersRepository.getFoundersTotalPercentage(true,
					startupApplicationModel.getId());

			if (totalSharePercentage != null && totalSharePercentage > 0 && teamInfoPercent > 0) {
				if (totalSharePercentage != 100) {
					teamInfoPercent = teamInfoPercent - 10;
				}
			}

			// Incubator Acc Program
			if (showAdditionalInfo) {
				dividentValue = 33.33;
			} else {
				dividentValue = 100;
			}
			moduleDividentValue = 0;

			if (showAdditionalInfo) {

				if (startupApplicationModel.getCurrentlyincubated() != null) {
					if (startupApplicationModel.getCurrentlyincubated() == true) {
						if (startupApplicationModel.getIncubationcentername() != null
								&& !startupApplicationModel.getIncubationcentername().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupApplicationModel.getIncubationagreement() != null
								&& !startupApplicationModel.getIncubationagreement().isEmpty()) {
							moduleDividentValue += dividentValue;
						} else {
							enableSubmitButton = 0;
						}
					} else {
						moduleDividentValue = moduleDividentValue + dividentValue;
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getPatented() != null) {
					if (startupApplicationModel.getPatented() == true) {

						List<StartupPatentsModel> patentModelList = startupPatentsRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

						if (patentModelList != null && patentModelList.size() > 0) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						} else {
							enableSubmitButton = 0;
						}
					} else {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				} else {
					enableSubmitButton = 0;
				}

			} else {
				if (startupApplicationModel.getCurrentlyincubated() != null) {
					if (startupApplicationModel.getCurrentlyincubated() == true) {
						if (startupApplicationModel.getIncubationcentername() != null
								&& !startupApplicationModel.getIncubationcentername().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					} else {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				} else {
					enableSubmitButton = 0;
				}
			}

			incAccDetailsPercent = (int) Math.round((moduleDividentValue / 100) * 100);

			if (showAdditionalInfo) {
				// Product and Market
				dividentValue = 25;
				moduleDividentValue = 0;
				if (startupApplicationModel.getOverviewofproduct() != null
						&& !startupApplicationModel.getOverviewofproduct().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getProductorserviceunique() != null
						&& !startupApplicationModel.getProductorserviceunique().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getProductorservicetested() != null) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getProductoverview() != null
						&& !startupApplicationModel.getProductoverview().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				productMarketPercent = (int) Math.round(moduleDividentValue);

				// business model

				dividentValue = 11.1;
				moduleDividentValue = 0;

				if (startupApplicationModel.getBusinessmodel() != null
						&& !startupApplicationModel.getBusinessmodel().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getBriefproposedsolution() != null
						&& !startupApplicationModel.getBriefproposedsolution().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getSolutionaddressproblem() != null
						&& !startupApplicationModel.getSolutionaddressproblem().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}
				if (startupApplicationModel.getProblemidentified() != null
						&& !startupApplicationModel.getProblemidentified().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}
				if (startupApplicationModel.getProblemaffectcustomers() != null
						&& !startupApplicationModel.getProblemaffectcustomers().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}
				if (startupApplicationModel.getBriefproblemstatement() != null
						&& !startupApplicationModel.getBriefproblemstatement().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}
				if (startupApplicationModel.getCustomeracquisitiontimeline() != null
						&& !startupApplicationModel.getCustomeracquisitiontimeline().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getUnitcosts() != null
						&& !startupApplicationModel.getUnitcosts().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				if (startupApplicationModel.getSolutionprocessdiag() != null
						&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {
					moduleDividentValue = moduleDividentValue + dividentValue;
				} else {
					enableSubmitButton = 0;
				}

				businessStrategyPercent = (int) Math.round(moduleDividentValue);

				// Market Competitors
				StartupMarketCompetitorsModel startupMarketCompetitorsModel = startupMarketCompetitorsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				moduleDividentValue = 0;
				dividentValue = 12.5;
				if (startupMarketCompetitorsModel != null) {

					if (startupMarketCompetitorsModel.getSurveysconducted() != null) {
						if (startupMarketCompetitorsModel.getSurveydetail() != null
								&& !startupMarketCompetitorsModel.getSurveydetail().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						} else {
							enableSubmitButton = 0;
						}
					} else {
						enableSubmitButton = 0;
					}

					if (startupMarketCompetitorsModel.getTargetcustomers() != null
							&& !startupMarketCompetitorsModel.getTargetcustomers().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					} else {
						enableSubmitButton = 0;
					}

					if (startupMarketCompetitorsModel.getMarketsizesource() != null
							&& !startupMarketCompetitorsModel.getMarketsizesource().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					} else {
						enableSubmitButton = 0;
					}
					if (startupMarketCompetitorsModel.getAcquirecustomers() != null
							&& !startupMarketCompetitorsModel.getAcquirecustomers().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					} else {
						enableSubmitButton = 0;
					}
					if (startupMarketCompetitorsModel.getBetterthancompetitiors() != null
							&& !startupMarketCompetitorsModel.getBetterthancompetitiors().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					} else {
						enableSubmitButton = 0;
					}
					if (startupMarketCompetitorsModel.getMarketsize() != null
							&& !startupMarketCompetitorsModel.getMarketsize().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					} else {
						enableSubmitButton = 0;
					}

					List<StartupCompetitorsModel> startupCompetitorsModelList = startupCompetitorsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupCompetitorsModelList != null && startupCompetitorsModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					} else {
						enableSubmitButton = 0;
					}

					List<AwardsModel> awardsModelList = awardsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (awardsModelList != null && awardsModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					marketAndCompetitorsPercent = (int) Math.round(moduleDividentValue);
				} else {
					enableSubmitButton = 0;
				}

			}

			if (showDeepDiveInfo && startupApplicationModel != null) {
				StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
						.findByStartupidAndActive(startupApplicationModel.getId(), true);
				moduleDividentValue = 0;
				if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {
					// 100 / 32 31 29
					// dividentValue = 3.125;
					dividentValue = 3.44;
				} else if (startupApplicationModel.getEntitytype().equalsIgnoreCase("LLP")) {
					// 100 / 31 30
					// dividentValue = 3.225;
					dividentValue = 3.33;
				} else if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {
					// 100 / 23 22 21
					// dividentValue = 4.347;
					dividentValue = 4.761;
				} else if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Proprietorship")) {
					// 100 / 22 21
					// dividentValue = 4.545;
					dividentValue = 4.761;
				} else {
					// 100 / 22 21
					// dividentValue = 4.545;
//					dividentValue = 4.761;
					dividentValue = 7.14;
				}
				if (!startupApplicationModel.getEntitytype().equalsIgnoreCase("Other")) {
					if (startupDocumentsModel != null) {
						if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
								&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
								&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getBusinessplandoc() != null
								&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getDisofrelaparty() != null
								&& !startupDocumentsModel.getDisofrelaparty().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getQuotationsdoc() != null
								&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					}

					List<VendorModel> vendorModelList = vendorRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (vendorModelList != null && vendorModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupDocumentsModel != null) {
						if (startupDocumentsModel.getTextsummarydoc() != null
								&& !startupDocumentsModel.getTextsummarydoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getAuditfinancialdoc() != null
								&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getStartupindiadoc() != null
								&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getGstlogin() != null
								&& !startupDocumentsModel.getGstlogin().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getGstpassword() != null
								&& !startupDocumentsModel.getGstpassword().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getInctaxlogin() != null
								&& !startupDocumentsModel.getInctaxlogin().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getInctaxpassword() != null
								&& !startupDocumentsModel.getInctaxpassword().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getEsichllansdoc() != null
								&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getPfchallansdoc() != null
								&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getDetailsofshopdoc() != null
								&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getDetailsofprofdoc() != null
								&& !startupDocumentsModel.getDetailsofprofdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					}

//			if (startupApplicationModel.getUdayamcertificatename() != null
//					&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {
//				moduleDividentValue = moduleDividentValue + dividentValue;
//			}

					if (startupDocumentsModel != null) {
						if (startupDocumentsModel.getCompanyloandoc() != null
								&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getAuditorconfirm() != null
								&& !startupDocumentsModel.getAuditorconfirm().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getAuditorconfirmdoc() != null
								&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getEmployeebreakup() != null
								&& !startupDocumentsModel.getEmployeebreakup().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					}
				} else {

					// check null
					if (startupDocumentsModel != null) {
						if (startupDocumentsModel.getAuditfinancialdoc() != null
								&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getStartupindiadoc() != null
								&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getCompanyloandoc() != null
								&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getAuditorconfirm() != null
								&& !startupDocumentsModel.getAuditorconfirm().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getAuditorconfirmdoc() != null
								&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
								&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
								&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getDisofrelaparty() != null
								&& !startupDocumentsModel.getDisofrelaparty().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getQuotationsdoc() != null
								&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getTextsummarydoc() != null
								&& !startupDocumentsModel.getTextsummarydoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getBusinessplandoc() != null
								&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
//						if (startupDocumentsModel.getGstlogin() != null
//								&& !startupDocumentsModel.getGstlogin().isEmpty()) {
//							moduleDividentValue = moduleDividentValue + dividentValue;
//						}
//
//						if (startupDocumentsModel.getGstpassword() != null
//								&& !startupDocumentsModel.getGstpassword().isEmpty()) {
//							moduleDividentValue = moduleDividentValue + dividentValue;
//						}
//
//						if (startupDocumentsModel.getInctaxlogin() != null
//								&& !startupDocumentsModel.getInctaxlogin().isEmpty()) {
//							moduleDividentValue = moduleDividentValue + dividentValue;
//						}
//
//						if (startupDocumentsModel.getInctaxpassword() != null
//								&& !startupDocumentsModel.getInctaxpassword().isEmpty()) {
//							moduleDividentValue = moduleDividentValue + dividentValue;
//						}
						if (startupDocumentsModel.getEsichllansdoc() != null
								&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getPfchallansdoc() != null
								&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getDetailsofshopdoc() != null
								&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					}
				}
				if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {

//				if (startupApplicationModel.getIncorpcertificatename() != null
//						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
//					moduleDividentValue = moduleDividentValue + dividentValue;
//				}

//				if (startupApplicationModel.getMoadocname() != null
//						&& !startupApplicationModel.getMoadocname().isEmpty()) {
//					moduleDividentValue = moduleDividentValue + dividentValue;
//				}

					List<StartupDinDetailsModel> startupDinDetailsModelList = startupDinDetailsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupDinDetailsModelList != null && startupDinDetailsModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupDocumentsModel != null) {
						if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getDinnos() != null && !startupDocumentsModel.getDinnos().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getDir3kycdoc() != null
								&& !startupDocumentsModel.getDir3kycdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getInc20adoc() != null
								&& !startupDocumentsModel.getInc20adoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
						if (startupDocumentsModel.getFormaocdoc() != null
								&& !startupDocumentsModel.getFormaocdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getFormmgtdoc() != null
								&& !startupDocumentsModel.getFormmgtdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getFormdptdoc() != null
								&& !startupDocumentsModel.getFormdptdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getEmploymentagreedoc() != null
								&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					}
				} else if (startupApplicationModel.getEntitytype().equalsIgnoreCase("LLP")) {
					if (startupDocumentsModel != null) {
						if (startupDocumentsModel.getLlpincorporationdoc() != null
								&& !startupDocumentsModel.getLlpincorporationdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getLlpagreedoc() != null
								&& !startupDocumentsModel.getLlpagreedoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getDpinofalldesigpartners() != null
								&& !startupDocumentsModel.getDpinofalldesigpartners().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getFillipdoc() != null
								&& !startupDocumentsModel.getFillipdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getRunllpdoc() != null
								&& !startupDocumentsModel.getRunllpdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getForm3llpdoc() != null
								&& !startupDocumentsModel.getForm3llpdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getForm8sasdoc() != null
								&& !startupDocumentsModel.getForm8sasdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getForm11llpdoc() != null
								&& !startupDocumentsModel.getForm11llpdoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}

						if (startupDocumentsModel.getEmploymentagreedoc() != null
								&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
							moduleDividentValue = moduleDividentValue + dividentValue;
						}
					}
				} else if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {
//				if (startupApplicationModel.getPartnershipdeedname() != null
//						&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {
//					moduleDividentValue = moduleDividentValue + dividentValue;
//				}
				}
				documentsPercent = (int) Math.round(moduleDividentValue);
			}

			// LDD Section one
			if (showLddInfo && startupApplicationModel != null) {

				StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				moduleDividentValue = 0;
				dividentValue = 5;
				if (startupLddDetailsModel != null) {

					if (startupLddDetailsModel.getNonresidentshareholder() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getTechnologyusagefees() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getEmployeestockoptionplandoc() != null
							&& !startupLddDetailsModel.getEmployeestockoptionplandoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getShareholderagreementsdoc() != null
							&& !startupLddDetailsModel.getShareholderagreementsdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupLddDetailsModel.getFinancialstatementdoc() != null
							&& !startupLddDetailsModel.getFinancialstatementdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getCompanysizetype() != null
							&& !startupLddDetailsModel.getCompanysizetype().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getEmploymentrestrictions() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getEmploymentagreeforemploydoc() != null
							&& !startupLddDetailsModel.getEmploymentagreeforemploydoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getCompanyauditreport() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<LeaseRentalAgreementsModel> leaseRentalAgreementsList = leaseRentalAgreementsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (leaseRentalAgreementsList != null && leaseRentalAgreementsList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<BusinessSpecificLicenseModel> businessSpecificLicenseList = businessSpecificLicenseRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (businessSpecificLicenseList != null && businessSpecificLicenseList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<CompanyInsurancePolicyModel> companyInsurancePolicyList = companyInsurancePolicyRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (companyInsurancePolicyList != null && companyInsurancePolicyList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<StartupBranchesModel> startupBranchesList = startupBranchesRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupBranchesList != null && startupBranchesList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<MaterialAgreementsModel> materialAgreementsList = materialAgreementsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (materialAgreementsList != null && materialAgreementsList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<IntellectualPropertyModel> intellectualPropertyList = intellectualPropertyRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (intellectualPropertyList != null && intellectualPropertyList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<ImmovablePropertyModel> immovablePropertiesList = immovablePropertyRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (immovablePropertiesList != null && immovablePropertiesList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<ComplaintsAndLitigationModel> complaintsAndLitigationList = complaintsAndLitigationRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (complaintsAndLitigationList != null && complaintsAndLitigationList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<StartupOrganizationChartModel> startupOrganizationChartList = startupOrganizationChartRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupOrganizationChartList != null && startupOrganizationChartList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<StartupLabourLawModel> startupLabourLawList = startupLabourLawRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupLabourLawList != null && startupLabourLawList.size() > 0) {
						for (StartupLabourLawModel startupLabourLawModel : startupLabourLawList) {
							if (startupLabourLawModel.getObtained() != null) {
								moduleDividentValue = moduleDividentValue + dividentValue;
								break;
							}
						}
					}

					List<StartupPolicyModel> startupPolicyList = startupPolicyRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupPolicyList != null && startupPolicyList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				}
				lddSectionOnePercent = (int) Math.round(moduleDividentValue);

				// LDD Section Two
				moduleDividentValue = 0;
				dividentValue = 5.26;
				if (startupLddDetailsModel != null) {

					if (startupLddDetailsModel.getCompanyguarantee() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getConfirmofkmpappointment() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getSection185186() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getCompanyhavewebsite() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

//					if (startupLddDetailsModel.getAnnualreturndisclosure() != null) {
//						moduleDividentValue = moduleDividentValue + dividentValue;
//					}

//					if (startupLddDetailsModel.getCompanydetailsonwebsite() != null) {
//						moduleDividentValue = moduleDividentValue + dividentValue;
//					}

					if (startupLddDetailsModel.getShareissuetransferforms() != null
							&& !startupLddDetailsModel.getShareissuetransferforms().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getAnnualreturns() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (startupLddDetailsModel.getFirmsportal() != null) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<CompanyStatutoryRegisterModel> companyStatutoryRegisterList = companyStatutoryRegisterRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (companyStatutoryRegisterList != null && companyStatutoryRegisterList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<CompanyRocFiledModel> companyRocFiledList = companyRocFiledRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (companyRocFiledList != null && companyRocFiledList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<CompanyMeetingsModel> companyBoardMeetingsList = companyMeetingsRepository
							.findByStartupapplicationidAndTypeAndActive(startupApplicationModel.getId(), "Board", true);
					if (companyBoardMeetingsList != null && companyBoardMeetingsList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<ExistingAuditorAppointmentModel> existingAuditorAppointmentList = existingAuditorAppointmentRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (existingAuditorAppointmentList != null && existingAuditorAppointmentList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<AnnualFilingsLast3YearsModel> annualFilingsLast3Years = annualFilingsLast3YearsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (annualFilingsLast3Years != null && annualFilingsLast3Years.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<CompanyMeetingsModel> companyGeneralMeetingsList = companyMeetingsRepository
							.findByStartupapplicationidAndTypeAndActive(startupApplicationModel.getId(), "General",
									true);
					if (companyGeneralMeetingsList != null && companyGeneralMeetingsList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					List<StartupShareHoldingPatternModel> startupShareHoldPatternModelList = shareHoldingPatternsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupShareHoldPatternModelList != null && startupShareHoldPatternModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					List<StartupDirectorsIntCompaniesModel> startupDirectorsIntCompaniesModelList = startupDirectorsIntCompaniesRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupDirectorsIntCompaniesModelList != null
							&& startupDirectorsIntCompaniesModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					List<RemunerationPaidToDirectorsModel> remunerationPaidToDirectorsModelList = remunerationDirectorsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (remunerationPaidToDirectorsModelList != null
							&& remunerationPaidToDirectorsModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					List<RelatedPartyTransactionsModel> relatedPartyTransactionsModelList = relatedPartyTransactionsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (relatedPartyTransactionsModelList != null && relatedPartyTransactionsModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					List<DetailsOfBorrowingsModel> detailsOfBorrowingsModelList = detailsOfBorrowingsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (detailsOfBorrowingsModelList != null && detailsOfBorrowingsModelList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					List<CompanyInvestmentsOrLoanModel> companyInvestmentsOrLoanList = companyInvestmentsOrLoanRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (companyInvestmentsOrLoanList != null && companyInvestmentsOrLoanList.size() > 0) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
				}
				lddSectionTwoPercent = (int) Math.round(moduleDividentValue);

			}
			if (showFddInfo && startupApplicationModel != null) {

				dividentValue = 5;
				moduleDividentValue = 0;
				StartupPriorityDocuments fDDPriorityDocumentsModel = fDDPriorityDocumentsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), showFddInfo);
				if (fDDPriorityDocumentsModel != null) {
					if (fDDPriorityDocumentsModel.getAccountingdatadocname() != null
							&& !fDDPriorityDocumentsModel.getAccountingdatadocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getProvfinancialdocname() != null
							&& !fDDPriorityDocumentsModel.getProvfinancialdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getMisdocname() != null
							&& !fDDPriorityDocumentsModel.getMisdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getRevenuedocname() != null
							&& !fDDPriorityDocumentsModel.getRevenuedocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getEcommercestatementdocname() != null
							&& !fDDPriorityDocumentsModel.getEcommercestatementdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getPayrolldocname() != null
							&& !fDDPriorityDocumentsModel.getPayrolldocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getSharecapitaldocname() != null
							&& !fDDPriorityDocumentsModel.getSharecapitaldocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getFixedassetsdocname() != null
							&& !fDDPriorityDocumentsModel.getFixedassetsdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getBankbalanceconfrmdocname() != null
							&& !fDDPriorityDocumentsModel.getBankbalanceconfrmdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getReceivablesdocname() != null
							&& !fDDPriorityDocumentsModel.getReceivablesdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getPayablesdocname() != null
							&& !fDDPriorityDocumentsModel.getPayablesdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getFilingsdocname() != null
							&& !fDDPriorityDocumentsModel.getFilingsdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getSecretarilarecordsdocname() != null
							&& !fDDPriorityDocumentsModel.getSecretarilarecordsdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getBillsdocname() != null
							&& !fDDPriorityDocumentsModel.getBillsdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getAuditfinancialdocname() != null
							&& !fDDPriorityDocumentsModel.getAuditfinancialdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getAuditfinancialexcelname() != null
							&& !fDDPriorityDocumentsModel.getAuditfinancialexcelname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getBankstatementdocname() != null
							&& !fDDPriorityDocumentsModel.getBankstatementdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getBankstatementexcelname() != null
							&& !fDDPriorityDocumentsModel.getBankstatementexcelname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getStatutorycompliancedocname() != null
							&& !fDDPriorityDocumentsModel.getStatutorycompliancedocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (fDDPriorityDocumentsModel.getBusinesscertificatedocname() != null
							&& !fDDPriorityDocumentsModel.getBusinesscertificatedocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					fddPriorityDocumentsPercent = (int) Math.round(moduleDividentValue);

				}

				StartupFddDetailsModel startupFddDetailsModel = startupFddDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), showFddInfo);
				if (startupFddDetailsModel != null) {
					// fdd section1 percent
					dividentValue = 10;
					moduleDividentValue = 0;

					if (startupFddDetailsModel.getAlternatesoftwaredocname() != null
							&& !startupFddDetailsModel.getAlternatesoftwaredocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getTieupdocname() != null
							&& !startupFddDetailsModel.getTieupdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getCustomerprofitdocname() != null
							&& !startupFddDetailsModel.getCustomerprofitdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getResigneddirectorsdocname() != null
							&& !startupFddDetailsModel.getResigneddirectorsdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getBusinessplandocname() != null
							&& !startupFddDetailsModel.getBusinessplandocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getCashflowstatementdocname() != null
							&& !startupFddDetailsModel.getCashflowstatementdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getExistingfddreportdocname() != null
							&& !startupFddDetailsModel.getExistingfddreportdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getShadocname() != null
							&& !startupFddDetailsModel.getShadocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getValuationcertificatedocname() != null
							&& !startupFddDetailsModel.getValuationcertificatedocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getPhysicalverificationdocname() != null
							&& !startupFddDetailsModel.getPhysicalverificationdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					fddSectionOnepercent = (int) Math.round(moduleDividentValue);

					// fdd section2 percent

					dividentValue = 8.333;
					moduleDividentValue = 0;

					if (startupFddDetailsModel.getBankfacilitydocname() != null
							&& !startupFddDetailsModel.getBankfacilitydocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getRentalagreementdocname() != null
							&& !startupFddDetailsModel.getRentalagreementdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getAdvancepolicydocname() != null
							&& !startupFddDetailsModel.getAdvancepolicydocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getEsopdocname() != null
							&& !startupFddDetailsModel.getEsopdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getLoandeclarationdocname() != null
							&& !startupFddDetailsModel.getLoandeclarationdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getLiabilityclaimdocname() != null
							&& !startupFddDetailsModel.getLiabilityclaimdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getOngoinglitigationdocname() != null
							&& !startupFddDetailsModel.getOngoinglitigationdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getPricingpolicydocname() != null
							&& !startupFddDetailsModel.getPricingpolicydocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getKeycustomerdocname() != null
							&& !startupFddDetailsModel.getKeycustomerdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getInternalcontrolsysdocname() != null
							&& !startupFddDetailsModel.getInternalcontrolsysdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getNoticesdocname() != null
							&& !startupFddDetailsModel.getNoticesdocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}
					if (startupFddDetailsModel.getMajordisputedocname() != null
							&& !startupFddDetailsModel.getMajordisputedocname().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					fddSectionTwopercent = (int) Math.round(moduleDividentValue);
				}

			}

			if (showCpInfo && startupApplicationModel != null) {

				dividentValue = 20;
				moduleDividentValue = 0;

				InvestmentCPDocumentsModel investmentCPDocumentsModel = investmentCPDocumentsRepository
						.findByStartupidAndActive(startupApplicationModel.getUserid(), true);
				if (investmentCPDocumentsModel != null) {

					if (investmentCPDocumentsModel.getBankaccountdetailsdoc() != null
							&& !investmentCPDocumentsModel.getBankaccountdetailsdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCPDocumentsModel.getFundsanctionletterdoc() != null
							&& !investmentCPDocumentsModel.getFundsanctionletterdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCPDocumentsModel.getPas4andpas5cpdoc() != null
							&& !investmentCPDocumentsModel.getPas4andpas5cpdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCPDocumentsModel.getMgt14fileddoc() != null
							&& !investmentCPDocumentsModel.getMgt14fileddoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCPDocumentsModel.getIndemnitybondsdoc() != null
							&& !investmentCPDocumentsModel.getIndemnitybondsdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					investmentCPDocumentsPercent = (int) Math.round(moduleDividentValue);
				}
			}

			if (showCsInfo && startupApplicationModel != null) {

				dividentValue = 10;
				moduleDividentValue = 0;

				InvestmentCSDocumentsModel investmentCSDocumentsModel = investmentCSDocumentsRepository
						.findByStartupidAndActive(startupApplicationModel.getUserid(), true);
				if (investmentCSDocumentsModel != null) {

					if (investmentCSDocumentsModel.getCcdstampingtran1doc() != null
							&& !investmentCSDocumentsModel.getCcdstampingtran1doc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getDebenturecertificatetran1doc() != null
							&& !investmentCSDocumentsModel.getDebenturecertificatetran1doc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getAmendedaoaandroccopydoc() != null
							&& !investmentCSDocumentsModel.getAmendedaoaandroccopydoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getMgt14filingcopydoc() != null
							&& !investmentCSDocumentsModel.getMgt14filingcopydoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getAngeltaxexemptiondoc() != null
							&& !investmentCSDocumentsModel.getAngeltaxexemptiondoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getMilestonecompletiondoc() != null
							&& !investmentCSDocumentsModel.getMilestonecompletiondoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getPas4andpas5csdoc() != null
							&& !investmentCSDocumentsModel.getPas4andpas5csdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc() != null
							&& !investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getCcdstampingtran2doc() != null
							&& !investmentCSDocumentsModel.getCcdstampingtran2doc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					if (investmentCSDocumentsModel.getDebenturecertificatetran2doc() != null
							&& !investmentCSDocumentsModel.getDebenturecertificatetran2doc().isEmpty()) {
						moduleDividentValue = moduleDividentValue + dividentValue;
					}

					investmentCSDocumentsPercent = (int) Math.round(moduleDividentValue);
				}
			}

			if (!startupApplicationModel.isEdit()) {
				enableSubmitButton = 0;
			}
		} else {
			enableSubmitButton = 0;
		}

		if (startupPartnerModel2 != null) {

			if (startupPartnerModel2.getSelected() == 3) {
				if (enableSubmitButton > 0) {
					enableSubmitButton = 4;
				} else {
					enableSubmitButton = 3;
				}
			} else if (startupPartnerModel2.getSelected() == 7) {
// deep dive is non mandatory so always enable button is true
//			if (enableSubmitButton > 0) {
//				enableSubmitButton = 6;
//			} else {
//				enableSubmitButton = 5;
//			}
				enableSubmitButton = 6;
			} else if (startupPartnerModel2.getSelected() == 16) {
//			dd is non mandatory so always enable button is true
//			if (enableSubmitButton > 0) {
//				enableSubmitButton = 8;
//			} else {
//				enableSubmitButton = 7;
//			}
				enableSubmitButton = 8;
			} else if (startupPartnerModel2.getSelected() == 4 || startupPartnerModel2.getSelected() == 9
					|| startupPartnerModel2.getSelected() == 12 || startupPartnerModel2.getSelected() == 19
					|| startupPartnerModel2.getSelected() == 23 || startupPartnerModel2.getSelected() == 14
					|| startupPartnerModel2.getSelected() == 30) {
				// submit for mentorship

//				showDeepDiveInfo = false;
//				if (enableSubmitButton > 0) {
//					if (startupApplicationModel.isEdit()) {
//						enableSubmitButton = 12;
//					}
//				} else {
//					enableSubmitButton = 13;
//				}

				enableSubmitButton = 12;
				if (startupPartnerModel2.getSelected() == 9) {
					showDeepDiveInfo = false;
					showLddInfo = false;
					showFddInfo = false;
				}
				if (startupPartnerModel2.getSelected() == 12 || startupPartnerModel2.getSelected() == 14
						|| startupPartnerModel2.getSelected() == 30) {
					showDeepDiveInfo = true;
					showLddInfo = false;
					showFddInfo = false;
				}
				if (startupPartnerModel2.getSelected() == 19 || startupPartnerModel2.getSelected() == 23) {
					showDeepDiveInfo = true;
					showLddInfo = true;
					showFddInfo = true;
				}
				if (startupPartnerModel2.getSelected() == 23) {
					showDeepDiveInfo = true;
					showLddInfo = true;
					showFddInfo = true;
					showCpInfo = true;
				}
			} else if (startupPartnerModel2.getSelected() == 20) {
				enableSubmitButton = 13;
			} else if (startupPartnerModel2.getSelected() == 26) {
				enableSubmitButton = 14;
			} else {
				if (startupApplicationModel.isSuperedit()) {
					enableSubmitButton = 11;
				} else {
					enableSubmitButton = 100;
				}
			}
		} else {
			StartupPartnerModel startupPartnerModel1 = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(id, 1, "scst", true);
			if (startupPartnerModel1 != null) {
				if (startupPartnerModel1.getSelected() == 0) {
					if (enableSubmitButton > 0) {
						enableSubmitButton = 1;
					} else {
						// Do not show submit button
						enableSubmitButton = 100;
					}
				} else {
					// Do not show submit button
					enableSubmitButton = 100;
				}
			} else {
				if (enableSubmitButton > 0) {
					enableSubmitButton = 1;
				} else {
					enableSubmitButton = 0;
				}
			}
		}

		startupAllDetailsDTO = StartupAllDetailsDTO.builder().detailsPercent(detailsPercent)
				.fundingFinancialsPercent(fundingFinancialsPercent).teamInfoPercent(teamInfoPercent)
				.incAccDetailsPercent(incAccDetailsPercent).enableSubmitButton(enableSubmitButton)
				.productMarketPercent(productMarketPercent).showAdditionalInfo(showAdditionalInfo)
				.documentsPercent(documentsPercent).businessStrategyPercent(businessStrategyPercent)
				.showDeepDiveInfo(showDeepDiveInfo).marketAndCompetitorsPercent(marketAndCompetitorsPercent)
				.lddSectionOnePercent(lddSectionOnePercent).lddSectionTwoPercent(lddSectionTwoPercent)
				.fddPriorityDocumentsPercent(fddPriorityDocumentsPercent).fddSectionOnepercent(fddSectionOnepercent)
				.fddSectionTwoPercent(fddSectionTwopercent).showLddInfo(showLddInfo).showFddInfo(showFddInfo)
				.showCpInfo(showCpInfo).showCsInfo(showCsInfo)
				.investmentCPDocumentsPercent(investmentCPDocumentsPercent)
				.investmentCSDocumentsPercent(investmentCSDocumentsPercent).build();

		return startupAllDetailsDTO;

	}

	public ResponseEntity<ResponseDTO> validationCheck() {

		ResponseDTO response = new ResponseDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		Integer totalSharePercentage = startupFoundersRepository.getFoundersTotalPercentage(true,
				startupApplicationModel.getId());
		if (totalSharePercentage != null && totalSharePercentage > 0) {
			if (totalSharePercentage > 100) {
				throw new TanfundException(ErrorEnum.FOUNDER_SHARE_PERCENTAGE_NOT_EXIST);
			}
		}
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public StartupAllDetailsDTO getApplicationProgressIC(long id) {

		StartupAllDetailsDTO startupAllDetailsDTO = new StartupAllDetailsDTO();

		int detailsPercent = 0;
		int fundingFinancialsPercent = 0;
		int teamInfoPercent = 0;
		int documentsPercent = 0;
		double dividentValue = 0;
		double moduleDividentValue = 0;
		int enableSubmitButton = 0;

		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(id, true);

		if (startupApplicationModel != null) {

			if (startupApplicationModel.isEdit()) {
				if (startupApplicationModel.isAccepttermsandconditions()) {
					enableSubmitButton = 2;
				} else {
					enableSubmitButton = 1;
				}
			}
			// Startup Details
			dividentValue = 14.28;

			if (startupApplicationModel.getSector() != null && !startupApplicationModel.getSector().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getBriefstartupdescription() != null
					&& !startupApplicationModel.getBriefstartupdescription().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getWebsite() != null && !startupApplicationModel.getWebsite().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getCity() != null && !startupApplicationModel.getCity().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getState() != null && !startupApplicationModel.getState().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getCountry() != null && !startupApplicationModel.getCountry().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			detailsPercent = (int) Math.round(moduleDividentValue);

			// Funding And Financials
			dividentValue = 33.33;
			moduleDividentValue = 0;

			if (startupApplicationModel.getAnnualrevenue() != null
					&& !startupApplicationModel.getAnnualrevenue().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getFundAmount() != null && !startupApplicationModel.getFundAmount().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			fundingFinancialsPercent = (int) Math.round(moduleDividentValue);

			// Team Info
			dividentValue = 100;
			moduleDividentValue = 0;
			List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			teamInfoPercent = (int) Math.round(moduleDividentValue);

			// supporting docs
			dividentValue = 100;
			moduleDividentValue = 0;
			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			documentsPercent = (int) Math.round(moduleDividentValue);
		}
		startupAllDetailsDTO = StartupAllDetailsDTO.builder().detailsPercent(detailsPercent)
				.fundingFinancialsPercent(fundingFinancialsPercent).teamInfoPercent(teamInfoPercent)
				.documentsPercent(documentsPercent).enableSubmitButton(enableSubmitButton).build();

		return startupAllDetailsDTO;
	}

	public ResponseEntity<ResponseDTO> remarksSave(PanelRoundJuryDTO panelRoundJuryDTO) {

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(panelRoundJuryDTO.getId(), true);
		if (startupApplicationModel != null) {
			startupApplicationModel.setRemarks(panelRoundJuryDTO.getRemarks());
			startupApplicationModel.setModifiedby(jwtTokenUtil.getUserName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationRepository.save(startupApplicationModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupApplicationDTO> pitchdeckGet(long startupid) {
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		StartupApplicationDTO startupApplicationDTO = new StartupApplicationDTO();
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

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<StartupApplicationDTO>(startupApplicationDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> startupMarketCompetitorsSave(
			StartupMarketCompetitorsDTO startupMarketCompetitorsDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel == null) {
			startupApplicationModel = StartupApplicationModel.builder().id(0).userid(userModel.getId()).edit(true)
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).build();
		}

		startupApplicationModel = startupApplicationRepository.save(startupApplicationModel);

		StartupMarketCompetitorsModel exStartupMarketCompetitorsModel = startupMarketCompetitorsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

		StartupMarketCompetitorsModel startupMarketCompetitorsModel = StartupMarketCompetitorsModel.builder()
				.id(exStartupMarketCompetitorsModel != null ? exStartupMarketCompetitorsModel.getId() : 0)
				.startupapplicationid(startupApplicationModel.getId())
				.betterthancompetitiors(startupMarketCompetitorsDTO.getBetterThanCompetitiors())
				.targetcustomers(startupMarketCompetitorsDTO.getTargetCustomers())
				.surveysconducted(startupMarketCompetitorsDTO.getSurveysConducted())
				.surveydetail(startupMarketCompetitorsDTO.getSurveyDetail())
				.acquirecustomers(startupMarketCompetitorsDTO.getAcquireCustomers())
				.awardsorprojects(startupMarketCompetitorsDTO.getAwardsorProjects())
				.competitors(startupMarketCompetitorsDTO.getCompetitors())
				.marketsize(startupMarketCompetitorsDTO.getMarketSize())
				.marketsizesource(startupMarketCompetitorsDTO.getMarketSizeSource()).active(true)
				.createdby(jwtTokenUtil.getUserName()).build();

		startupMarketCompetitorsModel = startupMarketCompetitorsRepository.save(startupMarketCompetitorsModel);
		activityUtil.startupMarketCompetitorsActivitySave(startupMarketCompetitorsModel);
		if (startupMarketCompetitorsDTO.getBetterCompetitors() != null
				&& !startupMarketCompetitorsDTO.getBetterCompetitors().isEmpty()) {

			List<StartupCompetitorsModel> startupCompetitorsModelList = new ArrayList<>();
			for (StartupCompetitorsDTO startupCompetitorsDTO : startupMarketCompetitorsDTO.getBetterCompetitors()) {
				StartupCompetitorsModel startupCompetitorsModel = startupCompetitorsRepository
						.findByIdAndActive(startupCompetitorsDTO.getId(), true);
				if (startupCompetitorsModel == null) {
					startupCompetitorsModel = StartupCompetitorsModel.builder().id(startupCompetitorsDTO.getId())
							.startupapplicationid(startupApplicationModel.getId()).name(startupCompetitorsDTO.getName())
							.advantage(startupCompetitorsDTO.getAdvantage()).active(true).createdby(userModel.getName())
							.createdtime(ZonedDateTime.now()).build();
					startupCompetitorsModelList.add(startupCompetitorsModel);
				} else {
					startupCompetitorsModel.setName(startupCompetitorsDTO.getName());
					startupCompetitorsModel.setAdvantage(startupCompetitorsDTO.getAdvantage());
					startupCompetitorsModel.setModifiedby(userModel.getName());
					startupCompetitorsModel.setModifiedtime(ZonedDateTime.now());
				}
			}
			startupCompetitorsRepository.saveAll(startupCompetitorsModelList);
			activityUtil.startupCompetitorsActivityModelSave(startupCompetitorsModelList);
		}
		if (startupMarketCompetitorsDTO.getAwards() != null && !startupMarketCompetitorsDTO.getAwards().isEmpty()) {
			List<AwardsModel> awardsModelList = new ArrayList<>();
			for (AwardsDTO awardsDTO : startupMarketCompetitorsDTO.getAwards()) {
				AwardsModel awardsModel = awardsRepository.findByIdAndActive(awardsDTO.getId(), true);
				if (awardsModel == null) {
					awardsModel = AwardsModel.builder().id(0).active(true).award(awardsDTO.getAward())
							.startupapplicationid(startupApplicationModel.getId()).active(true)
							.createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).build();
				} else {
					awardsModel.setAward(awardsDTO.getAward());
					awardsModel.setModifiedby(userModel.getName());
					awardsModel.setModifiedtimestamp(ZonedDateTime.now());
				}
				awardsModelList.add(awardsModel);
			}
			awardsRepository.saveAll(awardsModelList);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupMarketCompetitorsDTO> startupMarketCompetitorsGet() {

		StartupMarketCompetitorsDTO startupMarketCompetitorsDTO = new StartupMarketCompetitorsDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {

			StartupMarketCompetitorsModel startupMarketCompetitorsModel = startupMarketCompetitorsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupMarketCompetitorsModel != null) {
				startupMarketCompetitorsDTO = StartupMarketCompetitorsDTO.builder()
						.userId(startupApplicationModel.getUserid())
						.targetCustomers(startupMarketCompetitorsModel.getTargetcustomers())
						.marketSize(startupMarketCompetitorsModel.getMarketsize())
						.marketSizeSource(startupMarketCompetitorsModel.getMarketsizesource())
						.surveysConducted(startupMarketCompetitorsModel.getSurveysconducted())
						.surveyDetail(startupMarketCompetitorsModel.getSurveydetail())
						.competitors(startupMarketCompetitorsModel.getCompetitors())
						.betterThanCompetitiors(startupMarketCompetitorsModel.getBetterthancompetitiors())
						.awardsorProjects(startupMarketCompetitorsModel.getAwardsorprojects())
						.acquireCustomers(startupMarketCompetitorsModel.getAcquirecustomers()).build();

				List<StartupCompetitorsModel> startupCompetitorsModelList = startupCompetitorsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupCompetitorsModelList != null && startupCompetitorsModelList.size() > 0) {
					List<StartupCompetitorsDTO> startupCompetitorsDTOList = startupCompetitorsModelList.stream()
							.map(model -> {
								StartupCompetitorsDTO startupCompetitorsDTO = StartupCompetitorsDTO.builder()
										.id(model.getId()).name(model.getName()).advantage(model.getAdvantage())
										.build();
								return startupCompetitorsDTO;
							}).collect(Collectors.toList());

					startupMarketCompetitorsDTO.setBetterCompetitors(startupCompetitorsDTOList);
				}
			}
			startupMarketCompetitorsDTO.setId(startupApplicationModel.getId());

			List<AwardsModel> awardsModelList = awardsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (awardsModelList != null && awardsModelList.size() > 0) {
				List<AwardsDTO> awardsDTOList = new ArrayList<>();
				for (AwardsModel awardsModel : awardsModelList) {
					AwardsDTO awardsDTO = AwardsDTO.builder().id(awardsModel.getId()).award(awardsModel.getAward())
							.build();
					awardsDTOList.add(awardsDTO);
				}
				startupMarketCompetitorsDTO.setAwards(awardsDTOList);
			}
			startupMarketCompetitorsDTO.setSuperEdit(startupApplicationModel.isSuperedit());
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if ((startupPartnerModel.getSelected() < 7 || (startupPartnerModel.getSelected() == 9))
						&& startupApplicationModel.isEdit()) {
					startupMarketCompetitorsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupMarketCompetitorsDTO.setEditForm(startupApplicationModel.isEdit());
			}

		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupMarketCompetitorsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupMarketCompetitorsDTO>(startupMarketCompetitorsDTO, HttpStatus.OK);
	}

	public ResponseEntity<ClarificationListDTO> clarificationHistory(ClarificationListDTO clarificationListDTO) {

		Pageable paging = null;
		if (clarificationListDTO.getPageNumber() > 0 && clarificationListDTO.getListSize() > 0) {
			paging = PageRequest.of(clarificationListDTO.getPageNumber() - 1, clarificationListDTO.getListSize(),
					Sort.by("createdtimestamp").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtimestamp").descending());
		}

		UserModel startupUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (clarificationListDTO.getRound().equalsIgnoreCase("fdd")) {
			Page<StartupFddModel> startupFddModelPage = null;
			if (clarificationListDTO.getStatus() == 1) {
				startupFddModelPage = startupFddRepository
						.findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
								startupUserModel.getId(), true, clarificationListDTO.getStatus(), "",
								clarificationListDTO.getRound(), paging);
			} else {
				startupFddModelPage = startupFddRepository.findByStartupidAndActiveAndStatusAndRound(
						startupUserModel.getId(), true, clarificationListDTO.getStatus(),
						clarificationListDTO.getRound(), paging);
			}

			if (startupFddModelPage != null && startupFddModelPage.getContent() != null
					&& startupFddModelPage.getContent().size() > 0) {

				List<ClarificationDetailsDTO> clarificationDetailsDTOList = startupFddModelPage.getContent().stream()
						.map(model -> constructClarificationFddResponse(model)).collect(Collectors.toList());

				clarificationListDTO.setClarifications(clarificationDetailsDTOList);

				clarificationListDTO.setCount(startupFddModelPage.getTotalElements());
				clarificationListDTO.setTotalPages(startupFddModelPage.getTotalPages());
			}
		} else if (clarificationListDTO.getRound().equalsIgnoreCase("ldd")) {

			Page<StartupLddModel> startupLddModelPage = null;
			if (clarificationListDTO.getStatus() == 1) {
				startupLddModelPage = startupLddRepository
						.findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
								startupUserModel.getId(), true, clarificationListDTO.getStatus(), "",
								clarificationListDTO.getRound(), paging);
			} else {
				startupLddModelPage = startupLddRepository.findByStartupidAndActiveAndStatusAndRound(
						startupUserModel.getId(), true, clarificationListDTO.getStatus(),
						clarificationListDTO.getRound(), paging);
			}

			if (startupLddModelPage != null && startupLddModelPage.getContent() != null
					&& startupLddModelPage.getContent().size() > 0) {

				List<ClarificationDetailsDTO> clarificationDetailsDTOList = startupLddModelPage.getContent().stream()
						.map(model -> constructClarificationLddResponse(model)).collect(Collectors.toList());

				clarificationListDTO.setClarifications(clarificationDetailsDTOList);

				clarificationListDTO.setCount(startupLddModelPage.getTotalElements());
				clarificationListDTO.setTotalPages(startupLddModelPage.getTotalPages());
			}

		} else {
			Page<StartupBddModel> startupBddModelPage = null;
			if (clarificationListDTO.getStatus() == 1) {
				startupBddModelPage = startupBddRepository
						.findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
								startupUserModel.getId(), true, clarificationListDTO.getStatus(), "",
								clarificationListDTO.getRound(), paging);
			} else {
				startupBddModelPage = startupBddRepository.findByStartupidAndActiveAndStatusAndRound(
						startupUserModel.getId(), true, clarificationListDTO.getStatus(),
						clarificationListDTO.getRound(), paging);
			}

			if (startupBddModelPage != null && startupBddModelPage.getContent() != null
					&& startupBddModelPage.getContent().size() > 0) {

				List<ClarificationDetailsDTO> clarificationDetailsDTOList = startupBddModelPage.getContent().stream()
						.map(model -> constructClarificationResponse(model)).collect(Collectors.toList());

				clarificationListDTO.setClarifications(clarificationDetailsDTOList);

				clarificationListDTO.setCount(startupBddModelPage.getTotalElements());
				clarificationListDTO.setTotalPages(startupBddModelPage.getTotalPages());
			}
		}

		List<StartupBddModel> starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(2,
				startupUserModel.getId(), true, "firstconnect");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			clarificationListDTO.setAdditionalInfoRequested(true);
		}

		starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(),
				true, "deepdive");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			clarificationListDTO.setDdAdditionalInfoRequested(true);
		}

		List<StartupLddModel> starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(2,
				startupUserModel.getId(), true, "ldd");

		if (starutpLDDList != null && starutpLDDList.size() > 0) {
			clarificationListDTO.setLddAdditionalInfoRequested(true);
		}

		List<StartupFddModel> starutpFDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRound(2,
				startupUserModel.getId(), true, "fdd");
		if (starutpFDDList != null && starutpFDDList.size() > 0) {
			clarificationListDTO.setFddAdditionalInfoRequested(true);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		clarificationListDTO.setResponse(responseDTO);
		return new ResponseEntity<ClarificationListDTO>(clarificationListDTO, HttpStatus.OK);
	}

	public ResponseEntity<ClarificationListDTO> clarificationHistoryV2(ClarificationListDTO clarificationListDTO) {

		Pageable paging = null;
		if (clarificationListDTO.getPageNumber() > 0 && clarificationListDTO.getListSize() > 0) {
			paging = PageRequest.of(clarificationListDTO.getPageNumber() - 1, clarificationListDTO.getListSize(),
					Sort.by("createdtimestamp").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtimestamp").descending());
		}

		UserModel startupUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (clarificationListDTO.getRound().equalsIgnoreCase("fdd")) {
			Page<StartupFddModel> startupFddModelPage = null;
			if (clarificationListDTO.getStatus() == 1) {
				startupFddModelPage = startupFddRepository
						.findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
								startupUserModel.getId(), true, clarificationListDTO.getStatus(), "",
								clarificationListDTO.getRound(), paging);
			} else {
				startupFddModelPage = startupFddRepository.findByStartupidAndActiveAndStatusAndRound(
						startupUserModel.getId(), true, clarificationListDTO.getStatus(),
						clarificationListDTO.getRound(), paging);
			}

			if (startupFddModelPage != null && startupFddModelPage.getContent() != null
					&& startupFddModelPage.getContent().size() > 0) {

				List<ClarificationDetailsDTO> clarificationDetailsDTOList = startupFddModelPage.getContent().stream()
						.map(model -> constructClarificationFddResponse(model)).collect(Collectors.toList());

				clarificationListDTO.setClarifications(clarificationDetailsDTOList);

				clarificationListDTO.setCount(startupFddModelPage.getTotalElements());
				clarificationListDTO.setTotalPages(startupFddModelPage.getTotalPages());
			}
		} else if (clarificationListDTO.getRound().equalsIgnoreCase("ldd")) {

			Page<StartupLddModel> startupLddModelPage = null;
			if (clarificationListDTO.getStatus() == 1) {
				startupLddModelPage = startupLddRepository
						.findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
								startupUserModel.getId(), true, clarificationListDTO.getStatus(), "",
								clarificationListDTO.getRound(), paging);
			} else {
				startupLddModelPage = startupLddRepository.findByStartupidAndActiveAndStatusAndRound(
						startupUserModel.getId(), true, clarificationListDTO.getStatus(),
						clarificationListDTO.getRound(), paging);
			}

			if (startupLddModelPage != null && startupLddModelPage.getContent() != null
					&& startupLddModelPage.getContent().size() > 0) {

				List<ClarificationDetailsDTO> clarificationDetailsDTOList = startupLddModelPage.getContent().stream()
						.map(model -> constructClarificationLddResponse(model)).collect(Collectors.toList());

				clarificationListDTO.setClarifications(clarificationDetailsDTOList);

				clarificationListDTO.setCount(startupLddModelPage.getTotalElements());
				clarificationListDTO.setTotalPages(startupLddModelPage.getTotalPages());
			}

		} else {
			Page<StartupBddModel> startupBddModelPage = null;
			if (clarificationListDTO.getStatus() == 1) {
				startupBddModelPage = startupBddRepository
						.findByStartupidAndActiveAndStatusAndClarificationNotAndClarificationNotNullAndRound(
								startupUserModel.getId(), true, clarificationListDTO.getStatus(), "",
								clarificationListDTO.getRound(), paging);
			} else {
				startupBddModelPage = startupBddRepository.findByStartupidAndActiveAndStatusAndRound(
						startupUserModel.getId(), true, clarificationListDTO.getStatus(),
						clarificationListDTO.getRound(), paging);
			}

			if (startupBddModelPage != null && startupBddModelPage.getContent() != null
					&& startupBddModelPage.getContent().size() > 0) {

				List<ClarificationDetailsDTO> clarificationDetailsDTOList = startupBddModelPage.getContent().stream()
						.map(model -> constructClarificationResponse(model)).collect(Collectors.toList());

				clarificationListDTO.setClarifications(clarificationDetailsDTOList);

				clarificationListDTO.setCount(startupBddModelPage.getTotalElements());
				clarificationListDTO.setTotalPages(startupBddModelPage.getTotalPages());
			}
		}

		List<StartupBddModel> starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(2,
				startupUserModel.getId(), true, "firstconnect");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			clarificationListDTO.setAdditionalInfoRequested(true);
		}

		starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(2, startupUserModel.getId(),
				true, "deepdive");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			clarificationListDTO.setDdAdditionalInfoRequested(true);
		}

		List<StartupLddModel> starutpLDDList = startupLddRepository.findByStatusAndStartupidAndActiveAndRound(2,
				startupUserModel.getId(), true, "ldd");

		if (starutpLDDList != null && starutpLDDList.size() > 0) {
			clarificationListDTO.setLddAdditionalInfoRequested(true);
		}

		List<StartupFddModel> starutpFDDList = startupFddRepository.findByStatusAndStartupidAndActiveAndRound(2,
				startupUserModel.getId(), true, "fdd");
		if (starutpFDDList != null && starutpFDDList.size() > 0) {
			clarificationListDTO.setFddAdditionalInfoRequested(true);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		clarificationListDTO.setResponse(responseDTO);
		return new ResponseEntity<ClarificationListDTO>(clarificationListDTO, HttpStatus.OK);
	}

	private ClarificationDetailsDTO constructClarificationLddResponse(StartupLddModel startupLddModel) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		ClarificationDetailsDTO clarificationDetailsDTO = ClarificationDetailsDTO.builder()
				.clarificationId(startupLddModel.getId()).id(startupLddModel.getLddconfigid())
				.response(startupLddModel.getResponse()).status(startupLddModel.getStatus()).build();

		LddConfigModel lddConfigModel = lddConfigRepository.findByIdAndActive(startupLddModel.getLddconfigid(), true);
		if (lddConfigModel != null) {
			clarificationDetailsDTO.setAttribute(lddConfigModel.getDisplayname());
		}

		String clarification = "";
		if (startupLddModel.getClarification() != null && startupLddModel.getClarification().contains("#")) {
			String[] splitComments = startupLddModel.getClarification().split("#");
			clarification = splitComments[0];
			clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
		} else {
			clarification = startupLddModel.getClarification();
		}
		clarificationDetailsDTO.setClarification(clarification);

		if (startupLddModel.getSubmittedtime() != null) {
			if (startupLddModel.getStatus() == 3 || startupLddModel.getStatus() == 1) {
				clarificationDetailsDTO.setTime(formatter.format(startupLddModel.getSubmittedtime()));
			} else {
				clarificationDetailsDTO.setTime(formatter.format(startupLddModel.getCreatedtimestamp()));
			}
		} else {
			clarificationDetailsDTO.setTime(formatter.format(startupLddModel.getCreatedtimestamp()));
		}

		if (startupLddModel.getDocumentName() != null && !startupLddModel.getDocumentName().isEmpty()) {
			String fileName = startupLddModel.getDocumentName();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				clarificationDetailsDTO.setDocumentName(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}
		return clarificationDetailsDTO;
	}

	private ClarificationDetailsDTO constructClarificationResponse(StartupBddModel startupBddModel) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		ClarificationDetailsDTO clarificationDetailsDTO = ClarificationDetailsDTO.builder()
				.id(startupBddModel.getBddconfigid())
//				.response(startupBddModel.getResponse())
				.clarificationId(startupBddModel.getId()).status(startupBddModel.getStatus()).build();

		BddConfigModel bddConfigModel = bddConfigRepository.findByIdAndActive(startupBddModel.getBddconfigid(), true);
		if (bddConfigModel != null) {
			clarificationDetailsDTO.setAttribute(bddConfigModel.getDisplayname());
		}

		String reponse = "";
		if (startupBddModel.getResponse() != null && startupBddModel.getResponse().contains("#")) {
			String[] splitComments = startupBddModel.getResponse().split("#");
			reponse = splitComments[0];
			clarificationDetailsDTO.setResponseAll(Arrays.asList(splitComments));
		} else {
			reponse = startupBddModel.getResponse();
			clarificationDetailsDTO.setResponseAll(Arrays.asList(reponse));
		}
		clarificationDetailsDTO.setResponse(reponse);

		String clarification = "";
		if (startupBddModel.getClarification() != null && startupBddModel.getClarification().contains("#")) {
			String[] splitComments = startupBddModel.getClarification().split("#");
			clarification = splitComments[0];
			clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
		} else {
			clarification = startupBddModel.getClarification();
		}
		clarificationDetailsDTO.setClarification(clarification);

		if (startupBddModel.getSubmittedtime() != null) {
			if (startupBddModel.getStatus() == 3 || startupBddModel.getStatus() == 1) {
				clarificationDetailsDTO.setTime(formatter.format(startupBddModel.getSubmittedtime()));
			} else {
				if (startupBddModel.getModifiedtimestamp() != null) {
					clarificationDetailsDTO.setTime(formatter.format(startupBddModel.getModifiedtimestamp()));
				} else {
					clarificationDetailsDTO.setTime(formatter.format(startupBddModel.getCreatedtimestamp()));
				}
			}
		} else {
			clarificationDetailsDTO.setTime(formatter.format(startupBddModel.getCreatedtimestamp()));
		}

		if (startupBddModel.getDocumentName() != null && !startupBddModel.getDocumentName().isEmpty()) {
			String fileName = startupBddModel.getDocumentName();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				clarificationDetailsDTO.setDocumentName(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}
		return clarificationDetailsDTO;
	}

	private ClarificationDetailsDTO constructClarificationFddResponse(StartupFddModel startupFddModel) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		ClarificationDetailsDTO clarificationDetailsDTO = ClarificationDetailsDTO.builder()
				.id(startupFddModel.getFddconfigid()).response(startupFddModel.getResponse())
				.status(startupFddModel.getStatus()).build();

		FddConfigModel fddConfigModel = fddConfigRepository.findByIdAndActive(startupFddModel.getFddconfigid(), true);
		if (fddConfigModel != null) {
			clarificationDetailsDTO.setAttribute(fddConfigModel.getDisplayname());
		}

		String clarification = "";
		if (startupFddModel.getClarification() != null && startupFddModel.getClarification().contains("#")) {
			String[] splitComments = startupFddModel.getClarification().split("#");
			clarification = splitComments[0];
			clarificationDetailsDTO.setClarificationAll(Arrays.asList(splitComments));
		} else {
			clarification = startupFddModel.getClarification();
		}
		clarificationDetailsDTO.setClarification(clarification);

		if (startupFddModel.getSubmittedtime() != null) {
			if (startupFddModel.getStatus() == 3 || startupFddModel.getStatus() == 1) {
				clarificationDetailsDTO.setTime(formatter.format(startupFddModel.getSubmittedtime()));
			} else {
				clarificationDetailsDTO.setTime(formatter.format(startupFddModel.getCreatedtimestamp()));
			}
		} else {
			clarificationDetailsDTO.setTime(formatter.format(startupFddModel.getCreatedtimestamp()));
		}

		if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
			String fileName = startupFddModel.getDocumentName();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				clarificationDetailsDTO.setDocumentName(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}
		return clarificationDetailsDTO;
	}

	public ResponseEntity<ResponseDTO> clarificationSave(ClarificationDetailsDTO clarificationDetailsDTO) {

		ZonedDateTime currenttime = LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata"));

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupBddModel startupBddModel = startupBddRepository
				.findByBddconfigidAndStartupidAndActive(clarificationDetailsDTO.getId(), userModel.getId(), true);

		if (startupBddModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		} else {

			String existingDocName = startupBddModel.getDocumentName();
			String docName = "";
//			byte[] document = null;
//			String documentName = null;
//			String documentType = null;
			if (clarificationDetailsDTO.getDocument() != null && clarificationDetailsDTO.getDocument().length > 0) {
				if (!Arrays.equals(clarificationDetailsDTO.getDocument(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(clarificationDetailsDTO.getDocument());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (clarificationDetailsDTO.getDocumentName().isEmpty()
							|| !clarificationDetailsDTO.getDocumentName().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = clarificationDetailsDTO.getDocumentName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

//					document = clarificationDetailsDTO.getDocument();
//					documentName = clarificationDetailsDTO.getDocumentName();
//					documentType = fileFormat;

					try {
						docName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");

					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}
					if (docName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (existingDocName != null && !existingDocName.isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(existingDocName, existingDocName, "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + existingDocName);
							}
						}
					}
				} else {
					docName = existingDocName;
				}
			}
			startupBddModel.setDocumentName(docName);
			startupBddModel.setResponse(clarificationDetailsDTO.getResponse());
			startupBddModel.setStatus(clarificationDetailsDTO.getStatus());
			startupBddModel.setModifiedby(jwtTokenUtil.getUserName());
			startupBddModel.setModifiedtimestamp(currenttime);
			startupBddModel.setSubmittedtime(currenttime);
			startupBddModel = startupBddRepository.save(startupBddModel);

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.getByActiveAndStartupidAndFundContains(true, startupBddModel.getStartupid(), "scst");

			if (startupPartnerModel != null) {
				UserModel bddUserModel = userRepository.findByUsernameAndActive(startupBddModel.getCreatedby(), true);

				StartupStatusHistoryDetailsModel startupStatusHistoryDetails = startupStatusHistoryDetailsRepository
						.getByActiveAndStartupIdAndStatusAndClarificationAndParentIdAndType(true,
								startupBddModel.getStartupid(), startupPartnerModel.getSelected(), true,
								bddUserModel.getId(), false, startupBddModel.getId(), "BDD");

				if (startupStatusHistoryDetails != null) {

					startupStatusHistoryDetails.setResponded(true);
					startupStatusHistoryDetails.setRespondedby(bddUserModel.getUsername());
					startupStatusHistoryDetails.setRespondedtime(ZonedDateTime.now());
					startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
				}
			}

			// TODO Send Email to Corporate
//			UserModel userModelForBdd = userRepository
//					.findByIdAndActive(clarificationDetailsDTO.getPartnerorInvestorId(), true);

//			emailUtil.sendClarificationAndResponse("Corporate", userModel.getId(), userModelForBdd.getName(),
//					userModelForBdd.getEmail(), userModel.getName(), clarificationDetailsDTO.getResponse(), document,
//					documentName, documentType);
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			HashMap<String, String> hashmap = new HashMap<>();
			if (startupApplicationModel != null) {
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("startupname", userModel.getName());
//				emailUtilV2.sendEmail(userModelForBdd.getEmail(), hashmap, "", "scst");
				List<String> teamEmails = userRepository.getEmailListByRole(true, 10);
				if (teamEmails != null && teamEmails.size() > 0) {
					emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
				}
			}

		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> clarificationSaveV2(ClarificationDetailsDTO clarificationDetailsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		ZonedDateTime currenttime = LocalDateTime.now().atZone(ZoneId.of("Asia/Kolkata"));
		StartupBddModel startupBddModel = new StartupBddModel();
		boolean resubmit = false;
		if (clarificationDetailsDTO.getId() == 300 || clarificationDetailsDTO.getId() == 400) {
			startupBddModel = startupBddRepository.findByIdAndStartupidAndActive(
					clarificationDetailsDTO.getClarificationId(), userModel.getId(), true);
		} else {
			startupBddModel = startupBddRepository
					.findByBddconfigidAndStartupidAndActive(clarificationDetailsDTO.getId(), userModel.getId(), true);
		}
		if (startupBddModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		} else {
			if (startupBddModel.getSubmittedtime() != null) {
				resubmit = true;
			}
			String existingDocName = startupBddModel.getDocumentName();
			String docName = "";
//			byte[] document = null;
//			String documentName = null;
//			String documentType = null;
			if (clarificationDetailsDTO.getDocument() != null && clarificationDetailsDTO.getDocument().length > 0) {
				if (!Arrays.equals(clarificationDetailsDTO.getDocument(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(clarificationDetailsDTO.getDocument());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (clarificationDetailsDTO.getDocumentName().isEmpty()
							|| !clarificationDetailsDTO.getDocumentName().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = clarificationDetailsDTO.getDocumentName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

//					document = clarificationDetailsDTO.getDocument();
//					documentName = clarificationDetailsDTO.getDocumentName();
//					documentType = fileFormat;

					try {
						docName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");

					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}
					if (docName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (existingDocName != null && !existingDocName.isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(existingDocName, existingDocName, "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + existingDocName);
							}
						}
					}
				} else {
					docName = existingDocName;
				}
			}
			if (startupBddModel.getResponse() != null && !startupBddModel.getResponse().isEmpty()) {
				startupBddModel
						.setResponse(clarificationDetailsDTO.getResponse() + "#" + startupBddModel.getResponse());
			} else {
				startupBddModel.setResponse(clarificationDetailsDTO.getResponse());
			}
			startupBddModel.setDocumentName(docName);
//			startupBddModel.setResponse(clarificationDetailsDTO.getResponse());
			startupBddModel.setStatus(clarificationDetailsDTO.getStatus());
			startupBddModel.setModifiedby(jwtTokenUtil.getUserName());
			startupBddModel.setModifiedtimestamp(currenttime);
			startupBddModel.setSubmittedtime(currenttime);
			startupBddModel = startupBddRepository.save(startupBddModel);

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.getByActiveAndStartupidAndFundContains(true, startupBddModel.getStartupid(), "scst");

			if (startupPartnerModel != null) {
				UserModel bddUserModel = userRepository.findByUsernameAndActive(startupBddModel.getCreatedby(), true);

				StartupStatusHistoryDetailsModel startupStatusHistoryDetails = startupStatusHistoryDetailsRepository
						.getByActiveAndStartupIdAndStatusAndClarificationAndParentIdAndType(true,
								startupBddModel.getStartupid(), startupPartnerModel.getSelected(), true,
								bddUserModel.getId(), false, startupBddModel.getId(), "BDD");

				if (startupStatusHistoryDetails != null) {

					startupStatusHistoryDetails.setResponded(true);
					startupStatusHistoryDetails.setRespondedby(bddUserModel.getUsername());
					startupStatusHistoryDetails.setRespondedtime(ZonedDateTime.now());
					startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
				}
			}

			// TODO Send Email to Corporate
//			UserModel userModelForBdd = userRepository
//					.findByIdAndActive(clarificationDetailsDTO.getPartnerorInvestorId(), true);

//			emailUtil.sendClarificationAndResponse("Corporate", userModel.getId(), userModelForBdd.getName(),
//					userModelForBdd.getEmail(), userModel.getName(), clarificationDetailsDTO.getResponse(), document,
//					documentName, documentType);
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			HashMap<String, String> hashmap = new HashMap<>();
			LinkedHashMap<String, byte[]> pdfHash = new LinkedHashMap<String, byte[]>();
			if (startupApplicationModel != null) {
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("startupname", userModel.getName());
//				emailUtilV2.sendEmail(userModelForBdd.getEmail(), hashmap, "", "scst");
				List<String> teamEmails = userRepository.getEmailListByRole(true, 10);
//				if (teamEmails != null && teamEmails.size() > 0) {
//					emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
//				}

				if (clarificationDetailsDTO.getDocumentName() != null) {
					if (startupBddModel.getDocumentName() != null && !startupBddModel.getDocumentName().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupBddModel.getDocumentName(), "profile");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = startupBddModel.getDocumentName();
							pdfHash.put(fileName, fileBytes);
						}
					}
				}
				if (teamEmails != null && teamEmails.size() > 0) {
					if (resubmit) {
						if (pdfHash != null && !pdfHash.isEmpty()) {
							for (String email : teamEmails) {
								emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash,
										"ADDITIONALINFO_REQUESTED_TEAM", "scst");
							}
						} else {
							emailUtilV2.sendEmailAsList(teamEmails, hashmap, "ADDITIONALINFO_REQUESTED_TEAM", "scst");
						}

					} else {
						if (pdfHash != null && !pdfHash.isEmpty()) {
							for (String email : teamEmails) {
								emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash,
										"CLARIFICATION_SUBMITTED_TEAM", "scst");
							}
						} else {
							emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
						}
					}

				}
			}

		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseDTO startupcompetitorsremove(Long id) {

		StartupCompetitorsModel startupCompetitorsModel = startupCompetitorsRepository.findByIdAndActive(id, true);

		if (startupCompetitorsModel != null) {
			startupCompetitorsModel.setActive(false);
			startupCompetitorsModel.setModifiedby(jwtTokenUtil.getUserName());
			startupCompetitorsModel.setModifiedtime(ZonedDateTime.now());
			startupCompetitorsRepository.save(startupCompetitorsModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO startupfundutilizationremove(Long id) {
		StartupFundUtilizationModel startupFundUtilizationModel = startupFundUtilizationRepository.findByIdAndActive(id,
				true);

		if (startupFundUtilizationModel != null) {
			startupFundUtilizationModel.setActive(false);
			startupFundUtilizationModel.setModifiedby(jwtTokenUtil.getUserName());
			startupFundUtilizationModel.setModifiedtime(ZonedDateTime.now());
			startupFundUtilizationRepository.save(startupFundUtilizationModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO patentRemove(Long id) {
		StartupPatentsModel startupPatentsModel = startupPatentsRepository.findByIdAndActive(id, true);

		if (startupPatentsModel != null) {
			startupPatentsModel.setActive(false);
			startupPatentsModel.setModifiedby(jwtTokenUtil.getUserName());
			startupPatentsModel.setModifiedtime(ZonedDateTime.now());
			startupPatentsRepository.save(startupPatentsModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO startupTeamDetailsRemove(Long id) {
		StartupTeamDetailsModel startupTeamDetailsModel = startupTeamDetailsRepository.findByIdAndActive(id, true);
		if (startupTeamDetailsModel != null) {
			startupTeamDetailsModel.setActive(false);
			startupTeamDetailsModel.setModifiedby(jwtTokenUtil.getUserName());
			startupTeamDetailsModel.setModifiedtimestamp(ZonedDateTime.now());
			startupTeamDetailsRepository.save(startupTeamDetailsModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseEntity<AdditionalInfoListDTO> additionalInfoHistory(AdditionalInfoListDTO additionalInfoListDTO) {

		Page<AdditionalInfoHistoryModel> additionalInfoHistoryModelPage = null;
		Pageable paging = null;
		if (additionalInfoListDTO.getPageNumber() > 0 && additionalInfoListDTO.getListSize() > 0) {
			paging = PageRequest.of(additionalInfoListDTO.getPageNumber() - 1, additionalInfoListDTO.getListSize(),
					Sort.by("createdtime").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtime").descending());
		}

		UserModel startupUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		UserModel userModel = userRepository.findByIdAndActive(additionalInfoListDTO.getUserId(), true);
		if (userModel != null) {

			List<Long> userIds = partnerJuryRepository.getByInvestorid(userModel.getId(), true);

			if (userIds != null && userIds.size() > 0) {
				// Do Nothing
			} else {
				userIds = new ArrayList<Long>();
			}
			userIds.add(userModel.getId());

			additionalInfoHistoryModelPage = additionalInforHistoryRepository
					.findByUseridInAndStartupidAndActiveAndStatus(userIds, startupUserModel.getId(), true,
							additionalInfoListDTO.getStatus(), paging);

			if (additionalInfoHistoryModelPage != null && additionalInfoHistoryModelPage.getContent() != null
					&& additionalInfoHistoryModelPage.getContent().size() > 0) {

				List<AdditionalInfoDTO> additionalInfoDTOList = additionalInfoHistoryModelPage.getContent().stream()
						.map(model -> constructAdditionalInfoResponse(model)).collect(Collectors.toList());
				additionalInfoListDTO.setAdditionalInfo(additionalInfoDTOList);

				additionalInfoListDTO.setCount(additionalInfoHistoryModelPage.getTotalElements());
				additionalInfoListDTO.setTotalPages(additionalInfoHistoryModelPage.getTotalPages());
			}

			List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
					.findByStatusAndUseridInAndStartupidAndActive(0, userIds, startupUserModel.getId(), true);
			if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
				additionalInfoListDTO.setAdditionalInfoRequested(true);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		additionalInfoListDTO.setResponse(responseDTO);
		return new ResponseEntity<AdditionalInfoListDTO>(additionalInfoListDTO, HttpStatus.OK);
	}

	private AdditionalInfoDTO constructAdditionalInfoResponse(AdditionalInfoHistoryModel additionalInfoHistoryModel) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		AdditionalInfoDTO additionalInfoDTO = AdditionalInfoDTO.builder().id(additionalInfoHistoryModel.getId())
				.reason(additionalInfoHistoryModel.getReason()).status(additionalInfoHistoryModel.getStatus())
				.by(additionalInfoHistoryModel.getCreatedby())
				.time(formatter.format(additionalInfoHistoryModel.getCreatedtime())).build();

		String clarification = "";
		if (additionalInfoHistoryModel.getRemarks() != null && additionalInfoHistoryModel.getRemarks().contains("#")) {
			String[] splitComments = additionalInfoHistoryModel.getRemarks().split("#");
			clarification = splitComments[0];
			additionalInfoDTO.setReasonAll(Arrays.asList(splitComments));
		} else {
			clarification = additionalInfoHistoryModel.getRemarks();
		}
		additionalInfoDTO.setRemarks(clarification);

		if (additionalInfoHistoryModel.getDocumentName() != null
				&& !additionalInfoHistoryModel.getDocumentName().isEmpty()) {

			String fileName = additionalInfoHistoryModel.getDocumentName();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				additionalInfoDTO.setDocument(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}
		return additionalInfoDTO;
	}

	public ResponseDTO startupBusinesscustomersRemove(Long id) {
		StartupBusinessCustomerModel startupBusinessCustomerModel = startupBusinessCustomerRepository
				.findByIdAndActive(id, true);

		if (startupBusinessCustomerModel != null) {
			startupBusinessCustomerModel.setActive(false);
			startupBusinessCustomerModel.setModifiedby(jwtTokenUtil.getUserName());
			startupBusinessCustomerModel.setModifiedtimestamp(ZonedDateTime.now());
			startupBusinessCustomerRepository.save(startupBusinessCustomerModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO awardsremove(Long id) {

		AwardsModel awardsModel = awardsRepository.findByIdAndActive(id, true);

		if (awardsModel != null) {
			awardsModel.setActive(false);
			awardsModel.setModifiedby(jwtTokenUtil.getUserName());
			awardsModel.setModifiedtimestamp(ZonedDateTime.now());
			awardsRepository.save(awardsModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseEntity<ResponseDTO> documentsSave(StartupDocumentsDTO startupDocumentsDTO) {

		ResponseDTO response = new ResponseDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			StartupDocumentsModel existingStartupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);

			String disOfRelaParty = null;
			if (startupDocumentsDTO.getDisOfRelaParty() != null) {
				disOfRelaParty = startupDocumentsDTO.getDisOfRelaParty();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getDisofrelaparty() != null) {
				disOfRelaParty = existingStartupDocumentsModel.getDisofrelaparty();
			}

			String gstLogin = null;
			if (startupDocumentsDTO.getGstLogin() != null) {
				gstLogin = startupDocumentsDTO.getGstLogin();
			} else if (existingStartupDocumentsModel != null && existingStartupDocumentsModel.getGstlogin() != null) {
				gstLogin = existingStartupDocumentsModel.getGstlogin();
			}

			String gstPassword = null;
			if (startupDocumentsDTO.getGstPassword() != null) {
				gstPassword = startupDocumentsDTO.getGstPassword();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getGstpassword() != null) {
				gstPassword = existingStartupDocumentsModel.getGstpassword();
			}

			String incTaxLogin = null;
			if (startupDocumentsDTO.getIncTaxLogin() != null) {
				incTaxLogin = startupDocumentsDTO.getIncTaxLogin();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getInctaxpassword() != null) {
				incTaxLogin = existingStartupDocumentsModel.getInctaxpassword();
			}

			String incTaxPassword = null;
			if (startupDocumentsDTO.getIncTaxPassword() != null) {
				incTaxPassword = startupDocumentsDTO.getIncTaxPassword();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getInctaxpassword() != null) {
				incTaxPassword = existingStartupDocumentsModel.getInctaxpassword();
			}

			String auditorConfirm = null;
			if (startupDocumentsDTO.getAuditorConfirm() != null) {
				auditorConfirm = startupDocumentsDTO.getAuditorConfirm();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getAuditorconfirm() != null) {
				auditorConfirm = existingStartupDocumentsModel.getAuditorconfirm();
			}

			String dpinOfAllDesigPartners = null;
			if (startupDocumentsDTO.getDpinOfAllDesigPartners() != null) {
				dpinOfAllDesigPartners = startupDocumentsDTO.getDpinOfAllDesigPartners();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getDpinofalldesigpartners() != null) {
				dpinOfAllDesigPartners = existingStartupDocumentsModel.getDpinofalldesigpartners();
			}

			String employeeBreakup = null;
			if (startupDocumentsDTO.getEmployeeBreakup() != null) {
				employeeBreakup = startupDocumentsDTO.getEmployeeBreakup();
			} else if (existingStartupDocumentsModel != null
					&& existingStartupDocumentsModel.getEmployeebreakup() != null) {
				employeeBreakup = existingStartupDocumentsModel.getEmployeebreakup();
			}

			String dinNos = null;
			if (startupDocumentsDTO.getDinNos() != null) {
				dinNos = startupDocumentsDTO.getDinNos();
			} else if (existingStartupDocumentsModel != null && existingStartupDocumentsModel.getDinnos() != null) {
				dinNos = existingStartupDocumentsModel.getDinnos();
			}

//			if (startupDocumentsDTO.isExistingCustomerPresent() == true) {
//				existingCustomerPresent = startupDocumentsDTO.isExistingCustomerPresent();
//			} else if (existingStartupDocumentsModel != null
//					&& existingStartupDocumentsModel.isExistingcustomerpresent()) {
//				existingCustomerPresent = existingStartupDocumentsModel.isExistingcustomerpresent();
//			}

			StartupDocumentsModel startupDocumentsModel = StartupDocumentsModel.builder()
					.id(existingStartupDocumentsModel != null ? existingStartupDocumentsModel.getId() : 0)
					.disofrelaparty(disOfRelaParty).startupid(startupApplicationModel.getId()).gstlogin(gstLogin)
					.gstpassword(gstPassword).inctaxlogin(incTaxLogin).inctaxpassword(incTaxPassword)
					.auditorconfirm(auditorConfirm).dpinofalldesigpartners(dpinOfAllDesigPartners).dinnos(dinNos)
					.employeebreakup(employeeBreakup).active(true)
					.createdby(existingStartupDocumentsModel != null ? existingStartupDocumentsModel.getCreatedby()
							: userModel.getName())
					.createdtimestamp(
							existingStartupDocumentsModel != null ? existingStartupDocumentsModel.getCreatedtimestamp()
									: ZonedDateTime.now())
					.modifiedby(existingStartupDocumentsModel != null ? userModel.getName() : null)
					.modifiedtimestamp(existingStartupDocumentsModel != null ? ZonedDateTime.now() : null).build();

			if (startupDocumentsDTO.getExistingCustomerPresent() != null) {
				startupDocumentsModel.setExistingcustomerpresent(startupDocumentsDTO.getExistingCustomerPresent());
			}

			String bankStateComFinYearsDoc = null;
			if (startupDocumentsDTO.getBankStaComFinYearsDoc() != null) {
				if (startupDocumentsDTO.getBankStaComFinYearsDoc() instanceof byte[]
						&& startupDocumentsDTO.getBankStaComFinYearsDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getBankStaComFinYearsDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getBankStaComFinYearsDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getBankStaComFinYearsDocName().isEmpty()
								|| !startupDocumentsDTO.getBankStaComFinYearsDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getBankStaComFinYearsDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							bankStateComFinYearsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (bankStateComFinYearsDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
										&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(
												startupDocumentsModel.getBankstacomfinyearsdoc(),
												startupDocumentsModel.getBankstacomfinyearsdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getBankstacomfinyearsdoc());
									}
								}
							}
						}
					} else {
						bankStateComFinYearsDoc = existingStartupDocumentsModel.getBankstacomfinyearsdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						bankStateComFinYearsDoc = existingStartupDocumentsModel.getBankstacomfinyearsdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					bankStateComFinYearsDoc = existingStartupDocumentsModel.getBankstacomfinyearsdoc();
				}
			}
			startupDocumentsModel.setBankstacomfinyearsdoc(bankStateComFinYearsDoc);

			String bankStateComFinYearsExcel = null;
			if (startupDocumentsDTO.getBankStaComFinYearsExcel() != null) {
				if (startupDocumentsDTO.getBankStaComFinYearsExcel() instanceof byte[]
						&& startupDocumentsDTO.getBankStaComFinYearsExcel().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getBankStaComFinYearsExcel(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getBankStaComFinYearsExcel());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getBankStaComFinYearsExcelName().isEmpty()
								|| !startupDocumentsDTO.getBankStaComFinYearsExcelName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getBankStaComFinYearsExcelName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							bankStateComFinYearsExcel = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (bankStateComFinYearsExcel.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
										&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(
												startupDocumentsModel.getBankstacomfinyearsexcel(),
												startupDocumentsModel.getBankstacomfinyearsexcel(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getBankstacomfinyearsexcel());
									}
								}
							}
						}
					} else {
						bankStateComFinYearsExcel = existingStartupDocumentsModel.getBankstacomfinyearsexcel();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						bankStateComFinYearsExcel = existingStartupDocumentsModel.getBankstacomfinyearsexcel();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					bankStateComFinYearsExcel = existingStartupDocumentsModel.getBankstacomfinyearsexcel();
				}
			}
			startupDocumentsModel.setBankstacomfinyearsexcel(bankStateComFinYearsExcel);

			String quotationsDoc = null;
			if (startupDocumentsDTO.getQuotationsDoc() != null) {
				if (startupDocumentsDTO.getQuotationsDoc() instanceof byte[]
						&& startupDocumentsDTO.getQuotationsDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getQuotationsDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getQuotationsDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getQuotationsDocName().isEmpty()
								|| !startupDocumentsDTO.getQuotationsDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getQuotationsDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							quotationsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (quotationsDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getQuotationsdoc() != null
										&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getQuotationsdoc(),
												startupDocumentsModel.getQuotationsdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getQuotationsdoc());
									}
								}
							}
						}
					} else {
						quotationsDoc = existingStartupDocumentsModel.getQuotationsdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						quotationsDoc = existingStartupDocumentsModel.getQuotationsdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					quotationsDoc = existingStartupDocumentsModel.getQuotationsdoc();
				}
			}
			startupDocumentsModel.setQuotationsdoc(quotationsDoc);

			String textSummaryDoc = null;
			if (startupDocumentsDTO.getTextSummaryDoc() != null) {
				if (startupDocumentsDTO.getTextSummaryDoc() instanceof byte[]
						&& startupDocumentsDTO.getTextSummaryDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getTextSummaryDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getTextSummaryDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getTextSummaryDocName().isEmpty()
								|| !startupDocumentsDTO.getTextSummaryDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getTextSummaryDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							textSummaryDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (textSummaryDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getTextsummarydoc() != null
										&& !startupDocumentsModel.getTextsummarydoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getTextsummarydoc(),
												startupDocumentsModel.getTextsummarydoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getTextsummarydoc());
									}
								}
							}
						}
					} else {
						textSummaryDoc = existingStartupDocumentsModel.getTextsummarydoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						textSummaryDoc = existingStartupDocumentsModel.getTextsummarydoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					textSummaryDoc = existingStartupDocumentsModel.getTextsummarydoc();
				}
			}
			startupDocumentsModel.setTextsummarydoc(textSummaryDoc);

			String auditFinancialDoc = null;
			if (startupDocumentsDTO.getAuditFinancialDoc() != null) {
				if (startupDocumentsDTO.getAuditFinancialDoc() instanceof byte[]
						&& startupDocumentsDTO.getAuditFinancialDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getAuditFinancialDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getAuditFinancialDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getAuditFinancialDocName().isEmpty()
								|| !startupDocumentsDTO.getAuditFinancialDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getAuditFinancialDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							auditFinancialDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (auditFinancialDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getAuditfinancialdoc() != null
										&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getAuditfinancialdoc(),
												startupDocumentsModel.getAuditfinancialdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getAuditfinancialdoc());
									}
								}
							}
						}
					} else {
						auditFinancialDoc = existingStartupDocumentsModel.getAuditfinancialdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						auditFinancialDoc = existingStartupDocumentsModel.getAuditfinancialdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					auditFinancialDoc = existingStartupDocumentsModel.getAuditfinancialdoc();
				}
			}
			startupDocumentsModel.setAuditfinancialdoc(auditFinancialDoc);

			String aoaDoc = null;
			if (startupDocumentsDTO.getAoaDoc() != null) {
				if (startupDocumentsDTO.getAoaDoc() instanceof byte[] && startupDocumentsDTO.getAoaDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getAoaDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDocumentsDTO.getAoaDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getAoaDocName().isEmpty()
								|| !startupDocumentsDTO.getAoaDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getAoaDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							aoaDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (aoaDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getAoadoc() != null
										&& !startupDocumentsModel.getAoadoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getAoadoc(),
												startupDocumentsModel.getAoadoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getAoadoc());
									}
								}
							}
						}
					} else {
						aoaDoc = existingStartupDocumentsModel.getAoadoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						aoaDoc = existingStartupDocumentsModel.getAoadoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					aoaDoc = existingStartupDocumentsModel.getAoadoc();
				}
			}
			startupDocumentsModel.setAoadoc(aoaDoc);

			String startupIndiaDoc = null;
			if (startupDocumentsDTO.getStartupIndiaDoc() != null) {
				if (startupDocumentsDTO.getStartupIndiaDoc() instanceof byte[]
						&& startupDocumentsDTO.getStartupIndiaDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getStartupIndiaDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getStartupIndiaDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getStartupIndiaDocName().isEmpty()
								|| !startupDocumentsDTO.getStartupIndiaDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getStartupIndiaDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							startupIndiaDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (startupIndiaDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getStartupindiadoc() != null
										&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getStartupindiadoc(),
												startupDocumentsModel.getStartupindiadoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getStartupindiadoc());
									}
								}
							}
						}
					} else {
						startupIndiaDoc = existingStartupDocumentsModel.getStartupindiadoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						startupIndiaDoc = existingStartupDocumentsModel.getStartupindiadoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					startupIndiaDoc = existingStartupDocumentsModel.getStartupindiadoc();
				}
			}
			startupDocumentsModel.setStartupindiadoc(startupIndiaDoc);

			String filedcopiesdoc = null;
			if (startupDocumentsDTO.getFiledCopiesDoc() != null) {
				if (startupDocumentsDTO.getFiledCopiesDoc() instanceof byte[]
						&& startupDocumentsDTO.getFiledCopiesDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getFiledCopiesDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getFiledCopiesDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getFiledCopiesDocName().isEmpty()
								|| !startupDocumentsDTO.getFiledCopiesDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getFiledCopiesDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							filedcopiesdoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (filedcopiesdoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getFiledcopiesdoc() != null
										&& !startupDocumentsModel.getFiledcopiesdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getFiledcopiesdoc(),
												startupDocumentsModel.getFiledcopiesdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getFiledcopiesdoc());
									}
								}
							}
						}
					} else {
						filedcopiesdoc = existingStartupDocumentsModel.getFiledcopiesdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						filedcopiesdoc = existingStartupDocumentsModel.getFiledcopiesdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					filedcopiesdoc = existingStartupDocumentsModel.getFiledcopiesdoc();
				}
			}
			startupDocumentsModel.setFiledcopiesdoc(filedcopiesdoc);

			String dir3KycDoc = null;
			if (startupDocumentsDTO.getDir3KycDoc() != null) {
				if (startupDocumentsDTO.getDir3KycDoc() instanceof byte[]
						&& startupDocumentsDTO.getDir3KycDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getDir3KycDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getDir3KycDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getDir3KycDocName().isEmpty()
								|| !startupDocumentsDTO.getDir3KycDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getDir3KycDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							dir3KycDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (dir3KycDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getDir3kycdoc() != null
										&& !startupDocumentsModel.getDir3kycdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getDir3kycdoc(),
												startupDocumentsModel.getDir3kycdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getDir3kycdoc());
									}
								}
							}
						}
					} else {
						dir3KycDoc = existingStartupDocumentsModel.getDir3kycdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						dir3KycDoc = existingStartupDocumentsModel.getDir3kycdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					dir3KycDoc = existingStartupDocumentsModel.getDir3kycdoc();
				}
			}
			startupDocumentsModel.setDir3kycdoc(dir3KycDoc);

			String inc20ADoc = null;
			if (startupDocumentsDTO.getInc20ADoc() != null) {
				if (startupDocumentsDTO.getInc20ADoc() instanceof byte[]
						&& startupDocumentsDTO.getInc20ADoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getInc20ADoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getInc20ADoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getInc20ADocName().isEmpty()
								|| !startupDocumentsDTO.getInc20ADocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getInc20ADocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							inc20ADoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (inc20ADoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getInc20adoc() != null
										&& !startupDocumentsModel.getInc20adoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getInc20adoc(),
												startupDocumentsModel.getInc20adoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getInc20adoc());
									}
								}
							}
						}
					} else {
						inc20ADoc = existingStartupDocumentsModel.getInc20adoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						inc20ADoc = existingStartupDocumentsModel.getInc20adoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					inc20ADoc = existingStartupDocumentsModel.getInc20adoc();
				}
			}
			startupDocumentsModel.setInc20adoc(inc20ADoc);

			String formAocDoc = null;
			if (startupDocumentsDTO.getFormAocDoc() != null) {
				if (startupDocumentsDTO.getFormAocDoc() instanceof byte[]
						&& startupDocumentsDTO.getFormAocDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getFormAocDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getFormAocDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getFormAocDocName().isEmpty()
								|| !startupDocumentsDTO.getFormAocDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getFormAocDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							formAocDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (formAocDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getFormaocdoc() != null
										&& !startupDocumentsModel.getFormaocdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getFormaocdoc(),
												startupDocumentsModel.getFormaocdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getFormaocdoc());
									}
								}
							}
						}
					} else {
						formAocDoc = existingStartupDocumentsModel.getFormaocdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						formAocDoc = existingStartupDocumentsModel.getFormaocdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					formAocDoc = existingStartupDocumentsModel.getFormaocdoc();
				}
			}
			startupDocumentsModel.setFormaocdoc(formAocDoc);

			String formMgtDoc = null;
			if (startupDocumentsDTO.getFormMgtDoc() != null) {
				if (startupDocumentsDTO.getFormMgtDoc() instanceof byte[]
						&& startupDocumentsDTO.getFormMgtDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getFormMgtDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getFormMgtDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getFormMgtDocName().isEmpty()
								|| !startupDocumentsDTO.getFormMgtDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getFormMgtDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							formMgtDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (formMgtDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getFormmgtdoc() != null
										&& !startupDocumentsModel.getFormmgtdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getFormmgtdoc(),
												startupDocumentsModel.getFormmgtdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getFormmgtdoc());
									}
								}
							}
						}
					} else {
						formMgtDoc = existingStartupDocumentsModel.getFormmgtdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						formMgtDoc = existingStartupDocumentsModel.getFormmgtdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					formMgtDoc = existingStartupDocumentsModel.getFormmgtdoc();
				}
			}
			startupDocumentsModel.setFormmgtdoc(formMgtDoc);

			String formDptDoc = null;
			if (startupDocumentsDTO.getFormDptDoc() != null) {
				if (startupDocumentsDTO.getFormDptDoc() instanceof byte[]
						&& startupDocumentsDTO.getFormDptDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getFormDptDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getFormDptDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getFormDptDocName().isEmpty()
								|| !startupDocumentsDTO.getFormDptDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getFormDptDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							formDptDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (formDptDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getFormdptdoc() != null
										&& !startupDocumentsModel.getFormdptdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getFormdptdoc(),
												startupDocumentsModel.getFormdptdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getFormdptdoc());
									}
								}
							}
						}
					} else {
						formDptDoc = existingStartupDocumentsModel.getFormdptdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						formDptDoc = existingStartupDocumentsModel.getFormdptdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					formDptDoc = existingStartupDocumentsModel.getFormdptdoc();
				}
			}
			startupDocumentsModel.setFormdptdoc(formDptDoc);

			String esiChllansDoc = null;
			if (startupDocumentsDTO.getEsiChllansDoc() != null) {
				if (startupDocumentsDTO.getEsiChllansDoc() instanceof byte[]
						&& startupDocumentsDTO.getEsiChllansDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getEsiChllansDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getEsiChllansDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getEsiChllansDocName().isEmpty()
								|| !startupDocumentsDTO.getEsiChllansDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getEsiChllansDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							esiChllansDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (esiChllansDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getEsichllansdoc() != null
										&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getEsichllansdoc(),
												startupDocumentsModel.getEsichllansdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getEsichllansdoc());
									}
								}
							}
						}
					} else {
						esiChllansDoc = existingStartupDocumentsModel.getEsichllansdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						esiChllansDoc = existingStartupDocumentsModel.getEsichllansdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					esiChllansDoc = existingStartupDocumentsModel.getEsichllansdoc();
				}
			}
			startupDocumentsModel.setEsichllansdoc(esiChllansDoc);

			String pfChllansDoc = null;
			if (startupDocumentsDTO.getPfChallansDoc() != null) {
				if (startupDocumentsDTO.getPfChallansDoc() instanceof byte[]
						&& startupDocumentsDTO.getPfChallansDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getPfChallansDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getPfChallansDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getPfChallansDocName().isEmpty()
								|| !startupDocumentsDTO.getPfChallansDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getPfChallansDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							pfChllansDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (pfChllansDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getPfchallansdoc() != null
										&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getPfchallansdoc(),
												startupDocumentsModel.getPfchallansdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getPfchallansdoc());
									}
								}
							}
						}
					} else {
						pfChllansDoc = existingStartupDocumentsModel.getPfchallansdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						pfChllansDoc = existingStartupDocumentsModel.getPfchallansdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					pfChllansDoc = existingStartupDocumentsModel.getPfchallansdoc();
				}
			}
			startupDocumentsModel.setPfchallansdoc(pfChllansDoc);

			String detailsOfShopDoc = null;
			if (startupDocumentsDTO.getDetailsOfShopDoc() != null) {
				if (startupDocumentsDTO.getDetailsOfShopDoc() instanceof byte[]
						&& startupDocumentsDTO.getDetailsOfShopDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getDetailsOfShopDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getDetailsOfShopDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getDetailsOfShopDocName().isEmpty()
								|| !startupDocumentsDTO.getDetailsOfShopDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getDetailsOfShopDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							detailsOfShopDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (detailsOfShopDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getDetailsofshopdoc() != null
										&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getDetailsofshopdoc(),
												startupDocumentsModel.getDetailsofshopdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getDetailsofshopdoc());
									}
								}
							}
						}
					} else {
						detailsOfShopDoc = existingStartupDocumentsModel.getDetailsofshopdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						detailsOfShopDoc = existingStartupDocumentsModel.getDetailsofshopdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					detailsOfShopDoc = existingStartupDocumentsModel.getDetailsofshopdoc();
				}
			}
			startupDocumentsModel.setDetailsofshopdoc(detailsOfShopDoc);

			String detailsOfProfDoc = null;
			if (startupDocumentsDTO.getDetailsOfProfDoc() != null) {
				if (startupDocumentsDTO.getDetailsOfProfDoc() instanceof byte[]
						&& startupDocumentsDTO.getDetailsOfProfDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getDetailsOfProfDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getDetailsOfProfDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getDetailsOfProfDocName().isEmpty()
								|| !startupDocumentsDTO.getDetailsOfProfDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getDetailsOfProfDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							detailsOfProfDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (detailsOfProfDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getDetailsofprofdoc() != null
										&& !startupDocumentsModel.getDetailsofprofdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getDetailsofprofdoc(),
												startupDocumentsModel.getDetailsofprofdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getDetailsofprofdoc());
									}
								}
							}
						}
					} else {
						detailsOfProfDoc = existingStartupDocumentsModel.getDetailsofprofdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						detailsOfProfDoc = existingStartupDocumentsModel.getDetailsofprofdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					detailsOfProfDoc = existingStartupDocumentsModel.getDetailsofprofdoc();
				}
			}
			startupDocumentsModel.setDetailsofprofdoc(detailsOfProfDoc);

			String companyLoanDoc = null;
			if (startupDocumentsDTO.getCompanyLoanDoc() != null) {
				if (startupDocumentsDTO.getCompanyLoanDoc() instanceof byte[]
						&& startupDocumentsDTO.getCompanyLoanDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getCompanyLoanDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getCompanyLoanDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getCompanyLoanDocName().isEmpty()
								|| !startupDocumentsDTO.getCompanyLoanDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getCompanyLoanDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							companyLoanDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (companyLoanDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getCompanyloandoc() != null
										&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getCompanyloandoc(),
												startupDocumentsModel.getCompanyloandoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getCompanyloandoc());
									}
								}
							}
						}
					} else {
						companyLoanDoc = existingStartupDocumentsModel.getCompanyloandoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						companyLoanDoc = existingStartupDocumentsModel.getCompanyloandoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					companyLoanDoc = existingStartupDocumentsModel.getCompanyloandoc();
				}
			}
			startupDocumentsModel.setCompanyloandoc(companyLoanDoc);

			String auditorConfirmDoc = null;
			if (startupDocumentsDTO.getAuditorConfirmDoc() != null) {
				if (startupDocumentsDTO.getAuditorConfirmDoc() instanceof byte[]
						&& startupDocumentsDTO.getAuditorConfirmDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getAuditorConfirmDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getAuditorConfirmDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getAuditorConfirmDocName().isEmpty()
								|| !startupDocumentsDTO.getAuditorConfirmDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getAuditorConfirmDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							auditorConfirmDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (auditorConfirmDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getAuditorconfirmdoc() != null
										&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getAuditorconfirm(),
												startupDocumentsModel.getAuditorconfirmdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getAuditorconfirmdoc());
									}
								}
							}
						}
					} else {
						auditorConfirmDoc = existingStartupDocumentsModel.getAuditorconfirmdoc();
					}
					startupDocumentsModel.setAuditorconfirmdoc(auditorConfirmDoc);
				} else {
					if (existingStartupDocumentsModel != null) {
						auditorConfirmDoc = existingStartupDocumentsModel.getAuditorconfirmdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					auditorConfirmDoc = existingStartupDocumentsModel.getAuditorconfirmdoc();
				}
			}
			startupDocumentsModel.setAuditorconfirmdoc(auditorConfirmDoc);

			String employmentAgreeDoc = null;
			if (startupDocumentsDTO.getEmploymentAgreeDoc() != null) {
				if (startupDocumentsDTO.getEmploymentAgreeDoc() instanceof byte[]
						&& startupDocumentsDTO.getEmploymentAgreeDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getEmploymentAgreeDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getEmploymentAgreeDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getEmploymentAgreeDocName().isEmpty()
								|| !startupDocumentsDTO.getEmploymentAgreeDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getEmploymentAgreeDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							employmentAgreeDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (employmentAgreeDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getEmploymentagreedoc() != null
										&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getEmploymentagreedoc(),
												startupDocumentsModel.getEmploymentagreedoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getEmploymentagreedoc());
									}
								}
							}
						}
					} else {
						employmentAgreeDoc = existingStartupDocumentsModel.getEmploymentagreedoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						employmentAgreeDoc = existingStartupDocumentsModel.getEmploymentagreedoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					employmentAgreeDoc = existingStartupDocumentsModel.getEmploymentagreedoc();
				}
			}
			startupDocumentsModel.setEmploymentagreedoc(employmentAgreeDoc);

			String llpIncorporationDoc = null;
			if (startupDocumentsDTO.getLlpIncorporationDoc() != null) {
				if (startupDocumentsDTO.getLlpIncorporationDoc() instanceof byte[]
						&& startupDocumentsDTO.getLlpIncorporationDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getLlpIncorporationDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getLlpIncorporationDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getLlpIncorporationDocName().isEmpty()
								|| !startupDocumentsDTO.getLlpIncorporationDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getLlpIncorporationDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							llpIncorporationDoc = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (llpIncorporationDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getLlpincorporationdoc() != null
										&& !startupDocumentsModel.getLlpincorporationdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getLlpincorporationdoc(),
												startupDocumentsModel.getLlpincorporationdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getLlpincorporationdoc());
									}
								}
							}
						}
					} else {
						llpIncorporationDoc = existingStartupDocumentsModel.getLlpincorporationdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						llpIncorporationDoc = existingStartupDocumentsModel.getLlpincorporationdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					llpIncorporationDoc = existingStartupDocumentsModel.getLlpincorporationdoc();
				}
			}
			startupDocumentsModel.setLlpincorporationdoc(llpIncorporationDoc);

			String llpAgreeDoc = null;
			if (startupDocumentsDTO.getLlpAgreeDoc() != null) {
				if (startupDocumentsDTO.getLlpAgreeDoc() instanceof byte[]
						&& startupDocumentsDTO.getLlpAgreeDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getLlpAgreeDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getLlpAgreeDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getLlpAgreeDocName().isEmpty()
								|| !startupDocumentsDTO.getLlpAgreeDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getLlpAgreeDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							llpAgreeDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (llpAgreeDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getLlpagreedoc() != null
										&& !startupDocumentsModel.getLlpagreedoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getLlpagreedoc(),
												startupDocumentsModel.getLlpagreedoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getLlpagreedoc());
									}
								}
							}
						}
					} else {
						llpAgreeDoc = existingStartupDocumentsModel.getLlpagreedoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						llpAgreeDoc = existingStartupDocumentsModel.getLlpagreedoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					llpAgreeDoc = existingStartupDocumentsModel.getLlpagreedoc();
				}
			}
			startupDocumentsModel.setLlpagreedoc(llpAgreeDoc);

			String filLipDoc = null;
			if (startupDocumentsDTO.getFilLipDoc() != null) {
				if (startupDocumentsDTO.getFilLipDoc() instanceof byte[]
						&& startupDocumentsDTO.getFilLipDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getFilLipDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getFilLipDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getFilLipDocName().isEmpty()
								|| !startupDocumentsDTO.getFilLipDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getFilLipDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							filLipDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (filLipDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getFillipdoc() != null
										&& !startupDocumentsModel.getFillipdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getFillipdoc(),
												startupDocumentsModel.getFillipdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getFillipdoc());
									}
								}
							}
						}
					} else {
						filLipDoc = existingStartupDocumentsModel.getFillipdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						filLipDoc = existingStartupDocumentsModel.getFillipdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					filLipDoc = existingStartupDocumentsModel.getFillipdoc();
				}
			}
			startupDocumentsModel.setFillipdoc(filLipDoc);

			String runLlpDoc = null;
			if (startupDocumentsDTO.getRunLlpDoc() != null) {
				if (startupDocumentsDTO.getRunLlpDoc() instanceof byte[]
						&& startupDocumentsDTO.getRunLlpDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getRunLlpDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getRunLlpDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getRunLlpDocName().isEmpty()
								|| !startupDocumentsDTO.getRunLlpDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getRunLlpDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							runLlpDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (runLlpDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getRunllpdoc() != null
										&& !startupDocumentsModel.getRunllpdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getRunllpdoc(),
												startupDocumentsModel.getRunllpdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getRunllpdoc());
									}
								}
							}
						}
					} else {
						runLlpDoc = existingStartupDocumentsModel.getRunllpdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						runLlpDoc = existingStartupDocumentsModel.getRunllpdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					runLlpDoc = existingStartupDocumentsModel.getRunllpdoc();
				}
			}
			startupDocumentsModel.setRunllpdoc(runLlpDoc);

			String form3LlpDoc = null;
			if (startupDocumentsDTO.getForm3LlpDoc() != null) {
				if (startupDocumentsDTO.getForm3LlpDoc() instanceof byte[]
						&& startupDocumentsDTO.getForm3LlpDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getForm3LlpDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getForm3LlpDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getForm3LlpDocName().isEmpty()
								|| !startupDocumentsDTO.getForm3LlpDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getForm3LlpDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							form3LlpDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (form3LlpDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getForm3llpdoc() != null
										&& !startupDocumentsModel.getForm3llpdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getForm3llpdoc(),
												startupDocumentsModel.getForm3llpdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getForm3llpdoc());
									}
								}
							}
						}
					} else {
						form3LlpDoc = existingStartupDocumentsModel.getForm3llpdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						form3LlpDoc = existingStartupDocumentsModel.getForm3llpdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					form3LlpDoc = existingStartupDocumentsModel.getForm3llpdoc();
				}
			}
			startupDocumentsModel.setForm3llpdoc(form3LlpDoc);

			String form8SasDoc = null;
			if (startupDocumentsDTO.getForm8SasDoc() != null) {
				if (startupDocumentsDTO.getForm8SasDoc() instanceof byte[]
						&& startupDocumentsDTO.getForm8SasDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getForm8SasDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getForm8SasDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getForm8SasDocName().isEmpty()
								|| !startupDocumentsDTO.getForm8SasDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getForm8SasDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							form8SasDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (form8SasDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getForm8sasdoc() != null
										&& !startupDocumentsModel.getForm8sasdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getForm8sasdoc(),
												startupDocumentsModel.getForm8sasdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getForm8sasdoc());
									}
								}
							}
						}
					} else {
						form8SasDoc = existingStartupDocumentsModel.getForm8sasdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						form8SasDoc = existingStartupDocumentsModel.getForm8sasdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					form8SasDoc = existingStartupDocumentsModel.getForm8sasdoc();
				}
			}
			startupDocumentsModel.setForm8sasdoc(form8SasDoc);

			String form11LlpDoc = null;
			if (startupDocumentsDTO.getForm11LlpDoc() != null) {
				if (startupDocumentsDTO.getForm11LlpDoc() instanceof byte[]
						&& startupDocumentsDTO.getForm11LlpDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getForm11LlpDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getForm11LlpDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getForm11LlpDocName().isEmpty()
								|| !startupDocumentsDTO.getForm11LlpDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getForm11LlpDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							form11LlpDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (form11LlpDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getForm11llpdoc() != null
										&& !startupDocumentsModel.getForm11llpdoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getForm11llpdoc(),
												startupDocumentsModel.getForm11llpdoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getForm11llpdoc());
									}
								}
							}
						}
					} else {
						form11LlpDoc = existingStartupDocumentsModel.getForm11llpdoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						form11LlpDoc = existingStartupDocumentsModel.getForm11llpdoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					form11LlpDoc = existingStartupDocumentsModel.getForm11llpdoc();
				}
			}
			startupDocumentsModel.setForm11llpdoc(form11LlpDoc);

			String businessPlanDoc = null;
			if (startupDocumentsDTO.getBusinessPlanDoc() != null) {
				if (startupDocumentsDTO.getBusinessPlanDoc() instanceof byte[]
						&& startupDocumentsDTO.getBusinessPlanDoc().length > 0) {

					if (!Arrays.equals(startupDocumentsDTO.getBusinessPlanDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupDocumentsDTO.getBusinessPlanDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupDocumentsDTO.getBusinessPlanDocName().isEmpty()
								|| !startupDocumentsDTO.getBusinessPlanDocName().contains("."))
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

						String fullFileName = startupDocumentsDTO.getBusinessPlanDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							businessPlanDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (businessPlanDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (startupDocumentsModel != null) {
								if (startupDocumentsModel.getBusinessplandoc() != null
										&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(startupDocumentsModel.getBusinessplandoc(),
												startupDocumentsModel.getBusinessplandoc(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ startupDocumentsModel.getBusinessplandoc());
									}
								}
							}
						}
					} else {
						businessPlanDoc = existingStartupDocumentsModel.getBusinessplandoc();
					}
				} else {
					if (existingStartupDocumentsModel != null) {
						businessPlanDoc = existingStartupDocumentsModel.getBusinessplandoc();
					}
				}
			} else {
				if (existingStartupDocumentsModel != null) {
					businessPlanDoc = existingStartupDocumentsModel.getBusinessplandoc();
				}
			}
			startupDocumentsModel.setBusinessplandoc(businessPlanDoc);

			if (startupDocumentsDTO.getVendorDetails() != null && startupDocumentsDTO.getVendorDetails().size() > 0) {
				List<VendorModel> vendorModelList = new ArrayList<>();
				for (VendorDTO vendorDTO : startupDocumentsDTO.getVendorDetails()) {

					VendorModel existingVendorModel = vendorRepository
							.findByIdAndActive(vendorDTO.getId() > 0 ? vendorDTO.getId() : 0, true);
					VendorModel vendorModel = VendorModel.builder()
							.id(existingVendorModel != null ? existingVendorModel.getId() : 0)
							.startupapplicationid(startupApplicationModel.getId()).name(vendorDTO.getName())
							.email(vendorDTO.getEmail()).phone(vendorDTO.getPhone()).active(true)
							.createdby(existingVendorModel != null ? existingVendorModel.getCreatedby()
									: userModel.getName())
							.createdtimestamp(existingVendorModel != null ? existingVendorModel.getCreatedtimestamp()
									: ZonedDateTime.now())
							.modifiedby(existingVendorModel != null ? userModel.getName() : null)
							.modifiedtimestamp(existingVendorModel != null ? ZonedDateTime.now() : null).build();

					vendorModelList.add(vendorModel);
				}
				vendorRepository.saveAll(vendorModelList);
			}

			if (startupDocumentsDTO.getStartupDinDetails() != null
					&& startupDocumentsDTO.getStartupDinDetails().size() > 0) {
				List<StartupDinDetailsModel> startupDinDetailsModelList = new ArrayList<>();
				for (StartupDinDTO startupDinDTO : startupDocumentsDTO.getStartupDinDetails()) {

					StartupDinDetailsModel existingStartupDinDetailsModel = startupDinDetailsRepository
							.findByIdAndActive(startupDinDTO.getId() > 0 ? startupDinDTO.getId() : 0, true);
					StartupDinDetailsModel startupDinDetailsModel = StartupDinDetailsModel.builder()
							.id(existingStartupDinDetailsModel != null ? existingStartupDinDetailsModel.getId() : 0)
							.startupapplicationid(startupApplicationModel.getId()).name(startupDinDTO.getName())
							.address(startupDinDTO.getAddress()).dateofappointment(startupDinDTO.getDateOfAppointment())
							.active(true).din(startupDinDTO.getDin()).remarks(startupDinDTO.getRemarks())
							.createdby(existingStartupDinDetailsModel != null
									? existingStartupDinDetailsModel.getCreatedby()
									: userModel.getName())
							.createdtimestamp(existingStartupDinDetailsModel != null
									? existingStartupDinDetailsModel.getCreatedtimestamp()
									: ZonedDateTime.now())
							.modifiedby(existingStartupDinDetailsModel != null ? userModel.getName() : null)
							.modifiedtimestamp(existingStartupDinDetailsModel != null ? ZonedDateTime.now() : null)
							.build();

					startupDinDetailsModelList.add(startupDinDetailsModel);
				}
				startupDinDetailsModelList = startupDinDetailsRepository.saveAll(startupDinDetailsModelList);
				activityUtil.startupDinDetailsActivitySave(startupDinDetailsModelList);
			}

			startupDocumentsModel = startupDocumentsRespository.save(startupDocumentsModel);
			activityUtil.startupDocumentsActivitySave(startupDocumentsModel);
			response.setResponseStatus("Success");
			response.setId(startupDocumentsModel.getId());
		} else {
			response.setResponseStatus("Failed");
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}
		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> vendorRemove(Long id) {

		VendorModel vendorModel = vendorRepository.findByIdAndActive(id, true);
		if (vendorModel != null) {
			vendorModel.setActive(false);
			vendorModel.setModifiedby(jwtTokenUtil.getUserName());
			vendorModel.setModifiedtimestamp(ZonedDateTime.now());
			vendorRepository.save(vendorModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> organizationChartRemove(Long id) {

		StartupOrganizationChartModel startupOrganizationChart = startupOrganizationChartRepository
				.findByIdAndActive(id, true);
		if (startupOrganizationChart != null) {
			startupOrganizationChart.setActive(false);
			startupOrganizationChart.setModifiedby(jwtTokenUtil.getUserName());
			startupOrganizationChart.setModifiedtimestamp(ZonedDateTime.now());
			startupOrganizationChartRepository.save(startupOrganizationChart);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<StartupDocumentsDTO> documentsGet() {

		ResponseDTO response = new ResponseDTO();
		StartupDocumentsDTO startupDocumentsDTO = new StartupDocumentsDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {

			StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);

			if (startupDocumentsModel != null) {
				startupDocumentsDTO = StartupDocumentsDTO.builder()
						.disOfRelaParty(startupDocumentsModel.getDisofrelaparty())
						.startupId(startupDocumentsModel.getStartupid()).gstLogin(startupDocumentsModel.getGstlogin())
						.gstPassword(startupDocumentsModel.getGstpassword())
						.incTaxLogin(startupDocumentsModel.getInctaxlogin())
						.incTaxPassword(startupDocumentsModel.getInctaxpassword())
						.auditorConfirm(startupDocumentsModel.getAuditorconfirm())
						.dpinOfAllDesigPartners(startupDocumentsModel.getDpinofalldesigpartners())
						.dinNos(startupDocumentsModel.getDinnos())
						.employeeBreakup(startupDocumentsModel.getEmployeebreakup()).build();

				if (startupDocumentsModel.getExistingcustomerpresent() != null) {
					startupDocumentsDTO.setExistingCustomerPresent(startupDocumentsModel.getExistingcustomerpresent());
				}
				if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
						&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getBankstacomfinyearsdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setBankStaComFinYearsDocURL(preSignedFileUrl);
						startupDocumentsDTO.setBankStaComFinYearsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
						&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {

					String fileName = startupDocumentsModel.getBankstacomfinyearsexcel();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setBankStaComFinYearsExcelURL(preSignedFileUrl);
						startupDocumentsDTO.setBankStaComFinYearsExcel("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getQuotationsdoc() != null
						&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getQuotationsdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setQuotationsDocURL(preSignedFileUrl);
						startupDocumentsDTO.setQuotationsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getTextsummarydoc() != null
						&& !startupDocumentsModel.getTextsummarydoc().isEmpty()) {

					String fileName = startupDocumentsModel.getTextsummarydoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setTextSummaryDocURL(preSignedFileUrl);
						startupDocumentsDTO.setTextSummaryDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getAuditfinancialdoc() != null
						&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getAuditfinancialdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setAuditFinancialDocURL(preSignedFileUrl);
						startupDocumentsDTO.setAuditFinancialDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {

					String fileName = startupDocumentsModel.getAoadoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setAoaDocURL(preSignedFileUrl);
						startupDocumentsDTO.setAoaDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getStartupindiadoc() != null
						&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {

					String fileName = startupDocumentsModel.getStartupindiadoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setStartupIndiaDocURL(preSignedFileUrl);
						startupDocumentsDTO.setStartupIndiaDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getFiledcopiesdoc() != null
						&& !startupDocumentsModel.getFiledcopiesdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getFiledcopiesdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setFiledCopiesDocURL(preSignedFileUrl);
						startupDocumentsDTO.setFiledCopiesDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getDir3kycdoc() != null && !startupDocumentsModel.getDir3kycdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getDir3kycdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setDir3KycDocURL(preSignedFileUrl);
						startupDocumentsDTO.setDir3KycDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getInc20adoc() != null && !startupDocumentsModel.getInc20adoc().isEmpty()) {

					String fileName = startupDocumentsModel.getInc20adoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setInc20ADocURL(preSignedFileUrl);
						startupDocumentsDTO.setInc20ADoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getFormaocdoc() != null && !startupDocumentsModel.getFormaocdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getFormaocdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setFormAocDocURL(preSignedFileUrl);
						;
						startupDocumentsDTO.setFormAocDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getFormmgtdoc() != null && !startupDocumentsModel.getFormmgtdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getFormmgtdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setFormMgtDocURL(preSignedFileUrl);
						startupDocumentsDTO.setFormMgtDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getFormdptdoc() != null && !startupDocumentsModel.getFormdptdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getFormdptdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setFormDptDocURL(preSignedFileUrl);
						startupDocumentsDTO.setFormDptDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getEsichllansdoc() != null
						&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getEsichllansdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setEsiChllansDocURL(preSignedFileUrl);
						startupDocumentsDTO.setEsiChllansDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getPfchallansdoc() != null
						&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getPfchallansdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setPfChallansDocURL(preSignedFileUrl);
						startupDocumentsDTO.setPfChallansDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getDetailsofshopdoc() != null
						&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getDetailsofshopdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setDetailsOfShopDocURL(preSignedFileUrl);
						startupDocumentsDTO.setDetailsOfShopDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getDetailsofprofdoc() != null
						&& !startupDocumentsModel.getDetailsofprofdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getDetailsofprofdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setDetailsOfProfDocURL(preSignedFileUrl);
						startupDocumentsDTO.setDetailsOfProfDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getCompanyloandoc() != null
						&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {

					String fileName = startupDocumentsModel.getCompanyloandoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setCompanyLoanDocURL(preSignedFileUrl);
						startupDocumentsDTO.setCompanyLoanDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getAuditorconfirmdoc() != null
						&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getAuditorconfirmdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setAuditorConfirmDocURL(preSignedFileUrl);
						startupDocumentsDTO.setAuditorConfirmDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getEmploymentagreedoc() != null
						&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {

					String fileName = startupDocumentsModel.getEmploymentagreedoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setEmploymentAgreeDocURL(preSignedFileUrl);
						startupDocumentsDTO.setEmploymentAgreeDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getLlpincorporationdoc() != null
						&& !startupDocumentsModel.getLlpincorporationdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getLlpincorporationdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setLlpIncorporationDocURL(preSignedFileUrl);
						startupDocumentsDTO.setLlpIncorporationDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getLlpagreedoc() != null
						&& !startupDocumentsModel.getLlpagreedoc().isEmpty()) {

					String fileName = startupDocumentsModel.getLlpagreedoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setLlpAgreeDocURL(preSignedFileUrl);
						startupDocumentsDTO.setLlpAgreeDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getFillipdoc() != null && !startupDocumentsModel.getFillipdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getFillipdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setFilLipDocURL(preSignedFileUrl);
						startupDocumentsDTO.setFilLipDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getRunllpdoc() != null && !startupDocumentsModel.getRunllpdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getRunllpdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setRunLlpDocURL(preSignedFileUrl);
						startupDocumentsDTO.setRunLlpDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getForm3llpdoc() != null
						&& !startupDocumentsModel.getForm3llpdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getForm3llpdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setForm3LlpDocURL(preSignedFileUrl);
						startupDocumentsDTO.setForm3LlpDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getForm8sasdoc() != null
						&& !startupDocumentsModel.getForm8sasdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getForm8sasdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setForm8SasDocURL(preSignedFileUrl);
						startupDocumentsDTO.setForm8SasDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getForm11llpdoc() != null
						&& !startupDocumentsModel.getForm11llpdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getForm11llpdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setForm11LlpDocURL(preSignedFileUrl);
						startupDocumentsDTO.setForm11LlpDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupDocumentsModel.getBusinessplandoc() != null
						&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {

					String fileName = startupDocumentsModel.getBusinessplandoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDocumentsDTO.setBusinessPlanDocURL(preSignedFileUrl);
						startupDocumentsDTO.setBusinessPlanDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				List<VendorModel> vendorModelList = vendorRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (vendorModelList != null && vendorModelList.size() > 0) {
					List<VendorDTO> vendorDTOList = new ArrayList<>();
					for (VendorModel vendorModel : vendorModelList) {

						VendorDTO vendorDTO = VendorDTO.builder().id(vendorModel.getId())
								.startupId(vendorModel.getStartupapplicationid()).name(vendorModel.getName())
								.email(vendorModel.getEmail()).phone(vendorModel.getPhone()).build();

						vendorDTOList.add(vendorDTO);
					}
					startupDocumentsDTO.setVendorDetails(vendorDTOList);
				}

				List<StartupDinDetailsModel> startupDinDetailsModelList = startupDinDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupDinDetailsModelList != null && startupDinDetailsModelList.size() > 0) {
					List<StartupDinDTO> startupDinDTOList = new ArrayList<>();
					for (StartupDinDetailsModel startupDinDetailsModel : startupDinDetailsModelList) {

						StartupDinDTO startupDinDTO = StartupDinDTO.builder().id(startupDinDetailsModel.getId())
								.startupId(startupDinDetailsModel.getStartupapplicationid())
								.name(startupDinDetailsModel.getName()).address(startupDinDetailsModel.getAddress())
								.remarks(startupDinDetailsModel.getRemarks()).din(startupDinDetailsModel.getDin())
								.dateOfAppointment(startupDinDetailsModel.getDateofappointment()).build();

						startupDinDTOList.add(startupDinDTO);
					}
					startupDocumentsDTO.setStartupDinDetails(startupDinDTOList);
				}
			}
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() < 8 || (startupPartnerModel.getSelected() == 12)
						|| startupPartnerModel.getSelected() == 30 || startupPartnerModel.getSelected() == 14) {
					startupDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupDocumentsDTO.setEditForm(startupApplicationModel.isEdit());
			}

			startupDocumentsDTO.setId(startupApplicationModel.getId());
			startupDocumentsDTO.setSuperEdit(startupApplicationModel.isSuperedit());
		}

		startupDocumentsDTO.setResponse(response);
		response.setResponseStatus("Success");
		return new ResponseEntity<StartupDocumentsDTO>(startupDocumentsDTO, HttpStatus.OK);
	}

	public ResponseEntity<String> validatePan(String pan) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (pan != null && !pan.isEmpty()) {
			pan = pan.replace(" ", "+");
			AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			try {
				pan = aesUtil.decrypt(pan);
			} catch (Exception e) {
				logger.error("Unable to Decrypt Pan :: " + pan);
				return new ResponseEntity<String>("Invalid", HttpStatus.OK);
			}
			List<StartupApplicationModel> startupApplicationModel = startupApplicationRepository
					.findByPannumberAndActive(pan, true);
			if (startupApplicationModel != null && startupApplicationModel.size() > 1) {
				return new ResponseEntity<String>("Failed", HttpStatus.OK);
			} else if (startupApplicationModel != null && startupApplicationModel.size() > 0) {
				if (startupApplicationModel.get(0).getUserid() != userModel.getId()) {
					return new ResponseEntity<String>("Failed", HttpStatus.OK);
				} else {
					return new ResponseEntity<String>("Success", HttpStatus.OK);
				}
			} else {
				return new ResponseEntity<String>("Success", HttpStatus.OK);
			}
		} else {
			return new ResponseEntity<String>("Invalid", HttpStatus.OK);
		}

	}

	public ResponseEntity<String> validateCin(String cin) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (cin != null && !cin.isEmpty()) {
			cin = cin.replace(" ", "+");
			try {
				AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
				cin = aesUtil.decrypt(cin);
			} catch (Exception e) {
				logger.error("Unable to Decrypt cin :: " + cin);
				return new ResponseEntity<String>("Invalid", HttpStatus.OK);
			}
			List<StartupApplicationModel> startupApplicationModel = startupApplicationRepository
					.findByCertificatenumberAndActive(cin, true);
			if (startupApplicationModel != null && startupApplicationModel.size() > 1) {
				return new ResponseEntity<String>("Failed", HttpStatus.OK);
			} else if (startupApplicationModel != null && startupApplicationModel.size() > 0) {
				if (startupApplicationModel.get(0).getUserid() != userModel.getId()) {
					return new ResponseEntity<String>("Failed", HttpStatus.OK);
				} else {
					return new ResponseEntity<String>("Success", HttpStatus.OK);
				}
			} else {
				return new ResponseEntity<String>("Success", HttpStatus.OK);
			}
		} else {
			return new ResponseEntity<String>("Invalid", HttpStatus.OK);
		}

	}

	public ResponseEntity<String> founderValidatePan(String pan) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (pan != null && !pan.isEmpty()) {
			pan = pan.replace(" ", "+");
			AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			try {
				pan = aesUtil.decrypt(pan);
			} catch (Exception e) {
				logger.error("Unable to Decrypt Pan :: " + pan);
				return new ResponseEntity<String>("Invalid", HttpStatus.OK);
			}
			List<StartupFoundersModel> startupFoundersModel = startupFoundersRepository.findByPannumberAndActive(pan,
					true);
			if (startupFoundersModel != null && startupFoundersModel.size() > 1) {
				return new ResponseEntity<String>("Failed", HttpStatus.OK);
			} else if (startupFoundersModel != null && startupFoundersModel.size() > 0) {
				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByIdAndActive(startupFoundersModel.get(0).getStartupapplicationid(), true);
				if (startupApplicationModel != null) {
					if (startupApplicationModel.getUserid() != userModel.getId()) {
						return new ResponseEntity<String>("Failed", HttpStatus.OK);
					} else {
						return new ResponseEntity<String>("Success", HttpStatus.OK);
					}
				} else {
					logger.error("Startup Application not present :: " + pan);
					return new ResponseEntity<String>("Invalid", HttpStatus.OK);
				}
			} else {
				return new ResponseEntity<String>("Success", HttpStatus.OK);
			}
		} else {
			return new ResponseEntity<String>("Invalid", HttpStatus.OK);
		}
	}

	public ResponseEntity<String> founderEmailVerify(String email) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		if (email != null && !email.isEmpty()) {
			email = email.replace(" ", "+");
			AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
			try {
				email = aesUtil.decrypt(email);
			} catch (Exception e) {
				logger.error("Unable to Decrypt email :: " + email);
				return new ResponseEntity<String>("Invalid", HttpStatus.OK);
			}

			List<StartupFoundersModel> startupFoundersModel = startupFoundersRepository.findByEmailAndActive(email,
					true);
			if (startupFoundersModel != null && startupFoundersModel.size() > 1) {
				return new ResponseEntity<String>("Failed", HttpStatus.OK);
			} else if (startupFoundersModel != null && startupFoundersModel.size() > 0) {
				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByIdAndActive(startupFoundersModel.get(0).getStartupapplicationid(), true);
				if (startupApplicationModel != null) {
					if (startupApplicationModel.getUserid() != userModel.getId()) {
						return new ResponseEntity<String>("Failed", HttpStatus.OK);
					} else {
						return new ResponseEntity<String>("Success", HttpStatus.OK);
					}
				} else {
					logger.error("Startup Application not present :: " + email);
					return new ResponseEntity<String>("Invalid", HttpStatus.OK);
				}
			} else {
				return new ResponseEntity<String>("Success", HttpStatus.OK);
			}
		} else {
			return new ResponseEntity<String>("Invalid", HttpStatus.OK);
		}
	}

	public ResponseEntity<ResponseDTO> lddSectionOneSave(StartupLddDetailsOneDTO startupLddDetailsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

//		Boolean domain = false;
//		String domainDoc = null;
//		if (startupLddDetailsDTO.getDomain() != null) {
//			domain = startupLddDetailsDTO.getDomain();
//			if (startupLddDetailsDTO.getDomain() == true) {
//				if (startupLddDetailsDTO.getDomainDoc() != null && startupLddDetailsDTO.getDomainDoc().length > 0) {
//
//					if (!Arrays.equals(startupLddDetailsDTO.getDomainDoc(), "something".getBytes())) {
//						ByteArrayInputStream targetStream = new ByteArrayInputStream(
//								startupLddDetailsDTO.getDomainDoc());
//
//						try {
//							if (!awsUtil.checkFileSize(targetStream))
//								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//						} catch (Exception e) {
//							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//						}
//
//						if (startupLddDetailsDTO.getDomainDocName() != null) {
//							if (startupLddDetailsDTO.getDomainDocName().isEmpty()
//									|| !startupLddDetailsDTO.getDomainDocName().contains(".")) {
//								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//							}
//						} else {
//							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//						}
//
//						String fullFileName = startupLddDetailsDTO.getDomainDocName();
//						String[] fileArray = fullFileName.split("[.]");
//						String fileName = fileArray[0];
//						String fileFormat = fileArray[1];
//
//						try {
//							domainDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
//									"profile");
//						} catch (Exception e) {
//							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//						}
//
//						if (domainDoc.isEmpty()) {
//							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//						} else {
//							if (startupLddDetailsModel != null) {
//								if (startupLddDetailsModel.getDomaindoc() != null
//										&& !startupLddDetailsModel.getDomaindoc().isEmpty()) {
//									try {
//										awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getDomaindoc(),
//												startupLddDetailsDTO.getDomainDocName(), "profile");
//									} catch (Exception e) {
//										logger.warn("File Not Found to remove from AWS :: "
//												+ startupLddDetailsModel.getDomaindoc());
//									}
//								}
//							}
//						}
//					} else {
//						if (startupLddDetailsModel != null) {
//							domainDoc = startupLddDetailsModel.getDomaindoc();
//						}
//					}
//				} else {
//					if (startupLddDetailsModel != null) {
//						domainDoc = startupLddDetailsModel.getDomaindoc();
//					}
//				}
//			} else {
//				if (startupLddDetailsModel != null) {
//
//					startupLddDetailsDTO.setDomainName(null);
//					startupLddDetailsDTO.setDomainStatus(null);
//					startupLddDetailsDTO.setDomainOwnedBy(null);
//
//					if (startupLddDetailsModel.getDomaindoc() != null
//							&& !startupLddDetailsModel.getDomaindoc().isEmpty()) {
//						try {
//							domainDoc = null;
//							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getDomaindoc(),
//									startupLddDetailsDTO.getDomainDocName(), "profile");
//						} catch (Exception e) {
//							logger.warn(
//									"File Not Found to remove from AWS :: " + startupLddDetailsModel.getDomaindoc());
//						}
//					}
//				}
//			}
//		}

		String companyAuditReportDoc = null;
		if (startupLddDetailsDTO.getCompanyAuditReportDoc() != null
				&& startupLddDetailsDTO.getCompanyAuditReportDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getCompanyAuditReportDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getCompanyAuditReportDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupLddDetailsDTO.getCompanyAuditReportDocName() != null) {
					if (startupLddDetailsDTO.getCompanyAuditReportDocName().isEmpty()
							|| !startupLddDetailsDTO.getCompanyAuditReportDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupLddDetailsDTO.getCompanyAuditReportDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					companyAuditReportDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (companyAuditReportDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null) {
						if (startupLddDetailsModel.getCompanyauditreportdoc() != null
								&& !startupLddDetailsModel.getCompanyauditreportdoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getCompanyauditreportdoc(),
										startupLddDetailsDTO.getCompanyAuditReportDocName(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupLddDetailsModel.getCompanyauditreportdoc());
							}
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					companyAuditReportDoc = startupLddDetailsModel.getCompanyauditreportdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				companyAuditReportDoc = startupLddDetailsModel.getCompanyauditreportdoc();
			}
		}

		Boolean companyAuditReport = null;
		if (startupLddDetailsDTO.getCompanyAuditReport() != null) {
			companyAuditReport = startupLddDetailsDTO.getCompanyAuditReport();

			if (startupLddDetailsDTO.getCompanyAuditReport() == false) {
				if (startupLddDetailsModel != null && startupLddDetailsModel.getCompanyauditreportdoc() != null
						&& !startupLddDetailsModel.getCompanyauditreportdoc().isEmpty()) {
					try {
						awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getCompanyauditreportdoc(),
								startupLddDetailsModel.getCompanyauditreportdoc(), "profile");
						companyAuditReportDoc = null;
					} catch (Exception e) {
						logger.warn("File Not Found to remove from AWS :: "
								+ startupLddDetailsModel.getCompanyauditreportdoc());
					}
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				companyAuditReport = startupLddDetailsModel.getCompanyauditreport();
			}
		}

		String employeeAgreementForEmploy = "";
		if (startupLddDetailsDTO.getEmploymentAgreeForEmployDoc() != null
				&& startupLddDetailsDTO.getEmploymentAgreeForEmployDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getEmploymentAgreeForEmployDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getEmploymentAgreeForEmployDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupLddDetailsDTO.getEmploymentAgreeForEmployDocName() != null) {
					if (startupLddDetailsDTO.getEmploymentAgreeForEmployDocName().isEmpty()
							|| !startupLddDetailsDTO.getEmploymentAgreeForEmployDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupLddDetailsDTO.getEmploymentAgreeForEmployDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					employeeAgreementForEmploy = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (employeeAgreementForEmploy.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null) {
						if (startupLddDetailsModel.getEmploymentagreeforemploydoc() != null
								&& !startupLddDetailsModel.getEmploymentagreeforemploydoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(
										startupLddDetailsModel.getEmploymentagreeforemploydoc(),
										startupLddDetailsDTO.getEmploymentAgreeForEmployDocName(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupLddDetailsModel.getEmploymentagreeforemploydoc());
							}
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					employeeAgreementForEmploy = startupLddDetailsModel.getEmploymentagreeforemploydoc();
				}

			}
		} else {
			if (startupLddDetailsModel != null) {
				employeeAgreementForEmploy = startupLddDetailsModel.getEmploymentagreeforemploydoc();
			}
		}

		String nonResidentShareholderDocName = "";
		if (startupLddDetailsDTO.getNonResidentShareholderDoc() != null
				&& startupLddDetailsDTO.getNonResidentShareholderDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getNonResidentShareholderDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getNonResidentShareholderDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupLddDetailsDTO.getNonResidentShareholderDocName() != null) {
					if (startupLddDetailsDTO.getNonResidentShareholderDocName().isEmpty()
							|| !startupLddDetailsDTO.getNonResidentShareholderDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupLddDetailsDTO.getNonResidentShareholderDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					nonResidentShareholderDocName = awsUtil.saveFile(targetStream, fileName, fileFormat,
							userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (nonResidentShareholderDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null) {
						if (startupLddDetailsModel.getNonresidentshareholderdoc() != null
								&& !startupLddDetailsModel.getNonresidentshareholderdoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getNonresidentshareholderdoc(),
										startupLddDetailsDTO.getNonResidentShareholderDocName(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupLddDetailsModel.getNonresidentshareholderdoc());
							}
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					nonResidentShareholderDocName = startupLddDetailsModel.getNonresidentshareholderdoc();
				}

			}
		} else {
			if (startupLddDetailsModel != null) {
				nonResidentShareholderDocName = startupLddDetailsModel.getNonresidentshareholderdoc();
			}
		}

		String technologyUsageFeesDocName = "";
		if (startupLddDetailsDTO.getTechnologyUsageFeesDoc() != null
				&& startupLddDetailsDTO.getTechnologyUsageFeesDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getTechnologyUsageFeesDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getTechnologyUsageFeesDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsDTO.getTechnologyUsageFeesDocName() != null) {
					if (startupLddDetailsDTO.getTechnologyUsageFeesDocName().isEmpty()
							|| !startupLddDetailsDTO.getTechnologyUsageFeesDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsDTO.getTechnologyUsageFeesDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					technologyUsageFeesDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (technologyUsageFeesDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getTechnologyusagefeesdoc() != null
							&& !startupLddDetailsModel.getTechnologyusagefeesdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getTechnologyusagefeesdoc(),
									startupLddDetailsDTO.getTechnologyUsageFeesDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getTechnologyusagefeesdoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					technologyUsageFeesDocName = startupLddDetailsModel.getTechnologyusagefeesdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				technologyUsageFeesDocName = startupLddDetailsModel.getTechnologyusagefeesdoc();
			}
		}

		String employeeStockOptionPlanDocName = "";
		if (startupLddDetailsDTO.getEmployeeStockOptionPlanDoc() != null
				&& startupLddDetailsDTO.getEmployeeStockOptionPlanDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getEmployeeStockOptionPlanDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getEmployeeStockOptionPlanDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsDTO.getEmployeeStockOptionPlanDocName() != null) {
					if (startupLddDetailsDTO.getEmployeeStockOptionPlanDocName().isEmpty()
							|| !startupLddDetailsDTO.getEmployeeStockOptionPlanDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsDTO.getEmployeeStockOptionPlanDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					employeeStockOptionPlanDocName = awsUtil.saveFile(targetStream, fileName, fileFormat,
							userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (employeeStockOptionPlanDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getEmployeestockoptionplandoc() != null
							&& !startupLddDetailsModel.getEmployeestockoptionplandoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getEmployeestockoptionplandoc(),
									startupLddDetailsDTO.getEmployeeStockOptionPlanDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getEmployeestockoptionplandoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					employeeStockOptionPlanDocName = startupLddDetailsModel.getEmployeestockoptionplandoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				employeeStockOptionPlanDocName = startupLddDetailsModel.getEmployeestockoptionplandoc();
			}
		}

		String shareholderAgreementsDocName = "";
		if (startupLddDetailsDTO.getShareholderAgreementsDoc() != null
				&& startupLddDetailsDTO.getShareholderAgreementsDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getShareholderAgreementsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getShareholderAgreementsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsDTO.getShareholderAgreementsDocName() != null) {
					if (startupLddDetailsDTO.getShareholderAgreementsDocName().isEmpty()
							|| !startupLddDetailsDTO.getShareholderAgreementsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsDTO.getShareholderAgreementsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					shareholderAgreementsDocName = awsUtil.saveFile(targetStream, fileName, fileFormat,
							userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (shareholderAgreementsDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getShareholderagreementsdoc() != null
							&& !startupLddDetailsModel.getShareholderagreementsdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getShareholderagreementsdoc(),
									startupLddDetailsDTO.getShareholderAgreementsDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getShareholderagreementsdoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					shareholderAgreementsDocName = startupLddDetailsModel.getShareholderagreementsdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				shareholderAgreementsDocName = startupLddDetailsModel.getShareholderagreementsdoc();
			}
		}

//		String insurancePolicyDocName = "";
//		if (startupLddDetailsDTO.getInsurancePolicyDoc() != null
//				&& startupLddDetailsDTO.getInsurancePolicyDoc().length > 0) {
//
//			if (!Arrays.equals(startupLddDetailsDTO.getInsurancePolicyDoc(), "something".getBytes())) {
//				ByteArrayInputStream targetStream = new ByteArrayInputStream(
//						startupLddDetailsDTO.getInsurancePolicyDoc());
//
//				try {
//					if (!awsUtil.checkFileSize(targetStream))
//						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				}
//				if (startupLddDetailsDTO.getInsurancePolicyDocName() != null) {
//					if (startupLddDetailsDTO.getInsurancePolicyDocName().isEmpty()
//							|| !startupLddDetailsDTO.getInsurancePolicyDocName().contains(".")) {
//						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//					}
//				} else {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//				}
//				String fullFileName = startupLddDetailsDTO.getInsurancePolicyDocName();
//				String[] fileArray = fullFileName.split("[.]");
//				String fileName = fileArray[0];
//				String fileFormat = fileArray[1];
//				try {
//					insurancePolicyDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
//							"profile");
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				}
//
//				if (insurancePolicyDocName.isEmpty()) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				} else {
//					if (startupLddDetailsModel != null && startupLddDetailsModel.getInsurancepolicydoc() != null
//							&& !startupLddDetailsModel.getInsurancepolicydoc().isEmpty()) {
//						try {
//							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getInsurancepolicydoc(),
//									startupLddDetailsDTO.getInsurancePolicyDocName(), "profile");
//						} catch (Exception e) {
//							logger.warn("File Not Found to remove from AWS :: "
//									+ startupLddDetailsModel.getInsurancepolicydoc());
//						}
//					}
//				}
//			} else {
//				if (startupLddDetailsModel != null) {
//					insurancePolicyDocName = startupLddDetailsModel.getInsurancepolicydoc();
//				}
//			}
//		} else {
//			if (startupLddDetailsModel != null) {
//				insurancePolicyDocName = startupLddDetailsModel.getInsurancepolicydoc();
//			}
//		}

		String financialStatementDocName = "";
		if (startupLddDetailsDTO.getFinancialStatementDoc() != null
				&& startupLddDetailsDTO.getFinancialStatementDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsDTO.getFinancialStatementDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsDTO.getFinancialStatementDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupLddDetailsDTO.getFinancialStatementDocName() != null) {
					if (startupLddDetailsDTO.getFinancialStatementDocName().isEmpty()
							|| !startupLddDetailsDTO.getFinancialStatementDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupLddDetailsDTO.getFinancialStatementDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					financialStatementDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (financialStatementDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getFinancialstatementdoc() != null
							&& !startupLddDetailsModel.getFinancialstatementdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getFinancialstatementdoc(),
									startupLddDetailsDTO.getFinancialStatementDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getFinancialstatementdoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					financialStatementDocName = startupLddDetailsModel.getFinancialstatementdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				financialStatementDocName = startupLddDetailsModel.getFinancialstatementdoc();
			}
		}

		List<LeaseRentalAgreementsDTO> leaseRentalAgreementList = startupLddDetailsDTO.getLeaseRentalAgreements();
		if (leaseRentalAgreementList != null && leaseRentalAgreementList.size() > 0) {
			List<LeaseRentalAgreementsModel> leaseRentalAgreementsModelList = new ArrayList<>();
			for (LeaseRentalAgreementsDTO leaseRentalAgreementsDTO : leaseRentalAgreementList) {

				LeaseRentalAgreementsModel leaseRentalAgreement = leaseRentalAgreementsRepository
						.findByIdAndActive(leaseRentalAgreementsDTO.getId(), true);

				String leaseRentalDocName = "";
				if (leaseRentalAgreementsDTO.getFile() != null && leaseRentalAgreementsDTO.getFile().length > 0) {

					if (!Arrays.equals(leaseRentalAgreementsDTO.getFile(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								leaseRentalAgreementsDTO.getFile());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (leaseRentalAgreementsDTO.getFileName() != null) {
							if (leaseRentalAgreementsDTO.getFileName().isEmpty()
									|| !leaseRentalAgreementsDTO.getFileName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}

						String fullFileName = leaseRentalAgreementsDTO.getFileName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];

						try {
							leaseRentalDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (leaseRentalDocName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (leaseRentalAgreement != null) {
								if (leaseRentalAgreement.getDocument() != null
										&& !leaseRentalAgreement.getDocument().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(leaseRentalAgreement.getDocument(),
												leaseRentalAgreementsDTO.getFileName(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ leaseRentalAgreement.getDocument());
									}
								}
							}
						}
					} else {
						if (leaseRentalAgreement != null) {
							leaseRentalDocName = leaseRentalAgreement.getDocument();
						}
					}
				} else {
					if (leaseRentalAgreement != null) {
						leaseRentalDocName = leaseRentalAgreement.getDocument();
					}
				}

				leaseRentalAgreement = LeaseRentalAgreementsModel.builder()
						.id(leaseRentalAgreement != null ? leaseRentalAgreement.getId() : 0)
						.address(leaseRentalAgreementsDTO.getAddress())
						.startupapplicationid(startupApplicationModel.getId()).document(leaseRentalDocName).active(true)
						.createdby(leaseRentalAgreement != null ? leaseRentalAgreement.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(leaseRentalAgreement != null ? leaseRentalAgreement.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(leaseRentalAgreement != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(leaseRentalAgreement != null ? ZonedDateTime.now() : null).build();

				leaseRentalAgreementsModelList.add(leaseRentalAgreement);
			}
			leaseRentalAgreementsRepository.saveAll(leaseRentalAgreementsModelList);
		}

		List<BusinessSpecificLicenseDTO> businessSpecificLicenseDTOList = startupLddDetailsDTO
				.getBusinessSpecificLicenses();

		if (businessSpecificLicenseDTOList != null && businessSpecificLicenseDTOList.size() > 0) {
			List<BusinessSpecificLicenseModel> businessSpecificLicenseModelList = new ArrayList<>();

			for (BusinessSpecificLicenseDTO businessSpecificLicenseDTO : businessSpecificLicenseDTOList) {

				BusinessSpecificLicenseModel businessSpecificLicenseModel = businessSpecificLicenseRepository
						.findByIdAndActive(businessSpecificLicenseDTO.getId(), true);

				businessSpecificLicenseModel = BusinessSpecificLicenseModel.builder()
						.id(businessSpecificLicenseModel != null ? businessSpecificLicenseModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.name(businessSpecificLicenseDTO.getName()).obtained(businessSpecificLicenseDTO.getObtained())
						.validityperiod(businessSpecificLicenseDTO.getValidityPeriod())
						.statusofcompliance(businessSpecificLicenseDTO.getStatusOfCompliance()).active(true)
						.createdby(businessSpecificLicenseModel != null ? businessSpecificLicenseModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(businessSpecificLicenseModel != null
								? businessSpecificLicenseModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(businessSpecificLicenseModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(businessSpecificLicenseModel != null ? ZonedDateTime.now() : null).build();

				businessSpecificLicenseModelList.add(businessSpecificLicenseModel);
			}
			businessSpecificLicenseRepository.saveAll(businessSpecificLicenseModelList);
		}

		List<CompanyInsurancePolicyDTO> companyInsurancePolicyDTOList = startupLddDetailsDTO
				.getCompanyInsurancePolicies();
		if (companyInsurancePolicyDTOList != null && companyInsurancePolicyDTOList.size() > 0) {
			List<CompanyInsurancePolicyModel> companyInsurancePolicyModelList = new ArrayList<>();
			for (CompanyInsurancePolicyDTO companyInsurancePolicyDTO : companyInsurancePolicyDTOList) {

				CompanyInsurancePolicyModel companyInsurancePolicyModel = companyInsurancePolicyRepository
						.findByIdAndActive(companyInsurancePolicyDTO.getId(), true);

				String insuranceDocName = "";
				if (companyInsurancePolicyDTO.getInsuranceDoc() != null
						&& companyInsurancePolicyDTO.getInsuranceDoc().length > 0) {

					if (!Arrays.equals(companyInsurancePolicyDTO.getInsuranceDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								companyInsurancePolicyDTO.getInsuranceDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (companyInsurancePolicyDTO.getInsuranceDocName() != null) {
							if (companyInsurancePolicyDTO.getInsuranceDocName().isEmpty()
									|| !companyInsurancePolicyDTO.getInsuranceDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}

						String fullFileName = companyInsurancePolicyDTO.getInsuranceDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];

						try {
							insuranceDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (insuranceDocName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (companyInsurancePolicyModel != null) {
								if (companyInsurancePolicyModel.getInsurancedoc() != null
										&& !companyInsurancePolicyModel.getInsurancedoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(companyInsurancePolicyModel.getInsurancedoc(),
												companyInsurancePolicyDTO.getInsuranceDocName(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ companyInsurancePolicyModel.getInsurancedoc());
									}
								}
							}
						}
					} else {
						if (companyInsurancePolicyModel != null) {
							insuranceDocName = companyInsurancePolicyModel.getInsurancedoc();
						}
					}
				} else {
					if (companyInsurancePolicyModel != null) {
						insuranceDocName = companyInsurancePolicyModel.getInsurancedoc();
					}
				}

				companyInsurancePolicyModel = CompanyInsurancePolicyModel.builder()
						.id(companyInsurancePolicyModel != null ? companyInsurancePolicyModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId()).name(companyInsurancePolicyDTO.getName())
						.covered(companyInsurancePolicyDTO.getCovered()).type(companyInsurancePolicyDTO.getType())
						.validity(companyInsurancePolicyDTO.getValidity()).insurancedoc(insuranceDocName).active(true)
						.createdby(companyInsurancePolicyModel != null ? companyInsurancePolicyModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(
								companyInsurancePolicyModel != null ? companyInsurancePolicyModel.getCreatedtimestamp()
										: ZonedDateTime.now())
						.modifiedby(companyInsurancePolicyModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(companyInsurancePolicyModel != null ? ZonedDateTime.now() : null).build();

				companyInsurancePolicyModelList.add(companyInsurancePolicyModel);
			}
			companyInsurancePolicyRepository.saveAll(companyInsurancePolicyModelList);
		}
		StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
				.findByStartupidAndActive(startupApplicationModel.getId(), true);

		String aoadocName = "";
		String employeeagreementdoc = "";
		if (startupDocumentsModel == null || !StringUtils.hasText(startupDocumentsModel.getAoadoc())) {
			if (startupLddDetailsDTO.getAoaDoc() != null && startupLddDetailsDTO.getAoaDoc().length > 0) {

				if (!Arrays.equals(startupLddDetailsDTO.getAoaDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(startupLddDetailsDTO.getAoaDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (startupLddDetailsDTO.getAoaDocName() != null) {
						if (startupLddDetailsDTO.getAoaDocName().isEmpty()
								|| !startupLddDetailsDTO.getAoaDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = startupLddDetailsDTO.getAoaDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];
					try {
						aoadocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (aoadocName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (startupLddDetailsModel != null && startupLddDetailsModel.getAoadoc() != null
								&& !startupLddDetailsModel.getAoadoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getAoadoc(),
										startupLddDetailsDTO.getAoaDocName(), "profile");
							} catch (Exception e) {
								logger.warn(
										"File Not Found to remove from AWS :: " + startupLddDetailsModel.getAoadoc());
							}
						}
					}
				} else {
					if (startupLddDetailsModel != null) {
						aoadocName = startupLddDetailsModel.getAoadoc();
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					aoadocName = startupLddDetailsModel.getAoadoc();
				}
			}
		}

		if (startupDocumentsModel == null || !StringUtils.hasText(startupDocumentsModel.getEmploymentagreedoc())) {
			if (startupLddDetailsDTO.getEmploymentAgreeDoc() != null
					&& startupLddDetailsDTO.getEmploymentAgreeDoc().length > 0) {

				if (!Arrays.equals(startupLddDetailsDTO.getEmploymentAgreeDoc(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							startupLddDetailsDTO.getEmploymentAgreeDoc());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (startupLddDetailsDTO.getEmploymentAgreeDoc() != null) {
						if (startupLddDetailsDTO.getEmploymentAgreeDocName().isEmpty()
								|| !startupLddDetailsDTO.getEmploymentAgreeDocName().contains(".")) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
					} else {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}

					String fullFileName = startupLddDetailsDTO.getEmploymentAgreeDocName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];
					try {
						employeeagreementdoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
								"profile");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (employeeagreementdoc.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (startupLddDetailsModel != null && startupLddDetailsModel.getEmployeeagreementdoc() != null
								&& !startupLddDetailsModel.getEmployeeagreementdoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getEmployeeagreementdoc(),
										startupLddDetailsDTO.getEmploymentAgreeDocName(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupLddDetailsModel.getEmployeeagreementdoc());
							}
						}
					}
				} else {
					if (startupLddDetailsModel != null) {
						employeeagreementdoc = startupLddDetailsModel.getEmployeeagreementdoc();
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					employeeagreementdoc = startupLddDetailsModel.getEmployeeagreementdoc();
				}
			}

		}
		if (startupLddDetailsModel == null) {
			startupLddDetailsModel = StartupLddDetailsModel.builder().id(0)
					.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
					.femacompliances(startupLddDetailsDTO.getFemaCompliance())
					.nonresidentshareholder(startupLddDetailsDTO.getNonResidentShareholder())
					.nonresidentshareholderdoc(nonResidentShareholderDocName)
					.technologyusagefees(startupLddDetailsDTO.getTechnologyUsageFees())
					.technologyusagefeesdoc(technologyUsageFeesDocName)
					.employeestockoptionplandoc(employeeStockOptionPlanDocName)
					.financialstatementdoc(financialStatementDocName)
					.companysizetype(startupLddDetailsDTO.getCompanySizeType())
					.employmentrestrictions(startupLddDetailsDTO.getEmploymentRestrictions())
					.employeestockoptionplandoc(employeeStockOptionPlanDocName)
					.companyauditreportdoc(companyAuditReportDoc).shareholderagreementsdoc(shareholderAgreementsDocName)
//					.insurancepolicydoc(insurancePolicyDocName)
					.employmentagreeforemploydoc(employeeAgreementForEmploy)
//					.domain(domain).domaindoc(domainDoc)
//					.domainname(startupLddDetailsDTO.getDomainName())
//					.domainstatus(startupLddDetailsDTO.getDomainStatus())
//					.domainownedby(startupLddDetailsDTO.getDomainOwnedBy())
					.companyauditreport(companyAuditReport)
					.companylicensesnecessary(startupLddDetailsDTO.getCompanyLicensesNecessary())
					.licensedsoftware(startupLddDetailsDTO.getLicensedSoftware()).createdtimestamp(ZonedDateTime.now())
					.active(true).employeeagreementdoc(employeeagreementdoc).aoadoc(aoadocName).build();
		} else {
			startupLddDetailsModel.setNonresidentshareholderdoc(nonResidentShareholderDocName);
			startupLddDetailsModel.setTechnologyusagefeesdoc(technologyUsageFeesDocName);
			startupLddDetailsModel.setEmployeestockoptionplandoc(employeeStockOptionPlanDocName);
			startupLddDetailsModel.setShareholderagreementsdoc(shareholderAgreementsDocName);
//			startupLddDetailsModel.setInsurancepolicydoc(insurancePolicyDocName);
			startupLddDetailsModel.setFinancialstatementdoc(financialStatementDocName);
			startupLddDetailsModel.setCompanyauditreport(companyAuditReport);
			startupLddDetailsModel.setEmploymentagreeforemploydoc(employeeAgreementForEmploy);
			startupLddDetailsModel.setAoadoc(aoadocName);
			startupLddDetailsModel.setEmployeeagreementdoc(employeeagreementdoc);

//			startupLddDetailsModel.setDomain(domain);
//			startupLddDetailsModel.setDomaindoc(domainDoc);
//			startupLddDetailsModel
//					.setDomainname(startupLddDetailsDTO.getDomainName() != null ? startupLddDetailsDTO.getDomainName()
//							: startupLddDetailsModel.getDomainname());
//
//			startupLddDetailsModel.setDomainstatus(
//					startupLddDetailsDTO.getDomainStatus() != null ? startupLddDetailsDTO.getDomainStatus()
//							: startupLddDetailsModel.getDomainstatus());
//
//			startupLddDetailsModel.setDomainownedby(
//					startupLddDetailsDTO.getDomainOwnedBy() != null ? startupLddDetailsDTO.getDomainOwnedBy()
//							: startupLddDetailsModel.getDomainownedby());

			startupLddDetailsModel.setModifiedby(userModel.getName());
			startupLddDetailsModel.setModifiedtimestamp(ZonedDateTime.now());

			Boolean licensedSoftware = null;
			if (startupLddDetailsDTO.getLicensedSoftware() != null) {
				licensedSoftware = startupLddDetailsDTO.getLicensedSoftware();
			} else {
				if (startupLddDetailsModel.getLicensedsoftware() != null) {
					licensedSoftware = startupLddDetailsModel.getLicensedsoftware();
				}
			}
			startupLddDetailsModel.setLicensedsoftware(licensedSoftware);

			startupLddDetailsModel.setTechnologyusagefees(startupLddDetailsDTO.getTechnologyUsageFees() != null
					? startupLddDetailsDTO.getTechnologyUsageFees()
					: startupLddDetailsModel.getTechnologyusagefees());

			startupLddDetailsModel.setFemacompliances(
					startupLddDetailsDTO.getFemaCompliance() != null ? startupLddDetailsDTO.getFemaCompliance()
							: startupLddDetailsModel.getFemacompliances());

			startupLddDetailsModel.setNonresidentshareholder(startupLddDetailsDTO.getNonResidentShareholder() != null
					? startupLddDetailsDTO.getNonResidentShareholder()
					: startupLddDetailsModel.getNonresidentshareholder());

			startupLddDetailsModel.setCompanysizetype(
					startupLddDetailsDTO.getCompanySizeType() != null ? startupLddDetailsDTO.getCompanySizeType()
							: startupLddDetailsModel.getCompanysizetype());

			startupLddDetailsModel.setEmploymentrestrictions(startupLddDetailsDTO.getEmploymentRestrictions() != null
					? startupLddDetailsDTO.getEmploymentRestrictions()
					: startupLddDetailsModel.getEmploymentrestrictions());

			startupLddDetailsModel.setEmployeestockoptionplandoc(employeeStockOptionPlanDocName);
			startupLddDetailsModel.setCompanyauditreportdoc(companyAuditReportDoc);

			startupLddDetailsModel
					.setCompanylicensesnecessary(startupLddDetailsDTO.getCompanyLicensesNecessary() != null
							? startupLddDetailsDTO.getCompanyLicensesNecessary()
							: startupLddDetailsModel.getCompanylicensesnecessary());
		}

		startupLddDetailsModel = startupLddDetailsRepository.save(startupLddDetailsModel);
		activityUtil.startupLddDetailsActivitySave(startupLddDetailsModel);

		if (startupLddDetailsDTO.getMaterialAgreements() != null
				&& startupLddDetailsDTO.getMaterialAgreements().size() > 0) {

			List<MaterialAgreementsModel> materialAgreementsModelList = new ArrayList<>();

			for (MaterialAgreementsDTO materialAgreementsDTO : startupLddDetailsDTO.getMaterialAgreements()) {

				MaterialAgreementsModel materialAgreementsModel = MaterialAgreementsModel.builder()
						.id(materialAgreementsDTO.getId()).startupapplicationid(startupApplicationModel.getId())
						.createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).active(true)
						.partyname(materialAgreementsDTO.getPartyName())
						.contracttype(materialAgreementsDTO.getContractType())
						.valueperannum(materialAgreementsDTO.getValuePerAnnum())
						.validityperiod(materialAgreementsDTO.getValidityPeriod()).build();

				materialAgreementsModelList.add(materialAgreementsModel);
			}
			materialAgreementsModelList = materialAgreementsRepository.saveAll(materialAgreementsModelList);
			activityUtil.materialAgreementsActivitySave(materialAgreementsModelList);
		}

		if (startupLddDetailsDTO.getComplaintsAndLitigation() != null
				&& startupLddDetailsDTO.getComplaintsAndLitigation().size() > 0) {

			List<ComplaintsAndLitigationModel> complaintsAndLitigationModelList = new ArrayList<>();

			for (ComplaintsAndLitigationDTO complaintsAndLitigationDTO : startupLddDetailsDTO
					.getComplaintsAndLitigation()) {

				ComplaintsAndLitigationModel complaintsAndLitigationModel = ComplaintsAndLitigationModel.builder()
						.id(complaintsAndLitigationDTO.getId()).active(true)
						.party(complaintsAndLitigationDTO.getParty())
						.litigationnature(complaintsAndLitigationDTO.getLitigationNature())
						.indicativeamount(complaintsAndLitigationDTO.getIndicativeAmount())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();

				complaintsAndLitigationModelList.add(complaintsAndLitigationModel);
			}
			complaintsAndLitigationModelList = complaintsAndLitigationRepository
					.saveAll(complaintsAndLitigationModelList);
			activityUtil.complaintsAndLitigationActivitySave(complaintsAndLitigationModelList);
		}

		if (startupLddDetailsDTO.getImmovableProperty() != null
				&& startupLddDetailsDTO.getImmovableProperty().size() > 0) {

			List<ImmovablePropertyModel> immovablePropertiesModelList = new ArrayList<>();

			for (ImmovablePropertiesDTO immovablePropertiesModelDTO : startupLddDetailsDTO.getImmovableProperty()) {

				ImmovablePropertyModel immovablePropertiesModel = ImmovablePropertyModel.builder()
						.id(immovablePropertiesModelDTO.getId()).active(true)
						.address(immovablePropertiesModelDTO.getAddress()).lease(immovablePropertiesModelDTO.getLease())
						.lessor(immovablePropertiesModelDTO.getLessor())
						.leaseterm(immovablePropertiesModelDTO.getLeaseTerm())
						.stampingandregistration(immovablePropertiesModelDTO.getStampingAndRegistration())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				immovablePropertiesModelList.add(immovablePropertiesModel);
			}
			immovablePropertiesModelList = immovablePropertyRepository.saveAll(immovablePropertiesModelList);
			activityUtil.immovablePropertyActivitySave(immovablePropertiesModelList);
		}

		if (startupLddDetailsDTO.getIntellectualProperty() != null
				&& startupLddDetailsDTO.getIntellectualProperty().size() > 0) {

			List<IntellectualPropertyModel> intellectualPropertyModelList = new ArrayList<>();

			for (IntellectualPropertyDTO intellectualPropertyDTO : startupLddDetailsDTO.getIntellectualProperty()) {

				IntellectualPropertyModel intellectualPropertyModel = intellectualPropertyRepository
						.findByIdAndActive(intellectualPropertyDTO.getId(), true);

				String fileDocName = "";
				if (intellectualPropertyDTO.getFileDoc() != null && intellectualPropertyDTO.getFileDoc().length > 0) {

					if (!Arrays.equals(intellectualPropertyDTO.getFileDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								intellectualPropertyDTO.getFileDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (intellectualPropertyDTO.getFileDocName() != null) {
							if (intellectualPropertyDTO.getFileDocName().isEmpty()
									|| !intellectualPropertyDTO.getFileDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}

						String fullFileName = intellectualPropertyDTO.getFileDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];

						try {
							fileDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (fileDocName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (intellectualPropertyModel != null) {
								if (intellectualPropertyModel.getFiledoc() != null
										&& !intellectualPropertyModel.getFiledoc().isEmpty()) {
									try {
										awsUtil.copyAndTrashBucketObject(intellectualPropertyModel.getFiledoc(),
												intellectualPropertyDTO.getFileDocName(), "documents");
									} catch (Exception e) {
										logger.warn("File Not Found to remove from AWS :: "
												+ intellectualPropertyModel.getFiledoc());
									}
								}
							}
						}
					} else {
						if (intellectualPropertyModel != null) {
							fileDocName = intellectualPropertyModel.getFiledoc();
						}
					}
				} else {
					if (intellectualPropertyModel != null) {
						fileDocName = intellectualPropertyModel.getFiledoc();
					}
				}

				intellectualPropertyModel = IntellectualPropertyModel.builder().id(intellectualPropertyDTO.getId())
						.active(true).property(intellectualPropertyDTO.getProperty())
						.status(intellectualPropertyDTO.getStatus()).details(intellectualPropertyDTO.getDetails())
						.ownedby(intellectualPropertyDTO.getOwnedBy()).filedoc(fileDocName)
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();

				intellectualPropertyModelList.add(intellectualPropertyModel);
			}
			intellectualPropertyModelList = intellectualPropertyRepository.saveAll(intellectualPropertyModelList);
			activityUtil.intellectualPropertyActivitySave(intellectualPropertyModelList);
		}

		if (startupLddDetailsDTO.getStartupLabourLaw() != null
				&& startupLddDetailsDTO.getStartupLabourLaw().size() > 0) {

			List<StartupLabourLawModel> startupLabourLawModelList = new ArrayList<>();

			for (StartupLabourLawDTO startupLabourLawDTO : startupLddDetailsDTO.getStartupLabourLaw()) {

				StartupLabourLawModel startupLabourLawModel = StartupLabourLawModel.builder()
						.id(startupLabourLawDTO.getId()).active(true).act(startupLabourLawDTO.getAct())
						.obtained(startupLabourLawDTO.getObtained()).validity(startupLabourLawDTO.getValidity())
						.status(startupLabourLawDTO.getStatus()).startupapplicationid(startupApplicationModel.getId())
						.createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).build();
				startupLabourLawModelList.add(startupLabourLawModel);
			}
			startupLabourLawModelList = startupLabourLawRepository.saveAll(startupLabourLawModelList);
			activityUtil.startupLabourLawActivitySave(startupLabourLawModelList);
		}

		if (startupLddDetailsDTO.getStartupPolicy() != null && startupLddDetailsDTO.getStartupPolicy().size() > 0) {

			List<StartupPolicyModel> startupPolicyModelList = new ArrayList<>();

			for (StartupPolicyDTO startupPolicyDTO : startupLddDetailsDTO.getStartupPolicy()) {

				StartupPolicyModel startupPolicyModel = StartupPolicyModel.builder().id(startupPolicyDTO.getId())
						.active(true).name(startupPolicyDTO.getName()).status(startupPolicyDTO.getStatus())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				startupPolicyModelList.add(startupPolicyModel);
			}
			startupPolicyModelList = startupPolicyRepository.saveAll(startupPolicyModelList);
			activityUtil.startupPolicyActivitySave(startupPolicyModelList);
		}

		if (startupLddDetailsDTO.getBranches() != null && startupLddDetailsDTO.getBranches().size() > 0) {

			List<StartupBranchesModel> branchesList = new ArrayList<>();

			for (StartupBranchesDTO startupBranchesDTO : startupLddDetailsDTO.getBranches()) {

				StartupBranchesModel branches = StartupBranchesModel.builder().active(true)
						.id(startupBranchesDTO.getId()).address(startupBranchesDTO.getAddress())
						.district(startupBranchesDTO.getDistrict()).pincode(startupBranchesDTO.getPincode())
						.state(startupBranchesDTO.getState()).startupapplicationid(startupApplicationModel.getId())
						.createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).build();
				branchesList.add(branches);
			}
			branchesList = startupBranchesRepository.saveAll(branchesList);
			activityUtil.startupBranchesActivitySave(branchesList);
		}

		if (startupLddDetailsDTO.getStartupOrganizationChart() != null
				&& startupLddDetailsDTO.getStartupOrganizationChart().size() > 0) {

			List<StartupOrganizationChartModel> startupOrganizationChartList = new ArrayList<>();
			for (StartupOrganizationChartDTO startupOrganizationChart : startupLddDetailsDTO
					.getStartupOrganizationChart()) {

				StartupOrganizationChartModel startupOrganizationChartModel = startupOrganizationChartRepository
						.findByIdAndActive(startupOrganizationChart.getId() > 0 ? startupOrganizationChart.getId() : 0,
								true);

				startupOrganizationChartModel = StartupOrganizationChartModel.builder()
						.id(startupOrganizationChart.getId() > 0 ? startupOrganizationChart.getId() : 0).active(true)
						.type(startupOrganizationChart.getType())
						.totalemployees(startupOrganizationChart.getTotalEmployees())
						.coveredunderpf(startupOrganizationChart.isCoveredUnderPF())
						.startupapplicationid(startupApplicationModel.getId())
						.createdby(startupOrganizationChartModel != null ? startupOrganizationChartModel.getCreatedby()
								: userModel.getName())
						.createdtimestamp(startupOrganizationChartModel != null
								? startupOrganizationChartModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(startupOrganizationChartModel != null ? userModel.getName() : null)
						.modifiedtimestamp(startupOrganizationChartModel != null ? ZonedDateTime.now() : null).build();

				startupOrganizationChartList.add(startupOrganizationChartModel);
			}
			startupOrganizationChartList = startupOrganizationChartRepository.saveAll(startupOrganizationChartList);
			activityUtil.startupOrganizationChartActivitySave(startupOrganizationChartList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupLddDetailsOneDTO> lddSectionOneGet() {

		ResponseDTO response = new ResponseDTO();
		StartupLddDetailsOneDTO startupLddDetailsDTO = new StartupLddDetailsOneDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

		if (startupApplicationModel != null) {

			if (startupLddDetailsModel != null) {

				startupLddDetailsDTO = StartupLddDetailsOneDTO.builder().id(startupLddDetailsModel.getId())
						.licensedSoftware(startupLddDetailsModel.getLicensedsoftware())
						.companySizeType(startupLddDetailsModel.getCompanysizetype())
						.technologyUsageFees(startupLddDetailsModel.getTechnologyusagefees())
						.nonResidentShareholder(startupLddDetailsModel.getNonresidentshareholder())
						.femaCompliance(startupLddDetailsModel.getFemacompliances()).build();

//				if (startupLddDetailsModel.getDomain() != null) {
//
//					startupLddDetailsDTO.setDomain(startupLddDetailsModel.getDomain());
//					if (startupLddDetailsModel.getDomain() == true) {
//
//						startupLddDetailsDTO.setDomainName(startupLddDetailsModel.getDomainname());
//						startupLddDetailsDTO.setDomainStatus(startupLddDetailsModel.getDomainstatus());
//						startupLddDetailsDTO.setDomainOwnedBy(startupLddDetailsModel.getDomainownedby());
//
//						if (startupLddDetailsModel.getDomaindoc() != null
//								&& !startupLddDetailsModel.getDomaindoc().isEmpty()) {
//
//							String fileName = startupLddDetailsModel.getDomaindoc();
//
//							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//							if (!preSignedFileUrl.isEmpty()) {
//								startupLddDetailsDTO.setDomainDocName(preSignedFileUrl);
//								startupLddDetailsDTO.setDomainDocURL(preSignedFileUrl);
//								startupLddDetailsDTO.setDomainDoc("something".getBytes());
//							} else {
//								logger.warn("Get Image File URL Failed " + fileName);
//							}
//						}
//					}
//				}

				if (startupLddDetailsModel.getCompanylicensesnecessary() != null) {
					startupLddDetailsDTO
							.setCompanyLicensesNecessary(startupLddDetailsModel.getCompanylicensesnecessary());
				}

				if (startupLddDetailsModel.getEmploymentrestrictions() != null) {
					startupLddDetailsDTO.setEmploymentRestrictions(startupLddDetailsModel.getEmploymentrestrictions());
				}

				if (startupLddDetailsModel.getCompanyauditreport() != null) {
					if (startupLddDetailsModel.getCompanyauditreport() == true) {
						startupLddDetailsDTO.setCompanyAuditReport(startupLddDetailsModel.getCompanyauditreport());
						if (startupLddDetailsModel.getCompanyauditreportdoc() != null
								&& !startupLddDetailsModel.getCompanyauditreportdoc().isEmpty()) {

							String fileName = startupLddDetailsModel.getCompanyauditreportdoc();

							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
							if (!preSignedFileUrl.isEmpty()) {
								startupLddDetailsDTO.setCompanyAuditReportDocName(preSignedFileUrl);
								startupLddDetailsDTO.setCompanyAuditReportDocURL(preSignedFileUrl);
								startupLddDetailsDTO.setCompanyAuditReportDoc("something".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
					} else {
						startupLddDetailsDTO.setCompanyAuditReport(startupLddDetailsModel.getCompanyauditreport());
					}
				}

				if (startupLddDetailsModel.getEmploymentagreeforemploydoc() != null
						&& !startupLddDetailsModel.getEmploymentagreeforemploydoc().isEmpty()) {

					String fileName = startupLddDetailsModel.getEmploymentagreeforemploydoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setEmploymentAgreeForEmployDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setEmploymentAgreeForEmployDocName(preSignedFileUrl);
						startupLddDetailsDTO.setEmploymentAgreeForEmployDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupLddDetailsModel.getTechnologyusagefeesdoc() != null
						&& !startupLddDetailsModel.getTechnologyusagefeesdoc().isEmpty()) {

					String fileName = startupLddDetailsModel.getTechnologyusagefeesdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setTechnologyUsageFeesDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setTechnologyUsageFeesDocName(preSignedFileUrl);
						startupLddDetailsDTO.setTechnologyUsageFeesDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupLddDetailsModel.getFinancialstatementdoc() != null
						&& !startupLddDetailsModel.getFinancialstatementdoc().isEmpty()) {

					String fileName = startupLddDetailsModel.getFinancialstatementdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setFinancialStatementDocName(preSignedFileUrl);
						startupLddDetailsDTO.setFinancialStatementDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setFinancialStatementDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupLddDetailsModel.getEmployeestockoptionplandoc() != null
						&& !startupLddDetailsModel.getEmployeestockoptionplandoc().isEmpty()) {

					String fileName = startupLddDetailsModel.getEmployeestockoptionplandoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setEmployeeStockOptionPlanDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setEmployeeStockOptionPlanDoc("something".getBytes());
						startupLddDetailsDTO.setEmployeeStockOptionPlanDocName(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupLddDetailsModel.getShareholderagreementsdoc() != null
						&& !startupLddDetailsModel.getShareholderagreementsdoc().isEmpty()) {

					String fileName = startupLddDetailsModel.getShareholderagreementsdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setShareholderAgreementsDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setShareholderAgreementsDoc("something".getBytes());
						startupLddDetailsDTO.setShareholderAgreementsDocName(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

				if (startupLddDetailsModel.getNonresidentshareholderdoc() != null
						&& !startupLddDetailsModel.getNonresidentshareholderdoc().isEmpty()) {

					String fileName = startupLddDetailsModel.getNonresidentshareholderdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setNonResidentShareholderDocName(preSignedFileUrl);
						startupLddDetailsDTO.setNonResidentShareholderDoc("something".getBytes());
						startupLddDetailsDTO.setNonResidentShareholderDocURL(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}

//				if (startupLddDetailsModel.getInsurancepolicydoc() != null
//						&& !startupLddDetailsModel.getInsurancepolicydoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getInsurancepolicydoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsDTO.setInsurancePolicyDocURL(preSignedFileUrl);
//						startupLddDetailsDTO.setInsurancePolicyDoc("something".getBytes());
//						startupLddDetailsDTO.setInsurancePolicyDocName(preSignedFileUrl);
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

				List<LeaseRentalAgreementsModel> leaseRentalAgreementsModelList = leaseRentalAgreementsRepository
						.findByStartupapplicationidAndActiveOrderByCreatedtimestamp(startupApplicationModel.getId(),
								true);

				if (leaseRentalAgreementsModelList != null && leaseRentalAgreementsModelList.size() > 0) {
					List<LeaseRentalAgreementsDTO> leaseRentalAgreementsDTOList = new ArrayList<>();

					for (LeaseRentalAgreementsModel leaseRentalAgreementsModel : leaseRentalAgreementsModelList) {
						LeaseRentalAgreementsDTO leaseRentalAgreementsDTO = LeaseRentalAgreementsDTO.builder()
								.id(leaseRentalAgreementsModel.getId())
								.startupApplicationId(leaseRentalAgreementsModel.getStartupapplicationid())
								.address(leaseRentalAgreementsModel.getAddress()).build();

						if (leaseRentalAgreementsModel.getDocument() != null
								&& !leaseRentalAgreementsModel.getDocument().isEmpty()) {

							String fileName = leaseRentalAgreementsModel.getDocument();

							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
							if (!preSignedFileUrl.isEmpty()) {
								leaseRentalAgreementsDTO.setFileURL(preSignedFileUrl);
								leaseRentalAgreementsDTO.setFileName(preSignedFileUrl);
								leaseRentalAgreementsDTO.setFile("something".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
						leaseRentalAgreementsDTOList.add(leaseRentalAgreementsDTO);
					}
					startupLddDetailsDTO.setLeaseRentalAgreements(leaseRentalAgreementsDTOList);
				}

				List<BusinessSpecificLicenseModel> businessSpecificLicenseModelList = businessSpecificLicenseRepository
						.findByStartupapplicationidAndActiveOrderByCreatedtimestamp(startupApplicationModel.getId(),
								true);

				if (businessSpecificLicenseModelList != null && businessSpecificLicenseModelList.size() > 0) {

					List<BusinessSpecificLicenseDTO> businessSpecificLicenseDTOList = businessSpecificLicenseModelList
							.stream().map(model -> {
								BusinessSpecificLicenseDTO dto = new BusinessSpecificLicenseDTO();
								dto.setId(model.getId());
								dto.setStartupApplicationId(model.getStartupapplicationid());
								dto.setName(model.getName());

								if (Boolean.TRUE.equals(model.getObtained())) {
									dto.setObtained(true);
									dto.setValidityPeriod(model.getValidityperiod());
									dto.setStatusOfCompliance(model.getStatusofcompliance());
								} else {
									dto.setObtained(false);
								}
								return dto;
							}).collect(Collectors.toList());

					startupLddDetailsDTO.setBusinessSpecificLicenses(businessSpecificLicenseDTOList);
				}

				List<CompanyInsurancePolicyModel> companyInsurancePolicyModelList = companyInsurancePolicyRepository
						.findByStartupapplicationidAndActiveOrderByCreatedtimestamp(startupApplicationModel.getId(),
								true);

				if (companyInsurancePolicyModelList != null && companyInsurancePolicyModelList.size() > 0) {
					List<CompanyInsurancePolicyDTO> companyInsurancePolicyDTOList = new ArrayList<>();
					for (CompanyInsurancePolicyModel companyInsurancePolicyModel : companyInsurancePolicyModelList) {

						CompanyInsurancePolicyDTO companyInsurancePolicyDTO = CompanyInsurancePolicyDTO.builder()
								.id(companyInsurancePolicyModel.getId())
								.startupApplicationId(companyInsurancePolicyModel.getStartupapplicationid())
								.name(companyInsurancePolicyModel.getName())
								.covered(companyInsurancePolicyModel.getCovered())
								.type(companyInsurancePolicyModel.getType())
								.validity(companyInsurancePolicyModel.getValidity()).build();

						if (companyInsurancePolicyModel.getInsurancedoc() != null
								&& !companyInsurancePolicyModel.getInsurancedoc().isEmpty()) {

							String fileName = companyInsurancePolicyModel.getInsurancedoc();

							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
							if (!preSignedFileUrl.isEmpty()) {
								companyInsurancePolicyDTO.setInsuranceDocURL(preSignedFileUrl);
								companyInsurancePolicyDTO.setInsuranceDocName(preSignedFileUrl);
								companyInsurancePolicyDTO.setInsuranceDoc("something".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
						companyInsurancePolicyDTOList.add(companyInsurancePolicyDTO);
					}
					startupLddDetailsDTO.setCompanyInsurancePolicies(companyInsurancePolicyDTOList);
				}

				List<StartupTeamDetailsModel> startupTeamDetailsList = startupTeamDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupTeamDetailsList != null && startupTeamDetailsList.size() > 0) {
					List<StartupTeamDetailsDTO> startupTeamDetailsDTOList = startupTeamDetailsList.stream()
							.map(model -> StartupTeamDetailsDTO.builder().id(model.getId())
									.coveredUnderPF(
											model.getCoveredunderpf() != null ? model.getCoveredunderpf() : "false")
									.type(model.getType() != null ? model.getType() : "NA").build())
							.collect(Collectors.toList());

					startupLddDetailsDTO.setStartupTeams(startupTeamDetailsDTOList);
				}

				List<MaterialAgreementsModel> materialAgreementsList = materialAgreementsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (materialAgreementsList != null && materialAgreementsList.size() > 0) {
					List<MaterialAgreementsDTO> materialAgreementsDTOList = materialAgreementsList.stream()
							.map(model -> MaterialAgreementsDTO.builder().id(model.getId())
									.partyName(model.getPartyname()).contractType(model.getContracttype())
									.valuePerAnnum(model.getValueperannum()).validityPeriod(model.getValidityperiod())
									.build())
							.collect(Collectors.toList());

					startupLddDetailsDTO.setMaterialAgreements(materialAgreementsDTOList);
				}

				List<IntellectualPropertyModel> intellectualPropertyList = intellectualPropertyRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (intellectualPropertyList != null && intellectualPropertyList.size() > 0) {

					List<IntellectualPropertyDTO> intellectualPropertyDTOList = intellectualPropertyList.stream()
							.map(model -> {
								IntellectualPropertyDTO intellectualPropertyDTO = IntellectualPropertyDTO.builder()
										.id(model.getId()).property(model.getProperty()).details(model.getDetails())
										.ownedBy(model.getOwnedby()).status(model.getStatus()).build();

								if (model.getFiledoc() != null && !model.getFiledoc().isEmpty()) {

									String fileName = model.getFiledoc();

									String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
									if (!preSignedFileUrl.isEmpty()) {
										intellectualPropertyDTO.setFileDocName(preSignedFileUrl);
										intellectualPropertyDTO.setFileDocURL(preSignedFileUrl);
										intellectualPropertyDTO.setFileDoc("something".getBytes());
									} else {
										logger.warn("Get Image File URL Failed " + fileName);
									}
								}
								return intellectualPropertyDTO;
							}).collect(Collectors.toList());

					startupLddDetailsDTO.setIntellectualProperty(intellectualPropertyDTOList);
				}

				List<ImmovablePropertyModel> immovablePropertiesList = immovablePropertyRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (immovablePropertiesList != null && immovablePropertiesList.size() > 0) {
					List<ImmovablePropertiesDTO> immovablePropertiesDTOList = immovablePropertiesList.stream()
							.map(model -> ImmovablePropertiesDTO.builder().id(model.getId()).address(model.getAddress())
									.lessor(model.getLessor()).lease(model.getLease()).leaseTerm(model.getLeaseterm())
									.stampingAndRegistration(model.getStampingandregistration()).build())
							.collect(Collectors.toList());

					startupLddDetailsDTO.setImmovableProperty(immovablePropertiesDTOList);
				}

				List<ComplaintsAndLitigationModel> complaintsAndLitigationList = complaintsAndLitigationRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (complaintsAndLitigationList != null && complaintsAndLitigationList.size() > 0) {
					List<ComplaintsAndLitigationDTO> complaintsAndLitigationDTOList = complaintsAndLitigationList
							.stream()
							.map(model -> ComplaintsAndLitigationDTO.builder().id(model.getId())
									.litigationNature(model.getLitigationnature()).party(model.getParty())
									.indicativeAmount(model.getIndicativeamount()).build())
							.collect(Collectors.toList());

					startupLddDetailsDTO.setComplaintsAndLitigation(complaintsAndLitigationDTOList);
				}

				List<StartupLabourLawModel> startupLabourLawList = startupLabourLawRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupLabourLawList != null && startupLabourLawList.size() > 0) {
					List<StartupLabourLawDTO> startupLabourLawDTOList = startupLabourLawList.stream()
							.map(model -> StartupLabourLawDTO.builder().id(model.getId()).act(model.getAct())
									.obtained(model.getObtained()).validity(model.getValidity())
									.status(model.getStatus()).build())
							.collect(Collectors.toList());

					startupLddDetailsDTO.setStartupLabourLaw(startupLabourLawDTOList);
				}

				List<StartupPolicyModel> startupPolicyList = startupPolicyRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupPolicyList != null && startupPolicyList.size() > 0) {
					List<StartupPolicyDTO> startupPolicyListDTOList = startupPolicyList.stream()
							.map(model -> StartupPolicyDTO.builder().id(model.getId()).name(model.getName())
									.status(model.getStatus()).build())
							.collect(Collectors.toList());

					startupLddDetailsDTO.setStartupPolicy(startupPolicyListDTOList);
				}

				List<StartupBranchesModel> startupBranchesList = startupBranchesRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupBranchesList != null && startupBranchesList.size() > 0) {
					List<StartupBranchesDTO> startupBranchesListDTOList = startupBranchesList.stream()
							.map(model -> StartupBranchesDTO.builder().id(model.getId()).address(model.getAddress())
									.district(model.getDistrict()).state(model.getState()).pincode(model.getPincode())
									.build())
							.collect(Collectors.toList());
					startupLddDetailsDTO.setBranches(startupBranchesListDTOList);
				}

				List<StartupPatentsModel> startupPatentsList = startupPatentsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupPatentsList != null && startupPatentsList.size() > 0) {

					List<StartupPatentsDTO> startupPatentsDTOList = startupPatentsList.stream().map(model -> {
						StartupPatentsDTO startupPatentsDTO = StartupPatentsDTO.builder().id(model.getId())
								.name(model.getName()).number(model.getNumber()).stage(model.getStage()).build();

						if (model.getDocname() != null && !model.getDocname().isEmpty()) {

							String fileName = model.getDocname();

							String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
							if (!preSignedFileUrl.isEmpty()) {
								startupPatentsDTO.setDocname(preSignedFileUrl);
								startupPatentsDTO.setDoc("something".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
						return startupPatentsDTO;
					}).collect(Collectors.toList());

					startupLddDetailsDTO.setPatents(startupPatentsDTOList);
				}

				String address = startupApplicationModel.getAddress() + "," + startupApplicationModel.getCity() + ","
						+ startupApplicationModel.getState() + "," + startupApplicationModel.getPincode();
				startupLddDetailsDTO.setMainAddress(address);
				startupLddDetailsDTO.setIncorporatedDate(startupApplicationModel.getIncorporateddate());

				List<StartupOrganizationChartModel> startupOrganizationChartList = startupOrganizationChartRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupOrganizationChartList != null && startupOrganizationChartList.size() > 0) {

					List<StartupOrganizationChartDTO> startupOrganizationChartDTOList = new ArrayList<>();
					for (StartupOrganizationChartModel startupOrganizationChartModel : startupOrganizationChartList) {

						StartupOrganizationChartDTO startupOrganizationChart = StartupOrganizationChartDTO.builder()
								.id(startupOrganizationChartModel.getId())
								.startupapplicationid(startupOrganizationChartModel.getStartupapplicationid())
								.type(startupOrganizationChartModel.getType())
								.totalEmployees(startupOrganizationChartModel.getTotalemployees())
								.coveredUnderPF(startupOrganizationChartModel.isCoveredunderpf()).build();

						startupOrganizationChartDTOList.add(startupOrganizationChart);
					}
					startupLddDetailsDTO.setStartupOrganizationChart(startupOrganizationChartDTOList);
				}

			}

			StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
					.findByStartupidAndActive(startupApplicationModel.getId(), true);
			if (startupLddDetailsModel != null && startupLddDetailsModel.getAoadoc() != null
					&& !startupLddDetailsModel.getAoadoc().isEmpty()) {

				String fileName = startupLddDetailsModel.getAoadoc();

				String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupLddDetailsDTO.setAoaDocURL(preSignedFileUrl);
					startupLddDetailsDTO.setAoaDocName(preSignedFileUrl);
					startupLddDetailsDTO.setAoaDoc("something".getBytes());
					startupLddDetailsDTO.setAoaEditable(true);
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			} else {
				if (startupDocumentsModel != null) {
					if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {

						String fileName = startupDocumentsModel.getAoadoc();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupLddDetailsDTO.setAoaDocURL(preSignedFileUrl);
							startupLddDetailsDTO.setAoaDocName(preSignedFileUrl);
							startupLddDetailsDTO.setAoaDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
				}
			}

			if (startupLddDetailsModel != null && startupLddDetailsModel.getEmployeeagreementdoc() != null
					&& !startupLddDetailsModel.getEmployeeagreementdoc().isEmpty()) {

				String fileName = startupLddDetailsModel.getEmployeeagreementdoc();

				String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupLddDetailsDTO.setEmploymentAgreeDocURL(preSignedFileUrl);
					startupLddDetailsDTO.setEmploymentAgreeDocName(preSignedFileUrl);
					startupLddDetailsDTO.setEmploymentAgreeDoc("something".getBytes());
					startupLddDetailsDTO.setEmpAgreeEditable(true);
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			} else {
				if (startupDocumentsModel != null && startupDocumentsModel.getEmploymentagreedoc() != null
						&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {

					String fileName = startupDocumentsModel.getEmploymentagreedoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setEmploymentAgreeDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setEmploymentAgreeDocName(preSignedFileUrl);
						startupLddDetailsDTO.setEmploymentAgreeDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}

			if (startupDocumentsModel != null) {

				if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
						&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {

					String fileName = startupDocumentsModel.getBankstacomfinyearsdoc();

					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
					if (!preSignedFileUrl.isEmpty()) {
						startupLddDetailsDTO.setBankStaComFinYearsDocURL(preSignedFileUrl);
						startupLddDetailsDTO.setBankStaComFinYearsDocName(preSignedFileUrl);
						startupLddDetailsDTO.setBankStaComFinYearsDoc("something".getBytes());
					} else {
						logger.warn("Get Image File URL Failed " + fileName);
					}
				}
			}
			if (startupApplicationModel != null && startupApplicationModel.getMoadocname() != null
					&& !startupApplicationModel.getMoadocname().isEmpty()) {

				String fileName = startupApplicationModel.getMoadocname();

				String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupLddDetailsDTO.setMoaDocURL(preSignedFileUrl);
					startupLddDetailsDTO.setMoaDoc("something".getBytes());
					startupLddDetailsDTO.setMoaDocName(preSignedFileUrl);
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() < 17 || startupPartnerModel.getSelected() == 19
						|| startupPartnerModel.getSelected() == 23) {
					startupLddDetailsDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupLddDetailsDTO.setEditForm(startupApplicationModel.isEdit());
			}
			startupLddDetailsDTO.setSuperEdit(startupApplicationModel.isSuperedit());
		}

		startupLddDetailsDTO.setResponse(response);
		response.setResponseStatus("Success");
		return new ResponseEntity<StartupLddDetailsOneDTO>(startupLddDetailsDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> lddSectionTwoSave(StartupLddDetailsTwoDTO startupLddDetailsSectionTwoDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);

		StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

		String annualReturnsDoc = "";
		if (startupLddDetailsSectionTwoDTO.getAnnualReturnsDoc() != null
				&& startupLddDetailsSectionTwoDTO.getAnnualReturnsDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getAnnualReturnsDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsSectionTwoDTO.getAnnualReturnsDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsSectionTwoDTO.getAnnualReturnsDocName() != null) {
					if (startupLddDetailsSectionTwoDTO.getAnnualReturnsDocName().isEmpty()
							|| !startupLddDetailsSectionTwoDTO.getAnnualReturnsDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsSectionTwoDTO.getAnnualReturnsDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					annualReturnsDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (annualReturnsDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getAnnualreturnsdoc() != null
							&& !startupLddDetailsModel.getAnnualreturnsdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getAnnualreturnsdoc(),
									startupLddDetailsSectionTwoDTO.getAnnualReturnsDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getAnnualreturns());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					annualReturnsDoc = startupLddDetailsModel.getAnnualreturnsdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				annualReturnsDoc = startupLddDetailsModel.getAnnualreturnsdoc();
			}
		}

		Boolean annualreturns = null;
		if (startupLddDetailsSectionTwoDTO.getAnnualReturns() != null) {
			annualreturns = startupLddDetailsSectionTwoDTO.getAnnualReturns();

			if (startupLddDetailsSectionTwoDTO.getAnnualReturns() == false) {
				if (startupLddDetailsModel != null && startupLddDetailsModel.getAnnualreturnsdoc() != null
						&& !startupLddDetailsModel.getAnnualreturnsdoc().isEmpty()) {
					try {
						awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getAnnualreturnsdoc(),
								startupLddDetailsModel.getAnnualreturnsdoc(), "profile");
						annualReturnsDoc = null;
					} catch (Exception e) {
						logger.warn(
								"File Not Found to remove from AWS :: " + startupLddDetailsModel.getAnnualreturns());
					}
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				annualreturns = startupLddDetailsModel.getAnnualreturns();
			}
		}

		String companyGuaranteeDocName = "";
		if (startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDoc() != null
				&& startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDocName() != null) {
					if (startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDocName().isEmpty()
							|| !startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					companyGuaranteeDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (companyGuaranteeDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getCompanyguaranteedoc() != null
							&& !startupLddDetailsModel.getCompanyguaranteedoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getCompanyguaranteedoc(),
									startupLddDetailsSectionTwoDTO.getCompanyGuaranteeDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getCompanyguaranteedoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					companyGuaranteeDocName = startupLddDetailsModel.getCompanyguaranteedoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				companyGuaranteeDocName = startupLddDetailsModel.getCompanyguaranteedoc();
			}
		}

		Boolean companyGuarantee = null;
		if (startupLddDetailsSectionTwoDTO.getCompanyGuarantee() != null) {
			companyGuarantee = startupLddDetailsSectionTwoDTO.getCompanyGuarantee();

			if (startupLddDetailsSectionTwoDTO.getCompanyGuarantee() == false) {
				if (startupLddDetailsModel != null && startupLddDetailsModel.getCompanyguaranteedoc() != null
						&& !startupLddDetailsModel.getCompanyguaranteedoc().isEmpty()) {
					try {
						awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getCompanyguaranteedoc(),
								startupLddDetailsModel.getCompanyguaranteedoc(), "profile");
						companyGuaranteeDocName = null;
					} catch (Exception e) {
						logger.warn("File Not Found to remove from AWS :: "
								+ startupLddDetailsModel.getCompanyguaranteedoc());
					}
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				companyGuarantee = startupLddDetailsModel.getCompanyguarantee();
			}
		}

//		String rocPcsDocName = "";
//		if (startupLddDetailsSectionTwoDTO.getRocPcsDoc() != null
//				&& startupLddDetailsSectionTwoDTO.getRocPcsDoc().length > 0) {
//
//			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getRocPcsDoc(), "something".getBytes())) {
//				ByteArrayInputStream targetStream = new ByteArrayInputStream(
//						startupLddDetailsSectionTwoDTO.getRocPcsDoc());
//
//				try {
//					if (!awsUtil.checkFileSize(targetStream))
//						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				}
//				if (startupLddDetailsSectionTwoDTO.getRocDocPcsName() != null) {
//					if (startupLddDetailsSectionTwoDTO.getRocDocPcsName().isEmpty()
//							|| !startupLddDetailsSectionTwoDTO.getRocDocPcsName().contains(".")) {
//						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//					}
//				} else {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//				}
//				String fullFileName = startupLddDetailsSectionTwoDTO.getRocDocPcsName();
//				String[] fileArray = fullFileName.split("[.]");
//				String fileName = fileArray[0];
//				String fileFormat = fileArray[1];
//				try {
//					rocPcsDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				}
//
//				if (rocPcsDocName.isEmpty()) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				} else {
//					if (startupLddDetailsModel != null && startupLddDetailsModel.getRocpcsdoc() != null
//							&& !startupLddDetailsModel.getRocpcsdoc().isEmpty()) {
//						try {
//							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getRocpcsdoc(),
//									startupLddDetailsSectionTwoDTO.getRocDocPcsName(), "profile");
//						} catch (Exception e) {
//							logger.warn(
//									"File Not Found to remove from AWS :: " + startupLddDetailsModel.getRocpcsdoc());
//						}
//					}
//				}
//			} else {
//				if (startupLddDetailsModel != null) {
//					rocPcsDocName = startupLddDetailsModel.getRocpcsdoc();
//				}
//			}
//		} else {
//			if (startupLddDetailsModel != null) {
//				rocPcsDocName = startupLddDetailsModel.getRocpcsdoc();
//			}
//		}

		String shareholderMinutesDocName = "";
		if (startupLddDetailsSectionTwoDTO.getShareholderMinutesDoc() != null
				&& startupLddDetailsSectionTwoDTO.getShareholderMinutesDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getShareholderMinutesDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsSectionTwoDTO.getShareholderMinutesDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsSectionTwoDTO.getShareholderMinutesDocName() != null) {
					if (startupLddDetailsSectionTwoDTO.getShareholderMinutesDocName().isEmpty()
							|| !startupLddDetailsSectionTwoDTO.getShareholderMinutesDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsSectionTwoDTO.getShareholderMinutesDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					shareholderMinutesDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (shareholderMinutesDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getShareholderminutesdoc() != null
							&& !startupLddDetailsModel.getShareholderminutesdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getShareholderminutesdoc(),
									startupLddDetailsSectionTwoDTO.getShareholderMinutesDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getShareholderminutesdoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					shareholderMinutesDocName = startupLddDetailsModel.getShareholderminutesdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				shareholderMinutesDocName = startupLddDetailsModel.getShareholderminutesdoc();
			}
		}

//		String shareholderMinutesDocPcsName = "";
//		if (startupLddDetailsSectionTwoDTO.getShareholderMinutesPcsDoc() != null
//				&& startupLddDetailsSectionTwoDTO.getShareholderMinutesPcsDoc().length > 0) {
//
//			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getShareholderMinutesPcsDoc(), "something".getBytes())) {
//				ByteArrayInputStream targetStream = new ByteArrayInputStream(
//						startupLddDetailsSectionTwoDTO.getShareholderMinutesPcsDoc());
//
//				try {
//					if (!awsUtil.checkFileSize(targetStream))
//						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				}
//				if (startupLddDetailsSectionTwoDTO.getShareholderMinutesDocPcsName() != null) {
//					if (startupLddDetailsSectionTwoDTO.getShareholderMinutesDocPcsName().isEmpty()
//							|| !startupLddDetailsSectionTwoDTO.getShareholderMinutesDocPcsName().contains(".")) {
//						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//					}
//				} else {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//				}
//				String fullFileName = startupLddDetailsSectionTwoDTO.getShareholderMinutesDocPcsName();
//				String[] fileArray = fullFileName.split("[.]");
//				String fileName = fileArray[0];
//				String fileFormat = fileArray[1];
//				try {
//					shareholderMinutesDocPcsName = awsUtil.saveFile(targetStream, fileName, fileFormat,
//							userModel.getId(), "profile");
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				}
//
//				if (shareholderMinutesDocPcsName.isEmpty()) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				} else {
//					if (startupLddDetailsModel != null && startupLddDetailsModel.getShareholderminutespcsdoc() != null
//							&& !startupLddDetailsModel.getShareholderminutespcsdoc().isEmpty()) {
//						try {
//							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getShareholderminutespcsdoc(),
//									startupLddDetailsSectionTwoDTO.getShareholderMinutesDocName(), "profile");
//						} catch (Exception e) {
//							logger.warn("File Not Found to remove from AWS :: "
//									+ startupLddDetailsModel.getShareholderminutespcsdoc());
//						}
//					}
//				}
//			} else {
//				if (startupLddDetailsModel != null) {
//					shareholderMinutesDocPcsName = startupLddDetailsModel.getShareholderminutespcsdoc();
//				}
//			}
//		} else {
//			if (startupLddDetailsModel != null) {
//				shareholderMinutesDocPcsName = startupLddDetailsModel.getShareholderminutespcsdoc();
//			}
//		}

		String rocDocName = "";
		if (startupLddDetailsSectionTwoDTO.getRocDoc() != null
				&& startupLddDetailsSectionTwoDTO.getRocDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getRocDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsSectionTwoDTO.getRocDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsSectionTwoDTO.getRocDocName() != null) {
					if (startupLddDetailsSectionTwoDTO.getRocDocName().isEmpty()
							|| !startupLddDetailsSectionTwoDTO.getRocDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsSectionTwoDTO.getRocDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					rocDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (rocDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getRocdoc() != null
							&& !startupLddDetailsModel.getRocdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getRocdoc(),
									startupLddDetailsSectionTwoDTO.getRocDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: " + startupLddDetailsModel.getRocdoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					rocDocName = startupLddDetailsModel.getRocdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				rocDocName = startupLddDetailsModel.getRocdoc();
			}
		}

		String statutoryRegistersDocName = "";
		if (startupLddDetailsSectionTwoDTO.getStatutoryRegistersDoc() != null
				&& startupLddDetailsSectionTwoDTO.getStatutoryRegistersDoc().length > 0) {

			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getStatutoryRegistersDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupLddDetailsSectionTwoDTO.getStatutoryRegistersDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupLddDetailsSectionTwoDTO.getStatutoryRegistersDocName() != null) {
					if (startupLddDetailsSectionTwoDTO.getStatutoryRegistersDocName().isEmpty()
							|| !startupLddDetailsSectionTwoDTO.getStatutoryRegistersDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupLddDetailsSectionTwoDTO.getStatutoryRegistersDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					statutoryRegistersDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (statutoryRegistersDocName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupLddDetailsModel != null && startupLddDetailsModel.getStatutoryregistersdoc() != null
							&& !startupLddDetailsModel.getStatutoryregistersdoc().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getStatutoryregistersdoc(),
									startupLddDetailsSectionTwoDTO.getStatutoryRegistersDocName(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupLddDetailsModel.getStatutoryregistersdoc());
						}
					}
				}
			} else {
				if (startupLddDetailsModel != null) {
					statutoryRegistersDocName = startupLddDetailsModel.getStatutoryregistersdoc();
				}
			}
		} else {
			if (startupLddDetailsModel != null) {
				statutoryRegistersDocName = startupLddDetailsModel.getStatutoryregistersdoc();
			}
		}

//		String statutoryRegistersPcsDocName = "";
//		if (startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDoc() != null
//				&& startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDoc().length > 0) {
//
//			if (!Arrays.equals(startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDoc(), "something".getBytes())) {
//				ByteArrayInputStream targetStream = new ByteArrayInputStream(
//						startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDoc());
//
//				try {
//					if (!awsUtil.checkFileSize(targetStream))
//						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
//				}
//				if (startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDocName() != null) {
//					if (startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDocName().isEmpty()
//							|| !startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDocName().contains(".")) {
//						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//					}
//				} else {
//					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
//				}
//				String fullFileName = startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDocName();
//				String[] fileArray = fullFileName.split("[.]");
//				String fileName = fileArray[0];
//				String fileFormat = fileArray[1];
//				try {
//					statutoryRegistersPcsDocName = awsUtil.saveFile(targetStream, fileName, fileFormat,
//							userModel.getId(), "profile");
//				} catch (Exception e) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				}
//
//				if (statutoryRegistersPcsDocName.isEmpty()) {
//					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
//				} else {
//					if (startupLddDetailsModel != null && startupLddDetailsModel.getStatutoryregisterspcsdoc() != null
//							&& !startupLddDetailsModel.getStatutoryregisterspcsdoc().isEmpty()) {
//						try {
//							awsUtil.copyAndTrashBucketObject(startupLddDetailsModel.getStatutoryregisterspcsdoc(),
//									startupLddDetailsSectionTwoDTO.getStatutoryRegistersPcsDocName(), "profile");
//						} catch (Exception e) {
//							logger.warn("File Not Found to remove from AWS :: "
//									+ startupLddDetailsModel.getStatutoryregisterspcsdoc());
//						}
//					}
//				}
//			} else {
//				if (startupLddDetailsModel != null) {
//					statutoryRegistersPcsDocName = startupLddDetailsModel.getStatutoryregisterspcsdoc();
//				}
//			}
//		} else {
//			if (startupLddDetailsModel != null) {
//				statutoryRegistersPcsDocName = startupLddDetailsModel.getStatutoryregisterspcsdoc();
//			}
//		}

		List<CompanyStatutoryRegisterDTO> companyStatutoryRegisterDTOList = startupLddDetailsSectionTwoDTO
				.getCompanyStatutoryRegisters();
		if (companyStatutoryRegisterDTOList != null && companyStatutoryRegisterDTOList.size() > 0) {
			List<CompanyStatutoryRegisterModel> companyStatutoryRegisterModelList = new ArrayList<>();
			for (CompanyStatutoryRegisterDTO companyStatutoryRegisterDTO : companyStatutoryRegisterDTOList) {

				CompanyStatutoryRegisterModel companyStatutoryRegisterModel = companyStatutoryRegisterRepository
						.findByIdAndActive(companyStatutoryRegisterDTO.getId(), true);

				String companyStatutoryRegistersDoc = "";
				if (companyStatutoryRegisterDTO.getStatutoryRegisterDoc() != null
						&& companyStatutoryRegisterDTO.getStatutoryRegisterDoc().length > 0) {

					if (!Arrays.equals(companyStatutoryRegisterDTO.getStatutoryRegisterDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								companyStatutoryRegisterDTO.getStatutoryRegisterDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}
						if (companyStatutoryRegisterDTO.getStatutoryRegisterDocName() != null) {
							if (companyStatutoryRegisterDTO.getStatutoryRegisterDocName().isEmpty()
									|| !companyStatutoryRegisterDTO.getStatutoryRegisterDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
						String fullFileName = companyStatutoryRegisterDTO.getStatutoryRegisterDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							companyStatutoryRegistersDoc = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (companyStatutoryRegistersDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (companyStatutoryRegisterModel != null
									&& companyStatutoryRegisterModel.getStatutoryregisterdoc() != null
									&& !companyStatutoryRegisterModel.getStatutoryregisterdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(
											companyStatutoryRegisterModel.getStatutoryregisterdoc(),
											companyStatutoryRegisterDTO.getStatutoryRegisterDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ companyStatutoryRegisterModel.getStatutoryregisterdoc());
								}
							}
						}
					} else {
						if (companyStatutoryRegisterModel != null) {
							companyStatutoryRegistersDoc = companyStatutoryRegisterModel.getStatutoryregisterdoc();
						}
					}
				} else {
					if (startupLddDetailsModel != null) {
						companyStatutoryRegistersDoc = companyStatutoryRegisterModel.getStatutoryregisterdoc();
					}
				}

				companyStatutoryRegisterModel = CompanyStatutoryRegisterModel.builder()
						.id(companyStatutoryRegisterModel != null ? companyStatutoryRegisterModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.details(companyStatutoryRegisterDTO.getDetails())
						.remarks(companyStatutoryRegisterDTO.getRemarks())
						.statutoryregisterdoc(companyStatutoryRegistersDoc).active(true)
						.createdby(companyStatutoryRegisterModel != null ? companyStatutoryRegisterModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(companyStatutoryRegisterModel != null
								? companyStatutoryRegisterModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(companyStatutoryRegisterModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(companyStatutoryRegisterModel != null ? ZonedDateTime.now() : null).build();

				companyStatutoryRegisterModelList.add(companyStatutoryRegisterModel);
			}
			companyStatutoryRegisterRepository.saveAll(companyStatutoryRegisterModelList);
		}

		List<CompanyRocFiledDTO> companyRocFiledDTOList = startupLddDetailsSectionTwoDTO.getCompanyRocFiled();
		if (companyRocFiledDTOList != null && companyRocFiledDTOList.size() > 0) {
			List<CompanyRocFiledModel> companyRocFiledModelList = new ArrayList<>();
			for (CompanyRocFiledDTO companyRocFiledDTO : companyRocFiledDTOList) {

				CompanyRocFiledModel companyRocFiledModel = companyRocFiledRepository
						.findByIdAndActive(companyRocFiledDTO.getId(), true);

				String rocFiledDocName = "";
				if (companyRocFiledDTO.getFiledRocDoc() != null && companyRocFiledDTO.getFiledRocDoc().length > 0) {

					if (!Arrays.equals(companyRocFiledDTO.getFiledRocDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								companyRocFiledDTO.getFiledRocDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}
						if (companyRocFiledDTO.getFiledRocDocName() != null) {
							if (companyRocFiledDTO.getFiledRocDocName().isEmpty()
									|| !companyRocFiledDTO.getFiledRocDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
						String fullFileName = companyRocFiledDTO.getFiledRocDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							rocFiledDocName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (rocFiledDocName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (companyRocFiledModel != null && companyRocFiledModel.getFiledrocdoc() != null
									&& !companyRocFiledModel.getFiledrocdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(companyRocFiledModel.getFiledrocdoc(),
											companyRocFiledDTO.getFiledRocDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ companyRocFiledModel.getFiledrocdoc());
								}
							}
						}
					} else {
						if (companyRocFiledModel != null) {
							rocFiledDocName = companyRocFiledModel.getFiledrocdoc();
						}
					}
				} else {
					if (companyRocFiledModel != null) {
						rocFiledDocName = companyRocFiledModel.getFiledrocdoc();
					}
				}

				Boolean formFiled = null;
				if (companyRocFiledDTO.getFormFiled() != null) {

					formFiled = companyRocFiledDTO.getFormFiled();

					if (companyRocFiledDTO.getFormFiled() == false) {
						if (companyRocFiledModel != null && companyRocFiledModel.getFiledrocdoc() != null
								&& !companyRocFiledModel.getFiledrocdoc().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(companyRocFiledModel.getFiledrocdoc(),
										companyRocFiledModel.getFiledrocdoc(), "profile");
								rocFiledDocName = null;
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ companyRocFiledModel.getFiledrocdoc());
							}
						}
					}
				} else {
					if (companyRocFiledModel != null) {
						formFiled = companyRocFiledModel.getFormfiled();
					}
				}

				companyRocFiledModel = CompanyRocFiledModel.builder()
						.id(companyRocFiledModel != null ? companyRocFiledModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.financialyear(companyRocFiledDTO.getFinancialYear()).formfiled(formFiled)
						.remarks(companyRocFiledDTO.getRemarks()).filedrocdoc(rocFiledDocName).active(true)
						.createdby(companyRocFiledModel != null ? companyRocFiledModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(companyRocFiledModel != null ? companyRocFiledModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(companyRocFiledModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(companyRocFiledModel != null ? ZonedDateTime.now() : null).build();

				companyRocFiledModelList.add(companyRocFiledModel);
			}
			companyRocFiledRepository.saveAll(companyRocFiledModelList);
		}

		List<CompanyMeetingsDTO> companyBoardMeetingList = startupLddDetailsSectionTwoDTO.getCompanyBoardMeetings();
		List<CompanyMeetingsDTO> companyGeneralMeetingList = startupLddDetailsSectionTwoDTO.getCompanyGeneralMeetings();

		if (companyBoardMeetingList != null && companyBoardMeetingList.size() > 0) {

			List<CompanyMeetingsModel> companyMeetingsModelList = new ArrayList<>();
			for (CompanyMeetingsDTO companyMeetings : companyBoardMeetingList) {

				CompanyMeetingsModel companyMeetingsModel = companyMeetingsRepository
						.findByIdAndTypeAndActive(companyMeetings.getId(), companyMeetings.getType(), true);

				String maintainedboarddoc = "";
				if (companyMeetings.getMaintainedBoardDoc() != null
						&& companyMeetings.getMaintainedBoardDoc().length > 0) {

					if (!Arrays.equals(companyMeetings.getMaintainedBoardDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								companyMeetings.getMaintainedBoardDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}
						if (companyMeetings.getMaintainedBoardDocName() != null) {
							if (companyMeetings.getMaintainedBoardDocName().isEmpty()
									|| !companyMeetings.getMaintainedBoardDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
						String fullFileName = companyMeetings.getMaintainedBoardDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							maintainedboarddoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (maintainedboarddoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (companyMeetingsModel != null && companyMeetingsModel.getMaintainedboarddoc() != null
									&& !companyMeetingsModel.getMaintainedboarddoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(companyMeetingsModel.getMaintainedboarddoc(),
											companyMeetings.getMaintainedBoardDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ companyMeetingsModel.getMaintainedboarddoc());
								}
							}
						}
					} else {
						if (companyMeetingsModel != null) {
							maintainedboarddoc = companyMeetingsModel.getMaintainedboarddoc();
						}
					}
				} else {
					if (companyMeetingsModel != null) {
						maintainedboarddoc = companyMeetingsModel.getMaintainedboarddoc();
					}
				}

				companyMeetingsModel = CompanyMeetingsModel.builder()
						.id(companyMeetingsModel != null ? companyMeetingsModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.financialyear(companyMeetings.getFinancialYear()).date(companyMeetings.getDate())
						.remarks(companyMeetings.getRemarks()).maintainedboarddoc(maintainedboarddoc)
						.type(companyMeetings.getType()).active(true)
						.createdby(companyMeetingsModel != null ? companyMeetingsModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(companyMeetingsModel != null ? companyMeetingsModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(companyMeetingsModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(companyMeetingsModel != null ? ZonedDateTime.now() : null).build();

				companyMeetingsModelList.add(companyMeetingsModel);
			}
			companyMeetingsRepository.saveAll(companyMeetingsModelList);
		}

		if (companyGeneralMeetingList != null && companyGeneralMeetingList.size() > 0) {

			List<CompanyMeetingsModel> companyMeetingsModelList = new ArrayList<>();
			for (CompanyMeetingsDTO companyMeetings : companyGeneralMeetingList) {

				CompanyMeetingsModel companyMeetingsModel = companyMeetingsRepository
						.findByIdAndTypeAndActive(companyMeetings.getId(), companyMeetings.getType(), true);

				String maintainedboarddoc = "";
				if (companyMeetings.getMaintainedBoardDoc() != null
						&& companyMeetings.getMaintainedBoardDoc().length > 0) {

					if (!Arrays.equals(companyMeetings.getMaintainedBoardDoc(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								companyMeetings.getMaintainedBoardDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}
						if (companyMeetings.getMaintainedBoardDocName() != null) {
							if (companyMeetings.getMaintainedBoardDocName().isEmpty()
									|| !companyMeetings.getMaintainedBoardDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
						String fullFileName = companyMeetings.getMaintainedBoardDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							maintainedboarddoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (maintainedboarddoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (companyMeetingsModel != null && companyMeetingsModel.getMaintainedboarddoc() != null
									&& !companyMeetingsModel.getMaintainedboarddoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(companyMeetingsModel.getMaintainedboarddoc(),
											companyMeetings.getMaintainedBoardDocName(), "documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ companyMeetingsModel.getMaintainedboarddoc());
								}
							}
						}
					} else {
						if (companyMeetingsModel != null) {
							maintainedboarddoc = companyMeetingsModel.getMaintainedboarddoc();
						}
					}
				} else {
					if (companyMeetingsModel != null) {
						maintainedboarddoc = companyMeetingsModel.getMaintainedboarddoc();
					}
				}

				companyMeetingsModel = CompanyMeetingsModel.builder()
						.id(companyMeetingsModel != null ? companyMeetingsModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.financialyear(companyMeetings.getFinancialYear()).date(companyMeetings.getDate())
						.remarks(companyMeetings.getRemarks()).maintainedboarddoc(maintainedboarddoc)
						.type(companyMeetings.getType()).active(true)
						.createdby(companyMeetingsModel != null ? companyMeetingsModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(companyMeetingsModel != null ? companyMeetingsModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(companyMeetingsModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(companyMeetingsModel != null ? ZonedDateTime.now() : null).build();

				companyMeetingsModelList.add(companyMeetingsModel);
			}
			companyMeetingsRepository.saveAll(companyMeetingsModelList);
		}

		List<ExistingAuditorAppointmentDTO> existingAuditorAppointmentList = startupLddDetailsSectionTwoDTO
				.getExistingAuditorAppointments();
		if (existingAuditorAppointmentList != null && existingAuditorAppointmentList.size() > 0) {
			List<ExistingAuditorAppointmentModel> existingAuditorAppointmentModelList = new ArrayList<>();
			for (ExistingAuditorAppointmentDTO existingAuditorAppointmentDTO : existingAuditorAppointmentList) {

				ExistingAuditorAppointmentModel existingAuditorAppointmentModel = existingAuditorAppointmentRepository
						.findByIdAndActive(existingAuditorAppointmentDTO.getId(), true);

				existingAuditorAppointmentModel = ExistingAuditorAppointmentModel.builder()
						.id(existingAuditorAppointmentModel != null ? existingAuditorAppointmentModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.name(existingAuditorAppointmentDTO.getName()).period(existingAuditorAppointmentDTO.getPeriod())
						.remuneration(existingAuditorAppointmentDTO.getRemuneration())
						.date(existingAuditorAppointmentDTO.getDate()).active(true)
						.createdby(
								existingAuditorAppointmentModel != null ? existingAuditorAppointmentModel.getCreatedby()
										: jwtTokenUtil.getUserName())
						.createdtimestamp(existingAuditorAppointmentModel != null
								? existingAuditorAppointmentModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(existingAuditorAppointmentModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(existingAuditorAppointmentModel != null ? ZonedDateTime.now() : null)
						.build();

				existingAuditorAppointmentModelList.add(existingAuditorAppointmentModel);
			}
			existingAuditorAppointmentRepository.saveAll(existingAuditorAppointmentModelList);
		}

		List<AnnualFilingsLast3YearsDTO> annualFilingsLast3YearsList = startupLddDetailsSectionTwoDTO
				.getAnnualFilingsLast3Years();
		if (annualFilingsLast3YearsList != null && annualFilingsLast3YearsList.size() > 0) {
			List<AnnualFilingsLast3YearsModel> annualFilingsLast3YearsModelList = new ArrayList<>();
			for (AnnualFilingsLast3YearsDTO annualFilingsLast3YearsDTO : annualFilingsLast3YearsList) {

				AnnualFilingsLast3YearsModel annualFilingsLast3YearsModel = annualFilingsLast3YearsRepository
						.findByIdAndActive(annualFilingsLast3YearsDTO.getId(), true);

				annualFilingsLast3YearsModel = AnnualFilingsLast3YearsModel.builder()
						.id(annualFilingsLast3YearsModel != null ? annualFilingsLast3YearsModel.getId() : 0)
						.startupapplicationid(startupApplicationModel.getId())
						.financialyear(annualFilingsLast3YearsDTO.getFinancialYear())
						.formfiled(annualFilingsLast3YearsDTO.getFormFiled())
						.dateoffiling(annualFilingsLast3YearsDTO.getDateOfFiling()).active(true)
						.createdby(annualFilingsLast3YearsModel != null ? annualFilingsLast3YearsModel.getCreatedby()
								: jwtTokenUtil.getUserName())
						.createdtimestamp(annualFilingsLast3YearsModel != null
								? annualFilingsLast3YearsModel.getCreatedtimestamp()
								: ZonedDateTime.now())
						.modifiedby(annualFilingsLast3YearsModel != null ? jwtTokenUtil.getUserName() : null)
						.modifiedtimestamp(annualFilingsLast3YearsModel != null ? ZonedDateTime.now() : null).build();

				annualFilingsLast3YearsModelList.add(annualFilingsLast3YearsModel);
			}
			annualFilingsLast3YearsRepository.saveAll(annualFilingsLast3YearsModelList);
		}

		if (startupLddDetailsModel == null) {
			startupLddDetailsModel = StartupLddDetailsModel.builder().id(0).active(true)
					.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
//					.shareholderminutespcsdoc(shareholderMinutesDocPcsName)
//					.statutoryregisterspcsdoc(statutoryRegistersPcsDocName)
					.shareholderminutesdoc(shareholderMinutesDocName)
//					.rocpcsdoc(rocPcsDocName).rocdoc(rocDocName)
					.statutoryregistersdoc(statutoryRegistersDocName).companyguarantee(companyGuarantee)
					.companyguaranteedoc(companyGuaranteeDocName)
					.confirmofkmpappointment(startupLddDetailsSectionTwoDTO.getConfirmOfKMPAppointment())
					.companyhavewebsite(startupLddDetailsSectionTwoDTO.getCompanyHaveWebsite())
					.annualreturndisclosure(startupLddDetailsSectionTwoDTO.getAnnualReturnDisclosure())
					.annualreturns(annualreturns).annualreturnsdoc(annualReturnsDoc)
					.section185186(startupLddDetailsSectionTwoDTO.getSection185186ComplianceCheck())
					.section185186compliance(startupLddDetailsSectionTwoDTO.getSection185186Compliance())
					.shareissuetransferforms(startupLddDetailsSectionTwoDTO.getShareIssueTransferForms())
					.companydetailsonwebsite(startupLddDetailsSectionTwoDTO.getCompanyDetailsOnWebsite()).build();

			startupLddDetailsModel.setFirmsportal(startupLddDetailsSectionTwoDTO.getFirmsPortal());
		} else {
//			startupLddDetailsModel.setStatutoryregisterspcsdoc(statutoryRegistersPcsDocName);
//			startupLddDetailsModel.setRocpcsdoc(rocPcsDocName);
			startupLddDetailsModel.setRocdoc(rocDocName);
			startupLddDetailsModel.setShareholderminutesdoc(shareholderMinutesDocName);
//			startupLddDetailsModel.setShareholderminutespcsdoc(shareholderMinutesDocPcsName);
			startupLddDetailsModel.setStatutoryregistersdoc(statutoryRegistersDocName);

			startupLddDetailsModel
					.setSection185186(startupLddDetailsSectionTwoDTO.getSection185186ComplianceCheck() != null
							? startupLddDetailsSectionTwoDTO.getSection185186ComplianceCheck()
							: startupLddDetailsModel.getSection185186());

			String section185186 = null;
			if (startupLddDetailsSectionTwoDTO.getSection185186ComplianceCheck() != null) {
				if (startupLddDetailsSectionTwoDTO.getSection185186ComplianceCheck() == false) {
					startupLddDetailsModel.setSection185186compliance(section185186);
				} else {
					section185186 = startupLddDetailsSectionTwoDTO.getSection185186Compliance();
				}
			}

			startupLddDetailsModel.setSection185186compliance(
					section185186 != null ? section185186 : startupLddDetailsModel.getSection185186compliance());

			startupLddDetailsModel
					.setConfirmofkmpappointment(startupLddDetailsSectionTwoDTO.getConfirmOfKMPAppointment() != null
							? startupLddDetailsSectionTwoDTO.getConfirmOfKMPAppointment()
							: startupLddDetailsModel.getConfirmofkmpappointment());

			startupLddDetailsModel.setCompanyguarantee(companyGuarantee);
			startupLddDetailsModel.setCompanyguaranteedoc(companyGuaranteeDocName);

			startupLddDetailsModel
					.setSection185186compliance(startupLddDetailsSectionTwoDTO.getSection185186Compliance() != null
							? startupLddDetailsSectionTwoDTO.getSection185186Compliance()
							: startupLddDetailsModel.getSection185186compliance());

			startupLddDetailsModel.setCompanyhavewebsite(startupLddDetailsSectionTwoDTO.getCompanyHaveWebsite() != null
					? startupLddDetailsSectionTwoDTO.getCompanyHaveWebsite()
					: startupLddDetailsModel.getCompanyhavewebsite());

			startupLddDetailsModel
					.setAnnualreturndisclosure(startupLddDetailsSectionTwoDTO.getAnnualReturnDisclosure() != null
							? startupLddDetailsSectionTwoDTO.getAnnualReturnDisclosure()
							: startupLddDetailsModel.getAnnualreturndisclosure());

			startupLddDetailsModel
					.setCompanydetailsonwebsite(startupLddDetailsSectionTwoDTO.getCompanyDetailsOnWebsite() != null
							? startupLddDetailsSectionTwoDTO.getCompanyDetailsOnWebsite()
							: startupLddDetailsModel.getCompanydetailsonwebsite());

			startupLddDetailsModel.setAnnualreturns(annualreturns);
			startupLddDetailsModel.setAnnualreturnsdoc(annualReturnsDoc);

			startupLddDetailsModel
					.setShareissuetransferforms(startupLddDetailsSectionTwoDTO.getShareIssueTransferForms() != null
							? startupLddDetailsSectionTwoDTO.getShareIssueTransferForms()
							: startupLddDetailsModel.getShareissuetransferforms());

			startupLddDetailsModel.setFirmsportal(startupLddDetailsSectionTwoDTO.getFirmsPortal() != null
					? startupLddDetailsSectionTwoDTO.getFirmsPortal()
					: startupLddDetailsModel.getFirmsportal());

			startupLddDetailsModel.setModifiedby(userModel.getName());
			startupLddDetailsModel.setModifiedtimestamp(ZonedDateTime.now());
		}

		startupLddDetailsModel = startupLddDetailsRepository.save(startupLddDetailsModel);
		activityUtil.startupLddDetailsActivitySave(startupLddDetailsModel);

		if (startupLddDetailsSectionTwoDTO.getShareHoldingPatterns() != null
				&& startupLddDetailsSectionTwoDTO.getShareHoldingPatterns().size() > 0) {

			List<StartupShareHoldingPatternModel> shareHoldingPatternsModelList = new ArrayList<>();

			for (StartupShareHoldPatternDTO startupShareHoldPatternDTO : startupLddDetailsSectionTwoDTO
					.getShareHoldingPatterns()) {

				StartupShareHoldingPatternModel startupShareHoldPatternModel = StartupShareHoldingPatternModel.builder()
						.id(startupShareHoldPatternDTO.getId()).active(true).name(startupShareHoldPatternDTO.getName())
						.certfno(startupShareHoldPatternDTO.getCertfNo()).date(startupShareHoldPatternDTO.getDate())
						.dulystamped(startupShareHoldPatternDTO.isDulyStamped())
						.shares(startupShareHoldPatternDTO.getShares())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				shareHoldingPatternsModelList.add(startupShareHoldPatternModel);
			}
			shareHoldingPatternsModelList = shareHoldingPatternsRepository.saveAll(shareHoldingPatternsModelList);
			activityUtil.startupshareholdingpatternActivitySave(shareHoldingPatternsModelList);
		}

		if (startupLddDetailsSectionTwoDTO.getDirectorsInterestedCompanies() != null
				&& startupLddDetailsSectionTwoDTO.getDirectorsInterestedCompanies().size() > 0) {

			List<StartupDirectorsIntCompaniesModel> detailsOfDirectorsModelList = new ArrayList<>();

			for (StartupDirectorsIntCompaniesDTO detailsOfDirectorsDTO : startupLddDetailsSectionTwoDTO
					.getDirectorsInterestedCompanies()) {

				StartupDirectorsIntCompaniesModel detailsOfDirectorsModel = StartupDirectorsIntCompaniesModel.builder()
						.id(detailsOfDirectorsDTO.getId()).active(true).name(detailsOfDirectorsDTO.getName())
						.address(detailsOfDirectorsDTO.getAddress()).din(detailsOfDirectorsDTO.getDin())
						.interested(detailsOfDirectorsDTO.isInterested())
						.dateoffiling(detailsOfDirectorsDTO.getDateOfFiling())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				detailsOfDirectorsModelList.add(detailsOfDirectorsModel);
			}
			detailsOfDirectorsModelList = startupDirectorsIntCompaniesRepository.saveAll(detailsOfDirectorsModelList);
			activityUtil.startupDirectorsIntCompaniesActivitySave(detailsOfDirectorsModelList);
		}

		if (startupLddDetailsSectionTwoDTO.getRemunerationPaidToDirectors() != null
				&& startupLddDetailsSectionTwoDTO.getRemunerationPaidToDirectors().size() > 0) {

			List<RemunerationPaidToDirectorsModel> remunerationDirectorsModelList = new ArrayList<>();

			for (RemunerationPaidToDirectorsDTO remunerationDirectorsDTO : startupLddDetailsSectionTwoDTO
					.getRemunerationPaidToDirectors()) {

				RemunerationPaidToDirectorsModel remunerationDirectorsModel = RemunerationPaidToDirectorsModel.builder()
						.id(remunerationDirectorsDTO.getId()).active(true).date(remunerationDirectorsDTO.getDate())
						.fy(remunerationDirectorsDTO.getFy()).name(remunerationDirectorsDTO.getName())
						.remuneration(remunerationDirectorsDTO.getRemuneration())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				remunerationDirectorsModelList.add(remunerationDirectorsModel);
			}
			remunerationDirectorsModelList = remunerationDirectorsRepository.saveAll(remunerationDirectorsModelList);
			activityUtil.remunerationPaidToDirectorsActivitSave(remunerationDirectorsModelList);
		}

		if (startupLddDetailsSectionTwoDTO.getRelatedPartyTransactions() != null
				&& startupLddDetailsSectionTwoDTO.getRelatedPartyTransactions().size() > 0) {

			List<RelatedPartyTransactionsModel> relatedPartyTransactionsList = new ArrayList<>();

			for (RelatedPartyTransactionsDTO relatedPartyTransactionsDTO : startupLddDetailsSectionTwoDTO
					.getRelatedPartyTransactions()) {

				RelatedPartyTransactionsModel relatedPartyTransactionsModel = relatedPartyTransactionsRepository
						.findByIdAndActive(relatedPartyTransactionsDTO.getId(), true);

				String directorLoanDeclarationDoc = "";
				if (relatedPartyTransactionsDTO.getDirectorLoanDeclarationDoc() != null
						&& relatedPartyTransactionsDTO.getDirectorLoanDeclarationDoc().length > 0) {

					if (!Arrays.equals(relatedPartyTransactionsDTO.getDirectorLoanDeclarationDoc(),
							"something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								relatedPartyTransactionsDTO.getDirectorLoanDeclarationDoc());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}
						if (relatedPartyTransactionsDTO.getDirectorLoanDeclarationDocName() != null) {
							if (relatedPartyTransactionsDTO.getDirectorLoanDeclarationDocName().isEmpty()
									|| !relatedPartyTransactionsDTO.getDirectorLoanDeclarationDocName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}
						String fullFileName = relatedPartyTransactionsDTO.getDirectorLoanDeclarationDocName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];
						try {
							directorLoanDeclarationDoc = awsUtil.saveFile(targetStream, fileName, fileFormat,
									userModel.getId(), "documents");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}

						if (directorLoanDeclarationDoc.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (relatedPartyTransactionsModel != null
									&& relatedPartyTransactionsModel.getDirectorloandeclarationdoc() != null
									&& !relatedPartyTransactionsModel.getDirectorloandeclarationdoc().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(
											relatedPartyTransactionsModel.getDirectorloandeclarationdoc(),
											relatedPartyTransactionsDTO.getDirectorLoanDeclarationDocName(),
											"documents");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ relatedPartyTransactionsModel.getDirectorloandeclarationdoc());
								}
							}
						}
					} else {
						if (relatedPartyTransactionsModel != null) {
							directorLoanDeclarationDoc = relatedPartyTransactionsModel.getDirectorloandeclarationdoc();
						}
					}
				} else {
					if (relatedPartyTransactionsModel != null) {
						directorLoanDeclarationDoc = relatedPartyTransactionsModel.getDirectorloandeclarationdoc();
					}
				}

				relatedPartyTransactionsModel = RelatedPartyTransactionsModel.builder()
						.id(relatedPartyTransactionsDTO.getId()).active(true)
						.amount(relatedPartyTransactionsDTO.getAmount()).fy(relatedPartyTransactionsDTO.getFy())
						.name(relatedPartyTransactionsDTO.getName()).nature(relatedPartyTransactionsDTO.getNature())
						.boardauthdate(relatedPartyTransactionsDTO.getBoardAuthDate())
						.dpt3Filed(relatedPartyTransactionsDTO.getDpt3Filed())
						.directorloandeclarationdoc(directorLoanDeclarationDoc)
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				relatedPartyTransactionsList.add(relatedPartyTransactionsModel);
			}
			relatedPartyTransactionsList = relatedPartyTransactionsRepository.saveAll(relatedPartyTransactionsList);
			activityUtil.relatedPartyTransactionsActivitySave(relatedPartyTransactionsList);
		}

		if (startupLddDetailsSectionTwoDTO.getDetailsOfBorrowings() != null
				&& startupLddDetailsSectionTwoDTO.getDetailsOfBorrowings().size() > 0) {

			List<DetailsOfBorrowingsModel> detailsOfBorrowingsModelList = new ArrayList<>();

			for (DetailsOfBorrowingsDTO detailsOfBorrowingsDTO : startupLddDetailsSectionTwoDTO
					.getDetailsOfBorrowings()) {

				DetailsOfBorrowingsModel detailsOfBorrowingsModel = DetailsOfBorrowingsModel.builder()
						.id(detailsOfBorrowingsDTO.getId()).active(true).name(detailsOfBorrowingsDTO.getName())
						.amount(detailsOfBorrowingsDTO.getAmount()).date(detailsOfBorrowingsDTO.getDate())
						.dpt3filed(detailsOfBorrowingsDTO.getDpt3Filed()).secured(detailsOfBorrowingsDTO.getSecured())
						.termsorinterest(detailsOfBorrowingsDTO.getTermsOrInterest())
						.boardauthdate(detailsOfBorrowingsDTO.getBoardAuthDate())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				detailsOfBorrowingsModelList.add(detailsOfBorrowingsModel);
			}
			detailsOfBorrowingsModelList = detailsOfBorrowingsRepository.saveAll(detailsOfBorrowingsModelList);
			activityUtil.detailsOfBorrowingsActivitySave(detailsOfBorrowingsModelList);
		}

		if (startupLddDetailsSectionTwoDTO.getCompanyInvestmentsOrLoan() != null
				&& startupLddDetailsSectionTwoDTO.getCompanyInvestmentsOrLoan().size() > 0) {

			List<CompanyInvestmentsOrLoanModel> companyLoanModelList = new ArrayList<>();

			for (CompanyInvestmentsOrLoanDTO companyLoanDTO : startupLddDetailsSectionTwoDTO
					.getCompanyInvestmentsOrLoan()) {

				CompanyInvestmentsOrLoanModel companyLoanModel = CompanyInvestmentsOrLoanModel.builder()
						.id(companyLoanDTO.getId()).active(true).amount(companyLoanDTO.getAmount())
						.fy(companyLoanDTO.getFy()).nature(companyLoanDTO.getNature()).name(companyLoanDTO.getName())
						.startupapplicationid(startupApplicationModel.getId()).createdby(userModel.getName())
						.createdtimestamp(ZonedDateTime.now()).build();
				companyLoanModelList.add(companyLoanModel);
			}
			companyLoanModelList = companyInvestmentsOrLoanRepository.saveAll(companyLoanModelList);
			activityUtil.companyInvestmentsOrLoanActivitySave(companyLoanModelList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupLddDetailsTwoDTO> lddSectionTwoGet() {

		ResponseDTO response = new ResponseDTO();
		StartupLddDetailsTwoDTO startupLddDetailsTwoDTO = new StartupLddDetailsTwoDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationModel != null) {

			StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupLddDetailsModel != null) {
				startupLddDetailsTwoDTO = StartupLddDetailsTwoDTO.builder().id(startupLddDetailsModel.getId())
						.companyHaveWebsite(startupLddDetailsModel.getCompanyhavewebsite())
						.annualReturnDisclosure(startupLddDetailsModel.getAnnualreturndisclosure())
						.companyDetailsOnWebsite(startupLddDetailsModel.getCompanydetailsonwebsite())
						.shareIssueTransferForms(startupLddDetailsModel.getShareissuetransferforms())
						.confirmOfKMPAppointment(startupLddDetailsModel.getConfirmofkmpappointment())
						.firmsPortal(startupLddDetailsModel.getFirmsportal()).build();

				if (startupLddDetailsModel.getAnnualreturns() != null) {
					startupLddDetailsTwoDTO.setAnnualReturns(startupLddDetailsModel.getAnnualreturns());

					if (startupLddDetailsModel.getAnnualreturns() == true) {
						if (startupLddDetailsModel.getAnnualreturnsdoc() != null
								&& !startupLddDetailsModel.getAnnualreturnsdoc().isEmpty()) {

							String fileName = startupLddDetailsModel.getAnnualreturnsdoc();

							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
							if (!preSignedFileUrl.isEmpty()) {
								startupLddDetailsTwoDTO.setAnnualReturnsDocName(preSignedFileUrl);
								startupLddDetailsTwoDTO.setAnnualReturnsDocURL(preSignedFileUrl);
								startupLddDetailsTwoDTO.setAnnualReturnsDoc("something".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
					}
				}

				if (startupLddDetailsModel.getSection185186() != null) {

					startupLddDetailsTwoDTO.setSection185186ComplianceCheck(startupLddDetailsModel.getSection185186());
					if (startupLddDetailsModel.getSection185186() == true) {
						startupLddDetailsTwoDTO
								.setSection185186Compliance(startupLddDetailsModel.getSection185186compliance());
					}
				}

				if (startupLddDetailsModel.getCompanyguarantee() != null) {
					startupLddDetailsTwoDTO.setCompanyGuarantee(startupLddDetailsModel.getCompanyguarantee());

					if (startupLddDetailsModel.getCompanyguarantee() == true) {
						if (startupLddDetailsModel.getCompanyguaranteedoc() != null
								&& !startupLddDetailsModel.getCompanyguaranteedoc().isEmpty()) {

							startupLddDetailsTwoDTO.setCompanyGuarantee(true);
							String fileName = startupLddDetailsModel.getCompanyguaranteedoc();

							String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
							if (!preSignedFileUrl.isEmpty()) {
								startupLddDetailsTwoDTO.setCompanyGuaranteeDocName(preSignedFileUrl);
								startupLddDetailsTwoDTO.setCompanyGuaranteeDocURL(preSignedFileUrl);
								startupLddDetailsTwoDTO.setCompanyGuaranteeDoc("something".getBytes());
							} else {
								logger.warn("Get Image File URL Failed " + fileName);
							}
						}
					}
				}

//				if (startupLddDetailsModel.getStatutoryregisterspcsdoc() != null
//						&& !startupLddDetailsModel.getStatutoryregisterspcsdoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getStatutoryregisterspcsdoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsTwoDTO.setStatutoryRegistersPcsDocName(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setStatutoryRegistersDocPcsURL(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setStatutoryRegistersPcsDoc("something".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

//				if (startupLddDetailsModel.getRocpcsdoc() != null && !startupLddDetailsModel.getRocpcsdoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getRocpcsdoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsTwoDTO.setRocDocPcsName(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setRocDocPcsURL(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setRocPcsDoc("something".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

//				if (startupLddDetailsModel.getShareholderminutespcsdoc() != null
//						&& !startupLddDetailsModel.getShareholderminutespcsdoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getShareholderminutespcsdoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsTwoDTO.setShareholderMinutesDocPcsName(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setShareholderMinutesDocPcsURL(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setShareholderMinutesPcsDoc("something".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

//				if (startupLddDetailsModel.getStatutoryregistersdoc() != null
//						&& !startupLddDetailsModel.getStatutoryregistersdoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getStatutoryregistersdoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsTwoDTO.setStatutoryRegistersDocName(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setStatutoryRegistersDocURL(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setStatutoryRegistersDoc("something".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

//				if (startupLddDetailsModel.getRocdoc() != null && !startupLddDetailsModel.getRocdoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getRocdoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsTwoDTO.setRocDocName(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setRocDocURL(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setRocDoc("something".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}

//				if (startupLddDetailsModel.getShareholderminutesdoc() != null
//						&& !startupLddDetailsModel.getShareholderminutesdoc().isEmpty()) {
//
//					String fileName = startupLddDetailsModel.getShareholderminutesdoc();
//
//					String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
//					if (!preSignedFileUrl.isEmpty()) {
//						startupLddDetailsTwoDTO.setShareholderMinutesDocName(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setShareholderMinutesDocURL(preSignedFileUrl);
//						startupLddDetailsTwoDTO.setShareholderMinutesDoc("something".getBytes());
//					} else {
//						logger.warn("Get Image File URL Failed " + fileName);
//					}
//				}
			}

			List<StartupShareHoldingPatternModel> startupShareHoldPatternModelList = shareHoldingPatternsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupShareHoldPatternModelList != null && startupShareHoldPatternModelList.size() > 0) {
				List<StartupShareHoldPatternDTO> startupShareHoldPatternDTOList = startupShareHoldPatternModelList
						.stream()
						.map(model -> StartupShareHoldPatternDTO.builder().id(model.getId()).date(model.getDate())
								.shares(model.getShares()).dulyStamped(model.isDulystamped())
								.certfNo(model.getCertfno()).name(model.getName()).build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setShareHoldingPatterns(startupShareHoldPatternDTOList);
			}

			List<StartupDirectorsIntCompaniesModel> startupDirectorsIntCompaniesModelList = startupDirectorsIntCompaniesRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (startupDirectorsIntCompaniesModelList != null && startupDirectorsIntCompaniesModelList.size() > 0) {
				List<StartupDirectorsIntCompaniesDTO> startupDirectorsIntCompaniesDTOList = startupDirectorsIntCompaniesModelList
						.stream()
						.map(model -> StartupDirectorsIntCompaniesDTO.builder().id(model.getId())
								.address(model.getAddress()).din(model.getDin()).interested(model.isInterested())
								.name(model.getName()).dateOfFiling(model.getDateoffiling()).build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setDirectorsInterestedCompanies(startupDirectorsIntCompaniesDTOList);
			}

			List<RemunerationPaidToDirectorsModel> remunerationPaidToDirectorsModelList = remunerationDirectorsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (remunerationPaidToDirectorsModelList != null && remunerationPaidToDirectorsModelList.size() > 0) {
				List<RemunerationPaidToDirectorsDTO> remunerationPaidToDirectorsDTOList = remunerationPaidToDirectorsModelList
						.stream()
						.map(model -> RemunerationPaidToDirectorsDTO.builder().id(model.getId()).date(model.getDate())
								.fy(model.getFy()).name(model.getName()).remuneration(model.getRemuneration()).build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setRemunerationPaidToDirectors(remunerationPaidToDirectorsDTOList);
			}

			List<RelatedPartyTransactionsModel> relatedPartyTransactionsModelList = relatedPartyTransactionsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (relatedPartyTransactionsModelList != null && relatedPartyTransactionsModelList.size() > 0) {
				List<RelatedPartyTransactionsDTO> relatedPartyTransactionsDTOList = relatedPartyTransactionsModelList
						.stream().map(model -> {
							RelatedPartyTransactionsDTO dto = RelatedPartyTransactionsDTO.builder().id(model.getId())
									.amount(model.getAmount()).fy(model.getFy()).name(model.getName())
									.nature(model.getNature()).boardAuthDate(model.getBoardauthdate())
									.dpt3Filed(model.getDpt3Filed()).build();

							String fileName = model.getDirectorloandeclarationdoc();
							if (fileName != null && !fileName.isEmpty()) {
								String fileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
								if (!fileUrl.isEmpty()) {
									dto.setDirectorLoanDeclarationDocName(fileUrl);
									dto.setDirectorLoanDeclarationDocURL(fileUrl);
									dto.setDirectorLoanDeclarationDoc("something".getBytes());
								} else {
									logger.warn("Get Image File URL Failed " + fileName);
								}
							}
							return dto;
						}).collect(Collectors.toList());
				startupLddDetailsTwoDTO.setRelatedPartyTransactions(relatedPartyTransactionsDTOList);
			}

			List<DetailsOfBorrowingsModel> detailsOfBorrowingsModelList = detailsOfBorrowingsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (detailsOfBorrowingsModelList != null && detailsOfBorrowingsModelList.size() > 0) {
				List<DetailsOfBorrowingsDTO> detailsOfBorrowingsDTOList = detailsOfBorrowingsModelList.stream()
						.map(model -> DetailsOfBorrowingsDTO.builder().id(model.getId()).amount(model.getAmount())
								.secured(model.getSecured()).termsOrInterest(model.getTermsorinterest())
								.boardAuthDate(model.getBoardauthdate()).date(model.getDate())
								.dpt3Filed(model.getDpt3filed()).name(model.getName()).build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setDetailsOfBorrowings(detailsOfBorrowingsDTOList);
			}

			List<CompanyInvestmentsOrLoanModel> companyInvestmentsOrLoanList = companyInvestmentsOrLoanRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

			if (companyInvestmentsOrLoanList != null && companyInvestmentsOrLoanList.size() > 0) {
				List<CompanyInvestmentsOrLoanDTO> companyInvestmentsOrLoanDTOList = companyInvestmentsOrLoanList
						.stream()
						.map(model -> CompanyInvestmentsOrLoanDTO.builder().id(model.getId()).amount(model.getAmount())
								.fy(model.getFy()).name(model.getName()).nature(model.getNature()).build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setCompanyInvestmentsOrLoan(companyInvestmentsOrLoanDTOList);
			}

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupApplicationModel.getUserid(), 2, "scst",
							true);
			if (startupPartnerModel != null) {
				if (startupPartnerModel.getSelected() < 17 || startupPartnerModel.getSelected() == 19
						|| startupPartnerModel.getSelected() == 23) {
					startupLddDetailsTwoDTO.setEditForm(startupApplicationModel.isEdit());
				}
			} else {
				startupLddDetailsTwoDTO.setEditForm(startupApplicationModel.isEdit());
			}
			startupLddDetailsTwoDTO.setSuperEdit(startupApplicationModel.isSuperedit());

			List<CompanyStatutoryRegisterModel> companyStatutoryRegisterList = companyStatutoryRegisterRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (companyStatutoryRegisterList != null && companyStatutoryRegisterList.size() > 0) {
				List<CompanyStatutoryRegisterDTO> companyStatutoryRegisterDTOList = new ArrayList<>();
				for (CompanyStatutoryRegisterModel companyStatutoryRegister : companyStatutoryRegisterList) {

					CompanyStatutoryRegisterDTO companyStatutoryRegisterDTO = CompanyStatutoryRegisterDTO.builder()
							.id(companyStatutoryRegister.getId())
							.startupApplicationId(companyStatutoryRegister.getStartupapplicationid())
							.details(companyStatutoryRegister.getDetails())
							.remarks(companyStatutoryRegister.getRemarks()).build();

					if (companyStatutoryRegister.getStatutoryregisterdoc() != null
							&& !companyStatutoryRegister.getStatutoryregisterdoc().isEmpty()) {

						String fileName = companyStatutoryRegister.getStatutoryregisterdoc();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							companyStatutoryRegisterDTO.setStatutoryRegisterDocName(preSignedFileUrl);
							companyStatutoryRegisterDTO.setStatutoryRegisterDocURL(preSignedFileUrl);
							companyStatutoryRegisterDTO.setStatutoryRegisterDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					companyStatutoryRegisterDTOList.add(companyStatutoryRegisterDTO);
				}
				startupLddDetailsTwoDTO.setCompanyStatutoryRegisters(companyStatutoryRegisterDTOList);
			}

			List<CompanyRocFiledModel> companyRocFiledModelList = companyRocFiledRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (companyRocFiledModelList != null && companyRocFiledModelList.size() > 0) {
				List<CompanyRocFiledDTO> companyRocFiledDTOList = new ArrayList<>();
				for (CompanyRocFiledModel companyRocFiledModel : companyRocFiledModelList) {

					CompanyRocFiledDTO companyRocFiledDTO = CompanyRocFiledDTO.builder()
							.id(companyRocFiledModel.getId())
							.startupApplicationId(companyRocFiledModel.getStartupapplicationid())
							.financialYear(companyRocFiledModel.getFinancialyear())
							.formFiled(companyRocFiledModel.getFormfiled()).remarks(companyRocFiledModel.getRemarks())
							.build();

					if (companyRocFiledModel.getFiledrocdoc() != null
							&& !companyRocFiledModel.getFiledrocdoc().isEmpty()) {

						String fileName = companyRocFiledModel.getFiledrocdoc();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							companyRocFiledDTO.setFiledRocDocName(preSignedFileUrl);
							companyRocFiledDTO.setFiledRocDocURL(preSignedFileUrl);
							companyRocFiledDTO.setFiledRocDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					companyRocFiledDTOList.add(companyRocFiledDTO);
				}
				startupLddDetailsTwoDTO.setCompanyRocFiled(companyRocFiledDTOList);
			}

			List<CompanyMeetingsModel> companyBoardMeetingsModelList = companyMeetingsRepository
					.findByStartupapplicationidAndTypeAndActive(startupApplicationModel.getId(), "Board", true);
			if (companyBoardMeetingsModelList != null && companyBoardMeetingsModelList.size() > 0) {
				List<CompanyMeetingsDTO> companyMeetingsDTOList = new ArrayList<>();
				for (CompanyMeetingsModel companyMeetingsModel : companyBoardMeetingsModelList) {

					CompanyMeetingsDTO companyMeetingsDTO = CompanyMeetingsDTO.builder()
							.id(companyMeetingsModel.getId())
							.startupapplicationid(companyMeetingsModel.getStartupapplicationid())
							.financialYear(companyMeetingsModel.getFinancialyear()).date(companyMeetingsModel.getDate())
							.type(companyMeetingsModel.getType()).remarks(companyMeetingsModel.getRemarks()).build();

					if (companyMeetingsModel.getMaintainedboarddoc() != null
							&& !companyMeetingsModel.getMaintainedboarddoc().isEmpty()) {

						String fileName = companyMeetingsModel.getMaintainedboarddoc();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							companyMeetingsDTO.setMaintainedBoardDocName(preSignedFileUrl);
							companyMeetingsDTO.setMaintainedBoardDocURL(preSignedFileUrl);
							companyMeetingsDTO.setMaintainedBoardDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					companyMeetingsDTOList.add(companyMeetingsDTO);
				}
				startupLddDetailsTwoDTO.setCompanyBoardMeetings(companyMeetingsDTOList);
			}

			List<CompanyMeetingsModel> companyGeneralMeetingsModelList = companyMeetingsRepository
					.findByStartupapplicationidAndTypeAndActive(startupApplicationModel.getId(), "General", true);
			if (companyGeneralMeetingsModelList != null && companyGeneralMeetingsModelList.size() > 0) {
				List<CompanyMeetingsDTO> companyMeetingsDTOList = new ArrayList<>();
				for (CompanyMeetingsModel companyMeetingsModel : companyGeneralMeetingsModelList) {

					CompanyMeetingsDTO companyMeetingsDTO = CompanyMeetingsDTO.builder()
							.id(companyMeetingsModel.getId())
							.startupapplicationid(companyMeetingsModel.getStartupapplicationid())
							.financialYear(companyMeetingsModel.getFinancialyear()).date(companyMeetingsModel.getDate())
							.type(companyMeetingsModel.getType()).remarks(companyMeetingsModel.getRemarks()).build();

					if (companyMeetingsModel.getMaintainedboarddoc() != null
							&& !companyMeetingsModel.getMaintainedboarddoc().isEmpty()) {

						String fileName = companyMeetingsModel.getMaintainedboarddoc();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "documents", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							companyMeetingsDTO.setMaintainedBoardDocName(preSignedFileUrl);
							companyMeetingsDTO.setMaintainedBoardDocURL(preSignedFileUrl);
							companyMeetingsDTO.setMaintainedBoardDoc("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					companyMeetingsDTOList.add(companyMeetingsDTO);
				}
				startupLddDetailsTwoDTO.setCompanyGeneralMeetings(companyMeetingsDTOList);
			}

			List<ExistingAuditorAppointmentModel> existingAuditorAppointmentList = existingAuditorAppointmentRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (existingAuditorAppointmentList != null && existingAuditorAppointmentList.size() > 0) {

				List<ExistingAuditorAppointmentDTO> existingAuditorAppointmentDTOList = existingAuditorAppointmentList
						.stream()
						.map(model -> ExistingAuditorAppointmentDTO.builder().id(model.getId())
								.startupApplicationId(model.getStartupapplicationid()).name(model.getName())
								.period(model.getPeriod()).remuneration(model.getRemuneration()).date(model.getDate())
								.build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setExistingAuditorAppointments(existingAuditorAppointmentDTOList);
			}

			List<AnnualFilingsLast3YearsModel> annualFilingsLast3YearsModelList = annualFilingsLast3YearsRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (annualFilingsLast3YearsModelList != null && annualFilingsLast3YearsModelList.size() > 0) {

				List<AnnualFilingsLast3YearsDTO> annualFilingsLast3YearsDTOList = annualFilingsLast3YearsModelList
						.stream()
						.map(model -> AnnualFilingsLast3YearsDTO.builder().id(model.getId())
								.startupApplicationId(model.getStartupapplicationid())
								.financialYear(model.getFinancialyear()).formFiled(model.getFormfiled())
								.dateOfFiling(model.getDateoffiling()).build())
						.collect(Collectors.toList());

				startupLddDetailsTwoDTO.setAnnualFilingsLast3Years(annualFilingsLast3YearsDTOList);
			}
		}
		startupLddDetailsTwoDTO.setResponse(response);
		response.setResponseStatus("Success");
		return new ResponseEntity<StartupLddDetailsTwoDTO>(startupLddDetailsTwoDTO, HttpStatus.OK);
	}

	public ResponseDTO shareHoldingPatternRemove(Long id) {

		StartupShareHoldingPatternModel startupShareHoldingPatternModel = startupShareHoldingPatternRepository
				.findByIdAndActive(id, true);

		if (startupShareHoldingPatternModel != null) {
			startupShareHoldingPatternModel.setActive(false);
			startupShareHoldingPatternModel.setModifiedby(jwtTokenUtil.getUserName());
			startupShareHoldingPatternModel.setModifiedtimestamp(ZonedDateTime.now());
			startupShareHoldingPatternRepository.save(startupShareHoldingPatternModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO directorsInterestedCompaniesRemove(Long id) {

		StartupDirecIntCompaniesModel startupDirecIntCompaniesModel = startupDirecIntCompaniesRepository
				.findByIdAndActive(id, true);

		if (startupDirecIntCompaniesModel != null) {
			startupDirecIntCompaniesModel.setActive(false);
			startupDirecIntCompaniesModel.setModifiedby(jwtTokenUtil.getUserName());
			startupDirecIntCompaniesModel.setModifiedtimestamp(ZonedDateTime.now());
			startupDirecIntCompaniesRepository.save(startupDirecIntCompaniesModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO borrowingsRemove(Long id) {

		StartupBorrowingsModel startupBorrowingsModel = startupBorrowingsRepository.findByIdAndActive(id, true);

		if (startupBorrowingsModel != null) {
			startupBorrowingsModel.setActive(false);
			startupBorrowingsModel.setModifiedby(jwtTokenUtil.getUserName());
			startupBorrowingsModel.setModifiedtimestamp(ZonedDateTime.now());
			startupBorrowingsRepository.save(startupBorrowingsModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO insurancePoliciesRemove(Long id) {

		StartupInsurancePoliciesModel startupInsurancePoliciesModel = startupInsurancePoliciesRepository
				.findByIdAndActive(id, true);

		if (startupInsurancePoliciesModel != null) {
			startupInsurancePoliciesModel.setActive(false);
			startupInsurancePoliciesModel.setModifiedby(jwtTokenUtil.getUserName());
			startupInsurancePoliciesModel.setModifiedtimestamp(ZonedDateTime.now());
			startupInsurancePoliciesRepository.save(startupInsurancePoliciesModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO materialAgreementsRemove(Long id) {

		MaterialAgreementsModel materialAgreementsModel = materialAgreementsRepository.findByIdAndActive(id, true);

		if (materialAgreementsModel != null) {
			materialAgreementsModel.setActive(false);
			materialAgreementsModel.setModifiedby(jwtTokenUtil.getUserName());
			materialAgreementsModel.setModifiedtimestamp(ZonedDateTime.now());
			materialAgreementsRepository.save(materialAgreementsModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO intellectualPropertyRemove(Long id) {

		IntellectualPropertyModel intellectualPropertyModel = intellectualPropertyRepository.findByIdAndActive(id,
				true);

		if (intellectualPropertyModel != null) {
			intellectualPropertyModel.setActive(false);
			intellectualPropertyModel.setModifiedby(jwtTokenUtil.getUserName());
			intellectualPropertyModel.setModifiedtimestamp(ZonedDateTime.now());
			intellectualPropertyRepository.save(intellectualPropertyModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO complaintsAndLitigationRemove(Long id) {

		ComplaintsAndLitigationModel complaintsAndLitigation = complaintsAndLitigationRepository.findByIdAndActive(id,
				true);

		if (complaintsAndLitigation != null) {
			complaintsAndLitigation.setActive(false);
			complaintsAndLitigation.setModifiedby(jwtTokenUtil.getUserName());
			complaintsAndLitigation.setModifiedtimestamp(ZonedDateTime.now());
			complaintsAndLitigationRepository.save(complaintsAndLitigation);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO startupLabourLawRemove(Long id) {

		StartupLabourLawModel startupLabourLaw = startupLabourLawRepository.findByIdAndActive(id, true);

		if (startupLabourLaw != null) {
			startupLabourLaw.setActive(false);
			startupLabourLaw.setModifiedby(jwtTokenUtil.getUserName());
			startupLabourLaw.setModifiedtimestamp(ZonedDateTime.now());
			startupLabourLawRepository.save(startupLabourLaw);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO immovablePropertyRemove(Long id) {

		ImmovablePropertyModel immovablePropertyModel = immovablePropertyRepository.findByIdAndActive(id, true);

		if (immovablePropertyModel != null) {
			immovablePropertyModel.setActive(false);
			immovablePropertyModel.setModifiedby(jwtTokenUtil.getUserName());
			immovablePropertyModel.setModifiedtimestamp(ZonedDateTime.now());
			immovablePropertyRepository.save(immovablePropertyModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO startupPolicyRemove(Long id) {

		StartupPolicyModel startupPolicy = startupPolicyRepository.findByIdAndActive(id, true);

		if (startupPolicy != null) {
			startupPolicy.setActive(false);
			startupPolicy.setModifiedby(jwtTokenUtil.getUserName());
			startupPolicy.setModifiedtimestamp(ZonedDateTime.now());
			startupPolicyRepository.save(startupPolicy);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO branchesRemove(Long id) {

		StartupBranchesModel startupBranches = startupBranchesRepository.findByIdAndActive(id, true);

		if (startupBranches != null) {
			startupBranches.setActive(false);
			startupBranches.setModifiedby(jwtTokenUtil.getUserName());
			startupBranches.setModifiedtimestamp(ZonedDateTime.now());
			startupBranchesRepository.save(startupBranches);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO startupShareHoldPatternRemove(Long id) {

		StartupShareHoldingPatternModel startupShareHoldingPatternModel = startupShareHoldingPatternRepository
				.findByIdAndActive(id, true);
		if (startupShareHoldingPatternModel != null) {
			startupShareHoldingPatternModel.setActive(false);
			startupShareHoldingPatternModel.setModifiedby(jwtTokenUtil.getUserName());
			startupShareHoldingPatternModel.setModifiedtimestamp(ZonedDateTime.now());
			startupShareHoldingPatternRepository.save(startupShareHoldingPatternModel);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO startupDirectorsIntCompaniesRemove(Long id) {

		StartupDirectorsIntCompaniesModel startupDirectorsIntCompanies = startupDirectorsIntCompaniesRepository
				.findByIdAndActive(id, true);

		if (startupDirectorsIntCompanies != null) {
			startupDirectorsIntCompanies.setActive(false);
			startupDirectorsIntCompanies.setModifiedby(jwtTokenUtil.getUserName());
			startupDirectorsIntCompanies.setModifiedtimestamp(ZonedDateTime.now());
			startupDirectorsIntCompaniesRepository.save(startupDirectorsIntCompanies);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO remunerationPaidToDirectorsRemove(Long id) {

		RemunerationPaidToDirectorsModel remunerationPaidToDirectors = remunerationDirectorsRepository
				.findByIdAndActive(id, true);

		if (remunerationPaidToDirectors != null) {
			remunerationPaidToDirectors.setActive(false);
			remunerationPaidToDirectors.setModifiedby(jwtTokenUtil.getUserName());
			remunerationPaidToDirectors.setModifiedtimestamp(ZonedDateTime.now());
			remunerationDirectorsRepository.save(remunerationPaidToDirectors);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO relatedPartyTransactionsRemove(Long id) {

		RelatedPartyTransactionsModel relatedPartyTransactions = relatedPartyTransactionsRepository
				.findByIdAndActive(id, true);

		if (relatedPartyTransactions != null) {
			relatedPartyTransactions.setActive(false);
			relatedPartyTransactions.setModifiedby(jwtTokenUtil.getUserName());
			relatedPartyTransactions.setModifiedtimestamp(ZonedDateTime.now());
			relatedPartyTransactionsRepository.save(relatedPartyTransactions);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO detailsOfBorrowingsRemove(Long id) {

		DetailsOfBorrowingsModel detailsOfBorrowings = detailsOfBorrowingsRepository.findByIdAndActive(id, true);

		if (detailsOfBorrowings != null) {
			detailsOfBorrowings.setActive(false);
			detailsOfBorrowings.setModifiedby(jwtTokenUtil.getUserName());
			detailsOfBorrowings.setModifiedtimestamp(ZonedDateTime.now());
			detailsOfBorrowingsRepository.save(detailsOfBorrowings);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseDTO companyInvestmentsOrLoanRemove(Long id) {

		CompanyInvestmentsOrLoanModel companyInvestmentsOrLoan = companyInvestmentsOrLoanRepository
				.findByIdAndActive(id, true);

		if (companyInvestmentsOrLoan != null) {
			companyInvestmentsOrLoan.setActive(false);
			companyInvestmentsOrLoan.setModifiedby(jwtTokenUtil.getUserName());
			companyInvestmentsOrLoan.setModifiedtimestamp(ZonedDateTime.now());
			companyInvestmentsOrLoanRepository.save(companyInvestmentsOrLoan);
		} else {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return response;
	}

	public ResponseEntity<ResponseDTO> clarificationFddSave(ClarificationDetailsDTO clarificationDetailsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupFddModel startupFddModel = startupFddRepository
				.findByFddconfigidAndStartupidAndActive(clarificationDetailsDTO.getId(), userModel.getId(), true);

		ZoneId z = ZoneId.of("Asia/Calcutta");

		ZonedDateTime now1 = ZonedDateTime.now(z);

		boolean resubmit = false;

		if (startupFddModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		} else {
			if (startupFddModel.getSubmittedtime() != null) {
				resubmit = true;
			}
			String existingDocName = startupFddModel.getDocumentName();
			String docName = "";
//			byte[] document = null;
//			String documentName = null;
//			String documentType = null;
			if (clarificationDetailsDTO.getDocument() != null && clarificationDetailsDTO.getDocument().length > 0) {
				if (!Arrays.equals(clarificationDetailsDTO.getDocument(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(clarificationDetailsDTO.getDocument());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (clarificationDetailsDTO.getDocumentName().isEmpty()
							|| !clarificationDetailsDTO.getDocumentName().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = clarificationDetailsDTO.getDocumentName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

//					document = clarificationDetailsDTO.getDocument();
//					documentName = clarificationDetailsDTO.getDocumentName();
//					documentType = fileFormat;

					try {
						docName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");

					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}
					if (docName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (existingDocName != null && !existingDocName.isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(existingDocName, existingDocName, "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + existingDocName);
							}
						}
					}
				} else {
					docName = existingDocName;
				}
			}
			startupFddModel.setDocumentName(docName);
			startupFddModel.setResponse(clarificationDetailsDTO.getResponse());
			startupFddModel.setStatus(clarificationDetailsDTO.getStatus());
			startupFddModel.setModifiedby(jwtTokenUtil.getUserName());
			startupFddModel.setModifiedtimestamp(now1);
			startupFddModel.setSubmittedtime(now1);
			startupFddModel = startupFddRepository.save(startupFddModel);

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.getByActiveAndStartupidAndFundContains(true, startupFddModel.getStartupid(), "scst");

			if (startupPartnerModel != null) {
				UserModel bddUserModel = userRepository.findByUsernameAndActive(startupFddModel.getCreatedby(), true);

				StartupStatusHistoryDetailsModel startupStatusHistoryDetails = startupStatusHistoryDetailsRepository
						.getByActiveAndStartupIdAndStatusAndClarificationAndParentIdAndType(true,
								startupFddModel.getStartupid(), startupPartnerModel.getSelected(), true,
								bddUserModel.getId(), false, startupFddModel.getId(), "FDD");

				if (startupStatusHistoryDetails != null) {

					startupStatusHistoryDetails.setResponded(true);
					startupStatusHistoryDetails.setRespondedby(bddUserModel.getUsername());
					startupStatusHistoryDetails.setRespondedtime(now1);
					startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
				}
			}

			// TODO Send Email to Corporate
//			UserModel userModelForFDD = userRepository
//					.findByIdAndActive(clarificationDetailsDTO.getPartnerorInvestorId(), true);

			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			HashMap<String, String> hashmap = new HashMap<>();
			if (startupApplicationModel != null) {
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("startupname", userModel.getName());
//				emailUtilV2.sendEmail(userModelForBdd.getEmail(), hashmap, "", "scst");
				List<String> teamEmails = userRepository.getEmailListByRole(true, 10);
//				if (teamEmails != null && teamEmails.size() > 0) {
//					emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
//				}

				LinkedHashMap<String, byte[]> pdfHash = new LinkedHashMap<String, byte[]>();
				if (clarificationDetailsDTO.getDocumentName() != null
						&& !clarificationDetailsDTO.getDocumentName().isEmpty()) {
					if (startupFddModel.getDocumentName() != null && !startupFddModel.getDocumentName().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddModel.getDocumentName(), "profile");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = startupFddModel.getDocumentName();
							pdfHash.put(fileName, fileBytes);
						}
					}
				}
				if (resubmit) {
					if (pdfHash != null && !pdfHash.isEmpty()) {
						for (String email : teamEmails) {
							emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash, "ADDITIONALINFO_REQUESTED_TEAM",
									"scst");
						}
					} else {
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "ADDITIONALINFO_REQUESTED_TEAM", "scst");
					}

				} else {
					if (pdfHash != null && !pdfHash.isEmpty()) {
						for (String email : teamEmails) {
							emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash, "CLARIFICATION_SUBMITTED_TEAM",
									"scst");
						}
					} else {
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
					}
				}
			}
//			emailUtil.sendClarificationAndResponse("Corporate", userModel.getId(), userModelForBdd.getName(),
//					userModelForBdd.getEmail(), userModel.getName(), clarificationDetailsDTO.getResponse(), document,
//					documentName, documentType);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> clarificationLddSave(ClarificationDetailsDTO clarificationDetailsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupLddModel startupLddModel = startupLddRepository
				.findByLddconfigidAndStartupidAndActive(clarificationDetailsDTO.getId(), userModel.getId(), true);
		boolean resubmit = false;
		if (startupLddModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		} else {
			if (startupLddModel.getSubmittedtime() != null) {
				resubmit = true;
			}
			String existingDocName = startupLddModel.getDocumentName();
			String docName = "";
//			byte[] document = null;
//			String documentName = null;
//			String documentType = null;
			if (clarificationDetailsDTO.getDocument() != null && clarificationDetailsDTO.getDocument().length > 0) {
				if (!Arrays.equals(clarificationDetailsDTO.getDocument(), "something".getBytes())) {
					ByteArrayInputStream targetStream = new ByteArrayInputStream(clarificationDetailsDTO.getDocument());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (clarificationDetailsDTO.getDocumentName().isEmpty()
							|| !clarificationDetailsDTO.getDocumentName().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = clarificationDetailsDTO.getDocumentName();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];
					String fileFormat = fileArray[1];

//					document = clarificationDetailsDTO.getDocument();
//					documentName = clarificationDetailsDTO.getDocumentName();
//					documentType = fileFormat;

					try {
						docName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");

					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}
					if (docName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					} else {
						if (existingDocName != null && !existingDocName.isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(existingDocName, existingDocName, "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: " + existingDocName);
							}
						}
					}
				} else {
					docName = existingDocName;
				}
			}
			startupLddModel.setDocumentName(docName);
			startupLddModel.setResponse(clarificationDetailsDTO.getResponse());
			startupLddModel.setStatus(clarificationDetailsDTO.getStatus());
			startupLddModel.setModifiedby(jwtTokenUtil.getUserName());
			startupLddModel.setModifiedtimestamp(ZonedDateTime.now());
			startupLddModel.setSubmittedtime(ZonedDateTime.now());
			startupLddModel = startupLddRepository.save(startupLddModel);

			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.getByActiveAndStartupidAndFundContains(true, startupLddModel.getStartupid(), "scst");

			if (startupPartnerModel != null) {
				UserModel bddUserModel = userRepository.findByUsernameAndActive(startupLddModel.getCreatedby(), true);

				StartupStatusHistoryDetailsModel startupStatusHistoryDetails = startupStatusHistoryDetailsRepository
						.getByActiveAndStartupIdAndStatusAndClarificationAndParentIdAndType(true,
								startupLddModel.getStartupid(), startupPartnerModel.getSelected(), true,
								bddUserModel.getId(), false, startupLddModel.getId(), "LDD");

				if (startupStatusHistoryDetails != null) {

					startupStatusHistoryDetails.setResponded(true);
					startupStatusHistoryDetails.setRespondedby(bddUserModel.getUsername());
					startupStatusHistoryDetails.setRespondedtime(ZonedDateTime.now());
					startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
				}
			}

			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			HashMap<String, String> hashmap = new HashMap<>();
			LinkedHashMap<String, byte[]> pdfHash = new LinkedHashMap<String, byte[]>();
			if (clarificationDetailsDTO.getDocumentName() != null
					&& !clarificationDetailsDTO.getDocumentName().isEmpty()) {
				if (startupLddModel.getDocumentName() != null && !startupLddModel.getDocumentName().isEmpty()) {
					byte[] fileBytes = null;
					try {
						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(startupLddModel.getDocumentName(),
								"profile");
					} catch (IOException e) {
						e.getMessage();
					}
					if (fileBytes != null) {
						String fileName = startupLddModel.getDocumentName();
						pdfHash.put(fileName, fileBytes);
					}
				}
			}

			if (startupApplicationModel != null) {
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("startupname", userModel.getName());
//				emailUtilV2.sendEmail(userModelForBdd.getEmail(), hashmap, "", "scst");
				List<String> teamEmails = userRepository.getEmailListByRole(true, 14);
//				if (teamEmails != null && teamEmails.size() > 0) {
//					emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
//				}
				if (resubmit) {
					if (pdfHash != null && !pdfHash.isEmpty()) {
						for (String email : teamEmails) {
							emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash, "ADDITIONALINFO_REQUESTED_TEAM",
									"scst");
						}
					} else {
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "ADDITIONALINFO_REQUESTED_TEAM", "scst");
					}

				} else {
					if (pdfHash != null && !pdfHash.isEmpty()) {
						for (String email : teamEmails) {
							emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash, "CLARIFICATION_SUBMITTED_TEAM",
									"scst");
						}
					} else {
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
					}
				}
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Saved Successfully");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);

	}

	public ResponseEntity<ResponseDTO> scstUsersRoundAndStatusUpdate(StartupUpdateDTO startupUpdateDTO) {

		StartupStatusHistoryDetailsModel startupStatusHistoryDetails = new StartupStatusHistoryDetailsModel();
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");

		String userName = jwtTokenUtil.getUserName();
		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime zonedDateTime = ZonedDateTime.now(z);
		if ((startupUpdateDTO.getStartupId() != null && startupUpdateDTO.getStartupId().size() > 0)
				&& startupUpdateDTO.getStatus() > 0) {

			for (long startupId : startupUpdateDTO.getStartupId()) {

				UserModel userModel = userRepository.findByIdAndActive(startupId, true);
				if (userModel != null) {

					StartupApplicationModel startupApplicationModel = startupApplicationRepository
							.findByUseridAndActive(startupId, true);
					if (startupApplicationModel == null) {
						throw new TanfundException(ErrorEnum.INVALID_ID);
					}
					startupApplicationModel.setSuperedit(false);
					long parentHubUserId = 0;
					PartnerHubMappingModel partnerHubMappingModel = partnerHubMappingRespository
							.findByDistrictAndActive(startupApplicationModel.getCity(), true);
					UserModel hub = userRepository.findByIdAndActive(partnerHubMappingModel.getUserid(), true);

					parentHubUserId = hub.getId();

					StartupPartnerModel startupPartnerModel = null;
					if (partnerHubMappingModel != null) {
						startupPartnerModel = startupPartnerRepository.findByPartnerorinvestoridAndStartupidAndActive(
								partnerHubMappingModel.getUserid(), startupId, true);
						if (startupPartnerModel != null
								&& startupPartnerModel.getSelected() > startupUpdateDTO.getStatus()
								&& startupPartnerModel.getSelected() != 30 && startupPartnerModel.getSelected() != 29
								&& startupPartnerModel.getSelected() != 28) {
							throw new TanfundException(ErrorEnum.STATUS_CANNOT_UPDATED);
						} else if (startupPartnerModel.getSelected() == 30 && startupPartnerModel.getSelected() == 29) {
							if (startupUpdateDTO.getStatus() < 15 || startupUpdateDTO.getStatus() == 28) {
								throw new TanfundException(ErrorEnum.STATUS_CANNOT_UPDATED);
							}
						} else if (startupPartnerModel.getSelected() == 28) {
							if (startupUpdateDTO.getStatus() < 3) {
								throw new TanfundException(ErrorEnum.STATUS_CANNOT_UPDATED);
							}
						}

						startupPartnerModel.setManuallyupdated(true);
						startupPartnerModel.setRound(2);
						startupPartnerModel.setModifiedby(userName);
						startupPartnerModel.setModifiedtimestamp(zonedDateTime);
						startupPartnerRepository.save(startupPartnerModel);
					}
					StartupStatusHistoryModel startupStatusHistory = StartupStatusHistoryModel.builder()
							.startupId(startupId).active(true).createdby(userName).createdtime(zonedDateTime).build();
					if (startupUpdateDTO.getStatus() < 3) {
						Map<String, Integer> result = startupPartnerRepository
								.updateRoundAndSelectedUsingActiveAcndStartupid(2, startupUpdateDTO.getStatus(), true,
										startupId, "scst");
						if (result.size() > 0) {
							startupStatusHistory.setFromStatus(result.get("existingselected"));
							startupStatusHistory.setToStatus(result.get("updatedselected"));

							startupStatusHistoryDetails.setCreatedby(userName);
							startupStatusHistoryDetails.setCreatedtime(zonedDateTime);
						}

					} else if (startupUpdateDTO.getStatus() > 2) {
						Map<String, Integer> result = startupPartnerRepository
								.updateRoundAndSelectedUsingActiveAcndStartupid(2, startupUpdateDTO.getStatus(), true,
										startupId, "scst");
						if (result.size() > 0) {
							startupStatusHistory.setFromStatus(result.get("existingselected"));
							startupStatusHistory.setToStatus(result.get("updatedselected"));

							startupStatusHistoryDetails.setCreatedby(userName);
							startupStatusHistoryDetails.setCreatedtime(ZonedDateTime.now());
						}
					}
					if (startupApplicationModel != null) {
						if (startupUpdateDTO.getStatus() == 3 || startupUpdateDTO.getStatus() == 7
								|| startupUpdateDTO.getStatus() == 16 || startupUpdateDTO.getStatus() == 20
								|| startupUpdateDTO.getStatus() == 26) {

							if (startupApplicationModel != null) {
								startupApplicationModel.setEdit(true);
								startupApplicationModel.setModifiedby(jwtTokenUtil.getUserName());
								startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
							}
						} else {
							startupApplicationModel.setEdit(false);
						}
						startupApplicationRepository.save(startupApplicationModel);

//				StartupPartnerModel startupPartnerModel = startupPartnerRepository
//						.findByActiveAndStartupidAndPartnerorinvestorid(true, startupId, hub.getId());

//				PartnerHubParentMappingModel partnerHubParentMappingModel = partnerHubParentMappingRespository
//						.findByPartnerhubmappingidAndDistrictAndActive(partnerHubMappingModel.getId(),
//								startupPartnerModel.getDistrict(), true);
						if (startupPartnerModel != null && startupUpdateDTO.getStatus() == 1) {
							List<StartupPanelRoundModel> startupPanelRoundModelList = startupPanelRoundRepository
									.findByStartupidAndActive(startupId, true);
							if (startupPanelRoundModelList != null && startupPanelRoundModelList.size() > 0) {
								for (StartupPanelRoundModel startupPanelRoundModel : startupPanelRoundModelList) {
									startupPanelRoundModel.setCompleted(true);
									startupPanelRoundModel.setStatus(1);
									startupPanelRoundModel.setModifiedby(jwtTokenUtil.getUserName());
									startupPanelRoundModel.setModifiedtimestamp(ZonedDateTime.now());
									startupPanelRoundModel = startupPanelRoundRepository.save(startupPanelRoundModel);
								}

								List<PartnerJuryModel> partnerJuryModelList = partnerJuryRepository
										.findByPartnerorinvestoridAndActive(hub.getId(), true);

								if (partnerJuryModelList != null && partnerJuryModelList.size() > 0) {
									List<PanelRoundsModel> panelRoundsModelList = panelRoundsRepository
											.findByPartneridAndActiveOrderById(parentHubUserId, true);
									int completedRounds = 0;
									for (PanelRoundsModel panelRoundsModel : panelRoundsModelList) {
										completedRounds = completedRounds + startupPanelRoundRepository
												.getCompletedRoundCount1(true, startupId, panelRoundsModel.getId());
									}
									Long panelRoundsModelId = panelRoundsRepository.getNextPanelRound(true,
											parentHubUserId, completedRounds);
									if (panelRoundsModelId != null) {
										StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
												.findByStartupidAndPanelroundsidAndActive(startupId, panelRoundsModelId,
														true);

										if (startupUpdateDTO.getStatus() > 2 && startupPanelRoundModel == null) {
											startupPanelRoundModel = StartupPanelRoundModel.builder().active(true)
													.avgscore(0).completed(true).status(1)
													.createdby(startupPartnerModel.getPartnername())
													.createdtimestamp(ZonedDateTime.now())
													.panelroundsid(panelRoundsModelId).startupid(startupId).build();
											startupPanelRoundModel = startupPanelRoundRepository
													.save(startupPanelRoundModel);
										} else if (startupPanelRoundModel == null && startupUpdateDTO.getStatus() < 3) {
											startupPanelRoundModel = StartupPanelRoundModel.builder().active(true)
													.avgscore(0).completed(false)
													.createdby(startupPartnerModel.getPartnername())
													.createdtimestamp(ZonedDateTime.now())
													.panelroundsid(panelRoundsModelId).startupid(startupId).build();
											startupPanelRoundModel = startupPanelRoundRepository
													.save(startupPanelRoundModel);
										} else if (startupPanelRoundModel != null) {
											startupPanelRoundModel.setCompleted(true);
											startupPanelRoundModel.setStatus(1);
											startupPanelRoundModel.setModifiedby(jwtTokenUtil.getUserName());
											startupPanelRoundModel.setModifiedtimestamp(ZonedDateTime.now());
											startupPanelRoundModel = startupPanelRoundRepository
													.save(startupPanelRoundModel);

										}

										for (PartnerJuryModel partnerJuryModel : partnerJuryModelList) {

											StartupJuryModel startupJuryModel = startupJuryRepository
													.findByStartupidAndPartneridAndJuryidAndActive(startupId,
															parentHubUserId, partnerJuryModel.getJuryid(), true);
											if (startupJuryModel == null) {
												startupJuryModel = StartupJuryModel.builder()
														.createdby(startupPartnerModel.getStartupname())
														.createdtimestamp(ZonedDateTime.now()).active(true).edit(true)
														.mentorthestartup(0).recommend(0)
														.juryid(partnerJuryModel.getJuryid())
														.juryname(partnerJuryModel.getJuryname())
														.partnerid(parentHubUserId)
														.partnername(userRepository.getName(parentHubUserId, true))
														.startupid(startupId)
														.startupname(startupPartnerModel.getStartupname()).build();
												startupJuryModel = startupJuryRepository.save(startupJuryModel);
												activityUtil.StartupJuryActivitySave(startupJuryModel);
											}

											List<PanelRoundQuestionsModel> panelRoundQuestionsModelList = panelRoundQuestionsRepository
													.findByPanelroundsidAndActive(panelRoundsModelId, true);
											if (panelRoundQuestionsModelList != null
													&& panelRoundQuestionsModelList.size() > 0) {
												for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

													StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel = startupPanelRoundQuestionsRepository
															.findByStartupidAndPanelroundquestionsidAndActive(startupId,
																	panelRoundQuestionsModel.getId(), true);
													if (startupPanelRoundQuestionsModel == null) {
														startupPanelRoundQuestionsModel = StartupPanelRoundQuestionsModel
																.builder().active(true)
																.createdby(jwtTokenUtil.getUserName())
																.createdtimestamp(ZonedDateTime.now())
																.startupid(startupId)
																.panelroundquestionsid(panelRoundQuestionsModel.getId())
																.build();
														startupPanelRoundQuestionsRepository
																.save(startupPanelRoundQuestionsModel);
													}

												}
											}

											PanelRoundJuryModel panelRoundJuryModel = panelRoundJuryRepository
													.findByJuryidAndPanelroundsidAndActive(partnerJuryModel.getJuryid(),
															panelRoundsModelId, true);

											if (panelRoundJuryModel != null) {
												StartupPanelRoundJuryModel startupPanelRoundJuryModel = startupPanelRoundJuryRepository
														.findByPanelroundjuryidAndStartupidAndActive(
																panelRoundJuryModel.getId(), startupId, true);

												if (startupPanelRoundJuryModel == null) {
													startupPanelRoundJuryModel = StartupPanelRoundJuryModel.builder()
															.active(true)
															.createdby(startupPartnerModel.getStartupname())
															.createdtimestamp(ZonedDateTime.now()).startupid(startupId)
															.panelroundjuryid(panelRoundJuryModel.getId())
															.questionsavgscore(0).build();
													startupPanelRoundJuryModel = startupPanelRoundJuryRepository
															.save(startupPanelRoundJuryModel);
													activityUtil.startupPanelRoundJuryActivitySave(
															startupPanelRoundJuryModel);
												}

												if (panelRoundQuestionsModelList != null
														&& panelRoundQuestionsModelList.size() > 0) {
													for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {
														PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel = panelRoundQuestionsJuryRepository
																.findByPanelroundquestionsidAndPanelroundjuryidAndActive(
																		panelRoundQuestionsModel.getId(),
																		panelRoundJuryModel.getId(), true);
														if (panelRoundQuestionsJuryModel != null) {
															StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
																	.findByPanelroundquestionsjuryidAndStartupidAndActive(
																			panelRoundQuestionsJuryModel.getId(),
																			startupId, true);
															if (startupPanelRoundQuestionsJuryModel == null) {
																startupPanelRoundQuestionsJuryModel = StartupPanelRoundQuestionsJuryModel
																		.builder().active(true)
																		.createdby(startupPartnerModel.getStartupname())
																		.createdtimestamp(ZonedDateTime.now())
																		.startupid(startupId)
																		.panelroundquestionsjuryid(
																				panelRoundQuestionsJuryModel.getId())
																		.score(0).build();
																startupPanelRoundQuestionsJuryModel = startupPanelRoundQuestionsJuryRepository
																		.save(startupPanelRoundQuestionsJuryModel);
																activityUtil.startupPanelRoundQuestionsJuryActivitySave(
																		startupPanelRoundQuestionsJuryModel);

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

//				}
					}

					if (startupStatusHistory.getFromStatus() != startupStatusHistory.getToStatus()) {
						startupStatusHistoryRepository.save(startupStatusHistory);
					}
				} else {
					logger.error("Invalid StartupId :: " + startupId);
				}
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		response.setResponseStatus("Updated Successfully");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupApplicationDTO> pitchdeckUrlGet(long startupid) {
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		StartupApplicationDTO startupApplicationDTO = new StartupApplicationDTO();
		if (startupApplicationModel != null && startupApplicationModel.getPitchdeckname() != null
				&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

			String fileName = startupApplicationModel.getPitchdeckname();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				startupApplicationDTO.setPitchDeckName(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<StartupApplicationDTO>(startupApplicationDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupApplicationDTO> tanseedPitchdeckUrlGet(long startupid) {
		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(startupid, true);
		StartupApplicationDTO startupApplicationDTO = new StartupApplicationDTO();
		if (startupApplicationModel != null && startupApplicationModel.getPitchdeckname() != null
				&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

			String fileName = startupApplicationModel.getPitchdeckname();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				startupApplicationDTO.setPitchDeckName(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<StartupApplicationDTO>(startupApplicationDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteLeaseRentalAgreement(long id) {

//		LeaseRentalAgreementsModel leaseRentalAgreementsModel = leaseRentalAgreementsRepository.findByIdAndActive(id,
//				true);
//		if (leaseRentalAgreementsModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		LeaseRentalAgreementsModel leaseRentalAgreementsModel = Optional
				.ofNullable(leaseRentalAgreementsRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		leaseRentalAgreementsModel.setActive(false);
		leaseRentalAgreementsModel.setModifiedby(jwtTokenUtil.getUserName());
		leaseRentalAgreementsModel.setModifiedtimestamp(ZonedDateTime.now());
		leaseRentalAgreementsRepository.save(leaseRentalAgreementsModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteBusinessSpecificLicense(long id) {

//		BusinessSpecificLicenseModel businessSpecificLicenseModel = businessSpecificLicenseRepository
//				.findByIdAndActive(id, true);
//		if (businessSpecificLicenseModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		BusinessSpecificLicenseModel businessSpecificLicenseModel = Optional
				.ofNullable(businessSpecificLicenseRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		businessSpecificLicenseModel.setActive(false);
		businessSpecificLicenseModel.setModifiedby(jwtTokenUtil.getUserName());
		businessSpecificLicenseModel.setModifiedtimestamp(ZonedDateTime.now());
		businessSpecificLicenseRepository.save(businessSpecificLicenseModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteCompanyInsurancePolicy(long id) {

//		CompanyInsurancePolicyModel companyInsurancePolicyModel = companyInsurancePolicyRespository
//				.findByIdAndActive(id, true);
//		if (companyInsurancePolicyModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		CompanyInsurancePolicyModel companyInsurancePolicyModel = Optional
				.ofNullable(companyInsurancePolicyRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		companyInsurancePolicyModel.setActive(false);
		companyInsurancePolicyModel.setModifiedby(jwtTokenUtil.getUserName());
		companyInsurancePolicyModel.setModifiedtimestamp(ZonedDateTime.now());
		companyInsurancePolicyRepository.save(companyInsurancePolicyModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteAnnualFilingsLast3Years(long id) {

//		AnnualFilingsLast3YearsModel annualFilingsLast3YearsModel = annualFilingsLast3YearsRepository
//				.findByIdAndActive(id, true);
//		if (annualFilingsLast3YearsModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		AnnualFilingsLast3YearsModel annualFilingsLast3YearsModel = Optional
				.ofNullable(annualFilingsLast3YearsRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		annualFilingsLast3YearsModel.setActive(false);
		annualFilingsLast3YearsModel.setModifiedby(jwtTokenUtil.getUserName());
		annualFilingsLast3YearsModel.setModifiedtimestamp(ZonedDateTime.now());
		annualFilingsLast3YearsRepository.save(annualFilingsLast3YearsModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteExistingAuditorAppointments(long id) {

//		ExistingAuditorAppointmentModel existingAuditorAppointmentModel = existingAuditorAppointmentRepository
//				.findByIdAndActive(id, true);
//		if (existingAuditorAppointmentModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		ExistingAuditorAppointmentModel existingAuditorAppointmentModel = Optional
				.ofNullable(existingAuditorAppointmentRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		existingAuditorAppointmentModel.setActive(false);
		existingAuditorAppointmentModel.setModifiedby(jwtTokenUtil.getUserName());
		existingAuditorAppointmentModel.setModifiedtimestamp(ZonedDateTime.now());
		existingAuditorAppointmentRepository.save(existingAuditorAppointmentModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteCompanyBoardMeeting(long id) {

//		CompanyMeetingsModel companyMeetingsModel = companyMeetingsRepository.findByIdAndActive(id, true);
//		if (companyMeetingsModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		CompanyMeetingsModel companyMeetingsModel = Optional
				.ofNullable(companyMeetingsRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		companyMeetingsModel.setActive(false);
		companyMeetingsModel.setModifiedby(jwtTokenUtil.getUserName());
		companyMeetingsModel.setModifiedtimestamp(ZonedDateTime.now());
		companyMeetingsRepository.save(companyMeetingsModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteCompanyRocFiled(long id) {

//		CompanyRocFiledModel companyRocFiledModel = companyRocFiledRepository.findByIdAndActive(id, true);
//		if (companyRocFiledModel == null) {
//			throw new TanfundException(ErrorEnum.INVALID_ID);
//		}

		CompanyRocFiledModel companyRocFiledModel = Optional
				.ofNullable(companyRocFiledRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		companyRocFiledModel.setActive(false);
		companyRocFiledModel.setModifiedby(jwtTokenUtil.getUserName());
		companyRocFiledModel.setModifiedtimestamp(ZonedDateTime.now());
		companyRocFiledRepository.save(companyRocFiledModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> deleteCompanyStatutoryRegisters(long id) {

		CompanyStatutoryRegisterModel companyStatutoryRegister = Optional
				.ofNullable(companyStatutoryRegisterRepository.findByIdAndActive(id, true))
				.orElseThrow(() -> new TanfundException(ErrorEnum.INVALID_ID));

		companyStatutoryRegister.setActive(false);
		companyStatutoryRegister.setModifiedby(jwtTokenUtil.getUserName());
		companyStatutoryRegister.setModifiedtimestamp(ZonedDateTime.now());

		companyStatutoryRegisterRepository.save(companyStatutoryRegister);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}
	
	public ResponseEntity<StartupSCSTProgressStatusDTO> getProgressStatus(long id) {

		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByFundAndStartupidAndActive("scst", id,
				true);
		int status = startupPartnerModel.getSelected();
		int progressStatus = 0;
		if (status == 0 || status == 2) {
			progressStatus = 1;
		} else if (status == 1) {
			progressStatus = 2;
		} else if (status == 3 || status == 4 || status == 5 || status == 6 || status == 28) {
			progressStatus = 3;
		} else if (status == 7 || status == 8 || status == 9 || status == 10 || status == 12) {
			progressStatus = 4;
		} else if (status == 11 || status == 13 || status == 14 || status == 15 || status == 29 || status == 30) {
			progressStatus = 5;
		} else if (status == 16 || status == 17 || status == 18 || status == 19 || status == 20 || status == 21
				|| status == 22 || status == 23 || status == 24 || status == 25 || status == 26 || status == 27
				|| status == 31 || status == 32) {
			progressStatus = 6;
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		StartupSCSTProgressStatusDTO startupSCSTProgressStatusDTO = StartupSCSTProgressStatusDTO.builder()
				.submittedDate(startupPartnerModel.getCreatedtimestamp().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:SS"))).assignedHub(startupPartnerModel.getPartnername()).startupName(startupPartnerModel.getStartupname()).progressStatus(progressStatus).response(responseDTO).build();
		return new ResponseEntity<StartupSCSTProgressStatusDTO>(startupSCSTProgressStatusDTO, HttpStatus.OK);
	}

}