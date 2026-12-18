package com.startuptn.tanfund.dto.startup;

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
public class StartupDirectorsIntCompaniesDTO {

	private long id;
	private String name;
	private String entity;
	private String address;
	private String din;
	private boolean interested;
	private String dateOfFiling;
}