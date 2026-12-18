package com.startuptn.tanfund.util;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanActivityModel;
import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanModel;
import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationActivityModel;
import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationModel;
import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsActivityModel;
import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsModel;
import com.startuptn.tanfund.entitymodel.ImmovablePropertyActivityModel;
import com.startuptn.tanfund.entitymodel.ImmovablePropertyModel;
import com.startuptn.tanfund.entitymodel.IntellectualPropertyActivityModel;
import com.startuptn.tanfund.entitymodel.IntellectualPropertyModel;
import com.startuptn.tanfund.entitymodel.MaterialAgreementsActivityModel;
import com.startuptn.tanfund.entitymodel.MaterialAgreementsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryActivityModel;
import com.startuptn.tanfund.entitymodel.PanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsActivityModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsJuryActivityModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.PanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsActivityModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsModel;
import com.startuptn.tanfund.entitymodel.RelatedPartyTransactionsActivityModel;
import com.startuptn.tanfund.entitymodel.RelatedPartyTransactionsModel;
import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsActivityModel;
import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsModel;
import com.startuptn.tanfund.entitymodel.StartupAdvisoriesActivityModel;
import com.startuptn.tanfund.entitymodel.StartupAdvisoriesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationActivityModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBorrowingsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupBorrowingsModel;
import com.startuptn.tanfund.entitymodel.StartupBranchesActivityModel;
import com.startuptn.tanfund.entitymodel.StartupBranchesModel;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerActivityModel;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerModel;
import com.startuptn.tanfund.entitymodel.StartupCompetitorsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialActivityModel;
import com.startuptn.tanfund.entitymodel.StartupCustomerTestimonialModel;
import com.startuptn.tanfund.entitymodel.StartupDinDetailsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupDinDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupDirecIntCompaniesActivityModel;
import com.startuptn.tanfund.entitymodel.StartupDirecIntCompaniesModel;
import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesActivityModel;
import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersActivityModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundDetailsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupFundDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryActivityModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupFundUtilizationActivityModel;
import com.startuptn.tanfund.entitymodel.StartupFundUtilizationModel;
import com.startuptn.tanfund.entitymodel.StartupFundingProgramsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupFundingProgramsModel;
import com.startuptn.tanfund.entitymodel.StartupInsurancePoliciesActivityModel;
import com.startuptn.tanfund.entitymodel.StartupInsurancePoliciesModel;
import com.startuptn.tanfund.entitymodel.StartupJuryActivityModel;
import com.startuptn.tanfund.entitymodel.StartupJuryModel;
import com.startuptn.tanfund.entitymodel.StartupLabourLawActivityModel;
import com.startuptn.tanfund.entitymodel.StartupLabourLawModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationChartActivityModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationChartModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportActivityModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundActivityModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryActivityModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryActivityModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsJuryModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundQuestionsModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.StartupPolicyActivityModel;
import com.startuptn.tanfund.entitymodel.StartupPolicyModel;
import com.startuptn.tanfund.entitymodel.StartupProductsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupProductsModel;
import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternActivityModel;
import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryActivityModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupTractionsActivityModel;
import com.startuptn.tanfund.entitymodel.StartupTractionsModel;
import com.startuptn.tanfund.entitymodel.StartupteamDetailsActivityModel;
import com.startuptn.tanfund.entitymodel.UserProfileActivityModel;
import com.startuptn.tanfund.entitymodel.UserProfileModel;
import com.startuptn.tanfund.entitymodel.UsersMeetingActivityModel;
import com.startuptn.tanfund.entitymodel.UsersMeetingModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsActivityModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.repository.CompanyInvestmentsOrLoanActivityRepository;
import com.startuptn.tanfund.repository.ComplaintsAndLitigationActivityRepository;
import com.startuptn.tanfund.repository.DetailsOfBorrowingsActivityRepository;
import com.startuptn.tanfund.repository.ImmovablePropertyActivityRepository;
import com.startuptn.tanfund.repository.IntellectualPropertyActivityRepository;
import com.startuptn.tanfund.repository.MaterialAgreementsActivityRepository;
import com.startuptn.tanfund.repository.PanelRoundJuryActivityRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsActivityRepository;
import com.startuptn.tanfund.repository.PanelRoundQuestionsJuryActivityRepository;
import com.startuptn.tanfund.repository.PanelRoundsActivityRepository;
import com.startuptn.tanfund.repository.RelatedPartyTransactionsActivityRepository;
import com.startuptn.tanfund.repository.RemunerationPaidToDirectorsActivityRepository;
import com.startuptn.tanfund.repository.StartupAdvisoriesActivityRepository;
import com.startuptn.tanfund.repository.StartupApplicationActivityRepository;
import com.startuptn.tanfund.repository.StartupBorrowingsActivityRepository;
import com.startuptn.tanfund.repository.StartupBranchesActivityRepository;
import com.startuptn.tanfund.repository.StartupBusinessCustomerActivityRepository;
import com.startuptn.tanfund.repository.StartupCompetitorsActivityRepository;
import com.startuptn.tanfund.repository.StartupCustomerTestimonialActivityRepository;
import com.startuptn.tanfund.repository.StartupDinDetailsActivityRepository;
import com.startuptn.tanfund.repository.StartupDirecIntCompaniesActivityRepository;
import com.startuptn.tanfund.repository.StartupDirectorsIntCompaniesActivityRepository;
import com.startuptn.tanfund.repository.StartupDocumentsActivityRepository;
import com.startuptn.tanfund.repository.StartupFddDetailsActivityRepository;
import com.startuptn.tanfund.repository.StartupFoundersActivityRepository;
import com.startuptn.tanfund.repository.StartupFundDetailsActivityRepository;
import com.startuptn.tanfund.repository.StartupFundHistoryActivityRepository;
import com.startuptn.tanfund.repository.StartupFundUtilizationActivityRepository;
import com.startuptn.tanfund.repository.StartupFundingProgramsActivityRepository;
import com.startuptn.tanfund.repository.StartupInsurancePoliciesActivityRepository;
import com.startuptn.tanfund.repository.StartupJuryActivityRepository;
import com.startuptn.tanfund.repository.StartupLabourLawActivityRepository;
import com.startuptn.tanfund.repository.StartupLddDetailsActivityRepository;
import com.startuptn.tanfund.repository.StartupMarketCompetitorsActivityRepository;
import com.startuptn.tanfund.repository.StartupOrganizationChartActivityRepository;
import com.startuptn.tanfund.repository.StartupOrganizationalSupportActivityRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundActivityRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryActivityRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsActivityRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsJuryActivityRepository;
import com.startuptn.tanfund.repository.StartupPatentsActivityRepository;
import com.startuptn.tanfund.repository.StartupPolicyActivityRepository;
import com.startuptn.tanfund.repository.StartupProductsActivityRepository;
import com.startuptn.tanfund.repository.StartupShareHoldingPatternActivityRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryActivityRepository;
import com.startuptn.tanfund.repository.StartupTractionsActivityRepository;
import com.startuptn.tanfund.repository.StartupteamDetailsActivityRepository;
import com.startuptn.tanfund.repository.UserProfileActivityRepository;
import com.startuptn.tanfund.repository.UsersMeetingActivityRepository;

@Service
@EnableAsync
public class ActivityUtil {

	@Autowired
	private StartupAdvisoriesActivityRepository startupAdvisoriesActivityRepository;

	@Autowired
	private StartupApplicationActivityRepository startupApplicationActivityRepository;

	@Autowired
	private StartupCustomerTestimonialActivityRepository startupCustomerTestimonialActivityRepository;

	@Autowired
	private StartupFoundersActivityRepository startupFoundersActivityRepository;

	@Autowired
	private StartupFundDetailsActivityRepository startupFundDetailsActivityRepository;

	@Autowired
	private StartupProductsActivityRepository startupProductsActivityRepository;

	@Autowired
	private StartupTractionsActivityRepository startupTractionsActivityRepository;

	@Autowired
	private StartupFundHistoryActivityRepository startupFundHistoryActivityRepository;

	@Autowired
	private StartupFundingProgramsActivityRepository startupFundingProgramsActivityRepository;

	@Autowired
	private StartupOrganizationalSupportActivityRepository startupOrganizationalSupportActivityRepository;

	@Autowired
	private UsersMeetingActivityRepository usersMeetingActivityRepository;

	@Autowired
	private StartupPatentsActivityRepository startupPatentsActivityRepository;

	@Autowired
	private StartupMarketCompetitorsActivityRepository startupMarketCompetitorsActivityRepository;

	@Autowired
	private StartupFundUtilizationActivityRepository startupFundUtilizationActivityRepository;

//	@Autowired
//	private StartupFundRecievedActivityRepository startupFundRecievedActivityRepository;

	@Autowired
	private StartupCompetitorsActivityRepository startupCompetitorsActivityRepository;

	@Autowired
	private UserProfileActivityRepository userProfileActivityRepository;

	@Autowired
	private StartupBorrowingsActivityRepository startupBorrowingsActivityRepository;

	@Autowired
	private StartupBranchesActivityRepository startupBranchesActivityRepository;

	@Autowired
	private StartupBusinessCustomerActivityRepository startupBusinessCustomerActivityRepository;

	@Autowired
	private StartupDinDetailsActivityRepository startupDinDetailsActivityRepository;

	@Autowired
	private StartupDocumentsActivityRepository startupDocumentsActivityRepository;

	@Autowired
	private StartupDirectorsIntCompaniesActivityRepository startupDirectorsIntCompaniesActivityRepository;

	@Autowired
	private StartupDirecIntCompaniesActivityRepository startupDirecIntCompaniesActivityRepository;

	@Autowired
	private StartupteamDetailsActivityRepository startupteamDetailsActivityRepository;

	@Autowired
	private StartupFddDetailsActivityRepository startupFddDetailsActivityRepository;

	@Autowired
	private StartupInsurancePoliciesActivityRepository startupInsurancePoliciesActivityRepository;

	@Autowired
	private StartupLabourLawActivityRepository startupLabourLawActivityRepository;

	@Autowired
	private StartupLddDetailsActivityRepository startupLddDetailsActivityRepository;

	@Autowired
	private StartupShareHoldingPatternActivityRepository startupShareHoldingPatternActivityRepository;

	@Autowired
	private StartupStatusHistoryActivityRepository startupStatusHistoryActivityRepository;

	@Autowired
	private CompanyInvestmentsOrLoanActivityRepository companyInvestmentsOrLoanActivityRepository;

	@Autowired
	private ComplaintsAndLitigationActivityRepository complaintsAndLitigationActivityRepository;

	@Autowired
	private DetailsOfBorrowingsActivityRepository detailsOfBorrowingsActivityRepository;

