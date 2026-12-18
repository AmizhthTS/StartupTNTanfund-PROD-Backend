package com.startuptn.tanfund.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.exception.ErrorResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class ResponseDTO implements Serializable {

	private static final long serialVersionUID = 5926468583005150707L;

	private Integer responseCode;
	private String responseStatus;
	private String responseMessage;
	private ErrorResponseDTO errorResponseDTO;

	private List<Long> startupid;
	private Long panelroundid;
	private Long id;
	private String currentVersion;
	private Boolean enable;
}