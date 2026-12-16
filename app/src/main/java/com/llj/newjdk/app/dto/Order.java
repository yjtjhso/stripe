package com.llj.newjdk.app.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_order")
public class Order {
    @TableField("order_id")
    @TableId(type= IdType.INPUT)
    private String orderId;

    private long amount;

    private String currency;

    @TableField("customer_id")
    private String customerId;
}
