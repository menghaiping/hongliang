package com.yoao.plugin.hl.service.category;

import com.yoao.boot.exception.BizException;
import com.yoao.plugin.hl.constant.CategoryConstant;
import com.yoao.plugin.hl.constant.CommonConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.util.StringUtils;


/**
 * <p>
 * 类目通用方法
 * </p>
 *
 * @author myk
 * @since 2020-11-26
 */
@Slf4j
public class CategoryBaseServiceImpl {


    @Autowired
    @Lazy
    protected CategoryDisplayServiceImpl categoryDisplayService;

    /**
     * 校验类目层级
     *
     * @param categoryMaxLevel {@link Integer} 需要被校验的类目层级
     */
    public void judgeCategoryMaxLevel(Integer categoryMaxLevel) {

        if (categoryMaxLevel > CategoryConstant.CATEGORY_MAX_LEVEL) {
            throw new BizException("类目层级大于最大可设置级别");
        }
        if (categoryMaxLevel < 1) {
            throw new BizException("类目层级不能小于1");
        }
    }

    /**
     * 校验是否可以删除
     *
     * @param categoryModelType {@link String}
     * @param status            {@link String}
     */
    public void judgeCategoryByDelete(String categoryModelType, String status) {
        if (categoryModelType.equals(CategoryConstant.CATEGORY_MODEL_TYPE_SYSTEM_LEVEL)) {
            //系统级别不能删
            throw new BizException("系统级别不能删除");
        }
        if (!status.equals(CommonConstant.DICT_STATUS_UNABLE)) {
            //未停止不能删除
            throw new BizException("未停止不能删除");
        }
    }

    /**
     * 校验类目层级
     *
     * @param treeEncode
     * @param categoryMaxLevel
     */
    public void checkCategoryMaxLevel(String treeEncode, Integer categoryMaxLevel) {
        String[] split = treeEncode.split("\\.");
        if (split.length > CategoryConstant.CATEGORY_MAX_LEVEL) {
            throw new BizException("类目层级大于最大可设置级别");

        }
        if (split.length > categoryMaxLevel) {
            throw new BizException("类目层级大于类目配置的层级");
        }
    }

    /**
     * 重新获取pathName值
     *
     * @param name     {@link String} 修改的值,(此值为当前类目修改之后的名称)
     * @param pathName {@link String} 类目的 pathName
     * @return {@link String} New pathName
     * @author myk
     */
    protected String getNewPathNameByUpdateCategoryName(String name, String pathName) {
        if (StringUtils.isEmpty(pathName)) {
            return name;
        }
        String[] split = pathName.split(">");
        if (split.length <= 1) {
            return name;
        }
        split[split.length - 1] = name;
        StringBuffer buffer = new StringBuffer();
        for (int i = 0; i < split.length; i++) {
            buffer.append(split[i]);
            if (i != split.length - 1) {
                buffer.append(">");
            }
        }
        return buffer.toString();
    }

}
