package com.startuptn.tanfund.dto.startup;

import java.time.LocalDate;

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
public class RemunerationPaidToDirectorsDTO {
	private long id;

	private String name;
	private String remuneration;
	private String fy;
	private LocalDate date;

}
