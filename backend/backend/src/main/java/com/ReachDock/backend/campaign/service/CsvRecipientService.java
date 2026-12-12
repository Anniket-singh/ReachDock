
package com.ReachDock.backend.campaign.service;

import com.ReachDock.backend.campaign.dto.CsvValidationSummary;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class CsvRecipientService {

    private static final int MAX_RECIPIENTS = 5000;

    public List<String> parseAndValidate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CSV file is required"
            );
        }

        if (file.getSize() > 2 * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "CSV file must not exceed 2 MB"
            );
        }

        List<String> recipients = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Set<String> uniqueEmails = new HashSet<>();

        int totalRows = 0;
        int duplicateRows = 0;

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                file.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setIgnoreEmptyLines(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {



            String emailHeader = parser.getHeaderNames()
                    .stream()
                    .filter(header -> header.replace("\uFEFF", "")
                            .trim()
                            .equalsIgnoreCase("email"))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "CSV must contain an email column"
                    ));

            for (CSVRecord record : parser) {

                totalRows++;

                if (totalRows > MAX_RECIPIENTS) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Maximum 5000 recipient rows allowed"
                    );
                }

                String email = record.get(emailHeader)
                        .trim()
                        .toLowerCase(Locale.ROOT);

                long rowNumber = record.getRecordNumber() + 1;

                if (email.isBlank()) {
                    errors.add("Row " + rowNumber + ": email is blank");
                    continue;
                }

                if (!isValidEmail(email)) {
                    errors.add("Row " + rowNumber + ": invalid email address");
                    continue;
                }

                if (!uniqueEmails.add(email)) {
                    duplicateRows++;
                    errors.add("Row " + rowNumber + ": duplicate email address");
                    continue;
                }

                recipients.add(email);
            }

        } catch (ResponseStatusException exception) {
            throw exception;

        } catch (IOException | IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to parse CSV file"
            );
        }

        if (totalRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CSV contains no recipient rows"
            );
        }

        if (!errors.isEmpty()) {

            CsvValidationSummary summary = new CsvValidationSummary(
                    totalRows,
                    recipients.size(),
                    errors.size(),
                    duplicateRows,
                    errors
            );

            throw new CsvValidationException(summary);
        }

        return recipients;
    }

    private boolean isValidEmail(String email) {

        try {
            InternetAddress address = new InternetAddress(email);
            address.validate();

            return address.getAddress().equalsIgnoreCase(email);

        } catch (AddressException exception) {
            return false;
        }
    }
}
