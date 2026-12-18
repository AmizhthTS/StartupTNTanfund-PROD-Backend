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
public class PerformanceDashboardDTO {

	private long startupId;
	private String period;
	private LocalDate startDate;
	private LocalDate endDate;
	private Integer year;

	private String lastUpdatedOn;
	private long totalCutomers;
	private long newCustomers;
	private String newCutomersUp;
	private String newCutomersDown;
	private long activeCustomers;
	private String activeCutomersUp;
	private String activeCutomersDown;
	private String cac;
	private String totalChurnRate;
	private long churnedCustomers;

	private String average;
	private long totalOrders;
	private String revenue;
	private String totalRevenue;
	private String totalRevenueUp;
	private String totalRevenueDown;
	private String arpu;
	private String arpuUp;
	private String arpuDown;
	private long totalUsers;
	private String totalUsersUp;
	private String totalUsersDown;

	private String status;
	private CustomerChurnRateChartDTO churnRate;
	private CustomerLifetimeChartDTO customerLifetime;
	private AverageOrderChartDTO averageOrder;
	private AverageRevenueChartDTO averageRevenue;

	private ResponseDTO response;
}
