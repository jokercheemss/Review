package com.hmdp.controller;

import cn.hutool.core.bean.BeanUtil;
import com.hmdp.dto.Result;
import com.hmdp.service.IShopTypeService;
import com.hmdp.vo.ShopTypeVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/shop-type")
public class ShopTypeController {
    @Resource
    private IShopTypeService typeService;

    @GetMapping("list")
    public Result queryTypeList() {
        List<ShopTypeVO> voList = typeService.queryTypeList().stream()
                .map(type -> BeanUtil.copyProperties(type, ShopTypeVO.class))
                .collect(Collectors.toList());
        return Result.ok(voList);
    }
}