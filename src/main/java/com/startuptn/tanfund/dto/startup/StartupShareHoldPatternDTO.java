package com.startuptn.tanfund.dto.startup;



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
public class StartupShareHoldPatternDTO {

	private long id;
	private String name;
	private LocalDate date;
	private String shares;
	private String certfNo;
	private boolean dulyStamped;
}