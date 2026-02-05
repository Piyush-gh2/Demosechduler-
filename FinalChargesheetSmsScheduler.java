package com.cctns.demo.scheduler;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cctns.demo.service.FirService;
import com.cctns.demo.service.SmsService;

@Component
public class FinalChargesheetSmsScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(FinalChargesheetSmsScheduler.class);

    private static final int LANG_ENGLISH = 99;
    private static final int LANG_HINDI   = 6;

    @Autowired
    private FirService firService;

    @Autowired
    private SmsService smsService;
    
    /**
     * Scheduler runs every 2 minutes
     */
    @Scheduled(cron = "0 */2 * * * ?")
    public void sendFinalChargesheetSms() {

        logger.info("===== Final Chargesheet SMS Scheduler STARTED =====");

        // ✅ HARD-CODED DATE RANGE
        LocalDate startDate = LocalDate.of(2025, 1, 1); // 01-Jan-2025
        LocalDate endDate   = LocalDate.of(2025, 1, 5); // 05-Jan-2025

        logger.info( 
            "Processing FIRs from START_DATE={} to END_DATE={}",
            startDate, endDate
        );

        List<Map<String, Object>> firList =
                firService.getFinalChargesheetFirs(startDate, endDate);

        // ✅ No records found
        if (firList == null || firList.isEmpty()) {
            logger.info(
                "No Final Chargesheet FIRs found between START_DATE={} and END_DATE={}",
                startDate, endDate
            );
            return;
        }
        

        for (Map<String, Object> fir : firList) {

            Object firNoObj = fir.get("FIR_REG_NUM");
            Object langObj  = fir.get("LANG_CD");
            Object psObj    = fir.get("PS_CD");
            Object regObj   = fir.get("REG_DT");

            logger.info(
                "RAW FIR DATA -> FIR_REG_NUM={}, LANG_CD={}, PS_CD={}, REG_DT={}",
                firNoObj, langObj, psObj, regObj
            );

            if (firNoObj == null || firNoObj.toString().trim().isEmpty()) {
                logger.warn(
                    "Skipping FIR due to missing FIR_REG_NUM. FIR_DATA={}",
                    fir
                );
                continue;
            }

            String firNo = firNoObj.toString().trim();

            int langCd = LANG_ENGLISH;
            if (langObj != null) {
                try {
                    langCd = Integer.parseInt(langObj.toString());
                } catch (Exception ex) {
                    logger.warn(
                        "Invalid LANG_CD {} for FIR {}. Defaulting to English",
                        langObj, firNo
                    );
                }
            }

            logger.info(
                "PROCESSED FIR -> FIR_NO={}, LANG={}, PS={}, REG_DATE={}",
                firNo, langCd, psObj, regObj
            );

            String message =
                    (langCd == LANG_HINDI)
                            ? "प्रिय शिकायतकर्ता, FIR नंबर " + firNo + " में आरोप पत्र दाखिल हो चुका है।"
                            : "Dear Complainant, Final Charge Sheet has been filed for FIR No: " + firNo;

            try {
                smsService.sendSms(firNo, message);
                firService.markSmsSent(firNo);
                logger.info("SMS sent successfully for FIR {}", firNo);
            } catch (Exception ex) {
                logger.error("Error while sending SMS for FIR {}", firNo, ex);
            }
        }

        // ✅ MISSING PART (IMPORTANT)
        logger.info(
            "===== Final Chargesheet SMS Scheduler COMPLETED ({} → {}) =====",
            startDate, endDate
        );
    }
}



