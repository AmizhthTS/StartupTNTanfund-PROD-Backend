package com.startuptn.tanfund.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.startuptn.tanfund.service.ImportUsers;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.RolesModel;
import com.startuptn.tanfund.repository.RolesRepository;

@RestController
@RequestMapping(value = "/import")
public class ImportExcelController {

	@Autowired
	private ImportUsers importUsers;

	@Autowired
	private RolesRepository userRoleRepository;

	@PostMapping(value = "/partner")
	public ResponseEntity<ResponseDTO> importPartner(@RequestParam("file") MultipartFile file) throws IOException {
		RolesModel rolesModel = userRoleRepository.findByRoleEqualsIgnoreCaseAndActive("PARTNER", true);
		return importUsers.importUsers(file, rolesModel);
	}

	@PostMapping(value = "/investor")
	public ResponseEntity<ResponseDTO> importInvestor(@RequestParam("file") MultipartFile file) throws IOException {
		RolesModel rolesModel = userRoleRepository.findByRoleEqualsIgnoreCaseAndActive("INVESTOR", true);
		return importUsers.importUsers(file, rolesModel);
	}
	
	@PostMapping(value = "/jury")
	public ResponseEntity<ResponseDTO> importJury(@RequestParam("file") MultipartFile file) throws IOException {
		RolesModel rolesModel = userRoleRepository.findByRoleEqualsIgnoreCaseAndActive("JURY", true);
		return importUsers.importUsers(file, rolesModel);
	}

}
