package com.llj.stripe.app.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("t_merchant")
public class Merchant implements Serializable {
    @TableId(type= IdType.INPUT)
    private String id;

    @TableField
    private String merchantName;

    // stripe商户账号ID
    @TableField
    private String merchantAccountId;

    @TableField
    private Long balance;

    @TableField
    private String country;

    @TableField
    private String currency;

    // 邮箱
    @TableField
    private String email;


}
