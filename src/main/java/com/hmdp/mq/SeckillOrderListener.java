package com.hmdp.mq;

import com.hmdp.constant.MqConstants;
import com.hmdp.dto.SeckillOrderMessage;
import com.hmdp.entity.SeckillVoucher;
import com.hmdp.entity.VoucherOrder;
import com.hmdp.mapper.VoucherOrderMapper;
import com.hmdp.service.ISeckillVoucherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SeckillOrderListener {

    private static final Logger log = LoggerFactory.getLogger(SeckillOrderListener.class);

    @Autowired
    private ISeckillVoucherService seckillVoucherService;

    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    @RabbitListener(queues = MqConstants.SECKILL_ORDER_QUEUE)
    public void handleSeckillOrder(SeckillOrderMessage message) {
        Long voucherId = message.getVoucherId();
        Long userId = message.getUserId();
        Long orderId = message.getOrderId();

        // 扣减库存
        SeckillVoucher voucher = seckillVoucherService.getById(voucherId);
        if (voucher == null || voucher.getStock() < 1) {
            log.error("库存不足: voucherId=" + voucherId);
            return;
        }
        seckillVoucherService.update()
                .setSql("stock = stock - 1")
                .eq("voucher_id", voucherId).gt("stock", 0)
                .update();

        // 创建订单
        VoucherOrder order = new VoucherOrder();
        order.setId(orderId);
        order.setUserId(userId);
        order.setVoucherId(voucherId);
        voucherOrderMapper.insert(order);
    }
}