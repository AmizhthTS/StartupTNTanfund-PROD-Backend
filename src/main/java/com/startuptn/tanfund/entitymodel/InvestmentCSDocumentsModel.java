package com.startuptn.tanfund.entitymodel;

import java.time.ZonedDateTime;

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
@Entity(name = "investmentcsdocuments")
public class InvestmentCSDocumentsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;
	
	@Column(columnDefinition = "TEXT")
	private String ccdstampingtran1doc;
	@Column(columnDefinition = "TEXT")
	private String debenturecertificatetran1doc;
	@Column(columnDefinition = "TEXT")
	private String amendedaoaandroccopydoc;
	@Column(columnDefinition = "TEXT")
	private String mgt14filingcopydoc;
	@Column(columnDefinition = "TEXT")
	private String angeltaxexemptiondoc;
	@Column(columnDefinition = "TEXT")
	private String milestonecompletiondoc;
	@Column(columnDefinition = "TEXT")
	private String pas4andpas5csdoc;
	@Column(columnDefinition = "TEXT")
	private String mgt14filingandpaymentrecdoc;
	@Column(columnDefinition = "TEXT")
	private String ccdstampingtran2doc;
	@Column(columnDefinition = "TEXT")
	private String debenturecertificatetran2doc;
	
	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
	private ZonedDateTime createdtimestamp;
}
