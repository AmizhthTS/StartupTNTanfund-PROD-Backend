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
@Entity(name = "emaillog")
public class EmailLogModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private long userid;
	private boolean active;
	private boolean status;
	private ZonedDateTime senttime;
	
	@Column(columnDefinition = "TEXT")
	private String sentto;
	@Column(columnDefinition = "TEXT")
	private String type;
	@Column(columnDefinition = "TEXT")
	private String message;
}