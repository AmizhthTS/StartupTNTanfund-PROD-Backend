package com.startuptn.tanfund.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startuptn.tanfund.dto.MonthlySalesChartDTO;
import com.startuptn.tanfund.dto.PerformanceDashboardDTO;
import com.startuptn.tanfund.dto.PortfolioFinancialDashboardDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupPortfolioDTO;
import com.startuptn.tanfund.service.StartupPortfolioService;

@RestController
@RequestMapping(value = "/portfolio")
public class StartupPortfolioController {

	@Autowired
	private StartupPortfolioService startupPortfolioService;

	@PostMapping(value = "/save", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<ResponseDTO> portfolioSave(@RequestBody StartupPortfolioDTO startupPortfolioDTO) {
		return startupPortfolioService.portfolioSave(startupPortfolioDTO);
	}

	@GetMapping(value = "/get", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<StartupPortfolioDTO> portfolioGet(@RequestParam long id) {
		return startupPortfolioService.portfolioGet(id);
	}

	@DeleteMapping(value = "/metric/delete")
	public ResponseEntity<ResponseDTO> metricsDeactivate(@RequestParam long id) {
		return startupPortfolioService.metricsDeactivate(id);
	}

	@DeleteMapping(value = "/document/delete")
	public ResponseEntity<ResponseDTO> documentsDeactivate(@RequestParam long id) {
		return startupPortfolioService.documentsDeactivate(id);
	}

	@DeleteMapping(value = "/expenses/delete")
	public ResponseEntity<ResponseDTO> expensesDeactivate(@RequestParam long id) {
		return startupPortfolioService.expensesDeactivate(id);
	}

	@PostMapping(value = "/financial/dashboard", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PortfolioFinancialDashboardDTO> portfolioSave(
			@RequestBody PortfolioFinancialDashboardDTO portfolioFinancialDashboard) {
		return startupPortfolioService.portfolioFinancialDashboard(portfolioFinancialDashboard);
	}

	@PostMapping(value = "/annual/sales/chart", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<MonthlySalesChartDTO> annualSalesChart(
			@RequestBody PortfolioFinancialDashboardDTO portfolioFinancialDashboard) {
		return startupPortfolioService.annualSalesChart(portfolioFinancialDashboard);
	}

	@PostMapping(value = "/performance/dashboard", produces = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<PerformanceDashboardDTO> performanceDashboard(
			@RequestBody PerformanceDashboardDTO performanceDashboardDTO) {
		return startupPortfolioService.performanceDashboard(performanceDashboardDTO);
	}
}
