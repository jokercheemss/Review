package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.Result;
import com.hmdp.entity.Shop;
import com.hmdp.mapper.ShopMapper;
import com.hmdp.service.IShopService;
import com.hmdp.constant.CacheConstants;
import com.hmdp.constant.SystemConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @PostConstruct
    public void loadShopGeoData() {
        List<Shop> shops = list();
        Map<Long, List<Shop>> grouped = shops.stream()
                .filter(s -> s.getX() != null && s.getY() != null)
                .collect(Collectors.groupingBy(Shop::getTypeId));
        grouped.forEach((typeId, shopList) -> {
            String key = CacheConstants.SHOP_GEO_KEY + typeId;
            stringRedisTemplate.delete(key);
            shopList.forEach(shop ->
                    stringRedisTemplate.opsForGeo().add(key, new Point(shop.getX(), shop.getY()), shop.getId().toString())
            );
        });
    }

    @Override
    public Result queryById(Long id) {
        String key = CacheConstants.SHOP_KEY + id;
        String shopJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(shopJson)) {
            return Result.ok(JSONUtil.toBean(shopJson, Shop.class));
        }
        Shop shop = getById(id);
        if (shop == null) {
            return Result.fail("店铺不存在！");
        }
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(shop),
                CacheConstants.SHOP_TTL, TimeUnit.MINUTES);
        return Result.ok(shop);
    }

    @Override
    public Result queryShopByType(Integer typeId, Integer current, Double x, Double y) {
        if (x == null || y == null) {
            Page<Shop> page = query().eq("type_id", typeId)
                    .page(new Page<>(current, SystemConstants.DEFAULT_PAGE_SIZE));
            return Result.ok(page.getRecords());
        }
        String key = CacheConstants.SHOP_GEO_KEY + typeId;
        int end = current * SystemConstants.DEFAULT_PAGE_SIZE;
        // Spring Data Redis 2.3 API: GEORADIUS
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = stringRedisTemplate.opsForGeo()
                .radius(key,
                        new org.springframework.data.geo.Circle(new Point(x, y), new Distance(5, Metrics.KILOMETERS)),
                        RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                                .includeDistance().sortAscending().limit(end));
        if (results == null || results.getContent().isEmpty()) {
            return Result.ok(Collections.emptyList());
        }
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> content = results.getContent();
        List<Long> ids = content.stream()
                .skip((current - 1) * SystemConstants.DEFAULT_PAGE_SIZE)
                .map(c -> Long.valueOf(c.getContent().getName()))
                .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Result.ok(Collections.emptyList());
        }
        List<Shop> shops = listByIds(ids);
        shops.forEach(shop ->
                content.stream()
                        .filter(c -> c.getContent().getName().equals(shop.getId().toString()))
                        .findFirst()
                        .ifPresent(c -> shop.setDistance(c.getDistance().getValue()))
        );
        return Result.ok(shops);
    }
}