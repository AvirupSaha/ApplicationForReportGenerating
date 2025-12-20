package com.jnj.utility.AVIReporting.dto;

import java.util.List;

public class AVIReportingToolDtoReportConfig {

	private String sheetName;
	private String fileName;
	private List<AVIReportingToolDtoReportHeader> headers;

	public AVIReportingToolDtoReportConfig(String sheetName, String fileName,
		List<AVIReportingToolDtoReportHeader> headers) {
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

	public List<AVIReportingToolDtoReportHeader> getHeaders() {
		return headers;
	}
}
