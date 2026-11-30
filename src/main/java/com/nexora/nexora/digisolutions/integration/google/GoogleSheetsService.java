package com.nexora.nexora.digisolutions.integration.google;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.*;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.nexora.nexora.digisolutions.entity.CustomerEnquiry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class GoogleSheetsService {
    @Value("${nexora.google.credentials:}")
    private String credentialsPath;
    @Value("${nexora.google.spreadsheet-id:}")
    private String spreadsheetId;
    @Value("${nexora.google.sheet-name:Enquiries}")
    private String sheetName;

    public void append(CustomerEnquiry enquiry) throws Exception {
        if (credentialsPath == null || credentialsPath.isBlank() || spreadsheetId == null || spreadsheetId.isBlank()) {
            throw new IllegalStateException("Google Sheets is not configured");
        }
        GoogleCredentials credentials = GoogleCredentials.fromStream(
                Files.newInputStream(Path.of(credentialsPath)))
                .createScoped(Collections.singleton(SheetsScopes.SPREADSHEETS));
        Sheets sheets = new Sheets.Builder(GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(), new HttpCredentialsAdapter(credentials))
                .setApplicationName("Nexora DigiSolutions")
                .build();

        String range = sheetName + "!A:J";
        ValueRange existing = sheets.spreadsheets().values().get(spreadsheetId, range).execute();
        List<List<Object>> existingValues = existing.getValues();
        if (existingValues == null) existingValues = Collections.emptyList();
        for (List<Object> row : existingValues) {
            if (row.size() > 0 && String.valueOf(row.get(0)).equals(String.valueOf(enquiry.getId()))) {
                return;
            }
        }
        DateTimeFormatter date = DateTimeFormatter.ISO_LOCAL_DATE;
        DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm:ss");
        List<Object> row = Arrays.asList(
                String.valueOf(enquiry.getId()),
                enquiry.getCreatedAt() == null ? "" : date.format(enquiry.getCreatedAt()),
                enquiry.getCreatedAt() == null ? "" : time.format(enquiry.getCreatedAt()),
                safe(enquiry.getCustomerName()), safe(enquiry.getPhoneNumber()), safe(enquiry.getEmail()),
                safe(enquiry.getServiceRequired()), safe(enquiry.getMessage()),
                safe(enquiry.getEnquirySource()), safe(enquiry.getLeadStatus()));
        sheets.spreadsheets().values()
                .append(spreadsheetId, range, new ValueRange().setValues(List.of(row)))
                .setValueInputOption("USER_ENTERED")
                .execute();
    }

    private String safe(String value) { return value == null ? "" : value; }
}
