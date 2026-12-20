package cl.duoc.ticket_bff;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRabbit
@SpringBootApplication
public class TicketBffApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketBffApplication.class, args);
    }

}