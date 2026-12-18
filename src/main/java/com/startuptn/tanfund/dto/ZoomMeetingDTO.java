package com.startuptn.tanfund.dto;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_NULL)
public class ZoomMeetingDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String uuid;
	private String host_id;
	private String hostemail;
	private String topic;
	private String type;
	private String status;
	private String start_time;
	private Integer duration;
	private String timezone;
	private String agenda;
	private String created_at;
	private String starturl;
	private String join_url;
	private String password;
	private String h323password;
	private String pstnpassword;
	private String encryptedpassword;
	private ZoomMeetingSettingsDTO settings;
	private String preschedule;

	private String access_token;
	private String token_type;
	private String expires_in;
	private String scope;
	private String api_url;

	private String schedule_for;
	
	private ResponseDTO response;

}
