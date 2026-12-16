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
public class StartupsListDTO {

	private long count;
	private long totalPages;
	private int pageNumber;
	private int listSize;
	private String searchString;
	private String sector;
	private String city;
	private int status;
	private String type;
	private Boolean notification;

	private List<StartupDetailsListDTO> startups;
	private ResponseDTO response;
}
