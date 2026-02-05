package com.cctns;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;


@Entity
public class CaseDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caseId;

    private String accusedName;
    private String complainantMobile;
    private String arrestStatus;   // ARRESTED / NOT_ARRESTED
    private boolean smsSent;
	public String getAccusedName() {
		// TODO Auto-generated method stub
		return null;
	}
	public String getComplainantMobile() {
		// TODO Auto-generated method stub
		return null;
	}
	public void setSmsSent(boolean b) {
		// TODO Auto-generated method stub
		
	}

    // getters & setters
}

