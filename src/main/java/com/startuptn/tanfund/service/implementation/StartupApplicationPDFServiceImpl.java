package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;

import com.lowagie.text.DocumentException;
import com.startuptn.tanfund.entitymodel.AnnualFilingsLast3YearsModel;
import com.startuptn.tanfund.entitymodel.AwardsModel;
import com.startuptn.tanfund.entitymodel.BusinessSpecificLicenseModel;
import com.startuptn.tanfund.entitymodel.CompanyInsurancePolicyModel;
import com.startuptn.tanfund.entitymodel.CompanyInvestmentsOrLoanModel;
import com.startuptn.tanfund.entitymodel.CompanyMeetingsModel;
import com.startuptn.tanfund.entitymodel.CompanyRocFiledModel;
import com.startuptn.tanfund.entitymodel.CompanyStatutoryRegisterModel;
import com.startuptn.tanfund.entitymodel.ComplaintsAndLitigationModel;
import com.startuptn.tanfund.entitymodel.DetailsOfBorrowingsModel;
import com.startuptn.tanfund.entitymodel.ExistingAuditorAppointmentModel;
import com.startuptn.tanfund.entitymodel.ImmovablePropertyModel;
import com.startuptn.tanfund.entitymodel.IntellectualPropertyModel;
import com.startuptn.tanfund.entitymodel.InvestmentCPDocumentsModel;
import com.startuptn.tanfund.entitymodel.InvestmentCSDocumentsModel;
import com.startuptn.tanfund.entitymodel.LeaseRentalAgreementsModel;
import com.startuptn.tanfund.entitymodel.MaterialAgreementsModel;
import com.startuptn.tanfund.entitymodel.RelatedPartyTransactionsModel;
import com.startuptn.tanfund.entitymodel.RemunerationPaidToDirectorsModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBranchesModel;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerModel;
import com.startuptn.tanfund.entitymodel.StartupCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupDirectorsIntCompaniesModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupFundUtilizationModel;
import com.startuptn.tanfund.entitymodel.StartupLabourLawModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationChartModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.StartupPolicyModel;
import com.startuptn.tanfund.entitymodel.StartupShareHoldingPatternModel;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.VendorModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupPriorityDocuments;
import com.startuptn.tanfund.repository.*;
import com.startuptn.tanfund.service.StartupApplicationPDFService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtilV2;
import com.startuptn.tanfund.util.GeneralConfigUtil;

@Configuration
@EnableAsync(proxyTargetClass = true)
public class StartupApplicationPDFServiceImpl implements StartupApplicationPDFService {

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private StartupPatentsRepository startupPatentsRepository;

	@Autowired
	private StartupMarketCompetitorsRepository startupMarketCompetitorsRepository;

	@Autowired
	private StartupCompetitorsRepository startupCompetitorsRepository;

	@Autowired
	private StartupTeamDetailsRepository startupTeamDetailsRepository;

	@Autowired
	private StartupBusinessCustomerRepository startupBusinessCustomerRepository;

	@Autowired
	private AwardsRepository awardsRepository;

	@Autowired
	private StartupFundHistoryRepository startupFundHistoryRepository;

	@Autowired
	private VendorRepository vendorRepository;

	@Autowired
	private StartupFddDetailsRepository startupFddDetailsRepository;

	@Autowired
	private StartupPriorityDocumentsRepository fDDPriorityDocumentsRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private StartupLddDetailsRepository startupLddDetailsRepository;

	@Autowired
	private StartupBranchesRepository startupBranchesRepository;

	@Autowired
	private StartupPolicyRepository startupPolicyRepository;

	@Autowired
	private StartupLabourLawRepository startupLabourLawRepository;

	@Autowired
	private StartupOrganizationChartRepository startupOrganizationChartRepository;

	@Autowired
	private ComplaintsAndLitigationRepository complaintsAndLitigationRepository;

	@Autowired
	private ImmovablePropertyRepository immovablePropertyRepository;

	@Autowired
	private IntellectualPropertyRepository intellectualPropertyRepository;

	@Autowired
	private MaterialAgreementsRepository materialAgreementsRepository;

	@Autowired
	private ShareHoldingPatternsRepository shareHoldingPatternsRepository;

	@Autowired
	private StartupDirectorsIntCompaniesRepository startupDirectorsIntCompaniesRepository;

	@Autowired
	private RemunerationDirectorsRepository remunerationDirectorsRepository;

	@Autowired
	private RelatedPartyTransactionsRepository relatedPartyTransactionsRepository;

	@Autowired
	private DetailsOfBorrowingsRepository detailsOfBorrowingsRepository;

	@Autowired
	private CompanyInvestmentsOrLoanRepository companyInvestmentsOrLoanRepository;

	@Autowired
	private StartupFundUtilizationRepository startupFundUtilizationRepository;

	@Autowired
	private GeneralConfigUtil generalConfigUtil;

	@Autowired
	private LeaseRentalAgreementsRepository leaseRentalAgreementsRepository;

	@Autowired
	private BusinessSpecificLicenseRepository businessSpecificLicenseRepository;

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

	public LinkedHashMap<String, byte[]> startupDetailsPdf(StartupApplicationModel startupApplicationModel,
			UserModel userModel) {
		Context context = new Context();
		ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
		templateResolver.setSuffix(".html");
		LinkedHashMap<String, byte[]> hashmap = new LinkedHashMap<>();
		List<Map<String, String>> treeMapList = new ArrayList<>();
		List<Map<String, String>> mapList = new ArrayList<>();
		String image = "";
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		// Generate PDF content from startupApplicationModel
		if (startupApplicationModel != null) {
			try {
				if (startupApplicationModel.getStartuplogoname() != null
						&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
					byte[] imageBytes = awsUtil
							.getByteArrayFromImageS3Bucket(startupApplicationModel.getStartuplogoname());
					image = Base64.getEncoder().encodeToString(imageBytes);
				}

			} catch (IOException e) {
				e.getMessage();
			}

			Map<String, String> treeMap = new TreeMap<>();
			treeMap.put("imageUrl", image);
			treeMap.put("name", userModel.getName() != null ? userModel.getName() : " - ");
			treeMap.put("email", userModel.getEmail() != null ? userModel.getEmail() : " - ");
			treeMap.put("phone", userModel.getPhone() != null ? userModel.getPhone() : " - ");
			treeMap.put("member",
					userModel.getCreatedtimestamp() != null ? formatter.format(userModel.getCreatedtimestamp())
							: " - ");
			treeMap.put("LegalEntity",
					startupApplicationModel.getEntitytype() != null ? startupApplicationModel.getEntitytype() : " - ");
			treeMap.put("CIN",
					startupApplicationModel.getCertificatenumber() != null
							&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")
									? startupApplicationModel.getCertificatenumber()
									: " - ");
			treeMap.put("DPIITRegistered", startupApplicationModel.getDpiitregistered() != null
					&& startupApplicationModel.getDpiitregistered() == true ? "Yes" : "No");

			treeMap.put("Country",
					startupApplicationModel.getCountry() != null ? startupApplicationModel.getCountry() : " - ");
			treeMap.put("State",
					startupApplicationModel.getState() != null ? startupApplicationModel.getState() : " - ");
			treeMap.put("City", startupApplicationModel.getCity() != null ? startupApplicationModel.getCity() : " - ");
			treeMap.put("Pincode",
					startupApplicationModel.getPincode() > 0 ? String.valueOf(startupApplicationModel.getPincode())
							: " - ");
			treeMap.put("Address",
					startupApplicationModel.getAddress() != null ? startupApplicationModel.getAddress() : " - ");
			treeMap.put("Brief",
					startupApplicationModel.getBriefstartupdescription() != null
							? startupApplicationModel.getBriefstartupdescription()
							: " - ");
			treeMap.put("CompanyName",
					startupApplicationModel.getCompanyregisteredname() != null
							? startupApplicationModel.getCompanyregisteredname()
							: " - ");
			treeMap.put("Uniqueness",
					startupApplicationModel.getUniquedesc() != null ? startupApplicationModel.getUniquedesc() : " - ");
			treeMap.put("LinkedIn",
					startupApplicationModel.getLinkedin() != null && !startupApplicationModel.getLinkedin().isEmpty()
							? startupApplicationModel.getLinkedin()
							: " - ");
			treeMap.put("FundingProjection",
					startupApplicationModel.getFundprojection() != null ? startupApplicationModel.getFundprojection()
							: " - ");
			treeMap.put("RevenueGenerated",
					startupApplicationModel.getAnnualrevenue() != null ? startupApplicationModel.getAnnualrevenue()
							: " - ");
			treeMap.put("FundingExpected",
					startupApplicationModel.getExpectedfunding() != null ? startupApplicationModel.getExpectedfunding()
							: " - ");
			treeMap.put("DPIITNumber",
					startupApplicationModel.getDpiitregnumber() != null
							&& !startupApplicationModel.getDpiitregnumber().isEmpty()
									? startupApplicationModel.getDpiitregnumber()
									: " - ");
			treeMap.put("IncorporateDate",
					startupApplicationModel.getIncorporateddate() != null
							? startupApplicationModel.getIncorporateddate()
							: " - ");
			treeMap.put("PAN",
					startupApplicationModel.getPannumber() != null ? startupApplicationModel.getPannumber() : " - ");

			// Founders Info
			List<StartupFoundersModel> startupFoundersList = startupFoundersRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersList != null && startupFoundersList.size() > 0) {
				for (int i = 0; i < startupFoundersList.size(); i++) {
					StartupFoundersModel founder = startupFoundersList.get(i);
					Map<String, String> map = new TreeMap<>();
					map.put("sno", String.valueOf(i + 1));
					map.put("Name", founder.getName() != null ? founder.getName() : " - ");
					map.put("Email", founder.getEmail() != null ? founder.getEmail() : " - ");
					map.put("Phone", founder.getPhone() != null ? founder.getPhone() : " - ");
					map.put("Gender", founder.getGender() != null ? founder.getGender() : " - ");
					map.put("Community", founder.getCommunity() != null ? founder.getCommunity() : " - ");
					map.put("differentlyabled", founder.isDifferentlyabled() ? "Yes" : " No ");
					map.put("caste", founder.getCaste() != null ? founder.getCaste() : " - ");
					map.put("CommunityCertificateNo",
							founder.getCommunitycertificateno() != null ? founder.getCommunitycertificateno() : " - ");
					map.put("shareholdpercent",
							founder.getCumulativepercent() != null ? founder.getCumulativepercent() : " - ");
					map.put("PanNo", founder.getPannumber() != null ? founder.getPannumber() : " - ");
					map.put("PassportNo", founder.getPassport() != null ? founder.getPassport() : " - ");
					mapList.add(map);

					try {
						if (founder.getPandocname() != null && !founder.getPandocname().isEmpty()) {
							byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(founder.getPandocname());
							String fileName = founder.getName() + "-FounderPan-" + founder.getPandocname();
							hashmap.put(fileName, fileBytes);
						}
						if (founder.getCommunitycertificate() != null && !founder.getCommunitycertificate().isEmpty()) {
							byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(founder.getCommunitycertificate());
							String fileName = founder.getName() + "-FounderCC-" + founder.getCommunitycertificate();
							hashmap.put(fileName, fileBytes);
						}
						if (founder.getPassportdocname() != null && !founder.getPassportdocname().isEmpty()) {
							byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(founder.getPassportdocname());
							String fileName = founder.getName() + "-FounderPassport-" + founder.getPassportdocname();
							hashmap.put(fileName, fileBytes);
						}
					} catch (IOException e) {
						e.getMessage();
					}

				}
			}
			treeMap.put("Question",
					"Have you been or are you currently incubated at any Startup Incubation Center or part of an accelerator program?");
			treeMap.put("Answer",
					startupApplicationModel.getIncubationcentername() != null
							? "Yes," + startupApplicationModel.getIncubationcentername()
							: "No");

			treeMapList.add(treeMap);

			context.setVariable("Startups", treeMapList);
			context.setVariable("Founders", mapList);

			// Process HTML template
			TemplateEngine templateEngine = new TemplateEngine();
			templateEngine.setTemplateResolver(templateResolver);
			String html = templateEngine.process("Startups", context);

			try {
				// Convert HTML to PDF
				ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
				ITextRenderer renderer = new ITextRenderer();
				renderer.setDocumentFromString(html);
				renderer.layout();
				renderer.createPDF(outputStream);
				outputStream.close();
				byte[] pdfBytes = outputStream.toByteArray();

				DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
				String currentDateTime = dateFormatter.format(new Date());
				String filename = "Startups_" + currentDateTime + ".pdf";
				hashmap.put(filename, pdfBytes);

				if (startupApplicationModel.getPitchdeckname() != null
						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
					byte[] fileBytes = awsUtil
							.getByteArrayFromImageS3Bucket(startupApplicationModel.getPitchdeckname());
					String fileName = "pitchdeck_" + startupApplicationModel.getPitchdeckname();
					hashmap.put(fileName, fileBytes);
				}
				if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {
					if (startupApplicationModel.getMoadocname() != null
							&& !startupApplicationModel.getMoadocname().isEmpty()) {
						byte[] fileBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getMoadocname());
						String fileName = "MOA_" + startupApplicationModel.getMoadocname();
						hashmap.put(fileName, fileBytes);
					}
					if (startupApplicationModel.getIncorpcertificatename() != null
							&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
						byte[] fileBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getIncorpcertificatename());
						String fileName = "CIN_" + startupApplicationModel.getIncorpcertificatename();
						hashmap.put(fileName, fileBytes);
					}
				}

