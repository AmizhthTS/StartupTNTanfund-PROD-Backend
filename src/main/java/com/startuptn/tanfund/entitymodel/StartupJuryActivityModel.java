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
@Entity(name = "startupjuryactivity")
public class StartupJuryActivityModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long startupid;
	private long partnerid;
	private long juryid;

	private int mentorthestartup;
	@Column(columnDefinition = "TEXT")
	private String remarks;
	private int recommend;
	private int finalscore;

	private String startupname;
	private String partnername;
	private String juryname;
	
	private boolean edit;

	private boolean active;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String createdby;
	private ZonedDateTime createdtimestamp;
	@Column(columnDefinition = "TEXT", nullable = true)
	private String modifiedby;
	private ZonedDateTime modifiedtimestamp;
}
