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
public class StartupEcoListDTO {

	private long count;
	private long totalPages;
	private int listSize;
	private int pageNumber;
	private long fundVersionId;
	private long fundId;
	private List<StartupEcoDTO> startupFundReceived;
	
	private ResponseDTO response;
}
