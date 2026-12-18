package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupAllDetailsDTO;
import com.startuptn.tanfund.dto.TanseedVersionActionsDTO;
import com.startuptn.tanfund.dto.startup.StartupBusinessStrategyDTO;
import com.startuptn.tanfund.dto.startup.StartupDeclarationDTO;
import com.startuptn.tanfund.dto.startup.StartupDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFoundersDTO;
import com.startuptn.tanfund.dto.startup.StartupFundDetailsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundHistoryDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingAndFinancialsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingProgramsDTO;
import com.startuptn.tanfund.dto.startup.StartupFundingUtilisationDTO;
import com.startuptn.tanfund.dto.startup.StartupIncubationAccProgramDTO;
import com.startuptn.tanfund.dto.startup.StartupProductAndMarketDTO;
import com.startuptn.tanfund.dto.startup.StartupProductsDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportOrganisationDTO;
import com.startuptn.tanfund.dto.startup.StartupSupportingDocDTO;
import com.startuptn.tanfund.dto.startup.StartupTeamDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionAndAchievementDTO;
import com.startuptn.tanfund.dto.startup.StartupTractionsDTO;
import com.startuptn.tanfund.entitymodel.FundingProgramVersionConfigModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupAdvisoriesTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupApplicationTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFoundersTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundDetailsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundHistoryTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupFundingProgramsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupOrganizationalSupportTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupProductsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.StartupTractionsTanseedModel;
import com.startuptn.tanfund.entitymodel.tanseed.WorkflowTanseedActivityModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.FundingProgramVersionConfigRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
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
import com.startuptn.tanfund.repository.tanseed.WorkflowTanseedActivityRepository;
import com.startuptn.tanfund.service.StartupTanseedService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.EmailUtilV2;

import jakarta.transaction.Transactional;

