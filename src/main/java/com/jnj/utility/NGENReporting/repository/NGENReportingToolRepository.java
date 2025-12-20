package com.jnj.utility.NGENReporting.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.jnj.utility.NGENReporting.model.NGENReportingToolReportType;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Repository
public class NGENReportingToolRepository {

	private final JdbcTemplate jdbcTemplate;

	public NGENReportingToolRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<Map<String, Object>> fetchReportData(NGENReportingToolReportType type, Timestamp fromDate,
			Timestamp toDate) {
		return switch (type) {
		case GS1 -> fetchGS1Report(fromDate, toDate);
		case COLDROOM -> fetchColdRoomReport(fromDate, toDate);
		case TOTALKIT -> fetchTotalKitProducedReport(fromDate, toDate);
		default -> throw new IllegalArgumentException("Unsupported report type: " + type);
		};
	}

	/* GS1 */

	public List<Map<String, Object>> fetchGS1Report(Timestamp fromDate, Timestamp toDate) {

		String sql = """
				    WITH t1 AS (
				        SELECT DISTINCT
				               b.PR_DESC AS PROJECT,
				               b.PR_CREATE_DATE AS PROJECT_CREATED_DATE,
				               b.PR_ID AS PR_ID,
				               a.KDM_ID,
				               a.KDM_DESC AS ALL_KDM_DESC,
				               a.KDM_GTIN AS ALL_KDM_GTIN
				        FROM CPLCODAC.PP_PROJ b
				        JOIN CPLCODAC.PP_KDM a
				          ON a.KDM_PR_ID = b.PR_ID
				        WHERE b.PR_CREATE_DATE >= ?
				          AND b.PR_CREATE_DATE <  ? + 1
				    ),
				    t2 AS (
				        SELECT
				            t1.PROJECT,
				            t1.PR_ID,
				            COUNT(*) AS TOTAL_KITS
				        FROM CPLCODAC.PP_ORDER a
				        JOIN t1 ON t1.PR_ID = a.ORD_PR_ID
				        JOIN CPLCODAC.PE_JOB_THEO c ON c.JOBT_ORD_ID = a.ORD_ID
				        JOIN CPLCODAC.PE_JOB_EXEC d ON d.JOBE_JOBT_ID = c.JOBT_ID
				        JOIN CPLCODAC.PE_SERIAL_UNIT e ON e.SUN_JOBE_ID_PROD_BY = d.JOBE_ID
				        JOIN CPLCODAC.PP_PACK_TYPE_ASS_PROC f ON f.PTAP_ID = a.ORD_PTAP_ID
				        JOIN CPLCODAC.PP_PACK_TYPE g
				          ON g.PT_ID = f.PTAP_PT_ID
				         AND g.PT_KDM_ID = t1.KDM_ID
				        WHERE e.SUN_STAT = 'P'
				        GROUP BY t1.PROJECT, t1.PR_ID
				    ),
				    t3 AS (
				        SELECT
				            t1.PROJECT,
				            t1.PR_ID,
				            COUNT(*) AS GS1_KITS
				        FROM CPLCODAC.PP_ORDER a
				        JOIN t1 ON t1.PR_ID = a.ORD_PR_ID
				        JOIN CPLCODAC.PE_JOB_THEO c ON c.JOBT_ORD_ID = a.ORD_ID
				        JOIN CPLCODAC.PE_JOB_EXEC d ON d.JOBE_JOBT_ID = c.JOBT_ID
				        JOIN CPLCODAC.PE_SERIAL_UNIT e ON e.SUN_JOBE_ID_PROD_BY = d.JOBE_ID
				        JOIN CPLCODAC.PP_PACK_TYPE_ASS_PROC f ON f.PTAP_ID = a.ORD_PTAP_ID
				        JOIN CPLCODAC.PP_PACK_TYPE g
				          ON g.PT_ID = f.PTAP_PT_ID
				         AND g.PT_KDM_ID = t1.KDM_ID
				        WHERE e.SUN_STAT = 'P'
				          AND e.SUN_SCAN LIKE '%^%'
				        GROUP BY t1.PROJECT, t1.PR_ID
				    )
				    SELECT
				        t1.PROJECT,
				        t1.PROJECT_CREATED_DATE,
				        LISTAGG(t1.ALL_KDM_DESC, ', ')
				            WITHIN GROUP (ORDER BY t1.ALL_KDM_DESC) AS ALL_KDM_DESC,
				        LISTAGG(t1.ALL_KDM_GTIN, ', ')
				            WITHIN GROUP (ORDER BY t1.ALL_KDM_GTIN) AS ALL_KDM_GTIN,
				        MIN(t2.TOTAL_KITS) AS TOTAL_KITS,
				        MIN(NVL(t3.GS1_KITS, 0)) AS GS1_KITS,
				        (MIN(t2.TOTAL_KITS) - MIN(NVL(t3.GS1_KITS, 0))) AS NON_GS1_KITS
				    FROM t1
				    JOIN t2 ON t1.PR_ID = t2.PR_ID
				    LEFT JOIN t3 ON t1.PR_ID = t3.PR_ID
				    GROUP BY t1.PROJECT, t1.PROJECT_CREATED_DATE
				    ORDER BY t1.PROJECT
				""";

		return jdbcTemplate.queryForList(sql, fromDate, toDate);
	}

