package com.startuptn.tanfund.service.implementation;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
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
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.util.EmailUtil;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@Service
@EnableAsync
public class ExportInvestorsImpl {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	UserRepository userRepository;

	@Autowired
	EmailUtil emailUtil;

	public void exportInvestors(List<UserModel> userModelList, HttpServletResponse response) {
		try {
			XSSFWorkbook workbook = new XSSFWorkbook();
			XSSFSheet spreadsheet = workbook.createSheet("Investors");
			Row row = spreadsheet.createRow(0);
			CellStyle style = workbook.createCellStyle();
			XSSFFont font = workbook.createFont();
			font.setBold(true);
			font.setFontHeight(12);
			font.setColor(IndexedColors.BLUE.getIndex());
			style.setFont(font);
			style.setAlignment(HorizontalAlignment.CENTER);
			style.setBorderBottom(BorderStyle.THIN);
			style.setBorderTop(BorderStyle.THIN);
			style.setBorderLeft(BorderStyle.THIN);
			style.setBorderRight(BorderStyle.THIN);
			style.setRightBorderColor(IndexedColors.BLACK.getIndex());
			style.setTopBorderColor(IndexedColors.BLACK.getIndex());
			// style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			createCell(row, 0, "Name", style, spreadsheet);
			createCell(row, 1, "Phone", style, spreadsheet);
			createCell(row, 2, "Email", style, spreadsheet);
			createCell(row, 3, "UserName", style, spreadsheet);

			int rowCount = 1;
			style = workbook.createCellStyle();
			font = workbook.createFont();
			font.setFontHeight(10);
			style.setFont(font);
			style.setAlignment(HorizontalAlignment.CENTER);
			style.setBorderBottom(BorderStyle.THIN);
			style.setBorderTop(BorderStyle.THIN);
			style.setBorderLeft(BorderStyle.THIN);
			style.setBorderRight(BorderStyle.THIN);

			for (UserModel record : userModelList) {
				row = spreadsheet.createRow(rowCount++);
				int columnCount = 0;
				createCell(row, columnCount++, (String) record.getName(), style, spreadsheet);
				createCell(row, columnCount++, (String) record.getPhone(), style, spreadsheet);
				createCell(row, columnCount++, (String) record.getEmail(), style, spreadsheet);
				createCell(row, columnCount++, (String) record.getUsername(), style, spreadsheet);

			}

			// response.setContentType("application/octet-stream");
			DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
			String currentDateTime = dateFormatter.format(new Date());
			String headerKey = "Content-Disposition";
			String headerValue = "attachment; filename = TANFUND_Investors_" + currentDateTime + ".xlsx";
			response.setHeader(headerKey, headerValue);

			ServletOutputStream outputStream = response.getOutputStream();
			workbook.write(outputStream);
			workbook.close();
			outputStream.close();
		} catch (Exception e) {
			logger.error("Exception in Export Investor Data :: " + e.getMessage());
		}
	}
	
	@Async
	public void exportInvestorsEmail(List<UserModel> userModelList, List<String> email) {

		XSSFWorkbook workbook = new XSSFWorkbook();
		try {
			XSSFSheet spreadsheet = workbook.createSheet("Investors");
			Row row = spreadsheet.createRow(0);
			CellStyle style = workbook.createCellStyle();
			XSSFFont font = workbook.createFont();
			font.setBold(true);
			font.setFontHeight(12);
			font.setColor(IndexedColors.BLUE.getIndex());
			style.setFont(font);
			style.setAlignment(HorizontalAlignment.CENTER);
			style.setBorderBottom(BorderStyle.THIN);
			style.setBorderTop(BorderStyle.THIN);
			style.setBorderLeft(BorderStyle.THIN);
			style.setBorderRight(BorderStyle.THIN);
			style.setRightBorderColor(IndexedColors.BLACK.getIndex());
			style.setTopBorderColor(IndexedColors.BLACK.getIndex());
			// style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
			createCell(row, 0, "Name", style, spreadsheet);
			createCell(row, 1, "Phone", style, spreadsheet);
			createCell(row, 2, "Email", style, spreadsheet);
			createCell(row, 3, "UserName", style, spreadsheet);

			int rowCount = 1;
			style = workbook.createCellStyle();
			font = workbook.createFont();
			font.setFontHeight(10);
			style.setFont(font);
			style.setAlignment(HorizontalAlignment.CENTER);
			style.setBorderBottom(BorderStyle.THIN);
			style.setBorderTop(BorderStyle.THIN);
			style.setBorderLeft(BorderStyle.THIN);
			style.setBorderRight(BorderStyle.THIN);

			for (UserModel record : userModelList) {
				row = spreadsheet.createRow(rowCount++);
				int columnCount = 0;
				createCell(row, columnCount++, (String) record.getName(), style, spreadsheet);
				createCell(row, columnCount++, (String) record.getPhone(), style, spreadsheet);
				createCell(row, columnCount++, (String) record.getEmail(), style, spreadsheet);
				createCell(row, columnCount++, (String) record.getUsername(), style, spreadsheet);

			}

		} catch (Exception e) {
			logger.error("Exception in Export Investor Data :: " + e.getMessage());
		}
		emailUtil.sendExcelExportEmail("", "Investors", workbook, email);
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

}
