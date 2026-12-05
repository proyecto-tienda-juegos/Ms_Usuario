package com.tienda.usuario.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class UsuarioEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(UsuarioEventPublisher.class);

    private final SqsClient sqs;
    private final ObjectMapper mapper;
    private final String queueUrl;

    public UsuarioEventPublisher(SqsClient sqs,
                                 ObjectMapper mapper,
                                 @Value("${aws.sqs.queue-url:}") String queueUrl) {
        this.sqs = sqs;
        this.mapper = mapper;
        this.queueUrl = queueUrl;
    }

    public void publicarUsuarioCreado(Long id, String email, String nombre) {
        if (queueUrl == null || queueUrl.isBlank()) {
            log.warn("aws.sqs.queue-url vacio: no se publica el evento del usuario {}", id);
            return;
        }
        try {
            Map<String, Object> evento = new LinkedHashMap<>();
            evento.put("evento", "USUARIO_CREADO");
            evento.put("id", id);
            evento.put("email", email);
            evento.put("nombre", nombre);

            sqs.sendMessage(SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(mapper.writeValueAsString(evento))
                    .build());
            log.info("Evento USUARIO_CREADO publicado en SQS (usuario {})", id);
        } catch (Exception e) {
            log.error("No se pudo publicar el evento del usuario {}: {}", id, e.getMessage());
        }
    }
}