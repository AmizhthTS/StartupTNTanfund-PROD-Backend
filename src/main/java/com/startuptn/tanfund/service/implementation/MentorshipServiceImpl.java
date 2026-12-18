package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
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
import com.startuptn.tanfund.dto.AdminRemarksDTO;
import com.startuptn.tanfund.dto.AdminRemarksPageDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupDTO;
import com.startuptn.tanfund.dto.StartupListDTO;
import com.startuptn.tanfund.dto.startup.StartupAdditionalInfoDTO;
import com.startuptn.tanfund.entitymodel.AdditionalInfoHistoryModel;
import com.startuptn.tanfund.entitymodel.AdminMentorshipCycleModel;
import com.startuptn.tanfund.entitymodel.AdminRemarksModel;
import com.startuptn.tanfund.entitymodel.DocumentsModel;
import com.startuptn.tanfund.entitymodel.MentorRemarksModel;
import com.startuptn.tanfund.entitymodel.MentorshipCycleModel;
import com.startuptn.tanfund.entitymodel.PanelRoundsModel;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupBddModel;
import com.startuptn.tanfund.entitymodel.StartupDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupEvaluationStatusModel;
import com.startuptn.tanfund.entitymodel.StartupFddModel;
import com.startuptn.tanfund.entitymodel.StartupLddDetailsModel;
import com.startuptn.tanfund.entitymodel.StartupLddModel;
import com.startuptn.tanfund.entitymodel.StartupPanelRoundModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.StartupStatusHistoryModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.entitymodel.fdd.StartupFddDetailsModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.AdditionalInforHistoryRepository;
import com.startuptn.tanfund.repository.AdminMentorshipCycleRepository;
import com.startuptn.tanfund.repository.DocumentsRepository;
import com.startuptn.tanfund.repository.MentorRemarksRepository;
import com.startuptn.tanfund.repository.MentorshipCycleRepository;
import com.startuptn.tanfund.repository.PanelRoundsRepository;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupBddRepository;
import com.startuptn.tanfund.repository.StartupDocumentsRespository;
import com.startuptn.tanfund.repository.StartupEvaluationStatusRepository;
import com.startuptn.tanfund.repository.StartupFddDetailsRepository;
import com.startuptn.tanfund.repository.StartupFddRepository;
import com.startuptn.tanfund.repository.StartupLddDetailsRepository;
import com.startuptn.tanfund.repository.StartupLddRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsJuryRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundQuestionsRepository;
import com.startuptn.tanfund.repository.StartupPanelRoundRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.StartupStatusHistoryRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.MentorshipService;
import com.startuptn.tanfund.util.AWSUtil;
import com.startuptn.tanfund.util.EmailUtilV2;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@Service
public class MentorshipServiceImpl implements MentorshipService {

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

//	@Autowired
//	private UserProfileRepository userProfileRepository;

	@Autowired
	private StartupFddRepository startupFddRepository;

	@Autowired
	private StartupPanelRoundJuryRepository startupPanelRoundJuryRepository;

	@Autowired
	private StartupPanelRoundQuestionsJuryRepository startupPanelRoundQuestionsJuryRepository;

	@Autowired
	private PanelRoundsRepository panelRoundsRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupPanelRoundRepository startupPanelRoundRepository;

	@Autowired
	private StartupPanelRoundQuestionsRepository startupPanelRoundQuestionsRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupFddDetailsRepository startupFddDetailsRepository;

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private AdditionalInforHistoryRepository additionalInforHistoryRepository;

	@Autowired
	private StartupBddRepository startupBddRepository;

	@Autowired
	private StartupDocumentsRespository startupDocumentsRespository;

	@Autowired
	private StartupLddDetailsRepository startupLddDetailsRepository;

	@Autowired
	private StartupLddRepository startupLddRepository;

	@Autowired
	private StartupEvaluationStatusRepository startupEvaluationStatusRepository;

	@Autowired
	private MentorshipCycleRepository mentorshipCycleRepository;

	@Autowired
	private AdminMentorshipCycleRepository adminMentorshipCycleRepository;

	@Autowired
	private StartupStatusHistoryRepository startupStatusHistoryRepository;

	@Autowired
	private MentorRemarksRepository mentorRemarksRepository;

