package com.avi.utility.AVIReporting.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.avi.utility.AVIReporting.dto.AVIReportingToolDtoReportConfig;
import com.avi.utility.AVIReporting.dto.AVIReportingToolDtoReportHeader;
import com.avi.utility.AVIReporting.model.AVIReportingToolReportConfigRegistry;
import com.avi.utility.AVIReporting.model.AVIReportingToolReportType;
import com.avi.utility.AVIReporting.repository.AVIReportingToolRepository;
import com.avi.utility.AVIReporting.service.AVIReportingToolService;

@Service
public class AVIReportingToolServiceImpl implements AVIReportingToolService {

	private final AVIReportingToolRepository repository;

	@Value("${report.export.network-base-path}")
	private String NETWORK_BASE_PATH;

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

		byte[] excelBytes;

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet(config.getSheetName());

			CellStyle headerStyle = workbook.createCellStyle();
			Font headerFont = workbook.createFont();
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			headerStyle.setAlignment(HorizontalAlignment.CENTER);
			headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
			headerStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
			headerStyle.setFillBackgroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
			headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			headerStyle.setBorderTop(BorderStyle.THIN);
			headerStyle.setBorderBottom(BorderStyle.THIN);
			headerStyle.setBorderLeft(BorderStyle.THIN);
			headerStyle.setBorderRight(BorderStyle.THIN);

			CellStyle dataStyle = workbook.createCellStyle();
			dataStyle.setBorderTop(BorderStyle.THIN);
			dataStyle.setBorderBottom(BorderStyle.THIN);
			dataStyle.setBorderLeft(BorderStyle.THIN);
			dataStyle.setBorderRight(BorderStyle.THIN);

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
					Cell cell = row.createCell(i);
					Object value = rowData.get(headers.get(i).getField());
					cell.setCellValue(value == null ? "" : value.toString());
					cell.setCellStyle(dataStyle);
				}
			}

			workbook.write(out);
			excelBytes = out.toByteArray();
		}

		String timestamp = java.time.format.DateTimeFormatter.ofPattern("ddMMMyyyy_HHmmss")
				.format(java.time.LocalDateTime.now()).toUpperCase();

		String fileName = type.name() + "_Report_" + timestamp + ".xlsx";

		Path localPath = Paths.get(System.getProperty("user.home"), "Downloads", fileName);

		Files.write(localPath, excelBytes);

		String networkFolder;
		switch (type) {
		case COLDROOM:
			networkFolder = "Coldroom";
			break;
		case GS1:
			networkFolder = "Gs1";
			break;
		case TOTALKITPRODUCED:
			networkFolder = "Total kit produced";
			break;
		default:
			networkFolder = "Others";
		}

		
		Path networkDir = Paths.get(NETWORK_BASE_PATH, networkFolder);
		Path basePath = Paths.get(NETWORK_BASE_PATH).normalize();

		if (!networkDir.startsWith(basePath)) {
			throw new SecurityException("Invalid Export path !");
		}

		Path target = networkDir.resolve(fileName);
		if (Files.exists(target)) {
			throw new IllegalStateException("Report already exists !");
		}

		try {
			Files.createDirectories(networkDir);
			Files.write(networkDir.resolve(fileName), excelBytes);
			return excelBytes;
		} catch (IOException ex) {
			throw new RuntimeException("Exporting of Report failed !");
		}
	}
}
