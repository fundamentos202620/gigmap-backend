package com.staybits.gigmapapi.iam.bdd;

import com.staybits.gigmapapi.iam.IamServiceApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = IamServiceApplication.class)
@AutoConfigureMockMvc
public class CucumberSpringConfiguration {
}
