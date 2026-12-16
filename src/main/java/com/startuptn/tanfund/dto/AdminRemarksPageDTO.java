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
public class AdminRemarksPageDTO {

	private long count;
	private long totalPages;
	private int listSize;
	private int pageNumber;
	private int startupId;
	private List<AdminRemarksDTO> adminRemarksList;
	private List<AdminRemarksDTO> mentorRemarksList;
}