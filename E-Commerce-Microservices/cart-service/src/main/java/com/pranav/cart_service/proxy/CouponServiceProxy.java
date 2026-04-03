package com.pranav.cart_service.proxy;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.pranav.cart_service.dto.Coupon;


@FeignClient(name = "coupon-service", path = "/api/coupons")
public interface CouponServiceProxy {

    @GetMapping("/{id}")
    Coupon getCouponById(@PathVariable("id") Long id);

    @GetMapping("/coupon-code/{code}")
    Coupon getCouponByCode(@PathVariable("code") String code);
}