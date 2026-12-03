package com.staybits.gigmapapi.relatedevents.bdd;

import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.ConcertsContextFacade;
import com.staybits.gigmapapi.relatedevents.RelatedEventsServiceApplication;
import com.staybits.gigmapapi.relatedevents.application.internal.outboundservices.acl.UsersContextFacade;
import io.cucumber.spring.CucumberContextConfiguration;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

@CucumberContextConfiguration
@SpringBootTest(classes = RelatedEventsServiceApplication.class)
@AutoConfigureMockMvc
@Import(CucumberSpringConfiguration.RemoteServices.class)
public class CucumberSpringConfiguration {

    @TestConfiguration
    public static class RemoteServices {
        @Bean
        @Primary
        public UsersContextFacade mockUsersContextFacade() {
            return Mockito.mock(UsersContextFacade.class);
        }

        @Bean
        @Primary
        public ConcertsContextFacade mockConcertsContextFacade() {
            return Mockito.mock(ConcertsContextFacade.class);
        }
    }
}
