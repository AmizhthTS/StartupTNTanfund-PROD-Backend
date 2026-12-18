package com.startuptn.tanfund.dto;

import java.io.Serializable;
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
public class ScstDashboardDTO implements Serializable {

	private static final long serialVersionUID = 5926468583005150707L;

	private String hub;
	private String district;
	private Integer startYear;
	private Integer endYear;

	private Long totalStartups;

	// For BarChart
	private DashboardGraphDTO barChart;

	// For PieChart
	private List<Long> validationUnder7Days;
	private List<Long> validationGreater7Days;
	private List<String> validationUnder7DaysLabels;
	private List<String> validationGreater7DaysLabels;

	private List<Long> evaluationUnder7Days;
	private List<Long> evaluationGreater7Days;
	private List<String> evaluationUnder7DaysLabels;
	private List<String> evaluationGreater7DaysLabels;

	private List<Long> bddFirstConnectUnder7Days;
	private List<Long> bddFirstConnectGreater7Days;
	private List<String> bddFirstConnectUnder7DaysLabels;
	private List<String> bddFirstConnectGreater7DaysLabels;

	private List<Long> bddDeepDiveUnder7Days;
	private List<Long> bddDeepDiveGreater7Days;
	private List<String> bddDeepDiveUnder7DaysLabels;
	private List<String> bddDeepDiveGreater7DaysLabels;

	private List<Long> icUnder7Days;
	private List<Long> icGreater7Days;
	private List<String> icUnder7DaysLabels;
	private List<String> icGreater7DaysLabels;

	private List<Long> pscUnder7Days;
	private List<Long> pscGreater7Days;
	private List<String> pscUnder7DaysLabels;
	private List<String> pscGreater7DaysLabels;

	private List<Long> lddUnder7Days;
	private List<Long> lddGreater7Days;
	private List<String> lddUnder7DaysLabels;
	private List<String> lddGreater7DaysLabels;
	
	private List<Long> ddUnder7Days;
	private List<Long> ddGreater7Days;
	private List<String> ddUnder7DaysLabels;
	private List<String> ddGreater7DaysLabels;

	private List<Long> fddUnder7Days;
	private List<Long> fddGreater7Days;
	private List<String> fddUnder7DaysLabels;
	private List<String> fddGreater7DaysLabels;

	private List<Long> fsUnder7Days;
	private List<Long> fsGreater7Days;
	private List<String> fsUnder7DaysLabels;
	private List<String> fsGreater7DaysLabels;

	private List<Long> fdUnder7Days;
	private List<Long> fdGreater7Days;
	private List<String> fdUnder7DaysLabels;
	private List<String> fdGreater7DaysLabels;
	
	private List<Long> csUnder7Days;
	private List<Long> csGreater7Days;
	private List<String> csUnder7DaysLabels;
	private List<String> csGreater7DaysLabels;

	private List<Long> cpUnder7Days;
	private List<Long> cpGreater7Days;
	private List<String> cpUnder7DaysLabels;
	private List<String> cpGreater7DaysLabels;

	private ResponseDTO response;
}