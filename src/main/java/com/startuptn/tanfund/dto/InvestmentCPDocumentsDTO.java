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
public class InvestmentCPDocumentsDTO {

	private long id;
	private long startupId;
	private boolean editForm;
	private boolean superEdit;

	private byte[] bankAccountDetailsDoc;
	private String bankAccountDetailsDocName;
	private String bankAccountDetailsDocURL;

	private byte[] fundSanctionLetterDoc;
	private String fundSanctionLetterDocName;
	private String fundSanctionLetterDocURL;

	private byte[] fundSanctionAccLetterDoc;
	private String fundSanctionAccLetterDocName;
	private String fundSanctionAccLetterDocURL;

	private byte[] pas4AndPas5CpDoc;
	private String pas4AndPas5CpDocName;
	private String pas4AndPas5CpDocURL;

	private byte[] mgt14FiledDoc;
	private String mgt14FiledDocName;
	private String mgt14FiledDocURL;

	private byte[] indemnityBondsDoc;
	private String indemnityBondsDocName;
	private String indemnityBondsDocURL;

	private ResponseDTO response;
}
