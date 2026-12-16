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
public class InvestmentCSDocumentsDTO {

	private long id;
	private long startupId;

	// Post Investment Tranche 1 Documents
	private byte[] ccdStampingTran1Doc;
	private String ccdStampingTran1DocName;
	private String ccdStampingTran1DocURL;

	private byte[] debentureCertificateTran1Doc;
	private String debentureCertificateTran1DocName;
	private String debentureCertificateTran1DocURL;

	private byte[] amendedAOAAndROCCopyDoc;
	private String amendedAOAAndROCCopyDocName;
	private String amendedAOAAndROCCopyDocURL;

	private byte[] mgt14FilingCopyDoc;
	private String mgt14FilingCopyDocName;
	private String mgt14FilingCopyDocURL;

	private byte[] angelTaxExemptionDoc;
	private String angelTaxExemptionDocName;
	private String angelTaxExemptionDocURL;

	// For Tranche 2/3 Release
	private byte[] milestoneCompletionDoc;
	private String milestoneCompletionDocName;
	private String milestoneCompletionDocURL;

	private byte[] pas4AndPas5CsDoc;
	private String pas4AndPas5CsDocName;
	private String pas4AndPas5CsDocURL;

	private byte[] mgt14FilingAndPaymentRecDoc;
	private String mgt14FilingAndPaymentRecDocName;
	private String mgt14FilingAndPaymentRecDocURL;

	// Post Investment Tranche 2 /3 Documents
	private byte[] ccdStampingTran2Doc;
	private String ccdStampingTran2DocName;
	private String ccdStampingTran2DocURL;

	private byte[] debentureCertificateTran2Doc;
	private String debentureCertificateTran2DocName;
	private String debentureCertificateTran2DocURL;

	private boolean editForm;
	private boolean superEdit;

	private ResponseDTO response;
}
