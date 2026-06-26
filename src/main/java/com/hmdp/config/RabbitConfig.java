package com.hmdp.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    
    
    

    /** 秒杀订单队列 */
    @Bean
    public Queue seckillOrderQueue() {
        return QueueBuilder.durable(com.hmdp.constant.MqConstants.SECKILL_ORDER_QUEUE).build();
    }

    /** 秒杀订单交换机 */
    @Bean
    public DirectExchange seckillOrderExchange() {
        return new DirectExchange(com.hmdp.constant.MqConstants.SECKILL_ORDER_EXCHANGE);
    }

    /** 绑定队列到交换机 */
    @Bean
    public Binding bindSeckillOrder() {
        return BindingBuilder.bind(seckillOrderQueue())
                .to(seckillOrderExchange())
                .with(com.hmdp.constant.MqConstants.SECKILL_ORDER_ROUTING_KEY);
    }

    /** JSON消息转换器 */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}