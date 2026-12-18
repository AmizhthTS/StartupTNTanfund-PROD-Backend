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
public class ClarificationDTO {

	private long bcId;
	private long startupId;
	private long partnerId;
	private String category;
	private String round;
	private long clarificationId;
	
	//BDD & LDD
	List<ClarificationDetailsDTO> identifyingInformation;
	List<ClarificationDetailsDTO> problemIdentification;
	List<ClarificationDetailsDTO> solutionIdentified;
	List<ClarificationDetailsDTO> ipAndIncubation;
	List<ClarificationDetailsDTO> marketAndCompetitors;
	List<ClarificationDetailsDTO> foundersBackground;
	List<ClarificationDetailsDTO> businessModel;
	List<ClarificationDetailsDTO> fundRaised;
	List<ClarificationDetailsDTO> priorDocuments;
	List<ClarificationDetailsDTO> deepDiveDocuments;
	
	//FDD
	List<ClarificationDetailsDTO> priorityDocuments;
	List<ClarificationDetailsDTO> fddSection1;
	List<ClarificationDetailsDTO> fddSection2;
	List<ClarificationDetailsDTO> prior1;
	List<ClarificationDetailsDTO> prior2;
	List<ClarificationDetailsDTO> prior3;
	List<ClarificationDetailsDTO> prior4;
	
	//CP & CS
	List<CpCsConfigDTO> cpDocuments;
//	List<CpCsConfigDTO> csDocuments;
	List<CpCsConfigDTO> csDocuments1;
	List<CpCsConfigDTO> csDocuments2;
	List<CpCsConfigDTO> csDocuments3;

	
	private String clarification;
	private int status;
	private ResponseDTO response;
}
