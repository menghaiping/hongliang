package com.yoao.boot.utils;

import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EntityUtils;
import org.apache.tomcat.util.http.fileupload.FileItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.*;
import java.io.*;
import java.net.*;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;


/**
 *  <p> Description:网络工具类 </p>
 *
 * @author hz
 */
public abstract class WebUtils {

	
	private static final Logger logger = LoggerFactory.getLogger(WebUtils.class);
	public static final String DEFAULT_CHARSET = "UTF-8";
	public static final String METHOD_POST = "POST";
	public static final String METHOD_GET = "GET";
	public static final String METHOD_DELETE = "DELETE";

	private static class DefaultTrustManager implements X509TrustManager {
		@Override
		public X509Certificate[] getAcceptedIssuers() {
			return null;
		}

		@Override
		public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
		}

		@Override
		public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
		}
	}

	private WebUtils() {
	}
	
	/**
	 * 执行HTTP POST请求，可指定数据提交方式
	 * 
	 * @param url 请求地址
	 * @param contentType 数据提交方式 例如：application/json;application/x-www-form-urlencoded
	 * @param params 请求参数
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static InputStream doPost(String url, String contentType,Map<String, Object> params,int connectTimeout,int readTimeout) throws IOException {
		return doPost(url, contentType,params, "utf-8",connectTimeout,readTimeout);
	}

	/**
	 * 执行HTTP POST请求。
	 * 
	 * @param url 请求地址
	 * @param params 请求参数
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doPost(String url, Map<String, Object> params,int connectTimeout,int readTimeout) throws IOException {
		return doPost(url, params, DEFAULT_CHARSET,connectTimeout,readTimeout);
	}

	/**
	 * 执行HTTP POST请求。
	 *
	 * @param url 请求地址
	 * @param params 请求参数
	 * @param charset 字符集，如UTF-8, GBK, GB2312
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static InputStream doPost(String url, String contentType, Map<String, Object> params, String charset,int connectTimeout,int readTimeout)
			throws IOException {
		HttpURLConnection httpURLConnection = null;
		PrintWriter printWriter = null;
		InputStream inputStream =null;

		String str = JSON.toJSONString(params);
		try {
			try {
				try{
					URL urlconn = new URL(url);
					httpURLConnection = (HttpURLConnection)urlconn.openConnection();
					httpURLConnection.setRequestMethod("POST");// 提交模式
					httpURLConnection.setConnectTimeout(10000);//连接超时 单位毫秒
					httpURLConnection.setReadTimeout(2000);//读取超时 单位毫秒
					httpURLConnection.setDoOutput(true);
					httpURLConnection.setDoInput(true);

					printWriter = new PrintWriter(httpURLConnection.getOutputStream());
					printWriter.write(str);
					printWriter.flush();// flush输出流的缓冲
					inputStream = httpURLConnection.getInputStream();
				}catch(IOException e){
					throw e;
				}

			}finally {
				if (printWriter != null) {
					printWriter.close();
				}
//				if (httpURLConnection != null) {
//					httpURLConnection.disconnect();
//				}
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
			throw e;
		}

		return inputStream;
	}


	/**
	 * 执行HTTP POST请求。
	 * 
	 * @param url 请求地址
	 * @param params 请求参数
	 * @param charset 字符集，如UTF-8, GBK, GB2312
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doPost(String url, Map<String, Object> params, String charset,int connectTimeout,int readTimeout)
			throws IOException {
		String ctype = "application/x-www-form-urlencoded;charset=" + charset;
		String query = buildQuery(params, charset);
		byte[] content={};
		if(query!=null){
			content=query.getBytes(charset);
		}
		return doPost(url, ctype, content, connectTimeout, readTimeout);
	}
	
	public static String doPost(String url, Map<String, Object> params, String ctype,String charset,int connectTimeout,int readTimeout)
			throws IOException {
		String query = buildQuery(params, charset);
		byte[] content={};
		if(query!=null){
			content=query.getBytes(charset);
		}
		return doPost(url, ctype, content, connectTimeout, readTimeout);
	}
	
	/**
	 * 执行HTTP POST请求。
	 * 
	 * @param url 请求地址
	 * @param str 请求参数
	 * @param charset 字符集，如UTF-8, GBK, GB2312
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doPost(String url, String str, String charset,int connectTimeout,int readTimeout)
			throws IOException {
		String ctype = "application/x-www-form-urlencoded;charset=" + charset;
		String query = str;
		byte[] content={};
		if(query!=null){
			content=query.getBytes(charset);
		}
		return doPost(url, ctype, content, connectTimeout, readTimeout);
	}
	
	/**
	 * 执行HTTP POST请求。
	 * 
	 * @param url 请求地址
	 * @param ctype 请求类型
	 * @param content 请求字节数组
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doPost(String url, String ctype, byte[] content,int connectTimeout,int readTimeout) throws IOException {
		HttpURLConnection conn = null;
		OutputStream out = null;
		String rsp = null;
		try {
			try {
				try{
					conn = getConnection(new URL(url), METHOD_POST, ctype);	
					conn.setConnectTimeout(connectTimeout);
					conn.setReadTimeout(readTimeout);
				}catch(IOException e){
					throw e;
				}
				try{
					out = conn.getOutputStream();
					out.write(content);
					rsp = getResponseAsString(conn);
				}catch(IOException e){
					throw e;
				}
				
			}finally {
				if (out != null) {
					out.close();
				}
				if (conn != null) {
					conn.disconnect();
				}
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
			throw e;
		} 
		
		return rsp;
	}
	
	/**
	 * 执行带文件上传的HTTP POST请求。
	 * 
	 * @param url 请求地址
	 * @param fileParams 文件请求参数
	 * @param charset 字符集，如UTF-8, GBK, GB2312
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doPost(String url, Map<String, Object> params,
                                Map<String, FileItem> fileParams, String charset, int connectTimeout, int readTimeout) throws IOException {
		String boundary = System.currentTimeMillis() + ""; // 随机分隔线
		HttpURLConnection conn = null;
		OutputStream out = null;
		String rsp = null;		
		try {
			try{
				String ctype = "multipart/form-data;charset=" + charset + ";boundary=" + boundary;
				conn = getConnection(new URL(url), METHOD_POST, ctype);
				conn.setConnectTimeout(connectTimeout);
				conn.setReadTimeout(readTimeout);
			}catch(IOException e){
				throw e;
			}
			
			try{
				out = conn.getOutputStream();

				byte[] entryBoundaryBytes = ("\r\n--" + boundary + "\r\n").getBytes(charset);

				// 组装文本请求参数
				Set<Entry<String, Object>> textEntrySet = params.entrySet();
				for (Entry<String, Object> textEntry : textEntrySet) {
					byte[] textBytes = getTextEntry(textEntry.getKey(), textEntry.getValue(), charset);
					out.write(entryBoundaryBytes);
					out.write(textBytes);
				}

				// 组装文件请求参数
				Set<Entry<String, FileItem>> fileEntrySet = fileParams.entrySet();
				for (Entry<String, FileItem> fileEntry : fileEntrySet) {
					FileItem fileItem = fileEntry.getValue();
					byte[] fileBytes = getFileEntry(fileEntry.getKey(), fileItem.getName(),
							fileItem.getContentType(), charset);
					out.write(entryBoundaryBytes);
					out.write(fileBytes);
					out.write(fileItem.get());
				}

				// 添加请求结束标志
				byte[] endBoundaryBytes = ("\r\n--" + boundary + "--\r\n").getBytes(charset);
				out.write(endBoundaryBytes);
				rsp = getResponseAsString(conn);
			}catch(IOException e){
				throw e;
			}
			
		} finally {
			if (out != null) {
				out.close();
			}
			if (conn != null) {
				conn.disconnect();
			}
		}

		return rsp;
	}

	private static byte[] getTextEntry(String fieldName, Object fieldValue, String charset)
			throws IOException {
		StringBuilder entry = new StringBuilder();
		entry.append("Content-Disposition:form-data;name=\"");
		entry.append(fieldName);
		entry.append("\"\r\nContent-Type:text/plain\r\n\r\n");
		entry.append(fieldValue);
		return entry.toString().getBytes(charset);
	}

	private static byte[] getFileEntry(String fieldName, String fileName, String mimeType,
			String charset) throws IOException {
		StringBuilder entry = new StringBuilder();
		entry.append("Content-Disposition:form-data;name=\"");
		entry.append(fieldName);
		entry.append("\";filename=\"");
		entry.append(fileName);
		entry.append("\"\r\nContent-Type:");
		entry.append(mimeType);
		entry.append("\r\n\r\n");
		return entry.toString().getBytes(charset);
	}

	/**
	 * 执行HTTP GET请求。
	 * 
	 * @param url 请求地址
	 * @param params 请求参数
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doGet(String url, Map<String, Object> params) throws IOException {
		return doGet(url, params, DEFAULT_CHARSET);
	}

	/**
	 * 执行HTTP GET请求。
	 * 
	 * @param url 请求地址
	 * @param params 请求参数
	 * @param charset 字符集，如UTF-8, GBK, GB2312
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doGet(String url, Map<String, Object> params, String charset)
			throws IOException {
		HttpURLConnection conn = null;
		String rsp = null;
		String ctype = "application/x-www-form-urlencoded;charset=" + charset;
		String query = buildQuery(params, charset);
		try {
			try {
				try{
					conn = getConnection(buildGetUrl(url, query), METHOD_GET, ctype);
				}catch(IOException e){
					throw e;
				}
				
				try{
					rsp = getResponseAsString(conn);
				}catch(IOException e){
					throw e;
				}
				
			} finally {
				if (conn != null) {
					conn.disconnect();
				}
			}
		} catch (Exception e) {
			logger.info(e.getMessage());
			throw e;
		}

		return rsp;
	}
	public static String doGet(String url, Map<String, Object> params, String charset,String token)
			throws IOException {
		HttpURLConnection conn = null;
		String rsp = null;
		String ctype = "application/x-www-form-urlencoded;charset=" + charset;
		String query = buildQuery(params, charset);
		try {
			try {
				try{
					conn = getConnection(buildGetUrl(url, query), METHOD_GET, ctype);
					conn.setRequestProperty("Authorization", token);
				}catch(IOException e){
					throw e;
				}

				try{
					rsp = getResponseAsString(conn);
				}catch(IOException e){
					throw e;
				}

			} finally {
				if (conn != null) {
					conn.disconnect();
				}
			}
		} catch (Exception e) {
			logger.info(e.getMessage());
			throw e;
		}

		return rsp;
	}

	private static HttpURLConnection getConnection(URL url, String method, String ctype) throws IOException {
		HttpURLConnection conn = null;
		if ("https".equals(url.getProtocol())) {
			SSLContext ctx = null;
			try {
				ctx = SSLContext.getInstance("TLS");
				ctx.init(new KeyManager[0], new TrustManager[] { new DefaultTrustManager() }, new SecureRandom());
			} catch (Exception e) {
				throw new IOException(e.getMessage());
			}
			HttpsURLConnection connHttps = (HttpsURLConnection) url.openConnection();
			connHttps.setSSLSocketFactory(ctx.getSocketFactory());
			connHttps.setHostnameVerifier(new HostnameVerifier() {
				@Override
				public boolean verify(String hostname, SSLSession session) {
					return true;// 默认都认证通过
				}
			});
			conn = connHttps;
		} else {
			conn = (HttpURLConnection) url.openConnection();
		}

		conn.setRequestMethod(method);
		conn.setDoInput(true);
		conn.setDoOutput(true);
		conn.setRequestProperty("Content-Type", ctype);
		return conn;
	}
	
	public static String postJson(String url,String paramsJson){
		try {
			HttpClient httpClient = new DefaultHttpClient();
			HttpPost post = new HttpPost(url);
			StringEntity postingString = new StringEntity(paramsJson, DEFAULT_CHARSET);
			post.setEntity(postingString);
			post.setHeader("Content-type", "application/json");
			HttpResponse response = httpClient.execute(post);
			return EntityUtils.toString(response.getEntity());
		} catch (Exception e) {
			return "";
		}
	}

	public static String postJsonCharset(String url,String paramsJson){
		try {
			HttpClient httpClient = new DefaultHttpClient();
			HttpPost post = new HttpPost(url);
			StringEntity postingString = new StringEntity(paramsJson, DEFAULT_CHARSET);
			post.setEntity(postingString);
			post.setHeader("Content-type", "application/json");
			HttpResponse response = httpClient.execute(post);
			return EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
		} catch (Exception e) {
			return "";
		}
	}

	public static String postJson(String url,String paramsJson,Map<String,String> heads){
		try {
			HttpClient httpClient = HttpClientBuilder.create().build();
			HttpPost post = new HttpPost(url);
			StringEntity postingString = new StringEntity(paramsJson, ContentType.APPLICATION_JSON);
			post.setEntity(postingString);
			if(MapUtils.isNotEmpty(heads)){
				for(Entry<String,String> entry:heads.entrySet()){
					post.setHeader(entry.getKey(),entry.getValue());
				}
			}
			post.setHeader(HTTP.CONTENT_TYPE,ContentType.APPLICATION_JSON.toString());
			HttpResponse response = httpClient.execute(post);
			return EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
		} catch (Exception e) {
			logger.debug("调用失败,url:{},异常:{}",url,e.getMessage(), e);
			logger.error("调用失败,url:{},异常:{}",url,e.getMessage(), e);
			return "";
		}
	}

	public static String postJsonException(String url,String paramsJson,Map<String,String> heads) throws Exception {
		try {
			HttpClient httpClient = HttpClientBuilder.create().build();
			HttpPost post = new HttpPost(url);
			StringEntity postingString = new StringEntity(paramsJson, ContentType.APPLICATION_JSON);
			post.setEntity(postingString);
			if(MapUtils.isNotEmpty(heads)){
				for(Entry<String,String> entry:heads.entrySet()){
					post.setHeader(entry.getKey(),entry.getValue());
				}
			}
			post.setHeader(HTTP.CONTENT_TYPE,ContentType.APPLICATION_JSON.toString());
			HttpResponse response = httpClient.execute(post);
			return EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
		} catch (Exception e) {
			throw new Exception(e);
		}
	}


	public static String getJson(String url,Map<String,String> heads){
		try {
			HttpClient httpClient = HttpClientBuilder.create().build();
			HttpGet get = new HttpGet(url);
			if(MapUtils.isNotEmpty(heads)){
				for(Entry<String,String> entry:heads.entrySet()){
					get.setHeader(entry.getKey(),entry.getValue());
				}
			}
			get.setHeader(HTTP.CONTENT_TYPE,ContentType.APPLICATION_JSON.toString());
			HttpResponse response = httpClient.execute(get);
			return EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
		} catch (Exception e) {
			logger.debug("调用失败,url:{},异常:{}",url,e.getMessage(), e);
			logger.error("调用失败,url:{},异常:{}",url,e.getMessage(), e);
			return "";
		}
	}



	public static String getJson(String url, String params,Map<String,String> heads){
		// 构造请求
		HttpEntityEnclosingRequestBase httpEntity = new HttpEntityEnclosingRequestBase() {
			@Override
			public String getMethod() {
				return "GET";
			}
		};

		if(MapUtils.isNotEmpty(heads)){
			for(Entry<String,String> entry:heads.entrySet()){
				httpEntity.setHeader(entry.getKey(),entry.getValue());
			}
		}

		CloseableHttpResponse response = null;
		CloseableHttpClient client = null;

		try {
			client = HttpClientBuilder.create().build();
			httpEntity.setURI(URI.create(url));
			httpEntity.setEntity(new StringEntity(params, ContentType.APPLICATION_JSON));

			response = client.execute(httpEntity);
			System.out.println(response);
			if (response != null && response.getStatusLine().getStatusCode() == 200) {
				BufferedReader bufferedReader  = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
				StringBuilder result = new StringBuilder();
				String line = "";
				while((line = bufferedReader.readLine()) != null) {
					result.append(line);
				}
				bufferedReader.close();
				return result.toString();
			}

		} catch (ClientProtocolException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (response != null) {
					response.close();
				}
				if (client != null) {
					client.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return null;
	}
	
	public static URL buildGetUrl(String strUrl, String query) throws IOException {
		URL url = new URL(strUrl);
		if (StringUtils.isEmpty(query)) {
			return url;
		}

		if (StringUtils.isEmpty(url.getQuery())) {
			if (strUrl.endsWith("?")) {
				strUrl = strUrl + query;
			} else {
				strUrl = strUrl + "?" + query;
			}
		} else {
			if (strUrl.endsWith("&")) {
				strUrl = strUrl + query;
			} else {
				strUrl = strUrl + "&" + query;
			}
		}

		return new URL(strUrl);
	}

	public static String buildQuery(Map<String, Object> params, String charset) throws IOException {
		if (params == null || params.isEmpty()) {
			return null;
		}

		StringBuilder query = new StringBuilder();
		Set<Entry<String, Object>> entries = params.entrySet();
		boolean hasParam = false;

		for (Entry<String, Object> entry : entries) {
			String name = entry.getKey();
			String value = entry.getValue() != null ? entry.getValue().toString():"";
			// 忽略参数名或参数值为空的参数
			if (StringUtils.isNotEmpty(name) && StringUtils.isNotEmpty(value)) {
				if (hasParam) {
					query.append("&");
				} else {
					hasParam = true;
				}

				query.append(name).append("=").append(URLEncoder.encode(value, charset));
			}
		}

		return query.toString();
	}

	protected static String getResponseAsString(HttpURLConnection conn) throws IOException {
		String charset = getResponseCharset(conn.getContentType());
		InputStream es = conn.getErrorStream();
		if (es == null) {
			return getStreamAsString(conn.getInputStream(), charset);
		} else {
			String msg = getStreamAsString(es, charset);
			if (StringUtils.isEmpty(msg)) {
				throw new IOException(conn.getResponseCode() + ":" + conn.getResponseMessage());
			} else {
				throw new IOException(msg);
			}
		}
	}

	public static String getStreamAsString(InputStream stream, String charset) throws IOException {
		try {
			BufferedReader reader = new BufferedReader(new InputStreamReader(stream, charset));
			StringWriter writer = new StringWriter();

			char[] chars = new char[256];
			int count = 0;
			while ((count = reader.read(chars)) > 0) {
				writer.write(chars, 0, count);
			}

			return writer.toString();
		} finally {
			if (stream != null) {
				stream.close();
			}
		}
	}

	private static String getResponseCharset(String ctype) {
		String charset = DEFAULT_CHARSET;

		if (!StringUtils.isEmpty(ctype)) {
			String[] params = ctype.split(";");
			for (String param : params) {
				param = param.trim();
				if (param.startsWith("charset")) {
					String[] pair = param.split("=", 2);
					if (pair.length == 2) {
						if (!StringUtils.isEmpty(pair[1])) {
							charset = pair[1].trim();
						}
					}
					break;
				}
			}
		}

		return charset;
	}

	/**
	 * 使用默认的UTF-8字符集反编码请求参数值。
	 * 
	 * @param value 参数值
	 * @return 反编码后的参数值
	 */
	public static String decode(String value) {
		return decode(value, DEFAULT_CHARSET);
	}

	/**
	 * 使用默认的UTF-8字符集编码请求参数值。
	 * 
	 * @param value 参数值
	 * @return 编码后的参数值
	 */
	public static String encode(String value) {
		return encode(value, DEFAULT_CHARSET);
	}

	/**
	 * 使用指定的字符集反编码请求参数值。
	 * 
	 * @param value 参数值
	 * @param charset 字符集
	 * @return 反编码后的参数值
	 */
	public static String decode(String value, String charset) {
		String result = null;
		if (!StringUtils.isEmpty(value)) {
			try {
				result = URLDecoder.decode(value, charset);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		return result;
	}

	/**
	 * 使用指定的字符集编码请求参数值。
	 * 
	 * @param value 参数值
	 * @param charset 字符集
	 * @return 编码后的参数值
	 */
	public static String encode(String value, String charset) {
		String result = null;
		if (!StringUtils.isEmpty(value)) {
			try {
				result = URLEncoder.encode(value, charset);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		return result;
	}

	public static Map<String, Object> getParamsFromUrl(String url) {
		Map<String, Object> map=null;
		if(url!=null&&url.indexOf('?')!=-1){
			map= splitUrlQuery(url.substring(url.indexOf('?')+1));
		}
		if(map==null){
			map=new HashMap<>();
		}
		return map;
	}
	/**
	 * 从URL中提取所有的参数。
	 * 
	 * @param query URL地址
	 * @return 参数映射
	 */
	public static Map<String, Object> splitUrlQuery(String query) {
		if(StringUtils.isEmpty(query)){
			return Collections.EMPTY_MAP;
		}

		try {
			query = URLDecoder.decode(query, DEFAULT_CHARSET);
		} catch (UnsupportedEncodingException e) {
			logger.error(e.getMessage());
		}

		Map<String, Object> result = new HashMap<>();

		String[] pairs = query.split("&");
		if (pairs != null && pairs.length > 0) {
			for (String pair : pairs) {
				String[] param = pair.split("=", 2);
				if (param != null && param.length == 2) {
					result.put(param[0], param[1]);
				}
			}
		}

		return result;
	}
	
	/**
	 * 从URL中提取所有的参数。
	 * 
	 * @param query URL地址
	 * @return 参数映射
	 */
	public static Map<String, String> splitUrlParams(String query) {
		Map<String, String> result = new HashMap<>();

		String[] pairs = query.split("&");
		if (pairs != null && pairs.length > 0) {
			for (String pair : pairs) {
				String[] param = pair.split("=", 2);
				if (param != null && param.length == 2) {
					result.put(param[0], param[1]);
				}
			}
		}

		return result;
	}
	
	
	public static byte[] getImgBytesByUrl(String imgUrl) {
		try {
			String charset = "utf-8";
			URL url = new URL(imgUrl);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(1500);
			conn.setReadTimeout(2000);
			conn.setRequestMethod("GET");
			conn.setDoInput(true);
			conn.setDoOutput(true);
			conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
			conn.setRequestProperty("User-Agent", "http-sdk-java");
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=" + charset );
			
			InputStream es = conn.getErrorStream();
			if(es == null){
				InputStream stream = conn.getInputStream();
				return inputToBytes(stream);
			}else{
				String string = getStreamAsString(es, charset);
				System.err.println(string);
			}
			
			conn.disconnect();
		} catch (ProtocolException e) {
			e.printStackTrace();
		} catch (MalformedURLException e) {
			e.printStackTrace();
		} catch (IOException e) {
			System.err.println("\t"+imgUrl);
		}
		return null;
	}
	
	private static byte[] inputToBytes(InputStream input) throws IOException{
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		byte[] b = new byte[256];
		int count=0;
		while((count=input.read(b)) > 0){
			output.write(b, 0, count);
		}
		byte[] array = output.toByteArray();
		output.close();
		input.close();
		return array;
	}
	
	public static String getStringValueFromReader(BufferedReader reader) {
        StringBuilder sb = new StringBuilder();
        String line = null;
        try {
            while ((line = reader.readLine()) != null) {
				sb.append(line);
			}
        } catch (Exception e) { /* report an error */
            e.printStackTrace();
        }
        return sb.toString();
    }

	/**
	 * 执行HTTP POST请求。
	 *
	 * @param url 请求地址
	 * @param charset
	 * @param params    请求参数
	 * @param connectTimeout
	 * @param readTimeout
	 * @param requestProperties
	 * @param charset 字符集，如UTF-8, GBK, GB2312
	 * @return 响应字符串
	 * @throws IOException
	 */
	public static String doPost(String url, Map<String, Object> params,int connectTimeout,int readTimeout,Map<String, Object> requestProperties, String charset) throws IOException {
		String query = buildQuery(params, charset);
		byte[] content={};
		if(query!=null){
			content=query.getBytes(charset);
		}
		HttpURLConnection conn = null;
		OutputStream out = null;
		String rsp = null;
		try {
			try {
				try{
					String ctype = "application/x-www-form-urlencoded;charset=" + charset ;
					conn = getConnection(new URL(url), METHOD_POST, ctype);
					conn.setConnectTimeout(connectTimeout);
					conn.setReadTimeout(readTimeout);
					if(requestProperties!=null){
						for(String key : requestProperties.keySet()){
							conn.setRequestProperty(key,requestProperties.get(key).toString());
						}
					}
				}catch(IOException e){
					throw e;
				}
				try{
					out = conn.getOutputStream();
					out.write(content);
					rsp = getResponseAsString(conn);
				}catch(IOException e){
					throw e;
				}

			}finally {
				if (out != null) {
					out.close();
				}
				if (conn != null) {
					conn.disconnect();
				}
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
			throw e;
		}

		return rsp;
	}

	public static String doPut(String url, String params, Map<String, String> headers)
			throws Exception {
		HttpClient httpClient = new DefaultHttpClient();

		HttpPut request = new HttpPut(url);
		for (Entry<String, String> e : headers.entrySet()) {
			request.addHeader(e.getKey(), e.getValue());
		}

		if (StringUtils.isNotBlank(params)) {
			request.setEntity(new StringEntity(params, "utf-8"));
		}

		HttpResponse response = httpClient.execute(request);
		return EntityUtils.toString(response.getEntity());
	}

	public static String doPut(String url, byte[] params, Map<String, String> headers)
			throws Exception {
		HttpClient httpClient = new DefaultHttpClient();

		HttpPut request = new HttpPut(url);
		for (Entry<String, String> e : headers.entrySet()) {
			request.addHeader(e.getKey(), e.getValue());
		}
		request.setEntity(new ByteArrayEntity(params));

		HttpResponse response = httpClient.execute(request);
		return EntityUtils.toString(response.getEntity());
	}

	public static String doDelete(String url, Map<String, Object> params, String token) {
		HttpURLConnection conn = null;
		String rsp = null;
		String ctype = "application/x-www-form-urlencoded;charset="+DEFAULT_CHARSET;
		try {
			String query = buildQuery(params, DEFAULT_CHARSET);
			try {
				try{
					conn = getConnection(buildGetUrl(url, query), METHOD_DELETE, ctype);
					conn.setRequestProperty("Authorization", token);
				}catch(IOException e){
					throw e;
				}

				try{
					rsp = getResponseAsString(conn);
				}catch(IOException e){
					throw e;
				}

			} finally {
				if (conn != null) {
					conn.disconnect();
				}
			}
		} catch (Exception e) {
			logger.info(e.getMessage());
		}
		return rsp;
	}
	
}
