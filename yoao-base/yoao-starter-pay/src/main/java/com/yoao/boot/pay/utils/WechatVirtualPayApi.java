package com.yoao.boot.pay.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yoao.boot.pay.constanst.PaymentConstant;
import com.yoao.boot.pay.entity.PaymentConfigEntity;
import com.yoao.boot.pay.request.PaymentResponseEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 微信小程序虚拟支付(米大师xpay)工具类
 * </p>
 * <p>
 * t_payment_config 字段映射约定:<br>
 * app_id     -> 小程序appId<br>
 * app_key    -> 现网AppKey(小程序后台-虚拟支付-基本配置)<br>
 * gw_url     -> 保留不用,接口地址固定为 https://api.weixin.qq.com/xpay/*<br>
 * extend_params(JSON) -> {"offerId":"支付应用ID","sandboxAppKey":"沙箱AppKey","env":0,"mode":"short_series_goods"}
 * </p>
 * <p>
 * 签名规则(官方):<br>
 * 前端拉起支付: paySig     = hex(HMAC-SHA256(appKey, "requestVirtualPayment" + "&" + signData))<br>
 * &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;signature  = hex(HMAC-SHA256(session_key, signData))<br>
 * 服务端API:   pay_sig    = hex(HMAC-SHA256(appKey, uri + "&" + post_body)), uri为接口实际路径如 /xpay/query_order
 * </p>
 *
 * @author oy
 * @since 2026/8/31
 */
@Slf4j
public class WechatVirtualPayApi {

	private final PaymentConfigEntity paymentConfigEntity;
	/** extend_params 解析后的扩展配置 */
	private final JSONObject extendJson;

	public WechatVirtualPayApi(PaymentConfigEntity paymentConfigEntity) {
		this.paymentConfigEntity = paymentConfigEntity;
		JSONObject json = null;
		if (StringUtils.isNotBlank(paymentConfigEntity.getExtendParams())) {
			json = JSONObject.parseObject(paymentConfigEntity.getExtendParams());
		}
		this.extendJson = Objects.nonNull(json) ? json : new JSONObject();
	}

	/**
	 * 支付应用ID(offerId),小程序后台-虚拟支付-基本配置
	 */
	public String getOfferId() {
		return extendJson.getString("offerId");
	}

	/**
	 * 环境:0-正式 1-沙箱
	 */
	public int getEnv() {
		Integer env = extendJson.getInteger("env");
		return Objects.nonNull(env) ? env : 0;
	}

	/**
	 * 支付模式:short_series_goods(道具直购,默认) / short_series_coin(代币充值)
	 */
	public String getMode() {
		String mode = extendJson.getString("mode");
		return StringUtils.isNotBlank(mode) ? mode : PaymentConstant.VP_MODE_GOODS;
	}

	/**
	 * 当前环境对应的AppKey:沙箱用sandboxAppKey,现网用app_key
	 */
	public String getAppKey() {
		return getEnv() == 1 ? extendJson.getString("sandboxAppKey") : paymentConfigEntity.getAppKey();
	}

	/**
	 * <p>
	 * 组装前端拉起支付所需的四要素(mode/signData/paySig/signature)
	 * </p>
	 * <p>
	 * signData必须与参与签名的字符串逐字一致,采用LinkedHashMap保证字段顺序稳定
	 * </p>
	 *
	 * @param orderNo    业务订单号(outTradeNo,8-32位,只能使用一次)
	 * @param totalFee   支付金额,单位:分(必须与后台道具配置的价格一致)
	 * @param openId     用户openid
	 * @param sessionKey 用户会话密钥(签名后失效需重新wx.login)
	 * @param productId  道具ID,道具直购模式必填
	 * @param attach     商户透传数据,发货通知原样返回
	 */
	public PaymentResponseEntity buildPayParams(String orderNo, Integer totalFee, String openId,
												String sessionKey, String productId, String attach) {
		Map<String, Object> signMap = new LinkedHashMap<>(16);
		signMap.put("offerId", getOfferId());
		signMap.put("buyQuantity", 1);
		signMap.put("env", getEnv());
		signMap.put("currencyType", "CNY");
		if (PaymentConstant.VP_MODE_GOODS.equals(getMode())) {
			signMap.put("productId", productId);
			signMap.put("goodsPrice", totalFee);
		}
		signMap.put("outTradeNo", orderNo);
		signMap.put("attach", StringUtils.defaultString(attach));
		String signData = JSON.toJSONString(signMap);

		String paySig = hmacSha256Hex(getAppKey(), PaymentConstant.VP_REQUEST_URI + "&" + signData);
		String signature = hmacSha256Hex(sessionKey, signData);

		JSONObject returnParams = new JSONObject(true);
		returnParams.put("mode", getMode());
		returnParams.put("signData", signData);
		returnParams.put("paySig", paySig);
		returnParams.put("signature", signature);
		//记录openid,退款时虚拟支付API需要该参数
		returnParams.put("openid", openId);

		PaymentResponseEntity paymentResponseEntity = new PaymentResponseEntity();
		paymentResponseEntity.setReturnParams(returnParams.toJSONString());
		paymentResponseEntity.setRequestParams(signData);
		paymentResponseEntity.setResponseParams(returnParams);
		paymentResponseEntity.setResultCode(PaymentConstant.STATUS_PAY_SUCCESS);
		paymentResponseEntity.setReturnMsg("虚拟支付参数构建成功");
		return paymentResponseEntity;
	}

