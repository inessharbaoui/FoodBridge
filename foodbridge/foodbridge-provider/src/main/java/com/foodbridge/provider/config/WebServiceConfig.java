package com.foodbridge.provider.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.*;

@EnableWs
@Configuration
public class WebServiceConfig {
    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> foodBridgeServlet(ApplicationContext context) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);
        ServletRegistrationBean<MessageDispatcherServlet> bean = new ServletRegistrationBean<>(servlet, "/ws/*");
        bean.setName("foodBridgeSoap");
        return bean;
    }

    @Bean
    public XsdSchema schema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/foodbridge.xsd"));
    }

    // Published at /ws/foodbridge.wsdl (the bean name gives the file name)
    @Bean(name = "foodbridge")
    public DefaultWsdl11Definition wsdl(XsdSchema schema) {
        DefaultWsdl11Definition definition = new DefaultWsdl11Definition();
        definition.setPortTypeName("FoodBridgePort");
        definition.setLocationUri("/ws");
        definition.setTargetNamespace("http://foodbridge.com/soap");
        definition.setSchema(schema);
        return definition;
    }
}
