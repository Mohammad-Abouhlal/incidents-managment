package com.csv.csvimport.messaging;

import com.csv.csvimport.domain.Department;
import com.csv.csvimport.domain.MessageQueueDefinition;
import com.csv.csvimport.repository.DepartmentRepository;
import com.csv.csvimport.repository.MessageQueueRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.Connection;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionListener;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Hält die Queue-Definitionen in der Datenbank. Beim Start (und bei jeder neuen
 * Broker-Verbindung) werden fehlende Queues initialisiert und deklariert.
 */
@Component
public class QueueRegistry implements ConnectionListener {
    private static final Logger log = LoggerFactory.getLogger(QueueRegistry.class);

    private final MessageQueueRepository queues;
    private final DepartmentRepository departments;
    private final AmqpAdmin admin;
    private final ConnectionFactory connectionFactory;
    private final MessageConverter converter;
    private final IncidentNotificationListener listener;
    private SimpleMessageListenerContainer container;

    public QueueRegistry(MessageQueueRepository queues, DepartmentRepository departments, AmqpAdmin admin,
                         ConnectionFactory connectionFactory, MessageConverter converter,
                         IncidentNotificationListener listener) {
        this.queues = queues;
        this.departments = departments;
        this.admin = admin;
        this.connectionFactory = connectionFactory;
        this.converter = converter;
        this.listener = listener;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void start() {
        syncDepartmentsToDatabase();
        connectionFactory.addConnectionListener(this);
        container = new SimpleMessageListenerContainer(connectionFactory);
        container.setQueueNames(queues.findByActiveTrueOrderByDepartmentId().stream()
                .map(MessageQueueDefinition::getQueueName).toArray(String[]::new));
        container.setMissingQueuesFatal(false);
        container.setMessageListener(message -> listener.receive((IncidentEvent) converter.fromMessage(message)));
        try {
            declareAll();
        } catch (Exception e) {
            log.warn("RabbitMQ nicht erreichbar, Queues werden bei Verbindungsaufbau deklariert: {}", e.getMessage());
        }
        container.start();
    }

    /** Legt für jede aktive Abteilung ohne Queue einen DB-Eintrag an. */
    public synchronized void syncDepartmentsToDatabase() {
        for (Department department : departments.findAll()) {
            if (department.isActive() && !queues.existsByDepartmentId(department.getId())) {
                queues.save(new MessageQueueDefinition(RabbitIncidentConfig.queueName(department.getId()),
                        RabbitIncidentConfig.routingKey(department.getId()), department.getId()));
            }
        }
    }

    /** Stellt sicher, dass die Queue einer Abteilung existiert (DB und Broker). */
    public synchronized void ensureQueue(Long departmentId) {
        if (!queues.existsByDepartmentId(departmentId)) {
            queues.save(new MessageQueueDefinition(RabbitIncidentConfig.queueName(departmentId),
                    RabbitIncidentConfig.routingKey(departmentId), departmentId));
            if (container != null) container.addQueueNames(RabbitIncidentConfig.queueName(departmentId));
        }
        declare(queues.findByActiveTrueOrderByDepartmentId().stream()
                .filter(q -> q.getDepartmentId().equals(departmentId)).toList());
    }

    public synchronized void declareAll() {
        declare(queues.findByActiveTrueOrderByDepartmentId());
    }

    private void declare(List<MessageQueueDefinition> definitions) {
        TopicExchange exchange = new TopicExchange(RabbitIncidentConfig.EXCHANGE, true, false);
        admin.declareExchange(exchange);
        for (MessageQueueDefinition definition : definitions) {
            Queue queue = new Queue(definition.getQueueName(), true);
            admin.declareQueue(queue);
            Binding binding = BindingBuilder.bind(queue).to(exchange).with(definition.getRoutingKey());
            admin.declareBinding(binding);
        }
    }

    @Override
    public void onCreate(Connection connection) {
        try {
            declareAll();
        } catch (Exception e) {
            log.warn("Queue-Initialisierung nach Verbindungsaufbau fehlgeschlagen: {}", e.getMessage());
        }
    }
}

