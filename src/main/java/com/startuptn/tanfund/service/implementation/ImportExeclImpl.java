package com.startuptn.tanfund.service.implementation;

import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.UserDTO;
import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.service.ImportUsers;
import com.startuptn.tanfund.service.UserService;

@Service
public class ImportExeclImpl implements ImportUsers {

	@Autowired
	private UserService userService;

	public ResponseEntity<ResponseDTO> importUsers(MultipartFile file, RolesModel rolesModel) throws IOException {
		if (!file.isEmpty()) {
			@SuppressWarnings("resource")
			XSSFWorkbook workBook = new XSSFWorkbook(file.getInputStream());

			XSSFSheet sheet = workBook.getSheetAt(0);

			// looping through each row
			for (int rowIndex = 0; rowIndex <= getNumberOfNonEmptyCells(sheet, 0) - 1; rowIndex++) {
				UserDTO userDTO = new UserDTO();
				XSSFRow row = sheet.getRow(rowIndex);

				// skip the first row because it is a header row
				if (rowIndex == 0) {
					continue;
				}
				
				String name = (String) getValue(row.getCell(0));
				Double phone = (Double) getValue(row.getCell(1));
				String str = NumberToTextConverter.toText(phone);
				String email = (String) getValue(row.getCell(2));

				String linkedIn = null;
				if (rolesModel.getRole().equalsIgnoreCase("JURY")) {
					linkedIn = (String) getValue(row.getCell(3));
				}

				userDTO = UserDTO.builder().id(0).email(email).name(name).phone(str).roleId(rolesModel.getId())
						.linkedIn(linkedIn).build();
				userService.register(userDTO);

			}
		}
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	private Object getValue(Cell cell) {
		switch (cell.getCellType()) {
		case STRING:
			return cell.getStringCellValue();
		case NUMERIC:
			return cell.getNumericCellValue();
		case BOOLEAN:
			return cell.getBooleanCellValue();
		case ERROR:
			return cell.getErrorCellValue();
		case FORMULA:
			return cell.getCellFormula();
		case BLANK:
			return null;
		case _NONE:
			return null;
		default:
			break;
		}
		return null;
	}

	public static int getNumberOfNonEmptyCells(XSSFSheet sheet, int columnIndex) {
		int numOfNonEmptyCells = 0;
		for (int i = 0; i <= sheet.getLastRowNum(); i++) {
			XSSFRow row = sheet.getRow(i);
			if (row != null) {
				XSSFCell cell = row.getCell(columnIndex);
				if (cell != null && cell.getCellType() != CellType.BLANK) {
					numOfNonEmptyCells++;
				}
			}
		}
		return numOfNonEmptyCells;
	}

}
