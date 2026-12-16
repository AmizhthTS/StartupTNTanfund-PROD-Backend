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
@Entity(name = "users")
@JsonIgnoreType
public class UserModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	private long roleid;
	
	@Column(columnDefinition = "TEXT", unique = true, nullable = false)
	private String username;
	@Column(columnDefinition = "TEXT")
	private String password;
	
	@Column(columnDefinition = "TEXT")
	private String name;
	@Column(columnDefinition = "TEXT")
	private String email;
	@Column(columnDefinition = "TEXT")
	private String phone;
	@Column(columnDefinition = "TEXT")
	private String city;
	
	private boolean enabled;
	private int failedloginattempt;
	private ZonedDateTime lastlogintime;
	private boolean forcechangepassword;
	
	private boolean active;
	@Column(columnDefinition = "TEXT")
	private String createdby;
	@Column(columnDefinition = "TEXT")
	private String modifiedby;
	private ZonedDateTime createdtimestamp;
	private ZonedDateTime modifiedtimestamp;
}