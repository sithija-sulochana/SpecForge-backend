package com.specforge.ai.enums;


public enum SrsSectionType {

    INTRODUCTION("Introduction"),
    OVERALL_DESCRIPTION("Overall Description"),
    FUNCTIONAL_REQUIREMENTS("Functional Requirements"),
    EXTERNAL_INTERFACES("External Interfaces"),
    NON_FUNCTIONAL_REQUIREMENTS("Non-Functional Requirements"),
    DATA_REQUIREMENTS("Data Requirements"),
    BUSINESS_RULES("Business Rules"),
    ACCEPTANCE_CRITERIA("Acceptance Criteria"),
    OPEN_ISSUES("Open Issues"),
    TRACEABILITY_MATRIX("Traceability Matrix");

    private final String title;

    SrsSectionType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
