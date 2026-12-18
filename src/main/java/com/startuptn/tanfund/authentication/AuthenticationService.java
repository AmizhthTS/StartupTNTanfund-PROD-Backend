package com.startuptn.tanfund.authentication;

import org.springframework.http.ResponseEntity;

public interface AuthenticationService {

	ResponseEntity<AuthenticationDTO> login(AuthenticationDTO authenticationDTO, String remoteAddr);

	Boolean logout(long userid);
}
