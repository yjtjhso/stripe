package com.llj.stripe.app.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("t_customer")
public class Customer implements Serializable {
    @TableId
    private String id;

    @TableField
    private String name;

    @TableField
    private String email;

    @TableField
    private String custId;
}
