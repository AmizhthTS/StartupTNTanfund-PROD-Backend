package com.startuptn.tanfund.dto;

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
public class StartupApplicationStatusDTO {

	public long startupId;
	public Integer screening;
	public Integer evaluation;
	public Integer bdd;
	public Integer ic;
	public Integer psc;
	public Integer ldd;
	public Integer fdd;
	public Integer cp;
	public Integer fs;
	public Integer fd;
	public Integer cs;

	public ResponseDTO response;
}
