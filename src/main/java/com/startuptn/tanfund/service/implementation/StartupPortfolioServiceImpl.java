package com.startuptn.tanfund.service.implementation;

import java.io.ByteArrayInputStream;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.AverageOrderChartDTO;
import com.startuptn.tanfund.dto.AverageRevenueChartDTO;
import com.startuptn.tanfund.dto.CustomerChurnRateChartDTO;
import com.startuptn.tanfund.dto.CustomerLifetimeChartDTO;
import com.startuptn.tanfund.dto.ExpensesAnalysisChartDTO;
import com.startuptn.tanfund.dto.FundingDeployedChartDTO;
import com.startuptn.tanfund.dto.IncomeExpensesChartDTO;
import com.startuptn.tanfund.dto.MonthlySalesChartDTO;
import com.startuptn.tanfund.dto.PerformanceDashboardDTO;
import com.startuptn.tanfund.dto.PortfolioFinancialDashboardDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupPortfolioDTO;
import com.startuptn.tanfund.dto.StartupPortfolioDocumentsDTO;
import com.startuptn.tanfund.dto.StartupPortfolioExpensesDTO;
import com.startuptn.tanfund.dto.StartupPortfolioMetricsDTO;
import com.startuptn.tanfund.entitymodel.StartupApplicationModel;
import com.startuptn.tanfund.entitymodel.StartupPortfolioDocumentsModel;
import com.startuptn.tanfund.entitymodel.StartupPortfolioExpensesModel;
import com.startuptn.tanfund.entitymodel.StartupPortfolioMetricsModel;
import com.startuptn.tanfund.entitymodel.StartupPortfolioModel;
import com.startuptn.tanfund.entitymodel.UserModel;
import com.startuptn.tanfund.exception.ErrorEnum;
import com.startuptn.tanfund.exception.TanfundException;
import com.startuptn.tanfund.repository.StartupApplicationRepository;
import com.startuptn.tanfund.repository.StartupFundAllotmentRepository;
import com.startuptn.tanfund.repository.StartupPortfolioDocumentsRepository;
import com.startuptn.tanfund.repository.StartupPortfolioExpensesRepository;
import com.startuptn.tanfund.repository.StartupPortfolioMetricsRepository;
import com.startuptn.tanfund.repository.StartupPortfolioRepository;
import com.startuptn.tanfund.repository.UserRepository;
import com.startuptn.tanfund.service.StartupPortfolioService;
import com.startuptn.tanfund.util.AWSUtil;

@Service
public class StartupPortfolioServiceImpl implements StartupPortfolioService {

	@Autowired
	private AWSUtil awsUtil;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StartupPortfolioRepository startupPortfolioRepository;

	@Autowired
	private StartupApplicationRepository startupApplicationRepository;

	@Autowired
	private StartupPortfolioMetricsRepository startupPortfolioMetricsRepository;

	@Autowired
	private StartupPortfolioDocumentsRepository startupPortfolioDocumentsRepository;

	@Autowired
	private StartupPortfolioExpensesRepository startupPortfolioExpensesRepository;

	@Autowired
	private StartupFundAllotmentRepository startupFundAllotmentRepository;

