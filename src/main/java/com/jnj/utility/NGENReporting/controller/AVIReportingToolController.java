package com.avi.utility.AVIReporting.controller;

import com.avi.utility.AVIReporting.model.AVIReportingToolReportType;
import com.avi.utility.AVIReporting.service.AVIReportingToolService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/reports")
public class AVIReportingToolController {

    private final AVIReportingToolService service;

    public AVIReportingToolController(AVIReportingToolService service) {
        this.service = service;
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam AVIReportingToolReportType type,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate)
            throws Exception {

        byte[] excelBytes = service.generateExcel(type, fromDate, toDate);
        
        if (fromDate.isAfter(toDate)) {
            return ResponseEntity.badRequest()
                .body("Start Date cannot be greater than End Date !".getBytes());
        }
        if (toDate.isAfter(LocalDate.now())) {
            return ResponseEntity.badRequest()
                .body("End Date cannot be a future date !".getBytes());
        }
        
		if (type == null) {
		    return ResponseEntity.badRequest()
		        .body("Invalid Report type !".getBytes());
		}

        if (excelBytes == null || excelBytes.length == 0) {
            return ResponseEntity.noContent()
                    .header("has-data", "false")
                    .build();
        }

        String timestamp = DateTimeFormatter
                .ofPattern("ddMMMyyyy_HHmmss")
                .format(LocalDateTime.now())
                .toUpperCase();

        String fileName = type.name() + "_Report_" + timestamp + ".xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .header("has-data", "true")
                .body(excelBytes);
    }
}
