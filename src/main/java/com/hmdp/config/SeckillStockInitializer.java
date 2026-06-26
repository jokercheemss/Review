package com.hmdp.config;

import com.hmdp.constant.SeckillConstants;
import com.hmdp.entity.SeckillVoucher;
import com.hmdp.service.ISeckillVoucherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 项目启动时同步秒杀库存到 Redis
 */
@Component
public class SeckillStockInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeckillStockInitializer.class);

    @Autowired
    private ISeckillVoucherService seckillVoucherService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void run(String... args) {
        List<SeckillVoucher> list = seckillVoucherService.list();
        for (SeckillVoucher sv : list) {
            String key = SeckillConstants.STOCK_KEY + sv.getVoucherId();
            // 只在 Redis 中没有该 key 时才写入，避免覆盖运行时的库存
            Boolean exists = stringRedisTemplate.hasKey(key);
            if (Boolean.FALSE.equals(exists)) {
                stringRedisTemplate.opsForValue().set(key, sv.getStock().toString());
                log.info("初始化秒杀库存: key={}, stock={}", key, sv.getStock());
            } else {
                log.info("秒杀库存已存在跳过: key={}", key);
            }
        }
    }
}
