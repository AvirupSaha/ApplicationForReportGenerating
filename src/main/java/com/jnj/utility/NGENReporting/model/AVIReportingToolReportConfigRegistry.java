package com.avi.utility.AVIReporting.model;

import java.util.List;
import java.util.Map;

import com.avi.utility.AVIReporting.dto.AVIReportingToolDtoReportConfig;
import com.avi.utility.AVIReporting.dto.AVIReportingToolDtoReportHeader;

public class AVIReportingToolReportConfigRegistry {

	public static final Map<AVIReportingToolReportType, AVIReportingToolDtoReportConfig> CONFIG = Map.of(

			AVIReportingToolReportType.GS1,
			new AVIReportingToolDtoReportConfig("GS1 Report", "GS1_Report.xlsx",
					List.of(new AVIReportingToolDtoReportHeader("Project", "PROJECT"),
							new AVIReportingToolDtoReportHeader("Created Date", "PROJECT_CREATED_DATE"),
							new AVIReportingToolDtoReportHeader("KDM Description", "ALL_KDM_DESC"),
							new AVIReportingToolDtoReportHeader("GTIN", "ALL_KDM_GTIN"),
							new AVIReportingToolDtoReportHeader("Total Kits", "TOTAL_KITS"),
							new AVIReportingToolDtoReportHeader("GS1 Kits", "GS1_KITS"),
							new AVIReportingToolDtoReportHeader("Non GS1 Kits", "NON_GS1_KITS"))),

			AVIReportingToolReportType.COLDROOM,
			new AVIReportingToolDtoReportConfig("Coldroom Report", "Coldroom_Report.xlsx",
					List.of(new AVIReportingToolDtoReportHeader("Month - Year", "MONTH_YEAR"),
							new AVIReportingToolDtoReportHeader("Cold Room Module", "COLDROOM"),
							new AVIReportingToolDtoReportHeader("Produced Kits", "PRODUCED_KIT"))),

			AVIReportingToolReportType.TOTALKITPRODUCED,
			new AVIReportingToolDtoReportConfig("Total Kit Produced", "Total_Kit_Produced.xlsx",
					List.of(new AVIReportingToolDtoReportHeader("Month - Year", "MONTH_YEAR"),
							new AVIReportingToolDtoReportHeader("Total Kits Produced", "TOTAL_KITS"))));
}
