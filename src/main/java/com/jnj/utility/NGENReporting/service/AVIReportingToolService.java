package com.avi.utility.AVIReporting.service;

import java.time.LocalDate;
import com.avi.utility.AVIReporting.model.AVIReportingToolReportType;

public interface AVIReportingToolService {

	byte[] generateExcel(AVIReportingToolReportType type, LocalDate fromDate, LocalDate toDate) throws Exception;
}