	@Autowired
	private ImmovablePropertyActivityRepository immovablePropertyActivityRepository;

	@Autowired
	private IntellectualPropertyActivityRepository intellectualPropertyActivityRepository;

	@Autowired
	private MaterialAgreementsActivityRepository materialAgreementsActivityRepository;

	@Autowired
	private RelatedPartyTransactionsActivityRepository relatedPartyTransactionsActivityRepository;

	@Autowired
	private RemunerationPaidToDirectorsActivityRepository remunerationPaidToDirectorsActivityRepository;

	@Autowired
	private StartupPolicyActivityRepository startupPolicyActivityRepository;

	@Autowired
	private StartupPanelRoundJuryActivityRepository startupPanelRoundJuryActivityRepository;

	@Autowired
	private StartupPanelRoundActivityRepository startupPanelRoundActivityRepository;

	@Autowired
	private StartupPanelRoundQuestionsJuryActivityRepository startupPanelRoundQuestionsJuryActivityRepository;

	@Autowired
	private StartupPanelRoundQuestionsActivityRepository startupPanelRoundQuestionsActivityRepository;

	@Autowired
	private PanelRoundJuryActivityRepository panelRoundJuryActivityRepository;

	@Autowired
	private PanelRoundQuestionsJuryActivityRepository panelRoundQuestionsJuryActivityRepository;

	@Autowired
	private PanelRoundQuestionsActivityRepository panelRoundQuestionsActivityRepository;

	@Autowired
	private PanelRoundsActivityRepository panelRoundsActivityRepository;

	@Autowired
	private StartupJuryActivityRepository startupJuryActivityRepository;

	@Autowired
	private StartupOrganizationChartActivityRepository startupOrganizationChartActivityRepository;

	@Async
	public void startupAdvisoriesActivitySave(List<StartupAdvisoriesModel> startupAdvisoriesModelList) {
		List<StartupAdvisoriesActivityModel> startupAdvisoriesActivityModelList = new ArrayList<>();

		for (StartupAdvisoriesModel startupAdvisoriesModel : startupAdvisoriesModelList) {
			StartupAdvisoriesActivityModel startupAdvisoriesActivityModel = StartupAdvisoriesActivityModel.builder()
					.startupapplicationid(startupAdvisoriesModel.getStartupapplicationid())
					.name(startupAdvisoriesModel.getName()).linkedin(startupAdvisoriesModel.getLinkedin()).build();
			startupAdvisoriesActivityModelList.add(startupAdvisoriesActivityModel);
		}

		startupAdvisoriesActivityRepository.saveAll(startupAdvisoriesActivityModelList);
	}

	@Async
	public void startupApplicationActivitySave(StartupApplicationModel startupApplicationModel) {

		StartupApplicationActivityModel startupApplicationActivityModel = StartupApplicationActivityModel.builder()
				.startupapplicationid(startupApplicationModel.getId()).userid(startupApplicationModel.getUserid())
				.startuplogoname(startupApplicationModel.getStartuplogoname())
				.entitytype(startupApplicationModel.getEntitytype())
				.entitytypeother(startupApplicationModel.getEntitytypeother())
				.incorporateddate(startupApplicationModel.getIncorporateddate())
				.applicationno(startupApplicationModel.getApplicationno())
				.incorpcertificatename(startupApplicationModel.getIncorpcertificatename())
				.sector(startupApplicationModel.getSector()).website(startupApplicationModel.getWebsite())
				.linkedin(startupApplicationModel.getLinkedin()).country(startupApplicationModel.getCountry())
				.state(startupApplicationModel.getState()).city(startupApplicationModel.getCity())
				.startupstage(startupApplicationModel.getStartupstage())
				.briefstartupdescription(startupApplicationModel.getBriefstartupdescription())
				.briefproblemstatement(startupApplicationModel.getBriefproblemstatement())
				.briefproposedsolution(startupApplicationModel.getBriefproposedsolution())
				.startupcategory(startupApplicationModel.getStartupcategory())
				.dpiitregistered(startupApplicationModel.getDpiitregistered())
				.dpiitregnumber(startupApplicationModel.getDpiitregnumber())
				.tentativevaluation(startupApplicationModel.getTentativevaluation())
				.prefinvestortype(startupApplicationModel.getPrefinvestortype())
				.investticketsize(startupApplicationModel.getInvestticketsize())
				.investmentinstrumenttype(startupApplicationModel.getInvestmentinstrumenttype())
				.revenustage(startupApplicationModel.getRevenustage())
				.annualrevenue(startupApplicationModel.getAnnualrevenue())
				.monthlyburnrate(startupApplicationModel.getMonthlyburnrate())
				.totalfundsraised(startupApplicationModel.getTotalfundsraised())
				.currentlyincubated(startupApplicationModel.getCurrentlyincubated())
				.incubationcentername(startupApplicationModel.getIncubationcentername())
				.receivingsupport(startupApplicationModel.getReceivingsupport())
				.about(startupApplicationModel.getAbout())
				.intellectualprops(startupApplicationModel.getIntellectualprops())
				.marketanalysis(startupApplicationModel.getMarketanalysis())
				.technologystack(startupApplicationModel.getTechnologystack())
				.businessmodel(startupApplicationModel.getBusinessmodel())
				.revenuegenerationmodel(startupApplicationModel.getRevenuegenerationmodel())
				.marketingstrategy(startupApplicationModel.getMarketingstrategy())
				.customeracquisitioncost(startupApplicationModel.getCustomeracquisitioncost())
				.lifetimevalue(startupApplicationModel.getLifetimevalue())
				.noofcustomers(startupApplicationModel.getNoofcustomers())
				.growthrate(startupApplicationModel.getGrowthrate())
				.majorachievements(startupApplicationModel.getMajorachievements())
				.fundingrequest(startupApplicationModel.getFundingrequest())
				.previousfundingrounds(startupApplicationModel.getPreviousfundingrounds())
				.fundAmount(startupApplicationModel.getFundAmount()).purpose(startupApplicationModel.getPurpose())
				.pitchdeckname(startupApplicationModel.getPitchdeckname())
				.elevatorpitch(startupApplicationModel.getElevatorpitch())
				.videopitchlink(startupApplicationModel.getVideopitchlink())
				.financialprojectionsname(startupApplicationModel.getFinancialprojectionsname())
				.userdataname(startupApplicationModel.getUserdataname())
				.analysisreportname(startupApplicationModel.getAnalysisreportname())
				.supportingdocname(startupApplicationModel.getSupportingdocname())
				.termsandconditions(startupApplicationModel.getTermsandconditions())
				.privacyPolicy(startupApplicationModel.getPrivacyPolicy())
				.acceptagreement(startupApplicationModel.isAcceptagreement())
				.accepttermsandconditions(startupApplicationModel.isAccepttermsandconditions())
				.acceptprivacypolicy(startupApplicationModel.isAcceptprivacypolicy())
				.accepttanseedterms(startupApplicationModel.isAccepttanseedterms())
				.active(startupApplicationModel.isActive()).edit(startupApplicationModel.isEdit())
				.createdby(startupApplicationModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupApplicationModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
				.testimonial(startupApplicationModel.getTestimonial())
				.certificatenumber(startupApplicationModel.getCertificatenumber())
				.pincode(startupApplicationModel.getPincode()).address(startupApplicationModel.getAddress())
				.dpiitcertificatename(startupApplicationModel.getDpiitcertificatename())
				.uniquedesc(startupApplicationModel.getUniquedesc())
				.supportrequired(startupApplicationModel.getSupportrequired())
				.furthersupport(startupApplicationModel.getFurthersupport())
				.tanseedcohort(startupApplicationModel.isTanseedcohort())
				.tanseedcohortdata(startupApplicationModel.getTanseedcohortdata())
				.currentgrowthstage(startupApplicationModel.getCurrentgrowthstage())
				.fundprojection(startupApplicationModel.getFundprojection())
				.roundsfinancing(startupApplicationModel.getRoundsfinancing())
				.partofaccprog(startupApplicationModel.isPartofaccprog())
				.accprogname(startupApplicationModel.getAccprogname())
				.revenueturnover(startupApplicationModel.getRevenueturnover())
				.patented(startupApplicationModel.getPatented())
				.patentdocname(startupApplicationModel.getPatentdocname())
				.incubationagreement(startupApplicationModel.getIncubationagreement())
				.overviewofproduct(startupApplicationModel.getOverviewofproduct())
				.productorservicetested(startupApplicationModel.getProductorservicetested())
				.productorservicetesteddesc(startupApplicationModel.getProductorservicetesteddesc())
				.testingreports(startupApplicationModel.getTestingreports())
				.productorserviceunique(startupApplicationModel.getProductorserviceunique())
				.customeracquisitiontimeline(startupApplicationModel.getCustomeracquisitiontimeline())
				.deliveryoronetimesalespart(startupApplicationModel.isDeliveryoronetimesalespart())
				.manufacturecomponents(startupApplicationModel.isManufacturecomponents())
				.unitcosts(startupApplicationModel.getUnitcosts())
				.solutionoverview(startupApplicationModel.getSolutionoverview())
				.letterofintent(startupApplicationModel.getLetterofintent())
				.validationpurposes(startupApplicationModel.getValidationpurposes())
//				.customercontactdetails(startupApplicationModel.getCustomercontactdetails() != null
//						? startupApplicationModel.getCustomercontactdetails()
//						: false)
				// .existingcustomerpresent(startupApplicationModel.isExistingcustomerpresent())
				.customerdetails(startupApplicationModel.getCustomerdetails())
				.fulltimeemployee(startupApplicationModel.getFulltimeemployee())
				.parttimeemployee(startupApplicationModel.getParttimeemployee())
				.currentlyaccelator(startupApplicationModel.isCurrentlyaccelator())
				.accelatorprogramname(startupApplicationModel.getAccelatorprogramname())
				.linktomedia(startupApplicationModel.getLinktomedia())
				.linktolinkedin(startupApplicationModel.getLinktolinkedin())
				.problemidentified(startupApplicationModel.getProblemidentified())
				.problemaffectcustomers(startupApplicationModel.getProblemaffectcustomers())
				.holdip(startupApplicationModel.isHoldip())
				.ipcertificatename(startupApplicationModel.getIpcertificatename())
				.acceptscstterms(startupApplicationModel.isAcceptscstterms())
				.throughinvestorconnect(startupApplicationModel.isThroughinvestorconnect())
				.applicationno(startupApplicationModel.getApplicationno())
				.currentemployeepresent(startupApplicationModel.getCurrentemployeepresent())
				.teammemebers(startupApplicationModel.getTeammemebers())
				.employeeroles(startupApplicationModel.getEmployeeroles())
				.tanseedass(startupApplicationModel.isTanseedass()).uniqueness(startupApplicationModel.getUniqueness())
				.expectedfunding(startupApplicationModel.getExpectedfunding())
				.utilizationdesc(startupApplicationModel.getUtilizationdesc())
				.remarks(startupApplicationModel.getRemarks()).moadocname(startupApplicationModel.getMoadocname())
				.udayamcertificatename(startupApplicationModel.getUdayamcertificatename())
				.partnershipdeedname(startupApplicationModel.getPartnershipdeedname())
				.pannumber(startupApplicationModel.getPannumber())
				.solutionprocessdiag(startupApplicationModel.getSolutionprocessdiag())
				.solutionaddressproblem(startupApplicationModel.getSolutionaddressproblem()).build();

		startupApplicationActivityRepository.save(startupApplicationActivityModel);
	}

	@Async
	public void startupCustomerTestimonialActivitySave(
			StartupCustomerTestimonialModel startupCustomerTestimonialModel) {

		StartupCustomerTestimonialActivityModel startupCustomerTestimonialActivityModel = StartupCustomerTestimonialActivityModel
				.builder().startupapplicationid(startupCustomerTestimonialModel.getStartupapplicationid())
				.active(startupCustomerTestimonialModel.isActive())
				.customerName(startupCustomerTestimonialModel.getCustomerName())
				.testimonial(startupCustomerTestimonialModel.getTestimonial()).build();

		startupCustomerTestimonialActivityRepository.save(startupCustomerTestimonialActivityModel);
	}

	@Async
	public void startupFoundersActivitySave(List<StartupFoundersModel> startupFoundersModelList) {
		List<StartupFoundersActivityModel> startupFoundersActivityModelList = new ArrayList<>();

		for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {

			StartupFoundersActivityModel startupFoundersActivityModel = StartupFoundersActivityModel.builder()
					.startupfoundersid(startupFoundersModel.getId()).gender(startupFoundersModel.getGender())
					.startupapplicationid(startupFoundersModel.getStartupapplicationid())
					.active(startupFoundersModel.isActive()).name(startupFoundersModel.getName())
					.brief(startupFoundersModel.getBrief()).linkedin(startupFoundersModel.getLinkedin())
					.email(startupFoundersModel.getEmail()).phone(startupFoundersModel.getPhone())
					.community(startupFoundersModel.getCommunity()).caste(startupFoundersModel.getCaste())
					.holdingsharegt50(startupFoundersModel.isHoldingsharegt50())
					.communitycertificate(startupFoundersModel.getCommunitycertificate())
					.aadharconcern(startupFoundersModel.isAadharconcern())
					.aadharcertificate(startupFoundersModel.getAadharcertificate())
					.casteothers(startupFoundersModel.getCasteothers())
					.cumulativepercent(startupFoundersModel.getCumulativepercent())
					.pannumber(startupFoundersModel.getPannumber()).pandocname(startupFoundersModel.getPandocname())
					.panconcern(startupFoundersModel.isPanconcern())
					.aadhaarnumber(startupFoundersModel.getAadhaarnumber())
					.communitycertificateno(startupFoundersModel.getCommunitycertificateno())
					.profilepicture(startupFoundersModel.getProfilepicture())
					.mentorname(startupFoundersModel.getMentorname()).designation(startupFoundersModel.getDesignation())
					.differentlyabled(startupFoundersModel.isDifferentlyabled())
					.createdby(startupFoundersModel.getCreatedby())
					.createdtimestamp(startupFoundersModel.getCreatedtimestamp())
					.modifiedby(startupFoundersModel.getModifiedby())
					.modifiedtimestamp(startupFoundersModel.getModifiedtimestamp())
					.companiesowned(startupFoundersModel.getCompaniesowned())
					.education(startupFoundersModel.getEducation()).experience(startupFoundersModel.getExperience())
					.nri(startupFoundersModel.isNri()).passport(startupFoundersModel.getPassport())
					.passportdocname(startupFoundersModel.getPassportdocname()).build();
			startupFoundersActivityModelList.add(startupFoundersActivityModel);
		}

		startupFoundersActivityRepository.saveAll(startupFoundersActivityModelList);
	}

	@Async
	public void startupFundDetailsActivitySave(List<StartupFundDetailsModel> startupFundDetailsModelList) {
		List<StartupFundDetailsActivityModel> startupFundDetailsActivityModelList = new ArrayList<StartupFundDetailsActivityModel>();

		for (StartupFundDetailsModel startupFundDetailsModel : startupFundDetailsModelList) {
			StartupFundDetailsActivityModel startupFundDetailsActivityModel = StartupFundDetailsActivityModel.builder()
					.startupapplicationid(startupFundDetailsModel.getStartupapplicationid())
					.active(startupFundDetailsModel.isActive()).amount(startupFundDetailsModel.getAmount())
					.purpose(startupFundDetailsModel.getPurpose()).build();
			startupFundDetailsActivityModelList.add(startupFundDetailsActivityModel);
		}

		startupFundDetailsActivityRepository.saveAll(startupFundDetailsActivityModelList);
	}

	@Async
	public void startupFundHistoryActivitySave(List<StartupFundHistoryModel> startupFundHistoryModelList) {
		List<StartupFundHistoryActivityModel> startupFundHistoryActivityModelList = new ArrayList<StartupFundHistoryActivityModel>();
		for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryModelList) {
			StartupFundHistoryActivityModel startupFundHistoryActivityModel = StartupFundHistoryActivityModel.builder()
					.startupapplicationid(startupFundHistoryModel.getStartupapplicationid())
					.active(startupFundHistoryModel.isActive()).fundraised(startupFundHistoryModel.getFundraised())
					.organisationname(startupFundHistoryModel.getOrganisationname())
					.instrumenttype(startupFundHistoryModel.getInstrumenttype())
					.externalfunding(startupFundHistoryModel.getExternalfunding())
					.remarks(startupFundHistoryModel.getRemarks()).build();
			startupFundHistoryActivityModelList.add(startupFundHistoryActivityModel);

		}

		startupFundHistoryActivityRepository.saveAll(startupFundHistoryActivityModelList);
	}

