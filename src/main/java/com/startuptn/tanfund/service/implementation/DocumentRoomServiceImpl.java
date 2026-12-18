package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.DocumentRoomDTO;
import com.startuptn.tanfund.dto.DocumentRoomPageDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.DocumentRoomModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.DocumentRoomRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.DocumentRoomService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.EmailUtilV2;

@Service
public class DocumentRoomServiceImpl implements DocumentRoomService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private DocumentRoomRepository documentRoomRepository;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ResponseEntity<ResponseDTO> save(DocumentRoomDTO documentRoomDTO) {
		if (documentRoomDTO.getStartupId() > 0) {

			LocalDateTime kolkataTime = ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Kolkata"))
					.toLocalDateTime();

			UserModel adminUserModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
			UserModel startupUserModel = userRepository.findByIdAndActive(documentRoomDTO.getStartupId(), true);

			if (startupUserModel != null) {
				long roleid = adminUserModel.getRoleid();
				String requestedBy = "";
				if (roleid != 4) {
					requestedBy = adminUserModel.getName();
				}
				DocumentRoomModel documentRoomModel = documentRoomRepository.findByIdAndActive(documentRoomDTO.getId(),
						true);
				if (documentRoomModel == null) {
					documentRoomModel = DocumentRoomModel.builder().id(0).active(true)
							.subject(documentRoomDTO.getSubject()).body(documentRoomDTO.getBody())
							.startupid(startupUserModel.getId()).userid(adminUserModel.getId())
							.createdby(adminUserModel.getUsername()).status(documentRoomDTO.getStatus())
							.requestedby(requestedBy).createdtime(kolkataTime).build();

					if (roleid != 4) {
						StartupApplicationModel startupApplicationModel = startupApplicationRepository
								.findByUseridAndActive(startupUserModel.getId(), true);
						if (startupApplicationModel != null) {
							HashMap<String, String> hashmap = new HashMap<>();
							hashmap.put("subject", documentRoomDTO.getSubject());
							hashmap.put("body", documentRoomDTO.getBody());
							hashmap.put("startupname", startupUserModel.getName());

							if (documentRoomDTO.getStatus() == 0) {
								emailUtilV2.sendEmailDocRoom(startupUserModel.getEmail(), hashmap,
										"DOC_ROOM_STAKEHOLDER_REQ", "scst");
							}
						}
					}
				} else {
					documentRoomModel.setStatus(documentRoomDTO.getStatus());
					documentRoomModel.setModifiedtime(kolkataTime);
					documentRoomModel.setModifiedby(jwtTokenUtil.getUserName());

					String docname = "";
					if (documentRoomDTO.getStatus() == 1) {
						if (documentRoomDTO.getDoc() != null && documentRoomDTO.getDoc().length > 0) {

							if (!Arrays.equals(documentRoomDTO.getDoc(), "something".getBytes())) {
								ByteArrayInputStream targetStream = new ByteArrayInputStream(documentRoomDTO.getDoc());

								try {
									if (!awsUtil.checkFileSize(targetStream))
										throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
								} catch (Exception e) {
									throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
								}

								if (documentRoomDTO.getDocName().isEmpty()
										|| !documentRoomDTO.getDocName().contains("."))
									throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

								String fullFileName = documentRoomDTO.getDocName();
								String[] fileArray = fullFileName.split("[.]");
								String fileName = fileArray[0];
								String fileFormat = fullFileName.substring(fullFileName.lastIndexOf('.') + 1);
								try {
									docname = awsUtil.saveFile(targetStream, fileName, fileFormat,
											startupUserModel.getId(), "profile");
								} catch (Exception e) {
									throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
								}

								if (docname.isEmpty()) {
									throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
								} else {
									if (documentRoomModel != null) {
										if (documentRoomModel.getDocumentname() != null
												&& !documentRoomModel.getDocumentname().isEmpty()) {
											try {
												awsUtil.copyAndTrashBucketObject(documentRoomModel.getDocumentname(),
														documentRoomModel.getDocumentname(), "profile");
											} catch (Exception e) {
												logger.warn("File Not Found to remove from AWS :: "
														+ documentRoomModel.getDocumentname());
											}
										}
									}
								}
							}
							documentRoomModel.setDocumentname(docname);
						}
						documentRoomModel.setSubmittedtime(kolkataTime);
					}
					if (roleid == 4) {
						StartupApplicationModel startupApplicationModel = startupApplicationRepository
								.findByUseridAndActive(adminUserModel.getId(), true);
						if (startupApplicationModel != null) {
							HashMap<String, String> hashmap = new HashMap<>();
							hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
							hashmap.put("startupname", adminUserModel.getName());
							UserModel stakeholderuserModel = userRepository
									.findByIdAndActive(documentRoomModel.getUserid(), true);
							if (stakeholderuserModel != null) {
								if (documentRoomDTO.getStatus() == 2) {
									documentRoomModel.setSubmittedtime(kolkataTime);
									emailUtilV2.sendEmail(stakeholderuserModel.getEmail(), hashmap,
											"DOC_ROOM_STARTUP_MARKED_NA", "scst");

								}
								if (documentRoomDTO.getStatus() == 1) {
									documentRoomModel.setSubmittedtime(kolkataTime);
									emailUtilV2.sendEmail(stakeholderuserModel.getEmail(), hashmap,
											"DOC_ROOM_STARTUP_UPLOADED", "scst");

								}
							}
						}
					}
				}
				documentRoomRepository.save(documentRoomModel);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<DocumentRoomPageDTO> scstDocumentRoomDetailsList(DocumentRoomPageDTO documentRoomPageDTO) {
		List<DocumentRoomDTO> documentRoomDTOList = new ArrayList<>();
		List<DocumentRoomModel> documentModelList = null;
		Page<DocumentRoomModel> documentroomModelPage = null;
		Pageable paging = null;
		Specification<DocumentRoomModel> searchStringSubjectSpec = null;
		Specification<DocumentRoomModel> searchStringBodySpec = null;
		Specification<DocumentRoomModel> searchstringSpec = null;
		Specification<DocumentRoomModel> startupidSpec = null;
		Specification<DocumentRoomModel> statusSpec = null;
		Specification<DocumentRoomModel> combinedSpec = null;

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		String sortby = "createdtime";
		if (documentRoomPageDTO.getStatus() != 0) {
			sortby = "modifiedtime";
		}
		if (documentRoomPageDTO.getPageNumber() > 0 && documentRoomPageDTO.getListSize() > 0) {
			paging = PageRequest.of(documentRoomPageDTO.getPageNumber() - 1, documentRoomPageDTO.getListSize(),
					Sort.by(sortby).descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by(sortby).descending());
		}
		if (documentRoomPageDTO.getSearchString() != null && !documentRoomPageDTO.getSearchString().isEmpty()) {
			searchStringSubjectSpec = (root, query, criteriaBuilder) -> {
				return criteriaBuilder.like(criteriaBuilder.lower(root.get("subject")),
						"%" + documentRoomPageDTO.getSearchString().toLowerCase() + "%");
			};
		}
		if (documentRoomPageDTO.getSearchString() != null && !documentRoomPageDTO.getSearchString().isEmpty()) {
			searchStringBodySpec = (root, query, criteriaBuilder) -> {
				return criteriaBuilder.like(criteriaBuilder.lower(root.get("body")),
						"%" + documentRoomPageDTO.getSearchString().toLowerCase() + "%");
			};
		}

		Specification<DocumentRoomModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		startupidSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("startupid"),
				documentRoomPageDTO.getStartupId());

		List<Integer> statuslist = null;

		if (documentRoomPageDTO.getStatus() == 0) {
			statuslist = Arrays.asList(0);
		} else if (documentRoomPageDTO.getStatus() == 5) {
			statuslist = Arrays.asList(1);
		} else {
			statuslist = Arrays.asList(1, 2, 3);
		}
		if (statuslist != null && statuslist.size() > 0) {
			final List<Integer> finalstatusList = statuslist;
			if (finalstatusList != null)
				statusSpec = (root, query, criteriaBuilder) -> root.get("status").in(finalstatusList);
		}
		searchstringSpec = Specification.where(searchStringSubjectSpec).or(searchStringBodySpec);
		combinedSpec = Specification.where(searchstringSpec).and(activeSpec).and(statusSpec).and(startupidSpec);

		documentroomModelPage = documentRoomRepository.findAll(combinedSpec, paging);

		if (documentroomModelPage != null && documentroomModelPage.getContent() != null
				&& documentroomModelPage.getContent().size() > 0) {
			documentModelList = documentroomModelPage.getContent();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

			if (documentModelList != null && documentModelList.size() > 0) {

				documentRoomDTOList = documentroomModelPage.stream()
						.map(model -> constructDocumentRoom(model, formatter, userModel)).collect(Collectors.toList());

				documentRoomPageDTO.setCount(documentroomModelPage.getTotalElements());
				documentRoomPageDTO.setTotalPages(documentroomModelPage.getTotalPages());
				documentRoomPageDTO.setDocumentRoomDetailsList(documentRoomDTOList);
			}
		}
		return new ResponseEntity<DocumentRoomPageDTO>(documentRoomPageDTO, HttpStatus.OK);
	}

	private DocumentRoomDTO constructDocumentRoom(DocumentRoomModel documentRoomModel, DateTimeFormatter formatter,
			UserModel userModel) {
		DocumentRoomDTO documentRoomDTO = DocumentRoomDTO.builder().id(documentRoomModel.getId())
				.startupId(documentRoomModel.getStartupid()).status(documentRoomModel.getStatus())
				.subject(documentRoomModel.getSubject()).body(documentRoomModel.getBody())
				.docName(documentRoomModel.getDocumentname()).requestedBy(documentRoomModel.getRequestedby())
				.requestedTime(formatter.format(documentRoomModel.getCreatedtime()))
				.submittedTime(documentRoomModel.getSubmittedtime() != null
						? formatter.format(documentRoomModel.getSubmittedtime())
						: null)
				.build();
		if (documentRoomModel.getStatus() == 2) {
			documentRoomDTO.setResponse("NA");
		}
		if (documentRoomModel.getDocumentname() != null && !documentRoomModel.getDocumentname().isEmpty()) {

			String fileName = documentRoomModel.getDocumentname();

			String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile",
					documentRoomModel.getDocumentname());
			if (!preSignedFileUrl.isEmpty()) {
				String trimmedName = fileName.replaceFirst(".*?-\\d+-\\d+-", "");
				documentRoomDTO.setDocName(trimmedName);
				documentRoomDTO.setDoc("somevalue".getBytes());
				documentRoomDTO.setDocUrl(preSignedFileUrl);

			} else {
				logger.warn("Get Image File URL Failed " + fileName);
			}
		}

		if (documentRoomModel.getStatus() == 0 && (documentRoomModel.getUserid() == userModel.getId())) {
			documentRoomDTO.setEnableRequestClosed(true);
		}
		return documentRoomDTO;
	}

	public ResponseEntity<DocumentRoomDTO> notification() {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		DocumentRoomDTO documentRoomDTO = new DocumentRoomDTO();
		if (userModel != null) {
			List<DocumentRoomModel> documentRoomModelList = documentRoomRepository
					.findByStartupidAndStatusAndActive(userModel.getId(), 0, true);
			if (documentRoomModelList != null && documentRoomModelList.size() > 0) {
				documentRoomDTO.setDocRoomAlert(true);
			}

		}
		return new ResponseEntity<DocumentRoomDTO>(documentRoomDTO, HttpStatus.OK);
	}

	public ResponseEntity<DocumentRoomDTO> startupnameget(DocumentRoomDTO documentRoomDTO) {
		String startupname = "";
		if (documentRoomDTO.getStartupId() > 0) {
			UserModel startupUserModel = userRepository.findByIdAndActive(documentRoomDTO.getStartupId(), true);
			if (startupUserModel != null) {
				startupname = "Dear " + startupUserModel.getName() + ",";
				documentRoomDTO.setStartupName(startupname);
			}
		}
		return new ResponseEntity<DocumentRoomDTO>(documentRoomDTO, HttpStatus.OK);
	}

}