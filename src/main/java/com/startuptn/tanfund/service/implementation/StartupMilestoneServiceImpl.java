package com.startuptn.tanfund.service.implementation;

import java.time.Month;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.MilestoneFavouriteDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupMilestoneDTO;
import com.startuptn.tanfund.dto.StartupMilestoneDashboardDTO;
import com.startuptn.tanfund.dto.StartupMilestoneListDTO;
import com.startuptn.tanfund.entitymodel.StartupMilestoneModel;
import com.startuptn.tanfund.entitymodel.StartupPmtNotificationLogModel;
import com.startuptn.tanfund.entitymodel.StartupPmtNotificationModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.StartupMilestoneRepository;
import com.startuptn.tanfund.repository.StartupPmtNotificationLogRepository;
import com.startuptn.tanfund.repository.StartupPmtNotificationRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.StartupMilestoneService;
import com.startuptn.tanfund.util.EmailUtilV2;

@Service
public class StartupMilestoneServiceImpl implements StartupMilestoneService {

	@Autowired
	private EmailUtilV2 emailUtilV2;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupMilestoneRepository startupMilestoneRepository;

	@Autowired
	private StartupPmtNotificationRepository startupPmtNotificationRepository;

	@Autowired
	private StartupPmtNotificationLogRepository startupPmtNotificationLogRepository;

	public ResponseEntity<ResponseDTO> save(StartupMilestoneDTO startupMilestoneDTO) {

		ResponseDTO response = new ResponseDTO();
		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		long milestoneId = startupMilestoneDTO.getId() > 0 ? startupMilestoneDTO.getId() : 0;

		StartupMilestoneModel startupMilestone = startupMilestoneRepository.findByIdAndActive(milestoneId, true);
		if (startupMilestone != null) {

			startupMilestone.setId(milestoneId);
			startupMilestone.setStartupid(startupMilestoneDTO.getStartupId());
			startupMilestone.setName(startupMilestoneDTO.getName());
			startupMilestone.setMetrictrack(startupMilestoneDTO.getMetricTrack());
			startupMilestone.setTarget(startupMilestoneDTO.getTarget());
			startupMilestone.setCurrentlyachieved(startupMilestoneDTO.getCurrentlyAchieved());
			startupMilestone.setDuedate(startupMilestoneDTO.getDueDate());
			startupMilestone.setMilestonenumber(startupMilestoneDTO.getMilestoneNumber());
			startupMilestone.setModifiedby(userModel.getName());
			startupMilestone.setModifiedtimestamp(ZonedDateTime.now());

			StartupPmtNotificationModel startupPmtNotificationModel = startupPmtNotificationRepository
					.findByActiveAndMilestoneidAndStatusAndCurrentstatus(true, startupMilestone.getId(), 1, 1);

			if (startupPmtNotificationModel != null) {

				StartupPmtNotificationModel startupPmtNotificationDeactivate = startupPmtNotificationRepository
						.findByActiveAndMilestoneidAndStatusAndCurrentstatus(true, startupMilestone.getId(), 1, 2);
				if (startupPmtNotificationDeactivate != null) {

					startupPmtNotificationDeactivate.setActive(false);
					startupPmtNotificationDeactivate.setModifiedby(jwtTokenUtil.getUserName());
					startupPmtNotificationDeactivate.setModifiedtime(ZonedDateTime.now());
					startupPmtNotificationRepository.save(startupPmtNotificationDeactivate);
				}

				startupPmtNotificationModel.setId(startupPmtNotificationModel.getId());
				startupPmtNotificationModel.setStatus(1);
				startupPmtNotificationModel.setCurrentstatus(2);
				startupPmtNotificationModel.setModifiedby(jwtTokenUtil.getUserName());
				startupPmtNotificationModel.setModifiedtime(ZonedDateTime.now());

				startupPmtNotificationModel = startupPmtNotificationRepository.save(startupPmtNotificationModel);

				StartupPmtNotificationLogModel startupPmtNotificationLog = StartupPmtNotificationLogModel.builder()
						.id(0).currentstatus(2).milestoneid(startupMilestoneDTO.getId()).status(1).active(true)
						.type("Milestone").createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now())
						.build();

				startupPmtNotificationLogRepository.save(startupPmtNotificationLog);

				HashMap<String, String> hashMap = new HashMap<String, String>();
				hashMap.put("startupname", userModel.getName());

				emailUtilV2.sendEmail(userModel.getEmail(), hashMap, "MILESTONE_UPDATE", "Tanfund");
			}

		} else {
			startupMilestone = StartupMilestoneModel.builder().id(milestoneId).startupid(userModel.getId())
					.name(startupMilestoneDTO.getName()).metrictrack(startupMilestoneDTO.getMetricTrack())
					.target(startupMilestoneDTO.getTarget())
					.currentlyachieved(startupMilestoneDTO.getCurrentlyAchieved())
					.duedate(startupMilestoneDTO.getDueDate()).active(true).createdby(userModel.getName())
					.createdtimestamp(ZonedDateTime.now()).build();
		}