@Service
public class StartupTanseedServiceImpl implements StartupTanseedService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupApplicationTanseedRepository startupApplicationTanseedRepository;

	@Autowired
	private StartupFundingProgramsTanseedRepository startupFundingProgramsTanseedRepository;

	@Autowired
	private StartupFundHistoryTanseedRepository startupFundHistoryTanseedRepository;

	@Autowired
	private StartupFundDetailsTanseedRepository startupFundDetailsTanseedRepository;

	@Autowired
	private StartupProductsTanseedRepository startupProductsTanseedRepository;

	@Autowired
	private StartupTractionsTanseedRepository startupTractionsTanseedRepository;

	@Autowired
	private StartupFoundersTanseedRepository startupFoundersTanseedRepository;

	@Autowired
	private StartupAdvisoriesTanseedRepository startupAdvisoriesTanseedRepository;

	@Autowired
	private StartupOrganizationalSupportTanseedRepository startupOrganizationalSupportTanseedRepository;

	@Autowired
	private WorkflowTanseedActivityRepository workflowTanseedActivityRepository;

	@Autowired
	private FundingProgramVersionConfigRepository fundingProgramVersionConfigRepository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;
	
	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Override
	public ResponseEntity<StartupAllDetailsDTO> startupGetAllDetails() {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupAllDetailsDTO startupAllDetailsDTO = getApplicationProgress(userModel.getId());
		if (startupAllDetailsDTO == null) {
			startupAllDetailsDTO = new StartupAllDetailsDTO();
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupAllDetailsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupAllDetailsDTO>(startupAllDetailsDTO, HttpStatus.OK);
	}

	private String getStartupStatus(long id) {

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(id, true);

		String applicationNumber = "";
		String startupStatus = "is currently under review.";

		if (startupApplicationModel != null) {
			applicationNumber = startupApplicationModel.getApplicationno();
			if (startupApplicationModel.isTanseedass()) {
				startupStatus = "is associated to a partner.";
			}
		}
		StartupPartnerModel startupPartnerModel = startupPartnerRepository.findByActiveAndStartupidAndFundContains(true,
				id, "tanseed");
		// For Rank
		Long panelRoundId1 = 0l;
		Long panelRoundId2 = 0l;
		Long panelRoundId3 = 0l;

		if (startupPartnerModel != null) {
			long investorid = startupPartnerModel.getPartnerorinvestorid();

			panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
			panelRoundId3 = panelRoundsRepository.getLastPanelRound(true, investorid);
			if (panelRoundId1 != null && panelRoundId1 > 0 && panelRoundId3 != null && panelRoundId3 > 0) {
				if (panelRoundId3 != panelRoundId1) {
					panelRoundId2 = panelRoundsRepository.getNextPanelRound(true,
							startupPartnerModel.getPartnerorinvestorid(), 1);
					if (panelRoundId2 != null && panelRoundId2 > 0) {
						if (panelRoundId3 != panelRoundId2) {
							StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3, id, true,
											true);
							if (startupPanelRoundModel != null) {
								startupStatus = "is moved for further processing.";
							} else {
								startupPanelRoundModel = startupPanelRoundRepository
										.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId3, id, false,
												true);
								if (startupPanelRoundModel != null) {
									startupStatus = "is in Round 3 Evaluation.";
								} else {
									startupPanelRoundModel = startupPanelRoundRepository
											.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id,
													false, true);
									if (startupPanelRoundModel != null) {
										startupStatus = "is in Round 2 Evaluation.";
									} else {
										startupPanelRoundModel = startupPanelRoundRepository
												.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id,
														false, true);
										if (startupPanelRoundModel != null) {
											startupStatus = "is in Round 1 Evaluation.";
										}
									}
								}

							}
						} else {
							StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id, true,
											true);
							if (startupPanelRoundModel != null) {
								startupStatus = "is moved for further processing.";
							} else {
								startupPanelRoundModel = startupPanelRoundRepository
										.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId2, id, false,
												true);
								if (startupPanelRoundModel != null) {
									startupStatus = "is in Round 2 Evaluation.";
								} else {
									startupPanelRoundModel = startupPanelRoundRepository
											.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id,
													false, true);
									if (startupPanelRoundModel != null) {
										startupStatus = "is in Round 1 Evaluation.";
									}
								}

							}
						}
					}
				} else {
					panelRoundId1 = panelRoundsRepository.getFirstPanelRound(true, investorid);
					if (panelRoundId1 != null && panelRoundId1 > 0) {
						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id, false, true);
						if (startupPanelRoundModel != null) {
							startupStatus = "is in Round 1 Evaluation.";
						} else {
							startupPanelRoundModel = startupPanelRoundRepository
									.findByPanelroundsidAndStartupidAndCompletedAndActive(panelRoundId1, id, true,
											true);
							if (startupPanelRoundModel != null) {
								startupStatus = "is moved for further processing.";
							}
						}
					}

				}
			}

		}
		startupStatus = "Your TANSEED Application (" + applicationNumber + ") " + startupStatus;

		return startupStatus;
	}

	@Override
	public ResponseEntity<ResponseDTO> startupDetailsSave(StartupDetailsDTO startupDetailsDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (!userModel.getPhone().equals(startupDetailsDTO.getStartupPhone())
				|| !userModel.getName().equals(startupDetailsDTO.getStartupName())) {
			userModel.setPhone(startupDetailsDTO.getStartupPhone());
			userModel.setName(startupDetailsDTO.getStartupName());
			userRepository.save(userModel);
		}
		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		String startupLogoFileName = "";
		if (startupDetailsDTO.getStartupLogo() != null && startupDetailsDTO.getStartupLogo() instanceof byte[]
				&& startupDetailsDTO.getStartupLogo().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getStartupLogo(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getStartupLogo());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getStartupLogoName().isEmpty()
						|| !startupDetailsDTO.getStartupLogoName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getStartupLogoName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					startupLogoFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (startupLogoFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getStartuplogoname() != null
								&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getStartuplogoname(),
										startupApplicationModel.getStartuplogoname(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getStartuplogoname());
							}
						}
					}
				}
			} else {
				startupLogoFileName = startupApplicationModel.getStartuplogoname();
			}
		}

		String incorpCertFileName = "";
		if (startupDetailsDTO.getInCorpCertificate() != null
				&& startupDetailsDTO.getInCorpCertificate() instanceof byte[]
				&& startupDetailsDTO.getInCorpCertificate().length > 0) {

			if (!Arrays.equals(startupDetailsDTO.getInCorpCertificate(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupDetailsDTO.getInCorpCertificate());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}

				if (startupDetailsDTO.getInCorpCertificateName().isEmpty()
						|| !startupDetailsDTO.getInCorpCertificateName().contains("."))
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

				String fullFileName = startupDetailsDTO.getInCorpCertificateName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					incorpCertFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (incorpCertFileName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationModel != null) {
						if (startupApplicationModel.getIncorpcertificatename() != null
								&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
							try {
								awsUtil.copyAndTrashBucketObject(startupApplicationModel.getIncorpcertificatename(),
										startupApplicationModel.getIncorpcertificatename(), "profile");
							} catch (Exception e) {
								logger.warn("File Not Found to remove from AWS :: "
										+ startupApplicationModel.getIncorpcertificatename());
							}
						}
					}
				}
			} else {
				incorpCertFileName = startupApplicationModel.getIncorpcertificatename();
			}
		}

		if (startupApplicationModel == null) {

			startupApplicationModel = StartupApplicationTanseedModel.builder()
					.id(startupApplicationModel != null ? startupApplicationModel.getId() : 0).userid(userModel.getId())
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).startuplogoname(startupLogoFileName)
					.entitytype(startupDetailsDTO.getEntityType())
					.entitytypeother(startupDetailsDTO.getEntityTypeOther())
					.incorporateddate(startupDetailsDTO.getIncorporatedDate()).incorpcertificatename(incorpCertFileName)
					.sector(startupDetailsDTO.getSector()).website(startupDetailsDTO.getWebsite())
					.country(startupDetailsDTO.getCountry()).state(startupDetailsDTO.getState())
					.city(startupDetailsDTO.getCity()).edit(true)
					.briefproposedsolution(startupDetailsDTO.getBriefProposedSolution())
					.briefproblemstatement(startupDetailsDTO.getBriefProblemStatement())
					.briefstartupdescription(startupDetailsDTO.getBriefStartupDescription())
					.startupcategory(startupDetailsDTO.getStartupCategory())
					.dpiitregistered(startupDetailsDTO.getDpiitRegistered())
					.dpiitregnumber(startupDetailsDTO.getDpiitRegNumber()).linkedin(startupDetailsDTO.getLinkedIn())
					.startupstage(startupDetailsDTO.getStartupStage()).build();
		} else {
			startupApplicationModel.setStartuplogoname(startupLogoFileName);
			startupApplicationModel.setEntitytype(startupDetailsDTO.getEntityType());
			startupApplicationModel.setEntitytypeother(startupDetailsDTO.getEntityTypeOther());
			startupApplicationModel.setIncorporateddate(startupDetailsDTO.getIncorporatedDate());
			startupApplicationModel.setIncorpcertificatename(incorpCertFileName);
			startupApplicationModel.setSector(startupDetailsDTO.getSector());
			startupApplicationModel.setWebsite(startupDetailsDTO.getWebsite());
			startupApplicationModel.setCountry(startupDetailsDTO.getCountry());
			startupApplicationModel.setState(startupDetailsDTO.getState());
			startupApplicationModel.setCity(startupDetailsDTO.getCity());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setBriefproposedsolution(startupDetailsDTO.getBriefProposedSolution());
			startupApplicationModel.setBriefproblemstatement(startupDetailsDTO.getBriefProblemStatement());
			startupApplicationModel.setBriefstartupdescription(startupDetailsDTO.getBriefStartupDescription());
			startupApplicationModel.setStartupcategory(startupDetailsDTO.getStartupCategory());
			startupApplicationModel.setDpiitregistered(startupDetailsDTO.getDpiitRegistered());
			startupApplicationModel.setDpiitregnumber(startupDetailsDTO.getDpiitRegNumber());
			startupApplicationModel.setStartupstage(startupDetailsDTO.getStartupStage());
			startupApplicationModel.setLinkedin(startupDetailsDTO.getLinkedIn());
		}
		startupApplicationModel = startupApplicationTanseedRepository.save(startupApplicationModel);

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Application Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	@Override
	public ResponseEntity<ResponseDTO> startupDeclarationSave(StartupDeclarationDTO startupDeclarationDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		} else {
			startupApplicationModel.setAgreement(startupDeclarationDTO.getAgreement());
			startupApplicationModel.setTanseedagreement(startupDeclarationDTO.getTanseedAgreement());
			startupApplicationModel.setAccepttermsandconditions(startupDeclarationDTO.isAcceptTermsAndConditions());
			startupApplicationModel.setAcceptagreement(startupDeclarationDTO.isAcceptAgreement());
			startupApplicationModel.setAcceptprivacypolicy(startupDeclarationDTO.isAcceptPrivacyPolicy());
			startupApplicationModel.setAccepttanseedterms(startupDeclarationDTO.isAcceptTanseedTerms());
			startupApplicationModel.setModifiedby(userModel.getName());
			startupApplicationModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationModel.setEdit(false);

			if (startupApplicationModel.getApplicationno() != null
					&& !startupApplicationModel.getApplicationno().isEmpty()) {
				// Do Nothing
			} else {
				int totalLength = 3;
				String result = String.format("%0" + totalLength + "d", startupApplicationModel.getId());
				startupApplicationModel.setApplicationno("TANS7" + result);
			}
			startupApplicationTanseedRepository.save(startupApplicationModel);

			ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
			DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
			WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder()
					.active(true).createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft))
					.startupid(userModel.getId()).activity("Application Submitted by " + userModel.getName())
					.createdtimestamp(zdt).build();
			workflowTanseedActivityRepository.save(workflowTanseedActivityModel);
			
			HashMap<String, String> hashmap = new HashMap<>();
			hashmap.put("startupname", userModel.getName());
			hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
			hashmap.put("date", "" + LocalDate.now());
			hashmap.put("phone", userModel.getPhone());
			// Startup
			emailUtilV2.sendEmail(userModel.getEmail(), hashmap, "APPLICATION_SUBMITTED_TANSEED", "tanseed");
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	@Override
	public ResponseEntity<StartupDetailsDTO> startupDetailsGet() {
		StartupDetailsDTO startupDetailsDTO = new StartupDetailsDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationModel != null) {
			startupDetailsDTO = StartupDetailsDTO.builder().id(startupApplicationModel.getId())
					.userId(startupApplicationModel.getUserid()).entityType(startupApplicationModel.getEntitytype())
					.startupName(userModel.getName()).startupPhone(userModel.getPhone())
					.startupEmail(userModel.getEmail()).entityTypeOther(startupApplicationModel.getEntitytypeother())
					.incorporatedDate(startupApplicationModel.getIncorporateddate())
					.applicationNo(startupApplicationModel.getApplicationno())
					.sector(startupApplicationModel.getSector()).website(startupApplicationModel.getWebsite())
					.country(startupApplicationModel.getCountry()).city(startupApplicationModel.getCity())
					.state(startupApplicationModel.getState())
					.briefProposedSolution(startupApplicationModel.getBriefproposedsolution())
					.briefProblemStatement(startupApplicationModel.getBriefproblemstatement())
					.briefStartupDescription(startupApplicationModel.getBriefstartupdescription())
					.startupCategory(startupApplicationModel.getStartupcategory())
					.dpiitRegistered(startupApplicationModel.getDpiitregistered())
					.dpiitRegNumber(startupApplicationModel.getDpiitregnumber())
					.linkedIn(startupApplicationModel.getLinkedin())
					.startupStage(startupApplicationModel.getStartupstage()).build();

			startupDetailsDTO.setEditForm(startupApplicationModel.isEdit());

			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

				String fileName = startupApplicationModel.getStartuplogoname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupDetailsDTO.setStartupLogoName(preSignedFileUrl);
					startupDetailsDTO.setStartupLogo("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationModel.getIncorpcertificatename() != null
					&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {

				String fileName = startupApplicationModel.getIncorpcertificatename();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupDetailsDTO.setInCorpCertificateName(preSignedFileUrl);
					startupDetailsDTO.setInCorpCertificate("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}
		} else {
			startupDetailsDTO = StartupDetailsDTO.builder().startupName(userModel.getName()).editForm(true)
					.startupPhone(userModel.getPhone()).startupEmail(userModel.getEmail()).id(0)
					.userId(userModel.getId()).build();
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDetailsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupDetailsDTO>(startupDetailsDTO, HttpStatus.OK);
	}

	@Override
	public ResponseEntity<StartupDeclarationDTO> startupDeclarationGet() {
		StartupDeclarationDTO startupDeclarationDTO = new StartupDeclarationDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		boolean tanseedApplied = false;

		if (startupApplicationModel != null) {
			startupDeclarationDTO = StartupDeclarationDTO.builder().id(startupApplicationModel.getId())
					.userId(startupApplicationModel.getUserid()).editForm(startupApplicationModel.isEdit())
					.acceptTermsAndConditions(startupApplicationModel.isAccepttermsandconditions())
					.acceptAgreement(startupApplicationModel.isAcceptagreement())
					.acceptPrivacyPolicy(startupApplicationModel.isAcceptprivacypolicy())
					.acceptTanseedTerms(startupApplicationModel.isAccepttanseedterms()).optedForTanseed(tanseedApplied)
					.build();
		} else {
			startupDeclarationDTO = StartupDeclarationDTO.builder().id(0).userId(0).editForm(true)
					.acceptTermsAndConditions(false).acceptAgreement(false).acceptPrivacyPolicy(false)
					.acceptscstTerms(false).acceptTanseedTerms(false).build();
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupDeclarationDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupDeclarationDTO>(startupDeclarationDTO, HttpStatus.OK);
	}

	public StartupAllDetailsDTO getApplicationProgress(long id) {

		StartupAllDetailsDTO startupAllDetailsDTO = new StartupAllDetailsDTO();

		int detailsPercent = 0;
		int fundingFinancialsPercent = 0;
		int teamInfoPercent = 0;
		int incAccDetailsPercent = 0;
		int productMarketPercent = 0;
		int businessStrategyPercent = 0;
		int tractionPercent = 0;
		int fundingUtilPercent = 0;
		int documentsPercent = 0;
		double dividentValue = 0;
		double moduleDividentValue = 0;
		int enableSubmitButton = 0;
		int enableTanseedButton = 0;
		String applicationNo = "Not Generated";

		StartupApplicationTanseedModel startupApplicationModel = startupApplicationTanseedRepository
				.findByUseridAndActive(id, true);

		if (startupApplicationModel != null) {

			if (startupApplicationModel.isEdit()) {
				if (startupApplicationModel.isAccepttanseedterms()) {
					enableSubmitButton = 2;
				} else {
					enableSubmitButton = 1;
				}
			}
			// Startup Details
			dividentValue = 6.25;

			if (startupApplicationModel.getStartuplogoname() != null
					&& !startupApplicationModel.getStartuplogoname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getEntitytype() != null && !startupApplicationModel.getEntitytype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getIncorporateddate() != null
					&& !startupApplicationModel.getIncorporateddate().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getIncorpcertificatename() != null
					&& !startupApplicationModel.getIncorpcertificatename().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getStartupstage() != null
					&& !startupApplicationModel.getStartupstage().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getSector() != null && !startupApplicationModel.getSector().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getCountry() != null && !startupApplicationModel.getCountry().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getCity() != null && !startupApplicationModel.getCity().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getState() != null && !startupApplicationModel.getState().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getBriefstartupdescription() != null
					&& !startupApplicationModel.getBriefstartupdescription().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getBriefproblemstatement() != null
					&& !startupApplicationModel.getBriefproblemstatement().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getBriefproposedsolution() != null
					&& !startupApplicationModel.getBriefproposedsolution().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getStartupcategory() != null
					&& !startupApplicationModel.getStartupcategory().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getDpiitregistered() != null) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			if (startupApplicationModel.getWebsite() != null && !startupApplicationModel.getWebsite().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getLinkedin() != null && !startupApplicationModel.getLinkedin().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}

			detailsPercent = (int) Math.round(moduleDividentValue);

			// Funding And Financials
			dividentValue = 11.11;
			moduleDividentValue = 0;
			if (startupApplicationModel.getPrefinvestortype() != null
					&& !startupApplicationModel.getPrefinvestortype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getInvestticketsize() != null
					&& !startupApplicationModel.getInvestticketsize().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getInvestmentinstrumenttype() != null
					&& !startupApplicationModel.getInvestmentinstrumenttype().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getRevenustage() != null
					&& !startupApplicationModel.getRevenustage().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getAnnualrevenue() != null
					&& !startupApplicationModel.getAnnualrevenue().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMonthlyburnrate() != null
					&& !startupApplicationModel.getMonthlyburnrate().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getTotalfundsraised() != null
					&& !startupApplicationModel.getTotalfundsraised().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			List<StartupFundHistoryTanseedModel> startupFundHistoryTanseedList = startupFundHistoryTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundHistoryTanseedList != null && startupFundHistoryTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}

			List<StartupFundingProgramsTanseedModel> startupFundingProgramsTanseedList = startupFundingProgramsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundingProgramsTanseedList != null && startupFundingProgramsTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			fundingFinancialsPercent = (int) Math.round(moduleDividentValue);

			// Team Info
			dividentValue = 50;
			moduleDividentValue = 0;
			List<StartupFoundersTanseedModel> startupFoundersTanseedList = startupFoundersTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFoundersTanseedList != null && startupFoundersTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}

			List<StartupAdvisoriesTanseedModel> startupAdvisoriesTanseedList = startupAdvisoriesTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupAdvisoriesTanseedList != null && startupAdvisoriesTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			teamInfoPercent = (int) Math.round(moduleDividentValue);

			// Incubator Acc Program
			dividentValue = 50;
			moduleDividentValue = 0;

			if (startupApplicationModel.getCurrentlyincubated() != null) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getReceivingsupport() != null) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			incAccDetailsPercent = (int) Math.round(moduleDividentValue);

			// Product and Market
			dividentValue = 20;
			moduleDividentValue = 0;
			if (startupApplicationModel.getAbout() != null && !startupApplicationModel.getAbout().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getPatented() != null) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getTechnologystack() != null
					&& !startupApplicationModel.getTechnologystack().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMarketanalysis() != null
					&& !startupApplicationModel.getMarketanalysis().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			List<StartupProductsTanseedModel> startupProductsTanseedList = startupProductsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupProductsTanseedList != null && startupProductsTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			productMarketPercent = (int) Math.round(moduleDividentValue);

			// business model
			dividentValue = 33.33;
			moduleDividentValue = 0;
			if (startupApplicationModel.getBusinessmodel() != null
					&& !startupApplicationModel.getBusinessmodel().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getRevenuegenerationmodel() != null
					&& !startupApplicationModel.getRevenuegenerationmodel().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMarketingstrategy() != null
					&& !startupApplicationModel.getMarketingstrategy().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			businessStrategyPercent = (int) Math.round(moduleDividentValue);

			// traction
			dividentValue = 20;
			moduleDividentValue = 0;
			if (startupApplicationModel.getNoofcustomers() != null
					&& !startupApplicationModel.getNoofcustomers().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getGrowthrate() != null && !startupApplicationModel.getGrowthrate().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getMajorachievements() != null
					&& !startupApplicationModel.getMajorachievements().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getTestimonial() != null
					&& !startupApplicationModel.getTestimonial().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}

			List<StartupTractionsTanseedModel> startupTractionsTanseedList = startupTractionsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupTractionsTanseedList != null && startupTractionsTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			tractionPercent = (int) Math.round(moduleDividentValue);

			// funding utilization
			dividentValue = 50;
			moduleDividentValue = 0;
			if (startupApplicationModel.getPreviousfundingrounds() != null
					&& !startupApplicationModel.getPreviousfundingrounds().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			List<StartupFundDetailsTanseedModel> startupFundDetailsTanseedList = startupFundDetailsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
			if (startupFundDetailsTanseedList != null && startupFundDetailsTanseedList.size() > 0) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			fundingUtilPercent = (int) Math.round(moduleDividentValue);

			// supporting docs
			dividentValue = 14.28;
			moduleDividentValue = 0;
			if (startupApplicationModel.getPitchdeckname() != null
					&& !startupApplicationModel.getPitchdeckname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			} else {
				enableSubmitButton = 0;
			}
			if (startupApplicationModel.getFinancialprojectionsname() != null
					&& !startupApplicationModel.getFinancialprojectionsname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getUserdataname() != null
					&& !startupApplicationModel.getUserdataname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getAnalysisreportname() != null
					&& !startupApplicationModel.getAnalysisreportname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getSupportingdocname() != null
					&& !startupApplicationModel.getSupportingdocname().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getElevatorpitch() != null
					&& !startupApplicationModel.getElevatorpitch().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			if (startupApplicationModel.getVideopitchlink() != null
					&& !startupApplicationModel.getVideopitchlink().isEmpty()) {
				moduleDividentValue = moduleDividentValue + dividentValue;
			}
			documentsPercent = (int) Math.round(moduleDividentValue);
			if (startupApplicationModel.isEdit()) {
				if (enableSubmitButton == 1) {
					enableTanseedButton = 1;
				}
			} else {
				enableTanseedButton = 2;
			}
			if (startupApplicationModel.getApplicationno() != null
					&& !startupApplicationModel.getApplicationno().isEmpty()) {
				applicationNo = startupApplicationModel.getApplicationno();
			}
		}

		startupAllDetailsDTO = StartupAllDetailsDTO.builder().detailsPercent(detailsPercent)
				.fundingFinancialsPercent(fundingFinancialsPercent).teamInfoPercent(teamInfoPercent)
				.incAccDetailsPercent(incAccDetailsPercent).productMarketPercent(productMarketPercent)
				.businessStrategyPercent(businessStrategyPercent).tractionPercent(tractionPercent)
				.fundingUtilPercent(fundingUtilPercent).documentsPercent(documentsPercent).applicationNo(applicationNo)
				.enableSubmitButton(enableSubmitButton).enableTanseedButton(enableTanseedButton).build();

		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);
		if (fundingProgramVersionConfigModel != null) {
			ZonedDateTime lastRegDate = fundingProgramVersionConfigModel.getExpirationtimestamp();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy");

			int day = lastRegDate.getDayOfMonth();
			String monthYear = lastRegDate.format(formatter).toUpperCase();

			String dayWithOrdinal = addOrdinalSuffix(day);

			String finalFormattedDate = monthYear.replaceFirst(" ", " " + dayWithOrdinal + ", ");
			startupAllDetailsDTO.setTanseedRegEndDate(finalFormattedDate);
			startupAllDetailsDTO.setCurrentVersion(fundingProgramVersionConfigModel.getVersion());

		}

		String startupStatus = getStartupStatus(id);
		startupAllDetailsDTO.setStartupStatus(startupStatus);

		return startupAllDetailsDTO;
	}

	private static String addOrdinalSuffix(int day) {
		if (day >= 11 && day <= 13) {
			return day + "th";
		}
		switch (day % 10) {
		case 1:
			return day + "st";
		case 2:
			return day + "nd";
		case 3:
			return day + "rd";
		default:
			return day + "th";
		}
	}

	public ResponseEntity<ResponseDTO> fundingAndFinancialsSave(
			StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now()).active(true)
					.modifiedtimestamp(null).tentativevaluation(startupFundingAndFinancialsDTO.getTentativeValuation())
					.prefinvestortype(startupFundingAndFinancialsDTO.getPreferredInvestorType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getPreferredInvestorType())
							: null)
					.investticketsize(startupFundingAndFinancialsDTO.getInvestTicketSize())
					.investmentinstrumenttype(startupFundingAndFinancialsDTO.getInvestmentInstrumentType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getInvestmentInstrumentType())
							: null)
					.revenustage(startupFundingAndFinancialsDTO.getRevenueStage())
					.annualrevenue(startupFundingAndFinancialsDTO.getAnnualRevenue())
					.monthlyburnrate(startupFundingAndFinancialsDTO.getMonthlyBurnRate())
					.totalfundsraised(startupFundingAndFinancialsDTO.getTotalFundsRaised()).edit(true).build();
		} else {
			startupApplicationTanseedModel
					.setTentativevaluation(startupFundingAndFinancialsDTO.getTentativeValuation());
			startupApplicationTanseedModel
					.setPrefinvestortype(startupFundingAndFinancialsDTO.getPreferredInvestorType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getPreferredInvestorType())
							: null);
			startupApplicationTanseedModel.setInvestticketsize(startupFundingAndFinancialsDTO.getInvestTicketSize());
			startupApplicationTanseedModel
					.setInvestmentinstrumenttype(startupFundingAndFinancialsDTO.getInvestmentInstrumentType() != null
							? String.join("#", startupFundingAndFinancialsDTO.getInvestmentInstrumentType())
							: null);
			startupApplicationTanseedModel.setRevenustage(startupFundingAndFinancialsDTO.getRevenueStage());
			startupApplicationTanseedModel.setAnnualrevenue(startupFundingAndFinancialsDTO.getAnnualRevenue());
			startupApplicationTanseedModel.setMonthlyburnrate(startupFundingAndFinancialsDTO.getMonthlyBurnRate());
			startupApplicationTanseedModel.setTotalfundsraised(startupFundingAndFinancialsDTO.getTotalFundsRaised());
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
		}
		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		if (startupFundingAndFinancialsDTO.getStartupFundingPrograms() != null
				&& startupFundingAndFinancialsDTO.getStartupFundingPrograms().size() > 0) {

			List<StartupFundingProgramsTanseedModel> startupFundingProgramsTanseedModelList = new ArrayList<StartupFundingProgramsTanseedModel>();
			for (StartupFundingProgramsDTO startupFundingProgramsDTO : startupFundingAndFinancialsDTO
					.getStartupFundingPrograms()) {

				StartupFundingProgramsTanseedModel startupFundingProgramsTanseedModel = StartupFundingProgramsTanseedModel
						.builder().startupapplicationid(startupApplicationTanseedModel.getId())
						.id(startupFundingProgramsDTO.getId()).type(startupFundingProgramsDTO.getType())
						.partner(startupFundingProgramsDTO.getPartner()).active(true)
						.program(startupFundingProgramsDTO.getProgram()).build();
				startupFundingProgramsTanseedModelList.add(startupFundingProgramsTanseedModel);
			}

			startupFundingProgramsTanseedRepository.saveAll(startupFundingProgramsTanseedModelList);

			ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
			DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
			WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder()
					.active(true).createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft))
					.startupid(userModel.getId())
					.activity("Funding and Financial Details Updated by " + userModel.getName()).createdtimestamp(zdt)
					.build();
			workflowTanseedActivityRepository.save(workflowTanseedActivityModel);
		}

		if (startupFundingAndFinancialsDTO.getFundHistory() != null
				&& startupFundingAndFinancialsDTO.getFundHistory().size() > 0) {

			java.util.List<StartupFundHistoryTanseedModel> startupFundHistoryModelTanseedList = new ArrayList<StartupFundHistoryTanseedModel>();
			for (StartupFundHistoryDTO startupFundHistoryDTO : startupFundingAndFinancialsDTO.getFundHistory()) {

				StartupFundHistoryTanseedModel startupFundHistoryModel = StartupFundHistoryTanseedModel.builder()
						.startupapplicationid(startupApplicationTanseedModel.getId()).id(startupFundHistoryDTO.getId())
						.active(true).fundraised(startupFundHistoryDTO.getFundRaised())
						.instrumenttype(startupFundHistoryDTO.getInstrumentType())
						.organisationname(startupFundHistoryDTO.getOrganisationName()).build();
				startupFundHistoryModelTanseedList.add(startupFundHistoryModel);
			}

			startupFundHistoryTanseedRepository.saveAll(startupFundHistoryModelTanseedList);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> incubationAccProgramSave(
			StartupIncubationAccProgramDTO startupIncubationAccProgramDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
					.active(true).modifiedtimestamp(null)
					.currentlyincubated(startupIncubationAccProgramDTO.getCurrentlyIncubated())
					.incubationcentername(startupIncubationAccProgramDTO.getIncubationCenterName())
					.receivingsupport(startupIncubationAccProgramDTO.getReceivingSupport()).build();
		} else {
			startupApplicationTanseedModel
					.setCurrentlyincubated(startupIncubationAccProgramDTO.getCurrentlyIncubated());
			startupApplicationTanseedModel
					.setIncubationcentername(startupIncubationAccProgramDTO.getIncubationCenterName());
			startupApplicationTanseedModel.setReceivingsupport(startupIncubationAccProgramDTO.getReceivingSupport());
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
		}

		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);
		if (startupIncubationAccProgramDTO.getOrganizationalSupport() != null
				&& startupIncubationAccProgramDTO.getOrganizationalSupport().size() > 0) {

			List<StartupOrganizationalSupportTanseedModel> startupOrganizationalSupportTanseedList = new ArrayList<StartupOrganizationalSupportTanseedModel>();
			for (StartupSupportOrganisationDTO startupSupportOrganisationDTO : startupIncubationAccProgramDTO
					.getOrganizationalSupport()) {

				StartupOrganizationalSupportTanseedModel startupOrganizationalSupportTanseedModel = StartupOrganizationalSupportTanseedModel
						.builder().startupapplicationid(startupApplicationTanseedModel.getId())
						.id(startupSupportOrganisationDTO.getId()).active(true)
						.organisationname(startupSupportOrganisationDTO.getOrganisationName())
						.natureofsupport(startupSupportOrganisationDTO.getNatureOfSupport()).build();
				startupOrganizationalSupportTanseedList.add(startupOrganizationalSupportTanseedModel);
			}
//			List<StartupOrganizationalSupportModel> existingStartupOrganizationalSupportModelList = startupOrganizationalSupportTanseedRepository
//					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);
//			activityUtil.startupOrganizationalSupportActivitySave(existingStartupOrganizationalSupportModelList);

			startupOrganizationalSupportTanseedRepository.saveAll(startupOrganizationalSupportTanseedList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Incubation / Acceleration Details Updated by " + userModel.getName()).createdtimestamp(zdt)
				.build();
		workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> productAndMarketSave(StartupProductAndMarketDTO startupProductAndMarketDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
					.active(true).modifiedtimestamp(null).about(startupProductAndMarketDTO.getAbout())
					.intellectualprops(startupProductAndMarketDTO.getIntellectualProps())
					.marketanalysis(startupProductAndMarketDTO.getMarketAnalysis())
					.technologystack(startupProductAndMarketDTO.getTechnologyStack() != null
							? String.join(",", startupProductAndMarketDTO.getTechnologyStack())
							: null)
					.patented(startupProductAndMarketDTO.getIntellectualProps()).build();
		} else {
			startupApplicationTanseedModel.setAbout(startupProductAndMarketDTO.getAbout());
			startupApplicationTanseedModel.setIntellectualprops(startupProductAndMarketDTO.getIntellectualProps());
			startupApplicationTanseedModel.setMarketanalysis(startupProductAndMarketDTO.getMarketAnalysis());
			startupApplicationTanseedModel.setTechnologystack(startupProductAndMarketDTO.getTechnologyStack() != null
					? String.join(",", startupProductAndMarketDTO.getTechnologyStack())
					: null);
			startupApplicationTanseedModel.setPatented(startupProductAndMarketDTO.getIntellectualProps());
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
		}

		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		if (startupProductAndMarketDTO.getProducts() != null && startupProductAndMarketDTO.getProducts().size() > 0) {
			List<StartupProductsTanseedModel> startupProductsTanseedModelList = new ArrayList<StartupProductsTanseedModel>();
			for (StartupProductsDTO startupProductsDTO : startupProductAndMarketDTO.getProducts()) {

				StartupProductsTanseedModel existingStartupProductsModel = startupProductsTanseedRepository
						.findByIdAndActive(startupProductsDTO.getId(), true);

				String productFileName = "";
				if (startupProductsDTO.getProductImage() != null
						&& startupProductsDTO.getProductImage() instanceof byte[]
						&& startupProductsDTO.getProductImage().length > 0) {

					if (!Arrays.equals(startupProductsDTO.getProductImage(), "something".getBytes())) {
						ByteArrayInputStream targetStream = new ByteArrayInputStream(
								startupProductsDTO.getProductImage());

						try {
							if (!awsUtil.checkFileSize(targetStream))
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
						}

						if (startupProductsDTO.getProductImageName() != null) {
							if (startupProductsDTO.getProductImageName().isEmpty()
									|| !startupProductsDTO.getProductImageName().contains(".")) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
							}
						} else {
							throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
						}

						String fullFileName = startupProductsDTO.getProductImageName();
						String[] fileArray = fullFileName.split("[.]");
						String fileName = fileArray[0];
						String fileFormat = fileArray[1];

						try {
							productFileName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
									"profile");
						} catch (Exception e) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						}
						if (productFileName.isEmpty()) {
							throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
						} else {
							if (existingStartupProductsModel != null
									&& existingStartupProductsModel.getProductimagename() != null
									&& !existingStartupProductsModel.getProductimagename().isEmpty()) {
								try {
									awsUtil.copyAndTrashBucketObject(existingStartupProductsModel.getProductimagename(),
											existingStartupProductsModel.getProductimagename(), "profile");
								} catch (Exception e) {
									logger.warn("File Not Found to remove from AWS :: "
											+ existingStartupProductsModel.getProductimagename());
								}
							}
						}
					} else {
						if (existingStartupProductsModel.getProductimagename() != null
								&& !existingStartupProductsModel.getProductimagename().isEmpty()) {
							productFileName = existingStartupProductsModel.getProductimagename();
						}
					}
				}

				StartupProductsTanseedModel startupProductsTanseedModel = StartupProductsTanseedModel.builder()
						.id(startupProductsDTO.getId()).name(startupProductsDTO.getName()).active(true)
						.startupapplicationid(startupApplicationTanseedModel.getId()).link(startupProductsDTO.getLink())
						.productimagename(productFileName).productroadmap(startupProductsDTO.getProductRoadMap())
						.build();
				startupProductsTanseedModelList.add(startupProductsTanseedModel);
			}

			startupProductsTanseedRepository.saveAll(startupProductsTanseedModelList);

			ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
			DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
			WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder()
					.active(true).createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft))
					.startupid(userModel.getId())
					.activity("Product and Market Fit Details Updated by " + userModel.getName()).createdtimestamp(zdt)
					.build();

			workflowTanseedActivityRepository.save(workflowTanseedActivityModel);
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> tractionAndAchievementSave(
			StartupTractionAndAchievementDTO startupTractionAndAchievementDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
					.active(true).modifiedtimestamp(null)
					.noofcustomers(startupTractionAndAchievementDTO.getNoOfCustomers())
					.growthrate(startupTractionAndAchievementDTO.getGrowthRate())
					.majorachievements(startupTractionAndAchievementDTO.getMajorAchievements())
					.testimonial(startupTractionAndAchievementDTO.getTestimonial()).build();
		} else {
			startupApplicationTanseedModel.setNoofcustomers(startupTractionAndAchievementDTO.getNoOfCustomers());
			startupApplicationTanseedModel.setGrowthrate(startupTractionAndAchievementDTO.getGrowthRate());
			startupApplicationTanseedModel
					.setMajorachievements(startupTractionAndAchievementDTO.getMajorAchievements());
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationTanseedModel.setTestimonial(startupTractionAndAchievementDTO.getTestimonial());
		}
		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		/*
		 * if (startupTractionAndAchievementDTO.getCustomerTestimonials() != null &&
		 * startupTractionAndAchievementDTO.getCustomerTestimonials().size() > 0) {
		 * 
		 * List<StartupCustomerTestimonialModel> startupCustomerTestimonialModelList =
		 * new ArrayList<StartupCustomerTestimonialModel>(); for
		 * (StartupCustomerTestimonialDTO startupCustomerTestimonialDTO :
		 * startupTractionAndAchievementDTO .getCustomerTestimonials()) {
		 * 
		 * StartupCustomerTestimonialModel startupCustomerTestimonialModel =
		 * StartupCustomerTestimonialModel
		 * .builder().startupapplicationid(startupApplicationModel.getId())
		 * .id(startupCustomerTestimonialDTO.getId()).active(true)
		 * .customerName(startupCustomerTestimonialDTO.getCustomerName())
		 * .testimonial(startupCustomerTestimonialDTO.getTestimonial()).build();
		 * startupCustomerTestimonialModelList.add(startupCustomerTestimonialModel); }
		 * startupCustomerTestimonialRepository.saveAll(
		 * startupCustomerTestimonialModelList); }
		 */

		if (startupTractionAndAchievementDTO.getTractions() != null
				&& startupTractionAndAchievementDTO.getTractions().size() > 0) {
			List<StartupTractionsTanseedModel> startupTractionsTanseedModelList = new ArrayList<StartupTractionsTanseedModel>();
			for (StartupTractionsDTO startupTractions : startupTractionAndAchievementDTO.getTractions()) {
				StartupTractionsTanseedModel startupTractionsTanseedModel = StartupTractionsTanseedModel.builder()
						.active(true).id(startupTractions.getId()).name(startupTractions.getName())
						.type(startupTractions.getType()).startupapplicationid(startupApplicationTanseedModel.getId())
						.build();
				startupTractionsTanseedModelList.add(startupTractionsTanseedModel);
			}
//			List<StartupTractionsModel> existingStartupTractionsModelList = startupTractionsRepository
//					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);
//			activityUtil.startupTractionsActivitySave(existingStartupTractionsModelList);

			startupTractionsTanseedRepository.saveAll(startupTractionsTanseedModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Traction and Achievement Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> fundingUtilisationSave(
			StartupFundingUtilisationDTO startupFundingUtilisationDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
					.active(true).modifiedtimestamp(null)
					.previousfundingrounds(startupFundingUtilisationDTO.getPreviousFundingRounds()).build();
		} else {
			startupApplicationTanseedModel
					.setPreviousfundingrounds(startupFundingUtilisationDTO.getPreviousFundingRounds() != null
							? String.join("#", startupFundingUtilisationDTO.getPreviousFundingRounds())
							: null);
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
		}
		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		if (startupFundingUtilisationDTO.getFundPurposeAmount() != null
				&& startupFundingUtilisationDTO.getFundPurposeAmount().size() > 0) {

			List<StartupFundDetailsTanseedModel> startupFundDetailsTanseedModelList = new ArrayList<StartupFundDetailsTanseedModel>();
			for (StartupFundDetailsDTO startupFundDetailsDTO : startupFundingUtilisationDTO.getFundPurposeAmount()) {

				StartupFundDetailsTanseedModel startupFundDetailsTanseedModel = StartupFundDetailsTanseedModel.builder()
						.startupapplicationid(startupApplicationTanseedModel.getId()).id(startupFundDetailsDTO.getId())
						.active(true).purpose(startupFundDetailsDTO.getPurpose())
						.amount(startupFundDetailsDTO.getFundAmount()).build();
				startupFundDetailsTanseedModelList.add(startupFundDetailsTanseedModel);
			}

			startupFundDetailsTanseedRepository.saveAll(startupFundDetailsTanseedModelList);
		}

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Funding Utilization Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> supportingDocsSave(StartupSupportingDocDTO startupSupportingDocDTO) {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		String pitchDeckName = "";
		if (startupApplicationTanseedModel != null && startupSupportingDocDTO.getPitchDeck() != null
				&& startupSupportingDocDTO.getPitchDeck() instanceof byte[]
				&& startupSupportingDocDTO.getPitchDeck().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getPitchDeck(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupSupportingDocDTO.getPitchDeck());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getPitchDeckName() != null) {
					if (startupSupportingDocDTO.getPitchDeckName().isEmpty()
							|| !startupSupportingDocDTO.getPitchDeckName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}
				String fullFileName = startupSupportingDocDTO.getPitchDeckName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					pitchDeckName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (pitchDeckName.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationTanseedModel.getPitchdeckname() != null
							&& !startupApplicationTanseedModel.getPitchdeckname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationTanseedModel.getPitchdeckname(),
									startupApplicationTanseedModel.getPitchdeckname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationTanseedModel.getPitchdeckname());
						}
					}
				}
			} else {
				pitchDeckName = startupApplicationTanseedModel.getPitchdeckname();
			}
		}

		String financialProjections = "";
		if (startupApplicationTanseedModel != null && startupSupportingDocDTO.getFinancialProjections() != null
				&& startupSupportingDocDTO.getFinancialProjections() instanceof byte[]
				&& startupSupportingDocDTO.getFinancialProjections().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getFinancialProjections(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getFinancialProjections());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getFinancialProjectionsName() != null) {
					if (startupSupportingDocDTO.getFinancialProjectionsName().isEmpty()
							|| !startupSupportingDocDTO.getFinancialProjectionsName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getFinancialProjectionsName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					financialProjections = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
							"profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (financialProjections.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationTanseedModel.getFinancialprojectionsname() != null
							&& !startupApplicationTanseedModel.getFinancialprojectionsname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(
									startupApplicationTanseedModel.getFinancialprojectionsname(),
									startupApplicationTanseedModel.getFinancialprojectionsname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationTanseedModel.getFinancialprojectionsname());
						}
					}
				}
			} else {
				if (startupApplicationTanseedModel != null
						&& startupApplicationTanseedModel.getFinancialprojectionsname() != null
						&& !startupApplicationTanseedModel.getFinancialprojectionsname().isEmpty()) {
					financialProjections = startupApplicationTanseedModel.getFinancialprojectionsname();
				}
			}
		}

		String userData = "";
		if (startupApplicationTanseedModel != null && startupSupportingDocDTO.getUserData() != null
				&& startupSupportingDocDTO.getUserData() instanceof byte[]
				&& startupSupportingDocDTO.getUserData().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getUserData(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(startupSupportingDocDTO.getUserData());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getUserDataName() != null) {
					if (startupSupportingDocDTO.getUserDataName().isEmpty()
							|| !startupSupportingDocDTO.getUserDataName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getUserDataName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					userData = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (userData.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationTanseedModel.getUserdataname() != null
							&& !startupApplicationTanseedModel.getUserdataname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationTanseedModel.getUserdataname(),
									startupApplicationTanseedModel.getUserdataname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationTanseedModel.getUserdataname());
						}
					}
				}
			} else {
				if (startupApplicationTanseedModel != null && startupApplicationTanseedModel.getUserdataname() != null
						&& !startupApplicationTanseedModel.getUserdataname().isEmpty()) {
					userData = startupApplicationTanseedModel.getUserdataname();
				}
			}
		}

		String analysisReport = "";
		if (startupApplicationTanseedModel != null && startupSupportingDocDTO.getAnalysisReport() != null
				&& startupSupportingDocDTO.getAnalysisReport() instanceof byte[]
				&& startupSupportingDocDTO.getAnalysisReport().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getAnalysisReport(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getAnalysisReport());

				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getAnalysisReportName() != null) {
					if (startupSupportingDocDTO.getAnalysisReportName().isEmpty()
							|| !startupSupportingDocDTO.getAnalysisReportName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getAnalysisReportName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					analysisReport = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (analysisReport.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationTanseedModel.getAnalysisreportname() != null
							&& !startupApplicationTanseedModel.getAnalysisreportname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationTanseedModel.getAnalysisreportname(),
									startupApplicationTanseedModel.getAnalysisreportname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationTanseedModel.getAnalysisreportname());
						}
					}
				}
			} else {
				if (startupApplicationTanseedModel != null
						&& startupApplicationTanseedModel.getAnalysisreportname() != null
						&& !startupApplicationTanseedModel.getAnalysisreportname().isEmpty()) {
					analysisReport = startupApplicationTanseedModel.getAnalysisreportname();
				}
			}
		}

		String supportingDoc = "";
		if (startupApplicationTanseedModel != null && startupSupportingDocDTO.getSupportingDoc() != null
				&& startupSupportingDocDTO.getSupportingDoc() instanceof byte[]
				&& startupSupportingDocDTO.getSupportingDoc().length > 0) {

			if (!Arrays.equals(startupSupportingDocDTO.getSupportingDoc(), "something".getBytes())) {
				ByteArrayInputStream targetStream = new ByteArrayInputStream(
						startupSupportingDocDTO.getSupportingDoc());
				try {
					if (!awsUtil.checkFileSize(targetStream))
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
				}
				if (startupSupportingDocDTO.getSupportingDocName() != null) {
					if (startupSupportingDocDTO.getSupportingDocName().isEmpty()
							|| !startupSupportingDocDTO.getSupportingDocName().contains(".")) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
					}
				} else {
					throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);
				}

				String fullFileName = startupSupportingDocDTO.getSupportingDocName();
				String[] fileArray = fullFileName.split("[.]");
				String fileName = fileArray[0];
				String fileFormat = fileArray[1];
				try {
					supportingDoc = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(), "profile");
				} catch (Exception e) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				}

				if (supportingDoc.isEmpty()) {
					throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
				} else {
					if (startupApplicationTanseedModel.getSupportingdocname() != null
							&& !startupApplicationTanseedModel.getSupportingdocname().isEmpty()) {
						try {
							awsUtil.copyAndTrashBucketObject(startupApplicationTanseedModel.getSupportingdocname(),
									startupApplicationTanseedModel.getSupportingdocname(), "profile");
						} catch (Exception e) {
							logger.warn("File Not Found to remove from AWS :: "
									+ startupApplicationTanseedModel.getSupportingdocname());
						}
					}
				}
			} else {
				if (startupApplicationTanseedModel != null
						&& startupApplicationTanseedModel.getSupportingdocname() != null
						&& !startupApplicationTanseedModel.getSupportingdocname().isEmpty()) {
					supportingDoc = startupApplicationTanseedModel.getSupportingdocname();
				}
			}
		}

		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
					.active(true).modifiedtimestamp(null).pitchdeckname(pitchDeckName)
					.elevatorpitch(startupSupportingDocDTO.getElevatorPitch())
					.videopitchlink(startupSupportingDocDTO.getVideoPitchLink())
					.financialprojectionsname(financialProjections).userdataname(userData)
					.analysisreportname(analysisReport).supportingdocname(supportingDoc).build();
		} else {
			startupApplicationTanseedModel.setPitchdeckname(pitchDeckName);
			startupApplicationTanseedModel.setElevatorpitch(startupSupportingDocDTO.getElevatorPitch());
			startupApplicationTanseedModel.setVideopitchlink(startupSupportingDocDTO.getVideoPitchLink());
			startupApplicationTanseedModel.setFinancialprojectionsname(financialProjections);
			startupApplicationTanseedModel.setUserdataname(userData);
			startupApplicationTanseedModel.setAnalysisreportname(analysisReport);
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
			startupApplicationTanseedModel.setSupportingdocname(supportingDoc);
		}
		startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Documents Updated by " + userModel.getName()).createdtimestamp(zdt).build();
		workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<StartupFundingAndFinancialsDTO> fundingAndFinancialsGet() {

		StartupFundingAndFinancialsDTO startupFundingAndFinancialsDTO = new StartupFundingAndFinancialsDTO();
		List<StartupFundHistoryDTO> startupFundHistoryDTOList = new ArrayList<StartupFundHistoryDTO>();
		List<StartupFundingProgramsDTO> startupFundingProgramsDTOList = new ArrayList<StartupFundingProgramsDTO>();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {

			startupFundingAndFinancialsDTO = StartupFundingAndFinancialsDTO.builder()
					.id(startupApplicationTanseedModel.getId()).userId(startupApplicationTanseedModel.getUserid())
					.tentativeValuation(startupApplicationTanseedModel.getTentativevaluation())
					.preferredInvestorType(startupApplicationTanseedModel.getPrefinvestortype() != null
							? Arrays.asList(startupApplicationTanseedModel.getPrefinvestortype().split("#"))
							: null)
					.investTicketSize(startupApplicationTanseedModel.getInvestticketsize())
					.investmentInstrumentType(startupApplicationTanseedModel.getInvestmentinstrumenttype() != null
							? Arrays.asList(startupApplicationTanseedModel.getInvestmentinstrumenttype().split("#"))
							: null)
					.revenueStage(startupApplicationTanseedModel.getRevenustage())
					.annualRevenue(startupApplicationTanseedModel.getAnnualrevenue())
					.monthlyBurnRate(startupApplicationTanseedModel.getMonthlyburnrate())
					.totalFundsRaised(startupApplicationTanseedModel.getTotalfundsraised()).build();

			startupFundingAndFinancialsDTO.setEditForm(startupApplicationTanseedModel.isEdit());

			List<StartupFundingProgramsTanseedModel> startupFundingProgramsTanseedList = startupFundingProgramsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);

			if (startupFundingProgramsTanseedList != null && startupFundingProgramsTanseedList.size() > 0) {
				for (StartupFundingProgramsTanseedModel startupFundingProgramsTanseed : startupFundingProgramsTanseedList) {

					StartupFundingProgramsDTO startupFundingPrograms = StartupFundingProgramsDTO.builder()
							.id(startupFundingProgramsTanseed.getId()).type(startupFundingProgramsTanseed.getType())
							.partner(startupFundingProgramsTanseed.getPartner())
							.Program(startupFundingProgramsTanseed.getProgram()).build();

					startupFundingProgramsDTOList.add(startupFundingPrograms);
				}
				startupFundingAndFinancialsDTO.setStartupFundingPrograms(startupFundingProgramsDTOList);
			}

			List<StartupFundHistoryTanseedModel> startupFundHistoryTanseedList = startupFundHistoryTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);

			if (startupFundHistoryTanseedList != null && startupFundHistoryTanseedList.size() > 0) {
				for (StartupFundHistoryTanseedModel startupFundHistoryTanseedModel : startupFundHistoryTanseedList) {
					StartupFundHistoryDTO startupFundHistoryDTO = StartupFundHistoryDTO.builder()
							.id(startupFundHistoryTanseedModel.getId())
							.fundRaised(startupFundHistoryTanseedModel.getFundraised())
							.organisationName(startupFundHistoryTanseedModel.getOrganisationname())
							.instrumentType(startupFundHistoryTanseedModel.getInstrumenttype()).build();

					startupFundHistoryDTOList.add(startupFundHistoryDTO);
				}
				startupFundingAndFinancialsDTO.setFundHistory(startupFundHistoryDTOList);
			}

		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupFundingAndFinancialsDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupFundingAndFinancialsDTO>(startupFundingAndFinancialsDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupIncubationAccProgramDTO> incubationAccProgramGet() {

		StartupIncubationAccProgramDTO startupIncubationAccProgram = new StartupIncubationAccProgramDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupIncubationAccProgram = StartupIncubationAccProgramDTO.builder()
					.id(startupApplicationTanseedModel.getId()).userId(startupApplicationTanseedModel.getUserid())
					.currentlyIncubated(startupApplicationTanseedModel.getCurrentlyincubated())
					.incubationCenterName(startupApplicationTanseedModel.getIncubationcentername())
					.receivingSupport(startupApplicationTanseedModel.getReceivingsupport()).build();

			startupIncubationAccProgram.setEditForm(startupApplicationTanseedModel.isEdit());

			List<StartupSupportOrganisationDTO> organizationalSupportDTOlist = new ArrayList<StartupSupportOrganisationDTO>();
			List<StartupOrganizationalSupportTanseedModel> startupOrganizationalSupportTanseedList = startupOrganizationalSupportTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);

			if (startupOrganizationalSupportTanseedList != null && startupOrganizationalSupportTanseedList.size() > 0) {
				for (StartupOrganizationalSupportTanseedModel startupOrganizationalSupport : startupOrganizationalSupportTanseedList) {
					StartupSupportOrganisationDTO startupSupportOrganisationDTO = StartupSupportOrganisationDTO
							.builder().id(startupOrganizationalSupport.getId())
							.natureOfSupport(startupOrganizationalSupport.getNatureofsupport())
							.organisationName(startupOrganizationalSupport.getOrganisationname()).build();

					organizationalSupportDTOlist.add(startupSupportOrganisationDTO);
				}
				startupIncubationAccProgram.setOrganizationalSupport(organizationalSupportDTOlist);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupIncubationAccProgram.setResponse(responseDTO);

		return new ResponseEntity<StartupIncubationAccProgramDTO>(startupIncubationAccProgram, HttpStatus.OK);
	}

	public ResponseEntity<StartupProductAndMarketDTO> productAndMarketGet() {

		StartupProductAndMarketDTO startupProductAndMarketDTO = new StartupProductAndMarketDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupProductAndMarketDTO = StartupProductAndMarketDTO.builder().id(startupApplicationTanseedModel.getId())
					.userid(startupApplicationTanseedModel.getUserid()).about(startupApplicationTanseedModel.getAbout())
					.intellectualProps(startupApplicationTanseedModel.getIntellectualprops())
					.marketAnalysis(startupApplicationTanseedModel.getMarketanalysis())
					.technologyStack(startupApplicationTanseedModel.getTechnologystack() != null
							? Arrays.asList(startupApplicationTanseedModel.getTechnologystack().split(","))
							: null)
					.intellectualProps(startupApplicationTanseedModel.getPatented()).build();

			startupProductAndMarketDTO.setEditForm(startupApplicationTanseedModel.isEdit());

			List<StartupProductsDTO> StartupProductsDTOList = new ArrayList<StartupProductsDTO>();
			List<StartupProductsTanseedModel> startupProductsTanseedModelList = startupProductsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);

			if (startupProductsTanseedModelList != null && startupProductsTanseedModelList.size() > 0) {
				for (StartupProductsTanseedModel startupProductsTanseedModel : startupProductsTanseedModelList) {

					StartupProductsDTO startupProductsDTO = StartupProductsDTO.builder()
							.id(startupProductsTanseedModel.getId()).name(startupProductsTanseedModel.getName())
							.link(startupProductsTanseedModel.getLink())
							.productRoadMap(startupProductsTanseedModel.getProductroadmap()).build();

					if (startupProductsTanseedModel.getProductimagename() != null
							&& !startupProductsTanseedModel.getProductimagename().isEmpty()) {

						String fileName = startupProductsTanseedModel.getProductimagename();

						String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
						if (!preSignedFileUrl.isEmpty()) {
							startupProductsDTO.setProductImageName(preSignedFileUrl);
							startupProductsDTO.setProductImage("something".getBytes());
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					StartupProductsDTOList.add(startupProductsDTO);
				}
				startupProductAndMarketDTO.setProducts(StartupProductsDTOList);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupProductAndMarketDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupProductAndMarketDTO>(startupProductAndMarketDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupBusinessStrategyDTO> businessStrategyGet() {

		StartupBusinessStrategyDTO startupBusinessStrategyDTO = new StartupBusinessStrategyDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupBusinessStrategyDTO = StartupBusinessStrategyDTO.builder().id(startupApplicationTanseedModel.getId())
					.userid(startupApplicationTanseedModel.getUserid())
					.businessModel(startupApplicationTanseedModel.getBusinessmodel())
					.revenueGenerationModel(startupApplicationTanseedModel.getRevenuegenerationmodel())
					.marketingStrategy(startupApplicationTanseedModel.getMarketingstrategy()).build();

			startupBusinessStrategyDTO.setEditForm(startupApplicationTanseedModel.isEdit());

		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupBusinessStrategyDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupBusinessStrategyDTO>(startupBusinessStrategyDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupTractionAndAchievementDTO> tractionAndAchievementGet() {

		StartupTractionAndAchievementDTO startupTractionAndAchievementDTO = new StartupTractionAndAchievementDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupTractionAndAchievementDTO = StartupTractionAndAchievementDTO.builder()
					.id(startupApplicationTanseedModel.getId()).userId(startupApplicationTanseedModel.getUserid())
					.noOfCustomers(startupApplicationTanseedModel.getNoofcustomers())
					.growthRate(startupApplicationTanseedModel.getGrowthrate())
					.majorAchievements(startupApplicationTanseedModel.getMajorachievements())
					.testimonial(startupApplicationTanseedModel.getTestimonial()).build();

			startupTractionAndAchievementDTO.setEditForm(startupApplicationTanseedModel.isEdit());

			List<StartupTractionsDTO> startupTractionsDTOList = new ArrayList<StartupTractionsDTO>();
			List<StartupTractionsTanseedModel> startupTractionsTanseedList = startupTractionsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);

			if (startupTractionsTanseedList != null && startupTractionsTanseedList.size() > 0) {
				for (StartupTractionsTanseedModel startupTractionsTanseedModel : startupTractionsTanseedList) {

					StartupTractionsDTO startupTractionsDTO = StartupTractionsDTO.builder()
							.id(startupTractionsTanseedModel.getId()).type(startupTractionsTanseedModel.getType())
							.name(startupTractionsTanseedModel.getName()).build();

					startupTractionsDTOList.add(startupTractionsDTO);
				}
				startupTractionAndAchievementDTO.setTractions(startupTractionsDTOList);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupTractionAndAchievementDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupTractionAndAchievementDTO>(startupTractionAndAchievementDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupFundingUtilisationDTO> fundingUtilisationGet() {

		StartupFundingUtilisationDTO startupFundingUtilisationDTO = new StartupFundingUtilisationDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupFundingUtilisationDTO = StartupFundingUtilisationDTO.builder()
					.id(startupApplicationTanseedModel.getId()).userId(startupApplicationTanseedModel.getUserid())
					.previousFundingRounds(startupApplicationTanseedModel.getPreviousfundingrounds()).build();

			startupFundingUtilisationDTO.setEditForm(startupApplicationTanseedModel.isEdit());

			List<StartupFundDetailsDTO> StartupFundDetailsDTOList = new ArrayList<StartupFundDetailsDTO>();
			List<StartupFundDetailsTanseedModel> startupFundDetailsTanseedList = startupFundDetailsTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);

			if (startupFundDetailsTanseedList != null && startupFundDetailsTanseedList.size() > 0) {
				for (StartupFundDetailsTanseedModel sartupFundDetailsTanseedModel : startupFundDetailsTanseedList) {

					StartupFundDetailsDTO startupFundDetailsDTO = StartupFundDetailsDTO.builder()
							.id(sartupFundDetailsTanseedModel.getId())
							.fundAmount(sartupFundDetailsTanseedModel.getAmount())
							.purpose(sartupFundDetailsTanseedModel.getPurpose()).build();

					StartupFundDetailsDTOList.add(startupFundDetailsDTO);
				}
				startupFundingUtilisationDTO.setFundPurposeAmount(StartupFundDetailsDTOList);
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupFundingUtilisationDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupFundingUtilisationDTO>(startupFundingUtilisationDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupTractionsRemove(Long id) {

		startupTractionsTanseedRepository.deactivateStartupTractions(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFoundersRemove(Long id) {

		startupFoundersTanseedRepository.deactivateStartupFounders(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupAdvisoriesRemove(Long id) {

		startupAdvisoriesTanseedRepository.deactivateStartupAdvisories(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFundingProgramsRemove(Long id) {

		startupFundingProgramsTanseedRepository.deactivateStartupFundingPrograms(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFundHistoryRemove(Long id) {

		startupFundHistoryTanseedRepository.deactivateStartupFundHistory(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> teamSave(StartupTeamDTO startupTeamDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).active(true)
					.build();
		}

		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		if (startupTeamDTO.getStartupFounders() != null && startupTeamDTO.getStartupFounders().size() > 0) {

			List<StartupFoundersTanseedModel> startupFoundersModelList = new ArrayList<StartupFoundersTanseedModel>();

			for (StartupFoundersDTO startupFoundersDTO : startupTeamDTO.getStartupFounders()) {

				StartupFoundersTanseedModel startupFoundersTanseedModel = StartupFoundersTanseedModel.builder()
						.startupapplicationid(startupApplicationTanseedModel.getId()).id(startupFoundersDTO.getId())
						.name(startupFoundersDTO.getName()).linkedin(startupFoundersDTO.getLinkedIn())
						.brief(startupFoundersDTO.getBrief()).active(true).build();

				startupFoundersModelList.add(startupFoundersTanseedModel);
				startupFoundersTanseedRepository.saveAll(startupFoundersModelList);
			}

			if (startupTeamDTO.getStartupAdvisories() != null && startupTeamDTO.getStartupAdvisories().size() > 0) {
				List<StartupAdvisoriesTanseedModel> startupAdvisoriesModelList = new ArrayList<StartupAdvisoriesTanseedModel>();
				for (StartupFoundersDTO startupAdvisories : startupTeamDTO.getStartupAdvisories()) {
					StartupAdvisoriesTanseedModel startupAdvisoriesModel = StartupAdvisoriesTanseedModel.builder()
							.id(startupAdvisories.getId()).name(startupAdvisories.getName()).active(true)
							.linkedin(startupAdvisories.getLinkedIn())
							.startupapplicationid(startupApplicationTanseedModel.getId()).build();
					startupAdvisoriesModelList.add(startupAdvisoriesModel);
				}
				startupAdvisoriesTanseedRepository.saveAll(startupAdvisoriesModelList);
			}
			ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
			DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
			WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder()
					.active(true).createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft))
					.startupid(userModel.getId()).activity("Team Details Updated by " + userModel.getName())
					.createdtimestamp(zdt).build();
			workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> businessStrategySave(StartupBusinessStrategyDTO startupBusinessStrategyDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);
		if (startupApplicationTanseedModel == null) {
			startupApplicationTanseedModel = StartupApplicationTanseedModel.builder().id(0).userid(userModel.getId())
					.edit(true).createdby(userModel.getName()).modifiedby(null).createdtimestamp(ZonedDateTime.now())
					.active(true).modifiedtimestamp(null).businessmodel(startupBusinessStrategyDTO.getBusinessModel())
					.revenuegenerationmodel(startupBusinessStrategyDTO.getRevenueGenerationModel())
					.marketingstrategy(startupBusinessStrategyDTO.getMarketingStrategy()).build();
		} else {
			startupApplicationTanseedModel.setBusinessmodel(startupBusinessStrategyDTO.getBusinessModel());
			startupApplicationTanseedModel
					.setRevenuegenerationmodel(startupBusinessStrategyDTO.getRevenueGenerationModel());
			startupApplicationTanseedModel.setMarketingstrategy(startupBusinessStrategyDTO.getMarketingStrategy());
			startupApplicationTanseedModel.setModifiedby(userModel.getName());
			startupApplicationTanseedModel.setModifiedtimestamp(ZonedDateTime.now());
		}
		startupApplicationTanseedModel = startupApplicationTanseedRepository.save(startupApplicationTanseedModel);

		ZonedDateTime zdt = ZonedDateTime.ofInstant(new Date().toInstant(), ZoneId.of("Asia/Kolkata"));
		DateTimeFormatter dft = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
		WorkflowTanseedActivityModel workflowTanseedActivityModel = WorkflowTanseedActivityModel.builder().active(true)
				.createdby(jwtTokenUtil.getUserName()).time(zdt.format(dft)).startupid(userModel.getId())
				.activity("Business Strategy Updated by " + userModel.getName()).createdtimestamp(zdt).build();

		workflowTanseedActivityRepository.save(workflowTanseedActivityModel);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.CREATED);

	}

	public ResponseEntity<StartupTeamDTO> teamGet() {

		StartupTeamDTO startupTeamDTO = new StartupTeamDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupTeamDTO = StartupTeamDTO.builder().id(startupApplicationTanseedModel.getId())
					.userid(startupApplicationTanseedModel.getUserid()).build();

			startupTeamDTO.setEditForm(startupApplicationTanseedModel.isEdit());

			List<StartupFoundersDTO> startupFoundersDTOList = new ArrayList<StartupFoundersDTO>();
			List<StartupFoundersTanseedModel> startupFoundersTanseedModelList = startupFoundersTanseedRepository
					.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);
			if (startupFoundersTanseedModelList != null && startupFoundersTanseedModelList.size() > 0) {
				for (StartupFoundersTanseedModel startupFoundersTanseedModel : startupFoundersTanseedModelList) {
					StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
							.id(startupFoundersTanseedModel.getId()).name(startupFoundersTanseedModel.getName())
							.linkedIn(startupFoundersTanseedModel.getLinkedin())
							.brief(startupFoundersTanseedModel.getBrief()).build();
					startupFoundersDTOList.add(startupFoundersDTO);
				}
				startupTeamDTO.setStartupFounders(startupFoundersDTOList);

				List<StartupFoundersDTO> startupFounderDTOList = new ArrayList<StartupFoundersDTO>();
				List<StartupAdvisoriesTanseedModel> startupAdvisoriesTanseedModelList = startupAdvisoriesTanseedRepository
						.findByStartupapplicationidAndActive(startupApplicationTanseedModel.getId(), true);
				if (startupAdvisoriesTanseedModelList != null && startupAdvisoriesTanseedModelList.size() > 0) {
					for (StartupAdvisoriesTanseedModel startupAdvisoriesModel : startupAdvisoriesTanseedModelList) {
						StartupFoundersDTO startupFoundersDTO = StartupFoundersDTO.builder()
								.id(startupAdvisoriesModel.getId()).name(startupAdvisoriesModel.getName())
								.linkedIn(startupAdvisoriesModel.getLinkedin()).build();

						startupFounderDTOList.add(startupFoundersDTO);
					}
					startupTeamDTO.setStartupAdvisories(startupFounderDTOList);
				}
			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupTeamDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupTeamDTO>(startupTeamDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupSupportingDocDTO> supportingDocGet() {

		StartupSupportingDocDTO startupSupportingDocDTO = new StartupSupportingDocDTO();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		StartupApplicationTanseedModel startupApplicationTanseedModel = startupApplicationTanseedRepository
				.findByUseridAndActive(userModel.getId(), true);

		if (startupApplicationTanseedModel != null) {
			startupSupportingDocDTO = StartupSupportingDocDTO.builder().id(startupApplicationTanseedModel.getId())
					.userid(startupApplicationTanseedModel.getUserid())
					.elevatorPitch(startupApplicationTanseedModel.getElevatorpitch())
					.videoPitchLink(startupApplicationTanseedModel.getVideopitchlink()).build();

			startupSupportingDocDTO.setEditForm(startupApplicationTanseedModel.isEdit());
			if (startupApplicationTanseedModel.getPitchdeckname() != null
					&& !startupApplicationTanseedModel.getPitchdeckname().isEmpty()) {

				String fileName = startupApplicationTanseedModel.getPitchdeckname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setPitchDeckName(preSignedFileUrl);
					startupSupportingDocDTO.setPitchDeck("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationTanseedModel.getFinancialprojectionsname() != null
					&& !startupApplicationTanseedModel.getFinancialprojectionsname().isEmpty()) {

				String fileName = startupApplicationTanseedModel.getFinancialprojectionsname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setFinancialProjectionsName(preSignedFileUrl);
					startupSupportingDocDTO.setFinancialProjections("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationTanseedModel.getUserdataname() != null
					&& !startupApplicationTanseedModel.getUserdataname().isEmpty()) {

				String fileName = startupApplicationTanseedModel.getUserdataname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setUserDataName(preSignedFileUrl);
					startupSupportingDocDTO.setUserData("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationTanseedModel.getAnalysisreportname() != null
					&& !startupApplicationTanseedModel.getAnalysisreportname().isEmpty()) {

				String fileName = startupApplicationTanseedModel.getAnalysisreportname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setAnalysisReportName(preSignedFileUrl);
					startupSupportingDocDTO.setAnalysisReport("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

			if (startupApplicationTanseedModel.getSupportingdocname() != null
					&& !startupApplicationTanseedModel.getSupportingdocname().isEmpty()) {

				String fileName = startupApplicationTanseedModel.getSupportingdocname();

				String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);
				if (!preSignedFileUrl.isEmpty()) {
					startupSupportingDocDTO.setSupportingDocName(preSignedFileUrl);
					startupSupportingDocDTO.setSupportingDoc("something".getBytes());
				} else {
					logger.warn("Get Image File URL Failed " + fileName);
				}
			}

		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupSupportingDocDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupSupportingDocDTO>(startupSupportingDocDTO, HttpStatus.OK);

	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupProductsRemove(Long id) {
		startupProductsTanseedRepository.deactivateStartupProducts(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupFundDetailsRemove(Long id) {
		startupFundDetailsTanseedRepository.deactivateStartupFundDetails(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	@Transactional
	public ResponseEntity<ResponseDTO> startupSupportOrganisationRemove(Long id) {

		startupOrganizationalSupportTanseedRepository.deactivateStartupOrganizationalSupport(id, true);

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<TanseedVersionActionsDTO> tanseedVersionGet() {
		TanseedVersionActionsDTO tanseedVersionActionsDTO = new TanseedVersionActionsDTO();
		int maxPriority = fundingProgramVersionConfigRepository.getMaxOfPriority(8);
		FundingProgramVersionConfigModel fundingProgramVersionConfigModel = fundingProgramVersionConfigRepository
				.findByFundingprogramconfigidAndActiveAndPriority(8, true, maxPriority);

		if (fundingProgramVersionConfigModel != null) {
			ZoneId z = ZoneId.of("Asia/Calcutta");
			ZonedDateTime lastRegDateTime = fundingProgramVersionConfigModel.getExpirationtimestamp();
			ZonedDateTime currentDateTime = ZonedDateTime.now(z);

			if (currentDateTime.isBefore(lastRegDateTime) && !fundingProgramVersionConfigModel.isVersionclosed()) {
				tanseedVersionActionsDTO.setShowTanseedForm(true);
			}
			tanseedVersionActionsDTO.setCurrentVersion(fundingProgramVersionConfigModel.getVersion());
		}
		return new ResponseEntity<TanseedVersionActionsDTO>(tanseedVersionActionsDTO, HttpStatus.OK);
	}
}