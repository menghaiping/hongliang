package com.yoao.plugin.customer;

import com.yoao.plugin.api.PluginContext;
import com.yoao.plugin.api.YoaoPlugin;

public class CustomerPlugin implements YoaoPlugin {

    @Override
    public String getId() {
        return "customer";
    }

    @Override
    public void start(PluginContext context) {
        // customer plugin lifecycle hook
    }
}
