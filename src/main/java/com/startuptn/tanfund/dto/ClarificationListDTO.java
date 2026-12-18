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
public class ClarificationListDTO {

	private long count;
	private long totalPages;
	private int pageNumber;
	private int listSize;
	private String searchString;
	private String round;
	private String type;

	private long userId;
	private long startupId;
	private int status;
	private boolean additionalInfoRequested;
	private boolean generalBddadditionalInfoRequested;
	private boolean ddAdditionalInfoRequested;
	private boolean lddAdditionalInfoRequested;
	private boolean fddAdditionalInfoRequested;
	private List<ClarificationDetailsDTO> clarifications;

	private ResponseDTO response;
}
