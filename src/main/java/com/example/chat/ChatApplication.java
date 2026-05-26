package com.example.chat;

import java.util.Scanner;
import java.util.UUID;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
//для тестов одно тут запускаем дургой в cmd
//cd C:\Users\Кадыров Алексей\Desktop\chat
//mvn spring-boot:run
@SpringBootApplication
public class ChatApplication implements CommandLineRunner {

    private final RabbitTemplate rabbitTemplate;

    public ChatApplication(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Bean
    public FanoutExchange chatExchange() {
        return new FanoutExchange("chat.exchange");
    }

    @Bean
    public Queue myQueue() {
        return new Queue("chat.client." + UUID.randomUUID().toString(), false, true, true);
    }

    @Bean
    public Binding binding(Queue myQueue, FanoutExchange chatExchange) {
        return BindingBuilder.bind(myQueue).to(chatExchange);
    }

    @RabbitListener(queues = "#{myQueue.name}")
    public void receive(String message) {
        System.out.println("\n" + message);
        System.out.print("> ");
    }

    @Override
    public void run(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("> ");

        while (scanner.hasNextLine()) {
            String msg = scanner.nextLine();
            if (msg.length() > 0) {
                rabbitTemplate.convertAndSend("chat.exchange", "", msg);
            }
            System.out.print("> ");
        }
        scanner.close();
    }

    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
    }
}