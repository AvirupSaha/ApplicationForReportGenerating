package com.jnj.utility.NGENReporting.dto;

public class NGENReportingToolDtoReportHeader {

	private String label;
	private String field;

	public NGENReportingToolDtoReportHeader(String label, String field) {
		this.label = label;
		this.field = field;
	}

	public String getLabel() {
		return label;
	}

	public String getField() {
		return field;
	}
}
