package com.startuptn.tanfund.config;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.startuptn.tanfund.entitymodel.ApiLogModel;
import com.startuptn.tanfund.repository.ApiLogRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

	private final ApiLogRepository logRepository;

	public RequestResponseLoggingFilter(ApiLogRepository logRepository) {
		this.logRepository = logRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest rawRequest, HttpServletResponse rawResponse,
			FilterChain filterChain) throws ServletException, IOException {

		// wrap request and response to cache payloads
		ContentCachingRequestWrapper request = new ContentCachingRequestWrapper(rawRequest);
		ContentCachingResponseWrapper response = new ContentCachingResponseWrapper(rawResponse);

		// proceed with the next filter / controller
		filterChain.doFilter(request, response);

		// after controller execution, read the cached content
		String requestBody = extractPayload(request.getContentAsByteArray(), request.getCharacterEncoding());
		String responseBody = extractPayload(response.getContentAsByteArray(), response.getCharacterEncoding());

		// build and save the log entry
		ApiLogModel entry = new ApiLogModel();
		entry.setPath(request.getRequestURI());
		entry.setMethod(request.getMethod());
		entry.setRequestBody(requestBody);
		//entry.setResponseBody(responseBody);
		entry.setIpAddress(getClientIp(request));
		entry.setResponseStatus(response.getStatus());
		entry.setCreatedtimestamp(ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Kolkata")));
		logRepository.save(entry);

		// copy response body back out
		response.copyBodyToResponse();
	}

	private String extractPayload(byte[] buf, String charset) {
		if (buf == null || buf.length == 0)
			return "";
		try {
			Charset encoding = (charset != null) ? Charset.forName(charset) : StandardCharsets.UTF_8;
			return new String(buf, 0, buf.length, encoding);
		} catch (Exception e) {
			return "[unknown]";
		}
	}

	private String getClientIp(HttpServletRequest request) {
		String xForwardedFor = request.getHeader("X-Forwarded-For");
		if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
			// Usually: client-ip, proxy1, proxy2...
			return xForwardedFor.split(",")[0].trim(); // the leftmost IP is the actual client
		}
		return request.getRemoteAddr(); // fallback
	}

}
