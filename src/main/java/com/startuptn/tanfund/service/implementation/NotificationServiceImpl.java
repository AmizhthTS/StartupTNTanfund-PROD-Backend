package com.startuptn.tanfund.service.implementation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.NotificationDTO;
import com.startuptn.tanfund.dto.NotificationDetailsDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.ThresholdAlertDTO;
import com.startuptn.tanfund.dto.ThresholdAlertDetailsDTO;
import com.startuptn.tanfund.entitymodel.StartupEvaluationStatusModel;
import com.startuptn.tanfund.entitymodel.StartupPartnerModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.repository.AgingNotificationConfigRepository;
import com.startuptn.tanfund.repository.DocumentsRepository;
import com.startuptn.tanfund.repository.StartupEvaluationStatusRepository;
import com.startuptn.tanfund.repository.StartupPartnerRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.NotificationService;

@Service
public class NotificationServiceImpl implements NotificationService {

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupPartnerRepository startupPartnerRepository;

	@Autowired
	private StartupEvaluationStatusRepository startupEvaluationStatusRepository;

	@Autowired
	private DocumentsRepository documentsRepository;

	@Autowired
	private AgingNotificationConfigRepository agingNotificationConfigRepository;

	@Override
	public ResponseEntity<NotificationDTO> list() {
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);
		NotificationDTO notificationDTO = new NotificationDTO();
		int totalCount = 0;
		List<StartupPartnerModel> startupPartnerModelList = null;

		if (userModel.getRoleid() == 3) {
//			Integer startupCount = startupPartnerRepository.getEvaluatorsStartupCount(true, "Evaluation",
//					userModel.getId(), 1, "scst", 0);
			Integer startupCount = startupPartnerRepository.getEvaluatorsStartupCountByAbsent(true, "Evaluation",
					userModel.getId(), 1, "scst", 0, false);
			if (startupCount != null && startupCount > 0) {
				notificationDTO.setNotification(getEvaluator(startupCount));
			}
		} else if (userModel.getRoleid() == 7) {
			startupPartnerModelList = startupPartnerRepository.findByActiveAndFundAndPartnerorinvestorid(true, "scst",
					userModel.getId());
		} else {
			startupPartnerModelList = startupPartnerRepository.findByActiveAndFund(true, "scst");
		}
		if (startupPartnerModelList != null && startupPartnerModelList.size() > 0) {
			if (userModel.getRoleid() == 7) {
				notificationDTO.setNotification(getHub(startupPartnerModelList));
			} else if (userModel.getRoleid() == 8) {
				notificationDTO.setNotification(getHubAdmin(startupPartnerModelList));
			} else if (userModel.getRoleid() == 9) {
				notificationDTO.setNotification(getScstAdmin(startupPartnerModelList));
			} else if (userModel.getRoleid() == 10) {
				notificationDTO.setNotification(getBdd(startupPartnerModelList));
			} else if (userModel.getRoleid() == 11) {
				notificationDTO.setNotification(getMentorship(startupPartnerModelList));
			} else if (userModel.getRoleid() == 12) {
				notificationDTO.setNotification(getIc(startupPartnerModelList));
			} else if (userModel.getRoleid() == 13) {
				notificationDTO.setNotification(getPsc(startupPartnerModelList));
			} else if (userModel.getRoleid() == 14) {
				notificationDTO.setNotification(getLdd(startupPartnerModelList));
			} else if (userModel.getRoleid() == 15) {
				notificationDTO.setNotification(getFdd(startupPartnerModelList));
			}
		}

