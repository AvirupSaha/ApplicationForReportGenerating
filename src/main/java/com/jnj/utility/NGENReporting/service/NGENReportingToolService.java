package com.jnj.utility.NGENReporting.service;

import java.time.LocalDate;
import com.jnj.utility.NGENReporting.model.NGENReportingToolReportType;

public interface NGENReportingToolService {

	byte[] generateExcel(NGENReportingToolReportType type, LocalDate fromDate, LocalDate toDate) throws Exception;
}
