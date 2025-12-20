package com.jnj.utility.NGENReporting.dto;

import java.util.List;

public class NGENReportingToolDtoReportConfig {

	private String sheetName;
	private String fileName;
	private List<NGENReportingToolDtoReportHeader> headers;

	public NGENReportingToolDtoReportConfig(String sheetName, String fileName,
		List<NGENReportingToolDtoReportHeader> headers) {
		this.sheetName = sheetName;
		this.fileName = fileName;
		this.headers = headers;
	}

	public String getSheetName() {
		return sheetName;
	}

	public String getFileName() {
		return fileName;
	}

	public List<NGENReportingToolDtoReportHeader> getHeaders() {
		return headers;
	}
}
