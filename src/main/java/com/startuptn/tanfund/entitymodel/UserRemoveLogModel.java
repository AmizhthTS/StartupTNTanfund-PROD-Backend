package com.startuptn.tanfund.entitymodel;

import java.time.ZonedDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreType;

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
@Entity(name = "userremovelog")
@JsonIgnoreType
public class UserRemoveLogModel {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long userid;
	
	@Column(columnDefinition = "TEXT")
	private String status;
	@Column(columnDefinition = "TEXT")
	private String email;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	private ZonedDateTime createdtimestamp;
}
