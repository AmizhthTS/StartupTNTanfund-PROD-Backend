package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.AdditionalInfoDTO;
import com.startuptn.tanfund.dto.AdditionalInfoListDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.entitymodel.CPAdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.CPAdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryDetailsRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.CPAdditionalInfoService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.EmailUtil;
import com.startuptn.tanfund.util.EmailUtilV2;

@Service
public class CPAdditionalInfoServiceImpl implements CPAdditionalInfoService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CPAdditionalInforHistoryRepository additionalInforHistoryRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private StartupStatusHistoryDetailsRepository startupStatusHistoryDetailsRepository;

	public ResponseEntity<ResponseDTO> partnerAdditionalInfoSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		CPAdditionalInfoHistoryModel additionalInfoHistoryModel = CPAdditionalInfoHistoryModel.builder()
				.userid(startupAdditionalInfoDTO.getUserId()).startupid(startupAdditionalInfoDTO.getStartupId())
				.createdby(jwtTokenUtil.getUserName()).diligencearea(startupAdditionalInfoDTO.getDiligenceArea())
				.risk(startupAdditionalInfoDTO.getRisk()).impact(startupAdditionalInfoDTO.getImpact())
				.observations(startupAdditionalInfoDTO.getObservations()).active(true).createdtime(ZonedDateTime.now())
				.build();

		additionalInfoHistoryModel.setClarification(startupAdditionalInfoDTO.getClarification() + "#"
				+ (additionalInfoHistoryModel.getClarification() != null
						&& !additionalInfoHistoryModel.getClarification().isEmpty()
								? additionalInfoHistoryModel.getClarification()
								: ""));
		UserModel startupUserModel = userRepository.findByIdAndActive(startupAdditionalInfoDTO.getStartupId(), true);
		UserModel userModel = userRepository.findByIdAndActive(startupAdditionalInfoDTO.getUserId(), true);
		if (userModel.getRoleid() == 14) {
			additionalInfoHistoryModel.setType("LDD");
		} else if (userModel.getRoleid() == 15) {
			additionalInfoHistoryModel.setType("FDD");
		}
		additionalInfoHistoryModel = additionalInforHistoryRepository.save(additionalInfoHistoryModel);
		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByActiveAndStartupidAndFundContains(true,
				startupAdditionalInfoDTO.getStartupId(), "scst");
		if (startupPartnerModel != null) {
			StartupStatusHistoryModel startupStatusHistoryModel = startupStatusHistoryRepository
					.findByActiveAndToStatusAndStartupId(true, startupPartnerModel.getSelected(),
							additionalInfoHistoryModel.getStartupid());
			if (startupStatusHistoryModel != null) {

				startupStatusHistoryModel.setClarification(true);
				startupStatusHistoryRepository.save(startupStatusHistoryModel);

				StartupStatusHistoryDetailsModel startupStatusHistoryDetails = StartupStatusHistoryDetailsModel
						.builder().startupstatusid(startupStatusHistoryModel.getId()).active(true)
						.requestuserid(additionalInfoHistoryModel.getUserid())
						.parentid(additionalInfoHistoryModel.getStartupid())
						.createdby(additionalInfoHistoryModel.getCreatedby()).type(additionalInfoHistoryModel.getType())
						.createdtime(additionalInfoHistoryModel.getCreatedtime()).build();

				startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
			}
		}
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(startupAdditionalInfoDTO.getStartupId(), true);
		if (startupApplicationModel != null) {
			HashMap<String, String> hashmap = new HashMap<>();
			hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
			hashmap.put("startupname", startupUserModel.getName());
			emailUtilV2.sendEmail(startupUserModel.getEmail(), hashmap, "CLARIFICATION_REQUESTED_STARTUP", "scst");
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<AdditionalInfoListDTO> partnerAdditionalInfoHistory(
			AdditionalInfoListDTO additionalInfoListDTO) {

		Page<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelPage = null;
		Pageable paging = null;
		if (additionalInfoListDTO.getPageNumber() > 0 && additionalInfoListDTO.getListSize() > 0) {
			paging = PageRequest.of(additionalInfoListDTO.getPageNumber() - 1, additionalInfoListDTO.getListSize(),
					Sort.by("createdtime").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtime").descending());
		}

		if (additionalInfoListDTO.getStatus() == 3) {
			UserModel userModel = userRepository.findByIdAndActive(additionalInfoListDTO.getUserId(), true);
			additionalInfoHistoryModelPage = additionalInforHistoryRepository
					.findByUseridAndStartupidAndActiveAndStatus(userModel.getId(), additionalInfoListDTO.getStartupId(),
							true, 2, paging);
		} else {
			additionalInfoHistoryModelPage = additionalInforHistoryRepository
					.findByUseridAndStartupidAndActiveAndStatus(additionalInfoListDTO.getUserId(),
							additionalInfoListDTO.getStartupId(), true, additionalInfoListDTO.getStatus(), paging);
		}

		if (additionalInfoHistoryModelPage != null && additionalInfoHistoryModelPage.getContent() != null
				&& additionalInfoHistoryModelPage.getContent().size() > 0) {

			List<AdditionalInfoDTO> additionalInfoDTOList = additionalInfoHistoryModelPage.getContent().stream()
					.map(model -> constructAdditionalInfoResponse(model)).collect(Collectors.toList());
			additionalInfoListDTO.setAdditionalInfo(additionalInfoDTOList);

			additionalInfoListDTO.setCount(additionalInfoHistoryModelPage.getTotalElements());
			additionalInfoListDTO.setTotalPages(additionalInfoHistoryModelPage.getTotalPages());
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		additionalInfoListDTO.setResponse(responseDTO);
		return new ResponseEntity<AdditionalInfoListDTO>(additionalInfoListDTO, HttpStatus.OK);
	}

	private AdditionalInfoDTO constructAdditionalInfoResponse(CPAdditionalInfoHistoryModel additionalInfoHistoryModel) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		AdditionalInfoDTO additionalInfoDTO = AdditionalInfoDTO.builder().id(additionalInfoHistoryModel.getId())
				.status(additionalInfoHistoryModel.getStatus()).risk(additionalInfoHistoryModel.getRisk())
				.diligenceArea(additionalInfoHistoryModel.getDiligencearea())
				.observations(additionalInfoHistoryModel.getObservations())
				.startupcomment(additionalInfoHistoryModel.getStartupcomments())
				.proposeAction(additionalInfoHistoryModel.getProposeaction())
				.impact(additionalInfoHistoryModel.getImpact()).by(additionalInfoHistoryModel.getCreatedby()).build();

		String clarification = "";
		if (additionalInfoHistoryModel.getClarification() != null
				&& additionalInfoHistoryModel.getClarification().contains("#")) {
			String[] splitComments = additionalInfoHistoryModel.getClarification().split("#");
			clarification = splitComments[0];
			additionalInfoDTO.setClarificationList(Arrays.asList(splitComments));
		} else if (additionalInfoHistoryModel.getClarification() != null) {
			clarification = additionalInfoHistoryModel.getClarification();
			additionalInfoDTO.setClarificationList(Arrays.asList(clarification));
		}

		if (additionalInfoHistoryModel.getStatus() == 0) {
			additionalInfoDTO.setTime(formatter.format(additionalInfoHistoryModel.getCreatedtime()));
		} else {
			additionalInfoDTO.setTime(formatter.format(additionalInfoHistoryModel.getSubmittedtime()));
		}
		if (additionalInfoHistoryModel.getDocumentName() != null
				&& !additionalInfoHistoryModel.getDocumentName().isEmpty()) {

			String fileName = additionalInfoHistoryModel.getDocumentName();

			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
			if (!preSignedFileUrl.isEmpty()) {
				additionalInfoDTO.setDocument(preSignedFileUrl);
			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}

		return additionalInfoDTO;

	}

	public ResponseEntity<ResponseDTO> partnerAdditionalInfoResubmit(
			StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		CPAdditionalInfoHistoryModel additionalInfoHistoryModel = additionalInforHistoryRepository
				.findByIdAndActive(startupAdditionalInfoDTO.getId(), true);
		if (additionalInfoHistoryModel != null) {
			additionalInfoHistoryModel.setStatus(startupAdditionalInfoDTO.getStatus());
			additionalInfoHistoryModel.setClarification(startupAdditionalInfoDTO.getClarification() + "#"
					+ (additionalInfoHistoryModel.getClarification() != null
							&& !additionalInfoHistoryModel.getClarification().isEmpty()
									? additionalInfoHistoryModel.getClarification()
									: ""));
			additionalInfoHistoryModel.setCreatedtime(ZonedDateTime.now());
			additionalInforHistoryRepository.save(additionalInfoHistoryModel);

			UserModel startupUserModel = userRepository.findByIdAndActive(additionalInfoHistoryModel.getStartupid(),
					true);

			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(startupAdditionalInfoDTO.getStartupId(), true);
			if (startupApplicationModel != null) {
				HashMap<String, String> hashmap = new HashMap<>();
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("startupname", startupUserModel.getName());
				emailUtilV2.sendEmail(startupUserModel.getEmail(), hashmap, "ADDITIONALINFO_REQUESTED_STARTUP", "scst");
			}

		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> partnerAdditionalInfoStatusSave(
			StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		CPAdditionalInfoHistoryModel additionalInfoHistoryModel = additionalInforHistoryRepository
				.findByIdAndActive(startupAdditionalInfoDTO.getId(), true);
		if (additionalInfoHistoryModel != null) {
			additionalInfoHistoryModel.setStatus(startupAdditionalInfoDTO.getStatus());
			additionalInfoHistoryModel.setCreatedtime(ZonedDateTime.now());
			additionalInforHistoryRepository.save(additionalInfoHistoryModel);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupAdditionalInfoDTO> partnerAdditionalInfoGet(Long id) {

		StartupAdditionalInfoDTO startupsSaveDTO = new StartupAdditionalInfoDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByPartnerorinvestoridAndStartupidAndActive(userModel.getId(), id, true);
		if (startupPartnerModel != null) {
			startupsSaveDTO.setComments(startupPartnerModel.getComments());
			startupsSaveDTO.setStartupComment(startupPartnerModel.getStartupcomments());
			startupsSaveDTO.setAdditionalInfo(startupPartnerModel.isAdditionalinfo());

			if (startupPartnerModel.getAdditionaldocname() != null
					&& !startupPartnerModel.getAdditionaldocname().isEmpty()) {
				String fileName = startupPartnerModel.getAdditionaldocname();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupsSaveDTO.setAdditionalDocName(preSignedFileUrl);
					startupsSaveDTO.setAdditionalDoc("somevalue".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
			startupsSaveDTO.setStartupId(startupPartnerModel.getStartupid());
			// startupsSaveDTO.setPartnerorInvestorId(startupPartnerModel.getPartnerorinvestorid());
		} else {
			startupsSaveDTO.setAdditionalInfo(false);
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupsSaveDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupAdditionalInfoDTO>(startupsSaveDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> startupadditionalInfoSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		UserModel startupUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		String docName = "";
		boolean resubmit = false;
		LinkedHashMap<String, byte[]> pdfHash = new LinkedHashMap<String, byte[]>();
		CPAdditionalInfoHistoryModel additionalInfoHistoryModel = additionalInforHistoryRepository
				.findByIdAndActive(startupAdditionalInfoDTO.getId(), true);
		if (additionalInfoHistoryModel != null && startupAdditionalInfoDTO.getAdditionalDocName() != null
				&& !startupAdditionalInfoDTO.getAdditionalDocName().isEmpty()) {
			String existingDocName = additionalInfoHistoryModel.getDocumentName();

			if (!Arrays.equals(startupAdditionalInfoDTO.getAdditionalDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupAdditionalInfoDTO.getAdditionalDoc());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupAdditionalInfoDTO.getAdditionalDocName().isEmpty()
						|| !startupAdditionalInfoDTO.getAdditionalDocName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupAdditionalInfoDTO.getAdditionalDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];

				try {
					docName = awsUtil.saveFile(targetStream, fileName, fileFormat, startupUserModel.getId(), "profile");

				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}
				if (docName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (existingDocName != null && !existingDocName.isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(existingDocName, existingDocName, "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: " + existingDocName);
						}
					}
				}
			}
		}
		if (additionalInfoHistoryModel != null) {
			if (additionalInfoHistoryModel.getSubmittedtime() != null) {
				resubmit = true;
			}
			StartupPartnerModel startupPartnerModel = startupPartnerRepository
					.findByActiveAndStartupidAndFundContains(true, additionalInfoHistoryModel.getStartupid(), "scst");
			if (startupPartnerModel != null) {
				StartupStatusHistoryDetailsModel startupStatusHistoryDetails = startupStatusHistoryDetailsRepository
						.getByActiveAndStartupIdAndStatusAndClarification(true,
								additionalInfoHistoryModel.getStartupid(), startupPartnerModel.getSelected(), true,
								additionalInfoHistoryModel.getUserid(), false);
				if (startupStatusHistoryDetails != null) {

					startupStatusHistoryDetails.setResponded(true);
					startupStatusHistoryDetails.setRespondedby(startupUserModel.getUsername());
					startupStatusHistoryDetails.setRespondedtime(ZonedDateTime.now());

					startupStatusHistoryDetailsRepository.save(startupStatusHistoryDetails);
				}
			}
			additionalInfoHistoryModel.setStartupcomments(startupAdditionalInfoDTO.getStartupComment());
			additionalInfoHistoryModel.setStatus(startupAdditionalInfoDTO.getStatus());
			additionalInfoHistoryModel.setDocumentName(docName);
			ZoneId z = ZoneId.of("Asia/Calcutta");

			ZonedDateTime now1 = ZonedDateTime.now(z);
			additionalInfoHistoryModel.setSubmittedtime(now1);
			additionalInforHistoryRepository.save(additionalInfoHistoryModel);

			List<String> teamEmails = new ArrayList<>();

			if (additionalInfoHistoryModel.getType().equalsIgnoreCase("LDD")) {
				teamEmails = userRepository.getEmailListByRole(true, 14);
			}
			if (additionalInfoHistoryModel.getType().equalsIgnoreCase("FDD")) {
				teamEmails = userRepository.getEmailListByRole(true, 15);
			}
			if (startupAdditionalInfoDTO.getAdditionalDocName() != null
					&& !startupAdditionalInfoDTO.getAdditionalDocName().isEmpty()) {
				if (additionalInfoHistoryModel.getDocumentName() != null
						&& !additionalInfoHistoryModel.getDocumentName().isEmpty()) {
					byte[] fileBytes = null;
					try {
						fileBytes = awsUtil.getByteArrayFromImageS3DifferentBucket(
								additionalInfoHistoryModel.getDocumentName(), "profile");
					} catch (IOException e) {
						e.getMessage();
					}
					if (fileBytes != null) {
						String fileName = additionalInfoHistoryModel.getDocumentName();
						pdfHash.put(fileName, fileBytes);
					}
				}
			}
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(startupUserModel.getId(), true);
			if (teamEmails != null && teamEmails.size() > 0) {
				if (startupApplicationModel != null) {
					HashMap<String, String> hashmap = new HashMap<>();
					hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
					hashmap.put("startupname", startupUserModel.getName());
					if (resubmit) {
						if (pdfHash != null && !pdfHash.isEmpty()) {
							for (String email : teamEmails) {
								emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash,
										"ADDITIONALINFO_REQUESTED_TEAM", "scst");
							}
						} else {
							emailUtilV2.sendEmailAsList(teamEmails, hashmap, "ADDITIONALINFO_REQUESTED_TEAM", "scst");
						}

					} else {
						if (pdfHash != null && !pdfHash.isEmpty()) {
							for (String email : teamEmails) {
								emailUtilV2.sendStartupAppPDFMail(email, hashmap, pdfHash,
										"CLARIFICATION_SUBMITTED_TEAM", "scst");
							}
						} else {
							emailUtilV2.sendEmailAsList(teamEmails, hashmap, "CLARIFICATION_SUBMITTED_TEAM", "scst");
						}
					}
				}
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);

	}

	public ResponseEntity<StartupAdditionalInfoDTO> startupAdditionalInfoGet(Long id) {

		StartupAdditionalInfoDTO startupsSaveDTO = new StartupAdditionalInfoDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByPartnerorinvestoridAndStartupidAndActive(id, userModel.getId(), true);
		if (startupPartnerModel != null) {
			startupsSaveDTO.setComments(startupPartnerModel.getComments());
			startupsSaveDTO.setStartupComment(startupPartnerModel.getStartupcomments());
			startupsSaveDTO.setAdditionalInfo(startupPartnerModel.isAdditionalinfo());

			if (startupPartnerModel.getAdditionaldocname() != null
					&& !startupPartnerModel.getAdditionaldocname().isEmpty()) {
				String fileName = startupPartnerModel.getAdditionaldocname();
				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupsSaveDTO.setAdditionalDocName(preSignedFileUrl);
					startupsSaveDTO.setAdditionalDoc("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			startupsSaveDTO.setStartupId(startupPartnerModel.getStartupid());
			// startupsSaveDTO.setPartnerorInvestorId(startupPartnerModel.getPartnerorinvestorid());

		} else {
			startupsSaveDTO.setAdditionalInfo(false);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupsSaveDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupAdditionalInfoDTO>(startupsSaveDTO, HttpStatus.OK);
	}

	public ResponseEntity<AdditionalInfoListDTO> startupadditionalInfoHistory(
			AdditionalInfoListDTO additionalInfoListDTO) {

		Page<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelPage = null;
		Pageable paging = null;
		if (additionalInfoListDTO.getPageNumber() > 0 && additionalInfoListDTO.getListSize() > 0) {
			paging = PageRequest.of(additionalInfoListDTO.getPageNumber() - 1, additionalInfoListDTO.getListSize(),
					Sort.by("createdtime").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtime").descending());
		}

		UserModel startupUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		additionalInfoHistoryModelPage = additionalInforHistoryRepository.findByStartupidAndActiveAndStatusAndType(
				startupUserModel.getId(), true, additionalInfoListDTO.getStatus(), additionalInfoListDTO.getType(),
				paging);
		if (additionalInfoHistoryModelPage != null && additionalInfoHistoryModelPage.getContent() != null
				&& additionalInfoHistoryModelPage.getContent().size() > 0) {

			List<AdditionalInfoDTO> additionalInfoDTOList = additionalInfoHistoryModelPage.getContent().stream()
					.map(model -> constructAdditionalInfoResponse(model)).collect(Collectors.toList());
			additionalInfoListDTO.setAdditionalInfo(additionalInfoDTOList);

			additionalInfoListDTO.setCount(additionalInfoHistoryModelPage.getTotalElements());
			additionalInfoListDTO.setTotalPages(additionalInfoHistoryModelPage.getTotalPages());
		}

		List<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
				.findByStatusAndStartupidAndTypeAndActive(0, startupUserModel.getId(), additionalInfoListDTO.getType(),
						true);
		if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
			additionalInfoListDTO.setAdditionalInfoRequested(true);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		additionalInfoListDTO.setResponse(responseDTO);
		return new ResponseEntity<AdditionalInfoListDTO>(additionalInfoListDTO, HttpStatus.OK);
	}

	public ResponseEntity<AdditionalInfoListDTO> scstAdminCpAdditionalInfoHistory(
			AdditionalInfoListDTO additionalInfoListDTO) {

		Page<CPAdditionalInfoHistoryModel> additionalInfoHistoryModelPage = null;
		Pageable paging = null;
		if (additionalInfoListDTO.getPageNumber() > 0 && additionalInfoListDTO.getListSize() > 0) {
			paging = PageRequest.of(additionalInfoListDTO.getPageNumber() - 1, additionalInfoListDTO.getListSize(),
					Sort.by("createdtime").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtime").descending());
		}
		if (additionalInfoListDTO.getStatus() == 3) {
			additionalInfoHistoryModelPage = additionalInforHistoryRepository.findByStartupidAndActiveAndStatusAndType(
					additionalInfoListDTO.getStartupId(), true, 2, additionalInfoListDTO.getType(), paging);
		} else {
			additionalInfoHistoryModelPage = additionalInforHistoryRepository.findByStartupidAndActiveAndStatusAndType(
					additionalInfoListDTO.getStartupId(), true, additionalInfoListDTO.getStatus(),
					additionalInfoListDTO.getType(), paging);
		}
		if (additionalInfoHistoryModelPage != null && additionalInfoHistoryModelPage.getContent() != null
				&& additionalInfoHistoryModelPage.getContent().size() > 0) {

			List<AdditionalInfoDTO> additionalInfoDTOList = additionalInfoHistoryModelPage.getContent().stream()
					.map(model -> constructAdditionalInfoResponse(model)).collect(Collectors.toList());
			additionalInfoListDTO.setAdditionalInfo(additionalInfoDTOList);

			additionalInfoListDTO.setCount(additionalInfoHistoryModelPage.getTotalElements());
			additionalInfoListDTO.setTotalPages(additionalInfoHistoryModelPage.getTotalPages());
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		additionalInfoListDTO.setResponse(responseDTO);
		return new ResponseEntity<AdditionalInfoListDTO>(additionalInfoListDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> partnerProposeActionSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		CPAdditionalInfoHistoryModel additionalInfoHistoryModel = additionalInforHistoryRepository
				.findByIdAndActive(startupAdditionalInfoDTO.getId(), true);
		if (additionalInfoHistoryModel != null) {
			additionalInfoHistoryModel.setStatus(startupAdditionalInfoDTO.getStatus());
			additionalInfoHistoryModel.setProposeaction(startupAdditionalInfoDTO.getProposeAction());
			additionalInfoHistoryModel.setCreatedtime(ZonedDateTime.now());
			additionalInforHistoryRepository.save(additionalInfoHistoryModel);

			UserModel startupUserModel = userRepository.findByIdAndActive(additionalInfoHistoryModel.getStartupid(),
					true);

			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(startupAdditionalInfoDTO.getStartupId(), true);
			if (startupApplicationModel != null) {
				HashMap<String, String> hashmap = new HashMap<>();
				hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
				hashmap.put("startupname", startupUserModel.getName());
				emailUtilV2.sendEmail(startupUserModel.getEmail(), hashmap, "CLARIFICATION_REQUESTED_STARTUP", "scst");
			}

		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

}