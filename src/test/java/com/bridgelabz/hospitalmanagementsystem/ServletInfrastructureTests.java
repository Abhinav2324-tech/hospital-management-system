/*
 * Checks that the web context supplies the servlet infrastructure the API
 * expects.
 */
package com.bridgelabz.hospitalmanagementsystem;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.servlet.mvc.support.DefaultHandlerExceptionResolver;

@SpringBootTest
@ActiveProfiles("test")
class ServletInfrastructureTests {

    @Autowired
    WebApplicationContext context;

    @Test
    void configuresAnnotatedRequestMapping() throws Exception {
        // Exercise configures annotated request mapping and check the expected outcome.
        assertNotNull(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class));
    }

    @Test
    void installsTheHandlerAdapter() throws Exception {
        // Exercise installs the handler adapter and check the expected outcome.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).supports(context.getBean(RequestMappingHandlerMapping.class).getHandlerMethods().values().iterator().next()));
    }

    @Test
    void canWritePlainTextResponses() throws Exception {
        // Exercise can write plain text responses and check the expected outcome.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter instanceof StringHttpMessageConverter && converter.canWrite(String.class, MediaType.TEXT_PLAIN)));
    }

    @Test
    void canWriteJsonResponses() throws Exception {
        // Exercise can write JSON responses and check the expected outcome.
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter.canWrite(java.util.Map.class, MediaType.APPLICATION_JSON)));
    }

    @Test
    void registersDefaultMvcExceptionResolver() throws Exception {
        // Exercise registers default MVC exception resolver and check the expected outcome.
        var resolver = (org.springframework.web.servlet.handler.HandlerExceptionResolverComposite) context.getBean("handlerExceptionResolver");
        assertTrue(resolver.getExceptionResolvers().stream().anyMatch(DefaultHandlerExceptionResolver.class::isInstance));
    }
}
