package com.ecopulse.backend.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

@Service
public class DatasetParserService {

    public Map<String, Object> summarizeFile(File file) throws IOException, CsvValidationException {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".csv") || name.endsWith(".txt")) {
            return summarizeCsv(file);
        } else if (name.endsWith(".xlsx") || name.endsWith(".xls")) {
            return summarizeExcel(file);
        } else {
            return Map.of("message", "unsupported file type");
        }
    }

    private Map<String, Object> summarizeCsv(File file) throws IOException, CsvValidationException {
        List<String> columns = new ArrayList<>();
        List<Map<String, String>> sampleRows = new ArrayList<>();
        int rowCount = 0;

        try (CSVReader reader = new CSVReader(new FileReader(file))) {
            String[] header = reader.readNext();
            if (header != null) {
                columns.addAll(Arrays.asList(header));
            }
            String[] next;
            int sampleLimit = 5;
            while ((next = reader.readNext()) != null) {
                rowCount++;
                if (sampleRows.size() < sampleLimit) {
                    Map<String, String> rowMap = new LinkedHashMap<>();
                    for (int i = 0; i < (header != null ? header.length : next.length); i++) {
                        String key = header != null && i < header.length ? header[i] : "col_" + i;
                        String val = i < next.length ? next[i] : "";
                        rowMap.put(key, val);
                    }
                    sampleRows.add(rowMap);
                }
            }
        }

        return Map.of(
                "type", "csv",
                "columns", columns,
                "rowsSample", sampleRows,
                "rowCount", rowCount
        );
    }

    private Map<String, Object> summarizeExcel(File file) throws IOException {
        List<String> columns = new ArrayList<>();
        List<Map<String, String>> sampleRows = new ArrayList<>();
        int rowCount = 0;

        try (FileInputStream fis = new FileInputStream(file); XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();
            String[] header = null;
            int sampleLimit = 5;
            if (rows.hasNext()) {
                Row h = rows.next();
                header = new String[h.getLastCellNum()];
                for (int i = 0; i < h.getLastCellNum(); i++) {
                    Cell c = h.getCell(i);
                    header[i] = c != null ? c.toString() : "col_" + i;
                    columns.add(header[i]);
                }
            }
            while (rows.hasNext()) {
                Row r = rows.next();
                rowCount++;
                if (sampleRows.size() < sampleLimit) {
                    Map<String, String> rowMap = new LinkedHashMap<>();
                    for (int i = 0; i < (header != null ? header.length : r.getLastCellNum()); i++) {
                        Cell c = r.getCell(i);
                        String key = header != null && i < header.length ? header[i] : "col_" + i;
                        String val = c != null ? c.toString() : "";
                        rowMap.put(key, val);
                    }
                    sampleRows.add(rowMap);
                }
            }
        }

        return Map.of(
                "type", "excel",
                "columns", columns,
                "rowsSample", sampleRows,
                "rowCount", rowCount
        );
    }
}