	/* Coldroom */
	public List<Map<String, Object>> fetchColdRoomReport(Timestamp fromDate, Timestamp toDate) {

		String sql = """
				    SELECT
				        TO_CHAR(month_start, 'Month - YYYY') AS MONTH_YEAR,
				        COLDROOM,
				        PRODUCED_KIT
				    FROM (
				        SELECT
				            TRUNC(a.SUN_DATE_CREATE, 'MM') AS month_start,
				            gl.LOC_NAME AS COLDROOM,
				            COUNT(DISTINCT a.SUN_SCAN) AS PRODUCED_KIT
				        FROM CPLCODAC.PE_SERIAL_UNIT a
				        JOIN CPLCODAC.PE_JOB_EXEC b
				            ON a.SUN_JOBT_ID = b.JOBE_JOBT_ID
				        JOIN CPLCODAC.PE_JOB_EXEC_PG d
				            ON d.JOBPG_ID = b.JOBE_JOBPG_ID
				        JOIN CPLCODAC.PE_JOB_EXEC_PG_ALL e
				            ON e.JOBAL_ID = d.JOBPG_JOBAL_ID
				        JOIN CPLCODAC.PE_LOG_LOC f
				            ON e.JOBAL_LOC_ID = f.LLOC_LOC_ID
				        JOIN CPLCODAC.GE_LOCATION gl
				            ON gl.LOC_ID = f.LLOC_LOC_ID
				        WHERE a.SUN_STAT = 'P'
				          AND gl.LOC_COLDROOM_YN = 'Y'
				          AND a.SUN_DATE_CREATE >= GREATEST(?, DATE '2024-12-07')
				          AND a.SUN_DATE_CREATE < ? + 1
				        GROUP BY
				            TRUNC(a.SUN_DATE_CREATE, 'MM'),
				            gl.LOC_NAME
				    )
				    ORDER BY month_start
				""";

		return jdbcTemplate.queryForList(sql, fromDate, toDate);
	}

	/* Totalkitproduced */
	public List<Map<String, Object>> fetchTotalKitProducedReport(Timestamp fromDate, Timestamp toDate) {

		String sql = """
				    SELECT
				        TO_CHAR(TRUNC(a.SUN_DATE_CREATE, 'MM'), 'Month - YYYY') AS MONTH_YEAR,
				        COUNT(*) AS TOTAL_KITS
				    FROM CPLCODAC.PE_SERIAL_UNIT a
				    WHERE a.SUN_STAT = 'P'
				      AND a.SUN_DATE_CREATE >= ?
				      AND a.SUN_DATE_CREATE < ? + 1
				    GROUP BY TRUNC(a.SUN_DATE_CREATE, 'MM')
				    ORDER BY TRUNC(a.SUN_DATE_CREATE, 'MM')
				""";

		return jdbcTemplate.queryForList(sql, fromDate, toDate);
	}

	/* Totalkitproduced */
//	public List<Map<String, Object>> fetchTotalKitProducedReport(Timestamp fromDate, Timestamp toDate) {
//
//		String sql = """
//				    SELECT
//				        TO_CHAR(TRUNC(a.SUN_DATE_CREATE, 'MM'), 'Month - YYYY') AS MONTH_YEAR,
//				        COUNT(*) AS TOTAL_KITS
//				    FROM CPLCODAC.PE_SERIAL_UNIT a
//				    WHERE a.SUN_STAT = 'P'
//				      AND a.SUN_DATE_CREATE >= ?
//				      AND a.SUN_DATE_CREATE < ? + 1
//				    GROUP BY TRUNC(a.SUN_DATE_CREATE, 'MM')
//				    ORDER BY TRUNC(a.SUN_DATE_CREATE, 'MM')
//				""";
//
//		return jdbcTemplate.queryForList(sql, fromDate, toDate);
//	}

}
