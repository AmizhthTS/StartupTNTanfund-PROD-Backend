package com.startuptn.tanfund.dto;

import java.util.List;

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
public class StartupPortfolioDTO {

	private long id;
	private long startupId;
	
	private String startupName;
	private String logoName;
	private byte[] logo;

	private String description;
	private String month;
	private int year;
	
	private double revenue;
	private long orders;
	private double totalExpenses;
	private double cashBalance;
	private double monthlyBurnRate;
	private double netIncome;
	private long totalHeadCount;
	private double mrr;
	private double arr;
	private double ebtida;
	
	private long totalCustomers;
	private long totalOrders;
	private double totalRevenue;
	private long totalUsers;
	private long newCustomers;
	private long activeCustomers;
	private long churnedCustomers;
	// Customer Acquisition Cost
	private double cac;
	private int averageCustomerLifetime;
	private double averageLifetimeValue;
	// Average Revenue Per User
	private double arpu;
	
	private boolean draft;
	private boolean submit;
	private String submittedDate;
	
	private List<StartupPortfolioMetricsDTO> metrics;
	private List<StartupPortfolioDocumentsDTO> documents;
	private List<StartupPortfolioExpensesDTO> expenses;

	private ResponseDTO response;
}
