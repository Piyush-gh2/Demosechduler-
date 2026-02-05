package com.cctns.demo.service;

import org.springframework.stereotype.Service;

@Service
public class SmsService {

    public boolean sendSms(String mobile, String message) {

        // TODO: Integrate real SMS gateway here
        System.out.println("📨 Sending SMS to " + mobile);
        System.out.println(message);

        return true; // assume success
    }
}
