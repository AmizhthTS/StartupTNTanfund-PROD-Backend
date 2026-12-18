package com.startuptn.tanfund.authentication;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.startuptn.tanfund.dto.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class AuthenticationDTO implements Serializable {

	private static final long serialVersionUID = 5926468583005150707L;

	private String userName;
	private String password;
	private long userId;
	private String token;
	private int attemptsLeft;
	private String name;
	private boolean forceChangePassword;
	private String role;
	private List<String> privileges;
	private boolean profileUpdated;
	private String organizationLogoName;
	private boolean tanseedInvestor;
	private ResponseDTO response;
	private String redirects;
}