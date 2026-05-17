package com.demo.harel_interview.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

// Tools the agent can call to get real insurance data
@Service
public class PolicyTools {

    // Tool 1: Check if a damage type is covered
    public String checkCoverage(String damageType) {
        Map<String, String> coverage = new HashMap<>();
        coverage.put("water", "Covered under Basic and Premium plans. Max claim: 50,000 NIS.");
        coverage.put("fire", "Covered under all plans. Max claim: 200,000 NIS.");
        coverage.put("theft", "Covered under Premium plan only. Max claim: 30,000 NIS.");
        coverage.put("earthquake", "Not covered in any standard plan. Requires special rider.");
        coverage.put("flood", "Covered under Premium plan only. Max claim: 75,000 NIS.");

        String result = coverage.get(damageType.toLowerCase());
        return result != null ? result : "Coverage information not found for: " + damageType;
    }

    // Tool 2: Calculate monthly premium based on age and plan
    public String calculatePremium(int age, String plan) {
        int base = plan.equalsIgnoreCase("premium") ? 500 : 300;
        int ageFactor = age > 60 ? 150 : age > 40 ? 75 : 0;
        int monthly = base + ageFactor;
        return String.format("Monthly premium for %s plan at age %d: %d NIS", plan, age, monthly);
    }

    // Tool 3: Get full details about a specific plan
    public String getPolicyDetails(String policyName) {
        Map<String, String> policies = new HashMap<>();
        policies.put("basic", "Basic Plan: Covers fire and water damage. Deductible: 2,000 NIS. Annual premium from 3,600 NIS.");
        policies.put("premium", "Premium Plan: Covers fire, water, theft, flood and natural disasters. Deductible: 1,000 NIS. Annual premium from 7,200 NIS.");

        String result = policies.get(policyName.toLowerCase());
        return result != null ? result : "Policy not found: " + policyName;
    }
}
