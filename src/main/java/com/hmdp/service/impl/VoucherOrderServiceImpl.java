package com.hmdp.service.impl;

import com.hmdp.constant.MqConstants;
import com.hmdp.constant.SeckillConstants;
import com.hmdp.dto.Result;
import com.hmdp.dto.SeckillOrderMessage;
import com.hmdp.entity.VoucherOrder;
import com.hmdp.mapper.VoucherOrderMapper;
import com.hmdp.service.IVoucherOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.RedisIdWorker;
import com.hmdp.utils.UserHolder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements IVoucherOrderService {

    @Autowired
    private RedisIdWorker redisIdWorker;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private static final RedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = RedisScript.of(new ClassPathResource("seckill.lua"), Long.class);
    }

    @Override
    public Result seckillVoucher(Long voucherId) {
        Long userId = UserHolder.getUser().getId();
        // 1. 执行lua脚本，校验库存 + 一人一单
        Long result = stringRedisTemplate.execute(
                SECKILL_SCRIPT,
                Collections.emptyList(),
                voucherId.toString(), userId.toString()
        );
        // 2. 判断脚本返回结果
        int r = result.intValue();
        if (r != 0) {
            return Result.fail(r == 1 ? "库存不足" : "不能重复下单");
        }
        // 3. 生成全局订单ID，投递到RabbitMQ异步创建订单
        long orderId = redisIdWorker.nextId(SeckillConstants.ORDER_KEY_PREFIX);
        SeckillOrderMessage message = new SeckillOrderMessage();
        message.setVoucherId(voucherId);
        message.setUserId(userId);
        message.setOrderId(orderId);
        //mq发送给交换机然后路由到队列
        rabbitTemplate.convertAndSend(
                MqConstants.SECKILL_ORDER_EXCHANGE,
                MqConstants.SECKILL_ORDER_ROUTING_KEY,
                message
        );
        return Result.ok(orderId);
    }
}