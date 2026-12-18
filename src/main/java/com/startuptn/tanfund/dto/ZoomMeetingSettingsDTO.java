package com.startuptn.tanfund.dto;

import java.util.List;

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
public class ZoomMeetingSettingsDTO {

	private String hostvideo;
	private String participantvideo;
	private String cn_meeting;
	private String in_meeting;
	private String join_before_host;
	private String jbh_time;
	private String mute_upon_entry;
	private String watermark;
	private String use_pmi;
	private String approval_type;
	private String audio;
	private String auto_recording;
	private String enforce_login;
	private String enforce_login_domains;
	private String alternative_hosts;
	private String alternative_host_update_polls;
	private String close_registration;
	private String show_share_button;
	private String allow_multiple_devices;
	private String registrants_confirmation_email;
	private String waiting_room;
	private String request_permission_to_unmute_participants;
	private String registrants_email_notification;
	private String meeting_authentication;
	private String encryption_type;
	private ZoomApprovedOrDeniedCountriesOrRegionsDTO approved_or_denied_countries_or_regions;
	private ZoomBreakoutRoomDTO breakout_room;
	private ZoomContinuousMeetingChatDTO continuous_meeting_chat;
	private String internal_meeting;
	private String participant_focused_meeting;
	private String push_change_to_calendar;
	private List<String> resources;
	private String alternative_hosts_email_notification;
	private String show_join_info;
	private String device_testing;
	private String focus_mode;
	private List<String> meeting_invitees;
	private String enable_dedicated_group_chat;
	private String private_meeting;
	private String email_notification;
	private String host_save_video_order;
	private ZoomSignLanguageInterpretationDTO sign_language_interpretation;
	private String email_in_attendee_report;

}
