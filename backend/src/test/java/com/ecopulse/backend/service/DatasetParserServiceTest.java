package com.ecopulse.backend.service;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DatasetParserServiceTest {

    @Test
    public void testSummarizeCsv() throws Exception {
        DatasetParserService svc = new DatasetParserService();
        URL res = getClass().getClassLoader().getResource("sample.csv");
        assertNotNull(res);
        File f = new File(res.toURI());
        Map<String, Object> summary = svc.summarizeFile(f);
        assertEquals("csv", summary.get("type"));

        List<String> columns = (List<String>) summary.get("columns");
        assertNotNull(columns);
        assertTrue(columns.size() >= 1);

        List<Map<String, String>> rowsSample = (List<Map<String, String>>) summary.get("rowsSample");
        assertNotNull(rowsSample);
        assertEquals(3, rowsSample.size());
    }
}
