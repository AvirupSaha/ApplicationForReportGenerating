package com.jnj.utility.NGENReporting.service.impl;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import com.jnj.utility.NGENReporting.dto.NGENReportingToolDtoReportConfig;
import com.jnj.utility.NGENReporting.dto.NGENReportingToolDtoReportHeader;
import com.jnj.utility.NGENReporting.model.NGENReportingToolReportConfigRegistry;
import com.jnj.utility.NGENReporting.model.NGENReportingToolReportType;
import com.jnj.utility.NGENReporting.repository.NGENReportingToolRepository;
import com.jnj.utility.NGENReporting.service.NGENReportingToolService;
import java.io.ByteArrayOutputStream;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class NGENReportingToolServiceImpl implements NGENReportingToolService {

	private final NGENReportingToolRepository repository;

	public NGENReportingToolServiceImpl(NGENReportingToolRepository repository) {
		this.repository = repository;
	}

	@Override
	public byte[] generateExcel(NGENReportingToolReportType type, LocalDate fromDate, LocalDate toDate)
			throws Exception {

		NGENReportingToolDtoReportConfig config = NGENReportingToolReportConfigRegistry.CONFIG.get(type);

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
		List<NGENReportingToolDtoReportHeader> headers = config.getHeaders();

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
