package com.staybits.gigmapapi.notifications.bdd;

import com.staybits.gigmapapi.notifications.NotificationsServiceApplication;
import com.staybits.gigmapapi.notifications.application.internal.outboundservices.CloudMessagingService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

@CucumberContextConfiguration
@SpringBootTest(classes = NotificationsServiceApplication.class)
@AutoConfigureMockMvc
@Import(CucumberSpringConfiguration.RemoteServices.class)
public class CucumberSpringConfiguration {

    @TestConfiguration
    public static class RemoteServices {
        @Bean
        @Primary
        public CloudMessagingService mockCloudMessagingService() {
            return Mockito.mock(CloudMessagingService.class);
        }
    }
}
