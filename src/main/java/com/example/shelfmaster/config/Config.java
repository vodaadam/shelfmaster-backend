package com.example.shelfmaster.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Config {
//    @Value("${payment-gateway}")
//    private String paymentGateway;
//
//    @Value("${notification-service}")
//    private String notificationService;
//
//
//    @Bean
//    public PaymentService stripe() {
//        return new StripePaymentService();
//    }
//
//    @Bean
//    public PaymentService paypal() {
//        return new PayPalPaymentService();
//    }
//
//    @Bean
//    public NotificationService email() {
//        return new EmailNotificationService();
//    }
//
//    @Bean
//    public NotificationService sms() {
//        return new SMSNotificationService();
//    }
//
//    @Bean
//    public NotificationManager notificationService() {
//        if (notificationService.equals("email"))
//            return new NotificationManager(email());
//        return new NotificationManager(sms());
//    }

//    @Bean
//    public OrderService orderService() {
//        if (paymentGateway.compareTo("stripe") == 0)
//            return new OrderService(stripe());
//        return new OrderService(paypal());
//    }

//    @Bean
//    public UserService userService() {
//        if (notificationService.equals("email"))
//            return new UserService(new InMemoryUserRepository(), email());
//        return new UserService(new InMemoryUserRepository(), sms());
//    }
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
                .setSkipNullEnabled(true);
        return modelMapper;
    }
}
