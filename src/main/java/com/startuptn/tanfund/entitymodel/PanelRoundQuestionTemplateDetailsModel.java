package com.startuptn.tanfund.entitymodel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Entity(name = "panelroundquestiontemplatedetails")
public class PanelRoundQuestionTemplateDetailsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long panelroundquestiontemplateid;
	private boolean active;

	@Column(columnDefinition = "TEXT")
	private String question;
	@Column(columnDefinition = "TEXT")
	private String questionType;
}
