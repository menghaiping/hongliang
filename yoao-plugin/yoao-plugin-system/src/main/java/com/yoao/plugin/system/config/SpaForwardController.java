package com.yoao.plugin.system.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * spaforward控制器。
 */
@Controller
public class SpaForwardController {

    @GetMapping({
        "/login",
        "/dashboard",
        "/profile",
        "/websocket",
        "/system/monitor",
        "/system",
        "/system/**"
    })
    /**
     * 处理数据。
     */
    public String forward() {
        return "forward:/index.html";
    }
}