	@Autowired
	private DocumentsRepository documentsRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public ResponseEntity<ResponseDTO> scstMentorshipStatusSave(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		long startupid = startupAdditionalInfoDTO.getStartupId();
		String username = jwtTokenUtil.getUserName();
		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime currentTime = ZonedDateTime.now(z);
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(startupid, 2, "scst", true);
		if (startupPartnerModel != null) {
			if (startupAdditionalInfoDTO.getStatus() == 1) {
				startupPartnerModel.setRound(1);
				startupPartnerModel.setSelected(0);
				startupPartnerModel.setModifiedby(username);
				startupPartnerModel.setModifiedtimestamp(currentTime);

				PanelRoundsModel evaluationRound = panelRoundsRepository.findByPartneridAndNameContainsAndActive(
						startupPartnerModel.getPartnerorinvestorid(), "Evaluation", true);
				PanelRoundsModel validationRound = panelRoundsRepository.findByPartneridAndNameContainsAndActive(
						startupPartnerModel.getPartnerorinvestorid(), "Validation", true);
				if (evaluationRound != null) {
					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByPanelroundsidAndStartupidAndActive(evaluationRound.getId(), startupid, true);
					if (startupPanelRoundModel != null) {
						startupPanelRoundModel.setActive(false);
						startupPanelRoundModel.setModifiedby(username);
						startupPanelRoundModel.setModifiedtimestamp(currentTime);
						startupPanelRoundRepository.save(startupPanelRoundModel);
					}
					startupPanelRoundJuryRepository.deactivateStartupPanelRoundJury(startupid, evaluationRound.getId(),
							startupPartnerModel.getPartnerorinvestorid(), username, currentTime);
					startupPanelRoundQuestionsJuryRepository.deactivateStartupPanelRoundQuestionsJury(startupid,
							evaluationRound.getId(), username, currentTime);
				}
				if (validationRound != null) {
					StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
							.findByPanelroundsidAndStartupidAndActive(validationRound.getId(), startupid, true);
					if (startupPanelRoundModel != null) {
						startupPanelRoundModel.setCompleted(false);
						startupPanelRoundModel.setRemarks(null);
						startupPanelRoundModel.setStatus(0);
						startupPanelRoundModel.setModifiedby(username);
						startupPanelRoundModel.setModifiedtimestamp(currentTime);
						startupPanelRoundRepository.save(startupPanelRoundModel);
					}
					startupPanelRoundQuestionsRepository.updateStartupPanelRoundQuestionsRepository(startupid,
							validationRound.getId(), startupPartnerModel.getPartnerorinvestorid(), username,
							currentTime);
				}
				startupPartnerRepository.save(startupPartnerModel);
				startupStatusHistoryRepository.deactivateStatus(0, startupid);

				MentorshipCycleModel mentorshipCycleModel = mentorshipCycleRepository
						.findByStartupidAndActive(startupid, true);
				if (mentorshipCycleModel != null) {
					if (mentorshipCycleModel.getRemarks() != null && !mentorshipCycleModel.getRemarks().isEmpty()) {
						String remarks = mentorshipCycleModel.getRemarks() + ","
								+ startupAdditionalInfoDTO.getComments();
						mentorshipCycleModel.setRemarks(remarks);
					} else {
						mentorshipCycleModel.setRemarks(startupAdditionalInfoDTO.getComments());
					}
					mentorshipCycleModel.setModifiedby(username);
					mentorshipCycleModel.setUndermentorship(false);
					mentorshipCycleModel.setModifiedtimestamp(currentTime);
					mentorshipCycleRepository.save(mentorshipCycleModel);
				}
				StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
						.findByStartupidAndActive(startupid, true);
				if (startupEvaluationStatusModel != null) {
					startupEvaluationStatusModel.setModifiedby(username);
					startupEvaluationStatusModel.setActive(false);
					startupEvaluationStatusModel.setModifiedtimestamp(currentTime);
					startupEvaluationStatusRepository.save(startupEvaluationStatusModel);
				}
				StartupApplicationModel startupApplicationModel = startupApplicationRepository
						.findByUseridAndActive(startupid, true);
				if (startupApplicationModel != null) {
					startupApplicationModel.setEdit(false);
					startupApplicationModel.setModifiedby(username);
					startupApplicationModel.setModifiedtimestamp(currentTime);
					startupApplicationRepository.save(startupApplicationModel);

					HashMap<String, String> hashmap = new HashMap<>();
					// send email that mentor approved your application
					UserModel usermodel = userRepository.findByIdAndActive(startupid, true);
					if (usermodel != null) {

						hashmap.put("startupname", usermodel.getName());
						hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
						hashmap.put("date", "" + LocalDate.now());
						hashmap.put("phone", usermodel.getPhone());
						hashmap.put("status", "Approved");
						hashmap.put("round", "Validation");
//						emailUtilV2.sendEmail(usermodel.getEmail(), hashmap, "STARTUP_RECOMMENDED_TO_BDD", "scst");// need
						// to
						// change
						// the
						// template
					}
				}
			}

		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> scstMentorshipStatusSaveV2(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		long startupid = startupAdditionalInfoDTO.getStartupId();
		String username = jwtTokenUtil.getUserName();
		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime currentTime = ZonedDateTime.now(z);
		LocalDateTime kolkataTime = ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Kolkata"))
				.toLocalDateTime();
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(startupid, 2, "scst", true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		List<StartupStatusHistoryModel> startupStatusHistoryModelList = startupStatusHistoryRepository
				.findByStartupIdAndActiveOrderByCreatedtimeAsc(startupid, true);
		if (startupPartnerModel != null) {
			List<String> teamEmails = new ArrayList<>();
			if (startupAdditionalInfoDTO.getStatus() == 1) {
				MentorRemarksModel mentorRemarksModel = MentorRemarksModel.builder().id(0).active(true)
						.startupid(startupid).status(startupPartnerModel.getSelected())
						.remarks(startupAdditionalInfoDTO.getComments()).createdby(username).createdtime(kolkataTime)
						.build();
				mentorRemarksRepository.save(mentorRemarksModel);
				if (startupPartnerModel.getSelected() == 4) {
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(1);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					PanelRoundsModel evaluationRound = panelRoundsRepository.findByPartneridAndNameContainsAndActive(
							startupPartnerModel.getPartnerorinvestorid(), "Evaluation", true);
					if (evaluationRound != null) {
						StartupPanelRoundModel startupPanelRoundModel = startupPanelRoundRepository
								.findByPanelroundsidAndStartupidAndActive(evaluationRound.getId(), startupid, true);
						if (startupPanelRoundModel != null) {
							startupPanelRoundModel.setCompleted(false);
							startupPanelRoundModel.setStatus(0);
							startupPanelRoundModel.setModifiedby(username);
							startupPanelRoundModel.setModifiedtimestamp(currentTime);
							startupPanelRoundRepository.save(startupPanelRoundModel);
						}
						startupPanelRoundJuryRepository.updateStartupPanelRoundJury(startupid, evaluationRound.getId(),
								startupPartnerModel.getPartnerorinvestorid(), username, currentTime);
						startupPanelRoundQuestionsJuryRepository.updateStartupPanelRoundQuestionsJury(startupid,
								evaluationRound.getId(), username, currentTime);
					}
					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 0).peek(model -> model.setActive(false))
								.collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(4);
						startupStatusHistoryModel.setToStatus(1);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
					StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
							.findByStartupidAndActive(startupid, true);
					if (startupEvaluationStatusModel != null) {
						startupEvaluationStatusModel.setModifiedby(username);
						startupEvaluationStatusModel.setAdminapproved(null);
						startupEvaluationStatusModel.setHubapproved(null);
						startupEvaluationStatusModel.setAdminremarks(null);
						startupEvaluationStatusModel.setHubremarks(null);
						startupEvaluationStatusModel.setModifiedtimestamp(currentTime);
						startupEvaluationStatusRepository.save(startupEvaluationStatusModel);

					}
				}
				if (startupPartnerModel.getSelected() == 9) {
					teamEmails = userRepository.getEmailListByRole(true, 10);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(5);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					List<StartupBddModel> startupBddModels = startupBddRepository
							.findByStartupidAndActiveAndRoundEquals(startupid, true, "firstconnect");

					if (startupBddModels != null && startupBddModels.size() > 0) {
						for (StartupBddModel model : startupBddModels) {
							model.setActive(false);
							model.setModifiedby(username);
							model.setModifiedtimestamp(currentTime);
						}
						startupBddRepository.saveAll(startupBddModels);
					}
					DocumentsModel startupDocumentsModels = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "FIRSTCONNECT-REPORT", true);
					if (startupDocumentsModels != null) {
						startupDocumentsModels.setActive(false);
						startupDocumentsModels.setModifiedby(username);
						startupDocumentsModels.setModifiedtime(currentTime);
						documentsRepository.save(startupDocumentsModels);
					}
					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 4 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(9);
						startupStatusHistoryModel.setToStatus(5);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 12) {
					teamEmails = userRepository.getEmailListByRole(true, 10);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(8);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					List<StartupBddModel> startupBddModels = startupBddRepository
							.findByStartupidAndActiveAndRoundEquals(startupid, true, "deepdive");

					if (startupBddModels != null && startupBddModels.size() > 0) {
						for (StartupBddModel model : startupBddModels) {
							model.setActive(false);
							model.setModifiedby(username);
							model.setModifiedtimestamp(currentTime);
						}
						startupBddRepository.saveAll(startupBddModels);
					}
					DocumentsModel startupDocumentsModels = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "DEEPDIVE-REPORT", true);
					if (startupDocumentsModels != null) {
						startupDocumentsModels.setActive(false);
						startupDocumentsModels.setModifiedby(username);
						startupDocumentsModels.setModifiedtime(currentTime);
						documentsRepository.save(startupDocumentsModels);
					}

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 7 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(12);
						startupStatusHistoryModel.setToStatus(8);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 14) {
					teamEmails = userRepository.getEmailListByRole(true, 12);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(11);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 10 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(14);
						startupStatusHistoryModel.setToStatus(11);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 30) {
					teamEmails = userRepository.getEmailListByRole(true, 13);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(13);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 12 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(30);
						startupStatusHistoryModel.setToStatus(13);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 19) {
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(17);
					teamEmails = userRepository.getEmailListByRole(true, 14);
					teamEmails.addAll(userRepository.getEmailListByRole(true, 15));
					DocumentsModel startupDocumentsModels1 = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "FDD-REPORT", true);
					DocumentsModel startupDocumentsModels2 = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "LDD-REPORT", true);
					if (startupDocumentsModels1 != null) {
						startupDocumentsModels1.setActive(false);
						startupDocumentsModels1.setModifiedby(username);
						startupDocumentsModels1.setModifiedtime(currentTime);
						documentsRepository.save(startupDocumentsModels1);
					}
					if (startupDocumentsModels2 != null) {
						startupDocumentsModels2.setActive(false);
						startupDocumentsModels2.setModifiedby(username);
						startupDocumentsModels2.setModifiedtime(currentTime);
						documentsRepository.save(startupDocumentsModels2);
					}

					List<StartupLddModel> startupLddModels = startupLddRepository.findByStartupidAndActive(startupid,
							true);
					if (startupLddModels != null && startupLddModels.size() > 0) {
						for (StartupLddModel model : startupLddModels) {
							model.setActive(false);
							model.setModifiedby(username);
							model.setModifiedtimestamp(ZonedDateTime.now());
						}
						startupLddRepository.saveAll(startupLddModels);
					}

					List<StartupFddModel> startupFddModels = startupFddRepository.findByStartupidAndActive(startupid,
							true);
					if (startupFddModels != null && startupFddModels.size() > 0) {
						for (StartupFddModel model : startupFddModels) {
							model.setActive(false);
							model.setModifiedby(username);
							model.setModifiedtimestamp(currentTime);
						}
						startupFddRepository.saveAll(startupFddModels);
					}

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 16 && model.getToStatus() != 28
										&& model.getToStatus() != 30 && model.getToStatus() != 29)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(19);
						startupStatusHistoryModel.setToStatus(17);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 23) {
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(20);
					teamEmails = userRepository.getEmailListByRole(true, 14);
					teamEmails.addAll(userRepository.getEmailListByRole(true, 15));
					DocumentsModel startupDocumentsModels1 = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CP-LDD-REPORT", true);
					DocumentsModel startupDocumentsModels2 = documentsRepository
							.findByParentidAndTypeAndActive(startupPartnerModel.getId(), "CP-FDD-REPORT", true);
					if (startupDocumentsModels1 != null) {
						startupDocumentsModels1.setActive(false);
						startupDocumentsModels1.setModifiedby(username);
						startupDocumentsModels1.setModifiedtime(currentTime);
						documentsRepository.save(startupDocumentsModels1);
					}
					if (startupDocumentsModels2 != null) {
						startupDocumentsModels2.setActive(false);
						startupDocumentsModels2.setModifiedby(username);
						startupDocumentsModels2.setModifiedtime(currentTime);
						documentsRepository.save(startupDocumentsModels2);
					}

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 20 && model.getToStatus() != 28
										&& model.getToStatus() != 29 && model.getToStatus() != 30)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);

						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(23);
						startupStatusHistoryModel.setToStatus(21);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				MentorshipCycleModel mentorshipCycleModel = mentorshipCycleRepository
						.findByStartupidAndActive(startupid, true);
				if (mentorshipCycleModel != null) {
					if (mentorshipCycleModel.getRemarks() != null && !mentorshipCycleModel.getRemarks().isEmpty()) {
						String remarks = startupAdditionalInfoDTO.getComments() + ","
								+ mentorshipCycleModel.getRemarks();
						mentorshipCycleModel.setRemarks(remarks);
					} else {
						mentorshipCycleModel.setRemarks(startupAdditionalInfoDTO.getComments());
					}
					mentorshipCycleModel.setModifiedby(username);
					mentorshipCycleModel.setUndermentorship(false);
					mentorshipCycleModel.setModifiedtimestamp(currentTime);
					mentorshipCycleRepository.save(mentorshipCycleModel);
				}

				startupPartnerRepository.save(startupPartnerModel);

				if (startupApplicationModel != null) {
					startupApplicationModel.setEdit(false);
					startupApplicationModel.setModifiedby(username);
					startupApplicationModel.setModifiedtimestamp(currentTime);
					startupApplicationRepository.save(startupApplicationModel);

					HashMap<String, String> hashmap = new HashMap<>();
					// send email that mentor approved your application
					UserModel usermodel = userRepository.findByIdAndActive(startupid, true);
					if (usermodel != null) {

						hashmap.put("startupname", usermodel.getName());
						hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "MENTOR_APPROVED", "scst");
					}
				}

			}

		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> scstMentorshipStatusSaveV3(StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		long startupid = startupAdditionalInfoDTO.getStartupId();
		String username = jwtTokenUtil.getUserName();
		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime currentTime = ZonedDateTime.now(z);
		LocalDateTime kolkataTime = ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Kolkata"))
				.toLocalDateTime();
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(startupid, 2, "scst", true);
		StartupApplicationModel startupApplicationModel = startupApplicationRepository.findByUseridAndActive(startupid,
				true);
		List<StartupStatusHistoryModel> startupStatusHistoryModelList = startupStatusHistoryRepository
				.findByStartupIdAndActiveOrderByCreatedtimeAsc(startupid, true);
		if (startupPartnerModel != null) {
			List<String> teamEmails = new ArrayList<>();
			if (startupAdditionalInfoDTO.getStatus() == 1) {

				String documentName = "";
				if (startupAdditionalInfoDTO.getDocument() != null
						&& startupAdditionalInfoDTO.getDocument().length > 0) {

					ByteArrayInputStream targetStream = new ByteArrayInputStream(
							startupAdditionalInfoDTO.getDocument());

					try {
						if (!awsUtil.checkFileSize(targetStream))
							throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
					}

					if (startupAdditionalInfoDTO.getDocumentname().isEmpty()
							|| !startupAdditionalInfoDTO.getDocumentname().contains("."))
						throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

					String fullFileName = startupAdditionalInfoDTO.getDocumentname();
					String[] fileArray = fullFileName.split("[.]");
					String fileName = fileArray[0];

					String last = fullFileName.substring(fullFileName.lastIndexOf('.') + 1);
					String fileFormat = last;

					try {
						documentName = awsUtil.saveFile(targetStream, fileName, fileFormat,
								startupAdditionalInfoDTO.getStartupId(), "profile");
					} catch (Exception e) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}

					if (documentName.isEmpty()) {
						throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
					}
				}

				MentorRemarksModel mentorRemarksModel = MentorRemarksModel.builder().id(0).active(true)
						.startupid(startupid).status(startupPartnerModel.getSelected()).documentname(documentName)
						.remarks(startupAdditionalInfoDTO.getComments()).createdby(username).createdtime(kolkataTime)
						.build();
				mentorRemarksRepository.save(mentorRemarksModel);
				if (startupPartnerModel.getSelected() == 4) {
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(28);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 1).peek(model -> model.setActive(false))
								.collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(4);
						startupStatusHistoryModel.setToStatus(28);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
					StartupEvaluationStatusModel startupEvaluationStatusModel = startupEvaluationStatusRepository
							.findByStartupidAndActive(startupid, true);
					if (startupEvaluationStatusModel != null) {
						startupEvaluationStatusModel.setModifiedby(username);
						startupEvaluationStatusModel.setAdminapproved(null);
						startupEvaluationStatusModel.setHubapproved(null);
						startupEvaluationStatusModel.setAdminremarks(null);
						startupEvaluationStatusModel.setHubremarks(null);
						startupEvaluationStatusModel.setModifiedtimestamp(currentTime);
						startupEvaluationStatusRepository.save(startupEvaluationStatusModel);

					}
					teamEmails = userRepository.getEmailListByRole(true, 9);
				}
				if (startupPartnerModel.getSelected() == 9) {
					teamEmails = userRepository.getEmailListByRole(true, 9);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(6);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 5 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(9);
						startupStatusHistoryModel.setToStatus(6);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 12) {
					teamEmails = userRepository.getEmailListByRole(true, 9);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(10);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 9 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(12);
						startupStatusHistoryModel.setToStatus(10);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 14) {
					teamEmails = userRepository.getEmailListByRole(true, 12);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(11);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 10 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(14);
						startupStatusHistoryModel.setToStatus(11);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 30) {
					teamEmails = userRepository.getEmailListByRole(true, 13);
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(13);
					startupPartnerModel.setModifiedby(username);
					startupPartnerModel.setModifiedtimestamp(currentTime);

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 12 && model.getToStatus() != 28)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(30);
						startupStatusHistoryModel.setToStatus(13);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 19) {
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(18);
					teamEmails = userRepository.getEmailListByRole(true, 9);
//					teamEmails.addAll(userRepository.getEmailListByRole(true, 15));

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 17 && model.getToStatus() != 28
										&& model.getToStatus() != 30 && model.getToStatus() != 29)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);
						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(19);
						startupStatusHistoryModel.setToStatus(18);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				if (startupPartnerModel.getSelected() == 23) {
					startupPartnerModel.setRound(2);
					startupPartnerModel.setSelected(21);
					teamEmails = userRepository.getEmailListByRole(true, 9);
//					teamEmails.addAll(userRepository.getEmailListByRole(true, 15));

					if (startupStatusHistoryModelList != null && startupStatusHistoryModelList.size() > 0) {
						List<StartupStatusHistoryModel> updatedList = startupStatusHistoryModelList.stream()
								.filter(model -> model.getToStatus() > 20 && model.getToStatus() != 28
										&& model.getToStatus() != 29 && model.getToStatus() != 30
										&& model.getToStatus() != 31)
								.peek(model -> model.setActive(false)).collect(Collectors.toList());
						startupStatusHistoryRepository.saveAll(updatedList);

						StartupStatusHistoryModel startupStatusHistoryModel = new StartupStatusHistoryModel();
						startupStatusHistoryModel.setFromStatus(23);
						startupStatusHistoryModel.setToStatus(21);
						startupStatusHistoryModel.setStartupId(startupid);
						startupStatusHistoryModel.setCreatedtime(currentTime);
						startupStatusHistoryModel.setCreatedby(username);
						startupStatusHistoryModel.setActive(true);
						startupStatusHistoryRepository.save(startupStatusHistoryModel);
					}
				}
				MentorshipCycleModel mentorshipCycleModel = mentorshipCycleRepository
						.findByStartupidAndActive(startupid, true);
				if (mentorshipCycleModel != null) {
					if (mentorshipCycleModel.getRemarks() != null && !mentorshipCycleModel.getRemarks().isEmpty()) {
						String remarks = startupAdditionalInfoDTO.getComments() + ","
								+ mentorshipCycleModel.getRemarks();
						mentorshipCycleModel.setRemarks(remarks);
					} else {
						mentorshipCycleModel.setRemarks(startupAdditionalInfoDTO.getComments());
					}
					mentorshipCycleModel.setModifiedby(username);
					mentorshipCycleModel.setUndermentorship(false);
					mentorshipCycleModel.setModifiedtimestamp(currentTime);
					mentorshipCycleRepository.save(mentorshipCycleModel);
				}

				startupPartnerRepository.save(startupPartnerModel);

				if (startupApplicationModel != null) {
					startupApplicationModel.setEdit(false);
					startupApplicationModel.setSuperedit(false);
					startupApplicationModel.setModifiedby(username);
					startupApplicationModel.setModifiedtimestamp(currentTime);
					startupApplicationRepository.save(startupApplicationModel);

					HashMap<String, String> hashmap = new HashMap<>();
					// send email that mentor approved your application
					UserModel usermodel = userRepository.findByIdAndActive(startupid, true);
					if (usermodel != null) {

						hashmap.put("startupname", usermodel.getName());
						hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
						emailUtilV2.sendEmailAsList(teamEmails, hashmap, "MENTOR_APPROVED", "scst");
					}
				}

			}

		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> scstMentorshipStatuslist(StartupListDTO startupListDTO) {

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> onboardTypeSpec = null;
		Specification<StartupPartnerModel> searchStringSpec = null;
		Specification<StartupPartnerModel> statusSpec = null;
		Specification<StartupPartnerModel> mentorshipSpec = null;

		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		// Fund Specification
		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.like(root.get("fund"), "%scst%");

		// Active Status Specification
		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		boolean undermentorship = false;
		if (startupListDTO.getStatus() == 1) {
			undermentorship = true;

		} else {
			undermentorship = false;
		}
		final boolean finalUnderMentorship = undermentorship;
		mentorshipSpec = (root, query, criteriaBuilder) -> {

			Subquery<String> subquery = query.subquery(String.class);

			Root<MentorshipCycleModel> submentorshipspec = subquery.from(MentorshipCycleModel.class);

			// Select the startups based on jury id from startupJury
			subquery.select(submentorshipspec.get("startupid"))
					.where(criteriaBuilder.and(
							criteriaBuilder.equal(submentorshipspec.get("undermentorship"), finalUnderMentorship),
							criteriaBuilder.equal(submentorshipspec.get("active"), true)));
			// Select startups that matches above criteria
			return criteriaBuilder.in(root.get("startupid")).value(subquery);
		};

		// Start Date Logic
		if (startupListDTO.getStartYear() > 0) {
			if (startupListDTO.getStartMonth() > 0) {
				zdtstart = ZonedDateTime.of(
						LocalDate.of(startupListDTO.getStartYear(), startupListDTO.getStartMonth(), 1),
						LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
			} else {
				zdtstart = ZonedDateTime.of(LocalDate.of(startupListDTO.getStartYear(), 1, 1), LocalTime.of(0, 1),
						ZoneId.of("Asia/Calcutta"));
			}
		} else {
			zdtstart = ZonedDateTime.of(LocalDate.of(2022, 1, 1), LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
		}

		// End Date Logic
		if (startupListDTO.getEndYear() > 0) {
			int endMonth = (startupListDTO.getEndMonth() > 0) ? startupListDTO.getEndMonth() : 12;
			ZonedDateTime endOfMonth = ZonedDateTime.of(
					LocalDate.of(startupListDTO.getEndYear(), endMonth,
							YearMonth.of(startupListDTO.getEndYear(), endMonth).atEndOfMonth().getDayOfMonth()),
					LocalTime.of(23, 59), ZoneId.of("Asia/Calcutta"));
			zdtend = endOfMonth;
		} else {
			// If end year is zero, don't apply any end date filter
			zdtend = null;
		}

		// Date Specification Logic
		if (startupListDTO.getStartYear() > 0) {
			final ZonedDateTime finalZdtstart = zdtstart;
			if (zdtend != null) {
				final ZonedDateTime finalZdtend = zdtend; // Ensure finality for lambda use
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
						finalZdtstart, finalZdtend);
			} else {
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder
						.greaterThanOrEqualTo(root.get("createdtimestamp"), finalZdtstart);
			}
		} else {
			dateSpec = null;
		}

		// District Filter Specification
		if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
				&& !startupListDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
					"%" + startupListDTO.getDistrict() + "%");
		}

		// Hub Filter Specification
		if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()
				&& !startupListDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
					"%" + startupListDTO.getHub() + "%");
		}

		// Onboard Type Specification
		if (startupListDTO.getOnboardType() != 0) {
			if (startupListDTO.getOnboardType() == 1) {
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("imported"), true);
			} else {
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get("imported"),
						true);
			}
		}

		// Search String Specification
		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			searchStringSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(
					criteriaBuilder.lower(root.get("startupname")),
					"%" + startupListDTO.getSearchString().toLowerCase() + "%");
		}
		if (startupListDTO.getStatus() == 1) {
			statusSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("selected"), 4);
		}

		// Combine all specifications
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(dateSpec).and(districtSpec).and(hubSpec)
				.and(mentorshipSpec).and(onboardTypeSpec).and(searchStringSpec).and(statusSpec);

		// Fetch the filtered data
		startupPartnerModelPage = startupPartnerRepository.findAll(combinedSpec, paging);

		// Map the results to DTOs
		if (!startupPartnerModelPage.isEmpty()) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
				startupDTOList = startupPartnerModelList.stream()
						.map(this::constructSCSTStartupDTOfromStartupPartnerModel).collect(Collectors.toList());

				startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
				startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
				startupListDTO.setStartups(startupDTOList);
			}
		}

		// Return the response
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> scstMentorshipStatuslistV2(StartupListDTO startupListDTO) {

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> onboardTypeSpec = null;
		Specification<StartupPartnerModel> searchStringSpec = null;
		Specification<StartupPartnerModel> appNoSearchString = null;
		Specification<StartupPartnerModel> statusSpec = null;
		Specification<StartupPartnerModel> mentorshipSpec = null;

		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		// Fund Specification
		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.like(root.get("fund"), "%scst%");

		// Active Status Specification
		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);

		boolean undermentorship = false;
		if (startupListDTO.getStatus() == 1) {
			undermentorship = true;

		} else {
			undermentorship = false;
		}
		final boolean finalUnderMentorship = undermentorship;
		mentorshipSpec = (root, query, criteriaBuilder) -> {

			Subquery<String> subquery = query.subquery(String.class);

			Root<MentorshipCycleModel> submentorshipspec = subquery.from(MentorshipCycleModel.class);

			// Select the startups based on jury id from startupJury
			subquery.select(submentorshipspec.get("startupid"))
					.where(criteriaBuilder.and(
							criteriaBuilder.equal(submentorshipspec.get("undermentorship"), finalUnderMentorship),
							criteriaBuilder.equal(submentorshipspec.get("active"), true)));
			// Select startups that matches above criteria
			return criteriaBuilder.in(root.get("startupid")).value(subquery);
		};

		List<Integer> selectedIds = new ArrayList<>();
		int phaseValue = 0;
		if (startupListDTO.getPhaseValue() != null) {
			if (startupListDTO.getPhaseValue().equalsIgnoreCase("BDD First Connect")) {
				phaseValue = 9;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("BDD Deep Dive")) {
				phaseValue = 12;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("IC")) {
				phaseValue = 14;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("PSC")) {
				phaseValue = 30;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("LDD & FDD")) {
				phaseValue = 19;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("CP")) {
				phaseValue = 23;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("Evaluation")) {
				phaseValue = 4;
			}
			final long finalPhaseValue = phaseValue;
			if (finalPhaseValue > 0) {
				statusSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("selected"),
						finalPhaseValue);
			} else {
				if (startupListDTO.getStatus() == 1) {
					selectedIds = Arrays.asList(4, 23, 9, 12, 14, 30, 19);
					final List<Integer> statusList = selectedIds;
					statusSpec = (root, query, criteriaBuilder) -> root.get("selected").in(statusList);
				}
			}
		}

		// Start Date Logic
		if (startupListDTO.getStartYear() > 0) {
			if (startupListDTO.getStartMonth() > 0) {
				zdtstart = ZonedDateTime.of(
						LocalDate.of(startupListDTO.getStartYear(), startupListDTO.getStartMonth(), 1),
						LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
			} else {
				zdtstart = ZonedDateTime.of(LocalDate.of(startupListDTO.getStartYear(), 1, 1), LocalTime.of(0, 1),
						ZoneId.of("Asia/Calcutta"));
			}
		} else {
			zdtstart = ZonedDateTime.of(LocalDate.of(2022, 1, 1), LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
		}

		// End Date Logic
		if (startupListDTO.getEndYear() > 0) {
			int endMonth = (startupListDTO.getEndMonth() > 0) ? startupListDTO.getEndMonth() : 12;
			ZonedDateTime endOfMonth = ZonedDateTime.of(
					LocalDate.of(startupListDTO.getEndYear(), endMonth,
							YearMonth.of(startupListDTO.getEndYear(), endMonth).atEndOfMonth().getDayOfMonth()),
					LocalTime.of(23, 59), ZoneId.of("Asia/Calcutta"));
			zdtend = endOfMonth;
		} else {
			// If end year is zero, don't apply any end date filter
			zdtend = null;
		}

		// Date Specification Logic
		if (startupListDTO.getStartYear() > 0) {
			final ZonedDateTime finalZdtstart = zdtstart;
			if (zdtend != null) {
				final ZonedDateTime finalZdtend = zdtend; // Ensure finality for lambda use
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
						finalZdtstart, finalZdtend);
			} else {
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder
						.greaterThanOrEqualTo(root.get("createdtimestamp"), finalZdtstart);
			}
		} else {
			dateSpec = null;
		}

		// District Filter Specification
		if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
				&& !startupListDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
					"%" + startupListDTO.getDistrict() + "%");
		}

		// Hub Filter Specification
		if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()
				&& !startupListDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
					"%" + startupListDTO.getHub() + "%");
		}

		// Onboard Type Specification
		if (startupListDTO.getOnboardType() != 0) {
			if (startupListDTO.getOnboardType() == 1) {
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("imported"), true);
			} else {
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get("imported"),
						true);
			}
		}

