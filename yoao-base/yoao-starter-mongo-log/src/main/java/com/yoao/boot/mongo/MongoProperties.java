package com.yoao.boot.mongo;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mongo配置属性。
 */
@Data
@ConfigurationProperties(prefix = "app.mongo")
public class MongoProperties {

    /**
     * 。
     */
    private boolean enabled = true;
    /**
     * 审计集合。
     */
    private String auditCollection = "operation_logs";

    /**
     * 足迹集合。
     */
    private String footprintCollection = "footprints";

    private String thirdPartyCallBackLogCollection = "third_party_call_back_log";

}

