package com.Credlify.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    public void sendSms(String to, String message) {
        logger.info("TEST MODE: SMS to {}: {}", to, message);
    }
}
