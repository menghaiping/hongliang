package com.yoao.boot.utils;


import com.yoao.boot.constant.GlobalConstant;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 *  <p> Description: 请求处理工具类</p>
 *
 * @author hz
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RequestUtil {

	/**
	 * Gets request.
	 *
	 * @return the request
	 */
	public static HttpServletRequest getRequest() {
		RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
		if(requestAttributes == null){
			return null;
		}
		return ((ServletRequestAttributes) requestAttributes).getRequest();
	}



	public static String getClientIP() {
		return getClientIP(getRequest());
	}

	public static String getClientIP(HttpServletRequest request) {
        String ip;
        ip = request.getHeader(GlobalConstant.X_FORWARDED_FOR);
        if (ip == null || ip.length() == 0) {
            ip = request.getHeader(GlobalConstant.HTTP_X_FORWARDED_FOR);
            if (ip == null || ip.length() == 0) {
                ip = request.getHeader(GlobalConstant.REMOTE_ADDR);
                if (ip == null || ip.length() == 0) {
                    ip = request.getRemoteAddr();
                }
            }
        }
        return ip;
    }

	public static String[] getClientIPs() {
		String ips = getClientIP(getRequest());
		if (StringUtils.isNotEmpty(ips)) {
			return ips.split(GlobalConstant.Symbol.COMMA);
		}
		return new String[]{};
	}
	
	public static String getIPAddress(HttpServletRequest request) {
	    String ip = null;
	    String ipAddresses = request.getHeader("X-Forwarded-For");

	    if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
	        ipAddresses = request.getHeader("Proxy-Client-IP");
	    }

	    if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
	        ipAddresses = request.getHeader("WL-Proxy-Client-IP");
	    }

	    if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
	        ipAddresses = request.getHeader("HTTP_CLIENT_IP");
	    }

	    if (ipAddresses == null || ipAddresses.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
	        ipAddresses = request.getHeader("X-Real-IP");
	    }

	    if (ipAddresses != null && ipAddresses.length() != 0) {
	        ip = ipAddresses.split(",")[0];
	    }

	    if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ipAddresses)) {
	        ip = request.getRemoteAddr();
	    }
	    return ip;
	}

}
