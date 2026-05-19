package com.example.demo.api;

public final class ErrorCode {

	public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
	public static final String MALFORMED_JSON    = "MALFORMED_JSON";
	public static final String BOOK_NOT_FOUND    = "BOOK_NOT_FOUND";
	public static final String DUPLICATE_ISBN    = "DUPLICATE_ISBN";
	public static final String TYPE_MISMATCH     = "TYPE_MISMATCH";
	public static final String INTERNAL_ERROR    = "INTERNAL_ERROR";

	private ErrorCode() {
	}
}