	/**
	 * 查询现金订单(道具直购单)状态,回调验签兜底及前端轮询使用
	 *
	 * @param accessToken 服务端access_token
	 * @param openId      用户openid
	 * @param orderId     商户订单号(outTradeNo)
	 * @return {errcode, errmsg, order:{...}},errcode=0且order非空表示查询成功
	 */
	public JSONObject queryOrder(String accessToken, String openId, String orderId) {
		JSONObject body = new JSONObject(true);
		body.put("openid", openId);
		body.put("env", getEnv());
		body.put("order_id", orderId);
		return postXpayApi(PaymentConstant.VP_QUERY_ORDER_URL, "/xpay/query_order", accessToken, body);
	}

	/**
	 * 启动退款任务,可对支付时间365天以内的订单发起退款
	 * <p>注意:仅安卓/现网现金单支持商户侧退款,iOS走苹果渠道;退款为异步任务,
	 * 启动成功后需通过query_order查询退款状态或等待退款回调确认最终结果</p>
	 *
	 * @param accessToken 服务端access_token
	 * @param openId      用户openid
	 * @param orderId     商户订单号(outTradeNo)
	 * @param refundId    商户退款单号
	 * @param refundFee   退款金额,单位:分
	 * @return {errcode, errmsg, ...},errcode=0表示退款任务启动成功
	 */
	public JSONObject refundOrder(String accessToken, String openId, String orderId, String refundId, Integer refundFee) {
		JSONObject body = new JSONObject(true);
		body.put("openid", openId);
		body.put("env", getEnv());
		body.put("order_id", orderId);
		body.put("refund_id", refundId);
		body.put("refund_fee", refundFee);
		return postXpayApi(PaymentConstant.VP_REFUND_ORDER_URL, "/xpay/refund_order", accessToken, body);
	}

	/**
	 * 通知微信该订单已发货完成(仅现金单)
	 * <p>正常情况下应通过xpay_goods_deliver_notify消息推送通知开发者发货,
	 * 此接口仅在异常推送失败时手动调用,将单改成已发货状态;
	 * 调用成功后需通过query_order查单确认为order.status=4(已发货)</p>
	 *
	 * @param accessToken 服务端access_token
	 * @param orderId     下单时的业务单号(outTradeNo,与wxOrderId二选一)
	 * @param wxOrderId   微信内部单号(与orderId二选一,优先使用orderId)
	 * @return {errcode, errmsg},errcode=0表示通知成功
	 */
	public JSONObject notifyProvideGoods(String accessToken, String orderId, String wxOrderId) {
		JSONObject body = new JSONObject(true);
		body.put("env", getEnv());
		if (StringUtils.isNotBlank(orderId)) {
			body.put("order_id", orderId);
		} else if (StringUtils.isNotBlank(wxOrderId)) {
			body.put("wx_order_id", wxOrderId);
		}
		return postXpayApi(PaymentConstant.VP_NOTIFY_PROVIDE_GOODS_URL, "/xpay/notify_provide_goods", accessToken, body);
	}

	/**
	 * 调用xpay服务端API,统一POST JSON + access_token + pay_sig
	 * <p>注意:微信xpay返回的Content-Type不带charset,若按默认ISO-8859-1解码会导致中文乱码,
	 * 因此请求/响应均显式指定UTF-8;请求体编码必须与pay_sig签名字节一致(UTF-8)。
	 * 使用JDK HttpURLConnection实现,不依赖外部httpclient(公司私服裁剪版缺entity/util包)</p>
	 */
	private JSONObject postXpayApi(String url, String uri, String accessToken, JSONObject body) {
		String bodyStr = body.toJSONString();
		String paySig = hmacSha256Hex(getAppKey(), uri + "&" + bodyStr);
		String requestUrl = url + "?access_token=" + accessToken + "&pay_sig=" + paySig;
		log.info("虚拟支付请求,uri:{},body:{},url:{}", uri, bodyStr, requestUrl);
		String resp = null;
		HttpURLConnection conn = null;
		try {
			conn = (HttpURLConnection) new URL(requestUrl).openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setConnectTimeout(10000);
			conn.setReadTimeout(30000);
			conn.setDoOutput(true);
			try (OutputStream os = conn.getOutputStream()) {
				os.write(bodyStr.getBytes(StandardCharsets.UTF_8));
			}
			int code = conn.getResponseCode();
			InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
			if (is != null) {
				try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
					StringBuilder sb = new StringBuilder();
					String line;
					while ((line = reader.readLine()) != null) {
						sb.append(line);
					}
					resp = sb.toString();
				}
			}
		} catch (Exception e) {
			log.error("虚拟支付请求异常,uri:{},httpCode:{}", uri, conn != null ? safeGetCode(conn) : -1, e);
			return null;
		} finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
		log.info("虚拟支付返回,uri:{},resp:{}", uri, resp);
		if (StringUtils.isBlank(resp)) {
			return null;
		}
		return JSONObject.parseObject(resp);
	}

	private static int safeGetCode(HttpURLConnection conn) {
		try {
			return conn.getResponseCode();
		} catch (Exception e) {
			return -1;
		}
	}

	/**
	 * HMAC-SHA256签名,输出十六进制小写字符串
	 */
	public static String hmacSha256Hex(String key, String data) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder(bytes.length * 2);
			for (byte b : bytes) {
				sb.append(String.format("%02x", b & 0xff));
			}
			return sb.toString();
		} catch (Exception e) {
			throw new RuntimeException("虚拟支付HMAC-SHA256签名失败", e);
		}
	}
}
