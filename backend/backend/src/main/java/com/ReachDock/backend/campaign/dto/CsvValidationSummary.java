
package com.ReachDock.backend.campaign.dto;

import java.util.List;

public record CsvValidationSummary(
        int totalRows,
        int validRows,
        int invalidRows,
        int duplicateRows,
        List<String> errors
) {
}