		if (startupMilestoneDTO.getCurrentlyAchieved() >= startupMilestoneDTO.getTarget()) {
			startupMilestone.setStatus(true);
			startupMilestone.setCompletiondate(ZonedDateTime.now());
		}

		startupMilestoneRepository.save(startupMilestone);

		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> editRequest(StartupMilestoneDTO startupMilestoneDTO) {

		if (startupMilestoneDTO.getId() > 0) {

			StartupMilestoneModel startupMilestoneMetric = startupMilestoneRepository
					.findByIdAndActive(startupMilestoneDTO.getId(), true);
			if (startupMilestoneMetric != null && startupMilestoneMetric.isStatus() == false) {

				// Current Status
				// 0 - Requested By Startup
				// 1 - Grandted By Admin
				// 2 - Updated By Startup

				StartupPmtNotificationModel startupPmtNotificationModel = StartupPmtNotificationModel.builder().id(0)
						.milestoneid(startupMilestoneDTO.getId()).status(0).active(true).type("Milestone")
						.currentstatus(0).createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now())
						.build();

				startupPmtNotificationModel = startupPmtNotificationRepository.save(startupPmtNotificationModel);

				StartupPmtNotificationLogModel startupPmtNotificationLog = StartupPmtNotificationLogModel.builder()
						.id(0).milestoneid(startupMilestoneDTO.getId()).currentstatus(0).status(0).active(true)
						.type("Milestone").createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now())
						.build();

				startupPmtNotificationLogRepository.save(startupPmtNotificationLog);

				UserModel usermodel = userRepository.findByIdAndActive(startupMilestoneMetric.getStartupid(), true);

				HashMap<String, String> hashMap = new HashMap<String, String>();
				hashMap.put("startupname", usermodel.getName());

				emailUtilV2.sendEmail(usermodel.getEmail(), hashMap, "REQUEST_FOR_EDIT_ACCESS_TO_MILESTONE", "Tanfund");
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> editApproval(StartupMilestoneDTO startupMilestoneDTO) {

		if (startupMilestoneDTO.getId() > 0) {
			StartupPmtNotificationModel startupPmtNotificationModel = startupPmtNotificationRepository
					.findByActiveAndMilestoneidAndStatusAndCurrentstatus(true, startupMilestoneDTO.getId(), 0, 0);

			if (startupPmtNotificationModel == null) {
				throw new TanfundException(ErrorEnum.INVALID_ID);
			}
			startupPmtNotificationModel.setId(startupPmtNotificationModel.getId());
			startupPmtNotificationModel.setStatus(1);
			startupPmtNotificationModel.setCurrentstatus(1);
			startupPmtNotificationModel.setModifiedby(jwtTokenUtil.getUserName());
			startupPmtNotificationModel.setModifiedtime(ZonedDateTime.now());

			startupPmtNotificationModel = startupPmtNotificationRepository.save(startupPmtNotificationModel);

			StartupPmtNotificationLogModel startupPmtNotificationLog = StartupPmtNotificationLogModel.builder().id(0)
					.currentstatus(1).milestoneid(startupMilestoneDTO.getId()).status(1).active(true).type("Milestone")
					.createdby(jwtTokenUtil.getUserName()).createdtime(ZonedDateTime.now()).build();

			startupPmtNotificationLogRepository.save(startupPmtNotificationLog);

			UserModel usermodel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

			HashMap<String, String> hashMap = new HashMap<String, String>();
			hashMap.put("startupname", usermodel.getName());

			emailUtilV2.sendEmail(usermodel.getEmail(), hashMap, "EDIT_ACCESS_GRANTED", "Tanfund");
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<StartupMilestoneListDTO> list(StartupMilestoneListDTO startupMilestoneListDTO) {

		Page<StartupMilestoneModel> startupMilestonePageList = null;
		Pageable paging = null;
		List<StartupMilestoneDTO> startupMilestoneList = new ArrayList<>();

		long startupId = startupMilestoneListDTO.getStartupId();

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		if (startupMilestoneListDTO.getPageNumber() > 0 && startupMilestoneListDTO.getListSize() > 0) {
			paging = PageRequest.of(startupMilestoneListDTO.getPageNumber() - 1, startupMilestoneListDTO.getListSize(),
					Sort.by("duedate").ascending());
		} else {
			paging = PageRequest.of(0, 10, Sort.by("duedate").ascending());
		}

		ZonedDateTime startDateTime = null;
		ZonedDateTime endDateTime = null;
		if (startupMilestoneListDTO.getStartDate() != null) {
			startDateTime = startupMilestoneListDTO.getStartDate().atTime(23, 59, 59).atZone(ZoneId.of("Asia/Kolkata"));
			if (startupMilestoneListDTO.getEndDate() != null) {
				endDateTime = startupMilestoneListDTO.getEndDate().atTime(00, 00, 00).atZone(ZoneId.of("Asia/Kolkata"));
			} else {
				endDateTime = ZonedDateTime.now();
			}
		}

		if (startupId > 0) {
			if (startupMilestoneListDTO.getSearchString() != null
					&& !startupMilestoneListDTO.getSearchString().isEmpty()) {
				if (startDateTime != null && endDateTime != null) {
					startupMilestonePageList = startupMilestoneRepository
							.findByNameContainsIgnoreCaseAndStartupidAndActiveAndCreatedtimestampBetween(
									startupMilestoneListDTO.getSearchString(), startupId, true, startDateTime,
									endDateTime, paging);
				} else {
					startupMilestonePageList = startupMilestoneRepository
							.findByNameContainsIgnoreCaseAndStartupidAndActive(
									startupMilestoneListDTO.getSearchString(), startupId, true, paging);
				}
			} else {
				if (startDateTime != null && endDateTime != null) {
					startupMilestonePageList = startupMilestoneRepository
							.findByStartupidAndActiveAndCreatedtimestampBetween(startupId, true, startDateTime,
									endDateTime, paging);
				} else {
					startupMilestonePageList = startupMilestoneRepository.findByStartupidAndActive(startupId, true,
							paging);
				}
			}
		}

		List<StartupMilestoneModel> startupMilestoneModelList = startupMilestonePageList.getContent();
		if (startupMilestoneModelList != null && startupMilestoneModelList.size() > 0) {
			if (startupMilestoneListDTO.getProgress() > 0) {
				List<Long> milstoneIdList = new ArrayList<>();
				for (StartupMilestoneModel startupMilestoneModel : startupMilestoneModelList) {
					milstoneIdList.add(startupMilestoneModel.getId());
				}

				if (startupMilestoneListDTO.getProgress() == 1) {
					startupMilestoneModelList = startupMilestoneRepository.getInprogressMilestoneDetails(true, 1, 1,
							milstoneIdList);
				} else if (startupMilestoneListDTO.getProgress() == 2) {
					startupMilestoneModelList = startupMilestoneRepository.getRequstedMilestoneDetails(true, 0, 0,
							milstoneIdList);
				} else if (startupMilestoneListDTO.getProgress() == 3) {
					startupMilestoneModelList = startupMilestoneRepository.getAchivedMilestoneDetails(true,
							milstoneIdList);
				}
			}

			if (userModel.getRoleid() == 16) {
				startupMilestoneList = startupMilestoneModelList.stream().map(this::constructStartupMilestoneMetric)
						.sorted(Comparator.comparing(dto -> dto.getStatus().equals("Requested") ? 0 : 1))
						.collect(Collectors.toList());
			} else {
				startupMilestoneList = startupMilestoneModelList.stream().map(this::constructStartupMilestoneMetric)
						.collect(Collectors.toList());
			}

			startupMilestoneListDTO.setCount(startupMilestonePageList.getTotalElements());
			startupMilestoneListDTO.setTotalPages(startupMilestonePageList.getTotalPages());
			startupMilestoneListDTO.setMilestones(startupMilestoneList);
		} else {
			startupMilestoneListDTO.setCount(0);
			startupMilestoneListDTO.setTotalPages(0);
			startupMilestoneListDTO.setMilestones(startupMilestoneList);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		startupMilestoneListDTO.setResponse(response);

		return new ResponseEntity<StartupMilestoneListDTO>(startupMilestoneListDTO, HttpStatus.OK);
	}

	private StartupMilestoneDTO constructStartupMilestoneMetric(StartupMilestoneModel startupMilestone) {

		StartupMilestoneDTO startupMilestoneMetricDTO = StartupMilestoneDTO.builder().id(startupMilestone.getId())
				.startupId(startupMilestone.getStartupid()).name(startupMilestone.getName())
				.metricTrack(startupMilestone.getMetrictrack()).target(startupMilestone.getTarget())
				.currentlyAchieved(startupMilestone.getCurrentlyachieved()).dueDate(startupMilestone.getDuedate())
				.favourite(startupMilestone.isFavourite()).build();

		ZonedDateTime lastUpdatedTime = startupMilestone.getCreatedtimestamp();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		String updatedDate = formatter.format(lastUpdatedTime);
		startupMilestoneMetricDTO.setLastUpdatedTime(updatedDate);

		Month createdMonth = lastUpdatedTime.getMonth();
		Month currentMonth = ZonedDateTime.now().getMonth();

		String currentStatus = "";

		if (createdMonth.equals(currentMonth)) {
			startupMilestoneMetricDTO.setRequestEdit(true);
		} else {
			if (startupMilestone.getModifiedtimestamp() != null
					&& startupMilestone.getModifiedtimestamp().getMonth().equals(currentMonth)) {

				startupMilestoneMetricDTO.setRequestEdit(true);
			} else {
				startupMilestoneMetricDTO.setRequestEdit(false);
			}
		}

		StartupPmtNotificationModel startupPmtNotificationModel = startupPmtNotificationRepository
				.findByActiveAndMilestoneidAndStatusAndCurrentstatus(true, startupMilestone.getId(), 0, 0);
		if (startupPmtNotificationModel != null) {
			startupMilestoneMetricDTO.setRequestEdit(false);
			currentStatus = "Requested";
		} else {
			StartupPmtNotificationModel startupPmtNotification = startupPmtNotificationRepository
					.findByActiveAndMilestoneidAndStatusAndCurrentstatus(true, startupMilestone.getId(), 1, 1);
			if (startupPmtNotification != null) {
				startupMilestoneMetricDTO.setRequestEdit(false);
			} else {
				StartupPmtNotificationModel startupPmtNotifications = startupPmtNotificationRepository
						.findByActiveAndMilestoneidAndStatusAndCurrentstatus(true, startupMilestone.getId(), 1, 2);
				if (startupPmtNotifications != null) {
					if (startupMilestone.getModifiedtimestamp() != null
							&& startupMilestone.getModifiedtimestamp().getMonth().equals(currentMonth)) {
						startupMilestoneMetricDTO.setRequestEdit(true);
					} else {
						startupMilestoneMetricDTO.setRequestEdit(false);
					}
				}
			}
		}

		if (currentStatus == null || currentStatus.isEmpty()) {
			if (startupMilestone.getCurrentlyachieved() >= startupMilestone.getTarget()) {
				currentStatus = "Achieved";
			} else {
				currentStatus = "Inprogress";
			}
		}
		startupMilestoneMetricDTO.setStatus(currentStatus);

		return startupMilestoneMetricDTO;
	}

	public ResponseEntity<StartupMilestoneDashboardDTO> dashboard(long startupId) {
		StartupMilestoneDashboardDTO startupMilestoneDashboardDTO = new StartupMilestoneDashboardDTO();

		List<StartupMilestoneModel> startupMilestoneMetricList = startupMilestoneRepository
				.findByActiveAndStartupid(true, startupId);
		long percentage = 0;
		List<Long> totalPercentage = new ArrayList<>();
		if (startupMilestoneMetricList != null && startupMilestoneMetricList.size() > 0) {
			List<StartupMilestoneDTO> startupMilestoneMetricDTOList = new ArrayList<>();
			List<MilestoneFavouriteDTO> milestoneFavouriteDTOList = new ArrayList<>();
			for (StartupMilestoneModel startupMilestone : startupMilestoneMetricList) {

				if (startupMilestone.getCurrentlyachieved() < startupMilestone.getTarget()) {
					StartupMilestoneDTO startupMilestoneMetricDTO = StartupMilestoneDTO.builder()
							.id(startupMilestone.getId()).startupId(startupMilestone.getStartupid())
							.name(startupMilestone.getName()).target(startupMilestone.getTarget())
							.metricTrack(startupMilestone.getMetrictrack())
							.currentlyAchieved(startupMilestone.getCurrentlyachieved()).build();

					if (startupMilestone.getMetrictrack() != null && !startupMilestone.getMetrictrack().isEmpty()) {
						if (startupMilestone.getMetrictrack().equals("Sales")) {

							startupMilestoneMetricDTO
									.setImage("https://startuptn-public-files.s3.ap-south-1.amazonaws.com/sales.png");
							startupMilestoneMetricDTO.setBgColour("#A6F5FF");
							startupMilestoneMetricDTO.setBarColour("#00BDD6");

						} else if (startupMilestone.getMetrictrack().equals("Customer")) {

							startupMilestoneMetricDTO.setImage(
									"https://startuptn-public-files.s3.ap-south-1.amazonaws.com/customer.png");
							startupMilestoneMetricDTO.setBgColour("#D9CBF6");
							startupMilestoneMetricDTO.setBarColour("#00BDD6");

						} else if (startupMilestone.getMetrictrack().equals("Partnerships")) {

							startupMilestoneMetricDTO
									.setImage("https://startuptn-public-files.s3.ap-south-1.amazonaws.com/partner.png");
							startupMilestoneMetricDTO.setBgColour("#C5D1F7");
							startupMilestoneMetricDTO.setBarColour("#00BDD6");
						} else {

							startupMilestoneMetricDTO
									.setImage("https://startuptn-public-files.s3.ap-south-1.amazonaws.com/sales.png");
							startupMilestoneMetricDTO.setBgColour("#A6F5FF");
							startupMilestoneMetricDTO.setBarColour("#00BDD6");
						}
					} else {

						startupMilestoneMetricDTO
								.setImage("https://startuptn-public-files.s3.ap-south-1.amazonaws.com/sales.png");
						startupMilestoneMetricDTO.setBgColour("#A6F5FF");
						startupMilestoneMetricDTO.setBarColour("#00BDD6");
					}

					percentage = Math.round(
							((double) startupMilestone.getCurrentlyachieved() / startupMilestone.getTarget()) * 100);
					if (percentage < 100) {
						startupMilestoneMetricDTO.setTargetPercentage(percentage + "%");
					} else {
						startupMilestoneMetricDTO.setTargetPercentage("100%");
					}

					if (percentage > 0) {
						totalPercentage.add(percentage);
					}

					if (startupMilestone.getName() != null && !startupMilestone.getName().isEmpty()) {

						StartupMilestoneModel existingStartupMilestone = startupMilestoneRepository
								.getExtistingMilestoneUsingNameAndStatus(true, startupMilestone.getName(), startupId);

						if (existingStartupMilestone != null && startupMilestone.getCurrentlyachieved() > 0) {
							double currentMilestone = startupMilestone.getCurrentlyachieved();
							double perviousMilestone = existingStartupMilestone.getCurrentlyachieved();

							if (currentMilestone > perviousMilestone) {
								// Profit case
								double profitPercentage = ((currentMilestone - perviousMilestone) / perviousMilestone)
										* 100;
								startupMilestoneMetricDTO.setMilestoneUp(Math.round(profitPercentage) + "%");
							} else if (currentMilestone < perviousMilestone) {
								// Loss case
								double lossPercentage = ((perviousMilestone - currentMilestone) / perviousMilestone)
										* 100;
								startupMilestoneMetricDTO.setMilestoneDown(Math.round(lossPercentage) + "%");
							}
						}
					}
					startupMilestoneMetricDTOList.add(startupMilestoneMetricDTO);
				}

				if (startupMilestone.isFavourite() == true) {
					String status = null;
					if (startupMilestone.getCurrentlyachieved() >= startupMilestone.getTarget()) {
						status = "Achieved";
					} else {
						status = "Inprogress";
					}

					MilestoneFavouriteDTO milestoneFavouriteDTO = MilestoneFavouriteDTO.builder()
							.name(startupMilestone.getName()).status(status).build();

					milestoneFavouriteDTOList.add(milestoneFavouriteDTO);
				}
			}
			startupMilestoneDashboardDTO.setMilestones(startupMilestoneMetricDTOList);
			startupMilestoneDashboardDTO.setFavourites(milestoneFavouriteDTOList);

			long sum = 0;
			if (totalPercentage != null && totalPercentage.size() > 0) {
				for (long total : totalPercentage) {
					sum += total;
				}
				long overallPercentage = Math.round((double) sum / totalPercentage.size());
				if (overallPercentage < 100) {
					startupMilestoneDashboardDTO.setOverallProgress(overallPercentage + "%");
				} else {
					startupMilestoneDashboardDTO.setOverallProgress("100%");
				}
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");
		startupMilestoneDashboardDTO.setResponse(response);

		return new ResponseEntity<StartupMilestoneDashboardDTO>(startupMilestoneDashboardDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> delete(long id) {

		StartupMilestoneModel startupMilestone = startupMilestoneRepository.findByIdAndActive(id, true);
		if (startupMilestone == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		startupMilestone.setActive(false);
		startupMilestone.setModifiedby(jwtTokenUtil.getUserName());
		startupMilestone.setModifiedtimestamp(ZonedDateTime.now());

		startupMilestoneRepository.save(startupMilestone);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<StartupMilestoneDTO> get(long id) {

		StartupMilestoneModel startupMilestone = startupMilestoneRepository.findByIdAndActive(id, true);
		if (startupMilestone == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		StartupMilestoneDTO startupMilestoneDTO = constructStartupMilestoneMetric(startupMilestone);
		startupMilestoneDTO.setEdit(false);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		startupMilestoneDTO.setResponse(response);

		return new ResponseEntity<StartupMilestoneDTO>(startupMilestoneDTO, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> favouriteSave(StartupMilestoneDTO startupMilestoneDTO) {

		if (startupMilestoneDTO.getId() > 0) {

			StartupMilestoneModel startupMilestone = startupMilestoneRepository
					.findByIdAndActive(startupMilestoneDTO.getId(), true);
			if (startupMilestone == null) {
				throw new TanfundException(ErrorEnum.INVALID_ID);
			}

			startupMilestone.setId(startupMilestone.getId());
			startupMilestone.setFavourite(startupMilestoneDTO.isFavourite());
			startupMilestone.setModifiedby(jwtTokenUtil.getUserName());
			startupMilestone.setModifiedtimestamp(ZonedDateTime.now());

			startupMilestoneRepository.save(startupMilestone);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}
}