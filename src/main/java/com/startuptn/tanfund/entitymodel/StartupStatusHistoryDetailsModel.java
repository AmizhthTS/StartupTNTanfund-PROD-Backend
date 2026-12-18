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
@Entity(name = "startupstatushistorydetails")
public class StartupStatusHistoryDetailsModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private long parentid;
	@Column(columnDefinition = "TEXT")
	private String type;
	private long startupstatusid;
	private long requestuserid;
	private boolean responded;
	
	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtime;
	@Column(columnDefinition = "TEXT")
	private String respondedby;
	private ZonedDateTime respondedtime;
}
