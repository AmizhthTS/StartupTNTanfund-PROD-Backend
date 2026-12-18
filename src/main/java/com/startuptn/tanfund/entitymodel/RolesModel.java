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
@Entity(name = "roles")
public class RolesModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private boolean active;
	private int uniqueid;
	
	@Column(columnDefinition = "TEXT")
	private String role;
	@Column(columnDefinition = "TEXT")
	private String prefix;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;

	private ZonedDateTime createdtime;
	private ZonedDateTime modifiedtime;
}
