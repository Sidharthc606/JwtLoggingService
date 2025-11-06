package com.hdfclife.secureauthservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

public class ChartControllerTest {

    private MockMvc mockMvc;
    private ChartController chartController;

    private static final String LOG_FILE = "logs/events.csv";
    private static final DateTimeFormatter LOG_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @BeforeEach
    public void setup() throws Exception {
        chartController = new ChartController();
        mockMvc = MockMvcBuilders.standaloneSetup(chartController).build();

        // Prepare dummy log file for testing
        try (FileWriter writer = new FileWriter(LOG_FILE)) {
            LocalDateTime now = LocalDateTime.now();
            String timestamp = now.minusMinutes(1).format(LOG_DATE_FORMAT);
            writer.write(timestamp + ",user@example.com,SIGNUP_ATTEMPT,info,info,info\n");
            writer.write(timestamp + ",user@example.com,SIGNUP_SUCCESS,info,info,info\n");
            writer.write(timestamp + ",user@example.com,LOGIN_ATTEMPT,info,info,info\n");
            writer.write(timestamp + ",user@example.com,LOGIN_SUCCESS,info,info,info\n");
        }
    }

    @Test
    public void getActivityChart_ShouldReturnPngImage() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(get("/api/chart/activity"))
                .andReturn()
                .getResponse();

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentType()).isEqualTo(MediaType.IMAGE_PNG_VALUE);
        assertThat(response.getContentAsByteArray().length).isGreaterThan(0);
    }
}

