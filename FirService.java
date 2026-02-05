package com.cctns.demo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cctns.FirRepository;

@Service
public class FirService {

    @Autowired
    private FirRepository firRepository;

    public List<Map<String, Object>> getFinalChargesheetFirs(
            LocalDate startDate, LocalDate endDate) {

        return firRepository.getFinalChargesheetFirs(startDate, endDate);
    }

    public void markSmsSent(String firNo) {
        firRepository.markSmsSent(firNo);
    }

	public List<Map<String, Object>> getFinalChargesheetFirs(int i, int j) {
		// TODO Auto-generated method stub
		return null;
	}
}

