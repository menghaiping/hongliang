package com.yoao.boot.config;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.util.StreamUtils;

/**
 * cached消息体httpservlet请求对象。
 */
public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

    /**
     * cached消息体。
     */
    private final byte[] cachedBody;

    public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
        super(request);
        this.cachedBody = StreamUtils.copyToByteArray(request.getInputStream());
    }

    /**
     * 获取cached消息体asstring。
     */
    public String getCachedBodyAsString() {
        return new String(cachedBody, StandardCharsets.UTF_8);
    }

    /**
     * 获取inputstream。
     */
    @Override
    public ServletInputStream getInputStream() {
        /**
         * inputstream。
         */
        ByteArrayInputStream inputStream = new ByteArrayInputStream(cachedBody);
        return new ServletInputStream() {
            /**
             * 处理finished。
             */
            @Override
            public boolean isFinished() {
                return inputStream.available() == 0;
            }

            /**
             * 处理ready。
             */
            @Override
            public boolean isReady() {
                /**
                 * true。
                 */
                return true;
            }

            /**
             * 设置读取listener。
             */
            @Override
            public void setReadListener(ReadListener readListener) {
            }

            /**
             * 处理数据。
             */
            @Override
            public int read() {
                return inputStream.read();
            }
        };
    }

    /**
     * 获取reader。
     */
    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
    }
}
