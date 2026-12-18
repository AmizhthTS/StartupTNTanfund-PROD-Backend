package com.startuptn.tanfund.util;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

@Component
@PropertySource("classpath:generalconfig.properties")
public class GeneralConfigUtil {

	@Value("#{${tier1}}")
	private List<String> tier1;

	public List<String> tier1Cities() {
		return tier1;
	}

	@Value("#{${tier2}}")
	private List<String> tier2;

	public List<String> tier2Cities() {
		return tier2;
	}

	@Value("#{${tier3}}")
	private List<String> tier3;

	public List<String> tier3Cities() {
		return tier3;
	}

	@Value("#{${tnstartups}}")
	private String tnstartups;

	public String tnStartups() {
		return tnstartups;
	}

	@Value("#{${tanseedinvestorkey}}")
	private String tanseedinvestorkey;

	public String tanseedInvestorKey() {
		return tanseedinvestorkey;
	}

	@Value("#{${exportexcelemails}}")
	private List<String> exportexcelemails;

	public List<String> exportExcelEmails() {
		return exportexcelemails;
	}

	@Value("#{${tanseedfundid}}")
	private int tanseedfundid;

	public int tanseedFundId() {
		return tanseedfundid;
	}

	@Value("#{${tanseedfundversionid}}")
	private int tanseedfundversionid;

	public int tanseedFundVersionId() {
		return tanseedfundversionid;
	}

	@Value("#{${tanseedfund}}")
	private List<String> tanseedfund;

	public List<String> tanseedFund() {
		return tanseedfund;
	}

	@Value("#{${bcc}}")
	private List<String> bcc;

	public List<String> bcc() {
		return bcc;
	}

	@Value("#{${resetpasswordcc}}")
	private String resetpasswordcc;

	public String resetPasswordCC() {
		return resetpasswordcc;
	}

	@Value("#{${pdfpng}}")
	private String pdfpng;

	public String pdfpng() {
		return pdfpng;
	}

	@Value("#{${excelpng}}")
	private String excelpng;

	public String excelpng() {
		return excelpng;
	}

	@Value("#{${docpng}}")
	private String docpng;

	public String docpng() {
		return docpng;
	}
	
	@Value("#{${nodocpng}}")
	private String nodocpng;

	public String nodocpng() {
		return nodocpng;
	}


}