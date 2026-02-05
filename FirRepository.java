
package com.cctns;

import java.time.LocalDate;
import java.sql.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FirRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Fetch FIRs with final chargesheet submitted within the given date range
     * and which are not already present in AR_SCHEDULE_SMS_LOGS.
     */
    public List<Map<String, Object>> getFinalChargesheetFirs(LocalDate startDate, LocalDate endDate) {

        String sql = """
            SELECT DISTINCT
                CONCAT(RIGHT(fir.FIR_REG_NUM, 4), '/', fir.REG_YEAR) AS FIR_NO,
                fir.FIR_REG_NUM,
                fir.FIR_STATUS AS Fir_Status_CD,
                fir.PS_CD,
                CASE
                    WHEN CONCAT(fir.FIR_STATUS, t_final_report.chargsheet_or_not) = '7Y'
                         AND fir.LANG_CD = 99 THEN 'Chargesheet Submitted'
                    WHEN CONCAT(fir.FIR_STATUS, t_final_report.chargsheet_or_not) = '7Y'
                         AND fir.LANG_CD = 6  THEN 'आरोप पत्र पूर्ण'
                    WHEN CONCAT(fir.FIR_STATUS, t_final_report.chargsheet_or_not) = '7N'
                         AND fir.LANG_CD = 99 THEN 'Final Form Submitted'
                    WHEN CONCAT(fir.FIR_STATUS, t_final_report.chargsheet_or_not) = '7N'
                         AND fir.LANG_CD = 6  THEN 'अंतिम पत्र पूर्ण'
                    ELSE REPLACE(
                        IFNULL(
                            (SELECT FIR_STATUS_TYPE
                             FROM m_fir_status
                             WHERE FIR_STATUS_CD = fir.FIR_STATUS
                               AND LANG_CD = fir.LANG_CD
                             LIMIT 1),
                            ''
                        ),
                        '#NUM',
                        IFNULL(
                            (SELECT GROUP_CONCAT(RIGHT(FIR_REG_NUM_1, 4))
                             FROM T_FIR_LINK
                             WHERE FIR_REG_NUM_2 = fir.FIR_REG_NUM),
                            ''
                        )
                    )
                END AS FIRSTATUS,
                fir.LANG_CD,
                fir.REG_DT
            FROM t_fir_registration fir
            INNER JOIN t_final_report
                ON fir.FIR_REG_NUM = t_final_report.FIR_REG_NUM
               AND t_final_report.PS_RECORD_SYNC_ON BETWEEN ? AND ?
            WHERE fir.RECORD_STATUS = 'C'
              AND NOT EXISTS (
                  SELECT 1
                  FROM AR_SCHEDULE_SMS_LOGS sms
                  WHERE sms.FIR_REG_NUM = fir.FIR_REG_NUM
              );
        """;

        return jdbcTemplate.queryForList(
                sql,
                Date.valueOf(startDate),
                Date.valueOf(endDate)
        );
    }

    /**
     * Mark SMS as sent after successful delivery.
     */
    public void markSmsSent(String firRegNum) {

        String updateSql = """
            UPDATE AR_SCHEDULE_SMS_LOGS
            SET SMS_SENT = 'Y',
                SMS_SENT_ON = NOW()
            WHERE FIR_REG_NUM = ?
        """;

        int rows = jdbcTemplate.update(updateSql, firRegNum);

        if (rows == 0) {
            System.out.println("⚠ No record found in AR_SCHEDULE_SMS_LOGS for FIR: " + firRegNum);
        }
    }
    
    public void insertSmsLog(String firRegNum, String mobileNo, String message) {

        String sql = """
            INSERT INTO AR_SCHEDULE_SMS_LOGS
            (FIR_REG_NUM, MOBILE_NO, SMS_TEXT, SMS_SENT, CREATED_ON)
            VALUES (?, ?, ?, 'N', NOW())
        """;

        jdbcTemplate.update(sql, firRegNum, mobileNo, message);
    }
    
    


}