	@Async
	public void startupFundingProgramsActivitySave(List<StartupFundingProgramsModel> startupFundingProgramsModelList) {
		List<StartupFundingProgramsActivityModel> startupFundingProgramsActivityModelList = new ArrayList<>();
		for (StartupFundingProgramsModel startupFundingProgramsModel : startupFundingProgramsModelList) {
			StartupFundingProgramsActivityModel startupFundingProgramsActivityModel = StartupFundingProgramsActivityModel
					.builder().startupapplicationid(startupFundingProgramsModel.getStartupapplicationid())
					.active(startupFundingProgramsModel.isActive()).type(startupFundingProgramsModel.getType())
					.partner(startupFundingProgramsModel.getPartner()).program(startupFundingProgramsModel.getProgram())
					.build();
			startupFundingProgramsActivityModelList.add(startupFundingProgramsActivityModel);
		}

		startupFundingProgramsActivityRepository.saveAll(startupFundingProgramsActivityModelList);
	}

	@Async
	public void startupOrganizationalSupportActivitySave(
			List<StartupOrganizationalSupportModel> startupOrganizationalSupportModelList) {
		List<StartupOrganizationalSupportActivityModel> startupOrganizationalSupportActivityModelList = new ArrayList<StartupOrganizationalSupportActivityModel>();
		for (StartupOrganizationalSupportModel startupOrganizationalSupportModel : startupOrganizationalSupportModelList) {
			StartupOrganizationalSupportActivityModel startupOrganizationalSupportActivityModel = StartupOrganizationalSupportActivityModel
					.builder().startupapplicationid(startupOrganizationalSupportModel.getStartupapplicationid())
					.active(startupOrganizationalSupportModel.isActive())
					.organisationname(startupOrganizationalSupportModel.getOrganisationname())
					.natureofsupport(startupOrganizationalSupportModel.getNatureofsupport()).build();
			startupOrganizationalSupportActivityModelList.add(startupOrganizationalSupportActivityModel);
		}

		startupOrganizationalSupportActivityRepository.saveAll(startupOrganizationalSupportActivityModelList);

	}

	@Async
	public void startupProductsActivitySave(List<StartupProductsModel> startupProductsModelList) {
		List<StartupProductsActivityModel> startupProductsActivityModelList = new ArrayList<StartupProductsActivityModel>();
		for (StartupProductsModel startupProductsModel : startupProductsModelList) {
			StartupProductsActivityModel startupProductsActivityModel = StartupProductsActivityModel.builder()
					.startupproductsid(startupProductsModel.getId())
					.startupapplicationid(startupProductsModel.getStartupapplicationid())
					.active(startupProductsModel.isActive()).name(startupProductsModel.getName())
					.link(startupProductsModel.getLink()).productimagename(startupProductsModel.getProductimagename())
					.productroadmap(startupProductsModel.getProductroadmap()).build();
			startupProductsActivityModelList.add(startupProductsActivityModel);
		}

		startupProductsActivityRepository.saveAll(startupProductsActivityModelList);
	}

	@Async
	public void startupTractionsActivitySave(List<StartupTractionsModel> startupTractionsModelList) {
		List<StartupTractionsActivityModel> startupTractionsActivityModelList = new ArrayList<StartupTractionsActivityModel>();
		for (StartupTractionsModel startupTractionsModel : startupTractionsModelList) {
			StartupTractionsActivityModel startupTractionsActivityModel = StartupTractionsActivityModel.builder()
					.startupapplicationid(startupTractionsModel.getStartupapplicationid())
					.active(startupTractionsModel.isActive()).name(startupTractionsModel.getName())
					.type(startupTractionsModel.getType()).build();
			startupTractionsActivityModelList.add(startupTractionsActivityModel);
		}

		startupTractionsActivityRepository.saveAll(startupTractionsActivityModelList);
	}

