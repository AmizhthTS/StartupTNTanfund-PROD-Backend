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
public class ZoomMeetingListDTO {
	@SuppressWarnings("unused")
	private static final long serialVersionUID = 1L;
	
	private String page_size;
	private String total_records;
	private String next_page_token;
	private List<ZoomMeetingDTO>meetings;
	
	private ResponseDTO response;
}
