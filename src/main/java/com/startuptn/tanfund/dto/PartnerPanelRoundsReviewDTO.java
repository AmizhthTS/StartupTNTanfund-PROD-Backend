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
public class PartnerPanelRoundsReviewDTO {

	private int score;
	private boolean completed;
	private String roundName;
	private String questions;
	private List<PartnerPanelRoundsReviewDTO> partnerQuestionReviews;
}