	@Async
	public void userMeetingActivitySave(UsersMeetingModel usersMeetingModel) {
		UsersMeetingActivityModel usersMeetingActivityModel = UsersMeetingActivityModel.builder()
				.usersmeetingid(usersMeetingModel.getId()).userid(usersMeetingModel.getUserid()).active(true)
				.createdby(usersMeetingModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.meetingid(usersMeetingModel.getMeetingid()).startupid(usersMeetingModel.getStartupid())
				.schedulefor(usersMeetingModel.getSchedulefor()).joinurl(usersMeetingModel.getJoinurl()).build();
		usersMeetingActivityRepository.save(usersMeetingActivityModel);
	}

	@Async
	public void startupPatentsActivitySave(List<StartupPatentsModel> startupPatentsModelList) {
		List<StartupPatentsActivityModel> startupPatentsActivityModelList = new ArrayList<>();
		for (StartupPatentsModel startupPatentsModel : startupPatentsModelList) {
			StartupPatentsActivityModel startupPatentsActivityModel = StartupPatentsActivityModel.builder()
					.createdby(startupPatentsModel.getCreatedby()).createdtime(startupPatentsModel.getCreatedtime())
					.docname(startupPatentsModel.getDocname()).modifiedby(startupPatentsModel.getModifiedby())
					.modifiedtime(startupPatentsModel.getModifiedtime()).name(startupPatentsModel.getName())
					.number(startupPatentsModel.getNumber()).stage(startupPatentsModel.getStage())
					.startupapplicationid(startupPatentsModel.getStartupapplicationid()).build();
			startupPatentsActivityModelList.add(startupPatentsActivityModel);
		}
		startupPatentsActivityRepository.saveAll(startupPatentsActivityModelList);
	}

	@Async
	public void startupMarketCompetitorsActivitySave(StartupMarketCompetitorsModel startupMarketCompetitorsModel) {
		StartupMarketCompetitorsActivityModel startupMarketCompetitorsActivityModel = StartupMarketCompetitorsActivityModel
				.builder().startupapplicationid(startupMarketCompetitorsModel.getStartupapplicationid())
				.targetcustomers(startupMarketCompetitorsModel.getTargetcustomers())
				.surveysconducted(startupMarketCompetitorsModel.getSurveysconducted())
				.surveydetail(startupMarketCompetitorsModel.getSurveydetail())
				.acquirecustomers(startupMarketCompetitorsModel.getAcquirecustomers())
				.awardsorprojects(startupMarketCompetitorsModel.getAwardsorprojects())
				.competitors(startupMarketCompetitorsModel.getCompetitors())
				.marketsize(startupMarketCompetitorsModel.getMarketsize())
				.marketsizesource(startupMarketCompetitorsModel.getMarketsizesource()).active(true)
				.createdby(startupMarketCompetitorsModel.getCreatedby())
				.betterthancompetitiors(startupMarketCompetitorsModel.getBetterthancompetitiors())
				.createdby(startupMarketCompetitorsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupMarketCompetitorsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
				.build();
		startupMarketCompetitorsActivityRepository.save(startupMarketCompetitorsActivityModel);
	}

	@Async
	public void startupFundUtilizationSave(List<StartupFundUtilizationModel> startupFundUtilizationModelList) {
		List<StartupFundUtilizationActivityModel> startupFundUtilizationActivityModelList = new ArrayList<>();
		for (StartupFundUtilizationModel startupFundUtilizationModel : startupFundUtilizationModelList) {
			StartupFundUtilizationActivityModel startupFundUtilizationActivityModel = StartupFundUtilizationActivityModel
					.builder().startupapplicationid(startupFundUtilizationModel.getStartupapplicationid())
					.expenses(startupFundUtilizationModel.getExpenses()).amount(startupFundUtilizationModel.getAmount())
					.active(true).createdby(startupFundUtilizationModel.getCreatedby()).createdtime(ZonedDateTime.now())
					.modifiedby(startupFundUtilizationModel.getModifiedby()).modifiedtime(ZonedDateTime.now()).build();
			startupFundUtilizationActivityModelList.add(startupFundUtilizationActivityModel);
		}
		startupFundUtilizationActivityRepository.saveAll(startupFundUtilizationActivityModelList);
	}

	@Async
	public void startupCompetitorsActivityModelSave(List<StartupCompetitorsModel> startupCompetitorsModelList) {
		List<StartupCompetitorsActivityModel> startupCompetitorsActivityModelList = new ArrayList<>();
		for (StartupCompetitorsModel startupCompetitorsModel : startupCompetitorsModelList) {
			StartupCompetitorsActivityModel startupCompetitorsActivityModel = StartupCompetitorsActivityModel.builder()
					.active(true).advantage(startupCompetitorsModel.getAdvantage())
					.createdby(startupCompetitorsModel.getCreatedby()).createdtime(ZonedDateTime.now())
					.modifiedby(startupCompetitorsModel.getModifiedby()).modifiedtime(ZonedDateTime.now())
					.name(startupCompetitorsModel.getName())
					.startupapplicationid(startupCompetitorsModel.getStartupapplicationid()).build();
			startupCompetitorsActivityModelList.add(startupCompetitorsActivityModel);
		}
		startupCompetitorsActivityRepository.saveAll(startupCompetitorsActivityModelList);
	}

	@Async
	public void userProfileActivityModelSave(UserProfileModel userProfileModel) {
		UserProfileActivityModel userProfileActivityModel = UserProfileActivityModel.builder()
				.userid(userProfileModel.getUserid()).roleid(userProfileModel.getRoleid())
				.fundingprogramversionconfigid(userProfileModel.getFundingprogramversionconfigid())
				.userprofileid(userProfileModel.getId()).organizationtype(userProfileModel.getOrganizationtype())
				.organizationbrief(userProfileModel.getOrganizationbrief())
				.organizationlogo(userProfileModel.getOrganizationlogo()).estdyear(userProfileModel.getEstdyear())
				.city(userProfileModel.getCity()).state(userProfileModel.getState())
				.country(userProfileModel.getCountry())
				.noofportfoliostartups(userProfileModel.getNoofportfoliostartups())
				.website(userProfileModel.getWebsite()).pocname(userProfileModel.getPocname())
				.designation(userProfileModel.getDesignation()).linkedin(userProfileModel.getLinkedin())
				.portfolio(userProfileModel.getPortfolio()).twitter(userProfileModel.getTwitter())
				.preferredsectors(userProfileModel.getPreferredsectors())
				.investticketsize(userProfileModel.getInvestticketsize())
				.revenuemaking(userProfileModel.isRevenuemaking()).minrevenue(userProfileModel.getMinrevenue())
				.startupstages(userProfileModel.getStartupstages())
				.fundingstatuses(userProfileModel.getFundingstatuses())
				.geopreferences(userProfileModel.getGeopreferences())
				.opentocoinvest(userProfileModel.isOpentocoinvest()).revenuestage(userProfileModel.getRevenuestage())
				.startupevaluation(userProfileModel.getStartupevaluation()).comments(userProfileModel.getComments())
				.investmentcharacterstics(userProfileModel.getInvestmentcharacterstics())
				.investmentinstrumenttype(userProfileModel.getInvestmentinstrumenttype())
				.businessmodels(userProfileModel.getBusinessmodels())
				.termsandconditions(userProfileModel.getTermsandconditions())
				.privacyPolicy(userProfileModel.getPrivacyPolicy()).expertise(userProfileModel.getExpertise())
				.accepttermsandconditions(userProfileModel.isAccepttermsandconditions())
				.acceptprivacypolicy(userProfileModel.isAcceptprivacypolicy())
				.totalinvestmentcommitted(userProfileModel.getTotalinvestmentcommitted()).aun(userProfileModel.getAun())
				.investedintnbasedstartup(userProfileModel.isInvestedintnbasedstartup())
				.noofstartupsinpipeline(userProfileModel.getNoofstartupsinpipeline())
				.pocemail(userProfileModel.getPocemail()).pocphone(userProfileModel.getPocphone())
				.startupevaluationother(userProfileModel.getStartupevaluationother())
				.expectedvaluation(userProfileModel.getExpectedvaluation()).build();

		userProfileActivityRepository.save(userProfileActivityModel);
	}

	@Async
	public void startupBorrowingsActivityModelSave(StartupBorrowingsModel startupBorrowingsModel) {

		StartupBorrowingsActivityModel startupBorrowingsActivityModel = StartupBorrowingsActivityModel.builder()
				.startupapplicationid(startupBorrowingsModel.getStartupapplicationid())
				.name(startupBorrowingsModel.getName()).amount(startupBorrowingsModel.getAmount())
				.date(startupBorrowingsModel.getDate()).term(startupBorrowingsModel.getTerm())
				.approveddate(startupBorrowingsModel.getApproveddate()).active(true)
				.createdby(startupBorrowingsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupBorrowingsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

		startupBorrowingsActivityRepository.save(startupBorrowingsActivityModel);
	}

	@Async
	public void startupBranchesActivitySave(List<StartupBranchesModel> startupBranchesModelList) {

		List<StartupBranchesActivityModel> startupBranchesActivityModelList = new ArrayList<>();
		for (StartupBranchesModel startupBranchesModel : startupBranchesModelList) {
			StartupBranchesActivityModel startupBranchesActivityModel = StartupBranchesActivityModel.builder()
					.startupapplicationid(startupBranchesModel.getStartupapplicationid())
					.address(startupBranchesModel.getAddress()).district(startupBranchesModel.getDistrict())
					.pincode(startupBranchesModel.getPincode()).state(startupBranchesModel.getState()).active(true)
					.createdby(startupBranchesModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupBranchesModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();
			startupBranchesActivityModelList.add(startupBranchesActivityModel);
		}
		startupBranchesActivityRepository.saveAll(startupBranchesActivityModelList);

	}

	@Async
	public void startupBusinessCustomerActivitySave(StartupBusinessCustomerModel startupBusinessCustomerModel) {

		StartupBusinessCustomerActivityModel startupBusinessCustomerActivityModel = StartupBusinessCustomerActivityModel
				.builder().startupapplicationid(startupBusinessCustomerModel.getStartupapplicationid())
				.name(startupBusinessCustomerModel.getName()).email(startupBusinessCustomerModel.getEmail())
				.phone(startupBusinessCustomerModel.getPhone()).location(startupBusinessCustomerModel.getLocation())
				.cancontact(startupBusinessCustomerModel.getCancontact()).active(true)
				.createdby(startupBusinessCustomerModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupBusinessCustomerModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
				.build();

		startupBusinessCustomerActivityRepository.save(startupBusinessCustomerActivityModel);
	}

	@Async
	public void startupBusinessCustomerActivityListSave(
			List<StartupBusinessCustomerModel> startupBusinessCustomerModellist) {

		List<StartupBusinessCustomerActivityModel> startupBusinessCustomerActivityModelList = new ArrayList<>();

		for (StartupBusinessCustomerModel startupBusinessCustomerModel : startupBusinessCustomerModellist) {
			StartupBusinessCustomerActivityModel startupBusinessCustomerActivityModel = StartupBusinessCustomerActivityModel
					.builder().startupapplicationid(startupBusinessCustomerModel.getStartupapplicationid())
					.name(startupBusinessCustomerModel.getName()).email(startupBusinessCustomerModel.getEmail())
					.phone(startupBusinessCustomerModel.getPhone()).location(startupBusinessCustomerModel.getLocation())
					.cancontact(startupBusinessCustomerModel.getCancontact()).active(true)
					.createdby(startupBusinessCustomerModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupBusinessCustomerModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			startupBusinessCustomerActivityModelList.add(startupBusinessCustomerActivityModel);
		}
		startupBusinessCustomerActivityRepository.saveAll(startupBusinessCustomerActivityModelList);
	}

	@Async
	public void startupDinDetailsActivitySave(List<StartupDinDetailsModel> startupBranchesModelList) {

		List<StartupDinDetailsActivityModel> startupDinDetailsActivityModelList = new ArrayList<>();
		for (StartupDinDetailsModel startupDinDetailsModel : startupBranchesModelList) {
			StartupDinDetailsActivityModel startupDinDetailsActivityModel = StartupDinDetailsActivityModel.builder()
					.startupapplicationid(startupDinDetailsModel.getStartupapplicationid())
					.name(startupDinDetailsModel.getName()).address(startupDinDetailsModel.getAddress())
					.dateofappointment(startupDinDetailsModel.getDateofappointment())
					.din(startupDinDetailsModel.getDin()).remarks(startupDinDetailsModel.getDin()).active(true)
					.createdby(startupDinDetailsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupDinDetailsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();
			startupDinDetailsActivityModelList.add(startupDinDetailsActivityModel);
		}
		startupDinDetailsActivityRepository.saveAll(startupDinDetailsActivityModelList);
	}

	@Async
	public void startupDocumentsActivitySave(StartupDocumentsModel startupDocumentsModel) {

		StartupDocumentsActivityModel startupDocumentsActivityModel = StartupDocumentsActivityModel.builder()
				.startupid(startupDocumentsModel.getStartupid())
				.bankstacomfinyearsdoc(startupDocumentsModel.getBankstacomfinyearsdoc())
				.bankstacomfinyearsexcel(startupDocumentsModel.getBankstacomfinyearsexcel())
				.disofrelaparty(startupDocumentsModel.getDisofrelaparty())
				.quotationsdoc(startupDocumentsModel.getQuotationsdoc())
				.textsummarydoc(startupDocumentsModel.getTextsummarydoc())
				.businessplandoc(startupDocumentsModel.getBusinessplandoc())
				.auditfinancialdoc(startupDocumentsModel.getAuditfinancialdoc())
				.aoadoc(startupDocumentsModel.getAoadoc()).startupindiadoc(startupDocumentsModel.getStartupindiadoc())
				.gstlogin(startupDocumentsModel.getGstlogin()).gstpassword(startupDocumentsModel.getGstpassword())
				.inctaxlogin(startupDocumentsModel.getInctaxlogin())
				.inctaxpassword(startupDocumentsModel.getInctaxpassword())
				.filedcopiesdoc(startupDocumentsModel.getFiledcopiesdoc())
				.dir3kycdoc(startupDocumentsModel.getDir3kycdoc()).inc20adoc(startupDocumentsModel.getInc20adoc())
				.formaocdoc(startupDocumentsModel.getFormaocdoc()).formmgtdoc(startupDocumentsModel.getFormmgtdoc())
				.formdptdoc(startupDocumentsModel.getFormdptdoc())
				.esichllansdoc(startupDocumentsModel.getEsichllansdoc())
				.pfchallansdoc(startupDocumentsModel.getPfchallansdoc())
				.detailsofshopdoc(startupDocumentsModel.getDetailsofshopdoc())
				.detailsofprofdoc(startupDocumentsModel.getDetailsofprofdoc())
				.companyloandoc(startupDocumentsModel.getCompanyloandoc())
				.auditorconfirmdoc(startupDocumentsModel.getAuditorconfirmdoc())
				.auditorconfirm(startupDocumentsModel.getAuditorconfirm())
				.employmentagreedoc(startupDocumentsModel.getEmploymentagreedoc())
				.employeebreakup(startupDocumentsModel.getEmployeebreakup())
				.llpincorporationdoc(startupDocumentsModel.getLlpincorporationdoc())
				.llpagreedoc(startupDocumentsModel.getLlpagreedoc())
				.dpinofalldesigpartners(startupDocumentsModel.getDpinofalldesigpartners())
				.fillipdoc(startupDocumentsModel.getFillipdoc()).runllpdoc(startupDocumentsModel.getRunllpdoc())
				.form3llpdoc(startupDocumentsModel.getForm3llpdoc()).form8sasdoc(startupDocumentsModel.getForm8sasdoc())
				.form11llpdoc(startupDocumentsModel.getForm11llpdoc())
//				.existingcustomerpresent(startupDocumentsModel.getExistingcustomerpresent() != null
//						? startupDocumentsModel.getExistingcustomerpresent()
//						: false)
				.active(true).createdby(startupDocumentsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupDocumentsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

		startupDocumentsActivityRepository.save(startupDocumentsActivityModel);
	}

	@Async
	public void startupDirectorsIntCompaniesActivitySave(
			List<StartupDirectorsIntCompaniesModel> startupDirectorsIntCompaniesModelList) {

		List<StartupDirectorsIntCompaniesActivityModel> startupDirectorsIntCompaniesActivityModellist = new ArrayList<>();
		for (StartupDirectorsIntCompaniesModel startupDirectorsIntCompaniesModel : startupDirectorsIntCompaniesModelList) {
			StartupDirectorsIntCompaniesActivityModel startupDirectorsIntCompaniesActivityModel = StartupDirectorsIntCompaniesActivityModel
					.builder().startupapplicationid(startupDirectorsIntCompaniesModel.getStartupapplicationid())
					.name(startupDirectorsIntCompaniesModel.getName())
					.address(startupDirectorsIntCompaniesModel.getAddress())
					.din(startupDirectorsIntCompaniesModel.getDin())
					.interested(startupDirectorsIntCompaniesModel.isInterested()).active(true)
					.createdby(startupDirectorsIntCompaniesModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupDirectorsIntCompaniesModel.getModifiedby())
					.modifiedtimestamp(ZonedDateTime.now()).build();
			startupDirectorsIntCompaniesActivityModellist.add(startupDirectorsIntCompaniesActivityModel);
		}

		startupDirectorsIntCompaniesActivityRepository.saveAll(startupDirectorsIntCompaniesActivityModellist);
	}

	@Async
	public void startupDirecIntCompaniesActivitySave(StartupDirecIntCompaniesModel startupDirecIntCompaniesModel) {

		StartupDirecIntCompaniesActivityModel startupDirecIntCompaniesActivityModel = StartupDirecIntCompaniesActivityModel
				.builder().startupapplicationid(startupDirecIntCompaniesModel.getStartupapplicationid())
				.name(startupDirecIntCompaniesModel.getName()).entity(startupDirecIntCompaniesModel.getEntity())
				.active(true).createdby(startupDirecIntCompaniesModel.getCreatedby())
				.createdtimestamp(ZonedDateTime.now()).modifiedby(startupDirecIntCompaniesModel.getModifiedby())
				.modifiedtimestamp(ZonedDateTime.now()).build();

		startupDirecIntCompaniesActivityRepository.save(startupDirecIntCompaniesActivityModel);
	}

	@Async
	public void startupteamdetailsActivitySave(List<StartupTeamDetailsModel> startupteamDetailsModelList) {

		List<StartupteamDetailsActivityModel> startupteamDetailsActivityModellist = new ArrayList<>();
		for (StartupTeamDetailsModel startupteamDetailsModel : startupteamDetailsModelList) {
			StartupteamDetailsActivityModel startupteamDetailsActivityModel = StartupteamDetailsActivityModel.builder()
					.startupapplicationid(startupteamDetailsModel.getStartupapplicationid())
					.name(startupteamDetailsModel.getName()).role(startupteamDetailsModel.getRole())
					.responsibility(startupteamDetailsModel.getResponsibility())
					.education(startupteamDetailsModel.getEducation())
					.professionalexperience(startupteamDetailsModel.getProfessionalexperience())
					.relevantexperience(startupteamDetailsModel.getRelevantexperience())
					.coveredunderpf(startupteamDetailsModel.getCoveredunderpf()).type(startupteamDetailsModel.getType())
					.active(true).createdby(startupteamDetailsModel.getCreatedby())
					.createdtimestamp(ZonedDateTime.now()).modifiedby(startupteamDetailsModel.getModifiedby())
					.modifiedtimestamp(ZonedDateTime.now()).build();
			startupteamDetailsActivityModellist.add(startupteamDetailsActivityModel);
		}
		startupteamDetailsActivityRepository.saveAll(startupteamDetailsActivityModellist);
	}

	@Async
	public void startupFddDetailsActivitySave(StartupFddDetailsModel startupFddDetailsModel) {

		StartupFddDetailsActivityModel startupFddDetailsActivityModel = StartupFddDetailsActivityModel.builder()
				.startupapplicationid(startupFddDetailsModel.getStartupapplicationid())
				.alternatesoftwaredocname(startupFddDetailsModel.getAlternatesoftwaredocname())
				.tieupdocname(startupFddDetailsModel.getTieupdocname())
				.customerprofitdocname(startupFddDetailsModel.getCustomerprofitdocname())
				.resigneddirectorsdocname(startupFddDetailsModel.getResigneddirectorsdocname())
				.businessplandocname(startupFddDetailsModel.getBusinessplandocname())
				.cashflowstatementdocname(startupFddDetailsModel.getCashflowstatementdocname())
				.existingfddreportdocname(startupFddDetailsModel.getExistingfddreportdocname())
				.shadocname(startupFddDetailsModel.getShadocname())
				.valuationcertificatedocname(startupFddDetailsModel.getValuationcertificatedocname())
				.physicalverificationdocname(startupFddDetailsModel.getPhysicalverificationdocname())
				.bankfacilitydocname(startupFddDetailsModel.getBankfacilitydocname())
				.rentalagreementdocname(startupFddDetailsModel.getRentalagreementdocname())
				.advancepolicydocname(startupFddDetailsModel.getAdvancepolicydocname())
				.esopdocname(startupFddDetailsModel.getEsopdocname())
				.loandeclarationdocname(startupFddDetailsModel.getLoandeclarationdocname())
				.liabilityclaimdocname(startupFddDetailsModel.getLiabilityclaimdocname())
				.ongoinglitigationdocname(startupFddDetailsModel.getOngoinglitigationdocname())
				.pricingpolicydocname(startupFddDetailsModel.getPricingpolicydocname())
				.keycustomerdocname(startupFddDetailsModel.getKeycustomerdocname())
				.internalcontrolsysdocname(startupFddDetailsModel.getInternalcontrolsysdocname())
				.noticesdocname(startupFddDetailsModel.getNoticesdocname())
				.prioroperations(startupFddDetailsModel.getPrioroperations())
				.priorentity(startupFddDetailsModel.getPriorentity())
				.othernecessarydoc(startupFddDetailsModel.getOthernecessarydoc())
				.majordisputedocname(startupFddDetailsModel.getMajordisputedocname()).active(true)
				.createdby(startupFddDetailsModel.getCreatedby()).createdtime(ZonedDateTime.now())
				.modifiedby(startupFddDetailsModel.getModifiedby()).modifiedtime(ZonedDateTime.now()).build();

		startupFddDetailsActivityRepository.save(startupFddDetailsActivityModel);
	}

	@Async
	public void startupInsurancePoliciesActivitySave(StartupInsurancePoliciesModel startupInsurancePoliciesModel) {

		StartupInsurancePoliciesActivityModel startupInsurancePoliciesActivityModel = StartupInsurancePoliciesActivityModel
				.builder().startupapplicationid(startupInsurancePoliciesModel.getStartupapplicationid())
				.value(startupInsurancePoliciesModel.getValue()).premium(startupInsurancePoliciesModel.getPremium())
				.date(startupInsurancePoliciesModel.getDate()).insured(startupInsurancePoliciesModel.getInsured())
				.active(true).createdby(startupInsurancePoliciesModel.getCreatedby())
				.createdtimestamp(ZonedDateTime.now()).modifiedby(startupInsurancePoliciesModel.getModifiedby())
				.modifiedtimestamp(ZonedDateTime.now()).build();

		startupInsurancePoliciesActivityRepository.save(startupInsurancePoliciesActivityModel);
	}

	@Async
	public void startupLabourLawActivitySave(List<StartupLabourLawModel> startupLabourLawModelList) {

		List<StartupLabourLawActivityModel> startupLabourLawActivityModellist = new ArrayList<>();
		for (StartupLabourLawModel startupLabourLawModel : startupLabourLawModelList) {
			StartupLabourLawActivityModel startupLabourLawActivityModel = StartupLabourLawActivityModel.builder()
					.startupapplicationid(startupLabourLawModel.getStartupapplicationid())
					.act(startupLabourLawModel.getAct()).obtained(startupLabourLawModel.getObtained())
					.validity(startupLabourLawModel.getValidity()).status(startupLabourLawModel.getStatus())
					.active(true).createdby(startupLabourLawModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupLabourLawModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();
			startupLabourLawActivityModellist.add(startupLabourLawActivityModel);
		}
		startupLabourLawActivityRepository.saveAll(startupLabourLawActivityModellist);
	}

	@Async
	public void startupLddDetailsActivitySave(StartupLddDetailsModel startupLddDetailsModel) {

		StartupLddDetailsActivityModel startupLddDetailsActivityModel = StartupLddDetailsActivityModel.builder()
				.startupapplicationid(startupLddDetailsModel.getStartupapplicationid())
				.nonresidentshareholder(startupLddDetailsModel.getNonresidentshareholder())
				.nonresidentshareholderdoc(startupLddDetailsModel.getNonresidentshareholderdoc())
				.femacompliances(startupLddDetailsModel.getFemacompliances())
				.technologyusagefees(startupLddDetailsModel.getTechnologyusagefees())
				.technologyusagefeesdoc(startupLddDetailsModel.getTechnologyusagefeesdoc())
				.employeestockoptionplandoc(startupLddDetailsModel.getEmployeestockoptionplandoc())
				.financialstatementdoc(startupLddDetailsModel.getFinancialstatementdoc())
				.shareholderagreementsdoc(startupLddDetailsModel.getShareholderagreementsdoc())
				.insurancepolicydoc(startupLddDetailsModel.getInsurancepolicydoc())
				.licensedsoftware(startupLddDetailsModel.getLicensedsoftware())
				.statutoryregisterspcsdoc(startupLddDetailsModel.getStatutoryregisterspcsdoc())
				.rocpcsdoc(startupLddDetailsModel.getRocpcsdoc())
				.shareholderminutespcsdoc(startupLddDetailsModel.getShareholderminutespcsdoc())
				.statutoryregistersdoc(startupLddDetailsModel.getStatutoryregistersdoc())
				.rocdoc(startupLddDetailsModel.getRocdoc())
				.shareholderminutesdoc(startupLddDetailsModel.getShareholderminutesdoc()).active(true)
				.createdby(startupLddDetailsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupLddDetailsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

		startupLddDetailsActivityRepository.save(startupLddDetailsActivityModel);
	}

	@Async
	public void startupshareholdingpatternActivitySave(
			List<StartupShareHoldingPatternModel> sstartupShareHoldingPatternModelList) {

		List<StartupShareHoldingPatternActivityModel> startupShareHoldingPatternActivityModelList = new ArrayList<>();
		for (StartupShareHoldingPatternModel startupShareHoldingPatternModel : sstartupShareHoldingPatternModelList) {
			StartupShareHoldingPatternActivityModel startupShareHoldingPatternActivityModel = StartupShareHoldingPatternActivityModel
					.builder().startupapplicationid(startupShareHoldingPatternModel.getStartupapplicationid())
					.name(startupShareHoldingPatternModel.getName()).shares(startupShareHoldingPatternModel.getShares())
					.date(startupShareHoldingPatternModel.getDate())
					.foliono(startupShareHoldingPatternModel.getFoliono())
					.certfno(startupShareHoldingPatternModel.getCertfno())
					.dulystamped(startupShareHoldingPatternModel.isDulystamped()).active(true)
					.createdby(startupShareHoldingPatternModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupShareHoldingPatternModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			startupShareHoldingPatternActivityModelList.add(startupShareHoldingPatternActivityModel);
		}
		startupShareHoldingPatternActivityRepository.saveAll(startupShareHoldingPatternActivityModelList);
	}

	@Async
	public void startupStatusHistoryActivitySave(StartupStatusHistoryModel startupStatusHistoryModel) {

		StartupStatusHistoryActivityModel startupStatusHistoryActivityModel = StartupStatusHistoryActivityModel
				.builder().fromStatus(startupStatusHistoryModel.getFromStatus())
				.toStatus(startupStatusHistoryModel.getToStatus()).startupId(startupStatusHistoryModel.getStartupId())
				.active(true).createdby(startupStatusHistoryModel.getCreatedby()).createdtime(ZonedDateTime.now())
				.build();
		startupStatusHistoryActivityRepository.save(startupStatusHistoryActivityModel);
	}

	@Async
	public void companyInvestmentsOrLoanActivitySave(
			List<CompanyInvestmentsOrLoanModel> companyInvestmentsOrLoanModelList) {

		List<CompanyInvestmentsOrLoanActivityModel> companyInvestmentsOrLoanActivityModelList = new ArrayList<>();
		for (CompanyInvestmentsOrLoanModel companyInvestmentsOrLoanModel : companyInvestmentsOrLoanModelList) {

			CompanyInvestmentsOrLoanActivityModel companyInvestmentsOrLoanActivityModel = CompanyInvestmentsOrLoanActivityModel
					.builder().startupapplicationid(companyInvestmentsOrLoanModel.getStartupapplicationid())
					.name(companyInvestmentsOrLoanModel.getName()).amount(companyInvestmentsOrLoanModel.getAmount())
					.nature(companyInvestmentsOrLoanModel.getNature()).fy(companyInvestmentsOrLoanModel.getFy())
					.active(true).createdby(companyInvestmentsOrLoanModel.getCreatedby())
					.createdtimestamp(ZonedDateTime.now()).modifiedby(companyInvestmentsOrLoanModel.getModifiedby())
					.modifiedtimestamp(ZonedDateTime.now()).build();
			companyInvestmentsOrLoanActivityModelList.add(companyInvestmentsOrLoanActivityModel);
		}
		companyInvestmentsOrLoanActivityRepository.saveAll(companyInvestmentsOrLoanActivityModelList);
	}

	@Async
	public void startupOrganizationChartActivitySave(List<StartupOrganizationChartModel> startupOrganizationChartList) {

		List<StartupOrganizationChartActivityModel> startupOrganizationChartModelList = new ArrayList<>();
		for (StartupOrganizationChartModel startupOrganizationChartModel : startupOrganizationChartList) {

			StartupOrganizationChartActivityModel startupOrganizationChartActivityModel = StartupOrganizationChartActivityModel
					.builder().id(startupOrganizationChartModel.getId())
					.active(startupOrganizationChartModel.isActive()).type(startupOrganizationChartModel.getType())
					.totalemployees(startupOrganizationChartModel.getTotalemployees())
					.coveredunderpf(startupOrganizationChartModel.isCoveredunderpf())
					.startupapplicationid(startupOrganizationChartModel.getId())
					.createdby(startupOrganizationChartModel.getCreatedby())
					.createdtimestamp(startupOrganizationChartModel.getCreatedtimestamp()).build();

			startupOrganizationChartModelList.add(startupOrganizationChartActivityModel);
		}
		startupOrganizationChartActivityRepository.saveAll(startupOrganizationChartModelList);
	}

	@Async
	public void complaintsAndLitigationActivitySave(
			List<ComplaintsAndLitigationModel> complaintsAndLitigationModellist) {

		List<ComplaintsAndLitigationActivityModel> complaintsAndLitigationActivityModelList = new ArrayList<>();
		for (ComplaintsAndLitigationModel complaintsAndLitigationModel : complaintsAndLitigationModellist) {

			ComplaintsAndLitigationActivityModel complaintsAndLitigationActivityModel = ComplaintsAndLitigationActivityModel
					.builder().startupapplicationid(complaintsAndLitigationModel.getStartupapplicationid())
					.litigationnature(complaintsAndLitigationModel.getLitigationnature())
					.party(complaintsAndLitigationModel.getParty())
					.indicativeamount(complaintsAndLitigationModel.getIndicativeamount()).active(true)
					.createdby(complaintsAndLitigationModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(complaintsAndLitigationModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			complaintsAndLitigationActivityModelList.add(complaintsAndLitigationActivityModel);
		}
		complaintsAndLitigationActivityRepository.saveAll(complaintsAndLitigationActivityModelList);
	}

	@Async
	public void detailsOfBorrowingsActivitySave(List<DetailsOfBorrowingsModel> detailsOfBorrowingslist) {

		List<DetailsOfBorrowingsActivityModel> detailsOfBorrowingsActivityModelList = new ArrayList<>();
		for (DetailsOfBorrowingsModel detailsOfBorrowingsModel : detailsOfBorrowingslist) {

			DetailsOfBorrowingsActivityModel detailsOfBorrowingsActivityModel = DetailsOfBorrowingsActivityModel
					.builder().startupapplicationid(detailsOfBorrowingsModel.getStartupapplicationid())
					.date(detailsOfBorrowingsModel.getDate()).name(detailsOfBorrowingsModel.getName())
					.amount(detailsOfBorrowingsModel.getAmount()).secured(detailsOfBorrowingsModel.getSecured())
					.termsorinterest(detailsOfBorrowingsModel.getTermsorinterest())
					.dpt3filed(detailsOfBorrowingsModel.getDpt3filed()).active(true)
					.createdby(detailsOfBorrowingsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(detailsOfBorrowingsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();

			detailsOfBorrowingsActivityModelList.add(detailsOfBorrowingsActivityModel);
		}
		detailsOfBorrowingsActivityRepository.saveAll(detailsOfBorrowingsActivityModelList);
	}

	@Async
	public void immovablePropertyActivitySave(List<ImmovablePropertyModel> immovablePropertyModelList) {

		List<ImmovablePropertyActivityModel> immovablePropertyActivityModelList = new ArrayList<>();
		for (ImmovablePropertyModel immovablePropertyModel : immovablePropertyModelList) {

			ImmovablePropertyActivityModel immovablePropertyActivityModel = ImmovablePropertyActivityModel.builder()
					.startupapplicationid(immovablePropertyModel.getStartupapplicationid())
					.address(immovablePropertyModel.getAddress()).lessor(immovablePropertyModel.getLessor())
					.lease(immovablePropertyModel.getLease()).leaseterm(immovablePropertyModel.getLeaseterm())
					.active(true).createdby(immovablePropertyModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(immovablePropertyModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();
			immovablePropertyActivityModelList.add(immovablePropertyActivityModel);
		}
		immovablePropertyActivityRepository.saveAll(immovablePropertyActivityModelList);
	}

	@Async
	public void intellectualPropertyActivitySave(List<IntellectualPropertyModel> intellectualPropertyModellist) {

		List<IntellectualPropertyActivityModel> intellectualPropertyModelList = new ArrayList<>();
		for (IntellectualPropertyModel intellectualPropertyModel : intellectualPropertyModellist) {

			IntellectualPropertyActivityModel intellectualPropertyActivityModel = IntellectualPropertyActivityModel
					.builder().startupapplicationid(intellectualPropertyModel.getStartupapplicationid())
					.property(intellectualPropertyModel.getProperty()).details(intellectualPropertyModel.getDetails())
					.status(intellectualPropertyModel.getStatus()).active(true)
					.createdby(intellectualPropertyModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(intellectualPropertyModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			intellectualPropertyModelList.add(intellectualPropertyActivityModel);
		}
		intellectualPropertyActivityRepository.saveAll(intellectualPropertyModelList);
	}

	@Async
	public void materialAgreementsActivitySave(List<MaterialAgreementsModel> materialAgreementsModelList) {

		List<MaterialAgreementsActivityModel> materialAgreementsActivityModelList = new ArrayList<>();
		for (MaterialAgreementsModel materialAgreementsModel : materialAgreementsModelList) {

			MaterialAgreementsActivityModel materialAgreementsActivityModel = MaterialAgreementsActivityModel.builder()
					.startupapplicationid(materialAgreementsModel.getStartupapplicationid())
					.partyname(materialAgreementsModel.getPartyname())
					.contracttype(materialAgreementsModel.getContracttype())
					.valueperannum(materialAgreementsModel.getValueperannum())
					.validityperiod(materialAgreementsModel.getValidityperiod()).active(true)
					.createdby(materialAgreementsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(materialAgreementsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();
			materialAgreementsActivityModelList.add(materialAgreementsActivityModel);
		}
		materialAgreementsActivityRepository.saveAll(materialAgreementsActivityModelList);
	}

	@Async
	public void relatedPartyTransactionsActivitySave(
			List<RelatedPartyTransactionsModel> relatedPartyTransactionsModelList) {

		List<RelatedPartyTransactionsActivityModel> relatedPartyTransactionsActivityModelList = new ArrayList<>();
		for (RelatedPartyTransactionsModel relatedPartyTransactions : relatedPartyTransactionsModelList) {

			RelatedPartyTransactionsActivityModel relatedPartyTransactionsActivityModel = RelatedPartyTransactionsActivityModel
					.builder().startupapplicationid(relatedPartyTransactions.getStartupapplicationid())
					.name(relatedPartyTransactions.getName()).nature(relatedPartyTransactions.getNature())
					.amount(relatedPartyTransactions.getAmount()).fy(relatedPartyTransactions.getFy()).active(true)
					.createdby(relatedPartyTransactions.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(relatedPartyTransactions.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			relatedPartyTransactionsActivityModelList.add(relatedPartyTransactionsActivityModel);
		}
		relatedPartyTransactionsActivityRepository.saveAll(relatedPartyTransactionsActivityModelList);
	}

	@Async
	public void remunerationPaidToDirectorsActivitSave(
			List<RemunerationPaidToDirectorsModel> remunerationPaidToDirectorsModelList) {

		List<RemunerationPaidToDirectorsActivityModel> remunerationPaidToDirectorsActivityModelList = new ArrayList<>();
		for (RemunerationPaidToDirectorsModel remunerationPaidToDirectors : remunerationPaidToDirectorsModelList) {

			RemunerationPaidToDirectorsActivityModel remunerationPaidToDirectorsActivityModel = RemunerationPaidToDirectorsActivityModel
					.builder().startupapplicationid(remunerationPaidToDirectors.getStartupapplicationid())
					.name(remunerationPaidToDirectors.getName())
					.remuneration(remunerationPaidToDirectors.getRemuneration()).fy(remunerationPaidToDirectors.getFy())
					.date(remunerationPaidToDirectors.getDate()).active(true)
					.createdby(remunerationPaidToDirectors.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(remunerationPaidToDirectors.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();

			remunerationPaidToDirectorsActivityModelList.add(remunerationPaidToDirectorsActivityModel);
		}
		remunerationPaidToDirectorsActivityRepository.saveAll(remunerationPaidToDirectorsActivityModelList);
	}

	@Async
	public void startupPolicyActivitySave(List<StartupPolicyModel> startupPolicyList) {

		List<StartupPolicyActivityModel> startupPolicyActivityModelList = new ArrayList<>();
		for (StartupPolicyModel startupPolicyModel : startupPolicyList) {

			StartupPolicyActivityModel startupPolicyActivityModel = StartupPolicyActivityModel.builder()
					.startupapplicationid(startupPolicyModel.getStartupapplicationid())
					.name(startupPolicyModel.getName()).status(startupPolicyModel.getStatus()).active(true)
					.createdby(startupPolicyModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupPolicyModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();
			startupPolicyActivityModelList.add(startupPolicyActivityModel);
		}
		startupPolicyActivityRepository.saveAll(startupPolicyActivityModelList);
	}

	@Async
	public void panelRoundJuryActivitySave(PanelRoundJuryModel panelRoundJuryModel) {

		PanelRoundJuryActivityModel panelRoundJuryActivityModel = PanelRoundJuryActivityModel.builder()
				.panelroundsid(panelRoundJuryModel.getPanelroundsid()).juryid(panelRoundJuryModel.getJuryid())
				.juryname(panelRoundJuryModel.getJuryname()).active(true).createdby(panelRoundJuryModel.getCreatedby())
				.createdtimestamp(ZonedDateTime.now()).modifiedby(panelRoundJuryModel.getModifiedby())
				.modifiedtimestamp(ZonedDateTime.now()).build();

		panelRoundJuryActivityRepository.save(panelRoundJuryActivityModel);
	}

	@Async
	public void panelRoundJuryActivityListSave(List<PanelRoundJuryModel> panelRoundJuryModelList) {
		List<PanelRoundJuryActivityModel> panelRoundJuryActivityModelList = new ArrayList<>();
		for (PanelRoundJuryModel panelRoundJuryModel : panelRoundJuryModelList) {
			PanelRoundJuryActivityModel panelRoundJuryActivityModel = PanelRoundJuryActivityModel.builder()
					.panelroundsid(panelRoundJuryModel.getPanelroundsid()).juryid(panelRoundJuryModel.getJuryid())
					.juryname(panelRoundJuryModel.getJuryname()).active(true)
					.createdby(panelRoundJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(panelRoundJuryModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

			panelRoundJuryActivityModelList.add(panelRoundJuryActivityModel);
		}
		panelRoundJuryActivityRepository.saveAll(panelRoundJuryActivityModelList);
	}

	@Async
	public void panelRoundQuestionsJuryActivitySave(PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel) {

		PanelRoundQuestionsJuryActivityModel panelRoundQuestionsJuryActivityModel = PanelRoundQuestionsJuryActivityModel
				.builder().panelroundquestionsid(panelRoundQuestionsJuryModel.getPanelroundquestionsid())
				.panelroundjuryid(panelRoundQuestionsJuryModel.getPanelroundjuryid()).active(true)
				.createdby(panelRoundQuestionsJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(panelRoundQuestionsJuryModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
				.build();

		panelRoundQuestionsJuryActivityRepository.save(panelRoundQuestionsJuryActivityModel);
	}

	@Async
	public void panelRoundQuestionsJuryActivitySaveList(
			List<PanelRoundQuestionsJuryModel> panelRoundQuestionsJuryModelList) {

		List<PanelRoundQuestionsJuryActivityModel> panelRoundQuestionsJuryActivityModelList = new ArrayList<>();
		for (PanelRoundQuestionsJuryModel panelRoundQuestionsJuryModel : panelRoundQuestionsJuryModelList) {
			PanelRoundQuestionsJuryActivityModel panelRoundQuestionsJuryActivityModel = PanelRoundQuestionsJuryActivityModel
					.builder().panelroundquestionsid(panelRoundQuestionsJuryModel.getPanelroundquestionsid())
					.panelroundjuryid(panelRoundQuestionsJuryModel.getPanelroundjuryid()).active(true)
					.createdby(panelRoundQuestionsJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(panelRoundQuestionsJuryModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			panelRoundQuestionsJuryActivityModelList.add(panelRoundQuestionsJuryActivityModel);
		}
		panelRoundQuestionsJuryActivityRepository.saveAll(panelRoundQuestionsJuryActivityModelList);
	}

	@Async
	public void panelRoundQuestionsActivitySave(PanelRoundQuestionsModel panelRoundQuestionsModel) {

		PanelRoundQuestionsActivityModel panelRoundQuestionsActivityModel = PanelRoundQuestionsActivityModel.builder()
				.panelroundsid(panelRoundQuestionsModel.getPanelroundsid())
				.question(panelRoundQuestionsModel.getQuestion())
				.questionType(panelRoundQuestionsModel.getQuestionType()).active(true)
				.createdby(panelRoundQuestionsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(panelRoundQuestionsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

		panelRoundQuestionsActivityRepository.save(panelRoundQuestionsActivityModel);
	}

	@Async
	public void panelRoundQuestionsActivitySaveList(List<PanelRoundQuestionsModel> panelRoundQuestionsModelList) {

		List<PanelRoundQuestionsActivityModel> panelRoundQuestionsActivityModelList = new ArrayList<>();
		for (PanelRoundQuestionsModel panelRoundQuestionsModel : panelRoundQuestionsModelList) {

			PanelRoundQuestionsActivityModel panelRoundQuestionsActivityModel = PanelRoundQuestionsActivityModel
					.builder().panelroundsid(panelRoundQuestionsModel.getPanelroundsid())
					.question(panelRoundQuestionsModel.getQuestion())
					.questionType(panelRoundQuestionsModel.getQuestionType()).active(true)
					.createdby(panelRoundQuestionsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(panelRoundQuestionsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();

			panelRoundQuestionsActivityModelList.add(panelRoundQuestionsActivityModel);
		}
		panelRoundQuestionsActivityRepository.saveAll(panelRoundQuestionsActivityModelList);
	}

	@Async
	public void panelRoundsActivitySave(PanelRoundsModel panelRoundsModel) {

		PanelRoundsActivityModel panelRoundsActivityModel = PanelRoundsActivityModel.builder()
				.partnerid(panelRoundsModel.getPartnerid()).name(panelRoundsModel.getName()).active(true)
				.createdby(panelRoundsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now()).build();

		panelRoundsActivityRepository.save(panelRoundsActivityModel);
	}

	@Async
	public void startupPanelRoundJuryActivitySave(StartupPanelRoundJuryModel startupPanelRoundJury) {

		StartupPanelRoundJuryActivityModel startupPanelRoundJuryActivityModel = StartupPanelRoundJuryActivityModel
				.builder().panelroundjuryid(startupPanelRoundJury.getPanelroundjuryid())
				.startupid(startupPanelRoundJury.getStartupid())
				.questionsavgscore((int) startupPanelRoundJury.getQuestionsavgscore())
				.remarks(startupPanelRoundJury.getRemarks()).status(startupPanelRoundJury.getStatus())
				.suggestions(startupPanelRoundJury.getSuggestions()).active(true)
				.createdby(startupPanelRoundJury.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupPanelRoundJury.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

		startupPanelRoundJuryActivityRepository.save(startupPanelRoundJuryActivityModel);
	}

	@Async
	public void startupPanelRoundActivitySave(StartupPanelRoundModel startupPanel) {

		StartupPanelRoundActivityModel startupPanelRoundActivityModel = StartupPanelRoundActivityModel.builder()
				.startupid(startupPanel.getStartupid()).panelroundsid(startupPanel.getPanelroundsid())
				.avgscore(startupPanel.getAvgscore()).weightedmean(startupPanel.getWeightedmean())
				.weightedmean2(startupPanel.getWeightedmean2()).completed(startupPanel.isCompleted())
				.rank(startupPanel.getRank()).rank2(startupPanel.getRank2()).remarks(startupPanel.getRemarks())
				.status(startupPanel.getStatus()).active(true).createdby(startupPanel.getCreatedby())
				.createdtimestamp(ZonedDateTime.now()).modifiedby(startupPanel.getModifiedby())
				.modifiedtimestamp(ZonedDateTime.now()).build();

		startupPanelRoundActivityRepository.save(startupPanelRoundActivityModel);
	}

	@Async
	public void startupPanelRoundActivitySaveList(List<StartupPanelRoundModel> startupPanelList) {

		List<StartupPanelRoundActivityModel> startupPanelRoundActivityModelList = new ArrayList<>();
		for (StartupPanelRoundModel startupPanelRoundModel : startupPanelList) {

			StartupPanelRoundActivityModel startupPanelRoundActivityModel = StartupPanelRoundActivityModel.builder()
					.startupid(startupPanelRoundModel.getStartupid())
					.panelroundsid(startupPanelRoundModel.getPanelroundsid())
					.avgscore(startupPanelRoundModel.getAvgscore())
					.weightedmean(startupPanelRoundModel.getWeightedmean())
					.weightedmean2(startupPanelRoundModel.getWeightedmean2())
					.completed(startupPanelRoundModel.isCompleted()).rank(startupPanelRoundModel.getRank())
					.rank2(startupPanelRoundModel.getRank2()).remarks(startupPanelRoundModel.getRemarks())
					.status(startupPanelRoundModel.getStatus()).active(true)
					.createdby(startupPanelRoundModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupPanelRoundModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

			startupPanelRoundActivityModelList.add(startupPanelRoundActivityModel);
		}
		startupPanelRoundActivityRepository.saveAll(startupPanelRoundActivityModelList);
	}

	@Async
	public void startupPanelRoundQuestionsJuryActivitySave(
			StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel) {

		StartupPanelRoundQuestionsJuryActivityModel startupPanelRoundQuestionsJuryActivity = StartupPanelRoundQuestionsJuryActivityModel
				.builder().startupid(startupPanelRoundQuestionsJuryModel.getStartupid())
				.panelroundquestionsjuryid(startupPanelRoundQuestionsJuryModel.getPanelroundquestionsjuryid())
				.score(startupPanelRoundQuestionsJuryModel.getScore())
				.answer(startupPanelRoundQuestionsJuryModel.getAnswer())
				.remarks(startupPanelRoundQuestionsJuryModel.getRemarks()).active(true)
				.createdby(startupPanelRoundQuestionsJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupPanelRoundQuestionsJuryModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
				.build();

		startupPanelRoundQuestionsJuryActivityRepository.save(startupPanelRoundQuestionsJuryActivity);
	}

	@Async
	public void startupPanelRoundQuestionsJuryActivityListSave(
			List<StartupPanelRoundQuestionsJuryModel> startupPanelRoundQuestionsJuryModelList) {

		List<StartupPanelRoundQuestionsJuryActivityModel> startupPanelRoundQuestionsJuryActivityModelList = new ArrayList<>();
		for (StartupPanelRoundQuestionsJuryModel startupPanelRoundQuestionsJuryModel : startupPanelRoundQuestionsJuryModelList) {

			StartupPanelRoundQuestionsJuryActivityModel startupPanelRoundQuestionsJuryActivity = StartupPanelRoundQuestionsJuryActivityModel
					.builder().startupid(startupPanelRoundQuestionsJuryModel.getStartupid())
					.panelroundquestionsjuryid(startupPanelRoundQuestionsJuryModel.getPanelroundquestionsjuryid())
					.score(startupPanelRoundQuestionsJuryModel.getScore())
					.answer(startupPanelRoundQuestionsJuryModel.getAnswer())
					.remarks(startupPanelRoundQuestionsJuryModel.getRemarks()).active(true)
					.createdby(startupPanelRoundQuestionsJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupPanelRoundQuestionsJuryModel.getModifiedby())
					.modifiedtimestamp(ZonedDateTime.now()).build();
			startupPanelRoundQuestionsJuryActivityModelList.add(startupPanelRoundQuestionsJuryActivity);
		}
		startupPanelRoundQuestionsJuryActivityRepository.saveAll(startupPanelRoundQuestionsJuryActivityModelList);
	}

	@Async
	public void startupPanelRoundQuestionsActivityModelSave(
			StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel) {

		StartupPanelRoundQuestionsActivityModel startupPanelRoundQuestionsActivityModel = StartupPanelRoundQuestionsActivityModel
				.builder().startupid(startupPanelRoundQuestionsModel.getStartupid())
				.panelroundquestionsid(startupPanelRoundQuestionsModel.getPanelroundquestionsid())
				.score(startupPanelRoundQuestionsModel.getScore()).answer(startupPanelRoundQuestionsModel.getAnswer())
				.active(true).createdby(startupPanelRoundQuestionsModel.getCreatedby())
				.createdtimestamp(ZonedDateTime.now()).modifiedby(startupPanelRoundQuestionsModel.getModifiedby())
				.modifiedtimestamp(ZonedDateTime.now()).build();

		startupPanelRoundQuestionsActivityRepository.save(startupPanelRoundQuestionsActivityModel);
	}

	@Async
	public void startupPanelRoundQuestionsActivityModelSaveList(
			List<StartupPanelRoundQuestionsModel> startupPanelRoundQuestionsModelList) {

		List<StartupPanelRoundQuestionsActivityModel> startupPanelRoundQuestionsActivityModelList = new ArrayList<>();
		for (StartupPanelRoundQuestionsModel startupPanelRoundQuestionsModel : startupPanelRoundQuestionsModelList) {

			StartupPanelRoundQuestionsActivityModel startupPanelRoundQuestionsActivityModel = StartupPanelRoundQuestionsActivityModel
					.builder().startupid(startupPanelRoundQuestionsModel.getStartupid())
					.panelroundquestionsid(startupPanelRoundQuestionsModel.getPanelroundquestionsid())
					.score(startupPanelRoundQuestionsModel.getScore())
					.answer(startupPanelRoundQuestionsModel.getAnswer()).active(true)
					.createdby(startupPanelRoundQuestionsModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupPanelRoundQuestionsModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now())
					.build();
			startupPanelRoundQuestionsActivityModelList.add(startupPanelRoundQuestionsActivityModel);
		}
		startupPanelRoundQuestionsActivityRepository.saveAll(startupPanelRoundQuestionsActivityModelList);
	}

	@Async
	public void StartupJuryActivitySave(StartupJuryModel startupJuryModel) {

		StartupJuryActivityModel startupJuryActivityModel = StartupJuryActivityModel.builder()
				.startupid(startupJuryModel.getStartupid()).partnerid(startupJuryModel.getPartnerid())
				.juryid(startupJuryModel.getJuryid()).mentorthestartup(startupJuryModel.getMentorthestartup())
				.remarks(startupJuryModel.getRemarks()).recommend(startupJuryModel.getRecommend())
				.finalscore(startupJuryModel.getFinalscore()).startupname(startupJuryModel.getStartupname())
				.partnername(startupJuryModel.getPartnername()).juryname(startupJuryModel.getJuryname()).active(true)
				.createdby(startupJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
				.modifiedby(startupJuryModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

		startupJuryActivityRepository.save(startupJuryActivityModel);
	}

	@Async
	public void startupJuryActivityListSave(List<StartupJuryModel> startupJuryModelList) {

		List<StartupJuryActivityModel> startupJuryActivityModelList = new ArrayList<>();
		for (StartupJuryModel startupJuryModel : startupJuryModelList) {

			StartupJuryActivityModel startupJuryActivityModel = StartupJuryActivityModel.builder()
					.startupid(startupJuryModel.getStartupid()).partnerid(startupJuryModel.getPartnerid())
					.juryid(startupJuryModel.getJuryid()).mentorthestartup(startupJuryModel.getMentorthestartup())
					.remarks(startupJuryModel.getRemarks()).recommend(startupJuryModel.getRecommend())
					.finalscore(startupJuryModel.getFinalscore()).startupname(startupJuryModel.getStartupname())
					.partnername(startupJuryModel.getPartnername()).juryname(startupJuryModel.getJuryname())
					.active(true).createdby(startupJuryModel.getCreatedby()).createdtimestamp(ZonedDateTime.now())
					.modifiedby(startupJuryModel.getModifiedby()).modifiedtimestamp(ZonedDateTime.now()).build();

			startupJuryActivityModelList.add(startupJuryActivityModel);
		}
		startupJuryActivityRepository.saveAll(startupJuryActivityModelList);
	}

}