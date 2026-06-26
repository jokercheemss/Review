package com.hmdp.controller;

import cn.hutool.core.bean.BeanUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.Voucher;
import com.hmdp.service.IVoucherService;
import com.hmdp.vo.VoucherVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/voucher")
public class VoucherController {

    @Resource
    private IVoucherService voucherService;

    @PostMapping
    public Result addVoucher(@RequestBody Voucher voucher) {
        voucherService.save(voucher);
        return Result.ok(voucher.getId());
    }

    @PostMapping("seckill")
    public Result addSeckillVoucher(@RequestBody Voucher voucher) {
        voucherService.addSeckillVoucher(voucher);
        return Result.ok(voucher.getId());
    }

    @GetMapping("/list/{shopId}")
    public Result queryVoucherOfShop(@PathVariable("shopId") Long shopId) {
        Result result = voucherService.queryVoucherOfShop(shopId);
        if (result.getSuccess() && result.getData() instanceof List) {
            @SuppressWarnings("unchecked")
            List<Voucher> vouchers = (List<Voucher>) result.getData();
            List<VoucherVO> voList = vouchers.stream()
                    .map(v -> BeanUtil.copyProperties(v, VoucherVO.class))
                    .collect(Collectors.toList());
            result.setData(voList);
        }
        return result;
    }
}