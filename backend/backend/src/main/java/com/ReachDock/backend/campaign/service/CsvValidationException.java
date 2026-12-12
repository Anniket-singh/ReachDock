
package com.ReachDock.backend.campaign.service;

import com.ReachDock.backend.campaign.dto.CsvValidationSummary;

public class CsvValidationException extends RuntimeException {

    private final CsvValidationSummary summary;

    public CsvValidationException(CsvValidationSummary summary) {
        super("CSV validation failed");
        this.summary = summary;
    }

    public CsvValidationSummary getSummary() {
        return summary;
    }
}