		if (notificationDTO.getNotification() != null) {
			totalCount = notificationDTO.getNotification().size();
		}
		notificationDTO.setCount(totalCount);
		ResponseDTO responseDTO = new ResponseDTO();
		responseDTO.setResponseStatus("Success");
		notificationDTO.setResponse(responseDTO);
		return new ResponseEntity<NotificationDTO>(notificationDTO, HttpStatus.OK);
	}

	private List<NotificationDetailsDTO> getScstAdmin(List<StartupPartnerModel> startupPartnerModelList) {

		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 28 BDD Approval Pending (admin only)
		List<Long> startupIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 28)
				.map(StartupPartnerModel::getStartupid).collect(Collectors.toList());

		List<StartupEvaluationStatusModel> startupEvaluationStatusModelList2 = startupEvaluationStatusRepository
				.findByStartupidInAndActive(startupIds, true);

		List<StartupEvaluationStatusModel> startupEvaluationStatusModelList = startupEvaluationStatusModelList2.stream()
				.filter(startupEvaluationStatusModel -> startupEvaluationStatusModel.getAdminapproved() == null)
				.collect(Collectors.toList());

		count = startupEvaluationStatusModelList != null
				? startupEvaluationStatusModelList.size() > 0 ? startupEvaluationStatusModelList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}

			notificationDetailsDTO.setMessage(count + startupString + "Pending for BDD Approval");
			notificationDetailsDTO.setStatus(28);
			notificationDetailsDTO.setPhase("Evaluation");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		// 6 BDD First Connect Report under Review
		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 6).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}
			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for BDD Deep Dive Approval");
			notificationDetailsDTO.setStatus(6);
			notificationDetailsDTO.setPhase("BDD First Connect");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		// 10 BDD Deep Dive Report under Review
		startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 10).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}
			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for IC Approval");
			notificationDetailsDTO.setStatus(10);
			notificationDetailsDTO.setPhase("BDD Deep Dive");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		// 18 DD Report under Review (DD)
		startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 18).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}
			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for CP Stage Approval");
			notificationDetailsDTO.setStatus(18);
			notificationDetailsDTO.setPhase("LDD & FDD");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		// 21 CP Report under Review
		startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 21).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}
			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for Fund Sanction");
			notificationDetailsDTO.setStatus(21);
			notificationDetailsDTO.setPhase("CP");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		// 22 Approved for Fund Sanction
		startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 22).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}

			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for Fund Disbursal");
			notificationDetailsDTO.setStatus(22);
			notificationDetailsDTO.setPhase("Fund Sanctioned");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 24).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}

			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for CS Stage");
			notificationDetailsDTO.setStatus(24);
			notificationDetailsDTO.setPhase("Fund Disbursement");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getHubAdmin(List<StartupPartnerModel> startupPartnerModelList) {

		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 28 BDD Approval Pending (Hub Admin only)
		List<Long> startupIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 28)
				.map(StartupPartnerModel::getStartupid).collect(Collectors.toList());

		List<StartupEvaluationStatusModel> startupEvaluationStatusModelList2 = startupEvaluationStatusRepository
				.findByStartupidInAndActive(startupIds, true);

		List<StartupEvaluationStatusModel> startupEvaluationStatusModelList = startupEvaluationStatusModelList2.stream()
				.filter(startupEvaluationStatusModel -> startupEvaluationStatusModel.getHubapproved() == null)
				.collect(Collectors.toList());

		count = startupEvaluationStatusModelList != null
				? startupEvaluationStatusModelList.size() > 0 ? startupEvaluationStatusModelList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			}
			notificationDetailsDTO.setMessage(count + startupString + "Pending for BDD Approval");
			notificationDetailsDTO.setStatus(28);
			notificationDetailsDTO.setPhase("Evaluation");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getBdd(List<StartupPartnerModel> startupPartnerModelList) {

		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 5 BDD First Connect Details Submitted by Startup
		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 5).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			}
			notificationDetailsDTO.setMessage(count + startupString + "Pending for BDD First Connect");
			notificationDetailsDTO.setStatus(5);
			notificationDetailsDTO.setPhase("BDD First Connect");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}

		// 8 BDD Deep Dive Details Submitted by Startup
		startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 8).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			} else {
				startupString = " Startup ";
			}
			notificationDetailsDTO = new NotificationDetailsDTO();
			notificationDetailsDTO.setMessage(count + startupString + "Pending for BDD Deep Dive");
			notificationDetailsDTO.setStatus(8);
			notificationDetailsDTO.setPhase("BDD Deep Dive");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getHub(List<StartupPartnerModel> startupPartnerModelList) {

		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 0 Validation Pending
		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 0).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			}
			notificationDetailsDTO.setMessage(count + startupString + "Pending for Validation");
			notificationDetailsDTO.setStatus(0);
			notificationDetailsDTO.setPhase("Screening");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getFdd(List<StartupPartnerModel> startupPartnerModelList) {
		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 17 DD Details Submitted by Startup
		List<Long> partnerIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 17).map(StartupPartnerModel::getId)
				.collect(Collectors.toList());

		count = partnerIds != null ? partnerIds.size() > 0 ? partnerIds.size() : 0 : 0;

		if (count > 0) {
			Integer fddReportSubmittedCount = documentsRepository.getCountByParentidInAndTypeAndActive(partnerIds,
					"FDD-REPORT", true);
			count = count - fddReportSubmittedCount;
			if (count != 0) {
				if (count > 1) {
					startupString = " Startups ";
				}
				notificationDetailsDTO.setMessage(count + startupString + "Pending for FDD Verification");
				notificationDetailsDTO.setStatus(17);
				notificationDetailsDTO.setPhase("LDD & FDD");
				notificationDetailsDTOList.add(notificationDetailsDTO);
			}
		}

		// 20 Approved for CP
		partnerIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 31).map(StartupPartnerModel::getId)
				.collect(Collectors.toList());

		count = partnerIds != null ? partnerIds.size() > 0 ? partnerIds.size() : 0 : 0;

		if (count > 0) {
			Integer fddReportSubmittedCount = documentsRepository.getCountByParentidInAndTypeAndActive(partnerIds,
					"CP-FDD-REPORT", true);
			count = count - fddReportSubmittedCount;
			if (count != 0) {
				if (count > 1) {
					startupString = " Startups ";
				} else {
					startupString = " Startup ";
				}
				notificationDetailsDTO = new NotificationDetailsDTO();
				notificationDetailsDTO.setMessage(count + startupString + "Pending for CP");
				notificationDetailsDTO.setStatus(31);
				notificationDetailsDTO.setPhase("LDD & FDD");
				notificationDetailsDTOList.add(notificationDetailsDTO);
			}
		}

		partnerIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 32).map(StartupPartnerModel::getId)
				.collect(Collectors.toList());

		count = partnerIds != null ? partnerIds.size() > 0 ? partnerIds.size() : 0 : 0;

		if (count > 0) {
			Integer fddReportSubmittedCount = documentsRepository.getCountByParentidInAndTypeAndActive(partnerIds,
					"CS-FDD-REPORT", true);
			count = count - fddReportSubmittedCount;
			if (count != 0) {
				if (count > 1) {
					startupString = " Startups ";
				} else {
					startupString = " Startup ";
				}
				notificationDetailsDTO = new NotificationDetailsDTO();
				notificationDetailsDTO.setMessage(count + startupString + "Pending for CS");
				notificationDetailsDTO.setStatus(32);
				notificationDetailsDTO.setPhase("LDD & FDD");
				notificationDetailsDTOList.add(notificationDetailsDTO);
			}
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getLdd(List<StartupPartnerModel> startupPartnerModelList) {
		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 17 DD Details Submitted by Startup
		List<Long> partnerIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 17).map(StartupPartnerModel::getId)
				.collect(Collectors.toList());
		count = partnerIds != null ? partnerIds.size() > 0 ? partnerIds.size() : 0 : 0;

		if (count > 0) {
			Integer fddReportSubmittedCount = documentsRepository.getCountByParentidInAndTypeAndActive(partnerIds,
					"LDD-REPORT", true);

			count = count - fddReportSubmittedCount;
			if (count != 0) {
				if (count > 1) {
					startupString = " Startups ";
				}
				notificationDetailsDTO.setMessage(count + startupString + "Pending for LDD Verification");
				notificationDetailsDTO.setStatus(17);
				notificationDetailsDTO.setPhase("LDD & FDD");
				notificationDetailsDTOList.add(notificationDetailsDTO);
			}
		}

		// 20 Approved for CP
		partnerIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 31).map(StartupPartnerModel::getId)
				.collect(Collectors.toList());

		count = partnerIds != null ? partnerIds.size() > 0 ? partnerIds.size() : 0 : 0;

		if (count > 0) {
			Integer fddReportSubmittedCount = documentsRepository.getCountByParentidInAndTypeAndActive(partnerIds,
					"CP-LDD-REPORT", true);

			count = count - fddReportSubmittedCount;
			if (count != 0) {
				if (count > 1) {
					startupString = " Startups ";
				} else {
					startupString = " Startup ";
				}
				notificationDetailsDTO = new NotificationDetailsDTO();
				notificationDetailsDTO.setMessage(count + startupString + "Pending for CP");
				notificationDetailsDTO.setStatus(31);
				notificationDetailsDTO.setPhase("LDD & FDD");
				notificationDetailsDTOList.add(notificationDetailsDTO);
			}
		}

		// 20 Approved for CP
		partnerIds = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 32).map(StartupPartnerModel::getId)
				.collect(Collectors.toList());

		count = partnerIds != null ? partnerIds.size() > 0 ? partnerIds.size() : 0 : 0;

		if (count > 0) {
			Integer fddReportSubmittedCount = documentsRepository.getCountByParentidInAndTypeAndActive(partnerIds,
					"CS-LDD-REPORT", true);

			count = count - fddReportSubmittedCount;
			if (count != 0) {
				if (count > 1) {
					startupString = " Startups ";
				} else {
					startupString = " Startup ";
				}
				notificationDetailsDTO = new NotificationDetailsDTO();
				notificationDetailsDTO.setMessage(count + startupString + "Pending for CS");
				notificationDetailsDTO.setStatus(32);
				notificationDetailsDTO.setPhase("LDD & FDD");
				notificationDetailsDTOList.add(notificationDetailsDTO);
			}
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getPsc(List<StartupPartnerModel> startupPartnerModelList) {
		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 13 Approved for PSC
		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 13).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			}
			notificationDetailsDTO.setMessage(count + startupString + "Pending for Due Diligence");
			notificationDetailsDTO.setStatus(13);
			notificationDetailsDTO.setPhase("PSC");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getIc(List<StartupPartnerModel> startupPartnerModelList) {
		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 11 Approved for IC
		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 11).collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;
		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			}
			notificationDetailsDTO.setMessage(count + startupString + "Pending for PSC");
			notificationDetailsDTO.setStatus(11);
			notificationDetailsDTO.setPhase("IC");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getMentorship(List<StartupPartnerModel> startupPartnerModelList) {
		int count = 0;
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		// 4 Approved for Mentorship
//		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
//				.filter(startupPartnerModel -> startupPartnerModel.getSelected() == 4).collect(Collectors.toList());
//		count = startupPartnerModelStatusList != null
//				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
//				: 0;

		List<Integer> validStatuses = Arrays.asList(4, 9, 12, 14, 19, 23, 30);

		List<StartupPartnerModel> startupPartnerModelStatusList = startupPartnerModelList.stream()
				.filter(startupPartnerModel -> validStatuses.contains(startupPartnerModel.getSelected()))
				.collect(Collectors.toList());
		count = startupPartnerModelStatusList != null
				? startupPartnerModelStatusList.size() > 0 ? startupPartnerModelStatusList.size() : 0
				: 0;

		if (count > 0) {
			if (count > 1) {
				startupString = " Startups ";
			}
			notificationDetailsDTO.setMessage(count + startupString + "Pending for Mentorship");
			notificationDetailsDTO.setStatus(4);
			notificationDetailsDTO.setPhase("Mentorship");
			notificationDetailsDTOList.add(notificationDetailsDTO);
		}
		return notificationDetailsDTOList;
	}

	private List<NotificationDetailsDTO> getEvaluator(int count) {
		String startupString = " Startup ";
		List<NotificationDetailsDTO> notificationDetailsDTOList = new ArrayList<>();
		NotificationDetailsDTO notificationDetailsDTO = new NotificationDetailsDTO();

		if (count > 1) {
			startupString = " Startups ";
		}
		notificationDetailsDTO.setMessage(count + startupString + "Pending for Evaluation");
		notificationDetailsDTO.setStatus(1);
		notificationDetailsDTO.setPhase("Evaluation");
		notificationDetailsDTOList.add(notificationDetailsDTO);

		return notificationDetailsDTOList;
	}

	public ResponseEntity<ThresholdAlertDTO> scstAdminThresholdAlert() {
		ResponseDTO responseDTO = new ResponseDTO();
		ThresholdAlertDTO thresholdAlertDTO = new ThresholdAlertDTO();
		List<ThresholdAlertDetailsDTO> thresholdAlertDetailsDTOList = new ArrayList<>();
		List<String> phaseList = Arrays.asList("Screening", "Evaluation", "BDD First Connect", "BDD Deep Dive", "IC",
				"PSC", "LDD & FDD", "CP");

		for (String phase : phaseList) {
			ThresholdAlertDetailsDTO thresholdAlertDetailsDTO = new ThresholdAlertDetailsDTO();
			List<Long> statusList = new ArrayList<Long>();
			long count = 0;
			long days = agingNotificationConfigRepository.getDaysByPhaseAndActive(phase, true);
			String startup = " Startup is";
			if (phase == "Screening") {
				statusList = Arrays.asList(0L);
			} else if (phase == "Evaluation") {
				statusList = Arrays.asList(1L);
			} else if (phase == "BDD First Connect") {
				statusList = Arrays.asList(3L, 5L);
			} else if (phase == "BDD Deep Dive") {
				statusList = Arrays.asList(7L, 8L);
			} else if (phase == "IC") {
				statusList = Arrays.asList(11L);
			} else if (phase == "PSC") {
				statusList = Arrays.asList(13L);
			} else if (phase == "LDD & FDD") {
				statusList = Arrays.asList(16L, 17L);
			} else if (phase == "CP") {
				statusList = Arrays.asList(20L);
			}
			if (days > 0) {
				for (long status : statusList) {
					Long startupCount = startupPartnerRepository.getGreaterThan7DaysCountByFundAndActive("scst", true,
							status, days);
					if (startupCount != null && startupCount > 0) {
						count = count + startupCount;
						if (count > 1) {
						}
					}
				}
				if (count > 0) {
					if (count > 1) {
						startup = " Startups are";
					}
					thresholdAlertDetailsDTO
							.setMessage(count + startup + " in " + phase + " for more than " + days + " days");
					thresholdAlertDetailsDTO.setPhase(phase);
					thresholdAlertDetailsDTOList.add(thresholdAlertDetailsDTO);
				}
			}

		}

		responseDTO.setResponseStatus("Success");
		thresholdAlertDTO.setThresholdAlert(thresholdAlertDetailsDTOList);
		thresholdAlertDTO.setCount(thresholdAlertDetailsDTOList.size());
		thresholdAlertDTO.setResponse(responseDTO);

		return new ResponseEntity<ThresholdAlertDTO>(thresholdAlertDTO, HttpStatus.OK);
	}

}