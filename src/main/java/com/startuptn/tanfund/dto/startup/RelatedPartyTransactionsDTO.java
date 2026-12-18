package com.startuptn.tanfund.dto.startup;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class RelatedPartyTransactionsDTO {

	private long id;
	private String name;
	private String nature;
	private double amount;
	private String fy;
	private byte[] directorLoanDeclarationDoc;
	private String directorLoanDeclarationDocName;
	private String directorLoanDeclarationDocURL;
	private String boardAuthDate;
	private Boolean dpt3Filed;
	private String docname;

	private ResponseDTO response;
}
