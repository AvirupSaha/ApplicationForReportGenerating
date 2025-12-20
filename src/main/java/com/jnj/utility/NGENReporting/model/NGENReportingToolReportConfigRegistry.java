package com.jnj.utility.NGENReporting.model;

import java.util.List;
import java.util.Map;

import com.jnj.utility.NGENReporting.dto.NGENReportingToolDtoReportConfig;
import com.jnj.utility.NGENReporting.dto.NGENReportingToolDtoReportHeader;

public class NGENReportingToolReportConfigRegistry {

	public static final Map<NGENReportingToolReportType, NGENReportingToolDtoReportConfig> CONFIG = Map.of(

			NGENReportingToolReportType.GS1,
			new NGENReportingToolDtoReportConfig("GS1 Report", "GS1_Report.xlsx",
					List.of(new NGENReportingToolDtoReportHeader("Project", "PROJECT"),
							new NGENReportingToolDtoReportHeader("Created Date", "PROJECT_CREATED_DATE"),
							new NGENReportingToolDtoReportHeader("KDM Description", "ALL_KDM_DESC"),
							new NGENReportingToolDtoReportHeader("GTIN", "ALL_KDM_GTIN"),
							new NGENReportingToolDtoReportHeader("Total Kits", "TOTAL_KITS"),
							new NGENReportingToolDtoReportHeader("GS1 Kits", "GS1_KITS"),
							new NGENReportingToolDtoReportHeader("Non GS1 Kits", "NON_GS1_KITS"))),

			NGENReportingToolReportType.COLDROOM,
			new NGENReportingToolDtoReportConfig("Coldroom Report", "Coldroom_Report.xlsx",
					List.of(new NGENReportingToolDtoReportHeader("Month - Year", "MONTH_YEAR"),
							new NGENReportingToolDtoReportHeader("ColdRoom Module", "COLDROOM"),
							new NGENReportingToolDtoReportHeader("Produced Kits", "PRODUCED_KIT"))),

			NGENReportingToolReportType.TOTALKIT,
			new NGENReportingToolDtoReportConfig("Total Kit Produced", "Total_Kit_Produced.xlsx",
					List.of(new NGENReportingToolDtoReportHeader("Month - Year", "MONTH_YEAR"),
							new NGENReportingToolDtoReportHeader("Total Kits Produced", "TOTAL_KITS"))));
}
