package com.llj.stripe.app.service;

import com.baomidou.mybatisplus.spring.repository.CrudRepository;
import com.llj.stripe.app.dto.Merchant;
import com.llj.stripe.app.mapper.MerchantMapper;
import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.v2.core.Account;
import com.stripe.param.v2.core.AccountCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@Service
@Slf4j
@Transactional(rollbackFor = Exception.class)
public class MerchantService extends CrudRepository<MerchantMapper, Merchant> {
    @Autowired
    private StripeClient stripeClient;

    /**
     * 创建 Connect 子账户 (Express 类型，适合平台管理)
     *
     * @return
     */
    public Account create(@RequestBody Merchant merchant) throws StripeException {
        merchant.setId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 32));
        log.info("start to create connect account, merchant={}", merchant);
        // 构建 v2 账户创建参数
        AccountCreateParams params = AccountCreateParams.builder()
                .setContactEmail(merchant.getEmail())
                .setDisplayName(merchant.getMerchantName())
                .setIdentity(AccountCreateParams.Identity.builder()
                        .setCountry(merchant.getCountry()) // 根据商户实际国家调整
                        .setEntityType(AccountCreateParams.Identity.EntityType.COMPANY)
                        .build())
                .setConfiguration(AccountCreateParams.Configuration.builder()
                        .setMerchant(AccountCreateParams.Configuration.Merchant.builder()
                                .setCapabilities(AccountCreateParams.Configuration.Merchant.Capabilities.builder()
                                        .setCardPayments(AccountCreateParams.Configuration.Merchant.Capabilities.CardPayments.builder()
                                                .setRequested(true)
                                                .build()
                                        )
                                        .build()
                                )
                                .build()
                        )
                        .build()
                ).setDefaults(AccountCreateParams.Defaults.builder()
                        .setResponsibilities(AccountCreateParams.Defaults.Responsibilities.builder()
                                .setFeesCollector(AccountCreateParams.Defaults.Responsibilities.FeesCollector.STRIPE)
                                .setLossesCollector(AccountCreateParams.Defaults.Responsibilities.LossesCollector.STRIPE)
                                .build())
                        .build())
                .setDashboard(AccountCreateParams.Dashboard.EXPRESS)    // Dashboard 类型可选 FULL 或 EXPRESS，根据你的业务场景选择
                .build();
        var act = stripeClient.v2().core().accounts().create(params);
        merchant.setMerchantAccountId(act.getId());
        this.save(merchant);
        log.info("success to create connect account, stripe account={}", act);
        return act;
    }
}
