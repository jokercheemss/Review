package com.hmdp.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.dto.Result;
import com.hmdp.entity.Shop;
import com.hmdp.service.IShopService;
import com.hmdp.constant.SystemConstants;
import com.hmdp.vo.ShopVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/shop")
public class ShopController {

    @Resource
    public IShopService shopService;

    @GetMapping("/{id}")
    public Result queryShopById(@PathVariable("id") Long id) {
        Result result = shopService.queryById(id);
        if (result.getSuccess() && result.getData() instanceof Shop) {
            Shop shop = (Shop) result.getData();
            result.setData(BeanUtil.copyProperties(shop, ShopVO.class));
        }
        return result;
    }

    @PostMapping
    public Result saveShop(@RequestBody Shop shop) {
        shopService.save(shop);
        return Result.ok(shop.getId());
    }

    @PutMapping
    public Result updateShop(@RequestBody Shop shop) {
        shopService.updateById(shop);
        return Result.ok();
    }

    @GetMapping("/of/type")
    public Result queryShopByType(
            @RequestParam("typeId") Integer typeId,
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "sortBy", required = false) String sortBy,
            @RequestParam(value = "x", required = false) Double x,
            @RequestParam(value = "y", required = false) Double y) {
        Page<Shop> page;
        if ("comments".equals(sortBy)) {
            page = shopService.query().eq("type_id", typeId)
                    .orderByDesc("comments")
                    .page(new Page<>(current, SystemConstants.DEFAULT_PAGE_SIZE));
        } else if ("score".equals(sortBy)) {
            page = shopService.query().eq("type_id", typeId)
                    .orderByDesc("score")
                    .page(new Page<>(current, SystemConstants.DEFAULT_PAGE_SIZE));
        } else {
            page = shopService.query().eq("type_id", typeId)
                    .page(new Page<>(current, SystemConstants.DEFAULT_PAGE_SIZE));
        }
        List<ShopVO> voList = page.getRecords().stream()
                .map(shop -> BeanUtil.copyProperties(shop, ShopVO.class))
                .collect(Collectors.toList());
        return Result.ok(voList);
    }

    @GetMapping("/of/name")
    public Result queryShopByName(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "current", defaultValue = "1") Integer current
    ) {
        Page<Shop> page = shopService.query()
                .like(StrUtil.isNotBlank(name), "name", name)
                .page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        List<ShopVO> voList = page.getRecords().stream()
                .map(shop -> BeanUtil.copyProperties(shop, ShopVO.class))
                .collect(Collectors.toList());
        return Result.ok(voList);
    }
}