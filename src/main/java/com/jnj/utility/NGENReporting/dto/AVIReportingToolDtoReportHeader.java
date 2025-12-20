package com.avi.utility.NGENReporting.dto;

public class AVIReportingToolDtoReportHeader {

	private String label;
	private String field;

	public AVIReportingToolDtoReportHeader(String label, String field) {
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
