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
@Entity(name = "startupfdddetailsactivity")
public class StartupFddDetailsActivityModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupapplicationid;
	
	@Column(columnDefinition = "TEXT")
	private String alternatesoftwaredocname;

	@Column(columnDefinition = "TEXT")
	private String tieupdocname;

	@Column(columnDefinition = "TEXT")
	private String customerprofitdocname;

	@Column(columnDefinition = "TEXT")
	private String resigneddirectorsdocname;

	@Column(columnDefinition = "TEXT")
	private String businessplandocname;

	@Column(columnDefinition = "TEXT")
	private String cashflowstatementdocname;

	@Column(columnDefinition = "TEXT")
	private String existingfddreportdocname;

	@Column(columnDefinition = "TEXT")
	private String shadocname;

	@Column(columnDefinition = "TEXT")
	private String valuationcertificatedocname;

	@Column(columnDefinition = "TEXT")
	private String physicalverificationdocname;

	@Column(columnDefinition = "TEXT")
	private String bankfacilitydocname;

	@Column(columnDefinition = "TEXT")
	private String rentalagreementdocname;

	@Column(columnDefinition = "TEXT")
	private String advancepolicydocname;

	@Column(columnDefinition = "TEXT")
	private String esopdocname;

	@Column(columnDefinition = "TEXT")
	private String loandeclarationdocname;

	@Column(columnDefinition = "TEXT")
	private String liabilityclaimdocname;

	@Column(columnDefinition = "TEXT")
	private String ongoinglitigationdocname;

	@Column(columnDefinition = "TEXT")
	private String pricingpolicydocname;

	@Column(columnDefinition = "TEXT")
	private String keycustomerdocname;

	@Column(columnDefinition = "TEXT")
	private String internalcontrolsysdocname;

	@Column(columnDefinition = "TEXT")
	private String noticesdocname;

	@Column(columnDefinition = "TEXT")
	private String majordisputedocname;
	
	private boolean prioroperations;
	private boolean priorentity;
	
	@Column(columnDefinition = "TEXT")
	private String othernecessarydoc;

	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtime;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime modifiedtime;


}
