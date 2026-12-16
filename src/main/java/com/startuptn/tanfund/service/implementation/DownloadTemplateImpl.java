package com.startuptn.tanfund.service.implementation;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.repository.RolesRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.DownloadTemplate;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class DownloadTemplateImpl implements DownloadTemplate {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	UserRepository userRepository;

	private XSSFWorkbook workbook;
	private XSSFSheet sheet;

	@Autowired
	private RolesRepository userRoleRepository;

	public void downloadTemplate(HttpServletResponse response, long roleid) {
		try {

			response.setContentType("application/octet-stream");
			DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
			String currentDateTime = dateFormatter.format(new Date());

			String headerKey = "Content-Disposition";
			String statusString = "";

			String headerValue = "attachment; filename = Users" + statusString + "_" + currentDateTime + ".xlsx";

			response.setHeader(headerKey, headerValue);

			RolesModel rolesModel = userRoleRepository.findByIdAndActive(roleid, true);

			DownloadTemplateImpl generator = new DownloadTemplateImpl();
			generator.generateExcelFile(response, rolesModel.getRole());
		} catch (

		Exception e) {
			logger.error("Exception in Export DownloadTemplate  :: " + e.getMessage());
		}
	}

	public void generateExcelFile(HttpServletResponse response, String role) throws IOException {
		writeHeader(role);
		write();
		ServletOutputStream outputStream = response.getOutputStream();
		workbook.write(outputStream);
		workbook.close();
		outputStream.close();
	}

	private void writeHeader(String role) {
		sheet = workbook.createSheet("Users");
		Row row = sheet.createRow(0);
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
		/*
		 * style.setBottomBorderColor(IndexedColors.WHITE.getIndex());
		 * style.setTopBorderColor(IndexedColors.WHITE.getIndex());
		 * style.setLeftBorderColor(IndexedColors.WHITE.getIndex());
		 * style.setRightBorderColor(IndexedColors.WHITE.getIndex());
		 * style.setFillBackgroundColor(IndexedColors.BLACK.getIndex());
		 */

		style.setRightBorderColor(IndexedColors.BLACK.getIndex());
		style.setTopBorderColor(IndexedColors.BLACK.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		createCell(row, 0, "Name", style);
		createCell(row, 1, "Phone", style);
		createCell(row, 2, "Email", style);
		if (role.equalsIgnoreCase("JURY")) {
			createCell(row, 3, "LinkedIn", style);
		}
	}

	private void createCell(Row row, int columnCount, Object valueOfCell, CellStyle style) {
		sheet.autoSizeColumn(columnCount);
		Cell cell = row.createCell(columnCount);
		if (valueOfCell instanceof Integer) {
			cell.setCellValue((Integer) valueOfCell);
		} else if (valueOfCell instanceof Long) {
			cell.setCellValue((Long) valueOfCell);
		} else if (valueOfCell instanceof String) {
			cell.setCellValue((String) valueOfCell);
		} else if (valueOfCell instanceof UUID) {
			cell.setCellValue((String) valueOfCell);
		} else if (valueOfCell instanceof Double) {
			cell.setCellValue((Double) valueOfCell);
		} else {
			cell.setCellValue((Boolean) valueOfCell);
		}
		cell.setCellStyle(style);
	}

	private void write() {
		CellStyle style = workbook.createCellStyle();
		XSSFFont font = workbook.createFont();
		font.setFontHeight(10);
		style.setFont(font);
		style.setAlignment(HorizontalAlignment.CENTER);
		style.setBorderBottom(BorderStyle.THIN);
		style.setBorderTop(BorderStyle.THIN);
		style.setBorderLeft(BorderStyle.THIN);
		style.setBorderRight(BorderStyle.THIN);

	}

	public DownloadTemplateImpl() {
		workbook = new XSSFWorkbook();
	}

}
