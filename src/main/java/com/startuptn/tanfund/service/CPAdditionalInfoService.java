package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;

public interface CPAdditionalInfoService {

	ResponseEntity<ResponseDTO> partnerAdditionalInfoSave(StartupAdditionalInfoDTO startupsSaveDTO);

	ResponseEntity<AdditionalInfoListDTO> partnerAdditionalInfoHistory(AdditionalInfoListDTO additionalInfoListDTO);

	ResponseEntity<ResponseDTO> partnerAdditionalInfoResubmit(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<ResponseDTO> partnerAdditionalInfoStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);

	ResponseEntity<ResponseDTO> startupadditionalInfoSave(StartupAdditionalInfoDTO startupsSaveDTO);

	ResponseEntity<StartupAdditionalInfoDTO> startupAdditionalInfoGet(Long id);

	ResponseEntity<AdditionalInfoListDTO> startupadditionalInfoHistory(AdditionalInfoListDTO additionalInfoListDTO);

	ResponseEntity<StartupAdditionalInfoDTO> partnerAdditionalInfoGet(Long id);

	ResponseEntity<AdditionalInfoListDTO> scstAdminCpAdditionalInfoHistory(AdditionalInfoListDTO additionalInfoListDTO);

	ResponseEntity<ResponseDTO> partnerProposeActionSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO);


}
