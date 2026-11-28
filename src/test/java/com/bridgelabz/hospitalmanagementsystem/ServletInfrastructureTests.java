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
        assertNotNull(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class));
    }

    @Test
    void installsTheHandlerAdapter() throws Exception {
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).supports(context.getBean(RequestMappingHandlerMapping.class).getHandlerMethods().values().iterator().next()));
    }

    @Test
    void canWritePlainTextResponses() throws Exception {
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter instanceof StringHttpMessageConverter && converter.canWrite(String.class, MediaType.TEXT_PLAIN)));
    }

    @Test
    void canWriteJsonResponses() throws Exception {
        assertTrue(context.getBean(RequestMappingHandlerAdapter.class).getMessageConverters().stream().anyMatch(converter -> converter.canWrite(java.util.Map.class, MediaType.APPLICATION_JSON)));
    }

    @Test
    void registersDefaultMvcExceptionResolver() throws Exception {
        var resolver = (org.springframework.web.servlet.handler.HandlerExceptionResolverComposite) context.getBean("handlerExceptionResolver");
        assertTrue(resolver.getExceptionResolvers().stream().anyMatch(DefaultHandlerExceptionResolver.class::isInstance));
    }
}
