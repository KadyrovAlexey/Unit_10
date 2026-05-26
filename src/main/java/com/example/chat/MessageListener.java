package com.example.chat;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class MessageListener {

    @RabbitListener(queues = "#{myQueue.name}")
    public void receive(String message) {
        System.out.println("\n" + message);
        System.out.print("> ");
    }
}