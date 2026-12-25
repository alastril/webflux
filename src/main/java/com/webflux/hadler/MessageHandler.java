package com.webflux.hadler;

import com.webflux.entity.Message;
import com.webflux.repository.mysql.MessageRepository;
import com.webflux.response.StandardResponse;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;


import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.web.reactive.function.server.ServerResponse.*;

@Component
@Profile("mysql")
public class MessageHandler {
    public static final Logger LOGGER = LogManager.getLogger(MessageHandler.class);
    @Autowired
    private MessageRepository messageRepository;

    public Mono<ServerResponse> getMessageById(ServerRequest serverRequest) {
        Mono<Message> messageMono = messageRepository.findById(Long.valueOf(serverRequest.pathVariable("id")));
        return messageMono.flatMap(m ->
                        ok().contentType(APPLICATION_JSON).bodyValue(m)).
                switchIfEmpty(notFound().build());
    }

    public Mono<ServerResponse> getMessages(ServerRequest serverRequest) {
        return messageRepository.
                findAll().
                collectList().
                flatMap(m ->
                        m.isEmpty() ? notFound().build() : ok().contentType(APPLICATION_JSON).bodyValue(m));

    }

    public Mono<ServerResponse> saveMessage(ServerRequest serverRequest) {

        return serverRequest.bodyToMono(Message.class).
                filter(message -> null == message.getId()).
                flatMap(message -> messageRepository.save(message)).
                flatMap(m -> ServerResponse.ok().bodyValue(m)).
                switchIfEmpty(ServerResponse.badRequest().
                        bodyValue(StandardResponse.builder().responseText("id must be null or use Update point!").build()));
    }

    public Mono<ServerResponse> updateMessage(ServerRequest serverRequest) {
        Mono<Message> requestBody = serverRequest.bodyToMono(Message.class);
        return requestBody.filter(message -> null != message.getId())
                .flatMap(message ->
                        messageRepository.findById(message.getId()).flatMap(messageFinded -> {
                                            messageFinded.setText(message.getText());
                                            return messageRepository.save(messageFinded);
                                        }
                                ).flatMap(updatedMess -> ServerResponse.ok().bodyValue(updatedMess))
                                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND)
                                        .bodyValue(StandardResponse.builder()
                                                .responseText("Message with id:" + message.getId() + " not found")
                                                .build())))
                .switchIfEmpty(
                        ServerResponse.badRequest().
                                bodyValue(StandardResponse.builder().responseText("id must be not a null").build()));
    }

    public Mono<ServerResponse> deleteMessage(ServerRequest serverRequest) {
        String pathVariableId = serverRequest.pathVariable("id");
        long id = NumberUtils.isDigits(pathVariableId) ? Long.parseLong(pathVariableId) : 0;
        if (id <= 0) {
            return ServerResponse.badRequest()
                    .bodyValue(StandardResponse.builder().responseText("id must be digit and greater than 0").build());
        }
        return messageRepository.findById(id)
                .flatMap(m -> messageRepository.delete(m).then(ServerResponse.ok().build()))
                .switchIfEmpty(ServerResponse.status(HttpStatus.NOT_FOUND).
                        bodyValue(StandardResponse.builder()
                                .responseText("Message with id:" + id + " not found").build()));
    }
}
