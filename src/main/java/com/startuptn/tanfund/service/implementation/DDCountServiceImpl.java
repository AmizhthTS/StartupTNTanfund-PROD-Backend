package com.startuptn.tanfund.service.implementation;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanModel;
import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationModel;
import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsModel;
import com.startuptn.tanfund.entitymodel.ImmovablePropertyModel;
import com.startuptn.tanfund.entitymodel.IntellectualPropertyModel;
import com.startuptn.tanfund.entitymodel.RelatedPartyTransactionsModel;
import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBranchesModel;
import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupLabourLawModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.StartupPolicyModel;
import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternModel;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupPriorityDocuments;
import com.startuptn.tanfund.repository.CompanyInvestmentsOrLoanRepository;
import com.startuptn.tanfund.repository.ComplaintsAndLitigationRepository;
import com.startuptn.tanfund.repository.DetailsOfBorrowingsRepository;
import com.startuptn.tanfund.repository.ImmovablePropertyRepository;
import com.startuptn.tanfund.repository.IntellectualPropertyRepository;
import com.startuptn.tanfund.repository.RelatedPartyTransactionsRepository;
import com.startuptn.tanfund.repository.RemunerationDirectorsRepository;
import com.startuptn.tanfund.repository.ShareHoldingPatternsRepository;
import com.startuptn.tanfund.repository.StartupBranchesRepository;
import com.startuptn.tanfund.repository.StartupDirectorsIntCompaniesRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupFddDetailsRepository;
import com.startuptn.tanfund.repository.StartupLabourLawRepository;
import com.startuptn.tanfund.repository.StartupLddDetailsRepository;
import com.startuptn.tanfund.repository.StartupPatentsRepository;
import com.startuptn.tanfund.repository.StartupPolicyRepository;
import com.startuptn.tanfund.repository.StartupPriorityDocumentsRepository;
import com.startuptn.tanfund.repository.StartupTeamDetailsRepository;
import com.startuptn.tanfund.service.DDCountService;

@Service
public class DDCountServiceImpl implements DDCountService {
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
	private StartupDocumentsRespository startupDocumentsRespository;

//	@Autowired
//	private MaterialAgreementsRepository materialAgreementsRepository;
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
//	@Autowired
//	private StartupApplicationRepository startupApplicationRepository;
	@Autowired
	private StartupBranchesRepository startupBranchesRepository;
	@Autowired
	private StartupTeamDetailsRepository startupTeamDetailsRepository;

	@Autowired
	private StartupPatentsRepository startupPatentsRepository;

//	@Autowired
//	private VendorRepository vendorRepository;

	@Autowired
	private StartupFddDetailsRepository startupFddDetailsRepository;

	@Autowired
	private StartupPriorityDocumentsRepository fDDPriorityDocumentsRepository;

	@Autowired
	private StartupLddDetailsRepository startupLddDetailsRepository;

