package com.yoao.plugin.system;

import com.yoao.plugin.api.PluginContext;
import com.yoao.plugin.api.YoaoPlugin;

public class SystemPlugin implements YoaoPlugin {

    @Override
    public String getId() {
        return "system";
    }

    @Override
    public void start(PluginContext context) {
        // 系统插件启动钩子，后续可扩展健康检查、缓存预热等逻辑。
    }
}