package com.startuptn.tanfund.exception;

import java.time.ZonedDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.startuptn.tanfund.authentication.JwtTokenUtil;
import com.startuptn.tanfund.dto.ResponseDTO;
import com.startuptn.tanfund.entitymodel.ErrorLogModel;
import com.startuptn.tanfund.repository.ErrorLogRepository;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

//	@Autowired
//	private EmailUtil emailUtil;

	@Autowired
	private ErrorLogRepository errorLogRepository;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseDTO> Exception(Exception exception, WebRequest webRequest, HandlerMethod handler) {

		exception.printStackTrace();
		ErrorResponseDTO errorResponse = new ErrorResponseDTO();
		errorResponse.setErrorCode(1000);
		// errorResponse.setErrorMessage(exception.getMessage());
		errorResponse.setErrorMessage(
				"We're sorry, but it looks like something went wrong. Please try again later or reach us at tanfund@startuptn.in");
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Error");
		response.setErrorResponseDTO(errorResponse);
		ResponseEntity<ResponseDTO> entity = new ResponseEntity<ResponseDTO>(response,
				HttpStatus.INTERNAL_SERVER_ERROR);

		String errorMessage = "";
		try {
			errorMessage = "General Exception  :: For User :: " + jwtTokenUtil.getUserName() + " :: On Controller :: "
					+ handler.getMethod().getDeclaringClass() + " :: At Method :: " + handler.getMethod().getName()
					+ " :: " + exception.getMessage();
		} catch (Exception e) {
			errorMessage = "General Exception :: On Controller :: " + handler.getMethod().getDeclaringClass()
					+ " :: At Method :: " + handler.getMethod().getName() + " :: " + exception.getMessage();
		}
		logger.error(errorMessage);

		ErrorLogModel errorLogModel = ErrorLogModel.builder().addressed(false).code("1000").message(errorMessage)
				.occurredtime(ZonedDateTime.now()).build();
		errorLogRepository.save(errorLogModel);

//		emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorMessage);
		return entity;
	}

	@ExceptionHandler(TanfundException.class)
	public ResponseEntity<ResponseDTO> TanfundException(TanfundException exception, WebRequest webRequest,
			HandlerMethod handler) {
		ErrorResponseDTO errorResponse = new ErrorResponseDTO();
		errorResponse.setErrorCode(exception.getErrorCode());
		errorResponse.setErrorMessage(exception.getMessage());
		ResponseDTO response = new ResponseDTO();
		response.setResponseStatus("Error");
		response.setErrorResponseDTO(errorResponse);
		ResponseEntity<ResponseDTO> entity = new ResponseEntity<ResponseDTO>(response,
				HttpStatus.INTERNAL_SERVER_ERROR);

		String errorMessage = "";
		try {
			errorMessage = "Tanfund Exception :: For User :: " + jwtTokenUtil.getUserName() + " :: On Controller :: "
					+ handler.getMethod().getDeclaringClass() + " :: At Method :: " + handler.getMethod().getName()
					+ " :: " + exception.getErrorCode() + " :: " + exception.getMessage();
		} catch (Exception e) {
			errorMessage = "Tanfund Exception :: On Controller :: " + handler.getMethod().getDeclaringClass()
					+ " :: At Method :: " + handler.getMethod().getName() + " :: " + exception.getErrorCode() + " :: "
					+ exception.getMessage();
		}
		logger.error(errorMessage);

		ErrorLogModel errorLogModel = ErrorLogModel.builder().addressed(false).code("" + exception.getErrorCode())
				.message(errorMessage).occurredtime(ZonedDateTime.now()).build();
		errorLogRepository.save(errorLogModel);
		if (exception.getErrorCode() < 1000) {
//			emailUtil.sendErrorMailToAdmin("", errorLogModel.getCode(), errorMessage);
		}
		return entity;
	}

}
