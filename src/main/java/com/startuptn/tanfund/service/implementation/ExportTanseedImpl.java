package com.startuptn.tanfund.service.implementation;

import java.io.FileOutputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.dto.JuryRoundsDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.TanseedCurrentDetailsDTO;
import com.startuptn.tanfund.dto.TanseedNameListDTO;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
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
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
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
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.AesUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.EmailUtilV2;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class ExportTanseedImpl {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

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

	@Autowired
	private UserProfileRepository userProfileRepository;

	@Autowired
	private AWSUtil awsUtil;

	AesUtil util = new AesUtil(128, 1024);

	public void exportTanseed(List<StartupDTO> startupDTOList, HttpServletResponse response) {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("Name");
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
		createCell(row, 1, "Email", style, spreadsheet);
		createCell(row, 2, "Phone", style, spreadsheet);
		createCell(row, 3, "Sector", style, spreadsheet);
		createCell(row, 4, "City", style, spreadsheet);
		createCell(row, 5, "Fund", style, spreadsheet);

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

		if (startupDTOList != null && startupDTOList.size() > 0) {
			for (StartupDTO startupDTO : startupDTOList) {

				int columnCount = 0;
				Row row2 = spreadsheet.createRow(rowCount++);
				createCell(row2, columnCount++, "" + startupDTO.getStartupName(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getEmail(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getPhone(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getSector(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getCity(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getFund(), style2, spreadsheet);
			}
		}

		for (int i = 0; i < row.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
		String currentDateTime = dateFormatter.format(new Date());
		String headerKey = "Content-Disposition";
		String headerValue = "attachment; filename = TANSEED_Previous_" + currentDateTime + ".xlsx";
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

	private void createCell(Row row, int columnCount, Object valueOfCell, CellStyle style, XSSFSheet spreadsheet) {
		spreadsheet.autoSizeColumn(columnCount);
		Cell cell = row.createCell(columnCount);

		String val;
		if (valueOfCell == null) {
			val = "NA";
		} else {
			val = String.valueOf(valueOfCell).trim();
			if (val.isEmpty() || val.equalsIgnoreCase("null")) {
				val = "NA";
			}
		} 

		// ⚠️ Truncate if exceeds Excel cell limit
		if (val.length() > 32760) {
			val = val.substring(0, 32760) + "..."; 
		}

		cell.setCellValue(val);
		cell.setCellStyle(style);
	}

	public void exportTanseedEmail(List<StartupDTO> startupDTOList, List<String> email) {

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
		createCell(row, 1, "Email", style, spreadsheet);
		createCell(row, 2, "Phone", style, spreadsheet);
		createCell(row, 3, "Sector", style, spreadsheet);
		createCell(row, 4, "City", style, spreadsheet);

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

		if (startupDTOList != null && startupDTOList.size() > 0) {
			for (StartupDTO startupDTO : startupDTOList) {

				int columnCount = 0;
				Row row2 = spreadsheet.createRow(rowCount++);
				createCell(row2, columnCount++, "" + startupDTO.getStartupName(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getEmail(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getPhone(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getSector(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getCity(), style2, spreadsheet);

			}
		}

		for (int i = 0; i < row.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		emailUtil.sendExcelExportEmail("", "Tanseed_Pervious", workbook, email);
	}

	@Async
	public void exportTanseedStartups(List<StartupApplicationTanseedModel> startupApplicationTanseedModelList,
			List<String> emails, boolean associated) {
		if (!associated) {
			exportTanseedCurrentStartups(startupApplicationTanseedModelList, emails);
		} else {
			exportTanseedAssociatedStartups(startupApplicationTanseedModelList, emails);
		}
	}

	public void exportCurrentStartupTanseedEmail(List<TanseedCurrentDetailsDTO> startupDTOList, List<String> email) {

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
		createCell(row, 1, "Email", style, spreadsheet);
		createCell(row, 2, "Phone", style, spreadsheet);
		createCell(row, 3, "Sector", style, spreadsheet);
		createCell(row, 4, "City", style, spreadsheet);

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

		if (startupDTOList != null && startupDTOList.size() > 0) {
			for (TanseedCurrentDetailsDTO startupDTO : startupDTOList) {

				int columnCount = 0;
				Row row2 = spreadsheet.createRow(rowCount++);
				createCell(row2, columnCount++, "" + startupDTO.getName(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getEmail(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getPhone(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getSector(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getCity(), style2, spreadsheet);

			}
		}

		for (int i = 0; i < row.getLastCellNum(); i++)
			workbook.getSheetAt(0).autoSizeColumn(i);

		emailUtil.sendExcelExportEmail("", "Tanseed_Current_Startups", workbook, email);
	}

	public void exportTanseedStartupRound(List<StartupDTO> startupDTOList, HttpServletResponse response) {

		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet = workbook.createSheet("TANSEED Startups");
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
		createCell(row, 1, "Category", style, spreadsheet);
		createCell(row, 2, "Sector", style, spreadsheet);
		createCell(row, 3, "No. of Juries", style, spreadsheet);
		createCell(row, 4, "Rank", style, spreadsheet);
		createCell(row, 5, "Avg Score", style, spreadsheet);

		CellStyle style2 = workbook.createCellStyle();
		XSSFFont font2 = workbook.createFont();
		font2.setFontHeight(10);
		style2.setFont(font2);
		style2.setAlignment(HorizontalAlignment.CENTER);
		style2.setBorderBottom(BorderStyle.THIN);
		style2.setBorderTop(BorderStyle.THIN);
		style2.setBorderLeft(BorderStyle.THIN);
		style2.setBorderRight(BorderStyle.THIN);

		XSSFSheet spreadsheet1 = workbook.createSheet("Juries");
		Row row1 = spreadsheet1.createRow(0);

		CellStyle style1 = workbook.createCellStyle();
		XSSFFont font1 = workbook.createFont();
		font1.setBold(true);
		font1.setFontHeight(12);
		font1.setColor(IndexedColors.BLUE1.getIndex());
		style1.setFont(font1);
		style1.setAlignment(HorizontalAlignment.CENTER);
		style1.setBorderBottom(BorderStyle.THIN);
		style1.setBorderTop(BorderStyle.THIN);
		style1.setBorderLeft(BorderStyle.THIN);
		style1.setBorderRight(BorderStyle.THIN);
		style1.setBottomBorderColor(IndexedColors.BLACK.getIndex());
		style1.setLeftBorderColor(IndexedColors.BLACK.getIndex());
		style1.setRightBorderColor(IndexedColors.BLACK.getIndex());
		style1.setTopBorderColor(IndexedColors.BLACK.getIndex());

		createCell(row1, 0, "Startup Name", style1, spreadsheet1);
		createCell(row1, 1, "Juries", style1, spreadsheet1);
		createCell(row1, 2, "Name", style1, spreadsheet1);
		createCell(row1, 3, "Avg Score", style1, spreadsheet1);
		createCell(row1, 4, "Remarks", style1, spreadsheet1);
		createCell(row1, 5, "Recommended", style1, spreadsheet1);

		CellStyle style3 = workbook.createCellStyle();
		XSSFFont font3 = workbook.createFont();
		font3.setFontHeight(10);
		style3.setFont(font3);
		style3.setAlignment(HorizontalAlignment.CENTER);
		style3.setBorderBottom(BorderStyle.THIN);
		style3.setBorderTop(BorderStyle.THIN);
		style3.setBorderLeft(BorderStyle.THIN);
		style3.setBorderRight(BorderStyle.THIN);

		int rowCount = 1;
		int rowCount1 = 1;

		if (startupDTOList != null && startupDTOList.size() > 0) {
			for (StartupDTO startupDTO : startupDTOList) {

				int columnCount = 0;
				Row row2 = spreadsheet.createRow(rowCount++);
				createCell(row2, columnCount++, "" + startupDTO.getStartupName(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getCategory(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getSector(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getTotalJury(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getRank(), style2, spreadsheet);
				createCell(row2, columnCount++, "" + startupDTO.getScore(), style2, spreadsheet);

				if (startupDTO.getJury() != null && startupDTO.getJury().size() > 0) {
					String status = null;
					int juryCount = 0;
					for (JuryRoundsDTO juryRoundsDTO : startupDTO.getJury()) {

						if (juryRoundsDTO.getScore() > 0) {
							juryCount++;
							int columnCount1 = 0;
							Row row3 = spreadsheet1.createRow(rowCount1++);
							createCell(row3, columnCount1++, "" + startupDTO.getStartupName(), style3, spreadsheet1);
							createCell(row3, columnCount1++, "" + "Jury " + juryCount, style3, spreadsheet1);
							createCell(row3, columnCount1++, "" + juryRoundsDTO.getName(), style3, spreadsheet1);
							createCell(row3, columnCount1++, "" + juryRoundsDTO.getScore(), style3, spreadsheet1);
							createCell(row3, columnCount1++, "" + juryRoundsDTO.getRemarks(), style3, spreadsheet1);

							if (juryRoundsDTO.getStatus() == 1) {
								status = "Yes";
							} else if (juryRoundsDTO.getStatus() == 2) {
								status = "No";
							} else if (juryRoundsDTO.getStatus() == 3) {
								status = "May be";
							} else if (juryRoundsDTO.getStatus() == 4) {
								status = "Can't Review";
							} else {
								status = "NA";
							}
							createCell(row3, columnCount1++, "" + status, style3, spreadsheet1);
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
		String headerValue = "attachment; filename = TANSEED_Startups_" + currentDateTime + ".xlsx";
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
	private void exportTanseedCurrentStartups(List<StartupApplicationTanseedModel> startupApplicationTanseedModelList,
			List<String> emails) {
		XSSFWorkbook workbook = new XSSFWorkbook();
		XSSFSheet spreadsheet2 = workbook.createSheet("Application Form");
		Row row2 = spreadsheet2.createRow(0);
		XSSFSheet spreadsheet3 = workbook.createSheet("Previous Fundraising History");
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

		createCell(row2, 0, "Application No", style, spreadsheet2);
		createCell(row2, 1, "Startup Name", style, spreadsheet2);
		createCell(row2, 2, "Phone", style, spreadsheet2);
		createCell(row2, 3, "Email", style, spreadsheet2);
		createCell(row2, 4, "Company Incorporation Date", style, spreadsheet2);
		createCell(row2, 5, "Legal Entity", style, spreadsheet2);
		createCell(row2, 6, "Current Growth Stage of Startup", style, spreadsheet2);
		createCell(row2, 7, "Sector", style, spreadsheet2);
		createCell(row2, 8, "Startup Description", style, spreadsheet2);
		createCell(row2, 9, "Problem statement Brief", style, spreadsheet2);
		createCell(row2, 10, "Proposed solution Brief", style, spreadsheet2);
		createCell(row2, 11, "Incorporation Certificate Link", style, spreadsheet2);
		createCell(row2, 12, "Website", style, spreadsheet2);
		createCell(row2, 13, "LinkedIn", style, spreadsheet2);
		createCell(row2, 14, "Startup Logo Link", style, spreadsheet2);
		createCell(row2, 15, "City", style, spreadsheet2);
		createCell(row2, 16, "State", style, spreadsheet2);
		createCell(row2, 17, "Country", style, spreadsheet2);
		createCell(row2, 18, "Expected Valuation", style, spreadsheet2);
		createCell(row2, 19, "Preferred Investor Type", style, spreadsheet2);
		createCell(row2, 20, "Desired Funding Amount", style, spreadsheet2);
		createCell(row2, 21, "Preferred Funding Instrument", style, spreadsheet2);
		createCell(row2, 22, "Revenue Stage", style, spreadsheet2);
		createCell(row2, 23, "Annual Revenue", style, spreadsheet2);
		createCell(row2, 24, "Monthly Burn Rate", style, spreadsheet2);
		createCell(row2, 25, "Total Funds Raised till Date", style, spreadsheet2);
		createCell(row2, 26, "Currently Incubated?", style, spreadsheet2);
		createCell(row2, 27, "If Yes Incubation Center Name", style, spreadsheet2);
		createCell(row2, 28, "Receiving support?", style, spreadsheet2);
		createCell(row2, 29, "About the Startup", style, spreadsheet2);
		createCell(row2, 30, "Do you Own Patents", style, spreadsheet2);
		createCell(row2, 31, "Technology Stack", style, spreadsheet2);
		createCell(row2, 32, "Market Analysis", style, spreadsheet2);
		createCell(row2, 33, "Business Model", style, spreadsheet2);
		createCell(row2, 34, "Revenue Generation Model", style, spreadsheet2);
		createCell(row2, 35, "Go To Market Strategy", style, spreadsheet2);
		createCell(row2, 36, "No of Customers", style, spreadsheet2);
		createCell(row2, 37, "Growth Rate", style, spreadsheet2);
		createCell(row2, 38, "Major Achievements", style, spreadsheet2);
		createCell(row2, 39, "Testimonial", style, spreadsheet2);
		createCell(row2, 40, "Previous Funding Rounds", style, spreadsheet2);
		createCell(row2, 41, "Startup Category", style, spreadsheet2);
		createCell(row2, 42, "DPIIT Reg Number", style, spreadsheet2);

		// Previous Fundraised History
		createCell(row3, 0, "Application No", style, spreadsheet3);
		createCell(row3, 1, "Startup Name", style, spreadsheet3);
		createCell(row3, 2, "Fund Raised", style, spreadsheet3);
		createCell(row3, 3, "Organization Name", style, spreadsheet3);
		createCell(row3, 4, "Instrument Type", style, spreadsheet3);

		// Funding Programs
		createCell(row4, 0, "Application No", style, spreadsheet4);
		createCell(row4, 1, "Startup Name", style, spreadsheet4);
		createCell(row4, 2, "Type", style, spreadsheet4);
		createCell(row4, 3, "Partner", style, spreadsheet4);
		createCell(row4, 4, "Program", style, spreadsheet4);

		// Founders
		createCell(row5, 0, "Application No", style, spreadsheet5);
		createCell(row5, 1, "Startup Name", style, spreadsheet5);
		createCell(row5, 2, "Founder Name", style, spreadsheet5);
		createCell(row5, 3, "LinkedIn", style, spreadsheet5);
		createCell(row5, 4, "Brief", style, spreadsheet5);

		// Advisories / Mentors
		createCell(row6, 0, "Application No", style, spreadsheet6);
		createCell(row6, 1, "Startup Name", style, spreadsheet6);
		createCell(row6, 2, "Advisory or Mentor Name", style, spreadsheet6);
		createCell(row6, 3, "Advisory or Mentor LinkedIn", style, spreadsheet6);

		// Organizational Support
		createCell(row7, 0, "Application No", style, spreadsheet7);
		createCell(row7, 1, "Startup Name", style, spreadsheet7);
		createCell(row7, 2, "Organization Name", style, spreadsheet7);
		createCell(row7, 3, "Nature of Support", style, spreadsheet7);

		// Product Details
		createCell(row8, 0, "Application No", style, spreadsheet8);
		createCell(row8, 1, "Startup Name", style, spreadsheet8);
		createCell(row8, 2, "Product Name", style, spreadsheet8);
		createCell(row8, 3, "Product Link", style, spreadsheet8);
		createCell(row8, 4, "Product Road Map", style, spreadsheet8);
		createCell(row8, 5, "Product Image", style, spreadsheet8);

		// Tractions Details
		createCell(row9, 0, "Application No", style, spreadsheet9);
		createCell(row9, 1, "Startup Name", style, spreadsheet9);
		createCell(row9, 2, "Tractions Type", style, spreadsheet9);
		createCell(row9, 3, "Tractions Value", style, spreadsheet9);

		// Funding Purpose Details
		createCell(row10, 0, "Application No", style, spreadsheet10);
		createCell(row10, 1, "Startup Name", style, spreadsheet10);
		createCell(row10, 2, "Funding Purpose", style, spreadsheet10);
		createCell(row10, 3, "Fund Amount", style, spreadsheet10);

		// Uploaded Documents
		createCell(row11, 0, "Application No", style, spreadsheet11);
		createCell(row11, 1, "Startup Name", style, spreadsheet11);
		createCell(row11, 2, "PitchDeck (Startup Presentation)", style, spreadsheet11);
		createCell(row11, 3, "Financial Projections", style, spreadsheet11);
		createCell(row11, 4, "Customer and User Data", style, spreadsheet11);
		createCell(row11, 5, "Market Analysis or Reports", style, spreadsheet11);
		createCell(row11, 6, "Any other Supporting Documentation", style, spreadsheet11);
		createCell(row11, 7, "Elevator Pitch of Startup", style, spreadsheet11);
		createCell(row11, 8, "Video Pitch/Product Demo", style, spreadsheet11);

		CellStyle style2 = workbook.createCellStyle();
		XSSFFont font2 = workbook.createFont();
		font2.setFontHeight(10);
		style2.setFont(font2);
		style2.setAlignment(HorizontalAlignment.CENTER);
		style2.setBorderBottom(BorderStyle.THIN);
		style2.setBorderTop(BorderStyle.THIN);
		style2.setBorderLeft(BorderStyle.THIN);
		style2.setBorderRight(BorderStyle.THIN);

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
		for (StartupApplicationTanseedModel startupApplicationTanseedModel : startupApplicationTanseedModelList) {
			UserModel userModel = userRepository.findByIdAndActive(startupApplicationTanseedModel.getUserid(), true);
			int columnCount2 = 0;
			StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
					.findByUseridAndActive(userModel.getId(), true);
			if (startupApplicationModel != null) {
				Row row22 = spreadsheet2.createRow(rowCount2++);
				createCell(row22, columnCount2++, "" + startupApplicationTanseedModel.getApplicationno(), style2,
						spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getName(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getPhone(), style2, spreadsheet2);
				createCell(row22, columnCount2++, "" + userModel.getEmail(), style2, spreadsheet2);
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
					createCell(row22, columnCount2++,
							"" + startupApplicationModel.getCurrentlyincubated() == "true" ? "Yes" : "No", style2,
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
				if (startupApplicationModel.getIntellectualprops() != null
						&& startupApplicationModel.getIntellectualprops() == true) {
					createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
				} else {
					createCell(row22, columnCount2++, "No", style2, spreadsheet2);
				}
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
						createCell(row33, columnCount3++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet3);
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
						createCell(row44, columnCount4++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet4);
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
						createCell(row55, columnCount5++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet5);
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
						createCell(row66, columnCount6++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet6);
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
						createCell(row77, columnCount7++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet7);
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
						createCell(row88, columnCount8++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet8);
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
						createCell(row99, columnCount9++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet9);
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
						createCell(row100, columnCount10++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet10);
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
				createCell(row111, columnCount11++, "" + startupApplicationTanseedModel.getApplicationno(), style2,
						spreadsheet11);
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
		emailUtilV2.sendStartupAppExcelMailV2(workbook, emails, "Current_Startups", "EXPORT_TANSEED_STARTUPS", null,
				"tanseed");
	}

	@Async
	private void exportTanseedAssociatedStartups(
			List<StartupApplicationTanseedModel> startupApplicationTanseedModelList, List<String> emails) {

		List<UserProfileModel> userProfileList = userProfileRepository
				.findByOrganizationtypeContainsIgnoreCase("StartupTN TANSEED");
		HashMap<XSSFWorkbook, String> workbookList = new HashMap<XSSFWorkbook, String>();

		for (UserProfileModel userProfileModel : userProfileList) {
			UserModel userModel1 = userRepository.findByIdAndRoleidAndActive(userProfileModel.getUserid(), 5, true);

			XSSFWorkbook workbook = new XSSFWorkbook();
			XSSFSheet spreadsheet2 = workbook.createSheet("Application Form");
			Row row2 = spreadsheet2.createRow(0);
			XSSFSheet spreadsheet3 = workbook.createSheet("Previous Fundraising History");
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

			createCell(row2, 0, "Application No", style, spreadsheet2);
			createCell(row2, 1, "Startup Name", style, spreadsheet2);
			createCell(row2, 2, "Phone", style, spreadsheet2);
			createCell(row2, 3, "Email", style, spreadsheet2);
			createCell(row2, 4, "Company Incorporation Date", style, spreadsheet2);
			createCell(row2, 5, "Legal Entity", style, spreadsheet2);
			createCell(row2, 6, "Current Growth Stage of Startup", style, spreadsheet2);
			createCell(row2, 7, "Sector", style, spreadsheet2);
			createCell(row2, 8, "Startup Description", style, spreadsheet2);
			createCell(row2, 9, "Problem statement Brief", style, spreadsheet2);
			createCell(row2, 10, "Proposed solution Brief", style, spreadsheet2);
			createCell(row2, 11, "Incorporation Certificate Link", style, spreadsheet2);
			createCell(row2, 12, "Website", style, spreadsheet2);
			createCell(row2, 13, "LinkedIn", style, spreadsheet2);
			createCell(row2, 14, "Startup Logo Link", style, spreadsheet2);
			createCell(row2, 15, "City", style, spreadsheet2);
			createCell(row2, 16, "State", style, spreadsheet2);
			createCell(row2, 17, "Country", style, spreadsheet2);
			createCell(row2, 18, "Expected Valuation", style, spreadsheet2);
			createCell(row2, 19, "Preferred Investor Type", style, spreadsheet2);
			createCell(row2, 20, "Desired Funding Amount", style, spreadsheet2);
			createCell(row2, 21, "Preferred Funding Instrument", style, spreadsheet2);
			createCell(row2, 22, "Revenue Stage", style, spreadsheet2);
			createCell(row2, 23, "Annual Revenue", style, spreadsheet2);
			createCell(row2, 24, "Monthly Burn Rate", style, spreadsheet2);
			createCell(row2, 25, "Total Funds Raised till Date", style, spreadsheet2);
			createCell(row2, 26, "Currently Incubated?", style, spreadsheet2);
			createCell(row2, 27, "If Yes Incubation Center Name", style, spreadsheet2);
			createCell(row2, 28, "Receiving support?", style, spreadsheet2);
			createCell(row2, 29, "About the Startup", style, spreadsheet2);
			createCell(row2, 30, "Do you Own Patents", style, spreadsheet2);
			createCell(row2, 31, "Technology Stack", style, spreadsheet2);
			createCell(row2, 32, "Market Analysis", style, spreadsheet2);
			createCell(row2, 33, "Business Model", style, spreadsheet2);
			createCell(row2, 34, "Revenue Generation Model", style, spreadsheet2);
			createCell(row2, 35, "Go To Market Strategy", style, spreadsheet2);
			createCell(row2, 36, "No of Customers", style, spreadsheet2);
			createCell(row2, 37, "Growth Rate", style, spreadsheet2);
			createCell(row2, 38, "Major Achievements", style, spreadsheet2);
			createCell(row2, 39, "Testimonial", style, spreadsheet2);
			createCell(row2, 40, "Previous Funding Rounds", style, spreadsheet2);
			createCell(row2, 41, "Startup Category", style, spreadsheet2);
			createCell(row2, 42, "DPIIT Reg Number", style, spreadsheet2);

			// Previous Fundraised History
			createCell(row3, 0, "Application No", style, spreadsheet3);
			createCell(row3, 1, "Startup Name", style, spreadsheet3);
			createCell(row3, 2, "Fund Raised", style, spreadsheet3);
			createCell(row3, 3, "Organization Name", style, spreadsheet3);
			createCell(row3, 4, "Instrument Type", style, spreadsheet3);

			// Funding Programs
			createCell(row4, 0, "Application No", style, spreadsheet4);
			createCell(row4, 1, "Startup Name", style, spreadsheet4);
			createCell(row4, 2, "Type", style, spreadsheet4);
			createCell(row4, 3, "Partner", style, spreadsheet4);
			createCell(row4, 4, "Program", style, spreadsheet4);

			// Founders
			createCell(row5, 0, "Application No", style, spreadsheet5);
			createCell(row5, 1, "Startup Name", style, spreadsheet5);
			createCell(row5, 2, "Founder Name", style, spreadsheet5);
			createCell(row5, 3, "LinkedIn", style, spreadsheet5);
			createCell(row5, 4, "Brief", style, spreadsheet5);

			// Advisories / Mentors
			createCell(row6, 0, "Application No", style, spreadsheet6);
			createCell(row6, 1, "Startup Name", style, spreadsheet6);
			createCell(row6, 2, "Advisory or Mentor Name", style, spreadsheet6);
			createCell(row6, 3, "Advisory or Mentor LinkedIn", style, spreadsheet6);

			// Organizational Support
			createCell(row7, 0, "Application No", style, spreadsheet7);
			createCell(row7, 1, "Startup Name", style, spreadsheet7);
			createCell(row7, 2, "Organization Name", style, spreadsheet7);
			createCell(row7, 3, "Nature of Support", style, spreadsheet7);

			// Product Details
			createCell(row8, 0, "Application No", style, spreadsheet8);
			createCell(row8, 1, "Startup Name", style, spreadsheet8);
			createCell(row8, 2, "Product Name", style, spreadsheet8);
			createCell(row8, 3, "Product Link", style, spreadsheet8);
			createCell(row8, 4, "Product Road Map", style, spreadsheet8);
			createCell(row8, 5, "Product Image", style, spreadsheet8);

			// Tractions Details
			createCell(row9, 0, "Application No", style, spreadsheet9);
			createCell(row9, 1, "Startup Name", style, spreadsheet9);
			createCell(row9, 2, "Tractions Type", style, spreadsheet9);
			createCell(row9, 3, "Tractions Value", style, spreadsheet9);

			// Funding Purpose Details
			createCell(row10, 0, "Application No", style, spreadsheet10);
			createCell(row10, 1, "Startup Name", style, spreadsheet10);
			createCell(row10, 2, "Funding Purpose", style, spreadsheet10);
			createCell(row10, 3, "Fund Amount", style, spreadsheet10);

			// Uploaded Documents
			createCell(row11, 0, "Application No", style, spreadsheet11);
			createCell(row11, 1, "Startup Name", style, spreadsheet11);
			createCell(row11, 2, "PitchDeck (Startup Presentation)", style, spreadsheet11);
			createCell(row11, 3, "Financial Projections", style, spreadsheet11);
			createCell(row11, 4, "Customer and User Data", style, spreadsheet11);
			createCell(row11, 5, "Market Analysis or Reports", style, spreadsheet11);
			createCell(row11, 6, "Any other Supporting Documentation", style, spreadsheet11);
			createCell(row11, 7, "Elevator Pitch of Startup", style, spreadsheet11);
			createCell(row11, 8, "Video Pitch/Product Demo", style, spreadsheet11);

			CellStyle style2 = workbook.createCellStyle();
			XSSFFont font2 = workbook.createFont();
			font2.setFontHeight(10);
			style2.setFont(font2);
			style2.setAlignment(HorizontalAlignment.CENTER);
			style2.setBorderBottom(BorderStyle.THIN);
			style2.setBorderTop(BorderStyle.THIN);
			style2.setBorderLeft(BorderStyle.THIN);
			style2.setBorderRight(BorderStyle.THIN);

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
			for (StartupApplicationTanseedModel startupApplicationTanseedModel : startupApplicationTanseedModelList) {

				StartupPartnerModel partner = startupPartnerRepository.findByStartupidAndFundContainsAndActive(
						startupApplicationTanseedModel.getUserid(), "tanseed", true);
				if (partner != null && partner.getPartnerorinvestorid() == userProfileModel.getUserid()) {
					UserModel userModel = userRepository.findByIdAndActive(startupApplicationTanseedModel.getUserid(),
							true);

					int columnCount2 = 0;
					StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
							.findByUseridAndActive(userModel.getId(), true);
					if (startupApplicationModel != null) {
						Row row22 = spreadsheet2.createRow(rowCount2++);
						createCell(row22, columnCount2++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + userModel.getName(), style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + userModel.getPhone(), style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + userModel.getEmail(), style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getIncorporateddate(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getEntitytype(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getStartupstage(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getSector(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefstartupdescription(),
								style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproblemstatement(),
								style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getBriefproposedsolution(),
								style2, spreadsheet2);

						if (startupApplicationModel.getIncorpcertificatename() != null
								&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

							String fileName = startupApplicationModel.getIncorpcertificatename();

							String incorpCertificateName = awsUtil.getpreSignedFile(5, fileName);
							createCell(row22, columnCount2++, "" + incorpCertificateName, style2, spreadsheet2);
						} else {
							createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
						}

						createCell(row22, columnCount2++, "" + startupApplicationModel.getWebsite(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getLinkedin(), style2,
								spreadsheet2);

						if (startupApplicationModel.getStartuplogoname() != null
								&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
							String fileName = startupApplicationModel.getStartuplogoname();
							String startuplogoName = awsUtil.getpreSignedFile(5, fileName);
							createCell(row22, columnCount2++, "" + startuplogoName, style2, spreadsheet2);
						} else {
							createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
						}

						createCell(row22, columnCount2++, "" + startupApplicationModel.getCity(), style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getState(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getCountry(), style2,
								spreadsheet2);

						createCell(row22, columnCount2++, "" + startupApplicationModel.getTentativevaluation(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getPrefinvestortype(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestticketsize(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getInvestmentinstrumenttype(),
								style2, spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenustage(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getAnnualrevenue(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getMonthlyburnrate(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getTotalfundsraised(), style2,
								spreadsheet2);
						if (startupApplicationModel.getCurrentlyincubated() != null) {
							createCell(row22, columnCount2++, "" + startupApplicationModel.getCurrentlyincubated(),
									style2, spreadsheet2);
						} else {
							createCell(row22, columnCount2++, "NA", style2, spreadsheet2);
						}
						createCell(row22, columnCount2++, "" + startupApplicationModel.getIncubationcentername(),
								style2, spreadsheet2);
						if (startupApplicationModel.getReceivingsupport() != null
								&& startupApplicationModel.getReceivingsupport() == true) {
							createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
						} else {
							createCell(row22, columnCount2++, "No", style2, spreadsheet2);
						}

						createCell(row22, columnCount2++, "" + startupApplicationModel.getAbout(), style2,
								spreadsheet2);
						if (startupApplicationModel.getIntellectualprops() != null
								&& startupApplicationModel.getIntellectualprops() == true) {
							createCell(row22, columnCount2++, "Yes", style2, spreadsheet2);
						} else {
							createCell(row22, columnCount2++, "No", style2, spreadsheet2);
						}
						createCell(row22, columnCount2++, "" + startupApplicationModel.getTechnologystack(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketanalysis(), style2,
								spreadsheet2);

						createCell(row22, columnCount2++, "" + startupApplicationModel.getBusinessmodel(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getRevenuegenerationmodel(),
								style2, spreadsheet2);
						if (startupApplicationModel.getMarketingstrategy() != null
								&& startupApplicationModel.getMarketingstrategy().length() > 32500) {
							createCell(row22, columnCount2++, "" + String
									.valueOf(startupApplicationModel.getMarketingstrategy()).substring(0, 32500),
									style2, spreadsheet2);
						} else {
							createCell(row22, columnCount2++, "" + startupApplicationModel.getMarketingstrategy(),
									style2, spreadsheet2);
						}

						createCell(row22, columnCount2++, "" + startupApplicationModel.getNoofcustomers(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getGrowthrate(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getMajorachievements(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getTestimonial(), style2,
								spreadsheet2);
						createCell(row22, columnCount2++, "" + startupApplicationModel.getPreviousfundingrounds(),
								style2, spreadsheet2);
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
								createCell(row33, columnCount3++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet3);
								createCell(row33, columnCount3++, "" + userModel.getName(), style2, spreadsheet3);
								createCell(row33, columnCount3++, "" + startupFundHistoryModel.getFundraised(), style2,
										spreadsheet3);
								createCell(row33, columnCount3++, "" + startupFundHistoryModel.getOrganisationname(),
										style2, spreadsheet3);
								createCell(row33, columnCount3++, "" + startupFundHistoryModel.getInstrumenttype(),
										style2, spreadsheet3);
							}
						}

						// Funding Programs
						List<StartupFundingProgramsTanseedModel> startupFundingProgramsList = startupFundingProgramsTanseedRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupFundingProgramsList != null && startupFundingProgramsList.size() > 0) {
							for (StartupFundingProgramsTanseedModel startupFundingPrograms : startupFundingProgramsList) {
								Row row44 = spreadsheet4.createRow(rowCount4++);
								int columnCount4 = 0;
								createCell(row44, columnCount4++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet4);
								createCell(row44, columnCount4++, "" + userModel.getName(), style2, spreadsheet4);
								createCell(row44, columnCount4++, "" + startupFundingPrograms.getType(), style2,
										spreadsheet4);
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
								createCell(row55, columnCount5++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet5);
								createCell(row55, columnCount5++, "" + userModel.getName(), style2, spreadsheet5);
								createCell(row55, columnCount5++, "" + startupFoundersModel.getName(), style2,
										spreadsheet5);
								createCell(row55, columnCount5++, "" + startupFoundersModel.getLinkedin(), style2,
										spreadsheet5);
								createCell(row55, columnCount5++, "" + startupFoundersModel.getBrief(), style2,
										spreadsheet5);
							}
						}

						// Advisories / Mentors
						List<StartupAdvisoriesTanseedModel> startupAdvisoriesModelList = startupAdvisoriesTanseedRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupAdvisoriesModelList != null && startupAdvisoriesModelList.size() > 0) {
							for (StartupAdvisoriesTanseedModel startupAdvisoriesModel : startupAdvisoriesModelList) {
								Row row66 = spreadsheet6.createRow(rowCount6++);
								int columnCount6 = 0;
								createCell(row66, columnCount6++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet6);
								createCell(row66, columnCount6++, "" + userModel.getName(), style2, spreadsheet6);
								createCell(row66, columnCount6++, "" + startupAdvisoriesModel.getName(), style2,
										spreadsheet6);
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
								createCell(row77, columnCount7++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet7);
								createCell(row77, columnCount7++, "" + userModel.getName(), style2, spreadsheet7);
								createCell(row77, columnCount7++,
										"" + startupOrganizationalSupportModel.getOrganisationname(), style2,
										spreadsheet7);
								createCell(row77, columnCount7++,
										"" + startupOrganizationalSupportModel.getNatureofsupport(), style2,
										spreadsheet7);
							}
						}

						// Product Details
						List<StartupProductsTanseedModel> startupProductsModelList = startupProductsTanseedRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupProductsModelList != null && startupProductsModelList.size() > 0) {
							for (StartupProductsTanseedModel startupProductsModel : startupProductsModelList) {
								Row row88 = spreadsheet8.createRow(rowCount8++);
								int columnCount8 = 0;
								createCell(row88, columnCount8++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet8);
								createCell(row88, columnCount8++, "" + userModel.getName(), style2, spreadsheet8);
								createCell(row88, columnCount8++, "" + startupProductsModel.getName(), style2,
										spreadsheet8);
								createCell(row88, columnCount8++, "" + startupProductsModel.getLink(), style2,
										spreadsheet8);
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
								createCell(row99, columnCount9++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet9);
								createCell(row99, columnCount9++, "" + userModel.getName(), style2, spreadsheet9);
								createCell(row99, columnCount9++, "" + startupTractionsModel.getType(), style2,
										spreadsheet9);
								createCell(row99, columnCount9++, "" + startupTractionsModel.getName(), style2,
										spreadsheet9);
							}
						}

						// Funding Purpose Details
						List<StartupFundDetailsTanseedModel> startupFundDetailsList = startupFundDetailsTanseedRepository
								.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
						if (startupFundDetailsList != null && startupFundDetailsList.size() > 0) {
							for (StartupFundDetailsTanseedModel startupFundDetailsModel : startupFundDetailsList) {
								Row row100 = spreadsheet10.createRow(rowCount10++);
								int columnCount10 = 0;
								createCell(row100, columnCount10++,
										"" + startupApplicationTanseedModel.getApplicationno(), style2, spreadsheet10);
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
						createCell(row111, columnCount11++, "" + startupApplicationTanseedModel.getApplicationno(),
								style2, spreadsheet11);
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
					// Export workbook to file system or response stream
					String fileName = userModel1.getName().replaceAll("\\s+", "_") + "_Tanseed.xlsx";
					workbookList.put(workbook, fileName);
				}

			}

		}

		logger.info("exportStartupsEmail :: Model Complete");
		emailUtilV2.sendMultipleStartupExcelMail(workbookList, emails, "EXPORT_TANSEED_STARTUPS", null, "tanseed");
	}

}