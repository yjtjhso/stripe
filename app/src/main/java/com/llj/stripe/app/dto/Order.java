package com.llj.stripe.app.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_order")
public class Order {
    @TableId(type= IdType.INPUT)
    private String id;

    @TableField
    private long amount;

    @TableField
    private String currency;

    @TableField("customer_id")
    private String customerId;
}
