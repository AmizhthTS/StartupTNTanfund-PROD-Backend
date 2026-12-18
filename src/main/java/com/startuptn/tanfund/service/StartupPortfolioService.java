package com.startuptn.tanfund.service;

import org.springframework.http.ResponseEntity;

import com.startuptn.tanfund.dto.MonthlySalesChartDTO;
import com.startuptn.tanfund.dto.PerformanceDashboardDTO;
import com.startuptn.tanfund.dto.PortfolioFinancialDashboardDTO;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.dto.StartupPortfolioDTO;

public interface StartupPortfolioService {

	ResponseEntity<ResponseDTO> portfolioSave(StartupPortfolioDTO startupPortfolioDTO);
	
	ResponseEntity<StartupPortfolioDTO> portfolioGet(long id);
	
	ResponseEntity<ResponseDTO> metricsDeactivate(long id);
	
	ResponseEntity<ResponseDTO> documentsDeactivate(long id);
	
	ResponseEntity<PortfolioFinancialDashboardDTO> portfolioFinancialDashboard(
			PortfolioFinancialDashboardDTO portfolioFinancialDashboard);
	
	ResponseEntity<ResponseDTO> expensesDeactivate(long id);
	
	ResponseEntity<MonthlySalesChartDTO> annualSalesChart(
			PortfolioFinancialDashboardDTO portfolioFinancialDashboardDTO);
	
	ResponseEntity<PerformanceDashboardDTO> performanceDashboard(
			PerformanceDashboardDTO performanceDashboardDTO);
}
