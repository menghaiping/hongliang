package com.yoao.plugin.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yoao.boot.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("sys_user_post")
@EqualsAndHashCode(callSuper = true)
public class SystemUserPost extends BaseEntity {

    @TableField("user_id")
    private Long userId;

    @TableField("post_id")
    private Long postId;
}