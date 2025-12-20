package com.avi.utility.AVIReporting.service.impl;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import com.avi.utility.AVIReporting.dto.AVIReportingToolDtoReportConfig;
import com.avi.utility.AVIReporting.dto.AVIReportingToolDtoReportHeader;
import com.avi.utility.AVIReporting.model.AVIReportingToolReportConfigRegistry;
import com.avi.utility.AVIReporting.model.AVIReportingToolReportType;
import com.avi.utility.AVIReporting.repository.AVIReportingToolRepository;
import com.avi.utility.AVIReporting.service.AVIReportingToolService;
import java.io.ByteArrayOutputStream;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class AVIReportingToolServiceImpl implements AVIReportingToolService {

	private final AVIReportingToolRepository repository;

	public AVIReportingToolServiceImpl(AVIReportingToolRepository repository) {
		this.repository = repository;
	}

	@Override
	public byte[] generateExcel(AVIReportingToolReportType type, LocalDate fromDate, LocalDate toDate)
			throws Exception {

		AVIReportingToolDtoReportConfig config = AVIReportingToolReportConfigRegistry.CONFIG.get(type);

		if (config == null) {
			throw new IllegalArgumentException("No report configuration for type: " + type);
		}

		Timestamp fromTs = Timestamp.valueOf(fromDate.atStartOfDay());
		Timestamp toTs = Timestamp.valueOf(toDate.plusDays(1).atStartOfDay());

		List<Map<String, Object>> data = repository.fetchReportData(type, fromTs, toTs);

		if (data == null || data.isEmpty()) {
			return new byte[0];
		}

		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet(config.getSheetName());

		CellStyle headerStyle = workbook.createCellStyle();
		Font font = workbook.createFont();
		font.setBold(true);
		headerStyle.setFont(font);
		headerStyle.setAlignment(HorizontalAlignment.CENTER);
		headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

		Row headerRow = sheet.createRow(0);
		List<AVIReportingToolDtoReportHeader> headers = config.getHeaders();

		for (int i = 0; i < headers.size(); i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellValue(headers.get(i).getLabel());
			cell.setCellStyle(headerStyle);
			sheet.setColumnWidth(i, 25 * 256);
		}

		int rowNum = 1;
		for (Map<String, Object> rowData : data) {
			Row row = sheet.createRow(rowNum++);
			for (int i = 0; i < headers.size(); i++) {
				Object value = rowData.get(headers.get(i).getField());
				row.createCell(i).setCellValue(value == null ? "" : value.toString());
			}
		}

		ByteArrayOutputStream out = new ByteArrayOutputStream();
		workbook.write(out);
		workbook.close();

		return out.toByteArray();
	}
}
