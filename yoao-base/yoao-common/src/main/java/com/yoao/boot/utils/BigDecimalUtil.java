package com.yoao.boot.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BigDecimalUtil {

	/**
	 * 百分号
	 */
	public static String PERCENT_SIGN = "%";

	/**
	 * 百分之百
	 */
	public static String PERCENT_SIGN_HUNDRED = "100%";

	/*** 10000，用于价格计算 */
	public static final int TEN_THOUSAND_INT = 10000;
	/*** 100，用于价格计算 */
	public static final int ONE_HUNDRED_INT = 100;
	/*** 100，用于价格计算 */
	public static final BigDecimal HUNDRED_BIG = new BigDecimal(100);

	public static BigDecimal add(double v1, double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.add(b2);
	}

	public static BigDecimal sub(double v1, double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.subtract(b2);
	}

	public static BigDecimal mul(double v1, double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.multiply(b2);
	}

	public static BigDecimal div(double v1, double v2) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.divide(b2, 2, BigDecimal.ROUND_HALF_UP);
	}

	public static BigDecimal div(BigDecimal v1, Integer v2) {
		BigDecimal b2 = new BigDecimal(Integer.toString(v2));
		return v1.divide(b2, 2, BigDecimal.ROUND_HALF_UP);
	}

	public static BigDecimal divSingle(double v1, double v2) {
		return div(v1,v2,1);
	}

	public static BigDecimal div(double v1, double v2,int scale) {
		BigDecimal b1 = new BigDecimal(Double.toString(v1));
		BigDecimal b2 = new BigDecimal(Double.toString(v2));
		return b1.divide(b2, scale, BigDecimal.ROUND_HALF_UP);
	}


	public static Integer convertToMoney(BigDecimal b) {
		return b.setScale(2, RoundingMode.HALF_UP).multiply(HUNDRED_BIG).intValue();
	}
	public static Integer convertToIntMoney(BigDecimal amount) {
		return amount.setScale(2, BigDecimal.ROUND_DOWN).multiply(HUNDRED_BIG).intValue();
	}
	public static Integer convertToIntMoney(String amount) {
		return new BigDecimal(amount).setScale(2, BigDecimal.ROUND_DOWN).multiply(HUNDRED_BIG).intValue();
	}

	public static Long convertToLongMoney(String amount) {
		return new BigDecimal(amount).setScale(2, BigDecimal.ROUND_DOWN).multiply(HUNDRED_BIG).longValue();
	}

	public static Long convertToLongMoney(BigDecimal amount) {
		return amount.setScale(2, BigDecimal.ROUND_DOWN).multiply(HUNDRED_BIG).longValue();
	}

	public static BigDecimal convertToInvoicePriceInt(Integer unitPrice){
		if(Objects.isNull(unitPrice)){
			return BigDecimal.ZERO;
		}
		return new BigDecimal(unitPrice);
	}


	public static String convertToStringMoney(Integer amount){
		if(Objects.isNull(amount)){
			return "";
		}
		return new BigDecimal(amount).divide(new BigDecimal("100"),2,BigDecimal.ROUND_DOWN).toString();
	}

	public static String convertToStringMoney(BigDecimal amount) {
		if (Objects.isNull(amount)) {
			return "";
		}
		return amount.divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP).toString();
	}
	public static String convertToStringMoneyDefaultZero(Integer amount){
		if(Objects.isNull(amount)){
			return "0";
		}
		return convertToStringMoney(amount);
	}
	public static String convertToStringMoneyDefaultZero(Long amount){
		if(Objects.isNull(amount)){
			return "0";
		}
		return convertToStringMoney(amount);
	}


	public static String convertToStringMoney(Long amount){
		if(Objects.isNull(amount)){
			return "";
		}
		return new BigDecimal(amount).divide(new BigDecimal("100"),2,BigDecimal.ROUND_DOWN).toString();
	}


	public static BigDecimal convertToBigDecimalMoney(Integer amount){
		return new BigDecimal(amount).divide(new BigDecimal("100"),2,BigDecimal.ROUND_DOWN);
	}


	public static BigDecimal convertToBigDecimalMoney(Long amount){
		return new BigDecimal(amount).divide(new BigDecimal("100"),2,BigDecimal.ROUND_DOWN);
	}


	public static BigDecimal getPercentage(Long v1, Long v2, int scale) {
		if (null == v1 || null == v2) {
			return new BigDecimal("0");
		}
		if (0 == v1 && 0 == v2) {
			return new BigDecimal("0");
		}
		if (0 != v1 && 0 == v2) {
			return new BigDecimal("100");
		}
		BigDecimal b1 = new BigDecimal(v1);
		BigDecimal b2 = new BigDecimal(v2);
		return b1.multiply(new BigDecimal(100)).divide(b2, scale, RoundingMode.HALF_DOWN);
	}



	public static BigDecimal getPercentage(Long v1, Long v2) {
		return getPercentage(v1, v2, 2);
	}





	public static String getPriceDiscount(Integer originalPrice, Integer paidPrice, boolean percentSign) {
		String percentage = getPercentage(Long.valueOf(paidPrice), Long.valueOf(originalPrice)).toString();
		if (percentSign) {
			return percentage + PERCENT_SIGN;
		} else {
			return percentage;
		}
	}


	public static BigDecimal discountCalculation(Integer v1, Integer discount) {
		BigDecimal temp = mul(v1, discount);
		return div(temp, TEN_THOUSAND_INT);
	}

	public static BigDecimal sub(Integer v1, Integer v2) {
		if (v1 == null || v2 == null){
			return null;
		}
		BigDecimal b1 = new BigDecimal(Integer.toString(v1));
		BigDecimal b2 = new BigDecimal(Integer.toString(v2));
		return b1.subtract(b2);
	}

	public static BigDecimal add(Integer v1, Integer v2) {
		if (v1 == null || v2 == null){
			return null;
		}
		BigDecimal b1 = new BigDecimal(Integer.toString(v1));
		BigDecimal b2 = new BigDecimal(Integer.toString(v2));
		return b1.add(b2);
	}


	public static Integer calcRateAmount(Integer rate, Integer amount) {
		if(Objects.isNull(rate) || Objects.isNull(amount)){
			return 0;
		}
		return Math.toIntExact((long)rate * amount /TEN_THOUSAND_INT);
	}

	public static Integer calcPoints(Integer rate, Integer amount) {
		if(Objects.isNull(rate) || Objects.isNull(amount)){
			return 0;
		}
		return Math.toIntExact(((long) rate * amount) /TEN_THOUSAND_INT/ONE_HUNDRED_INT);
	}

	public static int calcServiceFeeAmount(Integer serviceFeeAmount, Integer realTotalAmount, Integer approveRefundAmt){
		if(serviceFeeAmount == null || serviceFeeAmount == 0){
			return 0;
		}
		if(approveRefundAmt == null || approveRefundAmt == 0){
			return 0;
		}
		if(realTotalAmount == null || realTotalAmount == 0){
			return 0;
		}
		return BigDecimal.valueOf(approveRefundAmt).multiply(BigDecimal.valueOf(serviceFeeAmount)).divide(BigDecimal.valueOf(realTotalAmount),2,BigDecimal.ROUND_HALF_UP).intValue();
	}

	public static Long safeAdd(Long a, Long b) {
		if (Objects.isNull(a)) {
			a = 0L;
		}
		if (Objects.isNull(b)) {
			b = 0L;
		}
		return a + b;
	}
}
