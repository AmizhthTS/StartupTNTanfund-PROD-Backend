package com.startuptn.tanfund.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class PortfolioFinancialDashboardDTO {

	private long startupId;
	private String period;
	private LocalDate startDate;
	private LocalDate endDate;
	private Integer year;
	
	private String lastUpdated;
	private String startupName;
	private String logoName;
	private byte[] logo;
	
	private String revenue;
	private String expenses;
	private String expensesUp;
	private String expensesDown;
	private String cashBalance;
	private String cashBalanceUp;
	private String cashBalanceDown;
	private String monthlyBurnRate;
	private String monthlyBurnRateUp;
	private String monthlyBurnRateDown;
	private String netIncome;
	private String runway;
	private String profitOrLoss;
	private long totalHeadCount;
	
	private String mrr;
	private String mrrUp;
	private String mrrDown;
	private String arr;
	private String arrUp;
	private String arrDown;
	private String ebitda;
	private String ebitdaUp;
	private String ebitdaDown;
	
	private IncomeExpensesChartDTO incomeExpenses;
	private FundingDeployedChartDTO fundingDeployed;
	private String message;
	private ExpensesAnalysisChartDTO expensesAnalysis;
	private MonthlySalesChartDTO monthlySales;
	
	private ResponseDTO response;
}
