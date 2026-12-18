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
public class DetailsOfBorrowingsDTO {
	private long id;

	private LocalDate date;
	private String name;
	private double amount;
	private String secured;
	private String termsOrInterest;
	private String dpt3Filed;
	private String boardAuthDate;
}
