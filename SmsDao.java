package com.cctns.demo.dao;

public interface SmsDao {

    void fetchPendingSms();

    void updateSmsStatus();
}
