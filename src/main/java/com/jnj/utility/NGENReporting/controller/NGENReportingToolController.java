package com.jnj.utility.NGENReporting.controller;

import com.jnj.utility.NGENReporting.model.NGENReportingToolReportType;
import com.jnj.utility.NGENReporting.service.NGENReportingToolService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/reports")
public class NGENReportingToolController {

	private final NGENReportingToolService service;

	public NGENReportingToolController(NGENReportingToolService service) {
		this.service = service;
	}

	@GetMapping("/export")
	public ResponseEntity<byte[]> exportReport(@RequestParam NGENReportingToolReportType type,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) throws Exception {

		byte[] excel = service.generateExcel(type, fromDate, toDate);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(
				MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

		headers.setContentDisposition(ContentDisposition.attachment().filename(type.name() + "_Report.xlsx").build());

		headers.add("Data-Yes", excel != null && excel.length > 0 ? "true" : "false");

		return new ResponseEntity<>(excel, headers, HttpStatus.OK);

	}
}
