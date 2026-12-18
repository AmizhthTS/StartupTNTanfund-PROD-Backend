package com.startuptn.tanfund.exception;

public class TanfundException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	private int code;

	public TanfundException(ErrorEnum errorEnum) {
		super(errorEnum.getErrorMessage());
		this.code = errorEnum.getErrorCode();
	}

	public TanfundException(ErrorEnum errorEnum, String message) {
		super(errorEnum.getErrorMessage() + " :: " + message);
		this.code = errorEnum.getErrorCode();
	}

	public TanfundException(String message) {
		super(message);
		this.code = 555;
	}

	public int getErrorCode() {
		return this.code;
	}

}
