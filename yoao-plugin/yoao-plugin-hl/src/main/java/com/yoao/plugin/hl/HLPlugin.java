package com.yoao.plugin.hl;

import com.yoao.plugin.api.PluginContext;
import com.yoao.plugin.api.YoaoPlugin;

public class HLPlugin implements YoaoPlugin {

    @Override
    public String getId() {
        return "product";
    }

    @Override
    public void start(PluginContext context) {
        // customer plugin lifecycle hook
    }
}
