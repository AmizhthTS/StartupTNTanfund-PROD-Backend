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
public class DashboardGraphDTO {

	private String fromDate;
	private String toDate;
	private String role;
	private Long totalStartups;
	private Long firstConnectTotalStartups;
	private Long deepDiveTotalStartups;
	private List<String> categories;
	private List<BarChartGraphDTO> series;
	private ResponseDTO response;
}