	public int getLddDetailsCount(StartupApplicationModel startupApplicationModel) {
		int lddcount = 4;

		if (startupApplicationModel.getAddress() != null) {
			lddcount = lddcount + 1;
		}
		if (startupApplicationModel.getIncorporateddate() != null) {
			lddcount = lddcount + 1;
		}
		if (startupApplicationModel.getMoadocname() != null && !startupApplicationModel.getMoadocname().isEmpty()) {
			lddcount = lddcount + 1;
		}
		StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
//		if (startupLddDetailsModel.getNonresidentshareholder() != null) {
//			lddcount = lddcount + 1;
//		}
//		if (startupLddDetailsModel.getFemacompliances() != null) {
//		lddcount = lddcount + 1;
//	}
//	if (startupLddDetailsModel.getTechnologyusagefees() != null) {
//		lddcount = lddcount + 1;
//	}
//		if (startupLddDetailsModel.getLicensedsoftware() != null) {
//		lddcount = lddcount + 1;
//	}

		if (startupLddDetailsModel != null) {
			if (startupLddDetailsModel.getNonresidentshareholderdoc() != null
					&& !startupLddDetailsModel.getNonresidentshareholderdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getTechnologyusagefeesdoc() != null
					&& !startupLddDetailsModel.getTechnologyusagefeesdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getEmployeestockoptionplandoc() != null
					&& !startupLddDetailsModel.getEmployeestockoptionplandoc().isEmpty()) { // Added field
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getFinancialstatementdoc() != null
					&& !startupLddDetailsModel.getFinancialstatementdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getShareholderagreementsdoc() != null
					&& !startupLddDetailsModel.getShareholderagreementsdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getInsurancepolicydoc() != null
					&& !startupLddDetailsModel.getInsurancepolicydoc().isEmpty()) {
				lddcount = lddcount + 1;
			}

			if (startupLddDetailsModel.getStatutoryregisterspcsdoc() != null
					&& !startupLddDetailsModel.getStatutoryregisterspcsdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getRocpcsdoc() != null && !startupLddDetailsModel.getRocpcsdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getShareholderminutespcsdoc() != null
					&& !startupLddDetailsModel.getShareholderminutespcsdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getStatutoryregistersdoc() != null
					&& !startupLddDetailsModel.getStatutoryregistersdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getRocdoc() != null && !startupLddDetailsModel.getRocdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
			if (startupLddDetailsModel.getShareholderminutesdoc() != null
					&& !startupLddDetailsModel.getShareholderminutesdoc().isEmpty()) {
				lddcount = lddcount + 1;
			}
		}
		StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
				.findByStartupidAndActive(startupApplicationModel.getId(), true);
		if (startupDocumentsModel != null) {
			if (startupDocumentsModel.getEmploymentagreedoc() != null) {
				lddcount = lddcount + 1;
			}
			if (startupDocumentsModel.getAoadoc() != null) {
				lddcount = lddcount + 1;

			}

		}

		List<StartupPatentsModel> startupPatentsList = startupPatentsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupPatentsList != null && startupPatentsList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<StartupBranchesModel> startupBranchesList = startupBranchesRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupBranchesList != null && startupBranchesList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<IntellectualPropertyModel> intellectualPropertyList = intellectualPropertyRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (intellectualPropertyList != null && intellectualPropertyList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<ImmovablePropertyModel> immovablePropertiesList = immovablePropertyRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (immovablePropertiesList != null && immovablePropertiesList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<ComplaintsAndLitigationModel> complaintsAndLitigationList = complaintsAndLitigationRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (complaintsAndLitigationList != null && complaintsAndLitigationList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<StartupTeamDetailsModel> startupTeamDetailsList = startupTeamDetailsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupTeamDetailsList != null && startupTeamDetailsList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<StartupLabourLawModel> startupLabourLawList = startupLabourLawRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupLabourLawList != null && startupLabourLawList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<StartupPolicyModel> startupPolicyList = startupPolicyRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupPolicyList != null && startupPolicyList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<StartupShareHoldingPatternModel> startupShareHoldPatternModelList = shareHoldingPatternsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupShareHoldPatternModelList != null && startupShareHoldPatternModelList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<StartupDirectorsIntCompaniesModel> startupDirectorsIntCompaniesModelList = startupDirectorsIntCompaniesRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupDirectorsIntCompaniesModelList != null && startupDirectorsIntCompaniesModelList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<RemunerationPaidToDirectorsModel> remunerationPaidToDirectorsModelList = remunerationDirectorsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (remunerationPaidToDirectorsModelList != null && remunerationPaidToDirectorsModelList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<RelatedPartyTransactionsModel> relatedPartyTransactionsModelList = relatedPartyTransactionsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (relatedPartyTransactionsModelList != null && relatedPartyTransactionsModelList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<DetailsOfBorrowingsModel> detailsOfBorrowingsModelList = detailsOfBorrowingsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (detailsOfBorrowingsModelList != null && detailsOfBorrowingsModelList.size() > 0) {
			lddcount = lddcount + 1;
		}

		List<CompanyInvestmentsOrLoanModel> companyInvestmentsOrLoanList = companyInvestmentsOrLoanRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (companyInvestmentsOrLoanList != null && companyInvestmentsOrLoanList.size() > 0) {
			lddcount = lddcount + 1;
		}

		return lddcount;
	}

	public int getFddDetailsCount(StartupApplicationModel startupApplicationModel) {
		int fddcount = 0;

		StartupFddDetailsModel startupFddDetailsModel = startupFddDetailsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupFddDetailsModel != null) {
			if (startupFddDetailsModel.getAlternatesoftwaredocname() != null
					&& !startupFddDetailsModel.getAlternatesoftwaredocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getTieupdocname() != null
					&& !startupFddDetailsModel.getTieupdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getCustomerprofitdocname() != null
					&& !startupFddDetailsModel.getCustomerprofitdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getResigneddirectorsdocname() != null
					&& !startupFddDetailsModel.getResigneddirectorsdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getBusinessplandocname() != null
					&& !startupFddDetailsModel.getBusinessplandocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getCashflowstatementdocname() != null
					&& !startupFddDetailsModel.getCashflowstatementdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getExistingfddreportdocname() != null
					&& !startupFddDetailsModel.getExistingfddreportdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getShadocname() != null && !startupFddDetailsModel.getShadocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getValuationcertificatedocname() != null
					&& !startupFddDetailsModel.getValuationcertificatedocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getPhysicalverificationdocname() != null
					&& !startupFddDetailsModel.getPhysicalverificationdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getBankfacilitydocname() != null
					&& !startupFddDetailsModel.getBankfacilitydocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getRentalagreementdocname() != null
					&& !startupFddDetailsModel.getRentalagreementdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getAdvancepolicydocname() != null
					&& !startupFddDetailsModel.getAdvancepolicydocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getEsopdocname() != null && !startupFddDetailsModel.getEsopdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getLoandeclarationdocname() != null
					&& !startupFddDetailsModel.getLoandeclarationdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getLiabilityclaimdocname() != null
					&& !startupFddDetailsModel.getLiabilityclaimdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getOngoinglitigationdocname() != null
					&& !startupFddDetailsModel.getOngoinglitigationdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getPricingpolicydocname() != null
					&& !startupFddDetailsModel.getPricingpolicydocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getKeycustomerdocname() != null
					&& !startupFddDetailsModel.getKeycustomerdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getInternalcontrolsysdocname() != null
					&& !startupFddDetailsModel.getInternalcontrolsysdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getNoticesdocname() != null
					&& !startupFddDetailsModel.getNoticesdocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
			if (startupFddDetailsModel.getMajordisputedocname() != null
					&& !startupFddDetailsModel.getMajordisputedocname().isEmpty()) {
				fddcount = fddcount + 1;
			}
		}
		List<StartupPatentsModel> startupPatentsList = startupPatentsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupPatentsList != null && startupPatentsList.size() > 0) {
			fddcount = fddcount + 1;
		}

		StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
				.findByStartupidAndActive(startupApplicationModel.getId(), true);
		if (startupDocumentsModel != null) {
			if (startupDocumentsModel.getCompanyloandoc() != null
					&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
				fddcount = fddcount + 1;
			}
		}
		return fddcount;
	}

	public int getFddPriorityDocCount(StartupApplicationModel startupApplicationModel) {

		int prioritydoccount = 0;

		if (startupApplicationModel.getMoadocname() != null && !startupApplicationModel.getMoadocname().isEmpty()) {
			prioritydoccount = prioritydoccount + 1;
		}
		StartupPriorityDocuments startupPriorityDocuments = fDDPriorityDocumentsRepository
				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
		if (startupPriorityDocuments != null) {
			if (startupPriorityDocuments.getProvfinancialdocname() != null
					&& !startupPriorityDocuments.getProvfinancialdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getMisdocname() != null
					&& !startupPriorityDocuments.getMisdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getRevenuedocname() != null
					&& !startupPriorityDocuments.getRevenuedocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getEcommercestatementdocname() != null
					&& !startupPriorityDocuments.getEcommercestatementdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getPayrolldocname() != null
					&& !startupPriorityDocuments.getPayrolldocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getSharecapitaldocname() != null
					&& !startupPriorityDocuments.getSharecapitaldocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getFixedassetsdocname() != null
					&& !startupPriorityDocuments.getFixedassetsdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getBankbalanceconfrmdocname() != null
					&& !startupPriorityDocuments.getBankbalanceconfrmdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getReceivablesdocname() != null
					&& !startupPriorityDocuments.getReceivablesdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getPayablesdocname() != null
					&& !startupPriorityDocuments.getPayablesdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getFilingsdocname() != null
					&& !startupPriorityDocuments.getFilingsdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getSecretarilarecordsdocname() != null
					&& !startupPriorityDocuments.getSecretarilarecordsdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getBillsdocname() != null
					&& !startupPriorityDocuments.getBillsdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getAccountingdatadocname() != null
					&& !startupPriorityDocuments.getAccountingdatadocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getAuditfinancialdocname() != null
					&& !startupPriorityDocuments.getAuditfinancialdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getAuditfinancialexcelname() != null
					&& !startupPriorityDocuments.getAuditfinancialexcelname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getBankstatementdocname() != null
					&& !startupPriorityDocuments.getBankstatementdocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getBankstatementexcelname() != null
					&& !startupPriorityDocuments.getBankstatementexcelname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getStatutorycompliancedocname() != null
					&& !startupPriorityDocuments.getStatutorycompliancedocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupPriorityDocuments.getBusinesscertificatedocname() != null
					&& !startupPriorityDocuments.getBusinesscertificatedocname().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
		}

		StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
				.findByStartupidAndActive(startupApplicationModel.getId(), true);
		if (startupDocumentsModel != null) {
			if (startupDocumentsModel.getStartupindiadoc() != null
					&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}
			if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {
				prioritydoccount = prioritydoccount + 1;
			}

		}

		return prioritydoccount;
	}

	public int getBddDeepDiveCount(StartupApplicationModel startupApplicationModel) {

		int bddCount = 1;
		if (startupApplicationModel.getUdayamcertificatename() != null
				&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {
			bddCount = bddCount + 1;
		}
		if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {
			if (startupApplicationModel.getPartnershipdeedname() != null
					&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {
				bddCount = bddCount + 1;
			}
		}
		if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {
			if (startupApplicationModel.getIncorpcertificatename() != null
					&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
				bddCount = bddCount + 1;
			}

			if (startupApplicationModel.getMoadocname() != null && !startupApplicationModel.getMoadocname().isEmpty()) {
				bddCount = bddCount + 1;
			}
		}
		StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
				.findByStartupidAndActive(startupApplicationModel.getId(), true);
		if (startupDocumentsModel != null) {
			if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
					&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
					&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getDisofrelaparty() != null
					&& !startupDocumentsModel.getDisofrelaparty().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getQuotationsdoc() != null
					&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getTextsummarydoc() != null
					&& !startupDocumentsModel.getTextsummarydoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getAuditfinancialdoc() != null
					&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getStartupindiadoc() != null
					&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getGstlogin() != null && !startupDocumentsModel.getGstlogin().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getInctaxlogin() != null && !startupDocumentsModel.getInctaxlogin().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getEsichllansdoc() != null
					&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getPfchallansdoc() != null
					&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getDetailsofshopdoc() != null
					&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}

			if (startupDocumentsModel.getCompanyloandoc() != null
					&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getAuditorconfirm() != null
					&& !startupDocumentsModel.getAuditorconfirm().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getAuditorconfirmdoc() != null
					&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}
			if (startupDocumentsModel.getEmployeebreakup() != null
					&& !startupDocumentsModel.getEmployeebreakup().isEmpty()) {
				bddCount = bddCount + 1;
			}

			if (startupDocumentsModel.getDetailsofprofdoc() != null
					&& !startupDocumentsModel.getDetailsofprofdoc().isEmpty()) {
				bddCount = bddCount + 1;
			}

			if (startupDocumentsModel.getBusinessplandoc() != null
					&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {
				bddCount = bddCount + 1;
			}

//		List<VendorModel> vendorModelList = vendorRepository
//				.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
//		if (vendorModelList != null && vendorModelList.size() > 0) {
//			bddCount = bddCount + 1;
//		}

			if (startupApplicationModel.getEntitytype().equalsIgnoreCase("LLP")) {
				if (startupDocumentsModel.getLlpincorporationdoc() != null
						&& !startupDocumentsModel.getLlpincorporationdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getLlpagreedoc() != null
						&& !startupDocumentsModel.getLlpagreedoc().isEmpty()) {
					bddCount = bddCount + 1;
				}

				if (startupDocumentsModel.getDpinofalldesigpartners() != null
						&& !startupDocumentsModel.getDpinofalldesigpartners().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getFillipdoc() != null && !startupDocumentsModel.getFillipdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getRunllpdoc() != null && !startupDocumentsModel.getRunllpdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getForm3llpdoc() != null
						&& !startupDocumentsModel.getForm3llpdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getForm8sasdoc() != null
						&& !startupDocumentsModel.getForm8sasdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getForm11llpdoc() != null
						&& !startupDocumentsModel.getForm11llpdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getEmploymentagreedoc() != null
						&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
					bddCount = bddCount + 1;
				}

			}
			if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {

				if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getDinnos() != null && !startupDocumentsModel.getDinnos().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getDir3kycdoc() != null && !startupDocumentsModel.getDir3kycdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getInc20adoc() != null && !startupDocumentsModel.getInc20adoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getFormaocdoc() != null && !startupDocumentsModel.getFormaocdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getFormmgtdoc() != null && !startupDocumentsModel.getFormmgtdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getFormdptdoc() != null && !startupDocumentsModel.getFormdptdoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
				if (startupDocumentsModel.getEmploymentagreedoc() != null
						&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {
					bddCount = bddCount + 1;
				}
			}
		}
		return bddCount;
	}

}