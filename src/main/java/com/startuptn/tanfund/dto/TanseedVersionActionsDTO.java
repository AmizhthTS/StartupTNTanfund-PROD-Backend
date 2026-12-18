package com.startuptn.tanfund.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class TanseedVersionActionsDTO {
	private boolean showOpenVersionButton;
	private boolean showCloseVersionButton;
	private boolean showRegistrationUpdateButton; 
	private String currentVersion;
	private boolean showTanseedForm;
	private ResponseDTO responseDTO;
}