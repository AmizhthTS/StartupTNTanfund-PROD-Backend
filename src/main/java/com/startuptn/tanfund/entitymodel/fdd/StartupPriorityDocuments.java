package com.startuptn.tanfund.entitymodel.fdd;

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
@Entity(name = "startupprioritydocuments")
public class StartupPriorityDocuments {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	
	@Column(columnDefinition = "TEXT")
	private String provfinancialdocname;
	@Column(columnDefinition = "TEXT")
	private String misdocname;
	@Column(columnDefinition = "TEXT")
	private String revenuedocname;
	@Column(columnDefinition = "TEXT")
	private String ecommercestatementdocname;
	@Column(columnDefinition = "TEXT")
	private String payrolldocname;
	@Column(columnDefinition = "TEXT")
	private String sharecapitaldocname;
	@Column(columnDefinition = "TEXT")
	private String fixedassetsdocname;
	@Column(columnDefinition = "TEXT")
	private String bankbalanceconfrmdocname;
	@Column(columnDefinition = "TEXT")
	private String receivablesdocname;
	@Column(columnDefinition = "TEXT")
	private String payablesdocname;
	@Column(columnDefinition = "TEXT")
	private String filingsdocname;
	@Column(columnDefinition = "TEXT")
	private String secretarilarecordsdocname;
	@Column(columnDefinition = "TEXT")
	private String billsdocname;
	@Column(columnDefinition = "TEXT")
	private String accountingdatadocname;
	
	@Column(columnDefinition = "TEXT")
	private String auditfinancialdocname;
	@Column(columnDefinition = "TEXT")
	private String auditfinancialexcelname;
	@Column(columnDefinition = "TEXT")
	private String bankstatementdocname;
	@Column(columnDefinition = "TEXT")
	private String bankstatementexcelname;
	@Column(columnDefinition = "TEXT")
	private String statutorycompliancedocname;
	@Column(columnDefinition = "TEXT")
	private String businesscertificatedocname;

	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtime;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime modifiedtime;


}
