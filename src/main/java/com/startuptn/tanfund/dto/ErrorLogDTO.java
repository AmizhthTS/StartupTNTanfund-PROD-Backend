package com.startuptn.tanfund.dto;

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
public class ErrorLogDTO {
	@JsonInclude(JsonInclude.Include.NON_DEFAULT)
	private long id;
	
	private boolean addressed;

	private String occurredTime;

	private String code;

	private String message;

}