				if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {
					if (startupApplicationModel.getPartnershipdeedname() != null
							&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {
						byte[] fileBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getPartnershipdeedname());
						String fileName = "PartnerDeed_" + startupApplicationModel.getPartnershipdeedname();
						hashmap.put(fileName, fileBytes);
					}

				}
				if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Proprietorship")) {
					if (startupApplicationModel.getUdayamcertificatename() != null
							&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {
						byte[] fileBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getUdayamcertificatename());
						String fileName = "Udyam_" + startupApplicationModel.getUdayamcertificatename();
						hashmap.put(fileName, fileBytes);
					}
				}
				if (startupApplicationModel.getDpiitregistered() != null
						&& startupApplicationModel.getDpiitregistered() == true) {
					if (startupApplicationModel.getDpiitcertificatename() != null
							&& !startupApplicationModel.getDpiitcertificatename().isEmpty()) {
						byte[] fileBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getDpiitcertificatename());
						String fileName = "DPIIT_" + startupApplicationModel.getDpiitcertificatename();
						hashmap.put(fileName, fileBytes);
					}
				}

			} catch (IOException | DocumentException e) {
				e.getMessage();
			}
		}
		return hashmap;
	}

	@Async
	public void allDocuments(StartupApplicationModel startupApplicationModel, UserModel userModel,
			UserModel scstTeamUserModel) {
		try {
			String noDocPng = generalConfigUtil.nodocpng();
			long roleid = scstTeamUserModel.getRoleid();
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(userModel.getId(), 2, "scst", true);
			int status = 0;
			if (startupPartnerModel != null) {
				status = startupPartnerModel.getSelected();
			}
			LinkedHashMap<String, byte[]> pdfHash = new LinkedHashMap<String, byte[]>();
			LinkedHashMap<String, byte[]> profilePdfHash = new LinkedHashMap<String, byte[]>();
			HashMap<String, byte[]> bddPdfHash = new HashMap<String, byte[]>();
			HashMap<String, byte[]> deepdivePdfHash = new HashMap<String, byte[]>();
			HashMap<String, byte[]> fddHash = new HashMap<String, byte[]>();
			HashMap<String, byte[]> lddHash = new HashMap<String, byte[]>();

			if (status >= 0) {

				Context context = new Context();

				ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
				templateResolver.setSuffix(".html");
				LinkedHashMap<String, byte[]> hashmap = new LinkedHashMap<>();
				List<Map<String, String>> treeMapList = new ArrayList<>();
				List<Map<String, String>> mapList = new ArrayList<>();
				String image = "";
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

				// Generate PDF content from startupApplicationModel
				if (startupApplicationModel != null) {
					try {
						if (startupApplicationModel.getStartuplogoname() != null
								&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
							byte[] imageBytes = awsUtil
									.getByteArrayFromImageS3Bucket(startupApplicationModel.getStartuplogoname());
							image = Base64.getEncoder().encodeToString(imageBytes);
						}

					} catch (IOException e) {
						e.getMessage();
					}

					Map<String, String> treeMap = new TreeMap<>();
					treeMap.put("imageUrl", image);
					treeMap.put("name", userModel.getName() != null ? userModel.getName() : " - ");
					treeMap.put("email", userModel.getEmail() != null ? userModel.getEmail() : " - ");
					treeMap.put("phone", userModel.getPhone() != null ? userModel.getPhone() : " - ");
					treeMap.put("member",
							userModel.getCreatedtimestamp() != null ? formatter.format(userModel.getCreatedtimestamp())
									: " - ");
					treeMap.put("LegalEntity",
							startupApplicationModel.getEntitytype() != null ? startupApplicationModel.getEntitytype()
									: " - ");
					treeMap.put("CIN",
							startupApplicationModel.getCertificatenumber() != null
									&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")
											? startupApplicationModel.getCertificatenumber()
											: " - ");
					treeMap.put("DPIITRegistered", startupApplicationModel.getDpiitregistered() != null
							&& startupApplicationModel.getDpiitregistered() == true ? "Yes" : "No");

					treeMap.put("Country",
							startupApplicationModel.getCountry() != null ? startupApplicationModel.getCountry()
									: " - ");
					treeMap.put("State",
							startupApplicationModel.getState() != null ? startupApplicationModel.getState() : " - ");
					treeMap.put("City",
							startupApplicationModel.getCity() != null ? startupApplicationModel.getCity() : " - ");
					treeMap.put("Pincode",
							startupApplicationModel.getPincode() > 0
									? String.valueOf(startupApplicationModel.getPincode())
									: " - ");
					treeMap.put("Address",
							startupApplicationModel.getAddress() != null ? startupApplicationModel.getAddress()
									: " - ");
					treeMap.put("Brief",
							startupApplicationModel.getBriefstartupdescription() != null
									? startupApplicationModel.getBriefstartupdescription()
									: " - ");
					treeMap.put("CompanyName",
							startupApplicationModel.getCompanyregisteredname() != null
									? startupApplicationModel.getCompanyregisteredname()
									: " - ");
					treeMap.put("Uniqueness",
							startupApplicationModel.getUniquedesc() != null ? startupApplicationModel.getUniquedesc()
									: " - ");
					treeMap.put("LinkedIn",
							startupApplicationModel.getLinkedin() != null
									&& !startupApplicationModel.getLinkedin().isEmpty()
											? startupApplicationModel.getLinkedin()
											: " - ");
					treeMap.put("FundingProjection",
							startupApplicationModel.getFundprojection() != null
									? startupApplicationModel.getFundprojection()
									: " - ");
					treeMap.put("RevenueGenerated",
							startupApplicationModel.getAnnualrevenue() != null
									? startupApplicationModel.getAnnualrevenue()
									: " - ");
					treeMap.put("FundingExpected",
							startupApplicationModel.getExpectedfunding() != null
									? startupApplicationModel.getExpectedfunding()
									: " - ");
					treeMap.put("DPIITNumber",
							startupApplicationModel.getDpiitregnumber() != null
									&& !startupApplicationModel.getDpiitregnumber().isEmpty()
											? startupApplicationModel.getDpiitregnumber()
											: " - ");
					treeMap.put("IncorporateDate",
							startupApplicationModel.getIncorporateddate() != null
									? startupApplicationModel.getIncorporateddate()
									: " - ");
					treeMap.put("PAN",
							startupApplicationModel.getPannumber() != null ? startupApplicationModel.getPannumber()
									: " - ");

					// Founders Info
					List<StartupFoundersModel> startupFoundersList = startupFoundersRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFoundersList != null && startupFoundersList.size() > 0) {
						for (int i = 0; i < startupFoundersList.size(); i++) {
							StartupFoundersModel founder = startupFoundersList.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("Name", founder.getName() != null ? founder.getName() : " - ");
							map.put("Email", founder.getEmail() != null ? founder.getEmail() : " - ");
							map.put("Phone", founder.getPhone() != null ? founder.getPhone() : " - ");
							map.put("Gender", founder.getGender() != null ? founder.getGender() : " - ");
							map.put("Community", founder.getCommunity() != null ? founder.getCommunity() : " - ");
							map.put("differentlyabled", founder.isDifferentlyabled() ? "Yes" : " No ");
							map.put("caste", founder.getCaste() != null ? founder.getCaste() : " - ");
							map.put("shareholdpercent",
									founder.getCumulativepercent() != null ? founder.getCumulativepercent() : " - ");
							map.put("CommunityCertificateNo",
									founder.getCommunitycertificateno() != null ? founder.getCommunitycertificateno()
											: " - ");
							map.put("PanNo", founder.getPannumber() != null ? founder.getPannumber() : " - ");
							map.put("PassportNo", founder.getPassport() != null ? founder.getPassport() : " - ");
							mapList.add(map);

							try {
								if (founder.getPandocname() != null && !founder.getPandocname().isEmpty()) {
									byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(founder.getPandocname());
									String fileName = founder.getName() + "_Founder_PAN";
									hashmap.put(fileName, fileBytes);
								}
								if (founder.getCommunitycertificate() != null
										&& !founder.getCommunitycertificate().isEmpty()) {
									byte[] fileBytes = awsUtil
											.getByteArrayFromImageS3Bucket(founder.getCommunitycertificate());
									String fileName = founder.getName() + "_Founder_CC";
									hashmap.put(fileName, fileBytes);
								}
								if (founder.getPassportdocname() != null && !founder.getPassportdocname().isEmpty()) {
									byte[] fileBytes = awsUtil
											.getByteArrayFromImageS3Bucket(founder.getPassportdocname());
									String fileName = founder.getName() + "-FounderPassport-"
											+ founder.getPassportdocname();
									hashmap.put(fileName, fileBytes);
								}
							} catch (IOException e) {
								e.getMessage();
							}

						}
					}
					treeMap.put("Question",
							"Have you been or are you currently incubated at any Startup Incubation Center or part of an accelerator program?");
					treeMap.put("Answer",
							startupApplicationModel.getIncubationcentername() != null
									&& !startupApplicationModel.getIncubationcentername().isEmpty()
											? "Yes," + startupApplicationModel.getIncubationcentername()
											: "No");

					treeMapList.add(treeMap);

					context.setVariable("Startups", treeMapList);
					context.setVariable("Founders", mapList);

					// Process HTML template
					TemplateEngine templateEngine = new TemplateEngine();
					templateEngine.setTemplateResolver(templateResolver);
					String html = templateEngine.process("Startups", context);

					try {
						// Convert HTML to PDF
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						ITextRenderer renderer = new ITextRenderer();
						renderer.setDocumentFromString(html);
						renderer.layout();
						renderer.createPDF(outputStream);
						outputStream.close();
						byte[] pdfBytes = outputStream.toByteArray();

						DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
						String currentDateTime = dateFormatter.format(new Date());
						String filename = "Startups_" + currentDateTime + ".pdf";
						hashmap.put(filename, pdfBytes);

						if (startupApplicationModel.getPitchdeckname() != null
								&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
							byte[] fileBytes = awsUtil
									.getByteArrayFromImageS3Bucket(startupApplicationModel.getPitchdeckname());
							String fileName = "pitchdeck";
							hashmap.put(fileName, fileBytes);
						}
						if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {
							if (startupApplicationModel.getMoadocname() != null
									&& !startupApplicationModel.getMoadocname().isEmpty()) {
								byte[] fileBytes = awsUtil
										.getByteArrayFromImageS3Bucket(startupApplicationModel.getMoadocname());
								String fileName = "MOA_Certificate";
								hashmap.put(fileName, fileBytes);
							}
							if (startupApplicationModel.getIncorpcertificatename() != null
									&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
								byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(
										startupApplicationModel.getIncorpcertificatename());
								String fileName = "CIN_Certificate";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {
							if (startupApplicationModel.getPartnershipdeedname() != null
									&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {
								byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(
										startupApplicationModel.getPartnershipdeedname());
								String fileName = "Partner_Deed_Certificate";
								hashmap.put(fileName, fileBytes);
							}

						}
						if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Proprietorship")) {
							if (startupApplicationModel.getUdayamcertificatename() != null
									&& !startupApplicationModel.getUdayamcertificatename().isEmpty()) {
								byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(
										startupApplicationModel.getUdayamcertificatename());
								String fileName = "Udyam_Certificate";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (startupApplicationModel.getDpiitregistered() != null
								&& startupApplicationModel.getDpiitregistered() == true) {
							if (startupApplicationModel.getDpiitcertificatename() != null
									&& !startupApplicationModel.getDpiitcertificatename().isEmpty()) {
								byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(
										startupApplicationModel.getDpiitcertificatename());
								String fileName = "DPIIT_Certificate";
								hashmap.put(fileName, fileBytes);
							}
						}

					} catch (IOException | DocumentException e) {
						e.getMessage();
					}
					profilePdfHash.putAll(hashmap);
				}
			}
			if (status > 4) {

				Context context = new Context();
				ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
				templateResolver.setSuffix(".html");
				HashMap<String, byte[]> hashmap = new LinkedHashMap<>();
				List<Map<String, String>> treeMapList = new ArrayList<>();
				List<Map<String, String>> deepdiveMapList = new ArrayList<>();
				List<Map<String, String>> patentList = new ArrayList<>();
				List<Map<String, String>> competitorsList = new ArrayList<>();
				List<Map<String, String>> awardsList = new ArrayList<>();
				List<Map<String, String>> foundersList = new ArrayList<>();
				List<Map<String, String>> teamList = new ArrayList<>();
				List<Map<String, String>> customerList = new ArrayList<>();
				List<Map<String, String>> vendorList = new ArrayList<>();
				List<Map<String, String>> fundHistoryList = new ArrayList<>();
				List<Map<String, String>> fundutils = new ArrayList<>();
				String image = "";
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

				try {
					if (startupApplicationModel.getStartuplogoname() != null
							&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
						byte[] imageBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getStartuplogoname());
						image = Base64.getEncoder().encodeToString(imageBytes);
					}

				} catch (IOException e) {
					e.getMessage();
				}

				Map<String, String> treeMap = new TreeMap<>();
				treeMap.put("imageUrl", image);
				treeMap.put("name", userModel.getName() != null && !userModel.getName().isEmpty() ? userModel.getName()
						: " Not Provided");
				treeMap.put("name", userModel.getName() != null && !userModel.getName().isEmpty() ? userModel.getName()
						: "Not Provided");

				treeMap.put("member",
						userModel.getCreatedtimestamp() != null ? formatter.format(userModel.getCreatedtimestamp())
								: "Not Provided");

				treeMap.put("CompanyName",
						startupApplicationModel.getCompanyregisteredname() != null
								&& !startupApplicationModel.getCompanyregisteredname().isEmpty()
										? startupApplicationModel.getCompanyregisteredname()
										: "Not Provided");

				treeMap.put("email",
						userModel.getEmail() != null && !userModel.getEmail().isEmpty() ? userModel.getEmail()
								: "Not Provided");

				treeMap.put("phone",
						userModel.getPhone() != null && !userModel.getPhone().isEmpty() ? userModel.getPhone()
								: "Not Provided");

				treeMap.put("LegalEntity",
						startupApplicationModel.getEntitytype() != null
								&& !startupApplicationModel.getEntitytype().isEmpty()
										? startupApplicationModel.getEntitytype()
										: "Not Provided");

				treeMap.put("StartupStage",
						startupApplicationModel.getCurrentgrowthstage() != null
								&& !startupApplicationModel.getCurrentgrowthstage().isEmpty()
										? startupApplicationModel.getCurrentgrowthstage()
										: "Not Provided");

				treeMap.put("ProblemStatement",
						startupApplicationModel.getBriefproblemstatement() != null
								&& !startupApplicationModel.getBriefproblemstatement().isEmpty()
										? startupApplicationModel.getBriefproblemstatement()
										: "Not Provided");

				treeMap.put("ProblemIdentified",
						startupApplicationModel.getProblemidentified() != null
								&& !startupApplicationModel.getProblemidentified().isEmpty()
										? startupApplicationModel.getProblemidentified()
										: "Not Provided");

				treeMap.put("ProblemImpact",
						startupApplicationModel.getProblemaffectcustomers() != null
								&& !startupApplicationModel.getProblemaffectcustomers().isEmpty()
										? startupApplicationModel.getProblemaffectcustomers()
										: "Not Provided");

				treeMap.put("ProblemSolution",
						startupApplicationModel.getBriefproposedsolution() != null
								&& !startupApplicationModel.getBriefproposedsolution().isEmpty()
										? startupApplicationModel.getBriefproposedsolution()
										: "Not Provided");

				treeMap.put("ProductOverview",
						startupApplicationModel.getOverviewofproduct() != null
								&& !startupApplicationModel.getOverviewofproduct().isEmpty()
										? startupApplicationModel.getOverviewofproduct()
										: "Not Provided");

				treeMap.put("TestingDetails", startupApplicationModel.getProductorservicetested() != null
						&& startupApplicationModel.getProductorservicetested() == true
								? (startupApplicationModel.getProductorservicetesteddesc() != null
										&& !startupApplicationModel.getProductorservicetesteddesc().isEmpty()
												? "Yes," + startupApplicationModel.getProductorservicetesteddesc()
												: "No")
								: "Not Provided");

				treeMap.put("ProductUniqueness",
						startupApplicationModel.getProductorserviceunique() != null
								&& !startupApplicationModel.getProductorserviceunique().isEmpty()
										? startupApplicationModel.getProductorserviceunique()
										: "Not Provided");

				treeMap.put("SolutionAddress",
						startupApplicationModel.getSolutionaddressproblem() != null
								&& !startupApplicationModel.getSolutionaddressproblem().isEmpty()
										? startupApplicationModel.getSolutionaddressproblem()
										: "Not Provided");

				treeMap.put("Incubationcentername",
						startupApplicationModel.getCurrentlyincubated() != null
								&& startupApplicationModel.getCurrentlyincubated() == true
										? (startupApplicationModel.getIncubationcentername() != null
												&& !startupApplicationModel.getIncubationcentername().isEmpty()
														? startupApplicationModel.getIncubationcentername()
														: "Not Provided")
										: "Not Provided");
				if (startupApplicationModel.getCurrentlyincubated() != null
						&& startupApplicationModel.getCurrentlyincubated() == true) {
					if (startupApplicationModel.getIncubationagreement() != null
							&& !startupApplicationModel.getIncubationagreement().isEmpty()) {

						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupApplicationModel.getIncubationagreement(), "profile");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "Incubation_Agreement";
							hashmap.put(fileName, fileBytes);
						}

					}
				}
				if (startupApplicationModel.getPatented() != null && startupApplicationModel.getPatented() == true) {
					List<StartupPatentsModel> startuPatentsModels = startupPatentsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startuPatentsModels != null && startuPatentsModels.size() > 0) {
						for (int i = 0; i < startuPatentsModels.size(); i++) {
							StartupPatentsModel patent = startuPatentsModels.get(i);
							String stage = "";
							if (patent.getStage() != null) {
								if (patent.getStage().equals("0")) {
									stage = "Process of Applying";
								}
								if (patent.getStage().equals("1")) {
									stage = "Applied";
								}
								if (patent.getStage().equals("2")) {
									stage = "Granted";
								}
								if (patent.getStage().equals("3")) {
									stage = "yes";
								}
							}
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("PatentName", patent.getName() != null ? patent.getName() : " - ");
							map.put("PatentDescription", patent.getNumber() != null ? patent.getNumber() : " - ");
							map.put("PatentStage", patent.getStage() != null ? stage : " - ");
							patentList.add(map);

							try {
								if (patent.getDocname() != null && !patent.getDocname().isEmpty()) {
									byte[] fileBytes = awsUtil.getByteArrayFromImageS3Bucket(patent.getDocname());
									String fileName = "Patent_Trademark_Copyright";
									hashmap.put(fileName, fileBytes);
								}

							} catch (IOException e) {
								e.getMessage();
							}
						}
					}
				}
				treeMap.put("patented",
						startupApplicationModel.getPatented() != null
								? (startupApplicationModel.getPatented() == true ? "Yes" : "No")
								: "Not Provided");

				if (startupApplicationModel.getProductorservicetested() != null
						&& startupApplicationModel.getProductorservicetested() == true) {

					byte[] fileBytes = null;
					try {
						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
								startupApplicationModel.getTestingreports(), "profile");
					} catch (IOException e) {
						e.getMessage();
					}
					if (fileBytes != null) {
						String fileName = "Testing_Report";
						hashmap.put(fileName, fileBytes);
					}

				}

				if (startupApplicationModel.getSolutionprocessdiag() != null) {

					byte[] fileBytes = null;
					try {
						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
								startupApplicationModel.getSolutionprocessdiag(), "profile");
					} catch (IOException e) {
						e.getMessage();
					}
					if (fileBytes != null) {
						String fileName = "Solution_Process_Diagram";
						hashmap.put(fileName, fileBytes);
					}

				}
				if (startupApplicationModel.getProductoverview() != null) {

					byte[] fileBytes = null;
					try {
						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
								startupApplicationModel.getProductoverview(), "profile");
					} catch (IOException e) {
						e.getMessage();
					}
					if (fileBytes != null) {
						String fileName = "ProductOrService_Overview";
						hashmap.put(fileName, fileBytes);
					}

				}
				StartupMarketCompetitorsModel startupMarketCompetitorsModel = startupMarketCompetitorsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupMarketCompetitorsModel != null) {
					treeMap.put("TargetCustomer",
							startupMarketCompetitorsModel.getTargetcustomers() != null
									&& !startupMarketCompetitorsModel.getTargetcustomers().isEmpty()
											? startupMarketCompetitorsModel.getTargetcustomers()
											: "Not Provided");

					treeMap.put("MarketSize",
							startupMarketCompetitorsModel.getMarketsize() != null
									&& !startupMarketCompetitorsModel.getMarketsize().isEmpty()
											? startupMarketCompetitorsModel.getMarketsize()
											: "Not Provided");

					treeMap.put("MarketSizeSource",
							startupMarketCompetitorsModel.getMarketsizesource() != null
									&& !startupMarketCompetitorsModel.getMarketsizesource().isEmpty()
											? startupMarketCompetitorsModel.getMarketsizesource()
											: "Not Provided");

					treeMap.put("marketStudy",
							startupMarketCompetitorsModel.getSurveysconducted() != null
									&& startupMarketCompetitorsModel.getSurveysconducted() == true
											? (startupMarketCompetitorsModel.getSurveydetail() != null
													&& !startupMarketCompetitorsModel.getSurveydetail().isEmpty()
															? "Yes," + startupMarketCompetitorsModel.getSurveydetail()
															: "Not Provided")
											: "No");

					treeMap.put("acquirecustomers",
							startupMarketCompetitorsModel.getAcquirecustomers() != null
									&& !startupMarketCompetitorsModel.getAcquirecustomers().isEmpty()
											? startupMarketCompetitorsModel.getAcquirecustomers()
											: "Not Provided");

					treeMap.put("betterthancompetitiors",
							startupMarketCompetitorsModel.getBetterthancompetitiors() != null
									&& !startupMarketCompetitorsModel.getBetterthancompetitiors().isEmpty()
											? startupMarketCompetitorsModel.getBetterthancompetitiors()
											: "Not Provided");

					List<StartupCompetitorsModel> startupCompetitorsModelList = startupCompetitorsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupCompetitorsModelList != null && startupCompetitorsModelList.size() > 0) {
						for (int i = 0; i < startupCompetitorsModelList.size(); i++) {
							StartupCompetitorsModel startupCompetitorsModel = startupCompetitorsModelList.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("CompetitorName",
									startupCompetitorsModel.getName() != null ? startupCompetitorsModel.getName()
											: " - ");
							map.put("CompetitorAdvantage",
									startupCompetitorsModel.getAdvantage() != null
											? startupCompetitorsModel.getAdvantage()
											: " - ");
							competitorsList.add(map);
						}
					}

					List<AwardsModel> awardsModelList = awardsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (awardsModelList != null && awardsModelList.size() > 0) {
						for (int i = 0; i < awardsModelList.size(); i++) {
							AwardsModel awardsModel = awardsModelList.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("awards", awardsModel.getAward() != null ? awardsModel.getAward() : " - ");
							awardsList.add(map);
						}
					}

				}

				List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
					for (int i = 0; i < startupFoundersModelList.size(); i++) {
						StartupFoundersModel startupFoundersModel = startupFoundersModelList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("FounderName",
								startupFoundersModel.getName() != null ? startupFoundersModel.getName() : " - ");
						map.put("FounderEducation",
								startupFoundersModel.getEducation() != null ? startupFoundersModel.getEducation()
										: " - ");
						map.put("FounderExperience",
								startupFoundersModel.getExperience() != null ? startupFoundersModel.getExperience()
										: " - ");
						map.put("companiesOwned",
								startupFoundersModel.getCompaniesowned() != null
										? startupFoundersModel.getCompaniesowned()
										: " - ");
						foundersList.add(map);
					}
				}
				if (startupApplicationModel.getCurrentemployeepresent() != null
						&& startupApplicationModel.getCurrentemployeepresent() == true) {

					List<StartupTeamDetailsModel> startupTeamDetailsModelList = startupTeamDetailsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupTeamDetailsModelList != null && startupTeamDetailsModelList.size() > 0) {
						for (int i = 0; i < startupTeamDetailsModelList.size(); i++) {
							StartupTeamDetailsModel startupTeamDetailsModel = startupTeamDetailsModelList.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("EmployeeName",
									startupTeamDetailsModel.getName() != null ? startupTeamDetailsModel.getName()
											: " - ");
							map.put("EmployeeRole",
									startupTeamDetailsModel.getEducation() != null
											? startupTeamDetailsModel.getEducation()
											: " - ");
							map.put("EmployeeResponsibility",
									startupTeamDetailsModel.getRole() != null ? startupTeamDetailsModel.getRole()
											: " - ");
							map.put("EmployeeEducation",
									startupTeamDetailsModel.getEducation() != null
											? startupTeamDetailsModel.getEducation()
											: " - ");

							map.put("EmployeeProfessionalExp",
									startupTeamDetailsModel.getProfessionalexperience() != null
											? startupTeamDetailsModel.getProfessionalexperience()
											: " - ");
							map.put("EmployeeRelevantExp",
									startupTeamDetailsModel.getRelevantexperience() != null
											? startupTeamDetailsModel.getRelevantexperience()
											: " - ");
							teamList.add(map);
						}
					}
				} else {
					treeMap.put("HiringEmployeeRole",
							startupApplicationModel.getEmployeeroles() != null
									&& !startupApplicationModel.getEmployeeroles().isEmpty()
											? startupApplicationModel.getEmployeeroles()
											: "Not Provided");

				}
				treeMap.put("businessmodel",
						startupApplicationModel.getBusinessmodel() != null
								&& !startupApplicationModel.getBusinessmodel().isEmpty()
										? startupApplicationModel.getBusinessmodel()
										: "Not Provided");

				treeMap.put("customeracquisitiontimeline",
						startupApplicationModel.getCustomeracquisitiontimeline() != null
								&& !startupApplicationModel.getCustomeracquisitiontimeline().isEmpty()
										? startupApplicationModel.getCustomeracquisitiontimeline()
										: "Not Provided");
				treeMap.put("deliveryoronetimesalespart",
						startupApplicationModel.isDeliveryoronetimesalespart() ? "Yes" : " No");
				treeMap.put("manufacturecomponents", startupApplicationModel.isManufacturecomponents() ? "Yes" : "No");
				treeMap.put("unitcosts",
						startupApplicationModel.getUnitcosts() != null ? startupApplicationModel.getUnitcosts() : "No");

				if (startupApplicationModel.getExistingcustomerpresent() != null
						&& startupApplicationModel.getExistingcustomerpresent() == true) {
					List<StartupBusinessCustomerModel> startupBusinessCustomerModelList = startupBusinessCustomerRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupBusinessCustomerModelList != null && startupBusinessCustomerModelList.size() > 0) {
						for (int i = 0; i < startupBusinessCustomerModelList.size(); i++) {
							StartupBusinessCustomerModel startupBusinessCustomerModel = startupBusinessCustomerModelList
									.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("customerName",
									startupBusinessCustomerModel.getName() != null
											? startupBusinessCustomerModel.getName()
											: " - ");
							map.put("customerEmail",
									startupBusinessCustomerModel.getEmail() != null
											? startupBusinessCustomerModel.getEmail()
											: " - ");
							map.put("customerPhone",
									startupBusinessCustomerModel.getPhone() != null
											? startupBusinessCustomerModel.getPhone()
											: " - ");
							map.put("customerLocation",
									startupBusinessCustomerModel.getLocation() != null
											? startupBusinessCustomerModel.getLocation()
											: " - ");
							map.put("customerCanContact",
									startupBusinessCustomerModel.getCancontact() != null
											? (startupBusinessCustomerModel.getCancontact() == true ? "Yes" : "No ")
											: "-");
							customerList.add(map);
						}
					}
				}
				treeMap.put("customeryesorno", startupApplicationModel.getExistingcustomerpresent() != null
						&& startupApplicationModel.getExistingcustomerpresent() == true ? "Yes" : " No");
				treeMap.put("letterofintent",
						startupApplicationModel.getLettersfrompotentialcustomers() != null
								&& startupApplicationModel.getLettersfrompotentialcustomers() == true ? "Yes, Aquired"
										: " No ");

				if (startupApplicationModel.getLettersfrompotentialcustomers() != null
						&& startupApplicationModel.getLettersfrompotentialcustomers() == true) {
					if (startupApplicationModel.getLetterofintent() != null
							&& !startupApplicationModel.getLetterofintent().isEmpty()) {

						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupApplicationModel.getLetterofintent(), "profile");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "Secured_Intent_Letter";
							hashmap.put(fileName, fileBytes);
						}
					}
				}
				List<StartupFundUtilizationModel> startupFundUtilizationModelList = startupFundUtilizationRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundUtilizationModelList != null && startupFundUtilizationModelList.size() > 0) {
					for (int i = 0; i < startupFundUtilizationModelList.size(); i++) {
						StartupFundUtilizationModel startupFundUtilizationModel = startupFundUtilizationModelList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Expenses",
								startupFundUtilizationModel.getExpenses() != null
										? startupFundUtilizationModel.getExpenses()
										: " - ");
						map.put("Amount",
								startupFundUtilizationModel.getAmount() != null
										? startupFundUtilizationModel.getAmount()
										: " - ");
						fundutils.add(map);
					}
				}
				List<StartupFundHistoryModel> startupFundHistoryModelList = startupFundHistoryRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundHistoryModelList != null && startupFundHistoryModelList.size() > 0) {
					for (int i = 0; i < startupFundHistoryModelList.size(); i++) {
						StartupFundHistoryModel startupFundHistoryModel = startupFundHistoryModelList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("raisefund",
								startupFundHistoryModel.getFundraised() != null
										? startupFundHistoryModel.getFundraised()
										: " - ");
						map.put("instrumenttype",
								startupFundHistoryModel.getInstrumenttype() != null
										? startupFundHistoryModel.getInstrumenttype()
										: " - ");
						map.put("externalfund",
								startupFundHistoryModel.getExternalfunding() != null
										? startupFundHistoryModel.getExternalfunding()
										: " - ");
						map.put("remarks",
								startupFundHistoryModel.getRemarks() != null ? startupFundHistoryModel.getRemarks()
										: " - ");
						fundHistoryList.add(map);
					}
				}
				treeMap.put("turnover",
						startupApplicationModel.getRevenueturnover() != null
								&& !startupApplicationModel.getRevenueturnover().isEmpty()
										? startupApplicationModel.getRevenueturnover()
										: "Not Provided");

				treeMap.put("expectedfunding",
						startupApplicationModel.getExpectedfunding() != null
								&& !startupApplicationModel.getExpectedfunding().isEmpty()
										? startupApplicationModel.getExpectedfunding()
										: "Not Provided");

				if (startupApplicationModel.getEntitytype() != null
						&& !startupApplicationModel.getEntitytype().isEmpty()
						&& startupApplicationModel.getEntitytype().equalsIgnoreCase("Registered Partnership")) {
//				if (startupApplicationModel.getPartnershipdeedname() != null
//						&& !startupApplicationModel.getPartnershipdeedname().isEmpty()) {
//
//					byte[] fileBytes = null;
//					try {
//						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
//								startupApplicationModel.getPartnershipdeedname(), "profile");
//					} catch (IOException e) {
//						e.getMessage();
//					}
//					if (fileBytes != null) {
//						String fileName = "Partner_Deed";
//						hashmap.put(fileName, fileBytes);
//					}
//
//				}
				}

				Map<String, String> deepdivemap = new TreeMap<>();

				StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
						.findByStartupidAndActive(startupApplicationModel.getId(), true);

				AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
				if (startupDocumentsModel != null) {
					String gstUsername = "Not Provided";
					String gstPassword = "Not Provided";
					if (startupDocumentsModel.getGstlogin() != null && !startupDocumentsModel.getGstlogin().isEmpty()) {
						gstUsername = aesUtil.decrypt(startupDocumentsModel.getGstlogin());
					}

					if (startupDocumentsModel.getGstpassword() != null
							&& !startupDocumentsModel.getGstpassword().isEmpty()) {
						gstPassword = aesUtil.decrypt(startupDocumentsModel.getGstpassword());
					}

					String taxUsername = "Not Provided";
					String taxPassword = "Not Provided";
					if (startupDocumentsModel.getInctaxlogin() != null
							&& !startupDocumentsModel.getInctaxlogin().isEmpty()) {
						taxUsername = aesUtil.decrypt(startupDocumentsModel.getInctaxlogin());
					}

					if (startupDocumentsModel.getInctaxpassword() != null
							&& !startupDocumentsModel.getInctaxpassword().isEmpty()) {
						taxPassword = aesUtil.decrypt(startupDocumentsModel.getInctaxpassword());
					}
					deepdivemap.put("gstUsername", gstUsername);
					deepdivemap.put("gstPassword", gstPassword);
					deepdivemap.put("taxUsername", taxUsername);
					deepdivemap.put("taxPassword", taxPassword);
					deepdiveMapList.add(deepdivemap);

					List<VendorModel> vendorModelList = vendorRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (vendorModelList != null && vendorModelList.size() > 0) {
						for (int i = 0; i < vendorModelList.size(); i++) {
							VendorModel vendorModel = vendorModelList.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("vendorName", vendorModel.getName() != null ? vendorModel.getName() : " - ");
							map.put("vendorEmail", vendorModel.getEmail() != null ? vendorModel.getEmail() : " - ");
							map.put("vendorPhone", vendorModel.getPhone() != null ? vendorModel.getPhone() : " - ");

							vendorList.add(map);
						}
					}
				}

				treeMapList.add(treeMap);

				context.setVariable("Startups", treeMapList);
				context.setVariable("DeepDive", deepdiveMapList);
				context.setVariable("Patents", patentList);
				context.setVariable("Competitors", competitorsList);
				context.setVariable("Founders", foundersList);
				context.setVariable("Teams", teamList);
				context.setVariable("customers", customerList);
				context.setVariable("awards", awardsList);
				context.setVariable("FundRaise", fundHistoryList);
				context.setVariable("vendors", vendorList);
				context.setVariable("fundutils", fundutils);

				// Process HTML template
				TemplateEngine templateEngine = new TemplateEngine();
				templateEngine.setTemplateResolver(templateResolver);
				String html = templateEngine.process("BDDFirstConnectPdf", context);

				try {
					// Convert HTML to PDF
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					ITextRenderer renderer = new ITextRenderer();
					renderer.setDocumentFromString(html);
					renderer.layout();
					renderer.createPDF(outputStream);
					outputStream.close();
					byte[] pdfBytes = outputStream.toByteArray();

					DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
					String currentDateTime = dateFormatter.format(new Date());
					String filename = "FirstConnect" + currentDateTime + ".pdf";
					hashmap.put(filename, pdfBytes);
				} catch (IOException | DocumentException e) {
					e.getMessage();
				}
				bddPdfHash.putAll(hashmap);

			}
			if (status > 7) {
				Context context = new Context();
				ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
				templateResolver.setSuffix(".html");
				HashMap<String, byte[]> hashmap = new HashMap<>();
				List<Map<String, String>> treeMapList = new ArrayList<>();
				List<Map<String, String>> deepdiveMapList = new ArrayList<>();
				List<Map<String, String>> vendorList = new ArrayList<>();
				String image = "";
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

				try {
					if (startupApplicationModel.getStartuplogoname() != null
							&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
						byte[] imageBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getStartuplogoname());
						image = Base64.getEncoder().encodeToString(imageBytes);
					}

				} catch (IOException e) {
					e.getMessage();
				}

				Map<String, String> treeMap = new TreeMap<>();
				treeMap.put("imageUrl", image);
				treeMap.put("name", userModel.getName() != null ? userModel.getName() : " - ");
				treeMap.put("member",
						userModel.getCreatedtimestamp() != null ? formatter.format(userModel.getCreatedtimestamp())
								: " - ");
				treeMap.put("CompanyName",
						startupApplicationModel.getCompanyregisteredname() != null
								? startupApplicationModel.getCompanyregisteredname()
								: " - ");
				treeMap.put("email", userModel.getEmail() != null ? userModel.getEmail() : " - ");
				treeMap.put("phone", userModel.getPhone() != null ? userModel.getPhone() : " - ");

				Map<String, String> deepdivemap = new TreeMap<>();

				StartupDocumentsModel startupDocumentsModel = startupDocumentsRespository
						.findByStartupidAndActive(startupApplicationModel.getId(), true);

				AesUtil aesUtil = new AesUtil(AesUtil.SECURITY_AES_KEYSIZE, AesUtil.SECURITY_AES_ITERATIONS);
				if (startupDocumentsModel != null) {
					String gstUsername = "Not Provided";
					String gstPassword = "Not Provided";
					if (startupDocumentsModel.getGstlogin() != null && !startupDocumentsModel.getGstlogin().isEmpty()) {
						gstUsername = aesUtil.decrypt(startupDocumentsModel.getGstlogin());
					}

					if (startupDocumentsModel.getGstpassword() != null
							&& !startupDocumentsModel.getGstpassword().isEmpty()) {
						gstPassword = aesUtil.decrypt(startupDocumentsModel.getGstpassword());
					}

					String taxUsername = "Not Provided";
					String taxPassword = "Not Provided";
					if (startupDocumentsModel.getInctaxlogin() != null
							&& !startupDocumentsModel.getInctaxlogin().isEmpty()) {
						taxUsername = aesUtil.decrypt(startupDocumentsModel.getInctaxlogin());
					}

					if (startupDocumentsModel.getInctaxpassword() != null
							&& !startupDocumentsModel.getInctaxpassword().isEmpty()) {
						taxPassword = aesUtil.decrypt(startupDocumentsModel.getInctaxpassword());
					}
					deepdivemap.put("gstUsername", gstUsername);
					deepdivemap.put("gstPassword", gstPassword);
					deepdivemap.put("taxUsername", taxUsername);
					deepdivemap.put("taxPassword", taxPassword);
					deepdivemap.put("disofrelayparty",
							startupDocumentsModel.getDisofrelaparty() != null
									&& !startupDocumentsModel.getDisofrelaparty().isEmpty()
											? startupDocumentsModel.getDisofrelaparty()
											: "Not Provided");

					deepdivemap.put("auditorconfirm",
							startupDocumentsModel.getAuditorconfirm() != null
									&& !startupDocumentsModel.getAuditorconfirm().isEmpty()
											? startupDocumentsModel.getAuditorconfirm()
											: "Not Provided");

					deepdivemap.put("employeebreakup",
							startupDocumentsModel.getEmployeebreakup() != null
									&& !startupDocumentsModel.getEmployeebreakup().isEmpty()
											? startupDocumentsModel.getEmployeebreakup()
											: "Not Provided");
					deepdivemap.put("dinnos",
							startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")
									&& startupDocumentsModel.getDinnos() != null
									&& !startupDocumentsModel.getDinnos().isEmpty() ? startupDocumentsModel.getDinnos()
											: "Not Provided");

					deepdiveMapList.add(deepdivemap);

					List<VendorModel> vendorModelList = vendorRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (vendorModelList != null && vendorModelList.size() > 0) {
						for (int i = 0; i < vendorModelList.size(); i++) {
							VendorModel vendorModel = vendorModelList.get(i);
							Map<String, String> map = new TreeMap<>();
							map.put("sno", String.valueOf(i + 1));
							map.put("vendorName", vendorModel.getName() != null ? vendorModel.getName() : " - ");
							map.put("vendorEmail", vendorModel.getEmail() != null ? vendorModel.getEmail() : " - ");
							map.put("vendorPhone", vendorModel.getPhone() != null ? vendorModel.getPhone() : " - ");

							vendorList.add(map);
						}
					}
					//
					if (startupApplicationModel.getEntitytype().equalsIgnoreCase("Private Limited")) {
						if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getAoadoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "AOA_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getDir3kycdoc() != null
								&& !startupDocumentsModel.getDir3kycdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getDir3kycdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "DIR_3_KYC_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getInc20adoc() != null
								&& !startupDocumentsModel.getInc20adoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getInc20adoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "INC_20_A_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getFormaocdoc() != null
								&& !startupDocumentsModel.getFormaocdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getFormaocdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FORM_AOC_4_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getFormmgtdoc() != null
								&& !startupDocumentsModel.getFormmgtdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getFormmgtdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FORM_MGT_7_Or_7A_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getFormdptdoc() != null
								&& !startupDocumentsModel.getFormdptdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getFormdptdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FORM_DPT_3_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (startupDocumentsModel.getEmploymentagreedoc() != null
								&& !startupDocumentsModel.getEmploymentagreedoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getEmploymentagreedoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "Employment_Agreement_Doc";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getFiledcopiesdoc() != null
								&& !startupDocumentsModel.getFiledcopiesdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getFiledcopiesdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FILED_COPIES_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
					}
					if (startupApplicationModel.getEntitytype().equalsIgnoreCase("LLP")) {
						if (startupDocumentsModel.getLlpincorporationdoc() != null
								&& !startupDocumentsModel.getLlpincorporationdoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getLlpincorporationdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "LLP_INCORPORATION_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getLlpagreedoc() != null
								&& !startupDocumentsModel.getLlpagreedoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getLlpagreedoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "LLP_AGREEMENT_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getFillipdoc() != null
								&& !startupDocumentsModel.getFillipdoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getFillipdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FILLIP_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getRunllpdoc() != null
								&& !startupDocumentsModel.getRunllpdoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getRunllpdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "RUN_LLP_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getForm3llpdoc() != null
								&& !startupDocumentsModel.getForm3llpdoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getForm3llpdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FORM3_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getForm8sasdoc() != null
								&& !startupDocumentsModel.getForm8sasdoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getForm8sasdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FORM8_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getForm11llpdoc() != null
								&& !startupDocumentsModel.getForm11llpdoc().isEmpty()) {

							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getForm11llpdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FORM11_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

						if (startupDocumentsModel.getFiledcopiesdoc() != null
								&& !startupDocumentsModel.getFiledcopiesdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										startupDocumentsModel.getFiledcopiesdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FILED_COPIES_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}

					}
					// detailsofshopdoc
					if (startupDocumentsModel.getDetailsofshopdoc() != null
							&& !startupDocumentsModel.getDetailsofshopdoc().isEmpty()) {

						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getDetailsofshopdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "Shops_And_Establishment_Doc";
							hashmap.put(fileName, fileBytes);
						}
					}
//
//				if (startupDocumentsModel.getDpinofalldesigpartners() != null
//						&& !startupDocumentsModel.getDpinofalldesigpartners().isEmpty()) {
//					byte[] fileBytes = null;
//					try {
//						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
//								startupDocumentsModel.getDpinofalldesigpartners(), "documents");
//					} catch (IOException e) {
//						e.getMessage();
//					}
//					if (fileBytes != null) {
//						String fileName = "DPINOFALLDESIGPARTNERS_" + startupDocumentsModel.getDpinofalldesigpartners();
//						hashmap.put(fileName, fileBytes);
//					}
//				}

					if (startupDocumentsModel.getBankstacomfinyearsdoc() != null
							&& !startupDocumentsModel.getBankstacomfinyearsdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getBankstacomfinyearsdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BANK_STATEMENT_COMPLETED_FINYEARS_DOC"
									+ startupDocumentsModel.getBankstacomfinyearsdoc();
							hashmap.put(fileName, fileBytes);
						}
					}

					if (startupDocumentsModel.getBankstacomfinyearsexcel() != null
							&& !startupDocumentsModel.getBankstacomfinyearsexcel().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getBankstacomfinyearsexcel(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BANK_STATEMENT_COMPLETED_FINYEARS_EXCEL"
									+ startupDocumentsModel.getBankstacomfinyearsexcel();
							hashmap.put(fileName, fileBytes);
						}
					}

					if (startupDocumentsModel.getQuotationsdoc() != null
							&& !startupDocumentsModel.getQuotationsdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getQuotationsdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "QUOTATIONS_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

					if (startupDocumentsModel.getTextsummarydoc() != null
							&& !startupDocumentsModel.getTextsummarydoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getTextsummarydoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "TECH_SUMMARY_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

					if (startupDocumentsModel.getBusinessplandoc() != null
							&& !startupDocumentsModel.getBusinessplandoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getBusinessplandoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "UNIT_ECONOMICS_BUSINESS_PLAN_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

					if (startupDocumentsModel.getAuditfinancialdoc() != null
							&& !startupDocumentsModel.getAuditfinancialdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getAuditfinancialdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "AUDIT_FINANCIAL";
							hashmap.put(fileName, fileBytes);
						}
					}

//				if (startupDocumentsModel.getAoadoc() != null && !startupDocumentsModel.getAoadoc().isEmpty()) {
//					byte[] fileBytes = null;
//					try {
//						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(startupDocumentsModel.getAoadoc(),
//								"documents");
//					} catch (IOException e) {
//						e.getMessage();
//					}
//					if (fileBytes != null) {
//						String fileName = "AOA_" + startupDocumentsModel.getAoadoc();
//						hashmap.put(fileName, fileBytes);
//					}
//				}

					if (startupDocumentsModel.getStartupindiadoc() != null
							&& !startupDocumentsModel.getStartupindiadoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getStartupindiadoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "STARTUP_INDIA_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

					// esichllansdoc
					if (startupDocumentsModel.getEsichllansdoc() != null
							&& !startupDocumentsModel.getEsichllansdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getEsichllansdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ESI_CHALLAN_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}
					// pfchallansdoc
					if (startupDocumentsModel.getPfchallansdoc() != null
							&& !startupDocumentsModel.getPfchallansdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getPfchallansdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "PF_CHALLAN_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

					// companyloandoc
					if (startupDocumentsModel.getCompanyloandoc() != null
							&& !startupDocumentsModel.getCompanyloandoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getCompanyloandoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "COMPANY_LOAN_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

					// auditorconfirmdoc
					if (startupDocumentsModel.getAuditorconfirmdoc() != null
							&& !startupDocumentsModel.getAuditorconfirmdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getAuditorconfirmdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "AUDITOR_CONFIRMATION_CERTIFICATE";
							hashmap.put(fileName, fileBytes);
						}

					}
					// detailsofprofdoc
					if (startupDocumentsModel.getDetailsofprofdoc() != null
							&& !startupDocumentsModel.getDetailsofprofdoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupDocumentsModel.getDetailsofprofdoc(), "documents");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "DETAILS_OF_PROFESSIONALS_DOC";
							hashmap.put(fileName, fileBytes);
						}
					}

				}

				treeMapList.add(treeMap);

				context.setVariable("Startups", treeMapList);
				context.setVariable("DeepDive", deepdiveMapList);
				context.setVariable("vendors", vendorList);
				// Process HTML template
				TemplateEngine templateEngine = new TemplateEngine();
				templateEngine.setTemplateResolver(templateResolver);
				String html = templateEngine.process("DeepdivePDF", context);

				try {
					// Convert HTML to PDF
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					ITextRenderer renderer = new ITextRenderer();
					renderer.setDocumentFromString(html);
					renderer.layout();
					renderer.createPDF(outputStream);
					outputStream.close();
					byte[] pdfBytes = outputStream.toByteArray();

					DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
					String currentDateTime = dateFormatter.format(new Date());
					String filename = "Startups_Deepdive" + currentDateTime + ".pdf";
					hashmap.put(filename, pdfBytes);
				} catch (IOException | DocumentException e) {
					e.getMessage();
				}
				deepdivePdfHash.putAll(hashmap);

			}
			if (status > 16) {
				HashMap<String, byte[]> hashmap = new HashMap<>();
				// fdd priority doc
				StartupPriorityDocuments fDDPriorityDocumentsModel = fDDPriorityDocumentsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (fDDPriorityDocumentsModel != null) {
					// Provisional Financial Document
					if (fDDPriorityDocumentsModel.getProvfinancialdocname() != null
							&& !fDDPriorityDocumentsModel.getProvfinancialdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getProvfinancialdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "PROV_FINANCIAL" + fDDPriorityDocumentsModel.getProvfinancialdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// MIS (Management Information System) Document
					if (fDDPriorityDocumentsModel.getMisdocname() != null
							&& !fDDPriorityDocumentsModel.getMisdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getMisdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "MIS" + fDDPriorityDocumentsModel.getMisdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Revenue Document
					if (fDDPriorityDocumentsModel.getRevenuedocname() != null
							&& !fDDPriorityDocumentsModel.getRevenuedocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getRevenuedocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "REVENUE" + fDDPriorityDocumentsModel.getRevenuedocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// E-commerce Statement Document
					if (fDDPriorityDocumentsModel.getEcommercestatementdocname() != null
							&& !fDDPriorityDocumentsModel.getEcommercestatementdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getEcommercestatementdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ECOMMERCE_STATEMENT"
									+ fDDPriorityDocumentsModel.getEcommercestatementdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Payroll Document
					if (fDDPriorityDocumentsModel.getPayrolldocname() != null
							&& !fDDPriorityDocumentsModel.getPayrolldocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getPayrolldocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "PAYROLL" + fDDPriorityDocumentsModel.getPayrolldocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Share Capital Document
					if (fDDPriorityDocumentsModel.getSharecapitaldocname() != null
							&& !fDDPriorityDocumentsModel.getSharecapitaldocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getSharecapitaldocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "SHARE_CAPITAL" + fDDPriorityDocumentsModel.getSharecapitaldocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Fixed Assets Document
					if (fDDPriorityDocumentsModel.getFixedassetsdocname() != null
							&& !fDDPriorityDocumentsModel.getFixedassetsdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getFixedassetsdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "FIXED_ASSETS" + fDDPriorityDocumentsModel.getFixedassetsdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Bank Balance Confirmation Document
					if (fDDPriorityDocumentsModel.getBankbalanceconfrmdocname() != null
							&& !fDDPriorityDocumentsModel.getBankbalanceconfrmdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getBankbalanceconfrmdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BANK_BALANCE_CONF"
									+ fDDPriorityDocumentsModel.getBankbalanceconfrmdocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Receivables Document
					if (fDDPriorityDocumentsModel.getReceivablesdocname() != null
							&& !fDDPriorityDocumentsModel.getReceivablesdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getReceivablesdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "RECEIVABLES" + fDDPriorityDocumentsModel.getReceivablesdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Payables Document
					if (fDDPriorityDocumentsModel.getPayablesdocname() != null
							&& !fDDPriorityDocumentsModel.getPayablesdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getPayablesdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "PAYABLES" + fDDPriorityDocumentsModel.getPayablesdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Filings Document
					if (fDDPriorityDocumentsModel.getFilingsdocname() != null
							&& !fDDPriorityDocumentsModel.getFilingsdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getFilingsdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "FILINGS" + fDDPriorityDocumentsModel.getFilingsdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Secretarial Records Document
					if (fDDPriorityDocumentsModel.getSecretarilarecordsdocname() != null
							&& !fDDPriorityDocumentsModel.getSecretarilarecordsdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getSecretarilarecordsdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "SECRETARIAL_RECORDS"
									+ fDDPriorityDocumentsModel.getSecretarilarecordsdocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Bills Document
					if (fDDPriorityDocumentsModel.getBillsdocname() != null
							&& !fDDPriorityDocumentsModel.getBillsdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getBillsdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BILLS" + fDDPriorityDocumentsModel.getBillsdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Accounting Data Document
					if (fDDPriorityDocumentsModel.getAccountingdatadocname() != null
							&& !fDDPriorityDocumentsModel.getAccountingdatadocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getAccountingdatadocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ACCOUNTING_DATA" + fDDPriorityDocumentsModel.getAccountingdatadocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Audit Financial Document
					if (fDDPriorityDocumentsModel.getAuditfinancialdocname() != null
							&& !fDDPriorityDocumentsModel.getAuditfinancialdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getAuditfinancialdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "AUDIT_FINANCIAL" + fDDPriorityDocumentsModel.getAuditfinancialdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Audit Financial Excel Document
					if (fDDPriorityDocumentsModel.getAuditfinancialexcelname() != null
							&& !fDDPriorityDocumentsModel.getAuditfinancialexcelname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getAuditfinancialexcelname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "AUDIT_FINANCIAL_EXCEL"
									+ fDDPriorityDocumentsModel.getAuditfinancialexcelname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Bank Statement Document
					if (fDDPriorityDocumentsModel.getBankstatementdocname() != null
							&& !fDDPriorityDocumentsModel.getBankstatementdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getBankstatementdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BANK_STATEMENT" + fDDPriorityDocumentsModel.getBankstatementdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Bank Statement Excel Document
					if (fDDPriorityDocumentsModel.getBankstatementexcelname() != null
							&& !fDDPriorityDocumentsModel.getBankstatementexcelname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getBankstatementexcelname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BANK_STATEMENT_EXCEL"
									+ fDDPriorityDocumentsModel.getBankstatementexcelname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Statutory Compliance Document
					if (fDDPriorityDocumentsModel.getStatutorycompliancedocname() != null
							&& !fDDPriorityDocumentsModel.getStatutorycompliancedocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getStatutorycompliancedocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "STATUTORY_COMPLIANCE"
									+ fDDPriorityDocumentsModel.getStatutorycompliancedocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Business Certificate Document
					if (fDDPriorityDocumentsModel.getBusinesscertificatedocname() != null
							&& !fDDPriorityDocumentsModel.getBusinesscertificatedocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									fDDPriorityDocumentsModel.getBusinesscertificatedocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BUSINESS_CERTIFICATE"
									+ fDDPriorityDocumentsModel.getBusinesscertificatedocname();
							hashmap.put(fileName, fileBytes);
						}
					}

				}

				// fdd doc
				StartupFddDetailsModel startupFddDetailsModel = startupFddDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFddDetailsModel != null) {
					if (startupFddDetailsModel.getAlternatesoftwaredocname() != null
							&& !startupFddDetailsModel.getAlternatesoftwaredocname().isEmpty()) {

						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getAlternatesoftwaredocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ALT_SOFT" + startupFddDetailsModel.getAlternatesoftwaredocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Tie-Up Document
					if (startupFddDetailsModel.getTieupdocname() != null
							&& !startupFddDetailsModel.getTieupdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getTieupdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "TIE_UP" + startupFddDetailsModel.getTieupdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Customer Profit Document
					if (startupFddDetailsModel.getCustomerprofitdocname() != null
							&& !startupFddDetailsModel.getCustomerprofitdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getCustomerprofitdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "CUSTOMER_PROFIT" + startupFddDetailsModel.getCustomerprofitdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Resigned Directors Document
					if (startupFddDetailsModel.getResigneddirectorsdocname() != null
							&& !startupFddDetailsModel.getResigneddirectorsdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getResigneddirectorsdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "RESIGNED_DIRECTORS"
									+ startupFddDetailsModel.getResigneddirectorsdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Business Plan Document
					if (startupFddDetailsModel.getBusinessplandocname() != null
							&& !startupFddDetailsModel.getBusinessplandocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getBusinessplandocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BUSINESS_PLAN" + startupFddDetailsModel.getBusinessplandocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Cash Flow Statement Document
					if (startupFddDetailsModel.getCashflowstatementdocname() != null
							&& !startupFddDetailsModel.getCashflowstatementdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getCashflowstatementdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "CASH_FLOW_STATEMENT"
									+ startupFddDetailsModel.getCashflowstatementdocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Existing FDD Report Document
					if (startupFddDetailsModel.getExistingfddreportdocname() != null
							&& !startupFddDetailsModel.getExistingfddreportdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getExistingfddreportdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "EXISTING_FDD_REPORT"
									+ startupFddDetailsModel.getExistingfddreportdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Shareholder Agreement Document (SHA)
					if (startupFddDetailsModel.getShadocname() != null
							&& !startupFddDetailsModel.getShadocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getShadocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "SHA" + startupFddDetailsModel.getShadocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Valuation Certificate Document
					if (startupFddDetailsModel.getValuationcertificatedocname() != null
							&& !startupFddDetailsModel.getValuationcertificatedocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getValuationcertificatedocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "VALUATION_CERTIFICATE"
									+ startupFddDetailsModel.getValuationcertificatedocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Physical Verification Document
					if (startupFddDetailsModel.getPhysicalverificationdocname() != null
							&& !startupFddDetailsModel.getPhysicalverificationdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getPhysicalverificationdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "PHYSICAL_VERIFICATION"
									+ startupFddDetailsModel.getPhysicalverificationdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Bank Facility Document
					if (startupFddDetailsModel.getBankfacilitydocname() != null
							&& !startupFddDetailsModel.getBankfacilitydocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getBankfacilitydocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "BANK_FACILITY" + startupFddDetailsModel.getBankfacilitydocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Rental Agreement Document
					if (startupFddDetailsModel.getRentalagreementdocname() != null
							&& !startupFddDetailsModel.getRentalagreementdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getRentalagreementdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "RENTAL_AGREEMENT" + startupFddDetailsModel.getRentalagreementdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Advance Policy Document
					if (startupFddDetailsModel.getAdvancepolicydocname() != null
							&& !startupFddDetailsModel.getAdvancepolicydocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getAdvancepolicydocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ADVANCE_POLICY" + startupFddDetailsModel.getAdvancepolicydocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// ESOP (Employee Stock Option Plan) Document
					if (startupFddDetailsModel.getEsopdocname() != null
							&& !startupFddDetailsModel.getEsopdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getEsopdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ESOP" + startupFddDetailsModel.getEsopdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Loan Declaration Document
					if (startupFddDetailsModel.getLoandeclarationdocname() != null
							&& !startupFddDetailsModel.getLoandeclarationdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getLoandeclarationdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "LOAN_DECLARATION" + startupFddDetailsModel.getLoandeclarationdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Liability Claim Document
					if (startupFddDetailsModel.getLiabilityclaimdocname() != null
							&& !startupFddDetailsModel.getLiabilityclaimdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getLiabilityclaimdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "LIABILITY_CLAIM" + startupFddDetailsModel.getLiabilityclaimdocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Ongoing Litigation Document
					if (startupFddDetailsModel.getOngoinglitigationdocname() != null
							&& !startupFddDetailsModel.getOngoinglitigationdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getOngoinglitigationdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "ONGOING_LITIGATION"
									+ startupFddDetailsModel.getOngoinglitigationdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Pricing Policy Document
					if (startupFddDetailsModel.getPricingpolicydocname() != null
							&& !startupFddDetailsModel.getPricingpolicydocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getPricingpolicydocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "PRICING_POLICY" + startupFddDetailsModel.getPricingpolicydocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Key Customer Document
					if (startupFddDetailsModel.getKeycustomerdocname() != null
							&& !startupFddDetailsModel.getKeycustomerdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getKeycustomerdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "KEY_CUSTOMER" + startupFddDetailsModel.getKeycustomerdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Internal Control System Document
					if (startupFddDetailsModel.getInternalcontrolsysdocname() != null
							&& !startupFddDetailsModel.getInternalcontrolsysdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getInternalcontrolsysdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "INTERNAL_CONTROL_SYS"
									+ startupFddDetailsModel.getInternalcontrolsysdocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Notices Document
					if (startupFddDetailsModel.getNoticesdocname() != null
							&& !startupFddDetailsModel.getNoticesdocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getNoticesdocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "NOTICES" + startupFddDetailsModel.getNoticesdocname();
							hashmap.put(fileName, fileBytes);
						}
					}
					// Major Dispute Document
					if (startupFddDetailsModel.getMajordisputedocname() != null
							&& !startupFddDetailsModel.getMajordisputedocname().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getMajordisputedocname(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "MAJOR_DISPUTE" + startupFddDetailsModel.getMajordisputedocname();
							hashmap.put(fileName, fileBytes);
						}
					}

					// Other Necessary Document
					if (startupFddDetailsModel.getOthernecessarydoc() != null
							&& !startupFddDetailsModel.getOthernecessarydoc().isEmpty()) {
						byte[] fileBytes = null;
						try {
							fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
									startupFddDetailsModel.getOthernecessarydoc(), "fdddocuments");
						} catch (IOException e) {
							e.getMessage();
						}
						if (fileBytes != null) {
							String fileName = "OTHER_NECESSARY_DOC" + startupFddDetailsModel.getOthernecessarydoc();
							hashmap.put(fileName, fileBytes);
						}
					}

				}

				// cp
				if (status > 20) {
					InvestmentCPDocumentsModel investmentCPDocumentsModel = investmentCPDocumentsRepository
							.findByStartupidAndActive(userModel.getId(), true);
					if (investmentCPDocumentsModel != null) {
						if (investmentCPDocumentsModel.getBankaccountdetailsdoc() != null
								&& !investmentCPDocumentsModel.getBankaccountdetailsdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										investmentCPDocumentsModel.getBankaccountdetailsdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "BANK_ACCOUNT_DETAILS_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (investmentCPDocumentsModel.getFundsanctionletterdoc() != null
								&& !investmentCPDocumentsModel.getFundsanctionletterdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										investmentCPDocumentsModel.getFundsanctionletterdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FUND_SANCTION_LETTER_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (investmentCPDocumentsModel.getFundsanctionaccletterdoc() != null
								&& !investmentCPDocumentsModel.getFundsanctionaccletterdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										investmentCPDocumentsModel.getFundsanctionaccletterdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "FUND_SANCTION_ACCEPTANCE_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (investmentCPDocumentsModel.getPas4andpas5cpdoc() != null
								&& !investmentCPDocumentsModel.getPas4andpas5cpdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										investmentCPDocumentsModel.getPas4andpas5cpdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "PAS4_PAS5_FORM_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (investmentCPDocumentsModel.getIndemnitybondsdoc() != null
								&& !investmentCPDocumentsModel.getIndemnitybondsdoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										investmentCPDocumentsModel.getIndemnitybondsdoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "INDEMNITY_BONDS_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
						if (investmentCPDocumentsModel.getMgt14fileddoc() != null
								&& !investmentCPDocumentsModel.getMgt14fileddoc().isEmpty()) {
							byte[] fileBytes = null;
							try {
								fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
										investmentCPDocumentsModel.getMgt14fileddoc(), "documents");
							} catch (IOException e) {
								e.getMessage();
							}
							if (fileBytes != null) {
								String fileName = "MGT-14_Filed_DOC";
								hashmap.put(fileName, fileBytes);
							}
						}
					}
					if (status > 26 && status != 32) {
						InvestmentCSDocumentsModel investmentCSDocumentsModel = investmentCSDocumentsRepository
								.findByStartupidAndActive(userModel.getId(), true);

						if (investmentCSDocumentsModel != null) {
							if (investmentCSDocumentsModel.getCcdstampingtran1doc() != null
									&& !investmentCSDocumentsModel.getCcdstampingtran1doc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getCcdstampingtran1doc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "CDD_CERTIFICATE";
									hashmap.put(fileName, fileBytes);
								}
							}
							if (investmentCSDocumentsModel.getDebenturecertificatetran1doc() != null
									&& !investmentCSDocumentsModel.getDebenturecertificatetran1doc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getDebenturecertificatetran1doc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "ORIGINAL_DEBENTURE_CERTIFICATE";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getAmendedaoaandroccopydoc() != null
									&& !investmentCSDocumentsModel.getAmendedaoaandroccopydoc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getAmendedaoaandroccopydoc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "AMENDED_AOA_ROA_DOC";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getMgt14filingcopydoc() != null
									&& !investmentCSDocumentsModel.getMgt14filingcopydoc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getMgt14filingcopydoc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "MGT_14_DOC";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getAngeltaxexemptiondoc() != null
									&& !investmentCSDocumentsModel.getAngeltaxexemptiondoc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getAngeltaxexemptiondoc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "ANGEL_TAX_EXEMPTION";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getMilestonecompletiondoc() != null
									&& !investmentCSDocumentsModel.getMilestonecompletiondoc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getMilestonecompletiondoc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "MILESTONE_COMPLETION_DOC";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getPas4andpas5csdoc() != null
									&& !investmentCSDocumentsModel.getPas4andpas5csdoc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getPas4andpas5csdoc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "PAS4_PAS5_DOC";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc() != null
									&& !investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getMgt14filingandpaymentrecdoc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "MGT14_FILED_ROC_DOC";
									hashmap.put(fileName, fileBytes);
								}
							}

							if (investmentCSDocumentsModel.getCcdstampingtran2doc() != null
									&& !investmentCSDocumentsModel.getCcdstampingtran2doc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getCcdstampingtran2doc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "PAS3_DOC";
									hashmap.put(fileName, fileBytes);
								}
							}
							if (investmentCSDocumentsModel.getCcdstampingtran2doc() != null
									&& !investmentCSDocumentsModel.getCcdstampingtran2doc().isEmpty()) {
								byte[] fileBytes = null;
								try {
									fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
											investmentCSDocumentsModel.getCcdstampingtran2doc(), "documents");
								} catch (IOException e) {
									e.getMessage();
								}
								if (fileBytes != null) {
									String fileName = "ORIGINAL_DEBENTURE_CERTIFICATE";
									hashmap.put(fileName, fileBytes);
								}
							}
						}

					}
				}
				fddHash.putAll(hashmap);

			}
			if (status > 16) {

				Context context = new Context();
				ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
				templateResolver.setSuffix(".html");
				LinkedHashMap<String, byte[]> hashmap = new LinkedHashMap<>();
				List<Map<String, String>> treeMapList = new ArrayList<>();
				List<Map<String, String>> branchList = new ArrayList<>();
				List<Map<String, String>> leaseRentalList = new ArrayList<>();
				List<Map<String, String>> businessSpecLiseList = new ArrayList<>();
				List<Map<String, String>> companyInsuranceList = new ArrayList<>();
				List<Map<String, String>> policyList = new ArrayList<>();
				List<Map<String, String>> laborLawList = new ArrayList<>();
				List<Map<String, String>> teamList = new ArrayList<>();
				List<Map<String, String>> complaintsList = new ArrayList<>();
				List<Map<String, String>> immovablePropertyList = new ArrayList<>();
				List<Map<String, String>> patentList = new ArrayList<>();
				List<Map<String, String>> intellectualProperties = new ArrayList<>();
				List<Map<String, String>> companyStatutoryRegisterMapList = new ArrayList<>();
				List<Map<String, String>> companyRocFiledMapList = new ArrayList<>();
				List<Map<String, String>> companyBoardMeetingsMapList = new ArrayList<>();
				List<Map<String, String>> companyGeneralMeetingsMapList = new ArrayList<>();
				List<Map<String, String>> materialAgreementsListMap = new ArrayList<>();
				List<Map<String, String>> startupShareHoldingPatternList = new ArrayList<>();
				List<Map<String, String>> directorsInterestedCompaniesList = new ArrayList<>();
				List<Map<String, String>> remunerationPaidToDirectorsList = new ArrayList<>();
				List<Map<String, String>> relatedPartyTransactionsList = new ArrayList<>();
				List<Map<String, String>> detailsOfBorrowingsList = new ArrayList<>();
				List<Map<String, String>> companyInvestmentsOrLoans = new ArrayList<>();
				List<Map<String, String>> existingAuditorAppointmentMapList = new ArrayList<>();
				List<Map<String, String>> annualFilingsLast3YearsMapList = new ArrayList<>();

				String image = "";
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
				StartupLddDetailsModel startupLddDetailsModel = startupLddDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				StartupFddDetailsModel startupFddDetailsModel = startupFddDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				try {
					if (startupApplicationModel.getStartuplogoname() != null
							&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
						byte[] imageBytes = awsUtil
								.getByteArrayFromImageS3Bucket(startupApplicationModel.getStartuplogoname());
						image = Base64.getEncoder().encodeToString(imageBytes);
					}

				} catch (IOException e) {
					e.getMessage();
				}
				Map<String, String> treeMap = new TreeMap<>();

				treeMap.put("cc", image);
				treeMap.put("name", userModel.getName() != null ? userModel.getName() : " - ");
				treeMap.put("member",
						userModel.getCreatedtimestamp() != null ? formatter.format(userModel.getCreatedtimestamp())
								: " - ");
				treeMap.put("CompanyName",
						startupApplicationModel.getCompanyregisteredname() != null
								? startupApplicationModel.getCompanyregisteredname()
								: " - ");
				treeMap.put("email", userModel.getEmail() != null ? userModel.getEmail() : " - ");
				treeMap.put("phone", userModel.getPhone() != null ? userModel.getPhone() : " - ");

				treeMap.put("mainAddress",
						startupApplicationModel.getAddress() + ", " + startupApplicationModel.getCity() + ", "
								+ startupApplicationModel.getPincode() + ", " + startupApplicationModel.getState());

				treeMap.put("incorporatedate",
						startupApplicationModel.getIncorporateddate() != null
								&& !startupApplicationModel.getIncorporateddate().isEmpty()
										? startupApplicationModel.getIncorporateddate()
										: " - ");

				if (startupLddDetailsModel != null) {

					treeMap.put("companysizetype", startupLddDetailsModel.getCompanysizetype());

					treeMap.put("nonresidentshareholder",
							startupLddDetailsModel != null && startupLddDetailsModel.getNonresidentshareholder() != null
									? (startupLddDetailsModel.getNonresidentshareholder() == true ? "Yes" : " No")
									: "Not Provided");

					if (startupLddDetailsModel.getNonresidentshareholderdoc() != null
							&& !startupLddDetailsModel.getNonresidentshareholderdoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(
								startupLddDetailsModel.getNonresidentshareholderdoc(), "profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("nonresshareholderdoccheck", "" + true);
							treeMap.put("nonresshareholderlogourl", logoURL);
							treeMap.put("nonresshareholderdocurl", docURL);
						} else {
							treeMap.put("nonresshareholderdoccheck", "" + false);
							treeMap.put("nonresshareholderlogourl", noDocPng);
						}
					}

					treeMap.put("femacompliances",
							startupLddDetailsModel != null && startupLddDetailsModel.getFemacompliances() != null
									? (startupLddDetailsModel.getFemacompliances() == true ? "Yes" : " No ")
									: "Not Provided");

					if (startupLddDetailsModel.getEmployeestockoptionplandoc() != null
							&& !startupLddDetailsModel.getEmployeestockoptionplandoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(
								startupLddDetailsModel.getEmployeestockoptionplandoc(), "profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("employeestockoptiondoccheck", "" + true);
							treeMap.put("employeestockoptionlogourl", logoURL);
							treeMap.put("employeestockoptiondocurl", docURL);
						} else {
							treeMap.put("employeestockoptiondoccheck", "" + false);
							treeMap.put("employeestockoptionlogourl", noDocPng);
						}
					} else {
						treeMap.put("employeestockoptiondoccheck", "" + false);
						treeMap.put("employeestockoptionlogourl", noDocPng);
					}

					treeMap.put("technologyusagefees",
							startupLddDetailsModel != null && startupLddDetailsModel.getTechnologyusagefees() != null
									? (startupLddDetailsModel.getTechnologyusagefees() == true ? "Yes" : " No ")
									: "Not Provided");

					if (startupLddDetailsModel.getTechnologyusagefees() != null
							&& startupLddDetailsModel.getTechnologyusagefees() == true) {
						if (startupLddDetailsModel.getTechnologyusagefeesdoc() != null
								&& !startupLddDetailsModel.getTechnologyusagefeesdoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(
									startupLddDetailsModel.getEmployeestockoptionplandoc(), "profile");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								treeMap.put("technologyusagefeesdoccheck", "" + true);
								treeMap.put("technologyusagefeeslogourl", logoURL);
								treeMap.put("technologyusagefeesdocurl", docURL);
							} else {
								treeMap.put("technologyusagefeesdoccheck", "" + false);
								treeMap.put("technologyusagefeeslogourl", noDocPng);
							}
						}
					}

					if (startupLddDetailsModel.getShareholderagreementsdoc() != null
							&& !startupLddDetailsModel.getShareholderagreementsdoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(
								startupLddDetailsModel.getShareholderagreementsdoc(), "profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("shareholderagreementdoccheck", "" + true);
							treeMap.put("shareholderagreementlogourl", logoURL);
							treeMap.put("shareholderagreementdocurl", docURL);
						} else {
							treeMap.put("shareholderagreementdoccheck", "" + false);
							treeMap.put("shareholderagreementlogourl", noDocPng);
						}
					} else {
						treeMap.put("shareholderagreementdoccheck", "" + false);
						treeMap.put("shareholderagreementlogourl", noDocPng);
					}

					treeMap.put("employmentrestrictions",
							startupLddDetailsModel != null && startupLddDetailsModel.getEmploymentrestrictions() != null
									? (startupLddDetailsModel.getEmploymentrestrictions() == true ? "Yes" : " No ")
									: "Not Provided");

					if (startupLddDetailsModel.getFinancialstatementdoc() != null
							&& !startupLddDetailsModel.getFinancialstatementdoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(
								startupLddDetailsModel.getFinancialstatementdoc(), "profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("financialstatementdoccheck", "" + true);
							treeMap.put("financialstatementlogourl", logoURL);
							treeMap.put("financialstatementdocurl", docURL);
						} else {
							treeMap.put("financialstatementdoccheck", "" + false);
							treeMap.put("financialstatementlogourl", noDocPng);
						}
					} else {
						treeMap.put("financialstatementdoccheck", "" + false);
						treeMap.put("financialstatementlogourl", noDocPng);
					}

					if (startupLddDetailsModel.getEmploymentagreeforemploydoc() != null
							&& !startupLddDetailsModel.getEmploymentagreeforemploydoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(
								startupLddDetailsModel.getEmploymentagreeforemploydoc(), "profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("employmentagreeforemploydoccheck", "" + true);
							treeMap.put("employmentagreeforemploylogourl", logoURL);
							treeMap.put("employmentagreeforemploydocurl", docURL);
						} else {
							treeMap.put("employmentagreeforemploydoccheck", "" + false);
							treeMap.put("employmentagreeforemploylogourl", noDocPng);
						}
					} else {
						treeMap.put("employmentagreeforemploydoccheck", "" + false);
						treeMap.put("employmentagreeforemploylogourl", noDocPng);
					}

					treeMap.put("licensed",
							startupLddDetailsModel != null && startupLddDetailsModel.getLicensedsoftware() != null
									? (startupLddDetailsModel.getLicensedsoftware() == true ? "Yes" : " No ")
									: "Not Provided");

					treeMap.put("companyauditreport",
							startupLddDetailsModel != null && startupLddDetailsModel.getCompanyauditreport() != null
									? (startupLddDetailsModel.getCompanyauditreport() == true ? "Yes" : " No ")
									: "Not Provided");

					if (startupLddDetailsModel.getCompanyauditreport() != null
							&& startupLddDetailsModel.getCompanyauditreport() == true) {

						if (startupLddDetailsModel.getEmploymentagreeforemploydoc() != null
								&& !startupLddDetailsModel.getEmploymentagreeforemploydoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(
									startupLddDetailsModel.getEmploymentagreeforemploydoc(), "profile");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								treeMap.put("companyauditreportdoccheck", "" + true);
								treeMap.put("companyauditreportlogourl", logoURL);
								treeMap.put("companyauditreportdocurl", docURL);
							} else {
								treeMap.put("companyauditreportdoccheck", "" + false);
								treeMap.put("companyauditreportlogourl", noDocPng);
							}
						} else {
							treeMap.put("companyauditreportdoccheck", "" + false);
							treeMap.put("companyauditreportlogourl", noDocPng);
						}
					}
				}

				List<StartupBranchesModel> startupBranchesList = startupBranchesRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupBranchesList != null && startupBranchesList.size() > 0) {
					for (int i = 0; i < startupBranchesList.size(); i++) {
						StartupBranchesModel startupBranchesModel = startupBranchesList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Address",
								startupBranchesModel.getAddress() != null
										&& !startupBranchesModel.getAddress().isEmpty()
												? startupBranchesModel.getAddress()
												: " - ");
						map.put("State",
								startupBranchesModel.getState() != null && !startupBranchesModel.getState().isEmpty()
										? startupBranchesModel.getState()
										: " - ");
						map.put("District",
								startupBranchesModel.getDistrict() != null
										&& !startupBranchesModel.getDistrict().isEmpty()
												? startupBranchesModel.getDistrict()
												: " - ");
						map.put("Pincode",
								startupBranchesModel.getPincode() > 0
										? String.valueOf(startupBranchesModel.getPincode())
										: " - ");

						branchList.add(map);
					}
				}

				List<LeaseRentalAgreementsModel> leaseRentalAgreementsList = leaseRentalAgreementsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (leaseRentalAgreementsList != null && leaseRentalAgreementsList.size() > 0) {
					for (int i = 0; i < leaseRentalAgreementsList.size(); i++) {
						LeaseRentalAgreementsModel leaseRentalAgreements = leaseRentalAgreementsList.get(i);

						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Address",
								leaseRentalAgreements.getAddress() != null
										&& !leaseRentalAgreements.getAddress().isEmpty()
												? leaseRentalAgreements.getAddress()
												: " - ");

						if (leaseRentalAgreements.getDocument() != null
								&& !leaseRentalAgreements.getDocument().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(leaseRentalAgreements.getDocument(),
									"documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("leasedoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("leasedocurl", docURL);
							} else {
								map.put("leasedoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("leasedoccheck", "" + false);
							map.put("logourl", noDocPng);
						}
						leaseRentalList.add(map);
					}
				}

				List<BusinessSpecificLicenseModel> businessSpecificLicenseList = businessSpecificLicenseRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (businessSpecificLicenseList != null && businessSpecificLicenseList.size() > 0) {
					for (int i = 0; i < businessSpecificLicenseList.size(); i++) {

						BusinessSpecificLicenseModel businessSpecificLicense = businessSpecificLicenseList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("name",
								businessSpecificLicense.getName() != null
										&& !businessSpecificLicense.getName().isEmpty()
												? businessSpecificLicense.getName()
												: " - ");
						map.put("obtained",
								businessSpecificLicense.getObtained() != null
										? (businessSpecificLicense.getObtained() == true ? "Yes" : "No")
										: " - ");
						map.put("Validity",
								businessSpecificLicense.getValidityperiod() != null
										? businessSpecificLicense.getValidityperiod()
										: " - ");
						map.put("Status",
								businessSpecificLicense.getStatusofcompliance() != null
										? businessSpecificLicense.getStatusofcompliance()
										: " - ");
						businessSpecLiseList.add(map);
					}
				}

				List<CompanyInsurancePolicyModel> companyInsurancePolicyList = companyInsurancePolicyRepository
						.findByStartupapplicationidAndActiveOrderByCreatedtimestamp(startupApplicationModel.getId(),
								true);
				if (companyInsurancePolicyList != null && companyInsurancePolicyList.size() > 0) {
					for (int i = 0; i < companyInsurancePolicyList.size(); i++) {
						CompanyInsurancePolicyModel companyInsurancePolicy = companyInsurancePolicyList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("name",
								companyInsurancePolicy.getName() != null && !companyInsurancePolicy.getName().isEmpty()
										? companyInsurancePolicy.getName()
										: " - ");
						map.put("type",
								companyInsurancePolicy.getType() != null && !companyInsurancePolicy.getType().isEmpty()
										? companyInsurancePolicy.getType()
										: " - ");
						map.put("covered",
								companyInsurancePolicy.getCovered() != null
										&& !companyInsurancePolicy.getCovered().isEmpty()
												? companyInsurancePolicy.getCovered()
												: " - ");
						map.put("validity",
								companyInsurancePolicy.getValidity() != null
										&& !companyInsurancePolicy.getValidity().isEmpty()
												? companyInsurancePolicy.getValidity()
												: " - ");

						if (companyInsurancePolicy.getInsurancedoc() != null
								&& !companyInsurancePolicy.getInsurancedoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(companyInsurancePolicy.getInsurancedoc(),
									"documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("insurancedoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("insurancedocurl", docURL);
							} else {
								map.put("insurancedoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("insurancedoccheck", "" + false);
							map.put("logourl", noDocPng);
						}
						companyInsuranceList.add(map);
					}
				}

				List<StartupPolicyModel> startupPolicyList = startupPolicyRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupPolicyList != null && startupPolicyList.size() > 0) {
					for (int i = 0; i < startupPolicyList.size(); i++) {
						StartupPolicyModel startupPolicyModel = startupPolicyList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Name",
								startupPolicyModel.getName() != null && !startupPolicyModel.getName().isEmpty()
										? startupPolicyModel.getName()
										: " - ");
						map.put("Status",
								startupPolicyModel.getStatus() != null && !startupPolicyModel.getStatus().isEmpty()
										? startupPolicyModel.getStatus()
										: " - ");

						policyList.add(map);
					}
				}

				List<StartupLabourLawModel> startupLabourLawList = startupLabourLawRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupLabourLawList != null && startupLabourLawList.size() > 0) {
					for (int i = 0; i < startupLabourLawList.size(); i++) {
						StartupLabourLawModel startupLabourLawModel = startupLabourLawList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Act",
								startupLabourLawModel.getAct() != null && !startupLabourLawModel.getAct().isEmpty()
										? startupLabourLawModel.getAct()
										: " - ");
						map.put("Status",
								startupLabourLawModel.getStatus() != null
										&& !startupLabourLawModel.getStatus().isEmpty()
												? startupLabourLawModel.getStatus()
												: " - ");
						map.put("obtained",
								startupLabourLawModel.getObtained() != null
										? (startupLabourLawModel.getObtained() == true ? "Yes" : "No")
										: "-");
						map.put("Validity",
								startupLabourLawModel.getValidity() != null
										&& !startupLabourLawModel.getValidity().isEmpty()
												? startupLabourLawModel.getValidity()
												: " - ");

						laborLawList.add(map);
					}
				}

				List<StartupOrganizationChartModel> startupOrganizationChartList = startupOrganizationChartRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupOrganizationChartList != null && startupOrganizationChartList.size() > 0) {
					for (int i = 0; i < startupOrganizationChartList.size(); i++) {
						StartupOrganizationChartModel startupOrganizationChartModel = startupOrganizationChartList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Type",
								startupOrganizationChartModel.getType() != null
										&& !startupOrganizationChartModel.getType().isEmpty()
												? startupOrganizationChartModel.getType()
												: " - ");
						map.put("Employees", String.valueOf(startupOrganizationChartModel.getTotalemployees()));
						map.put("PF", startupOrganizationChartModel.isCoveredunderpf() ? "Yes" : " No ");

						teamList.add(map);
					}
				}
				List<ComplaintsAndLitigationModel> complaintsAndLitigationList = complaintsAndLitigationRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (complaintsAndLitigationList != null && complaintsAndLitigationList.size() > 0) {
					for (int i = 0; i < startupOrganizationChartList.size(); i++) {
						ComplaintsAndLitigationModel complaintsAndLitigationModel = complaintsAndLitigationList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Litigation",
								complaintsAndLitigationModel.getLitigationnature() != null
										&& !complaintsAndLitigationModel.getLitigationnature().isEmpty()
												? complaintsAndLitigationModel.getLitigationnature()
												: " - ");
						map.put("Party",
								complaintsAndLitigationModel.getParty() != null
										&& !complaintsAndLitigationModel.getParty().isEmpty()
												? complaintsAndLitigationModel.getParty()
												: " - ");
						map.put("Amount",
								complaintsAndLitigationModel.getIndicativeamount() != null
										&& !complaintsAndLitigationModel.getIndicativeamount().isEmpty()
												? complaintsAndLitigationModel.getIndicativeamount()
												: " - ");
						complaintsList.add(map);
					}
				}
				List<ImmovablePropertyModel> immovablePropertiesList = immovablePropertyRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (immovablePropertiesList != null && immovablePropertiesList.size() > 0) {
					for (int i = 0; i < immovablePropertiesList.size(); i++) {
						ImmovablePropertyModel immovablePropertyModel = immovablePropertiesList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Address",
								immovablePropertyModel.getAddress() != null
										&& !immovablePropertyModel.getAddress().isEmpty()
												? immovablePropertyModel.getAddress()
												: " - ");
						map.put("Lessor",
								immovablePropertyModel.getLessor() != null
										&& !immovablePropertyModel.getLessor().isEmpty()
												? immovablePropertyModel.getLessor()
												: " - ");
						map.put("Lease",
								immovablePropertyModel.getLease() != null
										&& !immovablePropertyModel.getLease().isEmpty()
												? immovablePropertyModel.getLease()
												: " - ");
						map.put("LeaseTerm",
								immovablePropertyModel.getLeaseterm() != null
										&& !immovablePropertyModel.getLeaseterm().isEmpty()
												? immovablePropertyModel.getLeaseterm()
												: " - ");

						String stampingRegistration = "-";
						if (immovablePropertyModel.getStampingandregistration() != null) {

							if (immovablePropertyModel.getStampingandregistration() == true) {
								stampingRegistration = "Yes";
							} else {
								stampingRegistration = "No";
							}
						}
						map.put("Stamping&Registration", stampingRegistration);

						immovablePropertyList.add(map);
					}
				}
				List<StartupPatentsModel> startuPatentsModels = startupPatentsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startuPatentsModels != null && startuPatentsModels.size() > 0) {
					for (int i = 0; i < startuPatentsModels.size(); i++) {
						StartupPatentsModel patent = startuPatentsModels.get(i);
						String stage = "";
						if (patent.getStage() != null) {
							if (patent.getStage().equals("0")) {
								stage = "Process of Applying";
							}
							if (patent.getStage().equals("1")) {
								stage = "Applied";
							}
							if (patent.getStage().equals("2")) {
								stage = "Granted";
							}
							if (patent.getStage().equals("3")) {
								stage = "yes";
							}
						}
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("PatentName", patent.getName() != null ? patent.getName() : " - ");
						map.put("PatentDescription", patent.getNumber() != null ? patent.getNumber() : " - ");
						map.put("PatentStage", patent.getStage() != null ? stage : " - ");
						patentList.add(map);

					}
				}
				List<IntellectualPropertyModel> intellectualPropertyList = intellectualPropertyRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (intellectualPropertyList != null && intellectualPropertyList.size() > 0) {
					for (int i = 0; i < intellectualPropertyList.size(); i++) {
						IntellectualPropertyModel intellectualPropertyModel = intellectualPropertyList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Property",
								intellectualPropertyModel.getProperty() != null
										&& !intellectualPropertyModel.getProperty().isEmpty()
												? intellectualPropertyModel.getProperty()
												: " - ");
						map.put("Details",
								intellectualPropertyModel.getDetails() != null
										&& !intellectualPropertyModel.getDetails().isEmpty()
												? intellectualPropertyModel.getDetails()
												: " - ");
						map.put("Status",
								intellectualPropertyModel.getStatus() != null
										&& !intellectualPropertyModel.getStatus().isEmpty()
												? intellectualPropertyModel.getStatus()
												: " - ");

						if (intellectualPropertyModel.getFiledoc() != null
								&& !intellectualPropertyModel.getFiledoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(intellectualPropertyModel.getFiledoc(),
									"profile");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("documentCheck", "" + true);
								map.put("logourl", logoURL);
								map.put("documentUrl", docURL);
							} else {
								map.put("documentCheck", "" + false);
								map.put("documentUrl", noDocPng);
							}
						} else {
							map.put("documentCheck", "" + false);
							map.put("documentUrl", noDocPng);
						}
						intellectualProperties.add(map);
					}
				}

				// phase 2

				treeMap.put("confirmofkmpappointment",
						startupLddDetailsModel != null && startupLddDetailsModel.getConfirmofkmpappointment() != null
								? (startupLddDetailsModel.getNonresidentshareholder() == true ? "Yes" : " No")
								: "Not Provided");

				treeMap.put("companyguarantee",
						startupLddDetailsModel != null && startupLddDetailsModel.getCompanyguarantee() != null
								? (startupLddDetailsModel.getCompanyguarantee() == true ? "Yes" : " No")
								: "Not Provided");

				if (startupLddDetailsModel != null && startupLddDetailsModel.getCompanyguarantee() != null
						&& startupLddDetailsModel.getCompanyguarantee() == true) {
					if (startupLddDetailsModel.getCompanyguaranteedoc() != null
							&& !startupLddDetailsModel.getCompanyguaranteedoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(startupLddDetailsModel.getCompanyguaranteedoc(),
								"profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("companyguaranteedoccheck", "" + true);
							treeMap.put("companyguaranteelogourl", logoURL);
							treeMap.put("companyguaranteedocurl", docURL);
						} else {
							treeMap.put("companyguaranteedoccheck", "" + false);
							treeMap.put("companyguaranteelogourl", noDocPng);
						}
					}
				}

				treeMap.put("section185186",
						startupLddDetailsModel != null && startupLddDetailsModel.getSection185186() != null
								? (startupLddDetailsModel.getSection185186() == true ? "Yes" : " No")
								: "Not Provided");

				treeMap.put("section185186compliance",
						startupLddDetailsModel != null && startupLddDetailsModel.getSection185186compliance() != null
								? startupLddDetailsModel.getSection185186compliance()
								: "Not Provided");

				treeMap.put("companyhavewebsite",
						startupLddDetailsModel != null && startupLddDetailsModel.getCompanyhavewebsite() != null
								? (startupLddDetailsModel.getCompanyhavewebsite() == true ? "Yes" : " No")
								: "Not Provided");

				treeMap.put("annualreturndisclosure",
						startupLddDetailsModel != null && startupLddDetailsModel.getAnnualreturndisclosure() != null
								? (startupLddDetailsModel.getAnnualreturndisclosure() == true ? "Yes" : " No")
								: "Not Provided");

				treeMap.put("companydetailsonwebsite",
						startupLddDetailsModel != null && startupLddDetailsModel.getCompanydetailsonwebsite() != null
								? (startupLddDetailsModel.getCompanydetailsonwebsite() == true ? "Yes" : " No")
								: "Not Provided");

				treeMap.put("shareissuetransferforms",
						startupLddDetailsModel != null && startupLddDetailsModel.getShareissuetransferforms() != null
								? startupLddDetailsModel.getShareissuetransferforms()
								: "Not Provided");

				treeMap.put("annualreturns",
						startupLddDetailsModel != null && startupLddDetailsModel.getAnnualreturns() != null
								? (startupLddDetailsModel.getAnnualreturns() == true ? "Yes" : " No")
								: "Not Provided");

				if (startupLddDetailsModel != null && startupLddDetailsModel.getAnnualreturns() != null
						&& startupLddDetailsModel.getAnnualreturns() == true) {
					if (startupLddDetailsModel.getAnnualreturnsdoc() != null
							&& !startupLddDetailsModel.getAnnualreturnsdoc().isEmpty()) {

						HashMap<String, String> urlList = preSignedURL(startupLddDetailsModel.getAnnualreturnsdoc(),
								"profile");

						String docURL = urlList.get("DocURL");
						String logoURL = urlList.get("LogoURL");

						if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
							treeMap.put("annualreturnsdoccheck", "" + true);
							treeMap.put("annualreturnslogourl", logoURL);
							treeMap.put("annualreturnsdocurl", docURL);
						} else {
							treeMap.put("annualreturnsdoccheck", "" + false);
							treeMap.put("annualreturnslogourl", noDocPng);
						}
					}
				}

				treeMap.put("firmsportal",
						startupLddDetailsModel != null && startupLddDetailsModel.getFirmsportal() != null
								? (startupLddDetailsModel.getFirmsportal() == true ? "Yes" : " No")
								: "Not Provided");

				List<CompanyStatutoryRegisterModel> companyStatutoryRegisterList = companyStatutoryRegisterRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (companyStatutoryRegisterList != null && companyStatutoryRegisterList.size() > 0) {
					for (int i = 0; i < companyStatutoryRegisterList.size(); i++) {
						CompanyStatutoryRegisterModel companyStatutoryRegister = companyStatutoryRegisterList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("details",
								companyStatutoryRegister.getDetails() != null
										&& !companyStatutoryRegister.getDetails().isEmpty()
												? companyStatutoryRegister.getDetails()
												: " - ");
						map.put("remarks",
								companyStatutoryRegister.getRemarks() != null
										&& !companyStatutoryRegister.getRemarks().isEmpty()
												? companyStatutoryRegister.getRemarks()
												: " - ");

						if (companyStatutoryRegister.getStatutoryregisterdoc() != null
								&& !companyStatutoryRegister.getStatutoryregisterdoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(
									companyStatutoryRegister.getStatutoryregisterdoc(), "documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("statutoryregisterdoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("statutoryregisterdocurl", docURL);
							} else {
								map.put("statutoryregisterdoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("statutoryregisterdoccheck", "" + false);
							map.put("logourl", noDocPng);
						}
						companyStatutoryRegisterMapList.add(map);
					}
				}

				List<CompanyRocFiledModel> companyRocFiledList = companyRocFiledRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (companyRocFiledList != null && companyRocFiledList.size() > 0) {

					for (int i = 0; i < companyRocFiledList.size(); i++) {
						CompanyRocFiledModel companyRocFiledModel = companyRocFiledList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("year",
								companyRocFiledModel.getFinancialyear() != null
										&& !companyRocFiledModel.getFinancialyear().isEmpty()
												? companyRocFiledModel.getFinancialyear()
												: " - ");
						map.put("remarks",
								companyRocFiledModel.getRemarks() != null
										&& !companyRocFiledModel.getRemarks().isEmpty()
												? companyRocFiledModel.getRemarks()
												: " - ");
						map.put("formfiled",
								companyRocFiledModel.getFormfiled() != null
										? (companyRocFiledModel.getFormfiled() == true ? "Yes" : "No")
										: " - ");

						if (companyRocFiledModel.getFiledrocdoc() != null
								&& !companyRocFiledModel.getFiledrocdoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(companyRocFiledModel.getFiledrocdoc(),
									"documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("filedrocdoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("filedrocdocurl", docURL);
							} else {
								map.put("filedrocdoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("filedrocdoccheck", "" + false);
							map.put("logourl", noDocPng);
						}
						companyRocFiledMapList.add(map);
					}
				}

				List<CompanyMeetingsModel> companyBoardMeetingsList = companyMeetingsRepository
						.findByStartupapplicationidAndTypeAndActive(startupApplicationModel.getId(), "Board", true);
				if (companyBoardMeetingsList != null && companyBoardMeetingsList.size() > 0) {

					for (int i = 0; i < companyBoardMeetingsList.size(); i++) {
						CompanyMeetingsModel companyMeetingsModel = companyBoardMeetingsList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("year",
								companyMeetingsModel.getFinancialyear() != null
										&& !companyMeetingsModel.getFinancialyear().isEmpty()
												? companyMeetingsModel.getFinancialyear()
												: " - ");
						map.put("date",
								companyMeetingsModel.getDate() != null && !companyMeetingsModel.getDate().isEmpty()
										? companyMeetingsModel.getDate()
										: " - ");
						map.put("remarks",
								companyMeetingsModel.getRemarks() != null
										&& !companyMeetingsModel.getRemarks().isEmpty()
												? companyMeetingsModel.getRemarks()
												: " - ");

						if (companyMeetingsModel.getMaintainedboarddoc() != null
								&& !companyMeetingsModel.getMaintainedboarddoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(companyMeetingsModel.getMaintainedboarddoc(),
									"documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("maintainedboarddoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("maintainedboarddocurl", docURL);
							} else {
								map.put("maintainedboarddoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("maintainedboarddoccheck", "" + false);
							map.put("logourl", noDocPng);
						}
						companyBoardMeetingsMapList.add(map);
					}
				}

				List<CompanyMeetingsModel> companyGeneralMeetingsList = companyMeetingsRepository
						.findByStartupapplicationidAndTypeAndActive(startupApplicationModel.getId(), "General", true);
				if (companyGeneralMeetingsList != null && companyGeneralMeetingsList.size() > 0) {

					for (int i = 0; i < companyGeneralMeetingsList.size(); i++) {
						CompanyMeetingsModel companyMeetingsModel = companyGeneralMeetingsList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("year",
								companyMeetingsModel.getFinancialyear() != null
										&& !companyMeetingsModel.getFinancialyear().isEmpty()
												? companyMeetingsModel.getFinancialyear()
												: " - ");
						map.put("date",
								companyMeetingsModel.getDate() != null && !companyMeetingsModel.getDate().isEmpty()
										? companyMeetingsModel.getDate()
										: " - ");
						map.put("remarks",
								companyMeetingsModel.getRemarks() != null
										&& !companyMeetingsModel.getRemarks().isEmpty()
												? companyMeetingsModel.getRemarks()
												: " - ");

						if (companyMeetingsModel.getMaintainedboarddoc() != null
								&& !companyMeetingsModel.getMaintainedboarddoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(companyMeetingsModel.getMaintainedboarddoc(),
									"documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("maintainedboarddoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("maintainedboarddocurl", docURL);
							} else {
								map.put("maintainedboarddoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("maintainedboarddoccheck", "" + false);
							map.put("logourl", noDocPng);
						}
						companyGeneralMeetingsMapList.add(map);
					}
				}

				List<MaterialAgreementsModel> materialAgreementsList = materialAgreementsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (materialAgreementsList != null && materialAgreementsList.size() > 0) {
					for (int i = 0; i < materialAgreementsList.size(); i++) {
						MaterialAgreementsModel materialAgreementsModel = materialAgreementsList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("PartyName",
								materialAgreementsModel.getPartyname() != null
										&& !materialAgreementsModel.getPartyname().isEmpty()
												? materialAgreementsModel.getPartyname()
												: " - ");
						map.put("ContractType",
								materialAgreementsModel.getContracttype() != null
										&& !materialAgreementsModel.getContracttype().isEmpty()
												? materialAgreementsModel.getContracttype()
												: " - ");
						map.put("ValuePerAnnum",
								materialAgreementsModel.getValueperannum() != null
										&& !materialAgreementsModel.getValueperannum().isEmpty()
												? materialAgreementsModel.getValueperannum()
												: " - ");
						map.put("ValidityPeriod",
								materialAgreementsModel.getValidityperiod() != null
										&& !materialAgreementsModel.getValidityperiod().isEmpty()
												? materialAgreementsModel.getValidityperiod()
												: " - ");

						materialAgreementsListMap.add(map);
					}
				}

				List<StartupShareHoldingPatternModel> startupShareHoldPatternModelList = shareHoldingPatternsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupShareHoldPatternModelList != null && startupShareHoldPatternModelList.size() > 0) {
					for (int i = 0; i < startupShareHoldPatternModelList.size(); i++) {
						StartupShareHoldingPatternModel shareHoldingPatternModel = startupShareHoldPatternModelList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Date",
								shareHoldingPatternModel.getDate() != null
										? shareHoldingPatternModel.getDate().toString()
										: " - ");
						map.put("DulyStamped", shareHoldingPatternModel.isDulystamped() ? "Yes" : "No");
						map.put("Shares",
								shareHoldingPatternModel.getShares() != null ? shareHoldingPatternModel.getShares()
										: " - ");
						map.put("CertfNo",
								shareHoldingPatternModel.getCertfno() != null
										&& !shareHoldingPatternModel.getCertfno().isEmpty()
												? shareHoldingPatternModel.getCertfno()
												: " - ");
						map.put("Name",
								shareHoldingPatternModel.getName() != null
										&& !shareHoldingPatternModel.getName().isEmpty()
												? shareHoldingPatternModel.getName()
												: " - ");

						startupShareHoldingPatternList.add(map);
					}
				}

				List<StartupDirectorsIntCompaniesModel> startupDirectorsIntCompaniesModelList = startupDirectorsIntCompaniesRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (startupDirectorsIntCompaniesModelList != null && startupDirectorsIntCompaniesModelList.size() > 0) {
					for (int i = 0; i < startupDirectorsIntCompaniesModelList.size(); i++) {
						StartupDirectorsIntCompaniesModel directorsIntCompaniesModel = startupDirectorsIntCompaniesModelList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Name",
								directorsIntCompaniesModel.getName() != null
										&& !directorsIntCompaniesModel.getName().isEmpty()
												? directorsIntCompaniesModel.getName()
												: " - ");
						map.put("Address",
								directorsIntCompaniesModel.getAddress() != null
										&& !directorsIntCompaniesModel.getAddress().isEmpty()
												? directorsIntCompaniesModel.getAddress()
												: " - ");
						map.put("DIN",
								directorsIntCompaniesModel.getDin() != null
										&& !directorsIntCompaniesModel.getDin().isEmpty()
												? directorsIntCompaniesModel.getDin()
												: " - ");
						map.put("Interested", directorsIntCompaniesModel.isInterested() ? "Yes" : "No");
						map.put("Date",
								directorsIntCompaniesModel.getDateoffiling() != null
										&& !directorsIntCompaniesModel.getDateoffiling().isEmpty()
												? directorsIntCompaniesModel.getDateoffiling()
												: " - ");

						directorsInterestedCompaniesList.add(map); // Add the map to the list
					}
				}

				List<RemunerationPaidToDirectorsModel> remunerationPaidToDirectorsModelList = remunerationDirectorsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (remunerationPaidToDirectorsModelList != null && remunerationPaidToDirectorsModelList.size() > 0) {
					for (int i = 0; i < remunerationPaidToDirectorsModelList.size(); i++) {
						RemunerationPaidToDirectorsModel remunerationPaidToDirectorsModel = remunerationPaidToDirectorsModelList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Date",
								remunerationPaidToDirectorsModel.getDate() != null
										? remunerationPaidToDirectorsModel.getDate().toString()
										: " - ");
						map.put("FY",
								remunerationPaidToDirectorsModel.getFy() != null
										&& !remunerationPaidToDirectorsModel.getFy().isEmpty()
												? remunerationPaidToDirectorsModel.getFy()
												: " - ");
						map.put("Name",
								remunerationPaidToDirectorsModel.getName() != null
										&& !remunerationPaidToDirectorsModel.getName().isEmpty()
												? remunerationPaidToDirectorsModel.getName()
												: " - ");
						map.put("Remuneration",
								remunerationPaidToDirectorsModel.getRemuneration() != null
										? remunerationPaidToDirectorsModel.getRemuneration().toString()
										: " - ");

						remunerationPaidToDirectorsList.add(map); // Add the map to the list
					}
				}

				List<RelatedPartyTransactionsModel> relatedPartyTransactionsModelList = relatedPartyTransactionsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (relatedPartyTransactionsModelList != null && relatedPartyTransactionsModelList.size() > 0) {
					for (int i = 0; i < relatedPartyTransactionsModelList.size(); i++) {
						RelatedPartyTransactionsModel relatedPartyTransactionsModel = relatedPartyTransactionsModelList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("FY",
								relatedPartyTransactionsModel.getFy() != null
										&& !relatedPartyTransactionsModel.getFy().isEmpty()
												? relatedPartyTransactionsModel.getFy()
												: " - ");
						map.put("Name",
								relatedPartyTransactionsModel.getName() != null
										&& !relatedPartyTransactionsModel.getName().isEmpty()
												? relatedPartyTransactionsModel.getName()
												: " - ");
						map.put("Nature",
								relatedPartyTransactionsModel.getNature() != null
										&& !relatedPartyTransactionsModel.getNature().isEmpty()
												? relatedPartyTransactionsModel.getNature()
												: " - ");
						map.put("Amount", String.valueOf(relatedPartyTransactionsModel.getAmount()));

						if (relatedPartyTransactionsModel.getDirectorloandeclarationdoc() != null
								&& !relatedPartyTransactionsModel.getDirectorloandeclarationdoc().isEmpty()) {

							HashMap<String, String> urlList = preSignedURL(
									relatedPartyTransactionsModel.getDirectorloandeclarationdoc(), "documents");

							String docURL = urlList.get("DocURL");
							String logoURL = urlList.get("LogoURL");

							if ((docURL != null && !docURL.isEmpty()) && logoURL != null && !logoURL.isEmpty()) {
								map.put("dirloandeclarationdoccheck", "" + true);
								map.put("logourl", logoURL);
								map.put("dirloandeclarationdocurl", docURL);
							} else {
								map.put("dirloandeclarationdoccheck", "" + false);
								map.put("logourl", noDocPng);
							}
						} else {
							map.put("dirloandeclarationdoccheck", "" + false);
							map.put("logourl", noDocPng);
						}

						map.put("Date",
								relatedPartyTransactionsModel.getBoardauthdate() != null
										&& !relatedPartyTransactionsModel.getBoardauthdate().isEmpty()
												? relatedPartyTransactionsModel.getBoardauthdate()
												: " - ");
						map.put("DPT3",
								relatedPartyTransactionsModel.getDpt3Filed() != null
										? (relatedPartyTransactionsModel.getDpt3Filed() == true ? "Yes" : "No")
										: " - ");

						relatedPartyTransactionsList.add(map); // Add the map to the list
					}
				}

				List<DetailsOfBorrowingsModel> detailsOfBorrowingsModelList = detailsOfBorrowingsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (detailsOfBorrowingsModelList != null && detailsOfBorrowingsModelList.size() > 0) {
					for (int i = 0; i < detailsOfBorrowingsModelList.size(); i++) {
						DetailsOfBorrowingsModel detailsOfBorrowingsModel = detailsOfBorrowingsModelList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Name",
								detailsOfBorrowingsModel.getName() != null
										&& !detailsOfBorrowingsModel.getName().isEmpty()
												? detailsOfBorrowingsModel.getName()
												: " - ");
						map.put("Amount", String.valueOf(detailsOfBorrowingsModel.getAmount()));

						map.put("Secured",
								detailsOfBorrowingsModel.getSecured() != null
										? detailsOfBorrowingsModel.getSecured().toString()
										: " - ");
						map.put("TermsOrInterest",
								detailsOfBorrowingsModel.getTermsorinterest() != null
										&& !detailsOfBorrowingsModel.getTermsorinterest().isEmpty()
												? detailsOfBorrowingsModel.getTermsorinterest()
												: " - ");
						map.put("Date",
								detailsOfBorrowingsModel.getDate() != null
										? detailsOfBorrowingsModel.getDate().toString()
										: " - ");
						map.put("DPT3Filed",
								detailsOfBorrowingsModel.getDpt3filed() != null
										? detailsOfBorrowingsModel.getDpt3filed().toString()
										: " - ");
						map.put("BoardAuthorizationDate",
								detailsOfBorrowingsModel.getBoardauthdate() != null
										&& !detailsOfBorrowingsModel.getBoardauthdate().isEmpty()
												? detailsOfBorrowingsModel.getBoardauthdate().toString()
												: " - ");

						detailsOfBorrowingsList.add(map); // Add the map to the list
					}
				}

				List<CompanyInvestmentsOrLoanModel> companyInvestmentsOrLoanList = companyInvestmentsOrLoanRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

				if (companyInvestmentsOrLoanList != null && companyInvestmentsOrLoanList.size() > 0) {
					for (int i = 0; i < companyInvestmentsOrLoanList.size(); i++) {
						CompanyInvestmentsOrLoanModel companyInvestmentsOrLoanModel = companyInvestmentsOrLoanList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Name",
								companyInvestmentsOrLoanModel.getName() != null
										&& !companyInvestmentsOrLoanModel.getName().isEmpty()
												? companyInvestmentsOrLoanModel.getName()
												: " - ");
						map.put("Amount", String.valueOf(companyInvestmentsOrLoanModel.getAmount()));
						map.put("Nature",
								companyInvestmentsOrLoanModel.getNature() != null
										&& !companyInvestmentsOrLoanModel.getNature().isEmpty()
												? companyInvestmentsOrLoanModel.getNature()
												: " - ");
						map.put("FY",
								companyInvestmentsOrLoanModel.getFy() != null
										&& !companyInvestmentsOrLoanModel.getFy().isEmpty()
												? companyInvestmentsOrLoanModel.getFy()
												: " - ");

						companyInvestmentsOrLoans.add(map); // Add the map to the list
					}
				}

				List<ExistingAuditorAppointmentModel> existingAuditorAppointmentList = existingAuditorAppointmentRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (existingAuditorAppointmentList != null && existingAuditorAppointmentList.size() > 0) {

					for (int i = 0; i < companyInvestmentsOrLoanList.size(); i++) {
						ExistingAuditorAppointmentModel existingAuditorAppointmentModel = existingAuditorAppointmentList
								.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Name",
								existingAuditorAppointmentModel.getName() != null
										&& !existingAuditorAppointmentModel.getName().isEmpty()
												? existingAuditorAppointmentModel.getName()
												: " - ");
						map.put("Period",
								existingAuditorAppointmentModel.getPeriod() != null
										&& !existingAuditorAppointmentModel.getPeriod().isEmpty()
												? existingAuditorAppointmentModel.getPeriod()
												: " - ");
						map.put("Remuneration",
								existingAuditorAppointmentModel.getRemuneration() != null
										&& !existingAuditorAppointmentModel.getRemuneration().isEmpty()
												? existingAuditorAppointmentModel.getRemuneration()
												: " - ");
						map.put("Date",
								existingAuditorAppointmentModel.getDate() != null
										&& !existingAuditorAppointmentModel.getDate().isEmpty()
												? existingAuditorAppointmentModel.getDate()
												: " - ");

						existingAuditorAppointmentMapList.add(map);
					}
				}

				List<AnnualFilingsLast3YearsModel> annualFilingsLast3YearsList = annualFilingsLast3YearsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (existingAuditorAppointmentList != null && existingAuditorAppointmentList.size() > 0) {

					for (int i = 0; i < annualFilingsLast3YearsList.size(); i++) {
						AnnualFilingsLast3YearsModel annualFilingsLast3Years = annualFilingsLast3YearsList.get(i);
						Map<String, String> map = new TreeMap<>();
						map.put("sno", String.valueOf(i + 1));
						map.put("Year",
								annualFilingsLast3Years.getFinancialyear() != null
										&& !annualFilingsLast3Years.getFinancialyear().isEmpty()
												? annualFilingsLast3Years.getFinancialyear()
												: " - ");
						map.put("Formfiled",
								annualFilingsLast3Years.getFormfiled() != null
										&& !annualFilingsLast3Years.getFormfiled().isEmpty()
												? annualFilingsLast3Years.getFormfiled()
												: " - ");
						map.put("Date",
								annualFilingsLast3Years.getDateoffiling() != null
										&& !annualFilingsLast3Years.getDateoffiling().isEmpty()
												? annualFilingsLast3Years.getDateoffiling()
												: " - ");

						annualFilingsLast3YearsMapList.add(map);
					}
				}

				treeMap.put("priorOperations",
						startupFddDetailsModel != null && startupFddDetailsModel.getPrioroperations() != null
								? (startupFddDetailsModel.getPrioroperations() == true ? "Yes" : " No")
								: "Not Provided");
				treeMap.put("priorEntity",
						startupFddDetailsModel != null && startupFddDetailsModel.getPriorentity() != null
								? (startupFddDetailsModel.getPriorentity() == true ? "Yes" : " No")
								: "Not Provided");

				treeMapList.add(treeMap);

				context.setVariable("Startups", treeMapList);
				context.setVariable("branches", branchList);
				context.setVariable("policies", policyList);
				context.setVariable("leaseRental", leaseRentalList);
				context.setVariable("businessSpecLise", businessSpecLiseList);
				context.setVariable("laborLawList", laborLawList);
				context.setVariable("Teams", teamList);
				context.setVariable("complaintsList", complaintsList);
				context.setVariable("immovablePropertyList", immovablePropertyList);
				context.setVariable("Patents", patentList);
				context.setVariable("companyInsuranceList", companyInsuranceList);
				context.setVariable("intellectualProperties", intellectualProperties);
				context.setVariable("companyStatutoryRegisterMapList", companyStatutoryRegisterMapList);
				context.setVariable("companyRocFiledMapList", companyRocFiledMapList);
				context.setVariable("companyBoardMeetingsMapList", companyBoardMeetingsMapList);
				context.setVariable("companyGeneralMeetingsMapList", companyGeneralMeetingsMapList);
				context.setVariable("materialAgreementsListMap", materialAgreementsListMap);
				context.setVariable("startupShareHoldingPatternList", startupShareHoldingPatternList);
				context.setVariable("directorsInterestedCompaniesList", directorsInterestedCompaniesList);
				context.setVariable("remunerationPaidToDirectorsList", remunerationPaidToDirectorsList);
				context.setVariable("relatedPartyTransactionsList", relatedPartyTransactionsList);
				context.setVariable("detailsOfBorrowingsList", detailsOfBorrowingsList);
				context.setVariable("companyInvestmentsOrLoans", companyInvestmentsOrLoans);
				context.setVariable("existingAuditorAppointmentMapList", existingAuditorAppointmentMapList);
				context.setVariable("annualFilingsLast3YearsMapList", annualFilingsLast3YearsMapList);

				// Process HTML template
				TemplateEngine templateEngine = new TemplateEngine();
				templateEngine.setTemplateResolver(templateResolver);
				String html = templateEngine.process("LDDPdf", context);

				try {
					// Convert HTML to PDF
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					ITextRenderer renderer = new ITextRenderer();
					renderer.setDocumentFromString(html);
					renderer.layout();
					renderer.createPDF(outputStream);
					outputStream.close();
					byte[] pdfBytes = outputStream.toByteArray();

					DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
					String currentDateTime = dateFormatter.format(new Date());
					String filename = "Startups_DD_" + currentDateTime + ".pdf";
					hashmap.put(filename, pdfBytes);
				} catch (IOException | DocumentException e) {
					e.getMessage();
				}
				lddHash.putAll(hashmap);
			}
			if (roleid == 7 || roleid == 3) {
				if (profilePdfHash != null) {
					pdfHash.putAll(profilePdfHash);
				}
			}
			if (roleid == 10 || roleid == 13 || roleid == 12) {
				if (profilePdfHash != null) {
					pdfHash.putAll(profilePdfHash);
				}
				if (status > 4) {
					if (bddPdfHash != null) {
						pdfHash.putAll(bddPdfHash);
					}
					if (status > 7) {
						if (deepdivePdfHash != null) {
							pdfHash.putAll(deepdivePdfHash);
						}
					}
				}
			}
			if (roleid == 14 || roleid == 15 || roleid == 9 || roleid == 8 || roleid == 11) {
				if (profilePdfHash != null) {
					pdfHash.putAll(profilePdfHash);
				}
				if (status > 4) {
					if (bddPdfHash != null) {
						pdfHash.putAll(bddPdfHash);
					}
					if (status > 7) {
						if (deepdivePdfHash != null) {
							pdfHash.putAll(deepdivePdfHash);
						}
					}
					if (status > 16) {
						if (fddHash != null) {
							pdfHash.putAll(fddHash);
							pdfHash.putAll(lddHash);
						}
					}
				}
			}

			HashMap<String, String> hashmap = new HashMap<>();
			hashmap.put("startupname", userModel.getName());
			hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
			if (pdfHash != null && !pdfHash.isEmpty()) {
				emailUtilV2.sendStartupAppPDFMail(scstTeamUserModel.getEmail(), hashmap, pdfHash, "APPLICATION",
						"scst");
			}

		} catch (

		Exception e) {
			e.printStackTrace();
		}
	}

	private HashMap<String, String> preSignedURL(String fileName, String bucketName) {

		HashMap<String, String> urlList = new HashMap<String, String>();

		if (fileName != null && !fileName.isEmpty()) {

			String fileFormat = fileName.substring(fileName.lastIndexOf(".") + 1);
			String logoURL = null;
			if (fileFormat != null && !fileFormat.isEmpty()) {

				if (fileFormat.equalsIgnoreCase("xlsx") || fileFormat.equalsIgnoreCase("csv")) {
					logoURL = generalConfigUtil.excelpng();
				} else if (fileFormat.equalsIgnoreCase("doc") || fileFormat.equalsIgnoreCase("docx")) {
					logoURL = generalConfigUtil.docpng();
				} else {
					logoURL = generalConfigUtil.pdfpng();
				}
				urlList.put("LogoURL", logoURL);
			}

			String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(167, bucketName, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				urlList.put("DocURL", preSignedFileUrl);
			}
		}
		return urlList;
	}
}
