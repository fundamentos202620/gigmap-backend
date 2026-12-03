package com.staybits.gigmapapi.connections.bdd;

import com.staybits.gigmapapi.connections.ConnectionsServiceApplication;
import com.staybits.gigmapapi.connections.application.internal.outboundservices.acl.UsersContextFacade;
import io.cucumber.spring.CucumberContextConfiguration;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

@CucumberContextConfiguration
@SpringBootTest(classes = ConnectionsServiceApplication.class)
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
    }
}
