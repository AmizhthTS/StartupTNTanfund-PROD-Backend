package com.startuptn.tanfund.service;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.RolesModel;

public interface ImportUsers {

	ResponseEntity<ResponseDTO> importUsers(MultipartFile file, RolesModel rolesModel) throws IOException;

}