	public ResponseEntity<ResponseDTO> portfolioSave(StartupPortfolioDTO startupPortfolioDTO) {

		UserModel userModel = userRepository.findByUsernameAndActive(jwtTokenUtil.getUserName(), true);

		long startupPortfolioId = startupPortfolioDTO.getId() > 0 ? startupPortfolioDTO.getId() : 0;
		List<StartupPortfolioMetricsDTO> metrics = startupPortfolioDTO.getMetrics();
		List<StartupPortfolioDocumentsDTO> documents = startupPortfolioDTO.getDocuments();
		List<StartupPortfolioExpensesDTO> expenses = startupPortfolioDTO.getExpenses();

		// Portfolio
		StartupPortfolioModel startupPortfolioModel = startupPortfolioRepository.findByIdAndActive(startupPortfolioId,
				true);
		if (startupPortfolioModel != null) {

			startupPortfolioModel.setId(startupPortfolioModel.getId());
			startupPortfolioModel.setStartupid(startupPortfolioModel.getStartupid());
			startupPortfolioModel.setDescription(startupPortfolioDTO.getDescription());
			startupPortfolioModel.setMonth(startupPortfolioDTO.getMonth());
			startupPortfolioModel.setYear(startupPortfolioDTO.getYear());
			startupPortfolioModel.setRevenue(startupPortfolioDTO.getRevenue());
			startupPortfolioModel.setTotalexpenses(startupPortfolioDTO.getTotalExpenses());
			startupPortfolioModel.setCashbalance(startupPortfolioDTO.getCashBalance());
			startupPortfolioModel.setNetincome(startupPortfolioDTO.getNetIncome());
			startupPortfolioModel.setMonthlyburnrate(startupPortfolioDTO.getMonthlyBurnRate());
			startupPortfolioModel.setTotalheadcount(startupPortfolioDTO.getTotalHeadCount());
			startupPortfolioModel.setMrr(startupPortfolioDTO.getMrr());
			startupPortfolioModel.setArr(startupPortfolioDTO.getArr());
			startupPortfolioModel.setEbtida(startupPortfolioDTO.getEbtida());
			startupPortfolioModel.setDraft(startupPortfolioDTO.isDraft());
			startupPortfolioModel.setSubmit(startupPortfolioDTO.isSubmit());
			startupPortfolioModel.setActivecustomers(startupPortfolioDTO.getActiveCustomers());
			startupPortfolioModel.setNewcustomers(startupPortfolioDTO.getNewCustomers());
			startupPortfolioModel.setChurnedcustomers(startupPortfolioDTO.getChurnedCustomers());
			startupPortfolioModel.setCac(startupPortfolioDTO.getCac());
			startupPortfolioModel.setAveragecustomerlifetime(startupPortfolioDTO.getAverageCustomerLifetime());
			startupPortfolioModel.setAveragelifetimevalue(startupPortfolioDTO.getAverageLifetimeValue());
			startupPortfolioModel.setModifiedby(userModel.getName());
			startupPortfolioModel.setModifiedtimestamp(ZonedDateTime.now());

			if (startupPortfolioDTO.isSubmit() == true) {
				ZonedDateTime zonedDate = ZonedDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);
				String formattedDate = zonedDate.format(formatter);

				startupPortfolioModel.setSubmitteddate(formattedDate);
			}
		} else {
			startupPortfolioModel = StartupPortfolioModel.builder().id(startupPortfolioId).startupid(userModel.getId())
					.description(startupPortfolioDTO.getDescription()).month(startupPortfolioDTO.getMonth())
					.year(startupPortfolioDTO.getYear()).revenue(startupPortfolioDTO.getRevenue())
					.totalexpenses(startupPortfolioDTO.getTotalExpenses()).netincome(startupPortfolioDTO.getNetIncome())
					.cashbalance(startupPortfolioDTO.getCashBalance()).orders(startupPortfolioDTO.getOrders())
					.monthlyburnrate(startupPortfolioDTO.getMonthlyBurnRate())
					.totalheadcount(startupPortfolioDTO.getTotalHeadCount()).mrr(startupPortfolioDTO.getMrr())
					.arr(startupPortfolioDTO.getArr()).ebtida(startupPortfolioDTO.getEbtida())
					.draft(startupPortfolioDTO.isDraft()).submit(startupPortfolioDTO.isSubmit())
					.totalcustomers(startupPortfolioDTO.getTotalCustomers())
					.activecustomers(startupPortfolioDTO.getActiveCustomers())
					.newcustomers(startupPortfolioDTO.getNewCustomers())
					.churnedcustomers(startupPortfolioDTO.getChurnedCustomers()).cac(startupPortfolioDTO.getCac())
					.averagecustomerlifetime(startupPortfolioDTO.getAverageCustomerLifetime())
					.averagelifetimevalue(startupPortfolioDTO.getAverageLifetimeValue())
					.totalrevenue(startupPortfolioDTO.getTotalRevenue())
					.totalorders(startupPortfolioDTO.getTotalOrders()).createdby(userModel.getName())
					.createdtimestamp(ZonedDateTime.now()).active(true).build();

			if (startupPortfolioDTO.isSubmit() == true) {
				ZonedDateTime zonedDate = ZonedDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);
				String formattedDate = zonedDate.format(formatter);

				startupPortfolioModel.setSubmitteddate(formattedDate);
			}
		}
		startupPortfolioModel = startupPortfolioRepository.save(startupPortfolioModel);

		// Metrics
		if (metrics != null && metrics.size() > 0) {
			List<StartupPortfolioMetricsModel> startupPortfolioMetricsList = new ArrayList<>();
			for (StartupPortfolioMetricsDTO startupPortfolioMetrics : metrics) {
				long startupPortfolioMetricsId = startupPortfolioMetrics.getId() > 0 ? startupPortfolioMetrics.getId()
						: 0;

				StartupPortfolioMetricsModel startupPortfolioMetricsModel = startupPortfolioMetricsRepository
						.findByIdAndActive(startupPortfolioMetricsId, true);

				if (startupPortfolioMetricsModel != null) {

					startupPortfolioMetricsModel.setId(startupPortfolioMetricsId);
					startupPortfolioMetricsModel
							.setStartupportfolioid(startupPortfolioMetricsModel.getStartupportfolioid());
					startupPortfolioMetricsModel.setPortfoliometrics(startupPortfolioMetrics.getPortfolioMetrics());
					startupPortfolioMetricsModel.setDate(startupPortfolioMetrics.getDate());
					startupPortfolioMetricsModel.setValue(startupPortfolioMetrics.getValue());
					startupPortfolioModel.setModifiedby(userModel.getName());
					startupPortfolioModel.setModifiedtimestamp(ZonedDateTime.now());
				} else {

					startupPortfolioMetricsModel = StartupPortfolioMetricsModel.builder().id(0)
							.startupportfolioid(startupPortfolioModel.getId())
							.portfoliometrics(startupPortfolioMetrics.getPortfolioMetrics())
							.date(startupPortfolioMetrics.getDate()).value(startupPortfolioMetrics.getValue())
							.createdby(userModel.getName()).createdtimestamp(ZonedDateTime.now()).active(true).build();
				}
				startupPortfolioMetricsList.add(startupPortfolioMetricsModel);
			}
			startupPortfolioMetricsRepository.saveAll(startupPortfolioMetricsList);
		}

		// Documents
		if (documents != null && documents.size() > 0) {
			List<StartupPortfolioDocumentsModel> startupPortfolioDocumentsList = new ArrayList<>();
			for (StartupPortfolioDocumentsDTO startupPortfolioDocuments : documents) {

				long startupPortfolioDocumentsId = startupPortfolioDocuments.getId() > 0
						? startupPortfolioDocuments.getId()
						: 0;

				StartupPortfolioDocumentsModel startupPortfolioDocumentsModel = startupPortfolioDocumentsRepository
						.findByIdAndActive(startupPortfolioDocumentsId, true);
				if (startupPortfolioDocumentsModel != null) {

					startupPortfolioDocumentsModel.setId(startupPortfolioDocumentsModel.getId());
					startupPortfolioDocumentsModel
							.setStartupportfolioid(startupPortfolioDocumentsModel.getStartupportfolioid());
					startupPortfolioDocumentsModel.setDocname(startupPortfolioDocumentsModel.getDocname());
				} else {

					String docName = "";
					if (startupPortfolioDocuments.getDoc() != null
							&& startupPortfolioDocuments.getDoc() instanceof byte[]
							&& startupPortfolioDocuments.getDoc().length > 0) {

						if (!Arrays.equals(startupPortfolioDocuments.getDoc(), "something".getBytes())) {
							ByteArrayInputStream targetStream = new ByteArrayInputStream(
									startupPortfolioDocuments.getDoc());

							try {
								if (!awsUtil.checkFileSize(targetStream))
									throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.INVALID_FILE_SIZE);
							}

							if (startupPortfolioDocuments.getDocName().isEmpty()
									|| !startupPortfolioDocuments.getDocName().contains("."))
								throw new TanfundException(ErrorEnum.INVALID_FILE_NAME);

							String fullFileName = startupPortfolioDocuments.getDocName();
							String[] fileArray = fullFileName.split("[.]");
							String fileName = fileArray[0];
							String fileFormat = fileArray[1];
							try {
								docName = awsUtil.saveFile(targetStream, fileName, fileFormat, userModel.getId(),
										"profile");
							} catch (Exception e) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}

							if (docName.isEmpty()) {
								throw new TanfundException(ErrorEnum.FILE_UPLOAD_FAILED);
							}
						}
					}
					startupPortfolioDocumentsModel = StartupPortfolioDocumentsModel.builder()
							.id(startupPortfolioDocumentsId).docname(docName)
							.startupportfolioid(startupPortfolioModel.getId()).createdby(userModel.getName())
							.createdtimestamp(ZonedDateTime.now()).active(true).build();
				}
				startupPortfolioDocumentsList.add(startupPortfolioDocumentsModel);
			}
			startupPortfolioDocumentsRepository.saveAll(startupPortfolioDocumentsList);
		}

		// Expenses
		if (expenses != null && expenses.size() > 0) {
			List<StartupPortfolioExpensesModel> startupPortfolioExpensesList = new ArrayList<>();
			for (StartupPortfolioExpensesDTO startupPortfolioExpensesDTO : expenses) {

				long expensesId = startupPortfolioExpensesDTO.getId() > 0 ? startupPortfolioExpensesDTO.getId() : 0;

				StartupPortfolioExpensesModel startupPortfolioExpenses = startupPortfolioExpensesRepository
						.findByIdAndActive(expensesId, true);
				if (startupPortfolioExpenses != null) {

					startupPortfolioExpenses.setKey(startupPortfolioExpensesDTO.getKey());
					startupPortfolioExpenses.setValue(startupPortfolioExpensesDTO.getValue());
					startupPortfolioExpenses.setModifiedby(userModel.getName());
					startupPortfolioExpenses.setModifiedtimestamp(ZonedDateTime.now());
				} else {

					startupPortfolioExpenses = StartupPortfolioExpensesModel.builder().id(expensesId)
							.startupportfolioid(startupPortfolioModel.getId()).key(startupPortfolioExpensesDTO.getKey())
							.value(startupPortfolioExpensesDTO.getValue()).active(true).createdby(userModel.getName())
							.createdtimestamp(ZonedDateTime.now()).build();
				}
				startupPortfolioExpensesList.add(startupPortfolioExpenses);
			}
			startupPortfolioExpensesRepository.saveAll(startupPortfolioExpensesList);
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseDTO> metricsDeactivate(long id) {

		StartupPortfolioMetricsModel startupPortfolioMetricsModel = startupPortfolioMetricsRepository
				.findByIdAndActive(id, true);
		if (startupPortfolioMetricsModel == null) {
			throw new TanfundException("id - " + ErrorEnum.INVALID_ID);
		}

		startupPortfolioMetricsModel.setActive(false);
		startupPortfolioMetricsRepository.save(startupPortfolioMetricsModel);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> documentsDeactivate(long id) {

		StartupPortfolioDocumentsModel startupPortfolioDocumentsModel = startupPortfolioDocumentsRepository
				.findByIdAndActive(id, true);
		if (startupPortfolioDocumentsModel == null) {
			throw new TanfundException("id - " + ErrorEnum.INVALID_ID);
		}

		startupPortfolioDocumentsModel.setActive(false);
		startupPortfolioDocumentsRepository.save(startupPortfolioDocumentsModel);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<ResponseDTO> expensesDeactivate(long id) {

		StartupPortfolioExpensesModel startupPortfolioExpenses = startupPortfolioExpensesRepository
				.findByIdAndActive(id, true);
		if (startupPortfolioExpenses == null) {
			throw new TanfundException("id - " + ErrorEnum.INVALID_ID);
		}

		startupPortfolioExpenses.setActive(false);
		startupPortfolioExpensesRepository.save(startupPortfolioExpenses);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		return new ResponseEntity<ResponseDTO>(response, HttpStatus.OK);
	}

	public ResponseEntity<StartupPortfolioDTO> portfolioGet(long id) {

		StartupPortfolioModel startupPortfolioModel = startupPortfolioRepository.findByIdAndActive(id, true);
		if (startupPortfolioModel == null) {
			throw new TanfundException(ErrorEnum.INVALID_ID);
		}

		StartupPortfolioDTO startupPortfolioDTO = constructPortfolioModel(startupPortfolioModel);

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		startupPortfolioDTO.setResponse(response);
		return new ResponseEntity<StartupPortfolioDTO>(startupPortfolioDTO, HttpStatus.OK);
	}

	private StartupPortfolioDTO constructPortfolioModel(StartupPortfolioModel startupPortfolioModel) {

		UserModel userModel = userRepository.findByIdAndActive(startupPortfolioModel.getStartupid(), true);

		StartupPortfolioDTO startupPortfolioDTO = StartupPortfolioDTO.builder().id(startupPortfolioModel.getId())
				.startupId(startupPortfolioModel.getStartupid()).startupName(userModel.getName())
				.orders(startupPortfolioModel.getOrders()).description(startupPortfolioModel.getDescription())
				.month(startupPortfolioModel.getMonth()).year(startupPortfolioModel.getYear())
				.revenue(startupPortfolioModel.getRevenue()).totalExpenses(startupPortfolioModel.getTotalexpenses())
				.netIncome(startupPortfolioModel.getNetincome())
				.monthlyBurnRate(startupPortfolioModel.getMonthlyburnrate())
				.cashBalance(startupPortfolioModel.getCashbalance())
				.totalHeadCount(startupPortfolioModel.getTotalheadcount()).mrr(startupPortfolioModel.getMrr())
				.arr(startupPortfolioModel.getArr()).ebtida(startupPortfolioModel.getEbtida())
				.submit(startupPortfolioModel.isSubmit()).draft(startupPortfolioModel.isDraft())
				.submittedDate(startupPortfolioModel.getSubmitteddate())
				.totalCustomers(startupPortfolioModel.getTotalcustomers())
				.activeCustomers(startupPortfolioModel.getActivecustomers())
				.newCustomers(startupPortfolioModel.getNewcustomers())
				.churnedCustomers(startupPortfolioModel.getChurnedcustomers()).cac(startupPortfolioModel.getCac())
				.averageCustomerLifetime(startupPortfolioModel.getAveragecustomerlifetime())
				.averageLifetimeValue(startupPortfolioModel.getAveragelifetimevalue())
				.totalRevenue(startupPortfolioModel.getTotalrevenue())
				.totalOrders(startupPortfolioModel.getTotalorders()).build();

		StartupApplicationModel startupApplicationModel = startupApplicationRepository
				.findByIdAndActive(startupPortfolioModel.getStartupid(), true);

		if (startupApplicationModel.getStartuplogoname() != null
				&& !startupApplicationModel.getStartuplogoname().isEmpty()) {

			String fileName = startupApplicationModel.getStartuplogoname();
			String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);

			if (!preSignedFileUrl.isEmpty()) {
				startupPortfolioDTO.setLogoName(preSignedFileUrl);
				startupPortfolioDTO.setLogo("something".getBytes());
			}
		}

		List<StartupPortfolioMetricsModel> startupPortfolioMetricsList = startupPortfolioMetricsRepository
				.findByStartupportfolioidAndActive(startupPortfolioModel.getId(), true);

		List<StartupPortfolioMetricsDTO> startupPortfolioMetricsDTOList = new ArrayList<>();
		if (startupPortfolioMetricsList != null && startupPortfolioMetricsList.size() > 0) {
			for (StartupPortfolioMetricsModel startupPortfolioMetrics : startupPortfolioMetricsList) {

				StartupPortfolioMetricsDTO startupPortfolioMetricsDTO = StartupPortfolioMetricsDTO.builder()
						.id(startupPortfolioMetrics.getId())
						.startupPortfolioId(startupPortfolioMetrics.getStartupportfolioid())
						.portfolioMetrics(startupPortfolioMetrics.getPortfoliometrics())
						.date(startupPortfolioMetrics.getDate()).value(startupPortfolioMetrics.getValue()).build();

				startupPortfolioMetricsDTOList.add(startupPortfolioMetricsDTO);
			}
			startupPortfolioDTO.setMetrics(startupPortfolioMetricsDTOList);
		}

		List<StartupPortfolioDocumentsModel> startupPortfolioDocumentsList = startupPortfolioDocumentsRepository
				.findByStartupportfolioidAndActive(startupPortfolioModel.getId(), true);

		List<StartupPortfolioDocumentsDTO> startupPortfolioDocumentsDTOList = new ArrayList<>();
		if (startupPortfolioDocumentsList != null && startupPortfolioDocumentsList.size() > 0) {
			for (StartupPortfolioDocumentsModel startupPortfolioDocuments : startupPortfolioDocumentsList) {

				StartupPortfolioDocumentsDTO startupPortfolioDocumentsDTO = StartupPortfolioDocumentsDTO.builder()
						.id(startupPortfolioDocuments.getId())
						.startupPortfolioId(startupPortfolioDocuments.getStartupportfolioid()).build();

				if (startupPortfolioDocuments.getDocname() != null
						&& !startupPortfolioDocuments.getDocname().isEmpty()) {

					String fileName = startupPortfolioDocuments.getDocname();
					String preSignedFileUrl = awsUtil.getpreSignedFile(5, fileName);

					if (!preSignedFileUrl.isEmpty()) {
						startupPortfolioDocumentsDTO.setDocName(preSignedFileUrl);
						startupPortfolioDocumentsDTO.setDoc("something".getBytes());
					}
				}
				startupPortfolioDocumentsDTOList.add(startupPortfolioDocumentsDTO);
			}
			startupPortfolioDTO.setDocuments(startupPortfolioDocumentsDTOList);
		}

		List<StartupPortfolioExpensesModel> startupPortfolioExpensesList = startupPortfolioExpensesRepository
				.findByStartupportfolioidAndActive(startupPortfolioModel.getId(), true);

		List<StartupPortfolioExpensesDTO> startupPortfolioExpensesDTOList = new ArrayList<>();
		if (startupPortfolioExpensesList != null && startupPortfolioExpensesList.size() > 0) {
			for (StartupPortfolioExpensesModel startupPortfolioExpenses : startupPortfolioExpensesList) {

				StartupPortfolioExpensesDTO startupPortfolioExpensesDTO = StartupPortfolioExpensesDTO.builder()
						.id(startupPortfolioExpenses.getId())
						.startupPortfolioId(startupPortfolioExpenses.getStartupportfolioid())
						.key(startupPortfolioExpenses.getKey()).value(startupPortfolioExpenses.getValue()).build();

				startupPortfolioExpensesDTOList.add(startupPortfolioExpensesDTO);
			}
			startupPortfolioDTO.setExpenses(startupPortfolioExpensesDTOList);
		}

		return startupPortfolioDTO;
	}

	public ResponseEntity<PortfolioFinancialDashboardDTO> portfolioFinancialDashboard(
			PortfolioFinancialDashboardDTO portfolioFinancialDashboard) {

		List<Object[]> startupPortfolioList = new ArrayList<Object[]>();
		List<Object[]> existingObjectList = new ArrayList<>();

		String currentMonth = LocalDate.now().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
		String previousMonth = LocalDate.now().minusMonths(1).getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

		int currentYear = LocalDate.now().getYear();
		int previousYear = LocalDate.now().minusYears(1).getYear();

		LocalDate startDate = portfolioFinancialDashboard.getStartDate();
		LocalDate endDate = portfolioFinancialDashboard.getEndDate();

		long startupId = portfolioFinancialDashboard.getStartupId();
		int status = 0;

		if (startupId > 0) {
			if (portfolioFinancialDashboard.getPeriod() != null
					&& portfolioFinancialDashboard.getPeriod().equalsIgnoreCase("This Month")) {

				startupPortfolioList = startupPortfolioRepository.getCurrentYearDataUsingStartupIdUsingMonth(true,
						startupId, currentMonth, currentYear);

				existingObjectList = startupPortfolioRepository.getCurrentYearDataUsingStartupIdUsingMonth(true,
						startupId, previousMonth, currentYear);

				status = 1;

			} else if (portfolioFinancialDashboard.getPeriod() != null
					&& portfolioFinancialDashboard.getPeriod().equalsIgnoreCase("This Year")) {

				startupPortfolioList = startupPortfolioRepository.getCurrentYearDataUsingStartupIdUsingYear(true,
						startupId, currentYear);

				existingObjectList = startupPortfolioRepository.getCurrentYearDataUsingStartupIdUsingYear(true,
						startupId, previousYear);

				status = 2;
			} else {
				if (startDate != null && endDate != null) {

					startupPortfolioList = startupPortfolioRepository.getDataUsingStartupIdAndStarDateAndEndDate(true,
							startupId, startDate, endDate);
					status = 3;
				}
			}

			if (startupPortfolioList != null && !startupPortfolioList.isEmpty() && startupPortfolioList.size() > 0) {
				portfolioFinancialDashboard = portfolioFinancialDashboardConstruct(startupPortfolioList,
						existingObjectList, startupId, status, currentMonth, currentYear, startDate, endDate);
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		portfolioFinancialDashboard.setResponse(response);
		return new ResponseEntity<PortfolioFinancialDashboardDTO>(portfolioFinancialDashboard, HttpStatus.OK);
	}

	private PortfolioFinancialDashboardDTO portfolioFinancialDashboardConstruct(List<Object[]> startupPortfolioList,
			List<Object[]> existingObjectList, long startupId, int status, String currentMonth, int currentYear,
			LocalDate startDate, LocalDate endDate) {

		PortfolioFinancialDashboardDTO portfolioFinancialDashboard = new PortfolioFinancialDashboardDTO();
		DecimalFormat df = new DecimalFormat("#.##");

		UserModel userModel = userRepository.findByIdAndActive(startupId, true);

		portfolioFinancialDashboard.setStartupId(startupId);
		portfolioFinancialDashboard
				.setLastUpdated(startupPortfolioRepository.getLastSubmittedDateUsingStartupId(true, startupId));
		portfolioFinancialDashboard.setStartupName(userModel.getName());

		for (Object[] object : startupPortfolioList) {

			portfolioFinancialDashboard.setRevenue(String.format("%,.0f", object[0]));
			portfolioFinancialDashboard.setExpenses(String.format("%,.0f", object[1]));
			portfolioFinancialDashboard.setCashBalance(String.format("%,.0f", object[2]));
			portfolioFinancialDashboard.setMonthlyBurnRate(String.format("%,.0f", object[3]));
			portfolioFinancialDashboard.setNetIncome(String.format("%,.0f", object[4]));
			portfolioFinancialDashboard.setTotalHeadCount(Long.valueOf(object[5].toString()));

			portfolioFinancialDashboard.setMrr(String.format("%,.0f", object[6]));
			portfolioFinancialDashboard.setArr(String.format("%,.0f", object[7]));
			portfolioFinancialDashboard.setEbitda(String.format("%,.0f", object[8]));

			if ((double) object[1] < (double) object[0]) {
				portfolioFinancialDashboard.setProfitOrLoss("Profit");
			} else {
				portfolioFinancialDashboard.setProfitOrLoss("Loss");
			}

			StartupApplicationModel startupApplication = startupApplicationRepository.findByUseridAndActive(startupId,
					true);
			if (startupApplication != null && startupApplication.getIncorporateddate() != null
					&& !startupApplication.getIncorporateddate().isEmpty()) {

				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

				LocalDate targetDate = LocalDate.parse(startupApplication.getIncorporateddate(), formatter);
				long monthsBetween = ChronoUnit.MONTHS.between(targetDate, LocalDate.now());

				portfolioFinancialDashboard.setRunway(monthsBetween + " Months");
			}

			// Portfolio Overview
			if (existingObjectList != null && existingObjectList.size() > 0) {
				for (Object[] existingObject : existingObjectList) {

					// Expenses
					if (existingObject[1] != null) {
						double existingExpenses = (double) existingObject[1];
						double expensesDifference = (double) object[1] - existingExpenses;
						if (expensesDifference > 0) {
							// Profit
							double expensesProfit = (expensesDifference / existingExpenses) * 100;
							portfolioFinancialDashboard.setExpensesUp("+" + df.format(expensesProfit) + "%");

						} else if (expensesDifference < 0) {
							// Loss
							double expensesLoss = (-expensesDifference / existingExpenses) * 100;
							portfolioFinancialDashboard.setExpensesDown("-" + df.format(expensesLoss) + "%");
						}
					}

					// Cash Balance
					if (existingObject[2] != null) {
						double existingCashBalance = (double) existingObject[2];
						double cashBalanceDifference = (double) object[2] - existingCashBalance;
						if (cashBalanceDifference > 0) {
							// Profit
							double cashBalanceProfit = (cashBalanceDifference / existingCashBalance) * 100;
							portfolioFinancialDashboard.setCashBalanceUp("+" + df.format(cashBalanceProfit) + "%");

						} else if (cashBalanceDifference < 0) {
							// Loss
							double cashBalanceLoss = (-cashBalanceDifference / existingCashBalance) * 100;
							portfolioFinancialDashboard.setCashBalanceDown("-" + df.format(cashBalanceLoss) + "%");
						}
					}

					// MBR - MonthlyBurnRate
					if (existingObject[3] != null) {
						double existingMBR = (double) existingObject[3];
						double mbrDifference = (double) object[3] - (double) existingMBR;
						if (mbrDifference > 0) {
							// Profit
							double mbrProfit = (mbrDifference / (double) existingMBR) * 100;
							portfolioFinancialDashboard.setMonthlyBurnRateUp("+" + df.format(mbrProfit) + "%");

						} else if (mbrDifference < 0) {
							// Loss
							double mbrLoss = (-mbrDifference / (double) existingMBR) * 100;
							portfolioFinancialDashboard.setMonthlyBurnRateDown("-" + df.format(mbrLoss) + "%");
						}
					}

					// MRR
					if (existingObject[6] != null) {
						double existingMRR = (double) existingObject[6];
						double mrrDifference = (double) object[6] - existingMRR;
						if (mrrDifference > 0) {
							// Profit
							double mrrProfit = (mrrDifference / existingMRR) * 100;
							portfolioFinancialDashboard.setMrrUp("+" + df.format(mrrProfit) + "%");

						} else if (mrrDifference < 0) {
							// Loss
							double mrrLoss = (-mrrDifference / existingMRR) * 100;
							portfolioFinancialDashboard.setMrrDown("-" + df.format(mrrLoss) + "%");
						}
					}

					// ARR
					if (existingObject[7] != null) {
						double existingARR = (double) existingObject[7];
						double arrDifference = (double) object[7] - existingARR;
						if (arrDifference > 0) {
							// Profit
							double arrProfit = (arrDifference / existingARR) * 100;
							portfolioFinancialDashboard.setArrUp("+" + df.format(arrProfit) + "%");

						} else if (arrDifference < 0) {
							// Loss
							double arrLoss = (-arrDifference / existingARR) * 100;
							portfolioFinancialDashboard.setArrDown("-" + df.format(arrLoss) + "%");
						}
					}

					// EBITA
					if (existingObject[8] != null) {
						double existingEBITA = (double) existingObject[8];
						double ebitaDifference = (double) object[8] - existingEBITA;
						if (ebitaDifference > 0) {
							// Profit
							double ebitaProfit = (ebitaDifference / existingEBITA) * 100;
							portfolioFinancialDashboard.setEbitdaUp("+" + df.format(ebitaProfit) + "%");

						} else if (ebitaDifference < 0) {
							// Loss
							double ebitaLoss = (-ebitaDifference / existingEBITA) * 100;
							portfolioFinancialDashboard.setEbitdaDown("-" + df.format(ebitaLoss) + "%");
						}
					}

					// Income vs Expenses
					double totalRevenue = (double) object[0]
							+ (existingObject[0] != null ? (double) existingObject[0] : 0);
					double totalExpenses = (double) object[1]
							+ (existingObject[1] != null ? (double) existingObject[1] : 0);

					IncomeExpensesChartDTO incomeExpensesDTO = new IncomeExpensesChartDTO();

					List<Double> incomesList = Arrays.asList((double) object[0],
							(existingObject[0] != null ? (double) existingObject[0] : 0));
					List<Double> expensesList = Arrays.asList((double) object[1],
							(existingObject[1] != null ? (double) existingObject[1] : 0));

					incomeExpensesDTO.setIncomes(incomesList);
					incomeExpensesDTO.setExpenses(expensesList);

					incomeExpensesDTO.setTotalIncomes(String.format("%,.0f", totalRevenue));
					incomeExpensesDTO.setTotalexpenses(String.format("%,.0f", totalExpenses));

					portfolioFinancialDashboard.setIncomeExpenses(incomeExpensesDTO);

					// Funding Deployed & Available
					FundingDeployedChartDTO fundingDeployedDTO = new FundingDeployedChartDTO();

					List<Object[]> startupFundList = startupFundAllotmentRepository.getTotalFundDeployedAmount(true,
							startupId);
					if (startupFundList != null && startupFundList.size() > 0) {
						NumberFormat formatter = NumberFormat.getInstance();
						formatter.setGroupingUsed(true);
						for (Object[] startupFund : startupFundList) {
							if (startupFund[0] != null && startupFund[1] != null) {
								double totalAllocated = Long.valueOf(startupFund[0].toString());
								double fundingDeployed = Long.valueOf(startupFund[1].toString());
								double fundingRemaining = 0;

								if (totalAllocated > 0 && fundingDeployed > 0) {
									fundingRemaining = totalAllocated - fundingDeployed;
								}

								double deployedPercentage = (fundingDeployed / totalAllocated) * 100;
								double remainingPercentage = (fundingRemaining / totalAllocated) * 100;

								String deployedFund = String.format("₹%s • %.2f%%", formatter.format(fundingDeployed),
										deployedPercentage);
								String remainingFund = String.format("₹%s • %.2f%%", formatter.format(fundingRemaining),
										remainingPercentage);

								fundingDeployedDTO.setTotalFund(
										totalAllocated > 0 ? String.format("%,.0f", totalAllocated) : "0");
								fundingDeployedDTO.setDeployedFund(deployedFund);
								fundingDeployedDTO.setRemainingFund(remainingFund);

								portfolioFinancialDashboard.setFundingDeployed(fundingDeployedDTO);
								portfolioFinancialDashboard.setMessage("Data fetched successfully");
							}
						}
					}

					// Expenses Analysis
					ExpensesAnalysisChartDTO expensesAnalysisDTO = new ExpensesAnalysisChartDTO();

					List<Object[]> startupPortfolioExpensesList = new ArrayList<>();
					if (status > 0) {
						if (status == 1) {
							startupPortfolioExpensesList = startupPortfolioExpensesRepository
									.getKeyAndValueUsingActiveAndStartupIdAndMonth(true, startupId, currentMonth);
						} else if (status == 2) {
							startupPortfolioExpensesList = startupPortfolioExpensesRepository
									.getKeyAndValueUsingActiveAndStartupIdAndYear(true, startupId, currentYear);

						} else if (status == 3 && startDate != null && endDate != null) {
							startupPortfolioExpensesList = startupPortfolioExpensesRepository
									.getKeyAndValueUsingActiveAndStartupIdAndStartDateAndEndDate(true, startupId,
											startDate, endDate);
						}

						if (startupPortfolioExpensesList != null && startupPortfolioExpensesList.size() > 0) {
							List<String> expensesCategoriesList = new ArrayList<>();
							List<String> expensesAmountList = new ArrayList<>();
							for (Object[] obj : startupPortfolioExpensesList) {

								expensesCategoriesList.add(obj[0].toString());
								expensesAmountList.add(String.format("%,.0f", obj[1]));
							}
							expensesAnalysisDTO.setCategories(expensesCategoriesList);
							expensesAnalysisDTO.setAmount(expensesAmountList);
						}
					}
					portfolioFinancialDashboard.setExpensesAnalysis(expensesAnalysisDTO);
				}
			}
		}
		return portfolioFinancialDashboard;
	}

	public ResponseEntity<MonthlySalesChartDTO> annualSalesChart(
			PortfolioFinancialDashboardDTO portfolioFinancialDashboardDTO) {

		MonthlySalesChartDTO monthlySalesChartDTO = new MonthlySalesChartDTO();
		if (portfolioFinancialDashboardDTO.getStartupId() > 0
				&& (portfolioFinancialDashboardDTO.getYear() != null && portfolioFinancialDashboardDTO.getYear() > 0)) {

			List<Object[]> annualReportList = startupPortfolioRepository.getYearlyRevenueReports(true,
					portfolioFinancialDashboardDTO.getStartupId(), portfolioFinancialDashboardDTO.getYear());
			if (annualReportList != null && annualReportList.size() > 0) {
				List<Double> monthlySalesList = new ArrayList<>();
				for (Object[] annualReport : annualReportList) {

					monthlySalesList.add((double) annualReport[1]);
				}
				List<String> monthlySalesCategoriesList = Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul",
						"Aug", "Sep", "Oct", "Nov", "Dec");

				monthlySalesChartDTO.setCategories(monthlySalesCategoriesList);
				monthlySalesChartDTO.setSales(monthlySalesList);
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		monthlySalesChartDTO.setResponse(response);

		return new ResponseEntity<MonthlySalesChartDTO>(monthlySalesChartDTO, HttpStatus.OK);
	}

	public ResponseEntity<PerformanceDashboardDTO> performanceDashboard(
			PerformanceDashboardDTO performanceDashboardDTO) {

		List<Object[]> startupPortfolioList = new ArrayList<Object[]>();
		List<Object[]> existingObjectList = new ArrayList<>();

		String currentMonth = LocalDate.now().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
		String previousMonth = LocalDate.now().minusMonths(1).getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

		int currentYear = LocalDate.now().getYear();
		int previousYear = LocalDate.now().minusYears(1).getYear();

		LocalDate startDate = performanceDashboardDTO.getStartDate();
		LocalDate endDate = performanceDashboardDTO.getEndDate();

		long startupId = performanceDashboardDTO.getStartupId();

		if (startupId > 0) {
			if (performanceDashboardDTO.getPeriod() != null
					&& performanceDashboardDTO.getPeriod().equalsIgnoreCase("This Month")) {

				startupPortfolioList = startupPortfolioRepository
						.getCurrentYearDataUsingStartupIdUsingMonthForPerformanceDash(true, startupId, currentMonth,
								currentYear);

				existingObjectList = startupPortfolioRepository
						.getCurrentYearDataUsingStartupIdUsingMonthForPerformanceDash(true, startupId, previousMonth,
								currentYear);
			} else if (performanceDashboardDTO.getPeriod() != null
					&& performanceDashboardDTO.getPeriod().equalsIgnoreCase("This Year")) {

				startupPortfolioList = startupPortfolioRepository
						.getCurrentYearDataUsingStartupIdUsingYearForPerformanceDash(true, startupId, currentYear);

				existingObjectList = startupPortfolioRepository
						.getCurrentYearDataUsingStartupIdUsingYearForPerformanceDash(true, startupId, previousYear);
			} else {
				if (startDate != null && endDate != null) {

					startupPortfolioList = startupPortfolioRepository
							.getDataUsingStartupIdAndStarDateAndEndDateForPerformanceDash(true, startupId, startDate,
									endDate);
				}
			}

			if (startupPortfolioList != null && !startupPortfolioList.isEmpty() && startupPortfolioList.size() > 0) {
				performanceDashboardDTO = portfolioPerformanceDashboardConstruct(startupPortfolioList,
						existingObjectList, startupId);
			}
		}

		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Success");

		performanceDashboardDTO.setResponse(response);

		return new ResponseEntity<PerformanceDashboardDTO>(performanceDashboardDTO, HttpStatus.OK);
	}

	private PerformanceDashboardDTO portfolioPerformanceDashboardConstruct(List<Object[]> startupPortfolioList,
			List<Object[]> existingObjectList, long startupId) {

		int currentYear = LocalDate.now().getYear();

		PerformanceDashboardDTO performanceDashboard = new PerformanceDashboardDTO();
		CustomerChurnRateChartDTO customerChurnRateChart = new CustomerChurnRateChartDTO();
		CustomerLifetimeChartDTO customerLifetimeChart = new CustomerLifetimeChartDTO();
		AverageOrderChartDTO averageOrderChart = new AverageOrderChartDTO();
		AverageRevenueChartDTO averageRevenueChart = new AverageRevenueChartDTO();

		if (startupPortfolioList != null && startupPortfolioList.size() > 0) {
			for (Object[] startupPortfolio : startupPortfolioList) {

				String lastUpdatedOn = startupPortfolio[0] != null ? (String) startupPortfolio[0] : "";
				long totalCustomers = startupPortfolio[1] != null ? Long.valueOf(startupPortfolio[1].toString()) : 0;
				long newCustomers = startupPortfolio[2] != null ? (long) startupPortfolio[2] : 0;
				long activeCustomers = startupPortfolio[3] != null ? (long) startupPortfolio[3] : 0;
				double cac = startupPortfolio[4] != null ? (double) startupPortfolio[4] : 0;
				long churnedCustomers = startupPortfolio[5] != null ? (long) startupPortfolio[5] : 0;
				long totalOrders = startupPortfolio[6] != null ? Long.valueOf(startupPortfolio[6].toString()) : 0;
				double totalRevenue = startupPortfolio[7] != null ? (double) startupPortfolio[7] : 0;
				double revenue = startupPortfolio[8] != null ? (double) startupPortfolio[8] : 0;

				performanceDashboard = PerformanceDashboardDTO.builder().lastUpdatedOn(lastUpdatedOn)
						.totalCutomers(totalCustomers).newCustomers(newCustomers).activeCustomers(activeCustomers)
						.cac(String.format("%,.0f", cac)).churnedCustomers(churnedCustomers).totalOrders(totalOrders)
						.status("Success").totalRevenue(String.format("%,.0f", totalRevenue)).totalUsers(newCustomers)
						.revenue(String.format("%,.0f", revenue)).startupId(startupId).build();

				if (activeCustomers > 0) {
					int churnRate = (int) Math.round((double) churnedCustomers / activeCustomers * 100);
					performanceDashboard.setTotalChurnRate(churnRate + "%");
				}

				if (totalOrders > 0 && totalRevenue > 0) {
					int average = (int) Math.round(totalRevenue / totalOrders);
					performanceDashboard.setAverage(average + "%");
				}

				if (revenue > 0 && newCustomers > 0) {

					int arpu = (int) Math.round(revenue / newCustomers);
					performanceDashboard.setArpu(arpu + "%");
				}

				// Customer Churn Rate Chart
				List<String> churnRateLables = List.of("Total customers", "leaving customers");
				List<Long> churnRateValues = List.of(activeCustomers, churnedCustomers);
				customerChurnRateChart.setLabels(churnRateLables);
				customerChurnRateChart.setValues(churnRateValues);
				performanceDashboard.setChurnRate(customerChurnRateChart);

				// Customer LifeTime Chart
				List<String> categorieList = List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep",
						"Oct", "Nov", "Dec");
				customerLifetimeChart.setCategories(categorieList);
				averageOrderChart.setCategories(categorieList);
				averageRevenueChart.setMonths(categorieList);

				List<Object[]> customerLifeReportList = startupPortfolioRepository.getYearlyCustomerLifeTimeReport(true,
						startupId, currentYear);
				List<Long> customerLifetimeList = new ArrayList<>();
				List<String> customerLifetimeValueList = new ArrayList<>();
				if (customerLifeReportList != null && customerLifeReportList.size() > 0) {
					for (Object[] customerLife : customerLifeReportList) {

						customerLifetimeList.add(Long.valueOf(customerLife[1].toString()));
						customerLifetimeValueList.add(String.format("%,.0f", customerLife[2]));
					}
					customerLifetimeChart.setCustomerLifetime(customerLifetimeList);
					customerLifetimeChart.setCustomerLifetimeValue(customerLifetimeValueList);
				}
				performanceDashboard.setCustomerLifetime(customerLifetimeChart);

				// Average Order Chart
				List<Object[]> averageOrderReportList = startupPortfolioRepository.getYearlyAverageOrderReports(true,
						startupId, currentYear);
				if (averageOrderReportList != null && averageOrderReportList.size() > 0) {
					List<String> averageOrderRevenueList = new ArrayList<>();
					List<Long> averageOrderOrdersList = new ArrayList<>();
					for (Object[] averageOrder : averageOrderReportList) {

						averageOrderRevenueList.add(String.format("%,.0f", averageOrder[1]));
						averageOrderOrdersList.add(Long.valueOf(averageOrder[2].toString()));
					}
					averageOrderChart.setRevenue(averageOrderRevenueList);
					averageOrderChart.setOrders(averageOrderOrdersList);
				}
				performanceDashboard.setAverageOrder(averageOrderChart);

				// Average Revenue Per User
				List<Object[]> averageRevenueReportList = startupPortfolioRepository.getYearlyRevenueReports(true,
						startupId, currentYear);
				if (averageRevenueReportList != null && averageRevenueReportList.size() > 0) {
					List<String> revenueList = new ArrayList<>();
					for (Object[] averageRevenue : averageRevenueReportList) {

						revenueList.add(String.format("%,.0f", averageRevenue[1]));
					}
					averageRevenueChart.setRevenue(revenueList);
				}
				performanceDashboard.setAverageRevenue(averageRevenueChart);
			}
		}
		return performanceDashboard;
	}
}