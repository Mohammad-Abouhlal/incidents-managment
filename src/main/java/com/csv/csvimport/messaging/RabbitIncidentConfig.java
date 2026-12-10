package com.csv.csvimport.messaging;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitIncidentConfig {
    public static final String EXCHANGE = "incident.exchange";

    public static String queueName(long departmentId) {
        return "QUEUE_AB_" + departmentId;
    }

    public static String routingKey(long departmentId) {
        return "incident.department." + departmentId;
    }

    @Bean
    MessageConverter incidentMessageConverter() {
        return new JacksonJsonMessageConverter("com.csv.csvimport.messaging");
    }
}
