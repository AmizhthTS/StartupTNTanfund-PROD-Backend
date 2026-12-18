package com.startuptn.tanfund.service.implementation;

import java.awt.Color;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.ThresholdAlertDetailsDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.entitymodel.AwardsModel;
import com.startuptn.tanfund.entitymodel.StartupAdvisoriesModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBusinessCustomerModel;
import com.startuptn.tanfund.entitymodel.StartupCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupFoundersModel;
import com.startuptn.tanfund.entitymodel.StartupFundDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupFundHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupFundUtilizationModel;
import com.startuptn.tanfund.entitymodel.StartupFundingProgramsModel;
import com.startuptn.tanfund.entitymodel.StartupMarketCompetitorsModel;
import com.startuptn.tanfund.entitymodel.StartupOrganizationalSupportModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupPatentsModel;
import com.startuptn.tanfund.entitymodel.StartupProductsModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupTeamDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupTractionsModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.VendorModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupAdvisoriesTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFoundersTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundDetailsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundHistoryTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundingProgramsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupOrganizationalSupportTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupProductsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupTractionsTanseedModel;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.AwardsRepository;
import com.startuptn.tanfund.repository.PartnerHubMappingRespository;
import com.startuptn.tanfund.repository.StartupAdvisoriesRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBusinessCustomerRepository;
import com.startuptn.tanfund.repository.StartupCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupFoundersRepository;
import com.startuptn.tanfund.repository.StartupFundDetailsRepository;
import com.startuptn.tanfund.repository.StartupFundHistoryRepository;
import com.startuptn.tanfund.repository.StartupFundUtilizationRepository;
import com.startuptn.tanfund.repository.StartupFundingProgramsRepository;
import com.startuptn.tanfund.repository.StartupMarketCompetitorsRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupPatentsRepository;
import com.startuptn.tanfund.repository.StartupProductsRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.StartupSupportOrganisationRepository;
import com.startuptn.tanfund.repository.StartupTeamDetailsRepository;
import com.startuptn.tanfund.repository.StartupTractionsRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.repository.VendorRepository;
import com.startuptn.tanfund.repository.tanseed.StartupAdvisoriesTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupApplicationTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFoundersTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundDetailsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundHistoryTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupFundingProgramsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupOrganizationalSupportTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupProductsTanseedRepository;
import com.startuptn.tanfund.repository.tanseed.StartupTractionsTanseedRepository;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.EmailUtilV2;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@Service
@EnableAsync
public class ExportStartupsImpl {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupFundingProgramsRepository startupFundingProgramsRepository;

	@Autowired
	private StartupFundHistoryRepository startupFundHistoryRepository;

	@Autowired
	private StartupFoundersRepository startupFoundersRepository;

	@Autowired
	private StartupAdvisoriesRepository startupAdvisoriesRepository;

	@Autowired
	private StartupProductsRepository startupProductsRepository;

	@Autowired
	private StartupTractionsRepository startupTractionsRepository;

	@Autowired
	private StartupFundDetailsRepository startupFundDetailsRepository;

	@Autowired
	private StartupSupportOrganisationRepository startupSupportOrganisationRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private StartupFundUtilizationRepository startupFundUtilizationRepository;

	@Autowired
	private StartupTeamDetailsRepository startupTeamDetailsRepository;

	@Autowired
	private StartupPatentsRepository startupPatentsRepository;

	@Autowired
	private StartupBusinessCustomerRepository startupBusinessCustomerRepository;

	@Autowired
	private StartupMarketCompetitorsRepository startupMarketCompetitorsRepository;

	@Autowired
	private StartupCompetitorsRepository startupCompetitorsRepository;

	@Autowired
	private AwardsRepository awardsRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private VendorRepository vendorRepository;

	@Autowired
	private PartnerHubMappingRespository partnerHubMappingRespository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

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

	AesUtil util = new AesUtil(128, 1024);

