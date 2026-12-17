package com.llj.stripe.app.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("t_order")
public class Order implements Serializable {
    @TableId(type= IdType.INPUT)
    private String id;

    @TableField
    private String orderId;

    @TableField
    private long amount;

    @TableField
    private String currency;

    @TableField
    private String customerId;

    @TableField
    private String merchantAccountId;

    @TableField
    private long feeAmount;
}