//		// Search String Specification
//		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
//			searchStringSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(
//					criteriaBuilder.lower(root.get("startupname")),
//					"%" + startupListDTO.getSearchString().toLowerCase() + "%");
//		}
		if (startupListDTO.getAppNoSearchString() != null && !startupListDTO.getAppNoSearchString().isEmpty()) {
			appNoSearchString = (root, query, criteriaBuilder) -> {

				Subquery<String> subquery = query.subquery(String.class);

				Root<StartupApplicationModel> subString = subquery.from(StartupApplicationModel.class);

				subquery.select(subString.get("userid"))
						.where(criteriaBuilder.and(
								criteriaBuilder.like(criteriaBuilder.lower(subString.get("applicationno")),
										"%" + startupListDTO.getAppNoSearchString().toLowerCase() + "%"),
								criteriaBuilder.equal(subString.get("active"), true)));
				return criteriaBuilder.in(root.get("startupid")).value(subquery);
			};
		} else {
			if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
				searchStringSpec = (root, query, criteriaBuilder) -> {
					return criteriaBuilder.like(criteriaBuilder.lower(root.get("startupname")),
							"%" + startupListDTO.getSearchString().toLowerCase() + "%");
				};
			}
		}
//		if (startupListDTO.getStatus() == 1) {
//			statusSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("selected"), 4);
//		}

		// Combine all specifications
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(dateSpec).and(districtSpec).and(hubSpec)
				.and(mentorshipSpec).and(onboardTypeSpec).and(searchStringSpec).and(statusSpec).and(appNoSearchString);

		// Fetch the filtered data
		startupPartnerModelPage = startupPartnerRepository.findAll(combinedSpec, paging);

		// Map the results to DTOs
		if (!startupPartnerModelPage.isEmpty()) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
				startupDTOList = startupPartnerModelList.stream()
						.map(this::constructSCSTStartupDTOfromStartupPartnerModel).collect(Collectors.toList());

				startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
				startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
				startupListDTO.setStartups(startupDTOList);
			}
		}

		// Return the response
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<>(startupListDTO, HttpStatus.OK);
	}

	private StartupDTO constructSCSTStartupDTOfromStartupPartnerModel(StartupPartnerModel startupPartnerModel) {

		StartupDTO startupDTO = new StartupDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		startupDTO = StartupDTO.builder().id(startupPartnerModel.getId()).startupId(startupPartnerModel.getStartupid())
				.startupName(startupPartnerModel.getStartupname()).selected(startupPartnerModel.getSelected())
				.active(true).district(startupPartnerModel.getDistrict())
				.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
				.entityType(startupPartnerModel.getEntitytype()).partnerName(startupPartnerModel.getPartnername())
				.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
				.date(formatter.format(startupPartnerModel.getCreatedtimestamp())).build();
		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(startupPartnerModel.getStartupid(), true);
		if (startupApplicationModel != null) {
			startupDTO.setApplicationNo(startupApplicationModel.getApplicationno());
		}
		if (startupPartnerModel.isImported()) {
			startupDTO.setOnboardType(1);
		} else {
			startupDTO.setOnboardType(2);
		}

		if (startupPartnerModel.getSelected() == 0) {
			startupDTO.setStatus("Validation Pending");
		} else if (startupPartnerModel.getSelected() == 1) {
			startupDTO.setStatus("Validation Approved");
		} else if (startupPartnerModel.getSelected() == 2) {
			startupDTO.setStatus("Validation Rejected");
		} else if (startupPartnerModel.getSelected() == 3) {
			startupDTO.setStatus("Recommended to BDD");
		} else if (startupPartnerModel.getSelected() == 4) {
			startupDTO.setStatus("Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 5) {
			startupDTO.setStatus("BDD First Connect Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 6) {
			startupDTO.setStatus("BDD First Connect Report under Review");
		} else if (startupPartnerModel.getSelected() == 7) {
			startupDTO.setStatus("Approved for BDD Deep Dive");
		} else if (startupPartnerModel.getSelected() == 8) {
			startupDTO.setStatus("BDD Deep Dive Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 9) {
			startupDTO.setStatus("BDD First Connect Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 10) {
			startupDTO.setStatus("BDD Deep Dive Report under Review");
		} else if (startupPartnerModel.getSelected() == 11) {
			startupDTO.setStatus("Approved for IC");
		} else if (startupPartnerModel.getSelected() == 12) {
			startupDTO.setStatus("BDD Deepdive Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 13) {
			startupDTO.setStatus("Approved for PSC");
		} else if (startupPartnerModel.getSelected() == 14) {
			startupDTO.setStatus("IC Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 15) {
			startupDTO.setStatus("PSC Rejected");
		} else if (startupPartnerModel.getSelected() == 16) {
			startupDTO.setStatus("Approved for LDD & FDD");
		} else if (startupPartnerModel.getSelected() == 17) {
			startupDTO.setStatus("DD Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 18) {
			startupDTO.setStatus("DD Report under Review");
		} else if (startupPartnerModel.getSelected() == 19) {
			startupDTO.setStatus("DD Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 20) {
			startupDTO.setStatus("Approved for CP");
		} else if (startupPartnerModel.getSelected() == 21) {
			startupDTO.setStatus("CP Report under Review");
		} else if (startupPartnerModel.getSelected() == 22) {
			startupDTO.setStatus("Approved for Fund Sanction");
		} else if (startupPartnerModel.getSelected() == 23) {
			startupDTO.setStatus("CP Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 24) {
			startupDTO.setStatus("Approved for Fund Disbursement");
		} else if (startupPartnerModel.getSelected() == 25) {
			startupDTO.setStatus("FS Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 26) {
			startupDTO.setStatus("Approved for CS Stage");
		} else if (startupPartnerModel.getSelected() == 27) {
			startupDTO.setStatus("CS Report Uploaded");
		} else if (startupPartnerModel.getSelected() == 28) {
			startupDTO.setStatus("BDD Approval Pending");
		} else if (startupPartnerModel.getSelected() == 29) {
			startupDTO.setStatus("IC Reject");
		} else if (startupPartnerModel.getSelected() == 30) {
			startupDTO.setStatus("PSC Recommended to Mentorship");
		} else if (startupPartnerModel.getSelected() == 31) {
			startupDTO.setStatus("CP Details Submitted by Startup");
		} else if (startupPartnerModel.getSelected() == 32) {
			startupDTO.setStatus("CS Details Submitted by Startup");
		} else {
			startupDTO.setStatus("In Progress");
		}
		return startupDTO;

	}

	public ResponseEntity<StartupListDTO> scstMentorshipStatuslist1(StartupListDTO startupListDTO) {

//		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		List<Long> startupIdList = null;
		// under mentorship
		if (startupListDTO.getStatus() == 1) {
			startupIdList = mentorshipCycleRepository.getStartupIdList(true, true);
		}
		// past startups
		else {
			startupIdList = mentorshipCycleRepository.getStartupIdList(false, true);
		}
		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			startupPartnerModelPage = startupPartnerRepository
					.findByStartupidInAndFundContainsAndStartupnameContainsIgnoreCase(startupIdList, "scst",
							startupListDTO.getSearchString(), paging);
		} else {
			startupPartnerModelPage = startupPartnerRepository.findByStartupidInAndFundContains(startupIdList, "scst",
					paging);
		}

		if (startupPartnerModelPage != null && startupPartnerModelPage.getContent() != null
				&& startupPartnerModelPage.getContent().size() > 0) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {

				startupDTOList = startupPartnerModelList.stream().map(model -> constructStartupPartnerModel(model))
						.collect(Collectors.toList());

				startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
				startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
				startupListDTO.setStartups(startupDTOList);
			}
		}

		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);

		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	private StartupDTO constructStartupPartnerModel(StartupPartnerModel startupPartnerModel) {

		StartupDTO startupDTO = new StartupDTO();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByUseridAndActive(startupPartnerModel.getStartupid(), true);

		if (startupApplicationModel != null) {
			startupDTO = StartupDTO.builder().id(startupPartnerModel.getId())
					.startupId(startupPartnerModel.getStartupid()).startupName(startupPartnerModel.getStartupname())
					.score(startupPartnerModel.getScore()).selected(startupPartnerModel.getSelected()).active(true)
					.partnerName(startupPartnerModel.getPartnername()).associate(true)
					.district(startupApplicationModel.getCity())
					.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
					.entityType(startupApplicationModel.getEntitytype())
					.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
					.date(formatter.format(startupApplicationModel.getCreatedtimestamp())).build();

			if (startupApplicationModel.getCreatedby().toLowerCase().contains("amizhth")) {
				startupDTO.setOnboardType(1);
			} else {
				startupDTO.setOnboardType(2);
			}
			if (startupPartnerModel.getStartupid() > 0) {
				String logoName = startupApplicationRepository.getLogoName(startupPartnerModel.getStartupid(), true);
				if (logoName != null && !logoName.isEmpty()) {
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, logoName);
					if (!preSignedFileUrl.isEmpty()) {
						startupDTO.setLogo(preSignedFileUrl);
					} else {
						logger.warn("Get Image File URL Failed " + logoName);
					}
				}
			}

			StartupPartnerModel startupPartnerModel1 = startupPartnerRepository
					.findByStartupidAndRoundAndFundContainsAndActive(startupPartnerModel.getStartupid(), 2, "scst",
							true);
			if (startupPartnerModel1 != null) {
				if (startupPartnerModel1.getSelected() == 1) {
					startupDTO.setStatus("Evaluation in Progress");
				} else if (startupPartnerModel1.getSelected() == 3) {
					startupDTO.setStatus("Recommended to BDD");
				} else if (startupPartnerModel1.getSelected() == 4) {
					startupDTO.setStatus("Recommended to Menthorship");
				} else if (startupPartnerModel1.getSelected() == 5) {
					startupDTO.setStatus("BDD First Connect Details Submitted by Startup");
				} else if (startupPartnerModel1.getSelected() == 6) {
					startupDTO.setStatus("BDD First Connect Report under Review");
				} else if (startupPartnerModel1.getSelected() == 7) {
					startupDTO.setStatus("Approved for BDD Deep Dive");
				} else if (startupPartnerModel1.getSelected() == 8) {
					startupDTO.setStatus("BDD Deep Dive Details Submitted by Startup");
				} else if (startupPartnerModel1.getSelected() == 9) {
					startupDTO.setStatus("BDD First Connect Recommended to Mentorship");
				} else if (startupPartnerModel1.getSelected() == 10) {
					startupDTO.setStatus("BDD Deep Dive Report under Review");
				} else if (startupPartnerModel1.getSelected() == 11) {
					startupDTO.setStatus("Approved for IC");
				} else if (startupPartnerModel1.getSelected() == 12) {
					startupDTO.setStatus("BDD Deepdive Recommended to Mentorship");
				} else if (startupPartnerModel1.getSelected() == 13) {
					startupDTO.setStatus("Approved for PSC");
				} else if (startupPartnerModel1.getSelected() == 14) {
					startupDTO.setStatus("IC Recommended to Mentorship");
				} else if (startupPartnerModel1.getSelected() == 15) {
					startupDTO.setStatus("PSC Rejected");
				} else if (startupPartnerModel1.getSelected() == 16) {
					startupDTO.setStatus("Approved for LDD");
				} else if (startupPartnerModel1.getSelected() == 17) {
					startupDTO.setStatus("LDD Details Submitted by Startup");
				} else {
					startupDTO.setStatus("In Progress");
				}
			} else {
				StartupPartnerModel startupPartnerModel2 = startupPartnerRepository
						.findByStartupidAndRoundAndFundContainsAndActive(startupPartnerModel.getStartupid(), 1, "scst",
								true);
				if (startupPartnerModel2 != null) {
					if (startupPartnerModel2.getSelected() == 0) {
						startupDTO.setStatus("Validation Pending");
					} else if (startupPartnerModel2.getSelected() == 1) {
						startupDTO.setStatus("Approved");
					} else if (startupPartnerModel2.getSelected() == 2) {
						startupDTO.setStatus("Rejected");
					}
				}
			}

		} else {
			UserModel userModel = userRepository.findByIdAndActive(startupPartnerModel.getStartupid(), true);
			if (userModel != null) {
				startupDTO = StartupDTO.builder().id(startupPartnerModel.getId())
						.startupId(startupPartnerModel.getStartupid()).startupName(startupPartnerModel.getStartupname())
						.score(startupPartnerModel.getScore()).selected(startupPartnerModel.getSelected()).active(true)
						.partnerName(startupPartnerModel.getPartnername()).associate(true)
						.district(startupPartnerModel.getDistrict())
						.partnerOrInvestorId(startupPartnerModel.getPartnerorinvestorid())
						.investorName(startupPartnerModel.getPartnername()).remarks(startupPartnerModel.getRemarks())
						.build();
				startupDTO.setDate(formatter.format(userModel.getCreatedtimestamp()));
				startupDTO.setStatus("Application Not Submitted");
			}
		}

		List<AdditionalInfoHistoryModel> additionalInfoHistoryModelList = additionalInforHistoryRepository
				.findByStatusAndUseridAndStartupidAndActive(1, startupPartnerModel.getPartnerorinvestorid(),
						startupPartnerModel.getStartupid(), true);
		if (additionalInfoHistoryModelList != null && additionalInfoHistoryModelList.size() > 0) {
			startupDTO.setAdditionalInfoRequested(true);
		}

		List<StartupBddModel> starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
				startupPartnerModel.getStartupid(), true, "firstconnect");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			startupDTO.setBddClarificationRequested(true);
		}

		starutpBDDList = startupBddRepository.findByStatusAndStartupidAndActiveAndRound(3,
				startupPartnerModel.getStartupid(), true, "deepdive");
		if (starutpBDDList != null && starutpBDDList.size() > 0) {
			startupDTO.setBddDDClarificationRequested(true);
		}

		return startupDTO;

	}

	public ResponseEntity<ResponseDTO> scstMentorshipAdminStatusSave(
			StartupAdditionalInfoDTO startupAdditionalInfoDTO) {

		long startupid = startupAdditionalInfoDTO.getStartupId();
		String username = jwtTokenUtil.getUserName();
		ZoneId z = ZoneId.of("Asia/Calcutta");
		ZonedDateTime currentTime = ZonedDateTime.now(z);
		StartupPartnerModel startupPartnerModel = startupPartnerRepository
				.findByStartupidAndRoundAndFundContainsAndActive(startupid, 2, "scst", true);
		if (startupPartnerModel != null) {
			StartupApplicationModel startupApplicationModel = startupApplicationRepository
					.findByUseridAndActive(startupid, true);
			startupApplicationModel.setEdit(false);
			startupApplicationModel.setModifiedtimestamp(currentTime);
			startupApplicationModel.setModifiedby(username);
			startupApplicationRepository.save(startupApplicationModel);

			if (startupAdditionalInfoDTO.getStatus() == 1) {
				startupPartnerModel.setRound(2);
				startupPartnerModel.setSelected(5);
				startupPartnerModel.setModifiedby(username);
				startupPartnerModel.setModifiedtimestamp(currentTime);

				AdminMentorshipCycleModel mentorshipCycleModel = adminMentorshipCycleRepository
						.findByStartupidAndActive(startupid, true);
				if (mentorshipCycleModel != null) {
					if (mentorshipCycleModel.getRemarks() != null && !mentorshipCycleModel.getRemarks().isEmpty()) {
						String remarks = mentorshipCycleModel.getRemarks() + ","
								+ startupAdditionalInfoDTO.getComments();
						mentorshipCycleModel.setRemarks(remarks);
					} else {
						mentorshipCycleModel.setRemarks(startupAdditionalInfoDTO.getComments());
					}
					mentorshipCycleModel.setModifiedby(username);
					mentorshipCycleModel.setUndermentorship(false);
					mentorshipCycleModel.setModifiedtimestamp(currentTime);
					adminMentorshipCycleRepository.save(mentorshipCycleModel);
				}
				startupPartnerRepository.save(startupPartnerModel);
				startupStatusHistoryRepository.deactivateStatusFrom6(5, startupid);

//				List<StartupBddModel> startupBddModels = startupBddRepository.findByStartupidAndActiveAndRoundEquals(startupid, true, "deepdive");
				List<StartupBddModel> startupBddModels = startupBddRepository.findByStartupidAndActive(startupid, true);

				if (startupBddModels != null && startupBddModels.size() > 0) {
					for (StartupBddModel model : startupBddModels) {
						model.setActive(false);
						model.setModifiedby(username);
						model.setModifiedtimestamp(currentTime);
					}
					startupBddRepository.saveAll(startupBddModels);
				}

				List<StartupLddModel> startupLddModels = startupLddRepository.findByStartupidAndActive(startupid, true);
				if (startupLddModels != null && startupLddModels.size() > 0) {
					for (StartupLddModel model : startupLddModels) {
						model.setActive(false);
						model.setModifiedby(username);
						model.setModifiedtimestamp(ZonedDateTime.now());
					}
					startupLddRepository.saveAll(startupLddModels);
				}

				List<StartupFddModel> startupFddModels = startupFddRepository.findByStartupidAndActive(startupid, true);
				if (startupFddModels != null && startupFddModels.size() > 0) {
					for (StartupFddModel model : startupFddModels) {
						model.setActive(false);
						model.setModifiedby(username);
						model.setModifiedtimestamp(currentTime);
					}
					startupFddRepository.saveAll(startupFddModels);
				}
				if (startupApplicationModel != null) {
					// 10. StartupFddDetails
					StartupFddDetailsModel startupFddDetailsModels = startupFddDetailsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupFddDetailsModels != null) {
						startupFddDetailsModels.setActive(false);
						startupFddDetailsModels.setModifiedby(username);
						startupFddDetailsModels.setModifiedtime(currentTime);
						startupFddDetailsRepository.save(startupFddDetailsModels);
					}

					// 11. StartupLddDetails
					StartupLddDetailsModel startupLddDetailsModels = startupLddDetailsRepository
							.findByStartupapplicationidAndActive(startupApplicationModel.getId(), true);
					if (startupLddDetailsModels != null) {
						startupLddDetailsModels.setActive(false);
						startupLddDetailsModels.setModifiedby(username);
						startupLddDetailsModels.setModifiedtimestamp(currentTime);
						startupLddDetailsRepository.save(startupLddDetailsModels);
					}

					// 12. StartupDocuments
					StartupDocumentsModel startupDocumentsModels = startupDocumentsRespository
							.findByStartupidAndActive(startupApplicationModel.getId(), true);
					if (startupDocumentsModels != null) {
						startupDocumentsModels.setActive(false);
						startupDocumentsModels.setModifiedby(username);
						startupDocumentsModels.setModifiedtimestamp(currentTime);
						startupDocumentsRespository.save(startupDocumentsModels);
					}

					List<DocumentsModel> documentsModels = documentsRepository
							.findByParentidAndActive(startupApplicationModel.getId(), true);
					if (documentsModels != null && documentsModels.size() > 0) {
						for (DocumentsModel model : documentsModels) {
							model.setActive(false);
							model.setModifiedby(username);
							model.setModifiedtime(currentTime);
						}
					}
					documentsRepository.saveAll(documentsModels);
				}

				HashMap<String, String> hashmap = new HashMap<>();
				// send email that mentor approved your application
				UserModel usermodel = userRepository.findByIdAndActive(startupid, true);
				if (usermodel != null) {
					hashmap.put("startupname", usermodel.getName());
					hashmap.put("applicationNumber", startupApplicationModel.getApplicationno());
					hashmap.put("date", "" + LocalDate.now());
					hashmap.put("phone", usermodel.getPhone());
					hashmap.put("status", "Approved");
					hashmap.put("round", "Validation");
//					emailUtilV2.sendEmail(usermodel.getEmail(), hashmap, "STARTUP_RECOMMENDED_TO_BDD", "scst");
				}

			}
		}
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		return new ResponseEntity<ResponseDTO>(responseDTO, HttpStatus.OK);
	}

	public ResponseEntity<StartupListDTO> scstMentorshipAdminStartuplist(StartupListDTO startupListDTO) {

		Specification<StartupPartnerModel> combinedSpec = null;
		Specification<StartupPartnerModel> dateSpec = null;
		Specification<StartupPartnerModel> districtSpec = null;
		Specification<StartupPartnerModel> hubSpec = null;
		Specification<StartupPartnerModel> onboardTypeSpec = null;
		Specification<StartupPartnerModel> searchStringSpec = null;
		Specification<StartupPartnerModel> statusSpec = null;
		Specification<StartupPartnerModel> mentorshipSpec = null;

		List<StartupDTO> startupDTOList = new ArrayList<>();
		List<StartupPartnerModel> startupPartnerModelList = null;
		Page<StartupPartnerModel> startupPartnerModelPage = null;
		Pageable paging = null;
		ZonedDateTime zdtstart = null;
		ZonedDateTime zdtend = null;

		if (startupListDTO.getPageNumber() > 0 && startupListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupListDTO.getPageNumber() - 1, startupListDTO.getListSize(),
					Sort.by("startupname").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("startupname").ascending());
		}

		// Fund Specification
		Specification<StartupPartnerModel> fundSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.like(root.get("fund"), "%scst%");

		// Active Status Specification
		Specification<StartupPartnerModel> activeSpec = (root, query, criteriaBuilder) -> criteriaBuilder
				.equal(root.get("active"), true);
		boolean undermentorship = false;
		if (startupListDTO.getStatus() == 1) {
			undermentorship = true;

		} else {
			undermentorship = false;
		}
		final boolean finalUnderMentorship = undermentorship;
		mentorshipSpec = (root, query, criteriaBuilder) -> {

			Subquery<String> subquery = query.subquery(String.class);

			Root<AdminMentorshipCycleModel> submentorshipspec = subquery.from(AdminMentorshipCycleModel.class);

			// Select the startups based on jury id from startupJury
			subquery.select(submentorshipspec.get("startupid"))
					.where(criteriaBuilder.and(
							criteriaBuilder.equal(submentorshipspec.get("undermentorship"), finalUnderMentorship),
							criteriaBuilder.equal(submentorshipspec.get("active"), true)));
			// Select startups that matches above criteria
			return criteriaBuilder.in(root.get("startupid")).value(subquery);
		};
		// Start Date Logic
		if (startupListDTO.getStartYear() > 0) {
			if (startupListDTO.getStartMonth() > 0) {
				zdtstart = ZonedDateTime.of(
						LocalDate.of(startupListDTO.getStartYear(), startupListDTO.getStartMonth(), 1),
						LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
			} else {
				zdtstart = ZonedDateTime.of(LocalDate.of(startupListDTO.getStartYear(), 1, 1), LocalTime.of(0, 1),
						ZoneId.of("Asia/Calcutta"));
			}
		} else {
			zdtstart = ZonedDateTime.of(LocalDate.of(2022, 1, 1), LocalTime.of(0, 1), ZoneId.of("Asia/Calcutta"));
		}

		// End Date Logic
		if (startupListDTO.getEndYear() > 0) {
			int endMonth = (startupListDTO.getEndMonth() > 0) ? startupListDTO.getEndMonth() : 12;
			ZonedDateTime endOfMonth = ZonedDateTime.of(
					LocalDate.of(startupListDTO.getEndYear(), endMonth,
							YearMonth.of(startupListDTO.getEndYear(), endMonth).atEndOfMonth().getDayOfMonth()),
					LocalTime.of(23, 59), ZoneId.of("Asia/Calcutta"));
			zdtend = endOfMonth;
		} else {
			// If end year is zero, don't apply any end date filter
			zdtend = null;
		}

		// Date Specification Logic
		if (startupListDTO.getStartYear() > 0) {
			final ZonedDateTime finalZdtstart = zdtstart;
			if (zdtend != null) {
				final ZonedDateTime finalZdtend = zdtend; // Ensure finality for lambda use
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder.between(root.get("createdtimestamp"),
						finalZdtstart, finalZdtend);
			} else {
				dateSpec = (root, query, criteriaBuilder) -> criteriaBuilder
						.greaterThanOrEqualTo(root.get("createdtimestamp"), finalZdtstart);
			}
		} else {
			dateSpec = null;
		}

		// District Filter Specification
		if (startupListDTO.getDistrict() != null && !startupListDTO.getDistrict().isEmpty()
				&& !startupListDTO.getDistrict().equalsIgnoreCase("ALL")) {
			districtSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("district"),
					"%" + startupListDTO.getDistrict() + "%");
		}

		// Hub Filter Specification
		if (startupListDTO.getHub() != null && !startupListDTO.getHub().isEmpty()
				&& !startupListDTO.getHub().equalsIgnoreCase("ALL")) {
			hubSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("partnername"),
					"%" + startupListDTO.getHub() + "%");
		}

		// Onboard Type Specification
		if (startupListDTO.getOnboardType() != 0) {
			if (startupListDTO.getOnboardType() == 1) {
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("imported"), true);
			} else {
				onboardTypeSpec = (root, query, criteriaBuilder) -> criteriaBuilder.notEqual(root.get("imported"),
						true);
			}
		}

		// Search String Specification
		if (startupListDTO.getSearchString() != null && !startupListDTO.getSearchString().isEmpty()) {
			searchStringSpec = (root, query, criteriaBuilder) -> criteriaBuilder.like(
					criteriaBuilder.lower(root.get("startupname")),
					"%" + startupListDTO.getSearchString().toLowerCase() + "%");
		}
		List<Integer> selectedIds = new ArrayList<>();
		int phaseValue = 0;
		if (startupListDTO.getPhaseValue() != null) {
			if (startupListDTO.getPhaseValue().equalsIgnoreCase("BDD First Connect")) {
				phaseValue = 9;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("BDD Deep Dive")) {
				phaseValue = 12;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("IC")) {
				phaseValue = 14;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("PSC")) {
				phaseValue = 30;
			} else if (startupListDTO.getPhaseValue().equalsIgnoreCase("LDD & FDD")) {
				phaseValue = 19;
			}
			final long finalPhaseValue = phaseValue;
			if (finalPhaseValue > 0) {
				statusSpec = (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("selected"),
						finalPhaseValue);
			} else {
				if (startupListDTO.getStatus() == 1) {
					selectedIds = Arrays.asList(9, 12, 14, 30, 19);
					final List<Integer> statusList = selectedIds;
					statusSpec = (root, query, criteriaBuilder) -> root.get("selected").in(statusList);
				}
			}
		}
		// Combine all specifications
		combinedSpec = Specification.where(fundSpec).and(activeSpec).and(dateSpec).and(districtSpec).and(hubSpec)
				.and(mentorshipSpec).and(onboardTypeSpec).and(searchStringSpec).and(statusSpec);

		// Fetch the filtered data
		startupPartnerModelPage = startupPartnerRepository.findAll(combinedSpec, paging);

		// Map the results to DTOs
		if (!startupPartnerModelPage.isEmpty()) {
			startupPartnerModelList = startupPartnerModelPage.getContent();
			if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
				startupDTOList = startupPartnerModelList.stream()
						.map(this::constructSCSTStartupDTOfromStartupPartnerModel).collect(Collectors.toList());

				startupListDTO.setCount(startupPartnerModelPage.getTotalElements());
				startupListDTO.setTotalPages(startupPartnerModelPage.getTotalPages());
				startupListDTO.setStartups(startupDTOList);
			}
		}

		// Return the response
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		startupListDTO.setResponse(responseDTO);
		return new ResponseEntity<StartupListDTO>(startupListDTO, HttpStatus.OK);
	}

	public ResponseEntity<AdminRemarksPageDTO> scstMentorRemarksList(AdminRemarksPageDTO adminRemarksPageDTO) {
		Page<MentorRemarksModel> adminRemarksModelPage = null;
		Pageable paging = null;
		List<AdminRemarksDTO> adminRemarksDTOList = new ArrayList<>();
		if (adminRemarksPageDTO.getPageNumber() > 0 && adminRemarksPageDTO.getListSize() > 0) {
			paging = PageRequest.of(adminRemarksPageDTO.getPageNumber() - 1, adminRemarksPageDTO.getListSize(),
					Sort.by("createdtime").descending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("createdtime").descending());
		}
		adminRemarksModelPage = mentorRemarksRepository.findByStartupidAndActive(adminRemarksPageDTO.getStartupId(),
				true, paging);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		if (adminRemarksModelPage != null && adminRemarksModelPage.getContent().size() > 0) {
			List<MentorRemarksModel> adminRemarksModelsList = adminRemarksModelPage.getContent();
			for (MentorRemarksModel adminRemarksModel : adminRemarksModelsList) {
				AdminRemarksDTO adminRemarksDTO = new AdminRemarksDTO();
				String remarksBy = "";
				if (adminRemarksModel.getRemarks() != null && !adminRemarksModel.getRemarks().isEmpty()) {
					adminRemarksDTO.setId(adminRemarksModel.getId());
					adminRemarksDTO.setRemarks(adminRemarksModel.getRemarks());
					adminRemarksDTO.setSubmittedTime(formatter.format(adminRemarksModel.getCreatedtime()));
					if (adminRemarksModel.getStatus() == 4) {
						remarksBy = "Evaluation";
					} else if (adminRemarksModel.getStatus() == 9) {
						remarksBy = "BDD First Connect";
					} else if (adminRemarksModel.getStatus() == 12) {
						remarksBy = "BDD Deep Dive";
					} else if (adminRemarksModel.getStatus() == 14) {
						remarksBy = "IC";
					} else if (adminRemarksModel.getStatus() == 30) {
						remarksBy = "PSC";
					} else if (adminRemarksModel.getStatus() == 19) {
						remarksBy = "LDD & FDD";
					} else if (adminRemarksModel.getStatus() == 23) {
						remarksBy = "CP";
					}
					adminRemarksDTO.setPhase(remarksBy);
					if (adminRemarksModel.getDocumentname() != null && !adminRemarksModel.getDocumentname().isEmpty()) {
						String fileName = adminRemarksModel.getDocumentname();

						String preSignedFileUrl = awsUtil.getpreSignedFileUsingBucket(5, "profile", fileName);
						if (!preSignedFileUrl.isEmpty()) {
							adminRemarksDTO.setDocumentname(preSignedFileUrl);
						} else {
							logger.warn("Get Image File URL Failed " + fileName);
						}
					}
					adminRemarksDTOList.add(adminRemarksDTO);
				}
			}
			adminRemarksPageDTO.setMentorRemarksList(adminRemarksDTOList);
			adminRemarksPageDTO.setCount(adminRemarksModelPage.getTotalElements());
			adminRemarksPageDTO.setTotalPages(adminRemarksModelPage.getTotalPages());
		}
		return new ResponseEntity<AdminRemarksPageDTO>(adminRemarksPageDTO, HttpStatus.OK);
	}
}