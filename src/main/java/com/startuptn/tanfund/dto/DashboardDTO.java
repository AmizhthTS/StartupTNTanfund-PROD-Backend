package com.startuptn.tanfund.dto;

import java.io.Serializable;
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
public class DashboardDTO implements Serializable {

	private static final long serialVersionUID = 5926468583005150707L;

	private int totalStartups;
	private int totalInvestors;
	private int pendingStartups;
	private int pendingInvestors;
	private int profileCompletedStartups;
	private int profileCompletedInvestors;
	private int profilePartiallyCompletedStartups;
	private int profilePartiallyCompletedInvestors;
	private int associateStartups;
	private String tamilnaduStartups;
	private String maintenanceMessage;

	private int tsa;
	private long r1c;
	private long r1np;
	private long r2c;
	private long r2np;
	private long r3c;
	private long r3np;
	private ResponseDTO response;
}