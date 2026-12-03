package com.staybits.gigmapapi.analytics.bdd;

import com.staybits.gigmapapi.analytics.AnalyticsServiceApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = AnalyticsServiceApplication.class)
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {
}
