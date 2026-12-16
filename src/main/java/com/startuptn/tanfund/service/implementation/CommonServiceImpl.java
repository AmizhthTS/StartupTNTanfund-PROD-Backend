package com.startuptn.tanfund.service.implementation;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import com.startuptn.tanfund.dto.startup.DashboardYearDTO;
import com.startuptn.tanfund.service.CommonService;

@Service
public class CommonServiceImpl implements CommonService {

//	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public DashboardYearDTO dashboardYearList( Integer requestYear) {
		DashboardYearDTO responseDTO = new DashboardYearDTO();
		int currentYear = LocalDate.now().getYear();
			// Starting year
		int startYear = requestYear == null ?  2021 : requestYear;

		Map<String, Integer> yearmap = IntStream.rangeClosed(startYear, currentYear)
					.boxed()
					.collect(Collectors.toMap(
							year -> year + "-"+ (year+1) ,  // Key as String with a prefix
							year -> year,            // Value as the year itself
							(existing, replacement) -> existing, // Merge function (won't be needed)
							LinkedHashMap::new));
		responseDTO.setYearMap(yearmap);
		return responseDTO;
	}




}