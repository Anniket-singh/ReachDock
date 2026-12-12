
package com.ReachDock.backend.campaign.controller;

import com.ReachDock.backend.campaign.dto.CsvValidationSummary;
import com.ReachDock.backend.campaign.service.CsvValidationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CsvValidationExceptionHandler {

    @ExceptionHandler(CsvValidationException.class)
    public ResponseEntity<CsvValidationSummary> handleCsvValidation(
            CsvValidationException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(exception.getSummary());
    }
}
