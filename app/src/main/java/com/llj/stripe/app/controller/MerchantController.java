package com.llj.stripe.app.controller;

import com.llj.stripe.app.dto.Merchant;
import com.llj.stripe.app.service.MerchantService;
import com.stripe.exception.StripeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("merchant")
@Slf4j
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 创建 Connect 子账户 (Express 类型，适合平台管理)，返回 acct_ 开头 ID
     *
     * @return
     */
    @RequestMapping("create")
    public String create(@RequestBody Merchant merchant) throws StripeException {
        return merchantService.create(merchant).toJson();
    }
}