	public void exportTanseedStartups(List<UserModel> userModelList, HttpServletResponse response) throws IOException {

		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("Basic Details");
		Row row = spreadsheet.createRow(0);
		XSSFSheet spreadsheet2 = workbook.createSheet("Application Form");
		Row row2 = spreadsheet2.createRow(0);
		XSSFSheet spreadsheet3 = workbook.createSheet("Prev Fundraising History");
		Row row3 = spreadsheet3.createRow(0);
		XSSFSheet spreadsheet4 = workbook.createSheet("Funding Programs");
		Row row4 = spreadsheet4.createRow(0);
		XSSFSheet spreadsheet5 = workbook.createSheet("Founders");
		Row row5 = spreadsheet5.createRow(0);
		XSSFSheet spreadsheet6 = workbook.createSheet("Advisories or Mentors");
		Row row6 = spreadsheet6.createRow(0);
		XSSFSheet spreadsheet7 = workbook.createSheet("Organizational Supports");
		Row row7 = spreadsheet7.createRow(0);
		XSSFSheet spreadsheet8 = workbook.createSheet("Product Details");
		Row row8 = spreadsheet8.createRow(0);
		XSSFSheet spreadsheet9 = workbook.createSheet("Tractions Details");
		Row row9 = spreadsheet9.createRow(0);
		XSSFSheet spreadsheet10 = workbook.createSheet("Funding Purpose Details");
		Row row10 = spreadsheet10.createRow(0);
		XSSFSheet spreadsheet11 = workbook.createSheet("Uploaded Documents");
		Row row11 = spreadsheet11.createRow(0);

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

		createCell(row, 0, "Startup Name", style, spreadsheet);
		createCell(row, 1, "Phone", style, spreadsheet);
		createCell(row, 2, "Email", style, spreadsheet);
		createCell(row, 3, "UserName", style, spreadsheet);
		createCell(row, 4, "Partner Names", style, spreadsheet);

		createCell(row2, 0, "Startup Name", style, spreadsheet2);
		createCell(row2, 1, "Company Incorporation Date", style, spreadsheet2);
		createCell(row2, 2, "Legal Entity", style, spreadsheet2);
		createCell(row2, 3, "Current Growth Stage of Startup", style, spreadsheet2);
		createCell(row2, 4, "Sector", style, spreadsheet2);
		createCell(row2, 5, "Startup Description", style, spreadsheet2);
		createCell(row2, 6, "Problem statement Brief", style, spreadsheet2);
		createCell(row2, 7, "Proposed solution Brief", style, spreadsheet2);
		createCell(row2, 8, "Incorporation Certificate Link", style, spreadsheet2);
		createCell(row2, 9, "Website", style, spreadsheet2);
		createCell(row2, 10, "Email", style, spreadsheet2);
		createCell(row2, 11, "Phone Number", style, spreadsheet2);
		createCell(row2, 12, "Linkedin", style, spreadsheet2);
		createCell(row2, 13, "Startup Logo Link", style, spreadsheet2);
		createCell(row2, 14, "City", style, spreadsheet2);
		createCell(row2, 15, "State", style, spreadsheet2);
		createCell(row2, 16, "Country", style, spreadsheet2);

		createCell(row2, 17, "Excepted Valution", style, spreadsheet2);
		createCell(row2, 18, "Preferred Investor Type", style, spreadsheet2);
		createCell(row2, 19, "Desired Funding Amount", style, spreadsheet2);
		createCell(row2, 20, "Preferred Funding Instrument", style, spreadsheet2);
		createCell(row2, 21, "Revenue Stage", style, spreadsheet2);
		createCell(row2, 22, "Annual Revenue", style, spreadsheet2);
		createCell(row2, 23, "Monthly Burn Rate", style, spreadsheet2);
		createCell(row2, 24, "Total Funds Raised till Date", style, spreadsheet2);

		createCell(row2, 25, "Currently Incubated?", style, spreadsheet2);
		createCell(row2, 26, "If Yes Incubation Center Name", style, spreadsheet2);
		createCell(row2, 27, "Receiving support?", style, spreadsheet2);

		createCell(row2, 28, "About the Startup", style, spreadsheet2);
		createCell(row2, 29, "Do you Own Patents", style, spreadsheet2);
		createCell(row2, 30, "Technology Stack", style, spreadsheet2);
		createCell(row2, 31, "Market Analysis", style, spreadsheet2);

		createCell(row2, 32, "Business Model", style, spreadsheet2);
		createCell(row2, 33, "Revenue Generation Model", style, spreadsheet2);
		createCell(row2, 34, "Go To Market Strategy", style, spreadsheet2);

		createCell(row2, 35, "No of Customers", style, spreadsheet2);
		createCell(row2, 36, "Growth Rate", style, spreadsheet2);
		createCell(row2, 37, "Major Achievements", style, spreadsheet2);
		createCell(row2, 38, "Testimonial", style, spreadsheet2);

		createCell(row2, 39, "Previous Funding Rounds", style, spreadsheet2);
		createCell(row2, 40, "Startup Category", style, spreadsheet2);
		createCell(row2, 41, "DPIIT Reg Number", style, spreadsheet2);

		// Previous Fundraised History
		createCell(row3, 0, "Startup Name", style, spreadsheet3);
		createCell(row3, 1, "Fund Raised", style, spreadsheet3);
		createCell(row3, 2, "Organization Name", style, spreadsheet3);
		createCell(row3, 3, "Instrument Type", style, spreadsheet3);

		// Funding Programs
		createCell(row4, 0, "Startup Name", style, spreadsheet4);
		createCell(row4, 1, "Type", style, spreadsheet4);
		createCell(row4, 2, "Partner", style, spreadsheet4);
		createCell(row4, 3, "Program", style, spreadsheet4);

		// Founders
		createCell(row5, 0, "Startup Name", style, spreadsheet5);
		createCell(row5, 1, "Founder Name", style, spreadsheet5);
		createCell(row5, 2, "LinkedIn", style, spreadsheet5);
		createCell(row5, 3, "Brief", style, spreadsheet5);

		// Advisories / Mentors
		createCell(row6, 0, "Startup Name", style, spreadsheet6);
		createCell(row6, 1, "Advisory or Mentors Name", style, spreadsheet6);
		createCell(row6, 2, "Advisory or Mentors LinkedIn", style, spreadsheet6);

		// Organizational Support
		createCell(row7, 0, "Startup Name", style, spreadsheet7);
		createCell(row7, 1, "Organization Name", style, spreadsheet7);
		createCell(row7, 2, "Nature of Support", style, spreadsheet7);

		// Product Details
		createCell(row8, 0, "Startup Name", style, spreadsheet8);
		createCell(row8, 1, "Product Name", style, spreadsheet8);
		createCell(row8, 2, "Product Link", style, spreadsheet8);
		createCell(row8, 3, "Product Road Map", style, spreadsheet8);
		createCell(row8, 4, "Product Image", style, spreadsheet8);

		// Tractions Details
		createCell(row9, 0, "Startup Name", style, spreadsheet9);
		createCell(row9, 1, "Tractions Type", style, spreadsheet9);
		createCell(row9, 2, "Tractions Value", style, spreadsheet9);

		// Funding Purpose Details
		createCell(row10, 0, "Startup Name", style, spreadsheet10);
		createCell(row10, 1, "Funding Purpose", style, spreadsheet10);
		createCell(row10, 2, "Fund Amount", style, spreadsheet10);

		// Uploaded Documents
		createCell(row11, 0, "Startup Name", style, spreadsheet11);
		createCell(row11, 1, "PitchDeck (Startup Presentation)", style, spreadsheet11);
		createCell(row11, 2, "Financial Projections", style, spreadsheet11);
		createCell(row11, 3, "Customer and User Data", style, spreadsheet11);
		createCell(row11, 4, "Market Analysis or Reports", style, spreadsheet11);
		createCell(row11, 5, "Any other Supporting Documentation", style, spreadsheet11);
		createCell(row11, 6, "Elevator Pitch of Startup", style, spreadsheet11);
		createCell(row11, 7, "Video Pitch/Product Demo", style, spreadsheet11);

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
		int rowCount2 = 1;
		int rowCount3 = 1;
		int rowCount4 = 1;
		int rowCount5 = 1;
		int rowCount6 = 1;
		int rowCount7 = 1;
		int rowCount8 = 1;
		int rowCount9 = 1;
		int rowCount10 = 1;
		int rowCount11 = 1;
		for (UserModel userModel : userModelList) {
			Row row1 = spreadsheet.createRow(rowCount++);
			int columnCount1 = 0;
			createCell(row1, columnCount1++, "" + userModel.getName(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getPhone(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getEmail(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getUsername(), style2, spreadsheet);

			List<StartupPartnerModel> partnerList = startupPartnerRepository.findByStartupidAndActive(userModel.getId(),
					true);
			if (partnerList != null && partnerList.size() > 0) {
				List<String> names = new ArrayList<>();
				for (StartupPartnerModel partnerModel : partnerList) {
					UserModel partnerUserModel = userRepository.findByIdAndActive(partnerModel.getPartnerorinvestorid(),
							true);

					if (partnerUserModel != null) {
						names.add(partnerUserModel.getName());
					}
				}
				if (names.size() > 0) {
					String partnersName = String.join(" , ", names);
					createCell(row1, columnCount1++, partnersName, style2, spreadsheet);
				} else {
					createCell(row1, columnCount1++, "NA", style2, spreadsheet);
				}
			} else {
				createCell(row1, columnCount1++, "NA", style2, spreadsheet);
			}

			int columnCount2 = 0;
			StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationModel != null) {
				Row row22 = spreadsheet2.createRow(rowCount2++);
				createCell(row22, columnCount2++, "" + userModel.getName(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncorporateddate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getEntitytype(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupstage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getSector(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefstartupdescription(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproblemstatement(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproposedsolution(), style2,
						spreadsheet2);

				if (startupApplicationModel.getIncorpcertificatename() != null
						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getIncorpcertificatename();

					String incorpCertificateName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + incorpCertificateName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getWebsite(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getEmail(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getPhone(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getLinkedin(), style2, spreadsheet2);

				if (startupApplicationModel.getStartuplogoname() != null
						&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
					String fileName = startupApplicationModel.getStartuplogoname();
					String startuplogoName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + startuplogoName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getCity(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getState(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getCountry(), style2, spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getTentativevaluation(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPrefinvestortype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestticketsize(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestmentinstrumenttype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenustage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getAnnualrevenue(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMonthlyburnrate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTotalfundsraised(), style2,
						spreadsheet2);
				if (startupApplicationModel.getCurrentlyincubated() != null) {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getCurrentlyincubated(), style2,
							spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncubationcentername(), style2,
						spreadsheet2);
				if (startupApplicationModel.getReceivingsupport() != null
						&& startupApplicationModel.getReceivingsupport() == true) {
					createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "No", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getAbout(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIntellectualprops(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTechnologystack(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketanalysis(), style2,
						spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getBusinessmodel(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenuegenerationmodel(), style2,
						spreadsheet2);
				if (startupApplicationModel.getMarketingstrategy() != null
						&& startupApplicationModel.getMarketingstrategy().length() > 32500) {
					createCell(row22, columnCount2++,
							"" + String.valueOf(startupApplicationModel.getMarketingstrategy()).substring(0, 32500),
							style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketingstrategy(), style2,
							spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getNoofcustomers(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getGrowthrate(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMajorachievements(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTestimonial(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPreviousfundingrounds(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupcategory(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getDpiitregnumber(), style2,
						spreadsheet2);

				// Previous Fundraised History
				List<StartupFundHistoryTanseedModel> startupFundHistoryList = startupFundHistoryTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
					for (StartupFundHistoryTanseedModel startupFundHistoryModel : startupFundHistoryList) {
						Row row33 = spreadsheet3.createRow(rowCount3++);
						int columnCount3 = 0;
						createCell(row33, columnCount3++, "" + userModel.getName(), style2, spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getFundraised(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getOrganisationname(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getInstrumenttype(), style2,
								spreadsheet3);
					}
				}

				// Funding Programs
				List<StartupFundingProgramsTanseedModel> startupFundingProgramsList = startupFundingProgramsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
					for (StartupFundingProgramsTanseedModel startupFundingPrograms : startupFundingProgramsList) {
						Row row44 = spreadsheet4.createRow(rowCount4++);
						int columnCount4 = 0;
						createCell(row44, columnCount4++, "" + userModel.getName(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getType(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getPartner(), style2,
								spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getProgram(), style2,
								spreadsheet4);
					}
				}

				// Founders
				List<StartupFoundersTanseedModel> startupFoundersModelList = startupFounderstanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
					for (StartupFoundersTanseedModel startupFoundersModel : startupFoundersModelList) {
						Row row55 = spreadsheet5.createRow(rowCount5++);
						int columnCount5 = 0;

						createCell(row55, columnCount5++, "" + userModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getLinkedin(), style2,
								spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getBrief(), style2, spreadsheet5);
					}
				}

				// Advisories / Mentors
				List<StartupAdvisoriesTanseedModel> startupAdvisoriesModelList = startupAdvisoriesTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
					for (StartupAdvisoriesTanseedModel startupAdvisoriesModel : startupAdvisoriesModelList) {
						Row row66 = spreadsheet6.createRow(rowCount6++);
						int columnCount6 = 0;

						createCell(row66, columnCount6++, "" + userModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getLinkedin(), style2,
								spreadsheet6);
					}
				}

				// Organizational Support
				List<StartupOrganizationalSupportTanseedModel> startupOrganizationalSupportList = startupOrganizationalSupportTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
					for (StartupOrganizationalSupportTanseedModel startupOrganizationalSupportModel : startupOrganizationalSupportList) {
						Row row77 = spreadsheet7.createRow(rowCount7++);
						int columnCount7 = 0;

						createCell(row77, columnCount7++, "" + userModel.getName(), style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getOrganisationname(),
								style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getNatureofsupport(),
								style2, spreadsheet7);
					}
				}

				// Product Details
				List<StartupProductsTanseedModel> startupProductsModelList = startupProductsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
					for (StartupProductsTanseedModel startupProductsModel : startupProductsModelList) {
						Row row88 = spreadsheet8.createRow(rowCount8++);
						int columnCount8 = 0;

						createCell(row88, columnCount8++, "" + userModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getLink(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getProductroadmap(), style2,
								spreadsheet8);

						if (startupProductsModel.getProductimagename() != null
								&& !startupProductsModel.getProductimagename().isEmpty()) {
							String fileName = startupProductsModel.getProductimagename();
							String productImageName = awsUtil.getpreSignedFile(5, fileName);
							createCell(row88, columnCount8++, "" + productImageName, style2, spreadsheet8);
						} else {
							createCell(row88, columnCount8++, "NA", style2, spreadsheet8);
						}
					}
				}

				// Tractions Details
				List<StartupTractionsTanseedModel> startupTractionsModelList = startupTractionsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupTractionsModelList != null && startupTractionsModelList.size() > 0) {
					for (StartupTractionsTanseedModel startupTractionsModel : startupTractionsModelList) {
						Row row99 = spreadsheet9.createRow(rowCount9++);
						int columnCount9 = 0;

						createCell(row99, columnCount9++, "" + userModel.getName(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getType(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getName(), style2, spreadsheet9);
					}
				}

				// Funding Purpose Details
				List<StartupFundDetailsTanseedModel> startupFundDetailsList = startupFundDetailsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
					for (StartupFundDetailsTanseedModel startupFundDetailsModel : startupFundDetailsList) {
						Row row100 = spreadsheet10.createRow(rowCount10++);
						int columnCount10 = 0;

						createCell(row100, columnCount10++, "" + userModel.getName(), style2, spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getPurpose(), style2,
								spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getAmount(), style2,
								spreadsheet10);
					}
				}

				// Uploaded Documents
				Row row111 = spreadsheet11.createRow(rowCount11++);
				int columnCount11 = 0;
				createCell(row111, columnCount11++, "" + userModel.getName(), style2, spreadsheet11);

				if (startupApplicationModel.getPitchdeckname() != null
						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
					String fileName = startupApplicationModel.getPitchdeckname();
					String pitchdeckName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + pitchdeckName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getFinancialprojectionsname() != null
						&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
					String fileName = startupApplicationModel.getFinancialprojectionsname();
					String financialProjectionsName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + financialProjectionsName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getUserdataname() != null
						&& !startupApplicationModel.getUserdataname().isEmpty()) {
					String fileName = startupApplicationModel.getUserdataname();
					String userDataName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + userDataName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getAnalysisreportname() != null
						&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
					String fileName = startupApplicationModel.getAnalysisreportname();
					String analysisReportName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + analysisReportName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getSupportingdocname() != null
						&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

					String fileName = startupApplicationModel.getSupportingdocname();
					String supportingDocName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + supportingDocName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				createCell(row111, columnCount11++, "" + startupApplicationModel.getElevatorpitch(), style2,
						spreadsheet11);
				createCell(row111, columnCount11++, "" + startupApplicationModel.getVideopitchlink(), style2,
						spreadsheet11);
			}
		}

		// response.setContentType("application/octet-stream");
		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
		String currentDateTime = dateFormatter.format(new Date());
		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = TANFUND_Startups_" + currentDateTime + ".xlsx";
		response.setHeader(headerKey, headerValue);

		ServletOutputStream outputStream = response.getOutputStream();
		workbook.write(outputStream);
		workbook.close();
		outputStream.close();

	}

	public void exportStartups(List<UserModel> userModelList, HttpServletResponse response) throws IOException {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("Basic Details");
		Row row = spreadsheet.createRow(0);
		XSSFSheet spreadsheet2 = workbook.createSheet("Application Form");
		Row row2 = spreadsheet2.createRow(0);
		XSSFSheet spreadsheet3 = workbook.createSheet("Prev Fundraising History");
		Row row3 = spreadsheet3.createRow(0);
		XSSFSheet spreadsheet4 = workbook.createSheet("Funding Programs");
		Row row4 = spreadsheet4.createRow(0);
		XSSFSheet spreadsheet5 = workbook.createSheet("Founders");
		Row row5 = spreadsheet5.createRow(0);
		XSSFSheet spreadsheet6 = workbook.createSheet("Advisories or Mentors");
		Row row6 = spreadsheet6.createRow(0);
		XSSFSheet spreadsheet7 = workbook.createSheet("Organizational Supports");
		Row row7 = spreadsheet7.createRow(0);
		XSSFSheet spreadsheet8 = workbook.createSheet("Product Details");
		Row row8 = spreadsheet8.createRow(0);
		XSSFSheet spreadsheet9 = workbook.createSheet("Tractions Details");
		Row row9 = spreadsheet9.createRow(0);
		XSSFSheet spreadsheet10 = workbook.createSheet("Funding Purpose Details");
		Row row10 = spreadsheet10.createRow(0);
		XSSFSheet spreadsheet11 = workbook.createSheet("Uploaded Documents");
		Row row11 = spreadsheet11.createRow(0);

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

		createCell(row, 0, "Startup Name", style, spreadsheet);
		createCell(row, 1, "Phone", style, spreadsheet);
		createCell(row, 2, "Email", style, spreadsheet);
		createCell(row, 3, "UserName", style, spreadsheet);
		createCell(row, 4, "Partner Names", style, spreadsheet);

		createCell(row2, 0, "Startup Name", style, spreadsheet2);
		createCell(row2, 1, "Company Incorporation Date", style, spreadsheet2);
		createCell(row2, 2, "Legal Entity", style, spreadsheet2);
		createCell(row2, 3, "Current Growth Stage of Startup", style, spreadsheet2);
		createCell(row2, 4, "Sector", style, spreadsheet2);
		createCell(row2, 5, "Startup Description", style, spreadsheet2);
		createCell(row2, 6, "Problem statement Brief", style, spreadsheet2);
		createCell(row2, 7, "Proposed solution Brief", style, spreadsheet2);
		createCell(row2, 8, "Incorporation Certificate Link", style, spreadsheet2);
		createCell(row2, 9, "Website", style, spreadsheet2);
		createCell(row2, 10, "Email", style, spreadsheet2);
		createCell(row2, 11, "Phone Number", style, spreadsheet2);
		createCell(row2, 12, "Linkedin", style, spreadsheet2);
		createCell(row2, 13, "Startup Logo Link", style, spreadsheet2);
		createCell(row2, 14, "City", style, spreadsheet2);
		createCell(row2, 15, "State", style, spreadsheet2);
		createCell(row2, 16, "Country", style, spreadsheet2);

		createCell(row2, 17, "Excepted Valution", style, spreadsheet2);
		createCell(row2, 18, "Preferred Investor Type", style, spreadsheet2);
		createCell(row2, 19, "Desired Funding Amount", style, spreadsheet2);
		createCell(row2, 20, "Preferred Funding Instrument", style, spreadsheet2);
		createCell(row2, 21, "Revenue Stage", style, spreadsheet2);
		createCell(row2, 22, "Annual Revenue", style, spreadsheet2);
		createCell(row2, 23, "Monthly Burn Rate", style, spreadsheet2);
		createCell(row2, 24, "Total Funds Raised till Date", style, spreadsheet2);

		createCell(row2, 25, "Currently Incubated?", style, spreadsheet2);
		createCell(row2, 26, "If Yes Incubation Center Name", style, spreadsheet2);
		createCell(row2, 27, "Receiving support?", style, spreadsheet2);

		createCell(row2, 28, "About the Startup", style, spreadsheet2);
		createCell(row2, 29, "Do you Own Patents", style, spreadsheet2);
		createCell(row2, 30, "Technology Stack", style, spreadsheet2);
		createCell(row2, 31, "Market Analysis", style, spreadsheet2);

		createCell(row2, 32, "Business Model", style, spreadsheet2);
		createCell(row2, 33, "Revenue Generation Model", style, spreadsheet2);
		createCell(row2, 34, "Go To Market Strategy", style, spreadsheet2);

		createCell(row2, 35, "No of Customers", style, spreadsheet2);
		createCell(row2, 36, "Growth Rate", style, spreadsheet2);
		createCell(row2, 37, "Major Achievements", style, spreadsheet2);
		createCell(row2, 38, "Testimonial", style, spreadsheet2);

		createCell(row2, 39, "Previous Funding Rounds", style, spreadsheet2);
		createCell(row2, 40, "Startup Category", style, spreadsheet2);
		createCell(row2, 41, "DPIIT Reg Number", style, spreadsheet2);

		// Previous Fundraised History
		createCell(row3, 0, "Startup Name", style, spreadsheet3);
		createCell(row3, 1, "Fund Raised", style, spreadsheet3);
		createCell(row3, 2, "Organization Name", style, spreadsheet3);
		createCell(row3, 3, "Instrument Type", style, spreadsheet3);

		// Funding Programs
		createCell(row4, 0, "Startup Name", style, spreadsheet4);
		createCell(row4, 1, "Type", style, spreadsheet4);
		createCell(row4, 2, "Partner", style, spreadsheet4);
		createCell(row4, 3, "Program", style, spreadsheet4);

		// Founders
		createCell(row5, 0, "Startup Name", style, spreadsheet5);
		createCell(row5, 1, "Founder Name", style, spreadsheet5);
		createCell(row5, 2, "LinkedIn", style, spreadsheet5);
		createCell(row5, 3, "Brief", style, spreadsheet5);

		// Advisories / Mentors
		createCell(row6, 0, "Startup Name", style, spreadsheet6);
		createCell(row6, 1, "Advisory or Mentors Name", style, spreadsheet6);
		createCell(row6, 2, "Advisory or Mentors LinkedIn", style, spreadsheet6);

		// Organizational Support
		createCell(row7, 0, "Startup Name", style, spreadsheet7);
		createCell(row7, 1, "Organization Name", style, spreadsheet7);
		createCell(row7, 2, "Nature of Support", style, spreadsheet7);

		// Product Details
		createCell(row8, 0, "Startup Name", style, spreadsheet8);
		createCell(row8, 1, "Product Name", style, spreadsheet8);
		createCell(row8, 2, "Product Link", style, spreadsheet8);
		createCell(row8, 3, "Product Road Map", style, spreadsheet8);
		createCell(row8, 4, "Product Image", style, spreadsheet8);

		// Tractions Details
		createCell(row9, 0, "Startup Name", style, spreadsheet9);
		createCell(row9, 1, "Tractions Type", style, spreadsheet9);
		createCell(row9, 2, "Tractions Value", style, spreadsheet9);

		// Funding Purpose Details
		createCell(row10, 0, "Startup Name", style, spreadsheet10);
		createCell(row10, 1, "Funding Purpose", style, spreadsheet10);
		createCell(row10, 2, "Fund Amount", style, spreadsheet10);

		// Uploaded Documents
		createCell(row11, 0, "Startup Name", style, spreadsheet11);
		createCell(row11, 1, "PitchDeck (Startup Presentation)", style, spreadsheet11);
		createCell(row11, 2, "Financial Projections", style, spreadsheet11);
		createCell(row11, 3, "Customer and User Data", style, spreadsheet11);
		createCell(row11, 4, "Market Analysis or Reports", style, spreadsheet11);
		createCell(row11, 5, "Any other Supporting Documentation", style, spreadsheet11);
		createCell(row11, 6, "Elevator Pitch of Startup", style, spreadsheet11);
		createCell(row11, 7, "Video Pitch/Product Demo", style, spreadsheet11);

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
		int rowCount2 = 1;
		int rowCount3 = 1;
		int rowCount4 = 1;
		int rowCount5 = 1;
		int rowCount6 = 1;
		int rowCount7 = 1;
		int rowCount8 = 1;
		int rowCount9 = 1;
		int rowCount10 = 1;
		int rowCount11 = 1;
		for (UserModel userModel : userModelList) {
			Row row1 = spreadsheet.createRow(rowCount++);
			int columnCount1 = 0;
			createCell(row1, columnCount1++, "" + userModel.getName(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getPhone(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getEmail(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getUsername(), style2, spreadsheet);

			List<StartupPartnerModel> partnerList = startupPartnerRepository.findByStartupidAndActive(userModel.getId(),
					true);
			if (partnerList != null && partnerList.size() > 0) {
				List<String> names = new ArrayList<>();
				for (StartupPartnerModel partnerModel : partnerList) {
					UserModel partnerUserModel = userRepository.findByIdAndActive(partnerModel.getPartnerorinvestorid(),
							true);

					if (partnerUserModel != null) {
						names.add(partnerUserModel.getName());
					}
				}
				if (names.size() > 0) {
					String partnersName = String.join(" , ", names);
					createCell(row1, columnCount1++, partnersName, style2, spreadsheet);
				} else {
					createCell(row1, columnCount1++, "NA", style2, spreadsheet);
				}
			} else {
				createCell(row1, columnCount1++, "NA", style2, spreadsheet);
			}

			int columnCount2 = 0;
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationModel != null) {
				Row row22 = spreadsheet2.createRow(rowCount2++);
				createCell(row22, columnCount2++, "" + userModel.getName(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncorporateddate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getEntitytype(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupstage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getSector(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefstartupdescription(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproblemstatement(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproposedsolution(), style2,
						spreadsheet2);

				if (startupApplicationModel.getIncorpcertificatename() != null
						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getIncorpcertificatename();

					String incorpCertificateName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + incorpCertificateName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getWebsite(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getEmail(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getPhone(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getLinkedin(), style2, spreadsheet2);

				if (startupApplicationModel.getStartuplogoname() != null
						&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
					String fileName = startupApplicationModel.getStartuplogoname();
					String startuplogoName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + startuplogoName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + userModel.getCity(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getState(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getCountry(), style2, spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getTentativevaluation(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPrefinvestortype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestticketsize(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestmentinstrumenttype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenustage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getAnnualrevenue(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMonthlyburnrate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTotalfundsraised(), style2,
						spreadsheet2);
				if (startupApplicationModel.getCurrentlyincubated() != null) {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getCurrentlyincubated(), style2,
							spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "No", style2, spreadsheet2);
				}
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncubationcentername(), style2,
						spreadsheet2);
				if (startupApplicationModel.getReceivingsupport() != null
						&& startupApplicationModel.getReceivingsupport() == true) {
					createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "No", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getAbout(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIntellectualprops(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTechnologystack(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketanalysis(), style2,
						spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getBusinessmodel(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenuegenerationmodel(), style2,
						spreadsheet2);
				if (startupApplicationModel.getMarketingstrategy() != null
						&& startupApplicationModel.getMarketingstrategy().length() > 32500) {
					createCell(row22, columnCount2++,
							"" + String.valueOf(startupApplicationModel.getMarketingstrategy()).substring(0, 32500),
							style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketingstrategy(), style2,
							spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getNoofcustomers(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getGrowthrate(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMajorachievements(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTestimonial(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPreviousfundingrounds(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupcategory(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getDpiitregnumber(), style2,
						spreadsheet2);

				// Previous Fundraised History
				List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
					for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {
						Row row33 = spreadsheet3.createRow(rowCount3++);
						int columnCount3 = 0;
						createCell(row33, columnCount3++, "" + userModel.getName(), style2, spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getFundraised(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getOrganisationname(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getInstrumenttype(), style2,
								spreadsheet3);
					}
				}

				// Funding Programs
				List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
					for (StartupFundingProgramsModel startupFundingPrograms : startupFundingProgramsList) {
						Row row44 = spreadsheet4.createRow(rowCount4++);
						int columnCount4 = 0;
						createCell(row44, columnCount4++, "" + userModel.getName(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getType(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getPartner(), style2,
								spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getProgram(), style2,
								spreadsheet4);
					}
				}

				// Founders
				List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
					for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
						Row row55 = spreadsheet5.createRow(rowCount5++);
						int columnCount5 = 0;

						createCell(row55, columnCount5++, "" + userModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getLinkedin(), style2,
								spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getBrief(), style2, spreadsheet5);
					}
				}

				// Advisories / Mentors
				List<StartupAdvisoriesModel> startupAdvisoriesModelList = startupAdvisoriesRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
					for (StartupAdvisoriesModel startupAdvisoriesModel : startupAdvisoriesModelList) {
						Row row66 = spreadsheet6.createRow(rowCount6++);
						int columnCount6 = 0;

						createCell(row66, columnCount6++, "" + userModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getLinkedin(), style2,
								spreadsheet6);
					}
				}

				// Organizational Support
				List<StartupOrganizationalSupportModel> startupOrganizationalSupportList = startupSupportOrganisationRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
					for (StartupOrganizationalSupportModel startupOrganizationalSupportModel : startupOrganizationalSupportList) {
						Row row77 = spreadsheet7.createRow(rowCount7++);
						int columnCount7 = 0;

						createCell(row77, columnCount7++, "" + userModel.getName(), style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getOrganisationname(),
								style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getNatureofsupport(),
								style2, spreadsheet7);
					}
				}

				// Product Details
				List<StartupProductsModel> startupProductsModelList = startupProductsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
					for (StartupProductsModel startupProductsModel : startupProductsModelList) {
						Row row88 = spreadsheet8.createRow(rowCount8++);
						int columnCount8 = 0;

						createCell(row88, columnCount8++, "" + userModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getLink(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getProductroadmap(), style2,
								spreadsheet8);

						if (startupProductsModel.getProductimagename() != null
								&& !startupProductsModel.getProductimagename().isEmpty()) {
							String fileName = startupProductsModel.getProductimagename();
							String productImageName = awsUtil.getpreSignedFile(5, fileName);
							createCell(row88, columnCount8++, "" + productImageName, style2, spreadsheet8);
						} else {
							createCell(row88, columnCount8++, "NA", style2, spreadsheet8);
						}
					}
				}

				// Tractions Details
				List<StartupTractionsModel> startupTractionsModelList = startupTractionsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupTractionsModelList != null && startupTractionsModelList.size() > 0) {
					for (StartupTractionsModel startupTractionsModel : startupTractionsModelList) {
						Row row99 = spreadsheet9.createRow(rowCount9++);
						int columnCount9 = 0;

						createCell(row99, columnCount9++, "" + userModel.getName(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getType(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getName(), style2, spreadsheet9);
					}
				}

				// Funding Purpose Details
				List<StartupFundDetailsModel> startupFundDetailsList = startupFundDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
					for (StartupFundDetailsModel startupFundDetailsModel : startupFundDetailsList) {
						Row row100 = spreadsheet10.createRow(rowCount10++);
						int columnCount10 = 0;

						createCell(row100, columnCount10++, "" + userModel.getName(), style2, spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getPurpose(), style2,
								spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getAmount(), style2,
								spreadsheet10);
					}
				}

				// Uploaded Documents
				Row row111 = spreadsheet11.createRow(rowCount11++);
				int columnCount11 = 0;
				createCell(row111, columnCount11++, "" + userModel.getName(), style2, spreadsheet11);

				if (startupApplicationModel.getPitchdeckname() != null
						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
					String fileName = startupApplicationModel.getPitchdeckname();
					String pitchdeckName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + pitchdeckName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getFinancialprojectionsname() != null
						&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
					String fileName = startupApplicationModel.getFinancialprojectionsname();
					String financialProjectionsName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + financialProjectionsName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getUserdataname() != null
						&& !startupApplicationModel.getUserdataname().isEmpty()) {
					String fileName = startupApplicationModel.getUserdataname();
					String userDataName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + userDataName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getAnalysisreportname() != null
						&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
					String fileName = startupApplicationModel.getAnalysisreportname();
					String analysisReportName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + analysisReportName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getSupportingdocname() != null
						&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

					String fileName = startupApplicationModel.getSupportingdocname();
					String supportingDocName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + supportingDocName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				createCell(row111, columnCount11++, "" + startupApplicationModel.getElevatorpitch(), style2,
						spreadsheet11);
				createCell(row111, columnCount11++, "" + startupApplicationModel.getVideopitchlink(), style2,
						spreadsheet11);
			}
		}

		// response.setContentType("application/octet-stream");
		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
		String currentDateTime = dateFormatter.format(new Date());
		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = TANFUND_Startups_" + currentDateTime + ".xlsx";
		response.setHeader(headerKey, headerValue);

		ServletOutputStream outputStream = response.getOutputStream();
		workbook.write(outputStream);
		workbook.close();
		outputStream.close();
	}

	@Async
	public void exportTanseedStartups(List<UserModel> userModelList, List<String> email) throws IOException {

		logger.info("exportStartupsEmail :: Size - " + userModelList.size());
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("Basic Details");
		Row row = spreadsheet.createRow(0);
		XSSFSheet spreadsheet2 = workbook.createSheet("Application Form");
		Row row2 = spreadsheet2.createRow(0);
		XSSFSheet spreadsheet3 = workbook.createSheet("Prev Fundraising History");
		Row row3 = spreadsheet3.createRow(0);
		XSSFSheet spreadsheet4 = workbook.createSheet("Funding Programs");
		Row row4 = spreadsheet4.createRow(0);
		XSSFSheet spreadsheet5 = workbook.createSheet("Founders");
		Row row5 = spreadsheet5.createRow(0);
		XSSFSheet spreadsheet6 = workbook.createSheet("Advisories or Mentors");
		Row row6 = spreadsheet6.createRow(0);
		XSSFSheet spreadsheet7 = workbook.createSheet("Organizational Supports");
		Row row7 = spreadsheet7.createRow(0);
		XSSFSheet spreadsheet8 = workbook.createSheet("Product Details");
		Row row8 = spreadsheet8.createRow(0);
		XSSFSheet spreadsheet9 = workbook.createSheet("Tractions Details");
		Row row9 = spreadsheet9.createRow(0);
		XSSFSheet spreadsheet10 = workbook.createSheet("Funding Purpose Details");
		Row row10 = spreadsheet10.createRow(0);
		XSSFSheet spreadsheet11 = workbook.createSheet("Uploaded Documents");
		Row row11 = spreadsheet11.createRow(0);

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

		createCell(row, 0, "Startup Name", style, spreadsheet);
		createCell(row, 1, "Phone", style, spreadsheet);
		createCell(row, 2, "Email", style, spreadsheet);
		createCell(row, 3, "UserName", style, spreadsheet);
		createCell(row, 4, "Partner Names", style, spreadsheet);

		createCell(row2, 0, "Startup Name", style, spreadsheet2);
		createCell(row2, 1, "Company Incorporation Date", style, spreadsheet2);
		createCell(row2, 2, "Legal Entity", style, spreadsheet2);
		createCell(row2, 3, "Current Growth Stage of Startup", style, spreadsheet2);
		createCell(row2, 4, "Sector", style, spreadsheet2);
		createCell(row2, 5, "Startup Description", style, spreadsheet2);
		createCell(row2, 6, "Problem statement Brief", style, spreadsheet2);
		createCell(row2, 7, "Proposed solution Brief", style, spreadsheet2);
		createCell(row2, 8, "Incorporation Certificate Link", style, spreadsheet2);
		createCell(row2, 9, "Website", style, spreadsheet2);
		createCell(row2, 10, "Email", style, spreadsheet2);
		createCell(row2, 11, "Phone Number", style, spreadsheet2);
		createCell(row2, 12, "Linkedin", style, spreadsheet2);
		createCell(row2, 13, "Startup Logo Link", style, spreadsheet2);
		createCell(row2, 14, "City", style, spreadsheet2);
		createCell(row2, 15, "State", style, spreadsheet2);
		createCell(row2, 16, "Country", style, spreadsheet2);

		createCell(row2, 17, "Excepted Valution", style, spreadsheet2);
		createCell(row2, 18, "Preferred Investor Type", style, spreadsheet2);
		createCell(row2, 19, "Desired Funding Amount", style, spreadsheet2);
		createCell(row2, 20, "Preferred Funding Instrument", style, spreadsheet2);
		createCell(row2, 21, "Revenue Stage", style, spreadsheet2);
		createCell(row2, 22, "Annual Revenue", style, spreadsheet2);
		createCell(row2, 23, "Monthly Burn Rate", style, spreadsheet2);
		createCell(row2, 24, "Total Funds Raised till Date", style, spreadsheet2);

		createCell(row2, 25, "Currently Incubated?", style, spreadsheet2);
		createCell(row2, 26, "If Yes Incubation Center Name", style, spreadsheet2);
		createCell(row2, 27, "Receiving support?", style, spreadsheet2);

		createCell(row2, 28, "About the Startup", style, spreadsheet2);
		createCell(row2, 29, "Do you Own Patents", style, spreadsheet2);
		createCell(row2, 30, "Technology Stack", style, spreadsheet2);
		createCell(row2, 31, "Market Analysis", style, spreadsheet2);

		createCell(row2, 32, "Business Model", style, spreadsheet2);
		createCell(row2, 33, "Revenue Generation Model", style, spreadsheet2);
		createCell(row2, 34, "Go To Market Strategy", style, spreadsheet2);

		createCell(row2, 35, "No of Customers", style, spreadsheet2);
		createCell(row2, 36, "Growth Rate", style, spreadsheet2);
		createCell(row2, 37, "Major Achievements", style, spreadsheet2);
		createCell(row2, 38, "Testimonial", style, spreadsheet2);

		createCell(row2, 39, "Previous Funding Rounds", style, spreadsheet2);
		createCell(row2, 40, "Startup Category", style, spreadsheet2);
		createCell(row2, 41, "DPIIT Reg Number", style, spreadsheet2);

		// Previous Fundraised History
		createCell(row3, 0, "Startup Name", style, spreadsheet3);
		createCell(row3, 1, "Fund Raised", style, spreadsheet3);
		createCell(row3, 2, "Organization Name", style, spreadsheet3);
		createCell(row3, 3, "Instrument Type", style, spreadsheet3);

		// Funding Programs
		createCell(row4, 0, "Startup Name", style, spreadsheet4);
		createCell(row4, 1, "Type", style, spreadsheet4);
		createCell(row4, 2, "Partner", style, spreadsheet4);
		createCell(row4, 3, "Program", style, spreadsheet4);

		// Founders
		createCell(row5, 0, "Startup Name", style, spreadsheet5);
		createCell(row5, 1, "Founder Name", style, spreadsheet5);
		createCell(row5, 2, "LinkedIn", style, spreadsheet5);
		createCell(row5, 3, "Brief", style, spreadsheet5);

		// Advisories / Mentors
		createCell(row6, 0, "Startup Name", style, spreadsheet6);
		createCell(row6, 1, "Advisory or Mentors Name", style, spreadsheet6);
		createCell(row6, 2, "Advisory or Mentors LinkedIn", style, spreadsheet6);

		// Organizational Support
		createCell(row7, 0, "Startup Name", style, spreadsheet7);
		createCell(row7, 1, "Organization Name", style, spreadsheet7);
		createCell(row7, 2, "Nature of Support", style, spreadsheet7);

		// Product Details
		createCell(row8, 0, "Startup Name", style, spreadsheet8);
		createCell(row8, 1, "Product Name", style, spreadsheet8);
		createCell(row8, 2, "Product Link", style, spreadsheet8);
		createCell(row8, 3, "Product Road Map", style, spreadsheet8);
		createCell(row8, 4, "Product Image", style, spreadsheet8);

		// Tractions Details
		createCell(row9, 0, "Startup Name", style, spreadsheet9);
		createCell(row9, 1, "Tractions Type", style, spreadsheet9);
		createCell(row9, 2, "Tractions Value", style, spreadsheet9);

		// Funding Purpose Details
		createCell(row10, 0, "Startup Name", style, spreadsheet10);
		createCell(row10, 1, "Funding Purpose", style, spreadsheet10);
		createCell(row10, 2, "Fund Amount", style, spreadsheet10);

		// Uploaded Documents
		createCell(row11, 0, "Startup Name", style, spreadsheet11);
		createCell(row11, 1, "PitchDeck (Startup Presentation)", style, spreadsheet11);
		createCell(row11, 2, "Financial Projections", style, spreadsheet11);
		createCell(row11, 3, "Customer and User Data", style, spreadsheet11);
		createCell(row11, 4, "Market Analysis or Reports", style, spreadsheet11);
		createCell(row11, 5, "Any other Supporting Documentation", style, spreadsheet11);
		createCell(row11, 6, "Elevator Pitch of Startup", style, spreadsheet11);
		createCell(row11, 7, "Video Pitch/Product Demo", style, spreadsheet11);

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
		int rowCount2 = 1;
		int rowCount3 = 1;
		int rowCount4 = 1;
		int rowCount5 = 1;
		int rowCount6 = 1;
		int rowCount7 = 1;
		int rowCount8 = 1;
		int rowCount9 = 1;
		int rowCount10 = 1;
		int rowCount11 = 1;
		for (UserModel userModel : userModelList) {
			Row row1 = spreadsheet.createRow(rowCount++);
			int columnCount1 = 0;
			createCell(row1, columnCount1++, "" + userModel.getName(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getPhone(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getEmail(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getUsername(), style2, spreadsheet);

			List<StartupPartnerModel> partnerList = startupPartnerRepository.findByStartupidAndActive(userModel.getId(),
					true);
			if (partnerList != null && partnerList.size() > 0) {
				List<String> names = new ArrayList<>();
				for (StartupPartnerModel partnerModel : partnerList) {
					UserModel partnerUserModel = userRepository.findByIdAndActive(partnerModel.getPartnerorinvestorid(),
							true);

					if (partnerUserModel != null) {
						names.add(partnerUserModel.getName());
					}
				}
				if (names.size() > 0) {
					String partnersName = String.join(" , ", names);
					createCell(row1, columnCount1++, partnersName, style2, spreadsheet);
				} else {
					createCell(row1, columnCount1++, "NA", style2, spreadsheet);
				}
			} else {
				createCell(row1, columnCount1++, "NA", style2, spreadsheet);
			}

			int columnCount2 = 0;
			StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationModel != null) {
				Row row22 = spreadsheet2.createRow(rowCount2++);
				createCell(row22, columnCount2++, "" + userModel.getName(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncorporateddate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getEntitytype(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupstage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getSector(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefstartupdescription(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproblemstatement(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproposedsolution(), style2,
						spreadsheet2);

				if (startupApplicationModel.getIncorpcertificatename() != null
						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getIncorpcertificatename();

					String incorpCertificateName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + incorpCertificateName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getWebsite(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getEmail(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getPhone(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getLinkedin(), style2, spreadsheet2);

				if (startupApplicationModel.getStartuplogoname() != null
						&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
					String fileName = startupApplicationModel.getStartuplogoname();
					String startuplogoName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + startuplogoName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + userModel.getCity(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getState(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getCountry(), style2, spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getTentativevaluation(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPrefinvestortype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestticketsize(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestmentinstrumenttype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenustage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getAnnualrevenue(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMonthlyburnrate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTotalfundsraised(), style2,
						spreadsheet2);
				if (startupApplicationModel.getCurrentlyincubated() != null) {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getCurrentlyincubated(), style2,
							spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncubationcentername(), style2,
						spreadsheet2);
				if (startupApplicationModel.getReceivingsupport() != null
						&& startupApplicationModel.getReceivingsupport() == true) {
					createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "No", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getAbout(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIntellectualprops(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTechnologystack(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketanalysis(), style2,
						spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getBusinessmodel(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenuegenerationmodel(), style2,
						spreadsheet2);
				if (startupApplicationModel.getMarketingstrategy() != null
						&& startupApplicationModel.getMarketingstrategy().length() > 32500) {
					createCell(row22, columnCount2++,
							"" + String.valueOf(startupApplicationModel.getMarketingstrategy()).substring(0, 32500),
							style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketingstrategy(), style2,
							spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getNoofcustomers(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getGrowthrate(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMajorachievements(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTestimonial(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPreviousfundingrounds(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupcategory(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getDpiitregnumber(), style2,
						spreadsheet2);

				// Previous Fundraised History
				List<StartupFundHistoryTanseedModel> startupFundHistoryList = startupFundHistoryTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
					for (StartupFundHistoryTanseedModel startupFundHistoryModel : startupFundHistoryList) {
						Row row33 = spreadsheet3.createRow(rowCount3++);
						int columnCount3 = 0;
						createCell(row33, columnCount3++, "" + userModel.getName(), style2, spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getFundraised(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getOrganisationname(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getInstrumenttype(), style2,
								spreadsheet3);
					}
				}

				// Funding Programs
				List<StartupFundingProgramsTanseedModel> startupFundingProgramsList = startupFundingProgramsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
					for (StartupFundingProgramsTanseedModel startupFundingPrograms : startupFundingProgramsList) {
						Row row44 = spreadsheet4.createRow(rowCount4++);
						int columnCount4 = 0;
						createCell(row44, columnCount4++, "" + userModel.getName(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getType(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getPartner(), style2,
								spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getProgram(), style2,
								spreadsheet4);
					}
				}

				// Founders
				List<StartupFoundersTanseedModel> startupFoundersModelList = startupFounderstanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
					for (StartupFoundersTanseedModel startupFoundersModel : startupFoundersModelList) {
						Row row55 = spreadsheet5.createRow(rowCount5++);
						int columnCount5 = 0;

						createCell(row55, columnCount5++, "" + userModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getLinkedin(), style2,
								spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getBrief(), style2, spreadsheet5);
					}
				}

				// Advisories / Mentors
				List<StartupAdvisoriesTanseedModel> startupAdvisoriesModelList = startupAdvisoriesTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
					for (StartupAdvisoriesTanseedModel startupAdvisoriesModel : startupAdvisoriesModelList) {
						Row row66 = spreadsheet6.createRow(rowCount6++);
						int columnCount6 = 0;

						createCell(row66, columnCount6++, "" + userModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getLinkedin(), style2,
								spreadsheet6);
					}
				}

				// Organizational Support
				List<StartupOrganizationalSupportTanseedModel> startupOrganizationalSupportList = startupOrganizationalSupportTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
					for (StartupOrganizationalSupportTanseedModel startupOrganizationalSupportModel : startupOrganizationalSupportList) {
						Row row77 = spreadsheet7.createRow(rowCount7++);
						int columnCount7 = 0;

						createCell(row77, columnCount7++, "" + userModel.getName(), style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getOrganisationname(),
								style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getNatureofsupport(),
								style2, spreadsheet7);
					}
				}

				// Product Details
				List<StartupProductsTanseedModel> startupProductsModelList = startupProductsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
					for (StartupProductsTanseedModel startupProductsModel : startupProductsModelList) {
						Row row88 = spreadsheet8.createRow(rowCount8++);
						int columnCount8 = 0;

						createCell(row88, columnCount8++, "" + userModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getLink(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getProductroadmap(), style2,
								spreadsheet8);

						if (startupProductsModel.getProductimagename() != null
								&& !startupProductsModel.getProductimagename().isEmpty()) {
							String fileName = startupProductsModel.getProductimagename();
							String productImageName = awsUtil.getpreSignedFile(5, fileName);
							createCell(row88, columnCount8++, "" + productImageName, style2, spreadsheet8);
						} else {
							createCell(row88, columnCount8++, "NA", style2, spreadsheet8);
						}
					}
				}

				// Tractions Details
				List<StartupTractionsTanseedModel> startupTractionsModelList = startupTractionsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupTractionsModelList != null && startupTractionsModelList.size() > 0) {
					for (StartupTractionsTanseedModel startupTractionsModel : startupTractionsModelList) {
						Row row99 = spreadsheet9.createRow(rowCount9++);
						int columnCount9 = 0;

						createCell(row99, columnCount9++, "" + userModel.getName(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getType(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getName(), style2, spreadsheet9);
					}
				}

				// Funding Purpose Details
				List<StartupFundDetailsTanseedModel> startupFundDetailsList = startupFundDetailsTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
					for (StartupFundDetailsTanseedModel startupFundDetailsModel : startupFundDetailsList) {
						Row row100 = spreadsheet10.createRow(rowCount10++);
						int columnCount10 = 0;

						createCell(row100, columnCount10++, "" + userModel.getName(), style2, spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getPurpose(), style2,
								spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getAmount(), style2,
								spreadsheet10);
					}
				}

				// Uploaded Documents
				Row row111 = spreadsheet11.createRow(rowCount11++);
				int columnCount11 = 0;
				createCell(row111, columnCount11++, "" + userModel.getName(), style2, spreadsheet11);

				if (startupApplicationModel.getPitchdeckname() != null
						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
					String fileName = startupApplicationModel.getPitchdeckname();
					String pitchdeckName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + pitchdeckName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getFinancialprojectionsname() != null
						&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
					String fileName = startupApplicationModel.getFinancialprojectionsname();
					String financialProjectionsName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + financialProjectionsName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getUserdataname() != null
						&& !startupApplicationModel.getUserdataname().isEmpty()) {
					String fileName = startupApplicationModel.getUserdataname();
					String userDataName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + userDataName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getAnalysisreportname() != null
						&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
					String fileName = startupApplicationModel.getAnalysisreportname();
					String analysisReportName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + analysisReportName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getSupportingdocname() != null
						&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

					String fileName = startupApplicationModel.getSupportingdocname();
					String supportingDocName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + supportingDocName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				createCell(row111, columnCount11++, "" + startupApplicationModel.getElevatorpitch(), style2,
						spreadsheet11);
				createCell(row111, columnCount11++, "" + startupApplicationModel.getVideopitchlink(), style2,
						spreadsheet11);
			}
		}
		logger.info("exportStartupsEmail :: Model Complete");
		emailUtil.sendExcelExportEmail("", "Startups", workbook, email);

	}

	@Async
	public void exportStartupsEmail(List<UserModel> userModelList, List<String> email) throws IOException {
		logger.info("exportStartupsEmail :: Size - " + userModelList.size());
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("Basic Details");
		Row row = spreadsheet.createRow(0);
		XSSFSheet spreadsheet2 = workbook.createSheet("Application Form");
		Row row2 = spreadsheet2.createRow(0);
		XSSFSheet spreadsheet3 = workbook.createSheet("Prev Fundraising History");
		Row row3 = spreadsheet3.createRow(0);
		XSSFSheet spreadsheet4 = workbook.createSheet("Funding Programs");
		Row row4 = spreadsheet4.createRow(0);
		XSSFSheet spreadsheet5 = workbook.createSheet("Founders");
		Row row5 = spreadsheet5.createRow(0);
		XSSFSheet spreadsheet6 = workbook.createSheet("Advisories or Mentors");
		Row row6 = spreadsheet6.createRow(0);
		XSSFSheet spreadsheet7 = workbook.createSheet("Organizational Supports");
		Row row7 = spreadsheet7.createRow(0);
		XSSFSheet spreadsheet8 = workbook.createSheet("Product Details");
		Row row8 = spreadsheet8.createRow(0);
		XSSFSheet spreadsheet9 = workbook.createSheet("Tractions Details");
		Row row9 = spreadsheet9.createRow(0);
		XSSFSheet spreadsheet10 = workbook.createSheet("Funding Purpose Details");
		Row row10 = spreadsheet10.createRow(0);
		XSSFSheet spreadsheet11 = workbook.createSheet("Uploaded Documents");
		Row row11 = spreadsheet11.createRow(0);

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

		createCell(row, 0, "Startup Name", style, spreadsheet);
		createCell(row, 1, "Phone", style, spreadsheet);
		createCell(row, 2, "Email", style, spreadsheet);
		createCell(row, 3, "UserName", style, spreadsheet);
		createCell(row, 4, "Partner Names", style, spreadsheet);

		createCell(row2, 0, "Startup Name", style, spreadsheet2);
		createCell(row2, 1, "Company Incorporation Date", style, spreadsheet2);
		createCell(row2, 2, "Legal Entity", style, spreadsheet2);
		createCell(row2, 3, "Current Growth Stage of Startup", style, spreadsheet2);
		createCell(row2, 4, "Sector", style, spreadsheet2);
		createCell(row2, 5, "Startup Description", style, spreadsheet2);
		createCell(row2, 6, "Problem statement Brief", style, spreadsheet2);
		createCell(row2, 7, "Proposed solution Brief", style, spreadsheet2);
		createCell(row2, 8, "Incorporation Certificate Link", style, spreadsheet2);
		createCell(row2, 9, "Website", style, spreadsheet2);
		createCell(row2, 10, "Email", style, spreadsheet2);
		createCell(row2, 11, "Phone Number", style, spreadsheet2);
		createCell(row2, 12, "Linkedin", style, spreadsheet2);
		createCell(row2, 13, "Startup Logo Link", style, spreadsheet2);
		createCell(row2, 14, "City", style, spreadsheet2);
		createCell(row2, 15, "State", style, spreadsheet2);
		createCell(row2, 16, "Country", style, spreadsheet2);

		createCell(row2, 17, "Excepted Valution", style, spreadsheet2);
		createCell(row2, 18, "Preferred Investor Type", style, spreadsheet2);
		createCell(row2, 19, "Desired Funding Amount", style, spreadsheet2);
		createCell(row2, 20, "Preferred Funding Instrument", style, spreadsheet2);
		createCell(row2, 21, "Revenue Stage", style, spreadsheet2);
		createCell(row2, 22, "Annual Revenue", style, spreadsheet2);
		createCell(row2, 23, "Monthly Burn Rate", style, spreadsheet2);
		createCell(row2, 24, "Total Funds Raised till Date", style, spreadsheet2);

		createCell(row2, 25, "Currently Incubated?", style, spreadsheet2);
		createCell(row2, 26, "If Yes Incubation Center Name", style, spreadsheet2);
		createCell(row2, 27, "Receiving support?", style, spreadsheet2);

		createCell(row2, 28, "About the Startup", style, spreadsheet2);
		createCell(row2, 29, "Do you Own Patents", style, spreadsheet2);
		createCell(row2, 30, "Technology Stack", style, spreadsheet2);
		createCell(row2, 31, "Market Analysis", style, spreadsheet2);

		createCell(row2, 32, "Business Model", style, spreadsheet2);
		createCell(row2, 33, "Revenue Generation Model", style, spreadsheet2);
		createCell(row2, 34, "Go To Market Strategy", style, spreadsheet2);

		createCell(row2, 35, "No of Customers", style, spreadsheet2);
		createCell(row2, 36, "Growth Rate", style, spreadsheet2);
		createCell(row2, 37, "Major Achievements", style, spreadsheet2);
		createCell(row2, 38, "Testimonial", style, spreadsheet2);

		createCell(row2, 39, "Previous Funding Rounds", style, spreadsheet2);
		createCell(row2, 40, "Startup Category", style, spreadsheet2);
		createCell(row2, 41, "DPIIT Reg Number", style, spreadsheet2);

		// Previous Fundraised History
		createCell(row3, 0, "Startup Name", style, spreadsheet3);
		createCell(row3, 1, "Fund Raised", style, spreadsheet3);
		createCell(row3, 2, "Organization Name", style, spreadsheet3);
		createCell(row3, 3, "Instrument Type", style, spreadsheet3);

		// Funding Programs
		createCell(row4, 0, "Startup Name", style, spreadsheet4);
		createCell(row4, 1, "Type", style, spreadsheet4);
		createCell(row4, 2, "Partner", style, spreadsheet4);
		createCell(row4, 3, "Program", style, spreadsheet4);

		// Founders
		createCell(row5, 0, "Startup Name", style, spreadsheet5);
		createCell(row5, 1, "Founder Name", style, spreadsheet5);
		createCell(row5, 2, "LinkedIn", style, spreadsheet5);
		createCell(row5, 3, "Brief", style, spreadsheet5);

		// Advisories / Mentors
		createCell(row6, 0, "Startup Name", style, spreadsheet6);
		createCell(row6, 1, "Advisory or Mentors Name", style, spreadsheet6);
		createCell(row6, 2, "Advisory or Mentors LinkedIn", style, spreadsheet6);

		// Organizational Support
		createCell(row7, 0, "Startup Name", style, spreadsheet7);
		createCell(row7, 1, "Organization Name", style, spreadsheet7);
		createCell(row7, 2, "Nature of Support", style, spreadsheet7);

		// Product Details
		createCell(row8, 0, "Startup Name", style, spreadsheet8);
		createCell(row8, 1, "Product Name", style, spreadsheet8);
		createCell(row8, 2, "Product Link", style, spreadsheet8);
		createCell(row8, 3, "Product Road Map", style, spreadsheet8);
		createCell(row8, 4, "Product Image", style, spreadsheet8);

		// Tractions Details
		createCell(row9, 0, "Startup Name", style, spreadsheet9);
		createCell(row9, 1, "Tractions Type", style, spreadsheet9);
		createCell(row9, 2, "Tractions Value", style, spreadsheet9);

		// Funding Purpose Details
		createCell(row10, 0, "Startup Name", style, spreadsheet10);
		createCell(row10, 1, "Funding Purpose", style, spreadsheet10);
		createCell(row10, 2, "Fund Amount", style, spreadsheet10);

		// Uploaded Documents
		createCell(row11, 0, "Startup Name", style, spreadsheet11);
		createCell(row11, 1, "PitchDeck (Startup Presentation)", style, spreadsheet11);
		createCell(row11, 2, "Financial Projections", style, spreadsheet11);
		createCell(row11, 3, "Customer and User Data", style, spreadsheet11);
		createCell(row11, 4, "Market Analysis or Reports", style, spreadsheet11);
		createCell(row11, 5, "Any other Supporting Documentation", style, spreadsheet11);
		createCell(row11, 6, "Elevator Pitch of Startup", style, spreadsheet11);
		createCell(row11, 7, "Video Pitch/Product Demo", style, spreadsheet11);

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
		int rowCount2 = 1;
		int rowCount3 = 1;
		int rowCount4 = 1;
		int rowCount5 = 1;
		int rowCount6 = 1;
		int rowCount7 = 1;
		int rowCount8 = 1;
		int rowCount9 = 1;
		int rowCount10 = 1;
		int rowCount11 = 1;
		for (UserModel userModel : userModelList) {
			Row row1 = spreadsheet.createRow(rowCount++);
			int columnCount1 = 0;
			createCell(row1, columnCount1++, "" + userModel.getName(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getPhone(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getEmail(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userModel.getUsername(), style2, spreadsheet);

			List<StartupPartnerModel> partnerList = startupPartnerRepository.findByStartupidAndActive(userModel.getId(),
					true);
			if (partnerList != null && partnerList.size() > 0) {
				List<String> names = new ArrayList<>();
				for (StartupPartnerModel partnerModel : partnerList) {
					UserModel partnerUserModel = userRepository.findByIdAndActive(partnerModel.getPartnerorinvestorid(),
							true);

					if (partnerUserModel != null) {
						names.add(partnerUserModel.getName());
					}
				}
				if (names.size() > 0) {
					String partnersName = String.join(" , ", names);
					createCell(row1, columnCount1++, partnersName, style2, spreadsheet);
				} else {
					createCell(row1, columnCount1++, "NA", style2, spreadsheet);
				}
			} else {
				createCell(row1, columnCount1++, "NA", style2, spreadsheet);
			}

			int columnCount2 = 0;
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationModel != null) {
				Row row22 = spreadsheet2.createRow(rowCount2++);
				createCell(row22, columnCount2++, "" + userModel.getName(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncorporateddate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getEntitytype(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupstage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getSector(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefstartupdescription(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproblemstatement(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproposedsolution(), style2,
						spreadsheet2);

				if (startupApplicationModel.getIncorpcertificatename() != null
						&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

					String fileName = startupApplicationModel.getIncorpcertificatename();

					String incorpCertificateName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + incorpCertificateName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getWebsite(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getEmail(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getPhone(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getLinkedin(), style2, spreadsheet2);

				if (startupApplicationModel.getStartuplogoname() != null
						&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
					String fileName = startupApplicationModel.getStartuplogoname();
					String startuplogoName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row22, columnCount2++, "" + startuplogoName, style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + userModel.getCity(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getState(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getCountry(), style2, spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getTentativevaluation(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPrefinvestortype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestticketsize(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestmentinstrumenttype(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenustage(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getAnnualrevenue(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMonthlyburnrate(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTotalfundsraised(), style2,
						spreadsheet2);
				if (startupApplicationModel.getCurrentlyincubated() != null) {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getCurrentlyincubated(), style2,
							spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
				}
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIncubationcentername(), style2,
						spreadsheet2);
				if (startupApplicationModel.getReceivingsupport() != null
						&& startupApplicationModel.getReceivingsupport() == true) {
					createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "No", style2, spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getAbout(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getIntellectualprops(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTechnologystack(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketanalysis(), style2,
						spreadsheet2);

				createCell(row22, columnCount2++, "" + startupApplicationModel.getBusinessmodel(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenuegenerationmodel(), style2,
						spreadsheet2);
				if (startupApplicationModel.getMarketingstrategy() != null
						&& startupApplicationModel.getMarketingstrategy().length() > 32500) {
					createCell(row22, columnCount2++,
							"" + String.valueOf(startupApplicationModel.getMarketingstrategy()).substring(0, 32500),
							style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketingstrategy(), style2,
							spreadsheet2);
				}

				createCell(row22, columnCount2++, "" + startupApplicationModel.getNoofcustomers(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getGrowthrate(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getMajorachievements(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getTestimonial(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getPreviousfundingrounds(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupcategory(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + startupApplicationModel.getDpiitregnumber(), style2,
						spreadsheet2);

				// Previous Fundraised History
				List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
					for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {
						Row row33 = spreadsheet3.createRow(rowCount3++);
						int columnCount3 = 0;
						createCell(row33, columnCount3++, "" + userModel.getName(), style2, spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getFundraised(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getOrganisationname(), style2,
								spreadsheet3);
						createCell(row33, columnCount3++, "" + startupFundHistoryModel.getInstrumenttype(), style2,
								spreadsheet3);
					}
				}

				// Funding Programs
				List<StartupFundingProgramsModel> startupFundingProgramsList = startupFundingProgramsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
					for (StartupFundingProgramsModel startupFundingPrograms : startupFundingProgramsList) {
						Row row44 = spreadsheet4.createRow(rowCount4++);
						int columnCount4 = 0;
						createCell(row44, columnCount4++, "" + userModel.getName(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getType(), style2, spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getPartner(), style2,
								spreadsheet4);
						createCell(row44, columnCount4++, "" + startupFundingPrograms.getProgram(), style2,
								spreadsheet4);
					}
				}

				// Founders
				List<StartupFoundersModel> startupFoundersModelList = startupFoundersRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFoundersModelList != null && startupFoundersModelList.size() > 0) {
					for (StartupFoundersModel startupFoundersModel : startupFoundersModelList) {
						Row row55 = spreadsheet5.createRow(rowCount5++);
						int columnCount5 = 0;

						createCell(row55, columnCount5++, "" + userModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getName(), style2, spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getLinkedin(), style2,
								spreadsheet5);
						createCell(row55, columnCount5++, "" + startupFoundersModel.getBrief(), style2, spreadsheet5);
					}
				}

				// Advisories / Mentors
				List<StartupAdvisoriesModel> startupAdvisoriesModelList = startupAdvisoriesRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
					for (StartupAdvisoriesModel startupAdvisoriesModel : startupAdvisoriesModelList) {
						Row row66 = spreadsheet6.createRow(rowCount6++);
						int columnCount6 = 0;

						createCell(row66, columnCount6++, "" + userModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getName(), style2, spreadsheet6);
						createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getLinkedin(), style2,
								spreadsheet6);
					}
				}

				// Organizational Support
				List<StartupOrganizationalSupportModel> startupOrganizationalSupportList = startupSupportOrganisationRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupOrganizationalSupportList != null && startupOrganizationalSupportList.size() > 0) {
					for (StartupOrganizationalSupportModel startupOrganizationalSupportModel : startupOrganizationalSupportList) {
						Row row77 = spreadsheet7.createRow(rowCount7++);
						int columnCount7 = 0;

						createCell(row77, columnCount7++, "" + userModel.getName(), style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getOrganisationname(),
								style2, spreadsheet7);
						createCell(row77, columnCount7++, "" + startupOrganizationalSupportModel.getNatureofsupport(),
								style2, spreadsheet7);
					}
				}

				// Product Details
				List<StartupProductsModel> startupProductsModelList = startupProductsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
					for (StartupProductsModel startupProductsModel : startupProductsModelList) {
						Row row88 = spreadsheet8.createRow(rowCount8++);
						int columnCount8 = 0;

						createCell(row88, columnCount8++, "" + userModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getName(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getLink(), style2, spreadsheet8);
						createCell(row88, columnCount8++, "" + startupProductsModel.getProductroadmap(), style2,
								spreadsheet8);

						if (startupProductsModel.getProductimagename() != null
								&& !startupProductsModel.getProductimagename().isEmpty()) {
							String fileName = startupProductsModel.getProductimagename();
							String productImageName = awsUtil.getpreSignedFile(5, fileName);
							createCell(row88, columnCount8++, "" + productImageName, style2, spreadsheet8);
						} else {
							createCell(row88, columnCount8++, "NA", style2, spreadsheet8);
						}
					}
				}

				// Tractions Details
				List<StartupTractionsModel> startupTractionsModelList = startupTractionsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupTractionsModelList != null && startupTractionsModelList.size() > 0) {
					for (StartupTractionsModel startupTractionsModel : startupTractionsModelList) {
						Row row99 = spreadsheet9.createRow(rowCount9++);
						int columnCount9 = 0;

						createCell(row99, columnCount9++, "" + userModel.getName(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getType(), style2, spreadsheet9);
						createCell(row99, columnCount9++, "" + startupTractionsModel.getName(), style2, spreadsheet9);
					}
				}

				// Funding Purpose Details
				List<StartupFundDetailsModel> startupFundDetailsList = startupFundDetailsRepository
						.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
				if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
					for (StartupFundDetailsModel startupFundDetailsModel : startupFundDetailsList) {
						Row row100 = spreadsheet10.createRow(rowCount10++);
						int columnCount10 = 0;

						createCell(row100, columnCount10++, "" + userModel.getName(), style2, spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getPurpose(), style2,
								spreadsheet10);
						createCell(row100, columnCount10++, "" + startupFundDetailsModel.getAmount(), style2,
								spreadsheet10);
					}
				}

				// Uploaded Documents
				Row row111 = spreadsheet11.createRow(rowCount11++);
				int columnCount11 = 0;
				createCell(row111, columnCount11++, "" + userModel.getName(), style2, spreadsheet11);

				if (startupApplicationModel.getPitchdeckname() != null
						&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
					String fileName = startupApplicationModel.getPitchdeckname();
					String pitchdeckName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + pitchdeckName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getFinancialprojectionsname() != null
						&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
					String fileName = startupApplicationModel.getFinancialprojectionsname();
					String financialProjectionsName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + financialProjectionsName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getUserdataname() != null
						&& !startupApplicationModel.getUserdataname().isEmpty()) {
					String fileName = startupApplicationModel.getUserdataname();
					String userDataName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + userDataName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getAnalysisreportname() != null
						&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
					String fileName = startupApplicationModel.getAnalysisreportname();
					String analysisReportName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + analysisReportName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				if (startupApplicationModel.getSupportingdocname() != null
						&& !startupApplicationModel.getSupportingdocname().isEmpty()) {

					String fileName = startupApplicationModel.getSupportingdocname();
					String supportingDocName = awsUtil.getpreSignedFile(5, fileName);
					createCell(row111, columnCount11++, "" + supportingDocName, style2, spreadsheet11);
				} else {
					createCell(row111, columnCount11++, "NA", style2, spreadsheet11);
				}

				createCell(row111, columnCount11++, "" + startupApplicationModel.getElevatorpitch(), style2,
						spreadsheet11);
				createCell(row111, columnCount11++, "" + startupApplicationModel.getVideopitchlink(), style2,
						spreadsheet11);
			}
		}
		logger.info("exportStartupsEmail :: Model Complete");
		emailUtil.sendExcelExportEmail("", "Startups", workbook, email);
	}

	public void exportStartupsICList(List<UserDTO> userDTOList, HttpServletResponse response) {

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

		createCell(row, 0, "Startup Name", style, spreadsheet);
		createCell(row, 1, "Sector", style, spreadsheet);
		createCell(row, 2, "Breif Description of your Startup", style, spreadsheet);
		createCell(row, 3, "Website", style, spreadsheet);
		createCell(row, 4, "Support required from StartupTN", style, spreadsheet);
		createCell(row, 5, "DPIIT Registered", style, spreadsheet);
		createCell(row, 6, "City", style, spreadsheet);
		createCell(row, 7, "State", style, spreadsheet);
		createCell(row, 8, "Country", style, spreadsheet);
		createCell(row, 9, "Logo", style, spreadsheet);
		createCell(row, 10, "Desried Funding Amount", style, spreadsheet);
		createCell(row, 11, "Annual Revenue", style, spreadsheet);
		createCell(row, 12, "Pitch Deck", style, spreadsheet);

		XSSFSheet spreadsheet1 = workbook.createSheet("Previous Fundraised History");
		Row row1 = spreadsheet1.createRow(0);

		createCell(row1, 0, "Startup Name", style, spreadsheet1);
		createCell(row1, 1, "Fund Rasied", style, spreadsheet1);
		createCell(row1, 2, "Organization Name", style, spreadsheet1);
		createCell(row1, 3, "Instrument Type", style, spreadsheet1);

		XSSFSheet spreadsheet2 = workbook.createSheet("Founders");
		Row row2 = spreadsheet2.createRow(0);

		createCell(row2, 0, "Startup Name", style, spreadsheet2);
		createCell(row2, 1, "Name", style, spreadsheet2);
		createCell(row2, 2, "Email", style, spreadsheet2);
		createCell(row2, 3, "Designation", style, spreadsheet2);
		createCell(row2, 4, "Contact Number", style, spreadsheet2);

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
		int rowCount1 = 1;
		int rowCount2 = 1;

		if (userDTOList != null && userDTOList.size() > 0) {
			for (UserDTO userDTO : userDTOList) {

				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByUseridAndActive(userDTO.getId(), true);
				if (startupApplicationModel != null) {
					int columnCount = 0;
					Row startupFooterRow = spreadsheet.createRow(rowCount++);
					createCell(startupFooterRow, columnCount++, userDTO.getName(), style2, spreadsheet);
					createCell(startupFooterRow, columnCount++, userDTO.getSector(), style2, spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getBriefstartupdescription(),
							style2, spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getWebsite(), style2,
							spreadsheet);
					if (startupApplicationModel.getSupportrequired() != null
							&& startupApplicationModel.getSupportrequired() == true) {
						createCell(startupFooterRow, columnCount++, "Yes", style2, spreadsheet);
					} else {
						createCell(startupFooterRow, columnCount++, "No", style2, spreadsheet);
					}

					if (startupApplicationModel.getDpiitregistered() != null
							&& startupApplicationModel.getDpiitregistered() == true) {
						createCell(startupFooterRow, columnCount++, "Yes", style2, spreadsheet);
					} else {
						createCell(startupFooterRow, columnCount++, "No", style2, spreadsheet);
					}

					createCell(startupFooterRow, columnCount++, startupApplicationModel.getCity(), style2, spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getState(), style2,
							spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getCountry(), style2,
							spreadsheet);

					String preSignedFileUrl = "";
					if (startupApplicationModel.getStartuplogoname() != null
							&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

						String fileName = startupApplicationModel.getStartuplogoname();

						preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
					}
					createCell(startupFooterRow, columnCount++, preSignedFileUrl, style2, spreadsheet);

					createCell(startupFooterRow, columnCount++, startupApplicationModel.getFundAmount(), style2,
							spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getAnnualrevenue(), style2,
							spreadsheet);

					String pitchdeck = null;
					if (startupApplicationModel.getPitchdeckname() != null
							&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

						String fileName = startupApplicationModel.getPitchdeckname();
						pitchdeck = awsUtil.getpreSignedFile(72, fileName);
					}

					createCell(startupFooterRow, columnCount++, pitchdeck, style2, spreadsheet);

					List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
						for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {
							int columnCount1 = 0;
							Row previousFundFooterRow = spreadsheet1.createRow(rowCount1++);
							createCell(previousFundFooterRow, columnCount1++, userDTO.getName(), style2, spreadsheet1);
							createCell(previousFundFooterRow, columnCount1++, startupFundHistoryModel.getFundraised(),
									style2, spreadsheet1);
							createCell(previousFundFooterRow, columnCount1++,
									startupFundHistoryModel.getOrganisationname(), style2, spreadsheet1);
							createCell(previousFundFooterRow, columnCount1++,
									startupFundHistoryModel.getInstrumenttype(), style2, spreadsheet1);
						}
					}

					List<StartupFoundersModel> startupFoundersList = startupFoundersRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFoundersList != null && startupFoundersList.size() > 0) {
						for (StartupFoundersModel startupFoundersModel : startupFoundersList) {
							int columnCount2 = 0;
							Row foundersFooterRow = spreadsheet2.createRow(rowCount2++);
							createCell(foundersFooterRow, columnCount2++, userDTO.getName(), style2, spreadsheet2);
							createCell(foundersFooterRow, columnCount2++, startupFoundersModel.getName(), style2,
									spreadsheet2);
							createCell(foundersFooterRow, columnCount2++, startupFoundersModel.getEmail(), style2,
									spreadsheet2);
							createCell(foundersFooterRow, columnCount2++, startupFoundersModel.getDesignation(), style2,
									spreadsheet2);
							createCell(foundersFooterRow, columnCount2++, startupFoundersModel.getPhone(), style2,
									spreadsheet2);
						}
					}
				}
			}
		}

		for (int i = 0; i < row.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
		String currentDateTime = dateFormatter.format(new Date());
		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = StartupsIC_" + currentDateTime + ".xlsx";
		response.setHeader(headerKey, headerValue);

		try {
			ServletOutputStream outputStream = response.getOutputStream();
			workbook.write(outputStream);
			workbook.close();
			outputStream.close();
		} catch (Exception e) {
			throw new TanfundException(e.getMessage());
		}
	}

	public void exportSCSTDetails(List<Long> startupId, HttpServletResponse response) {

		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet startupDetailsSheet = workbook.createSheet("Startup");
		Row row = startupDetailsSheet.createRow(0);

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

		createCell(row, 0, "Startup Name", style, startupDetailsSheet);
		createCell(row, 1, "PAN", style, startupDetailsSheet);
		createCell(row, 2, "Legal Entity", style, startupDetailsSheet);
		createCell(row, 3, "DPIIT Registered", style, startupDetailsSheet); // Yes/No
		createCell(row, 4, "DPIIT Registered Number", style, startupDetailsSheet);
		createCell(row, 5, "Address", style, startupDetailsSheet);
		createCell(row, 6, "City", style, startupDetailsSheet);
		createCell(row, 7, "State", style, startupDetailsSheet);
		createCell(row, 8, "Company Website", style, startupDetailsSheet);
		createCell(row, 9, "Uniqueness About the Startup", style, startupDetailsSheet);
		createCell(row, 10, "Current Growth Stage", style, startupDetailsSheet);

		XSSFSheet fundFinSheet = workbook.createSheet("Funding & Financials");
		Row row1 = fundFinSheet.createRow(0);

		createCell(row1, 0, "Startup Name", style, fundFinSheet);
		createCell(row1, 1, "Revenue Generated(Last Year)", style, fundFinSheet);
		createCell(row1, 2, "Revenue/Turnover for all completed financial years", style, fundFinSheet);
		createCell(row1, 3, "Funding Excepted", style, fundFinSheet);
		createCell(row1, 4, "Pitch Deck", style, fundFinSheet);

		XSSFSheet fundHisSheet = workbook.createSheet("Fundraising History");
		Row row2 = fundHisSheet.createRow(0);

		createCell(row2, 0, "Startup Name", style, fundHisSheet);
		createCell(row2, 1, "Fund Raised", style, fundHisSheet);
		createCell(row2, 2, "Fund Type", style, fundHisSheet);
		createCell(row2, 3, "Remarks", style, fundHisSheet);

		XSSFSheet utiliFundSheet = workbook.createSheet("Utilization Fund");
		Row row3 = utiliFundSheet.createRow(0);

		createCell(row3, 0, "Startup Name", style, utiliFundSheet);
		createCell(row3, 1, "Utilization of fund", style, utiliFundSheet);
		createCell(row3, 2, "Amount", style, utiliFundSheet);

		XSSFSheet founderSheet = workbook.createSheet("Founders");
		Row row4 = founderSheet.createRow(0);

		createCell(row4, 0, "Startup Name", style, founderSheet);
		createCell(row4, 1, "Name", style, founderSheet);
		createCell(row4, 2, "Email", style, founderSheet);
		createCell(row4, 3, "Phone Number", style, founderSheet);
		createCell(row4, 4, "Gender", style, founderSheet);
		createCell(row4, 5, "PAN", style, founderSheet);
		createCell(row4, 6, "PAN Document", style, founderSheet);
		createCell(row4, 7, "Community", style, founderSheet);
		createCell(row4, 8, "Sub Caste", style, founderSheet);
		createCell(row4, 9, "Community Certificate Number", style, founderSheet);
		createCell(row4, 10, "Community Certificate", style, founderSheet);
		createCell(row4, 11, "Share Holding Percentage", style, founderSheet);
		createCell(row4, 12, "Education", style, founderSheet);
		createCell(row4, 13, "Professional Experience", style, founderSheet);
		createCell(row4, 14, "No of Companies Owned", style, founderSheet);
		createCell(row4, 15, "Any Current Employees", style, founderSheet);
		createCell(row4, 16, "No of Team Members", style, founderSheet);
		createCell(row4, 17, "Passport", style, founderSheet);
		createCell(row4, 18, "PAN Document", style, founderSheet);

		XSSFSheet founderTeamSheet = workbook.createSheet("Team Members");
		Row row5 = founderTeamSheet.createRow(0);

		createCell(row5, 0, "Startup Name", style, founderTeamSheet);
		createCell(row5, 1, "Name", style, founderTeamSheet);
		createCell(row5, 2, "Role", style, founderTeamSheet);
		createCell(row5, 3, "Responsibility", style, founderTeamSheet);
		createCell(row5, 4, "Education", style, founderTeamSheet);
		createCell(row5, 5, "Professional Experience", style, founderTeamSheet);
		createCell(row5, 6, "Revelant Experience", style, founderTeamSheet);

		XSSFSheet incAccSheet = workbook.createSheet("IncubationAcceleration");
		Row row6 = incAccSheet.createRow(0);

		createCell(row6, 0, "Startup Name", style, incAccSheet);
		createCell(row6, 1, "Currently incubated at any Startup", style, incAccSheet);
		createCell(row6, 2, "Incubation Center Name", style, incAccSheet);
		createCell(row6, 3, "Incubation Agreement", style, incAccSheet);
		createCell(row6, 4, "Patent Design/trademark/copyright", style, incAccSheet);

		XSSFSheet patentSheet = workbook.createSheet("PatentTrademarkCopyright");
		Row row7 = patentSheet.createRow(0);

		createCell(row7, 0, "Startup Name", style, patentSheet);
		createCell(row7, 1, "Name", style, patentSheet);
		createCell(row7, 2, "Stage", style, patentSheet);
		createCell(row7, 3, "Description", style, patentSheet);
		createCell(row7, 4, "Document", style, patentSheet);

		XSSFSheet proMarketSheet = workbook.createSheet("ProductMarketFit");
		Row row8 = proMarketSheet.createRow(0);

		createCell(row8, 0, "Startup Name", style, proMarketSheet);
		createCell(row8, 1, "Overview of product", style, proMarketSheet);
		createCell(row8, 2, "Product/Service uniqueness", style, proMarketSheet);
		createCell(row8, 3, "Product/Service tested", style, proMarketSheet); // yes/No
		createCell(row8, 4, "Product/Service tested description", style, proMarketSheet);
		createCell(row8, 5, "Testing Reports", style, proMarketSheet);

		XSSFSheet busStrategySheet = workbook.createSheet("Business Strategy");
		Row row9 = busStrategySheet.createRow(0);

		createCell(row9, 0, "Startup Name", style, busStrategySheet);
		createCell(row9, 1, "Problem Statement", style, busStrategySheet);
		createCell(row9, 2, "Problem Identified", style, busStrategySheet);
		createCell(row9, 3, "Problem that affected customers", style, busStrategySheet);
		createCell(row9, 4, "Prposed Solution", style, busStrategySheet);
		createCell(row9, 5, "Solution address the problem", style, busStrategySheet);
		createCell(row9, 6, "Estimated customer acquistion timeline", style, busStrategySheet);
		createCell(row9, 7, "Bussiness Model", style, busStrategySheet);
		createCell(row9, 8, "Unit Cost of product/service", style, busStrategySheet);
		createCell(row9, 9, "Contracts for service/product delivery", style, busStrategySheet);
		createCell(row9, 10, "Have any manufacture components ", style, busStrategySheet); // Yes/No
		createCell(row9, 11, "Have existing customers", style, busStrategySheet); // Yes/No
		createCell(row9, 12, "Diagrammatic Representation of your solution process", style, busStrategySheet);
		createCell(row9, 13, "Letter of Intent", style, busStrategySheet);

		XSSFSheet busCustomerSheet = workbook.createSheet("Business Customers");
		Row row10 = busCustomerSheet.createRow(0);

		createCell(row10, 0, "Startup Name", style, busCustomerSheet);
		createCell(row10, 1, "Name", style, busCustomerSheet);
		createCell(row10, 2, "Phone Number", style, busCustomerSheet);
		createCell(row10, 3, "Email", style, busCustomerSheet);
		createCell(row10, 4, "Location", style, busCustomerSheet);
		createCell(row10, 5, "Can be Contacted", style, busCustomerSheet);// Yes/No

		XSSFSheet marCompetSheet = workbook.createSheet("Market and Competitors");
		Row row11 = marCompetSheet.createRow(0);

		createCell(row11, 0, "Startup Name", style, marCompetSheet);
		createCell(row11, 1, "Conducted any market studies or surveys?", style, marCompetSheet);
		createCell(row11, 2, "Details of study/survey", style, marCompetSheet);
		createCell(row11, 3, "Target Customers", style, marCompetSheet);
		createCell(row11, 4, "Source of market size data", style, marCompetSheet);
		createCell(row11, 5, "Acquire Customers", style, marCompetSheet);
		createCell(row11, 6, "Better than your Competitors", style, marCompetSheet);
		createCell(row11, 7, "Market size", style, marCompetSheet);

		XSSFSheet competitorsSheet = workbook.createSheet("Competitors");
		Row row12 = competitorsSheet.createRow(0);

		createCell(row12, 0, "Startup Name", style, competitorsSheet);
		createCell(row12, 1, "Name", style, competitorsSheet);
		createCell(row12, 2, "Advantage", style, competitorsSheet);

		XSSFSheet awardsSheet = workbook.createSheet("Awards");
		Row row13 = awardsSheet.createRow(0);

		createCell(row13, 0, "Startup Name", style, awardsSheet);
		createCell(row13, 1, "Awards or Goverment Project related to this project", style, awardsSheet);

		XSSFSheet deepDiveDocSheet = workbook.createSheet("Deep Dive Documents");
		Row row14 = deepDiveDocSheet.createRow(0);

		createCell(row14, 0, "Startup Name", style, deepDiveDocSheet);
		createCell(row14, 1, "Audited Financials", style, deepDiveDocSheet);
		createCell(row14, 2, "Startup India Certificate", style, deepDiveDocSheet);
		createCell(row14, 3, "Loan Documents", style, deepDiveDocSheet);
		createCell(row14, 4, "Certificate from the Auditor", style, deepDiveDocSheet);
		createCell(row14, 5, "ESI Challans", style, deepDiveDocSheet);
		createCell(row14, 6, "PF Challans", style, deepDiveDocSheet);
		createCell(row14, 7, "Company Registered", style, deepDiveDocSheet);
		createCell(row14, 8, "Business Plan inlcuding Unit Economics", style, deepDiveDocSheet);
		createCell(row14, 9, "Details of Professionals if the company is registered", style, deepDiveDocSheet);
		createCell(row14, 10, "Employement Agreement", style, deepDiveDocSheet);
		createCell(row14, 11, "FiLLip (Form for Incorporation of Company)", style, deepDiveDocSheet);
		createCell(row14, 12, "RUN LLP (Form for Reserving a Name of LLP)", style, deepDiveDocSheet);
		createCell(row14, 13, "Form 3 (Information about LLP Agreement)", style, deepDiveDocSheet);
		createCell(row14, 14, "Form 8 (Statement of Account & Solvency)", style, deepDiveDocSheet);
		createCell(row14, 15, "Form 11 (Annual Return of LLP)", style, deepDiveDocSheet);
		createCell(row14, 16, "LLP Incorporation Certificate", style, deepDiveDocSheet);
		createCell(row14, 17, "Copy of the LLP Agreement", style, deepDiveDocSheet);
		createCell(row14, 18, "Bank Statements PDF", style, deepDiveDocSheet);
		createCell(row14, 19, "Bank Statements Excel", style, deepDiveDocSheet);
		createCell(row14, 20, "Quotation Document", style, deepDiveDocSheet);
		createCell(row14, 21, "Tech Summary", style, deepDiveDocSheet);
		createCell(row14, 22, "Gst Portal Username", style, deepDiveDocSheet);
		createCell(row14, 23, "Gst Portal Password", style, deepDiveDocSheet);
		createCell(row14, 24, "Income Portal Username", style, deepDiveDocSheet);
		createCell(row14, 25, "Income Portal Password", style, deepDiveDocSheet);
		createCell(row14, 26, "Employee Break of the company", style, deepDiveDocSheet);
		createCell(row14, 27, "Disclosuer of third party transactions", style, deepDiveDocSheet);
		createCell(row14, 28, "Involement/Non Involement", style, deepDiveDocSheet);
		createCell(row14, 29, "Have any vendor", style, deepDiveDocSheet);

		XSSFSheet conDetailofVenSheet = workbook.createSheet("Contact Details of Vendor");
		Row row15 = conDetailofVenSheet.createRow(0);

		createCell(row15, 0, "Startup Name", style, conDetailofVenSheet);
		createCell(row15, 1, "Name", style, conDetailofVenSheet);
		createCell(row15, 2, "Phone Number", style, conDetailofVenSheet);
		createCell(row15, 3, "Email", style, conDetailofVenSheet);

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
		int rowCount1 = 1;
		int rowCount2 = 1;
		int rowCount3 = 1;
		int rowCount4 = 1;
		int rowCount5 = 1;
		int rowCount6 = 1;
		int rowCount7 = 1;
		int rowCount8 = 1;
		int rowCount9 = 1;
		int rowCount10 = 1;
		int rowCount11 = 1;
		int rowCount12 = 1;
		int rowCount13 = 1;
		int rowCount14 = 1;
		int rowCount15 = 1;

		if (startupId != null && startupId.size() > 0) {
			for (long id : startupId) {

				StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByIdAndActive(id,
						true);
				if (startupApplicationModel != null) {

					UserModel userModel = userRepository.findByIdAndActive(startupApplicationModel.getUserid(), true);

					// Startup Details
					int columnCount = 0;
					Row startupFooterRow = startupDetailsSheet.createRow(rowCount++);
					createCell(startupFooterRow, columnCount++, userModel.getName(), style2, startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getPannumber(), style2,
							startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getEntitytype(), style2,
							startupDetailsSheet);

					if (startupApplicationModel.getDpiitregistered() != null
							&& startupApplicationModel.getDpiitregistered() == true) {
						createCell(startupFooterRow, columnCount++, "Yes", style2, startupDetailsSheet);
					} else {
						createCell(startupFooterRow, columnCount++, "No", style2, startupDetailsSheet);
					}

					createCell(startupFooterRow, columnCount++, startupApplicationModel.getDpiitregnumber(), style2,
							startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getAddress(), style2,
							startupDetailsSheet);

					createCell(startupFooterRow, columnCount++, startupApplicationModel.getCity(), style2,
							startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getState(), style2,
							startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getWebsite(), style2,
							startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getUniqueness(), style2,
							startupDetailsSheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getCurrentgrowthstage(), style2,
							startupDetailsSheet);

					// Funding & Financials
					int columnCount1 = 0;
					Row fundAndFiancialRow = fundFinSheet.createRow(rowCount1++);
					createCell(fundAndFiancialRow, columnCount1++, userModel.getName(), style2, fundFinSheet);
					createCell(fundAndFiancialRow, columnCount1++, startupApplicationModel.getAnnualrevenue(), style2,
							fundFinSheet);
					createCell(fundAndFiancialRow, columnCount1++, startupApplicationModel.getRevenueturnover(), style2,
							fundFinSheet);
					createCell(fundAndFiancialRow, columnCount1++, startupApplicationModel.getExpectedfunding(), style2,
							fundFinSheet);

					String pitchdeck = null;
					if (startupApplicationModel.getPitchdeckname() != null
							&& !startupApplicationModel.getPitchdeckname().isEmpty()) {

						String fileName = startupApplicationModel.getPitchdeckname();
						pitchdeck = awsUtil.getpreSignedFile(72, fileName);
					}
					createCell(fundAndFiancialRow, columnCount1++, pitchdeck, style2, fundFinSheet);

					// Fundraising History
					List<StartupFundHistoryModel> startupFundHistoryList = startupFundHistoryRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFundHistoryList != null && startupFundHistoryList.size() > 0) {
						for (StartupFundHistoryModel startupFundHistoryModel : startupFundHistoryList) {

							int columnCount2 = 0;
							Row fundRaiseFooterRow = fundHisSheet.createRow(rowCount2++);
							createCell(fundRaiseFooterRow, columnCount2++, userModel.getName(), style2, fundHisSheet);
							createCell(fundRaiseFooterRow, columnCount2++, startupFundHistoryModel.getFundraised(),
									style2, fundHisSheet);
							createCell(fundRaiseFooterRow, columnCount2++, startupFundHistoryModel.getInstrumenttype(),
									style2, fundHisSheet);
							createCell(fundRaiseFooterRow, columnCount2++, startupFundHistoryModel.getRemarks(), style2,
									fundHisSheet);
						}
					}

					// Utilization Fund
					List<StartupFundUtilizationModel> startupFundUtilizationList = startupFundUtilizationRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFundUtilizationList != null && startupFundUtilizationList.size() > 0) {
						for (StartupFundUtilizationModel startupFundUtilization : startupFundUtilizationList) {

							int columnCount3 = 0;
							Row previousFundFooterRow = utiliFundSheet.createRow(rowCount3++);
							createCell(previousFundFooterRow, columnCount3++, userModel.getName(), style2,
									utiliFundSheet);
							createCell(previousFundFooterRow, columnCount3++, startupFundUtilization.getExpenses(),
									style2, utiliFundSheet);
							createCell(previousFundFooterRow, columnCount3++, startupFundUtilization.getAmount(),
									style2, utiliFundSheet);
						}
					}

					// Founder info
					List<StartupFoundersModel> startupFoundersList = startupFoundersRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFoundersList != null && startupFoundersList.size() > 0) {
						for (StartupFoundersModel startupFoundersModel : startupFoundersList) {
							int columnCount4 = 0;
							Row founderFooterRow = founderSheet.createRow(rowCount4++);
							createCell(founderFooterRow, columnCount4++, userModel.getName(), style2, founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getName(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getEmail(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getPhone(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getGender(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getPannumber(), style2,
									founderSheet);

							String panDoc = "-";
							if (startupFoundersModel.getPandocname() != null
									&& !startupFoundersModel.getPandocname().isEmpty()) {

								String fileName = startupFoundersModel.getPandocname();
								panDoc = awsUtil.getpreSignedFile(72, fileName);
							}
							createCell(founderFooterRow, columnCount4++, panDoc, style2, founderSheet);

							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getCommunity(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getCaste(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++,
									startupFoundersModel.getCommunitycertificateno(), style2, founderSheet);

							String communityCertificateDoc = "-";
							if (startupFoundersModel.getCommunitycertificate() != null
									&& !startupFoundersModel.getCommunitycertificate().isEmpty()) {

								String fileName = startupFoundersModel.getCommunitycertificate();
								communityCertificateDoc = awsUtil.getpreSignedFile(72, fileName);
							}
							createCell(founderFooterRow, columnCount4++, communityCertificateDoc, style2, founderSheet);

							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getCumulativepercent(),
									style2, founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getEducation(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getExperience(), style2,
									founderSheet);
							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getCompaniesowned(),
									style2, founderSheet);

							if (startupApplicationModel.getCurrentemployeepresent() != null
									&& startupApplicationModel.getCurrentemployeepresent() == true) {
								createCell(founderFooterRow, columnCount4++, "Yes", style2, founderSheet);
							} else {
								createCell(founderFooterRow, columnCount4++, "No", style2, founderSheet);
							}

							createCell(founderFooterRow, columnCount4++, startupApplicationModel.getTeammemebers(),
									style2, founderSheet);

							createCell(founderFooterRow, columnCount4++, startupFoundersModel.getPassport(), style2,
									founderSheet);
							String passportDoc = "-";
							if (startupFoundersModel.getPassportdocname() != null
									&& !startupFoundersModel.getPassportdocname().isEmpty()) {

								String fileName = startupFoundersModel.getPassportdocname();
								passportDoc = awsUtil.getpreSignedFile(72, fileName);
							}
							createCell(founderFooterRow, columnCount4++, passportDoc, style2, founderSheet);
						}
					}

					// Founder Team Details
					List<StartupTeamDetailsModel> startupTeamDetailsList = startupTeamDetailsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupTeamDetailsList != null && startupTeamDetailsList.size() > 0) {
						for (StartupTeamDetailsModel startupTeamDetailsModel : startupTeamDetailsList) {
							int columnCount5 = 0;
							Row founderTeamFooterRow = founderTeamSheet.createRow(rowCount5++);
							createCell(founderTeamFooterRow, columnCount5++, userModel.getName(), style2,
									founderTeamSheet);
							createCell(founderTeamFooterRow, columnCount5++, startupTeamDetailsModel.getName(), style2,
									founderTeamSheet);
							createCell(founderTeamFooterRow, columnCount5++, startupTeamDetailsModel.getRole(), style2,
									founderTeamSheet);
							createCell(founderTeamFooterRow, columnCount5++,
									startupTeamDetailsModel.getResponsibility(), style2, founderTeamSheet);
							createCell(founderTeamFooterRow, columnCount5++, startupTeamDetailsModel.getEducation(),
									style2, founderTeamSheet);
							createCell(founderTeamFooterRow, columnCount5++,
									startupTeamDetailsModel.getProfessionalexperience(), style2, founderTeamSheet);
							createCell(founderTeamFooterRow, columnCount5++,
									startupTeamDetailsModel.getRelevantexperience(), style2, founderTeamSheet);
						}
					}

					// Incubation/Acceleration details
					int columnCount6 = 0;
					Row founderTeamFooterRow = incAccSheet.createRow(rowCount6++);
					createCell(founderTeamFooterRow, columnCount6++, userModel.getName(), style2, incAccSheet);

					if (startupApplicationModel.getCurrentlyincubated() != null
							&& startupApplicationModel.getCurrentlyincubated() == true) {
						createCell(founderTeamFooterRow, columnCount6++, "Yes", style2, incAccSheet);
					} else {
						createCell(founderTeamFooterRow, columnCount6++, "No", style2, incAccSheet);
					}

					createCell(founderTeamFooterRow, columnCount6++, startupApplicationModel.getIncubationcentername(),
							style2, incAccSheet);

					String incubationAgreementDoc = null;
					if (startupApplicationModel.getIncubationagreement() != null
							&& !startupApplicationModel.getIncubationagreement().isEmpty()) {

						String fileName = startupApplicationModel.getIncubationagreement();
						incubationAgreementDoc = awsUtil.getpreSignedFile(72, fileName);
					}
					createCell(founderTeamFooterRow, columnCount6++, incubationAgreementDoc, style2, incAccSheet);

					if (startupApplicationModel.getPatented() != null
							&& startupApplicationModel.getPatented() == true) {
						createCell(founderTeamFooterRow, columnCount6++, "Yes", style2, incAccSheet);
					} else {
						createCell(founderTeamFooterRow, columnCount6++, "No", style2, incAccSheet);
					}

					// Patent Design/trademark/copyright
					List<StartupPatentsModel> startupPatentsList = startupPatentsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupPatentsList != null && startupPatentsList.size() > 0) {
						for (StartupPatentsModel startupPatentsModel : startupPatentsList) {

							int columnCount7 = 0;
							Row patentFooterRow = patentSheet.createRow(rowCount7++);
							createCell(patentFooterRow, columnCount7++, userModel.getName(), style2, patentSheet);
							createCell(patentFooterRow, columnCount7++, startupPatentsModel.getName(), style2,
									patentSheet);
							createCell(patentFooterRow, columnCount7++, startupPatentsModel.getStage(), style2,
									patentSheet);
							createCell(patentFooterRow, columnCount7++, startupPatentsModel.getNumber(), style2,
									patentSheet);

							String patentDoc = null;
							if (startupPatentsModel.getDocname() != null
									&& !startupPatentsModel.getDocname().isEmpty()) {

								String fileName = startupPatentsModel.getDocname();
								patentDoc = awsUtil.getpreSignedFile(72, fileName);
							}
							createCell(patentFooterRow, columnCount7++, patentDoc, style2, patentSheet);
						}
					}

					// Product and Market Fit
					int columnCount8 = 0;
					Row proFitFooterRow = proMarketSheet.createRow(rowCount8++);
					createCell(proFitFooterRow, columnCount8++, userModel.getName(), style2, proMarketSheet);
					createCell(proFitFooterRow, columnCount8++, startupApplicationModel.getOverviewofproduct(), style2,
							proMarketSheet);
					createCell(proFitFooterRow, columnCount8++, startupApplicationModel.getProductorserviceunique(),
							style2, proMarketSheet);
					createCell(proFitFooterRow, columnCount8++, startupApplicationModel.getProductorservicetested(),
							style2, proMarketSheet);
					createCell(proFitFooterRow, columnCount8++, startupApplicationModel.getProductorservicetesteddesc(),
							style2, proMarketSheet);

					String testingReportDoc = null;
					if (startupApplicationModel.getTestingreports() != null
							&& !startupApplicationModel.getTestingreports().isEmpty()) {

						String fileName = startupApplicationModel.getTestingreports();
						testingReportDoc = awsUtil.getpreSignedFile(72, fileName);
					}
					createCell(proFitFooterRow, columnCount8++, testingReportDoc, style2, proMarketSheet);

					// Business Strategy
					int columnCount9 = 0;
					Row busStraFooterRow = busStrategySheet.createRow(rowCount9++);
					createCell(busStraFooterRow, columnCount9++, userModel.getName(), style2, busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getBriefproblemstatement(),
							style2, busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getProblemidentified(), style2,
							busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getProblemaffectcustomers(),
							style2, busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getBriefproposedsolution(),
							style2, busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getSolutionaddressproblem(),
							style2, busStrategySheet);
					createCell(busStraFooterRow, columnCount9++,
							startupApplicationModel.getCustomeracquisitiontimeline(), style2, busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getBusinessmodel(), style2,
							busStrategySheet);
					createCell(busStraFooterRow, columnCount9++, startupApplicationModel.getUnitcosts(), style2,
							busStrategySheet);

					if (startupApplicationModel.isDeliveryoronetimesalespart()) {
						createCell(busStraFooterRow, columnCount9++, "Yes", style2, busStrategySheet);
					} else {
						createCell(busStraFooterRow, columnCount9++, "No", style2, busStrategySheet);
					}

					if (startupApplicationModel.isManufacturecomponents()) {
						createCell(busStraFooterRow, columnCount9++, "Yes", style2, busStrategySheet);
					} else {
						createCell(busStraFooterRow, columnCount9++, "No", style2, busStrategySheet);
					}

					if (startupApplicationModel.getExistingcustomerpresent() != null
							&& startupApplicationModel.getExistingcustomerpresent() == true) {
						createCell(busStraFooterRow, columnCount9++, "Yes", style2, busStrategySheet);
					} else {
						createCell(busStraFooterRow, columnCount9++, "No", style2, busStrategySheet);
					}

					String solutionProcessDoc = null;
					if (startupApplicationModel.getSolutionprocessdiag() != null
							&& !startupApplicationModel.getSolutionprocessdiag().isEmpty()) {

						String fileName = startupApplicationModel.getSolutionprocessdiag();
						solutionProcessDoc = awsUtil.getpreSignedFile(72, fileName);
					}
					createCell(busStraFooterRow, columnCount9++, solutionProcessDoc, style2, busStrategySheet);

					String letterofIntentDoc = null;
					if (startupApplicationModel.getLetterofintent() != null
							&& !startupApplicationModel.getLetterofintent().isEmpty()) {

						String fileName = startupApplicationModel.getLetterofintent();
						letterofIntentDoc = awsUtil.getpreSignedFile(72, fileName);
					}
					createCell(busStraFooterRow, columnCount9++, letterofIntentDoc, style2, busStrategySheet);

					// Business Customer Details
					List<StartupBusinessCustomerModel> startupBusinessCustomerList = startupBusinessCustomerRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupBusinessCustomerList != null && startupBusinessCustomerList.size() > 0) {
						for (StartupBusinessCustomerModel startupBusinessCustomer : startupBusinessCustomerList) {

							int columnCount10 = 0;
							Row busCusFooterRow = busCustomerSheet.createRow(rowCount10++);
							createCell(busCusFooterRow, columnCount10++, userModel.getName(), style2, busCustomerSheet);
							createCell(busCusFooterRow, columnCount10++, startupBusinessCustomer.getName(), style2,
									busCustomerSheet);
							createCell(busCusFooterRow, columnCount10++, startupBusinessCustomer.getPhone(), style2,
									busCustomerSheet);
							createCell(busCusFooterRow, columnCount10++, startupBusinessCustomer.getEmail(), style2,
									busCustomerSheet);
							createCell(busCusFooterRow, columnCount10++, startupBusinessCustomer.getLocation(), style2,
									busCustomerSheet);

							if (startupBusinessCustomer.getCancontact() == true) {
								createCell(busCusFooterRow, columnCount10++, "Yes", style2, busCustomerSheet);
							} else {
								createCell(busCusFooterRow, columnCount10++, "No", style2, busCustomerSheet);
							}
						}
					}

					// Market & Competitors
					StartupMarketCompetitorsModel startupMarketCompetitors = startupMarketCompetitorsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);

					if (startupMarketCompetitors != null) {

						int columnCount11 = 0;
						Row marComFooterRow = marCompetSheet.createRow(rowCount11++);
						createCell(marComFooterRow, columnCount11++, userModel.getName(), style2, marCompetSheet);

						if (startupMarketCompetitors.getSurveysconducted() != null
								&& startupMarketCompetitors.getSurveysconducted() == true) {
							createCell(marComFooterRow, columnCount11++, "Yes", style2, marCompetSheet);
						} else {
							createCell(marComFooterRow, columnCount11++, "No", style2, marCompetSheet);
						}

						createCell(marComFooterRow, columnCount11++, startupMarketCompetitors.getSurveydetail(), style2,
								marCompetSheet);
						createCell(marComFooterRow, columnCount11++, startupMarketCompetitors.getTargetcustomers(),
								style2, marCompetSheet);
						createCell(marComFooterRow, columnCount11++, startupMarketCompetitors.getMarketsizesource(),
								style2, marCompetSheet);
						createCell(marComFooterRow, columnCount11++, startupMarketCompetitors.getAcquirecustomers(),
								style2, marCompetSheet);
						createCell(marComFooterRow, columnCount11++,
								startupMarketCompetitors.getBetterthancompetitiors(), style2, marCompetSheet);
						createCell(marComFooterRow, columnCount11++, startupMarketCompetitors.getMarketsize(), style2,
								marCompetSheet);
					}

					// Competitors
					List<StartupCompetitorsModel> startupCompetitorsModelList = startupCompetitorsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupCompetitorsModelList != null && startupCompetitorsModelList.size() > 0) {
						for (StartupCompetitorsModel startupCompetitorsModel : startupCompetitorsModelList) {

							int columnCount12 = 0;
							Row competitorFooterRow = competitorsSheet.createRow(rowCount12++);
							createCell(competitorFooterRow, columnCount12++, userModel.getName(), style2,
									competitorsSheet);
							createCell(competitorFooterRow, columnCount12++, startupCompetitorsModel.getName(), style2,
									competitorsSheet);
							createCell(competitorFooterRow, columnCount12++, startupCompetitorsModel.getAdvantage(),
									style2, competitorsSheet);
						}
					}

					// Awards
					List<AwardsModel> awardsModelList = awardsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (awardsModelList != null && awardsModelList.size() > 0) {
						for (AwardsModel awardsModel : awardsModelList) {

							int columnCount13 = 0;
							Row awardFooterRow = awardsSheet.createRow(rowCount13++);
							createCell(awardFooterRow, columnCount13++, userModel.getName(), style2, awardsSheet);
							createCell(awardFooterRow, columnCount13++, awardsModel.getAward(), style2, awardsSheet);
						}
					}

					// Deep Dive Documents Upload
					StartupDocumentsModel startupDocuments = startupDocumentsRespository
							.findByStartupidAndActive(startupApplicationModel.getId(), true);

					if (startupDocuments != null) {

						int columnCount14 = 0;
						Row docFooterRow = deepDiveDocSheet.createRow(rowCount14++);
						createCell(docFooterRow, columnCount14++, userModel.getName(), style2, deepDiveDocSheet);

						String auditedFinancialsDoc = null;
						if (startupDocuments.getAuditfinancialdoc() != null
								&& !startupDocuments.getAuditfinancialdoc().isEmpty()) {

							String fileName = startupDocuments.getAuditfinancialdoc();
							auditedFinancialsDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, auditedFinancialsDoc, style2, deepDiveDocSheet);

						String startupIndiaDoc = null;
						if (startupDocuments.getStartupindiadoc() != null
								&& !startupDocuments.getStartupindiadoc().isEmpty()) {

							String fileName = startupDocuments.getStartupindiadoc();
							startupIndiaDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, startupIndiaDoc, style2, deepDiveDocSheet);

						String companyLoanDoc = null;
						if (startupDocuments.getCompanyloandoc() != null
								&& !startupDocuments.getCompanyloandoc().isEmpty()) {

							String fileName = startupDocuments.getCompanyloandoc();
							companyLoanDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, companyLoanDoc, style2, deepDiveDocSheet);

						String auditorConfirmDoc = null;
						if (startupDocuments.getAuditorconfirmdoc() != null
								&& !startupDocuments.getAuditorconfirmdoc().isEmpty()) {

							String fileName = startupDocuments.getAuditorconfirmdoc();
							auditorConfirmDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, auditorConfirmDoc, style2, deepDiveDocSheet);

						String esiChallanDoc = null;
						if (startupDocuments.getEsichllansdoc() != null
								&& !startupDocuments.getEsichllansdoc().isEmpty()) {

							String fileName = startupDocuments.getEsichllansdoc();
							esiChallanDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, esiChallanDoc, style2, deepDiveDocSheet);

						String pfChallanDoc = null;
						if (startupDocuments.getPfchallansdoc() != null
								&& !startupDocuments.getPfchallansdoc().isEmpty()) {

							String fileName = startupDocuments.getPfchallansdoc();
							pfChallanDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, pfChallanDoc, style2, deepDiveDocSheet);

						String detailsOfShopDoc = null;
						if (startupDocuments.getDetailsofshopdoc() != null
								&& !startupDocuments.getDetailsofshopdoc().isEmpty()) {

							String fileName = startupDocuments.getDetailsofshopdoc();
							detailsOfShopDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, detailsOfShopDoc, style2, deepDiveDocSheet);

						String businessPlanDoc = null;
						if (startupDocuments.getBusinessplandoc() != null
								&& !startupDocuments.getBusinessplandoc().isEmpty()) {

							String fileName = startupDocuments.getBusinessplandoc();
							businessPlanDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, businessPlanDoc, style2, deepDiveDocSheet);

						String detailsOfProfDoc = null;
						if (startupDocuments.getDetailsofprofdoc() != null
								&& !startupDocuments.getDetailsofprofdoc().isEmpty()) {

							String fileName = startupDocuments.getDetailsofprofdoc();
							detailsOfProfDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, detailsOfProfDoc, style2, deepDiveDocSheet);

						String employmentAgreeDoc = null;
						if (startupDocuments.getEmploymentagreedoc() != null
								&& !startupDocuments.getEmploymentagreedoc().isEmpty()) {

							String fileName = startupDocuments.getEmploymentagreedoc();
							employmentAgreeDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, employmentAgreeDoc, style2, deepDiveDocSheet);

						String filLipDoc = null;
						if (startupDocuments.getFillipdoc() != null && !startupDocuments.getFillipdoc().isEmpty()) {

							String fileName = startupDocuments.getFillipdoc();
							filLipDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, filLipDoc, style2, deepDiveDocSheet);

						String runLlpDoc = null;
						if (startupDocuments.getRunllpdoc() != null && !startupDocuments.getRunllpdoc().isEmpty()) {

							String fileName = startupDocuments.getRunllpdoc();
							runLlpDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, runLlpDoc, style2, deepDiveDocSheet);

						String form3LlpDoc = null;
						if (startupDocuments.getForm3llpdoc() != null && !startupDocuments.getForm3llpdoc().isEmpty()) {

							String fileName = startupDocuments.getForm3llpdoc();
							form3LlpDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, form3LlpDoc, style2, deepDiveDocSheet);

						String form8SasDoc = null;
						if (startupDocuments.getForm8sasdoc() != null && !startupDocuments.getForm8sasdoc().isEmpty()) {

							String fileName = startupDocuments.getForm8sasdoc();
							form8SasDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, form8SasDoc, style2, deepDiveDocSheet);

						String form11LlpDoc = null;
						if (startupDocuments.getForm11llpdoc() != null
								&& !startupDocuments.getForm11llpdoc().isEmpty()) {

							String fileName = startupDocuments.getForm11llpdoc();
							form11LlpDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, form11LlpDoc, style2, deepDiveDocSheet);

						String llpIncorporationDoc = null;
						if (startupDocuments.getLlpincorporationdoc() != null
								&& !startupDocuments.getLlpincorporationdoc().isEmpty()) {

							String fileName = startupDocuments.getLlpincorporationdoc();
							llpIncorporationDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, llpIncorporationDoc, style2, deepDiveDocSheet);

						String llpAgreeDoc = null;
						if (startupDocuments.getLlpagreedoc() != null && !startupDocuments.getLlpagreedoc().isEmpty()) {

							String fileName = startupDocuments.getLlpagreedoc();
							llpAgreeDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, llpAgreeDoc, style2, deepDiveDocSheet);

						String bankStaComFinYearsDoc = null;
						if (startupDocuments.getBankstacomfinyearsdoc() != null
								&& !startupDocuments.getBankstacomfinyearsdoc().isEmpty()) {

							String fileName = startupDocuments.getBankstacomfinyearsdoc();
							bankStaComFinYearsDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, bankStaComFinYearsDoc, style2, deepDiveDocSheet);

						String bankStaComFinYearsExcel = null;
						if (startupDocuments.getBankstacomfinyearsexcel() != null
								&& !startupDocuments.getBankstacomfinyearsexcel().isEmpty()) {

							String fileName = startupDocuments.getBankstacomfinyearsexcel();
							bankStaComFinYearsExcel = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, bankStaComFinYearsExcel, style2, deepDiveDocSheet);

						String quotationsDoc = null;
						if (startupDocuments.getQuotationsdoc() != null
								&& !startupDocuments.getQuotationsdoc().isEmpty()) {

							String fileName = startupDocuments.getQuotationsdoc();
							quotationsDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, quotationsDoc, style2, deepDiveDocSheet);

						String textSummaryDoc = null;
						if (startupDocuments.getTextsummarydoc() != null
								&& !startupDocuments.getTextsummarydoc().isEmpty()) {

							String fileName = startupDocuments.getTextsummarydoc();
							textSummaryDoc = awsUtil.getpreSignedFile(72, fileName);
						}
						createCell(docFooterRow, columnCount14++, textSummaryDoc, style2, deepDiveDocSheet);

						createCell(docFooterRow, columnCount14++, util.decrypt(startupDocuments.getGstlogin()), style2,
								deepDiveDocSheet);
						createCell(docFooterRow, columnCount14++, util.decrypt(startupDocuments.getGstpassword()),
								style2, deepDiveDocSheet);
						createCell(docFooterRow, columnCount14++, util.decrypt(startupDocuments.getInctaxlogin()),
								style2, deepDiveDocSheet);
						createCell(docFooterRow, columnCount14++, util.decrypt(startupDocuments.getInctaxpassword()),
								style2, deepDiveDocSheet);
						createCell(docFooterRow, columnCount14++, startupDocuments.getEmployeebreakup(), style2,
								deepDiveDocSheet);
						createCell(docFooterRow, columnCount14++, startupDocuments.getDisofrelaparty(), style2,
								deepDiveDocSheet);
						createCell(docFooterRow, columnCount14++, startupDocuments.getAuditorconfirm(), style2,
								deepDiveDocSheet);

						if (startupApplicationModel.getExistingcustomerpresent() != null
								&& startupApplicationModel.getExistingcustomerpresent() == true) {
							createCell(docFooterRow, columnCount14++, "Yes", style2, deepDiveDocSheet);
						} else {
							createCell(docFooterRow, columnCount14++, "No", style2, deepDiveDocSheet);
						}
					}

					// Contact Details of Vendor
					List<VendorModel> vendorModelList = vendorRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (vendorModelList != null && vendorModelList.size() > 0) {
						for (VendorModel vendorModel : vendorModelList) {

							int columnCount15 = 0;
							Row conVendorFooterRow = conDetailofVenSheet.createRow(rowCount15++);
							createCell(conVendorFooterRow, columnCount15++, userModel.getName(), style2,
									conDetailofVenSheet);
							createCell(conVendorFooterRow, columnCount15++, vendorModel.getName(), style2,
									conDetailofVenSheet);
							createCell(conVendorFooterRow, columnCount15++, vendorModel.getPhone(), style2,
									conDetailofVenSheet);
							createCell(conVendorFooterRow, columnCount15++, vendorModel.getEmail(), style2,
									conDetailofVenSheet);
						}
					}
				}
			}
		}

		for (int i = 0; i < row.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row1.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row2.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row3.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row4.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row5.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row6.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row7.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row8.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row9.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row10.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row11.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row12.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row13.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row14.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		for (int i = 0; i < row15.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
		String currentDateTime = dateFormatter.format(new Date());
		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = SCST_Startup_Details_" + currentDateTime + ".xlsx";
		response.setHeader(headerKey, headerValue);

		try {
			ServletOutputStream outputStream = response.getOutputStream();
			workbook.write(outputStream);
			workbook.close();
			outputStream.close();
		} catch (Exception e) {
			throw new TanfundException(e.getMessage());
		}
	}

	@Async
	public void exportStartupsListForAdmin(List<StartupDTO> startupDTOList, UserModel userModel,
			HttpServletResponse response) {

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

		createCell(row, 0, "Startup Name", style, spreadsheet);
		createCell(row, 1, "Organization Phone", style, spreadsheet);
		createCell(row, 2, "Organization Email", style, spreadsheet);
		createCell(row, 3, "DPIIT Registered", style, spreadsheet);
		createCell(row, 4, "DPIIT Number", style, spreadsheet);
		createCell(row, 5, "PAN", style, spreadsheet);
		createCell(row, 6, "Incorporation Date", style, spreadsheet);
		createCell(row, 7, "District", style, spreadsheet);
		createCell(row, 8, "Hub", style, spreadsheet);
		createCell(row, 9, "Entity Type", style, spreadsheet);
		createCell(row, 10, "Revenue Generated", style, spreadsheet);
		createCell(row, 11, "Expected Funding", style, spreadsheet);
		createCell(row, 12, "Currently Incubated", style, spreadsheet);
		createCell(row, 13, "Onboarded type", style, spreadsheet);
		createCell(row, 14, "Application Status", style, spreadsheet);
		createCell(row, 15, "Application Submitted Date", style, spreadsheet);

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
		String hub = null;
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		if (startupDTOList != null && startupDTOList.size() > 0) {
			for (StartupDTO startupDTO : startupDTOList) {

				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByUseridAndActive(startupDTO.getStartupId(), true);
				if (startupApplicationModel != null) {
					int columnCount = 0;
					Row startupFooterRow = spreadsheet.createRow(rowCount++);
					createCell(startupFooterRow, columnCount++, startupDTO.getStartupName(), style2, spreadsheet);
					createCell(startupFooterRow, columnCount++, startupDTO.getPhone(), style2, spreadsheet);
					createCell(startupFooterRow, columnCount++, startupDTO.getEmail(), style2, spreadsheet);

					if (startupApplicationModel.getDpiitregistered() != null
							&& startupApplicationModel.getDpiitregistered() == true) {
						createCell(startupFooterRow, columnCount++, "Yes", style2, spreadsheet);
						createCell(startupFooterRow, columnCount++, startupApplicationModel.getDpiitregnumber(), style2,
								spreadsheet);
					} else {
						createCell(startupFooterRow, columnCount++, "No", style2, spreadsheet);
						createCell(startupFooterRow, columnCount++, " - ", style2, spreadsheet);
					}

					createCell(startupFooterRow, columnCount++, startupApplicationModel.getPannumber(), style2,
							spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getIncorporateddate(), style2,
							spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getCity(), style2, spreadsheet);

					if (startupApplicationModel.getCity() != null && !startupApplicationModel.getCity().isEmpty()) {
						hub = partnerHubMappingRespository.getHubNameUsingDistrict(true,
								startupApplicationModel.getCity());

						createCell(startupFooterRow, columnCount++, hub, style2, spreadsheet);
					}

					createCell(startupFooterRow, columnCount++, startupApplicationModel.getEntitytype(), style2,
							spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getRevenueturnover(), style2,
							spreadsheet);
					createCell(startupFooterRow, columnCount++, startupApplicationModel.getExpectedfunding(), style2,
							spreadsheet);

					if (startupApplicationModel.getCurrentlyincubated() != null
							&& startupApplicationModel.getCurrentlyincubated() == true) {
						createCell(startupFooterRow, columnCount++, "Yes", style2, spreadsheet);
					} else {
						createCell(startupFooterRow, columnCount++, "No", style2, spreadsheet);
					}

					String onboardType = "";
					if (startupDTO.getOnboardType() == 1) {
						onboardType = "Portal";
					} else if (startupDTO.getOnboardType() == 2) {
						onboardType = "Manual";
					}
					createCell(startupFooterRow, columnCount++, onboardType, style2, spreadsheet);

					createCell(startupFooterRow, columnCount++, startupDTO.getStatus(), style2, spreadsheet);

					StartupStatusHistoryModel startupStatusHistoryModel = startupStatusHistoryRepository
							.getDetailsUsingStartupId(true, 0, 0, startupDTO.getStartupId());

					String submittedDate = null;
					if (startupStatusHistoryModel != null) {
						submittedDate = formatter.format(startupStatusHistoryModel.getCreatedtime().toLocalDate());
					} else {
						submittedDate = "Not Submitted";
					}
					createCell(startupFooterRow, columnCount++, submittedDate, style2, spreadsheet);
				}
			}
		}

		for (int i = 0; i < row.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		emailUtil.sendExcelAdminExportEmail(workbook, userModel);
	}

	@Async
	public void exportStartupsListForCriteriaReport(String hub, List<Object[]> dataList, UserModel userModel) {

		try (XSSFWorkbook workbook = new XSSFWorkbook()) {
			XSSFSheet spreadsheet = workbook.createSheet("Startups");

			// Define styles for yellow headers
			XSSFCellStyle yellowHeaderStyle = createHeaderStyle(workbook, new XSSFColor(new Color(255, 255, 0), null),
					true, 12, IndexedColors.BLACK);
			// Define styles for Light Orange headers
			XSSFCellStyle lightOrangeHeaderStyle = createHeaderStyle(workbook,
					new XSSFColor(new Color(255, 242, 204), null), true, 11, IndexedColors.BLACK);
			// Define styles for Light Green headers
			XSSFCellStyle lightGreenHeaderStyle = createHeaderStyle(workbook,
					new XSSFColor(new Color(169, 208, 142), null), true, 11, IndexedColors.BLACK);
			// Define styles for Light Blue headers
			XSSFCellStyle lightBlueHeaderStyle = createHeaderStyle(workbook,
					new XSSFColor(new Color(172, 185, 202), null), true, 11, IndexedColors.BLACK);
			// Define styles for Sky Blue headers
			XSSFCellStyle skyBlueHeaderStyle = createHeaderStyle(workbook,
					new XSSFColor(new Color(226, 239, 218), null), true, 11, IndexedColors.BLACK);
			// Define styles for Orange headers
			XSSFCellStyle orangeHeaderStyle = createHeaderStyle(workbook, new XSSFColor(new Color(255, 192, 0), null),
					true, 11, IndexedColors.BLACK);
			// Define styles for Blue headers
			XSSFCellStyle blueHeaderStyle = createHeaderStyle(workbook, new XSSFColor(new Color(91, 155, 213), null),
					true, 11, IndexedColors.WHITE);

			// Define styles for White headers
			XSSFCellStyle headerStyle = createHeaderStyle(workbook, new XSSFColor(new Color(255, 255, 255), null), true,
					11, IndexedColors.BLACK);

			// Create rows
			int firstCount = 0;
			int secondCount = 1;
			int thirdCount = 2;
			int footerCount = 3;

			Row firstRow = spreadsheet.createRow(firstCount);
			Row secondRow = spreadsheet.createRow(secondCount);
			Row thirdRow = spreadsheet.createRow(thirdCount);

			// Merged regions Yellow Colour
			CellRangeAddress[] yellowMergedRegions = { new CellRangeAddress(0, 2, 0, 0),
					new CellRangeAddress(0, 2, 1, 1), new CellRangeAddress(0, 2, 2, 2),
					new CellRangeAddress(0, 0, 3, 4), new CellRangeAddress(0, 0, 5, 7),
					new CellRangeAddress(0, 0, 8, 10), new CellRangeAddress(0, 0, 11, 15),
					new CellRangeAddress(0, 0, 16, 20), new CellRangeAddress(0, 0, 21, 26) };

			// Add merged regions to the sheet
			for (CellRangeAddress region : yellowMergedRegions) {
				spreadsheet.addMergedRegion(region);
				applyBordersToMergedRegion(spreadsheet, region, yellowHeaderStyle);
			}

			// Merged regions Light Orange Colour
			CellRangeAddress[] lightOrangeMergedRegions = { new CellRangeAddress(1, 2, 3, 3),
					new CellRangeAddress(1, 2, 4, 4) };

			for (CellRangeAddress region : lightOrangeMergedRegions) {
				spreadsheet.addMergedRegion(region);
				applyBordersToMergedRegion(spreadsheet, region, lightOrangeHeaderStyle);
			}

			// Merged regions Light Green Colour
			CellRangeAddress[] lightGreenMergedRegions = { new CellRangeAddress(1, 2, 5, 5),
					new CellRangeAddress(1, 2, 6, 6), new CellRangeAddress(1, 2, 7, 7) };

			for (CellRangeAddress region : lightGreenMergedRegions) {
				spreadsheet.addMergedRegion(region);
				applyBordersToMergedRegion(spreadsheet, region, lightGreenHeaderStyle);
			}

			// Merged regions Light Blue Colour
			CellRangeAddress[] lightBlueMergedRegions = { new CellRangeAddress(1, 2, 8, 8),
					new CellRangeAddress(1, 2, 9, 9), new CellRangeAddress(1, 2, 10, 10) };

			for (CellRangeAddress region : lightBlueMergedRegions) {
				spreadsheet.addMergedRegion(region);
				applyBordersToMergedRegion(spreadsheet, region, lightBlueHeaderStyle);
			}

			CellRangeAddress[] skyBlueMergedRegions = { new CellRangeAddress(1, 2, 11, 11),
					new CellRangeAddress(1, 2, 12, 12), new CellRangeAddress(1, 2, 13, 13),
					new CellRangeAddress(1, 2, 14, 14), new CellRangeAddress(1, 2, 15, 15),
					new CellRangeAddress(1, 2, 16, 16), new CellRangeAddress(1, 2, 17, 17),
					new CellRangeAddress(1, 2, 18, 18), new CellRangeAddress(1, 2, 19, 19),
					new CellRangeAddress(1, 2, 20, 20) };

			for (CellRangeAddress region : skyBlueMergedRegions) {
				spreadsheet.addMergedRegion(region);
				applyBordersToMergedRegion(spreadsheet, region, skyBlueHeaderStyle);
			}

			// Merged regions Orange Colour
			CellRangeAddress[] orangeMergedRegions = { new CellRangeAddress(1, 1, 21, 22),
					new CellRangeAddress(1, 1, 23, 24), new CellRangeAddress(1, 1, 25, 26) };

			for (CellRangeAddress region : orangeMergedRegions) {
				spreadsheet.addMergedRegion(region);
				applyBordersToMergedRegion(spreadsheet, region, orangeHeaderStyle);
			}

			createCell(firstRow, 0, "Hub", yellowHeaderStyle, spreadsheet);
			createCell(firstRow, 1, "District", yellowHeaderStyle, spreadsheet);
			createCell(firstRow, 2, "Total no of Applicant's", yellowHeaderStyle, spreadsheet);
			createCell(firstRow, 3, "Community", yellowHeaderStyle, spreadsheet);
			createCell(secondRow, 3, "SC", lightOrangeHeaderStyle, spreadsheet);
			createCell(secondRow, 4, "ST", lightOrangeHeaderStyle, spreadsheet);
			createCell(firstRow, 5, "Gender", yellowHeaderStyle, spreadsheet);
			createCell(secondRow, 5, "Male", lightGreenHeaderStyle, spreadsheet);
			createCell(secondRow, 6, "Female", lightGreenHeaderStyle, spreadsheet);
			createCell(secondRow, 7, "Transgender", lightGreenHeaderStyle, spreadsheet);
			createCell(firstRow, 8, "Status", yellowHeaderStyle, spreadsheet);
			createCell(secondRow, 8, "New", lightBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 9, "In phase evaluation", lightBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 10, "Rejected", lightBlueHeaderStyle, spreadsheet);
			createCell(firstRow, 11, "Phase", yellowHeaderStyle, spreadsheet);
			createCell(secondRow, 11, "Screening", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 12, "Evaluation", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 13, "BDD", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 14, "LDD", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 15, "FDD", skyBlueHeaderStyle, spreadsheet);
			createCell(firstRow, 16, "Aging", yellowHeaderStyle, spreadsheet);
			createCell(secondRow, 16, "Screening > 7 days", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 17, "Evaluation > 15 days", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 18, "BDD > 45 days", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 19, "LDD > 60 days", skyBlueHeaderStyle, spreadsheet);
			createCell(secondRow, 20, "FDD > 60 days", skyBlueHeaderStyle, spreadsheet);
			createCell(firstRow, 21, "Response time Aging in DD phase", yellowHeaderStyle, spreadsheet);
			createCell(secondRow, 21, "BDD", orangeHeaderStyle, spreadsheet);
			createCell(secondRow, 23, "LDD", orangeHeaderStyle, spreadsheet);
			createCell(secondRow, 25, "FDD", orangeHeaderStyle, spreadsheet);
			createCell(thirdRow, 21, "Pending with BDD", blueHeaderStyle, spreadsheet);
			createCell(thirdRow, 22, "Pending with Startup", blueHeaderStyle, spreadsheet);
			createCell(thirdRow, 23, "Pending with LDD", blueHeaderStyle, spreadsheet);
			createCell(thirdRow, 24, "Pending with Startup", blueHeaderStyle, spreadsheet);
			createCell(thirdRow, 25, "Pending with FDD", blueHeaderStyle, spreadsheet);
			createCell(thirdRow, 26, "Pending with Startup", blueHeaderStyle, spreadsheet);

			CellStyle style2 = workbook.createCellStyle();
			XSSFFont font2 = workbook.createFont();
			font2.setFontHeight(10);
			style2.setFont(font2);
			style2.setAlignment(HorizontalAlignment.CENTER);
			style2.setVerticalAlignment(VerticalAlignment.CENTER);
			style2.setBorderBottom(BorderStyle.THIN);
			style2.setBorderTop(BorderStyle.THIN);
			style2.setBorderLeft(BorderStyle.THIN);
			style2.setBorderRight(BorderStyle.THIN);

			if (hub != null && !hub.isEmpty() && hub.equalsIgnoreCase("ALL")) {

				// Merged regions for Main Hub or Chennai Hub
				CellRangeAddress[] chennaiHubMergedRegions = { new CellRangeAddress(3, 6, 0, 0) };

				for (CellRangeAddress region : chennaiHubMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Coimbatore Hub
				CellRangeAddress[] coimbatoreMergedRegions = { new CellRangeAddress(7, 8, 0, 0) };

				for (CellRangeAddress region : coimbatoreMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Cuddalore Hub
				CellRangeAddress[] cuddaloreMergedRegions = { new CellRangeAddress(9, 12, 0, 0) };

				for (CellRangeAddress region : cuddaloreMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Erode Hub
				CellRangeAddress[] erodeMergedRegions = { new CellRangeAddress(13, 14, 0, 0) };

				for (CellRangeAddress region : erodeMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Hosur Hub
				CellRangeAddress[] hosurMergedRegions = { new CellRangeAddress(15, 20, 0, 0) };

				for (CellRangeAddress region : hosurMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Madurai Hub
				CellRangeAddress[] maduraiMergedRegions = { new CellRangeAddress(21, 25, 0, 0) };

				for (CellRangeAddress region : maduraiMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Salem Hub
				CellRangeAddress[] salemMergedRegions = { new CellRangeAddress(26, 27, 0, 0) };

				for (CellRangeAddress region : salemMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Thanjavur Hub
				CellRangeAddress[] thanjavurMergedRegions = { new CellRangeAddress(28, 32, 0, 0) };

				for (CellRangeAddress region : thanjavurMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Tiruchirappalli Hub
				CellRangeAddress[] tiruchirappalliMergedRegions = { new CellRangeAddress(33, 36, 0, 0) };

				for (CellRangeAddress region : tiruchirappalliMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

				// Merged regions for Thirunelveli Hub
				CellRangeAddress[] thirunelveliMergedRegions = { new CellRangeAddress(37, 41, 0, 0) };

				for (CellRangeAddress region : thirunelveliMergedRegions) {
					spreadsheet.addMergedRegion(region);
					applyBordersToMergedRegion(spreadsheet, region, headerStyle);
				}

			} else if (hub != null && !hub.isEmpty()) {
				if (hub.equalsIgnoreCase("Chennai Metro Hub")) {
					// Merged regions for Main Hub or Chennai Hub
					CellRangeAddress[] chennaiHubMergedRegions = { new CellRangeAddress(3, 6, 0, 0) };

					for (CellRangeAddress region : chennaiHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Hosur Regional Hub")) {
					// Merged regions for Main Hub or Hosur Hub
					CellRangeAddress[] hosurHubMergedRegions = { new CellRangeAddress(3, 8, 0, 0) };

					for (CellRangeAddress region : hosurHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Cuddalore Regional Hub")) {
					// Merged regions for Main Hub or Cuddalore Hub
					CellRangeAddress[] chennaiHubMergedRegions = { new CellRangeAddress(3, 6, 0, 0) };

					for (CellRangeAddress region : chennaiHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Salem Regional Hub")) {
					// Merged regions for Main Hub or Salem Hub
					CellRangeAddress[] chennaiHubMergedRegions = { new CellRangeAddress(3, 4, 0, 0) };

					for (CellRangeAddress region : chennaiHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Erode Regional Hub")) {
					// Merged regions for Main Hub or Erode Hub
					CellRangeAddress[] chennaiHubMergedRegions = { new CellRangeAddress(3, 4, 0, 0) };

					for (CellRangeAddress region : chennaiHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Coimbatore Regional Hub")) {
					// Merged regions for Main Hub or Coimbatore Hub
					CellRangeAddress[] chennaiHubMergedRegions = { new CellRangeAddress(3, 4, 0, 0) };

					for (CellRangeAddress region : chennaiHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Tiruchirappalli Regional Hub")) {
					// Merged regions for Main Hub or Trichy Hub
					CellRangeAddress[] cuddaloreHubMergedRegions = { new CellRangeAddress(3, 6, 0, 0) };

					for (CellRangeAddress region : cuddaloreHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Thanjavur Regional Hub")) {
					// Merged regions for Main Hub or Thanjavur Hub
					CellRangeAddress[] thanjavurHubMergedRegions = { new CellRangeAddress(3, 7, 0, 0) };

					for (CellRangeAddress region : thanjavurHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Madurai Regional Hub")) {
					// Merged regions for Main Hub or Madurai Hub
					CellRangeAddress[] maduraiHubMergedRegions = { new CellRangeAddress(3, 7, 0, 0) };

					for (CellRangeAddress region : maduraiHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				} else if (hub.equalsIgnoreCase("Tirunelveli Regional Hub")) {
					// Merged regions for Main Hub or Thirunelveli Hub
					CellRangeAddress[] thirunelveliHubMergedRegions = { new CellRangeAddress(3, 7, 0, 0) };

					for (CellRangeAddress region : thirunelveliHubMergedRegions) {
						spreadsheet.addMergedRegion(region);
						applyBordersToMergedRegion(spreadsheet, region, headerStyle);
					}
				}
			}

			for (Object[] obj : dataList) {
				int columnCount = 0;
				Row startupFooterRow = spreadsheet.createRow(footerCount++);

				createCell(startupFooterRow, columnCount++, obj[0], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[1], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[2], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[3], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[4], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[5], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[6], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[7], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[8], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[9], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[10], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[11], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[12], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[13], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[14], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[15], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[16], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[17], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[18], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[19], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[20], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[21], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[22], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[23], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[24], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[25], style2, spreadsheet);
				createCell(startupFooterRow, columnCount++, obj[26], style2, spreadsheet);
			}

			spreadsheet.setColumnWidth(0, 6500);
			spreadsheet.setColumnWidth(1, 4000);
			spreadsheet.setColumnWidth(2, 6400);
			spreadsheet.setColumnWidth(3, 3500);
			spreadsheet.setColumnWidth(4, 3500);
			spreadsheet.setColumnWidth(5, 3500);
			spreadsheet.setColumnWidth(6, 3500);
			spreadsheet.setColumnWidth(7, 4000);
			spreadsheet.setColumnWidth(8, 3000);
			spreadsheet.setColumnWidth(9, 5300);
			spreadsheet.setColumnWidth(10, 3500);
			spreadsheet.setColumnWidth(11, 3500);
			spreadsheet.setColumnWidth(12, 3500);
			spreadsheet.setColumnWidth(13, 2500);
			spreadsheet.setColumnWidth(14, 2500);
			spreadsheet.setColumnWidth(15, 2500);
			spreadsheet.setColumnWidth(16, 6000);
			spreadsheet.setColumnWidth(17, 6000);
			spreadsheet.setColumnWidth(18, 5000);
			spreadsheet.setColumnWidth(19, 5000);
			spreadsheet.setColumnWidth(20, 5000);
			spreadsheet.setColumnWidth(21, 5300);
			spreadsheet.setColumnWidth(22, 5300);
			spreadsheet.setColumnWidth(23, 5300);
			spreadsheet.setColumnWidth(24, 5300);
			spreadsheet.setColumnWidth(25, 5300);
			spreadsheet.setColumnWidth(26, 5300);

			emailUtil.sendExcelSCSTAdminExportEmail(workbook, userModel, "SCST_Criteria_Report.xlsx",
					"Criteria Report");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Async
	public void exportStartupsListForChecklistForSelection(String hub, List<Object[]> dataList, UserModel userModel) {

		try (XSSFWorkbook workbook = new XSSFWorkbook()) {
			XSSFSheet spreadsheet = null;

			CellStyle style2 = workbook.createCellStyle();
			XSSFFont font2 = workbook.createFont();
			font2.setFontHeight(10);
			style2.setFont(font2);
			style2.setAlignment(HorizontalAlignment.CENTER);
			style2.setVerticalAlignment(VerticalAlignment.CENTER);
			style2.setBorderBottom(BorderStyle.THIN);
			style2.setBorderTop(BorderStyle.THIN);
			style2.setBorderLeft(BorderStyle.THIN);
			style2.setBorderRight(BorderStyle.THIN);

			String sheetName = "";
			DecimalFormat df = new DecimalFormat("0.00");
			for (Object[] object : dataList) {
				String hubName = object[0] != null ? object[0].toString() : null;
				if (hubName != null && !hubName.isEmpty()) {
					if (!sheetName.equals(hubName)) {
						sheetName = hubName;
						spreadsheet = workbook.createSheet(sheetName);

						// Create rows
						int firstCount = 0;
						int secondCount = 1;
						int thirdCount = 3;
						int footerCount = 4;

						// Create rows
						Row firstRow = spreadsheet.createRow(firstCount);
						Row secondRow = spreadsheet.createRow(secondCount);
						Row thirdRow = spreadsheet.createRow(thirdCount);

						// Merged regions Yellow Colour
						spreadsheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 17));

						// Merged regions Light Brown Colour
						CellRangeAddress[] lightBrownMergedRegions = { new CellRangeAddress(1, 3, 0, 0),
								new CellRangeAddress(1, 3, 1, 1) };

						for (CellRangeAddress region : lightBrownMergedRegions) {
							spreadsheet.addMergedRegion(region);
						}

						// Merged regions Light Blue Colour
						CellRangeAddress[] lightBlueMergedRegions = { new CellRangeAddress(1, 3, 2, 2),
								new CellRangeAddress(1, 3, 3, 3) };

						for (CellRangeAddress region : lightBlueMergedRegions) {
							spreadsheet.addMergedRegion(region);
						}

						// Merged regions Light Violet Colour
						CellRangeAddress[] lightVioletMergedRegions = { new CellRangeAddress(1, 3, 4, 4),
								new CellRangeAddress(1, 3, 5, 5), new CellRangeAddress(1, 3, 6, 6),
								new CellRangeAddress(1, 3, 7, 7), new CellRangeAddress(1, 3, 8, 8) };

						for (CellRangeAddress region : lightVioletMergedRegions) {
							spreadsheet.addMergedRegion(region);
						}

						// Merged regions Light Green Colour
						spreadsheet.addMergedRegion(new CellRangeAddress(1, 3, 9, 9));
						spreadsheet.addMergedRegion(new CellRangeAddress(1, 3, 10, 10));

						// Merged regions Orange Colour
						spreadsheet.addMergedRegion(new CellRangeAddress(1, 2, 11, 12));

						// Merged regions light Orange Colour
						spreadsheet.addMergedRegion(new CellRangeAddress(1, 2, 13, 17));

						// Define styles for yellow headers
						XSSFCellStyle yellowHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(255, 255, 0), null), true, 12, IndexedColors.BLACK);
						// Define styles for Light Green headers
						XSSFCellStyle lightBrownHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(230, 184, 175), null), true, 11, IndexedColors.BLACK);
						// Define styles for Medium Blue headers
						XSSFCellStyle mediumBlueHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(164, 194, 244), null), true, 11, IndexedColors.BLACK);
						// Define styles for Medium Blue headers
						XSSFCellStyle lightVioletHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(217, 210, 233), null), true, 11, IndexedColors.BLACK);
						// Define styles for Light Green headers
						XSSFCellStyle lightGreenHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(169, 208, 142), null), true, 11, IndexedColors.BLACK);
						// Define styles for Orange headers
						XSSFCellStyle orangeHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(255, 153, 0), null), true, 11, IndexedColors.BLACK);
						// Define styles for Sky Blue headers
						XSSFCellStyle skyBlueHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(66, 133, 244), null), true, 11, IndexedColors.WHITE);
						// Define styles for Light Blue headers
						XSSFCellStyle lightBlueHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(70, 189, 198), null), true, 11, IndexedColors.BLACK);
						// Define styles for Medium Orange headers
						XSSFCellStyle mediumOrangeHeaderStyle = createHeaderStyle(workbook,
								new XSSFColor(new Color(251, 188, 4), null), true, 11, IndexedColors.BLACK);

						createCell(firstRow, 0,
								"Shortlisting of the applications for further processing by Evaluation Panel members",
								yellowHeaderStyle, spreadsheet);
						createCell(secondRow, 0, "S.No", lightBrownHeaderStyle, spreadsheet);
						createCell(secondRow, 1, "Name of the Startup", lightBrownHeaderStyle, spreadsheet);
						createCell(secondRow, 2, "R.No", mediumBlueHeaderStyle, spreadsheet);
						createCell(secondRow, 3, "Evaluation of Committee members", mediumBlueHeaderStyle, spreadsheet);
						createCell(secondRow, 4, "Business Model Viability & Scalability", lightVioletHeaderStyle,
								spreadsheet);
						createCell(secondRow, 5, "Analysis of Market Opportunity & Competition", lightVioletHeaderStyle,
								spreadsheet);
						createCell(secondRow, 6, "Product/Service Innovation", lightVioletHeaderStyle, spreadsheet);
						createCell(secondRow, 7, "Team Strength", lightVioletHeaderStyle, spreadsheet);
						createCell(secondRow, 8, "Traction and Validation Metrics", lightVioletHeaderStyle,
								spreadsheet);
						createCell(secondRow, 9, "Total of the average Marks", lightGreenHeaderStyle, spreadsheet);
						createCell(secondRow, 10, "Average marks", lightGreenHeaderStyle, spreadsheet);
						createCell(secondRow, 11, "Recommendation", orangeHeaderStyle, spreadsheet);
						createCell(thirdRow, 11, "Recommended for BDD", skyBlueHeaderStyle, spreadsheet);
						createCell(thirdRow, 12, "Recommended for mentorship", skyBlueHeaderStyle, spreadsheet);
						createCell(secondRow, 13, "Remarks", lightBlueHeaderStyle, spreadsheet);
						createCell(thirdRow, 13, "Business Model Viability & Scalability", mediumOrangeHeaderStyle,
								spreadsheet);
						createCell(thirdRow, 14, "Analysis of Market Opportunity & Competition",
								mediumOrangeHeaderStyle, spreadsheet);
						createCell(thirdRow, 15, "Product/Service Innovation", mediumOrangeHeaderStyle, spreadsheet);
						createCell(thirdRow, 16, "Team Strength", mediumOrangeHeaderStyle, spreadsheet);
						createCell(thirdRow, 17, "Traction and Validation Metrics", mediumOrangeHeaderStyle,
								spreadsheet);

						List<Object[]> hubwiseList = userRepository.getRecommendationListUsingHub(true, hubName);
						if (hubwiseList != null && hubwiseList.size() > 0) {

							long snoCheck = -1;
							String startupNameCheck = "";
							int mergeStart = footerCount;
							for (Object[] hubwise : hubwiseList) {
								long sno = hubwise[2] != null ? Long.parseLong(hubwise[2].toString()) : 0;
								String startupName = hubwise[3] != null ? hubwise[3].toString() : null;
								String rno = hubwise[4] != null ? hubwise[4].toString() : null;
								String juryName = hubwise[5] != null ? hubwise[5].toString() : null;
								String scoreList = hubwise[6] != null ? hubwise[6].toString() : null;
								String averagrScore = hubwise[7] != null ? df.format(hubwise[7]) : null;
								String averagrMark = hubwise[8] != null ? df.format(hubwise[8]) : null;
								String recommBDD = hubwise[9] != null ? hubwise[9].toString() : null;
								String recommMentor = hubwise[10] != null ? hubwise[10].toString() : null;
								String remarks = hubwise[11] != null ? hubwise[11].toString() : null;

								int columnCount = 0;
								Row startupFooterRow = spreadsheet.createRow(footerCount);

								// If the startup has changed, merge previous set of rows
								if (snoCheck != -1 && (snoCheck != sno || !startupNameCheck.equals(startupName))) {
									if (mergeStart < footerCount - 1) {
										spreadsheet.addMergedRegion(
												new CellRangeAddress(mergeStart, footerCount - 1, 0, 0));
										spreadsheet.addMergedRegion(
												new CellRangeAddress(mergeStart, footerCount - 1, 1, 1));
										spreadsheet.addMergedRegion(
												new CellRangeAddress(mergeStart, footerCount - 1, 10, 10));
									}
									mergeStart = footerCount; // Reset merge start for the new block
								}

								snoCheck = sno;
								startupNameCheck = startupName;

								// Write data
								createCell(startupFooterRow, columnCount++, sno, style2, spreadsheet);
								createCell(startupFooterRow, columnCount++, startupName, style2, spreadsheet);
								createCell(startupFooterRow, columnCount++, rno, style2, spreadsheet);
								createCell(startupFooterRow, columnCount++, juryName, style2, spreadsheet);

								// Process scores
								scoreList = scoreList.substring(1, scoreList.length() - 1);
								scoreList = scoreList.replace("\"", "");
								String[] scoreArray = scoreList.split(", ");
								for (String score : scoreArray) {
									createCell(startupFooterRow, columnCount++, score.trim(), style2, spreadsheet);
								}

								createCell(startupFooterRow, columnCount++, averagrScore, style2, spreadsheet);
								createCell(startupFooterRow, columnCount++, averagrMark, style2, spreadsheet);
								createCell(startupFooterRow, columnCount++, recommBDD, style2, spreadsheet);
								createCell(startupFooterRow, columnCount++, recommMentor, style2, spreadsheet);

								// Process remarks
								if (remarks != null && !remarks.isEmpty()) {
									List<String> remarkList = Arrays.asList(remarks.split("#"));

									if (remarkList != null && remarkList.size() > 0) {
										for (String remark : remarkList) {
											createCell(startupFooterRow, columnCount++, remark, style2, spreadsheet);
										}
									}
								} else {
									createCell(startupFooterRow, columnCount++, "-", style2, spreadsheet);
									createCell(startupFooterRow, columnCount++, "-", style2, spreadsheet);
									createCell(startupFooterRow, columnCount++, "-", style2, spreadsheet);
									createCell(startupFooterRow, columnCount++, "-", style2, spreadsheet);
									createCell(startupFooterRow, columnCount++, "-", style2, spreadsheet);
								}
								footerCount++;
							}

							// Merge last block if needed
							if (mergeStart < footerCount - 1) {
								spreadsheet.addMergedRegion(new CellRangeAddress(mergeStart, footerCount - 1, 0, 0));
								spreadsheet.addMergedRegion(new CellRangeAddress(mergeStart, footerCount - 1, 1, 1));
								spreadsheet.addMergedRegion(new CellRangeAddress(mergeStart, footerCount - 1, 10, 10));
							}
						}

						spreadsheet.setColumnWidth(0, 3000);
						spreadsheet.setColumnWidth(1, 6400);
						spreadsheet.setColumnWidth(2, 3000);
						spreadsheet.setColumnWidth(3, 7000);
						spreadsheet.setColumnWidth(4, 6000);
						spreadsheet.setColumnWidth(5, 6000);
						spreadsheet.setColumnWidth(6, 6000);
						spreadsheet.setColumnWidth(7, 8000);
						spreadsheet.setColumnWidth(8, 6000);
						spreadsheet.setColumnWidth(9, 5000);
						spreadsheet.setColumnWidth(10, 5000);
						spreadsheet.setColumnWidth(11, 7000);
						spreadsheet.setColumnWidth(12, 7000);
						spreadsheet.setColumnWidth(13, 6000);
						spreadsheet.setColumnWidth(14, 6000);
						spreadsheet.setColumnWidth(15, 6000);
						spreadsheet.setColumnWidth(16, 8000);
						spreadsheet.setColumnWidth(17, 6000);

					}
				}
			}

//			DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
//			String currentDateTime = dateFormatter.format(new Date());
//			String headerKey = "Content-Disposition";
//			String headerValue = "attachment; filename = SCST_Startup_Details_" + currentDateTime + ".xlsx";
//			response.setHeader(headerKey, headerValue);
//
//			try {
//				ServletOutputStream outputStream = response.getOutputStream();
//				workbook.write(outputStream);
//				workbook.close();
//				outputStream.close();
//			} catch (Exception e) {
//				throw new TanfundException(e.getLocalizedMessage());
//			}

			emailUtil.sendExcelSCSTAdminExportEmail(workbook, userModel, "SCST_Checklist_For_Selection_Report.xlsx",
					"Checklist For Selection Report");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Async
	public void exportStartupsEmailV2(List<UserDTO> userDTOList, List<String> email) {
		logger.info("exportStartupsEmailV2 :: Size - " + userDTOList.size());
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("Users");
		Row row = spreadsheet.createRow(0);
		XSSFSheet spreadsheet2 = workbook.createSheet("Founders");
		Row row2 = spreadsheet2.createRow(0);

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
		createCell(row, 1, "Phone", style, spreadsheet);
		createCell(row, 2, "Email", style, spreadsheet);
		createCell(row, 3, "Stage", style, spreadsheet);
		createCell(row, 4, "Sector", style, spreadsheet);
		createCell(row, 5, "City", style, spreadsheet);
		createCell(row, 6, "Revenue Stage", style, spreadsheet);
		createCell(row, 7, "Annual Revenue", style, spreadsheet);
		createCell(row, 8, "Total Fund Raised", style, spreadsheet);
		createCell(row, 9, "Incubation Name", style, spreadsheet);
		createCell(row, 10, "About", style, spreadsheet);
		createCell(row, 11, "No. of Customers", style, spreadsheet);
		createCell(row, 12, "Category", style, spreadsheet);
		createCell(row, 13, "Comments", style, spreadsheet);
		createCell(row, 14, "Pitchdeck", style, spreadsheet);

		// Founders
		createCell(row2, 0, "Startup Name", style, spreadsheet2);
		createCell(row2, 1, "Founder Name", style, spreadsheet2);
		createCell(row2, 2, "LinkedIn", style, spreadsheet2);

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
		int rowCount2 = 1;

		for (UserDTO userDTO : userDTOList) {
			Row row1 = spreadsheet.createRow(rowCount++);
			int columnCount1 = 0;
			createCell(row1, columnCount1++, "" + userDTO.getName(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getPhone(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getEmail(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getStartupStage(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getSector(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getCity(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getStartupRevenueStage(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getAnnualRevenue(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getTotalFundRaised(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getIncubationName(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getAbout(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getCustomers(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getCategory(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getComments(), style2, spreadsheet);
			createCell(row1, columnCount1++, "" + userDTO.getPitchDeckName(), style2, spreadsheet);

			if (userDTO.getFounders() != null && userDTO.getFounders().size() > 0) {
				for (StartupFoundersDTO startupFoundersDTO : userDTO.getFounders()) {
					Row row22 = spreadsheet2.createRow(rowCount2++);
					int columnCount2 = 0;

					createCell(row22, columnCount2++, "" + userDTO.getName(), style2, spreadsheet2);
					createCell(row22, columnCount2++, "" + startupFoundersDTO.getName(), style2, spreadsheet2);
					createCell(row22, columnCount2++, "" + startupFoundersDTO.getLinkedIn(), style2, spreadsheet2);
				}
			}
		}
		logger.info("exportStartupsEmailV2 :: Model Complete");
		emailUtil.sendExcelExportEmail("", "Startups", workbook, email);
	}

	private static XSSFCellStyle createHeaderStyle(XSSFWorkbook workbook, XSSFColor bgColor, boolean isBold,
			int fontSize, IndexedColors fontColour) {
		XSSFCellStyle style = (XSSFCellStyle) workbook.createCellStyle();
		XSSFFont font = workbook.createFont();
		font.setBold(isBold);
		font.setFontHeight(fontSize);
		font.setColor(fontColour.getIndex());
		style.setFont(font);
		style.setWrapText(true);

		// Background color
		style.setFillForegroundColor(bgColor);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

		// Borders
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);
		style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
		style.setTopBorderColor(IndexedColors.BLACK.getIndex());
		style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
		style.setRightBorderColor(IndexedColors.BLACK.getIndex());

		style.setAlignment(HorizontalAlignment.CENTER);
		style.setVerticalAlignment(VerticalAlignment.CENTER);

		return style;
	}

	// Apply borders to merged regions
	private static void applyBordersToMergedRegion(Sheet sheet, CellRangeAddress region, CellStyle style) {
		for (int row = region.getFirstRow(); row <= region.getLastRow(); row++) {
			Row sheetRow = sheet.getRow(row);
			if (sheetRow == null) {
				sheetRow = sheet.createRow(row);
			}
			for (int col = region.getFirstColumn(); col <= region.getLastColumn(); col++) {
				Cell cell = sheetRow.getCell(col);
				if (cell == null) {
					cell = sheetRow.createCell(col);
				}
				cell.setCellStyle(style);
			}
		}
	}

	private void createCell(Row row, int columnCount, Object valueOfCell, CellStyle style, XSSFSheet spreadsheet) {
		spreadsheet.autoSizeColumn(columnCount);
		Cell cell = row.createCell(columnCount);

		if (valueOfCell == null) {
			cell.setCellValue("-");
		} else {
			String val = "" + valueOfCell;
			if (val.isEmpty() || val.equalsIgnoreCase("null")) {
				val = "-";
			}
			cell.setCellValue(val);
		}
		cell.setCellStyle(style);
	}

//	@Async
//	public void exportAgingStartupList(List<ThresholdAlertDetailsDTO> thresholdAlertDetailsDTOList,
//			List<String> emails) {
//
//		XSSFWorkbook workbook = new XSSFWorkbook();
//		XSSFSheet spreadsheet = workbook.createSheet("Screening");
//		Row row = spreadsheet.createRow(0);
//		XSSFSheet spreadsheet1 = workbook.createSheet("Evaluation");
//		Row row1 = spreadsheet.createRow(0);
//		XSSFSheet spreadsheet2 = workbook.createSheet("BDD First Connect");
//		Row row2 = spreadsheet2.createRow(0);
//		XSSFSheet spreadsheet3 = workbook.createSheet("BDD Deep Dive");
//		Row row3 = spreadsheet3.createRow(0);
//		XSSFSheet spreadsheet4 = workbook.createSheet("IC");
//		Row row4 = spreadsheet4.createRow(0);
//		XSSFSheet spreadsheet5 = workbook.createSheet("PSC");
//		Row row5 = spreadsheet5.createRow(0);
//		XSSFSheet spreadsheet6 = workbook.createSheet("LDD & FDD");
//		Row row6 = spreadsheet6.createRow(0);
//		XSSFSheet spreadsheet7 = workbook.createSheet("LDD & FDD CP");
//		Row row7 = spreadsheet7.createRow(0);
//
//		int rowCount = 1;
//		int rowCount1 = 1;
//		int rowCount2 = 1;
//		int rowCount3 = 1;
//		int rowCount4 = 1;
//		int rowCount5 = 1;
//		int rowCount6 = 1;
//		int rowCount7 = 1;
//
//		CellStyle style = workbook.createCellStyle();
//		XSSFFont font = workbook.createFont();
//		font.setBold(true);
//		font.setFontHeight(12);
//		font.setColor(IndexedColors.BLUE1.getIndex());
//		style.setFont(font);
//		style.setAlignment(HorizontalAlignment.CENTER);
//		style.setBorderBottom(BorderStyle.THIN);
//		style.setBorderTop(BorderStyle.THIN);
//		style.setBorderLeft(BorderStyle.THIN);
//		style.setBorderRight(BorderStyle.THIN);
//		style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
//		style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
//		style.setRightBorderColor(IndexedColors.BLACK.getIndex());
//		style.setTopBorderColor(IndexedColors.BLACK.getIndex());
//
//		createCell(row, 0, "S.No", style, spreadsheet);
//		createCell(row, 1, "Startup Name", style, spreadsheet);
//		createCell(row, 2, "Email", style, spreadsheet);
//
//		createCell(row1, 0, "S.No", style, spreadsheet);
//		createCell(row1, 1, "Startup Name", style, spreadsheet);
//		createCell(row1, 2, "Email", style, spreadsheet);
//
//		createCell(row2, 0, "S.No", style, spreadsheet);
//		createCell(row2, 1, "Startup Name", style, spreadsheet);
//		createCell(row2, 2, "Email", style, spreadsheet);
//
//		createCell(row3, 0, "S.No", style, spreadsheet);
//		createCell(row3, 1, "Startup Name", style, spreadsheet);
//		createCell(row3, 2, "Email", style, spreadsheet);
//
//		createCell(row4, 0, "S.No", style, spreadsheet);
//		createCell(row4, 1, "Startup Name", style, spreadsheet);
//		createCell(row4, 2, "Email", style, spreadsheet);
//
//		createCell(row5, 0, "S.No", style, spreadsheet);
//		createCell(row5, 1, "Startup Name", style, spreadsheet);
//		createCell(row5, 2, "Email", style, spreadsheet);
//
//		createCell(row6, 0, "S.No", style, spreadsheet);
//		createCell(row6, 1, "Startup Name", style, spreadsheet);
//		createCell(row6, 2, "Email", style, spreadsheet);
//
//		createCell(row7, 0, "S.No", style, spreadsheet);
//		createCell(row7, 1, "Startup Name", style, spreadsheet);
//		createCell(row7, 2, "Email", style, spreadsheet);
//
//		CellStyle style2 = workbook.createCellStyle();
//		XSSFFont font2 = workbook.createFont();
//		font2.setFontHeight(10);
//		style2.setFont(font2);
//		style2.setAlignment(HorizontalAlignment.CENTER);
//		style2.setBorderBottom(BorderStyle.THIN);
//		style2.setBorderTop(BorderStyle.THIN);
//		style2.setBorderLeft(BorderStyle.THIN);
//		style2.setBorderRight(BorderStyle.THIN);
//
//		if (thresholdAlertDetailsDTOList != null && thresholdAlertDetailsDTOList.size() > 0) {
//			int count = 0;
//			int count1 = 0;
//			int count2 = 0;
//			int count3 = 0;
//			int count4 = 0;
//			int count5 = 0;
//			int count6 = 0;
//			int count7 = 0;
//
//			for (ThresholdAlertDetailsDTO thresholdAlertDetailsDTO : thresholdAlertDetailsDTOList) {
//
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("Screening")) {
//					count = count + 1;
//					int columnCount = 0;
//					Row footerRow = spreadsheet.createRow(rowCount++);
//
//					createCell(footerRow, columnCount++, count, style2, spreadsheet);
//					createCell(footerRow, columnCount++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet);
//					createCell(footerRow, columnCount++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("Evaluation")) {
//					count1 = count1 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount1++);
//
//					createCell(footerRow, columnCoun1t++, count1, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("BDD First Connect")) {
//					count2 = count2 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount2++);
//
//					createCell(footerRow, columnCoun1t++, count2, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("BDD Deep Dive")) {
//					count3 = count3 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount3++);
//
//					createCell(footerRow, columnCoun1t++, count3, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("IC")) {
//					count4 = count4 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount4++);
//
//					createCell(footerRow, columnCoun1t++, count4, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("PSC")) {
//					count5 = count5 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount5++);
//
//					createCell(footerRow, columnCoun1t++, count5, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("LDD & FDD")) {
//					count6 = count6 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount6++);
//
//					createCell(footerRow, columnCoun1t++, count6, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//				if (thresholdAlertDetailsDTO.getPhase().equalsIgnoreCase("LDD & FDD CP")) {
//					count7 = count7 + 1;
//					int columnCoun1t = 0;
//					Row footerRow = spreadsheet.createRow(rowCount7++);
//
//					createCell(footerRow, columnCoun1t++, count7, style2, spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getStartupName(), style2,
//							spreadsheet1);
//					createCell(footerRow, columnCoun1t++, thresholdAlertDetailsDTO.getEmail(), style2, spreadsheet1);
//				}
//			}
//		}
//
//		for (int i = 0; i < row.getLastCellNum(); i++)
//			workbook.getSheetAt(0).autoSizeColumn(i);
//
//		HashMap<String, String> hashmap = new HashMap<>();
//
//		LocalDate date = LocalDate.now();
//		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
//		String formattedDate = date.format(formatter);
//		String fileName = "Aging_Startups" + formattedDate + ".xlsx";
//		emailUtilV2.sendStartupAppExcelMail(workbook, emails, fileName, "AGING_STARTUPS", hashmap, "scst");
//	}

	@Async
	public void exportAgingStartupList(List<ThresholdAlertDetailsDTO> thresholdAlertDetailsDTOList,
			List<String> emails) {
		XSSFWorkbook workbook = new XSSFWorkbook();
		Map<String, XSSFSheet> sheets = new HashMap<>();
		Map<String, Integer> rowCounts = new HashMap<>();

		String[] phases = { "Screening", "Evaluation", "BDD First Connect", "BDD Deep Dive", "IC", "PSC", "LDD & FDD",
				"CP" };

		for (String phase : phases) {
			XSSFSheet sheet = workbook.createSheet(phase);
			Row headerRow = sheet.createRow(0);
			rowCounts.put(phase, 1);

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

			createCell(headerRow, 0, "S.No", style, sheet);
			createCell(headerRow, 1, "Startup Name", style, sheet);
			createCell(headerRow, 2, "Application Number", style, sheet);
			createCell(headerRow, 3, "Email", style, sheet);

			sheets.put(phase, sheet);
		}

		CellStyle style2 = workbook.createCellStyle();
		XSSFFont font2 = workbook.createFont();
		font2.setFontHeight(10);
		style2.setFont(font2);
		style2.setAlignment(HorizontalAlignment.CENTER);
		style2.setBorderBottom(BorderStyle.THIN);
		style2.setBorderTop(BorderStyle.THIN);
		style2.setBorderLeft(BorderStyle.THIN);
		style2.setBorderRight(BorderStyle.THIN);

		if (thresholdAlertDetailsDTOList != null && !thresholdAlertDetailsDTOList.isEmpty()) {
			Map<String, Integer> counters = new HashMap<>();
			for (String phase : phases) {
				counters.put(phase, 0);
			}

			for (ThresholdAlertDetailsDTO dto : thresholdAlertDetailsDTOList) {
				String phase = dto.getPhase();
				if (sheets.containsKey(phase)) {
					XSSFSheet sheet = sheets.get(phase);
					int rowCount = rowCounts.get(phase);
					int count = counters.get(phase) + 1;
					counters.put(phase, count);

					Row row = sheet.createRow(rowCount);
					createCell(row, 0, count, style2, sheet);
					createCell(row, 1, dto.getStartupName(), style2, sheet);
					createCell(row, 2, dto.getApplicationno(), style2, sheet);
					createCell(row, 3, dto.getEmail(), style2, sheet);

					rowCounts.put(phase, rowCount + 1);
				}
			}
		}

		for (String phase : phases) {
			XSSFSheet sheet = sheets.get(phase);
			for (int i = 0; i < 3; i++) {
				sheet.autoSizeColumn(i);
			}
		}

		HashMap<String, String> hashmap = new HashMap<>();
		LocalDate date = LocalDate.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
		String fileName = "Threshold_Startups" + date.format(formatter) + ".xlsx";

		emailUtilV2.sendStartupAppExcelMail(workbook, emails, fileName, "AGING_STARTUPS", hashmap, "scst");
	}

}
