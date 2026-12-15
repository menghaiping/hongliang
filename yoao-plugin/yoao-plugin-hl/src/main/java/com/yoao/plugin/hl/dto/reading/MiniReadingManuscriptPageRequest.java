package com.yoao.plugin.hl.dto.reading;

import com.yoao.boot.common.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName MiniReadingManuscriptPageRequest
 * @Author CYS
 * @Date 2026/7/21 13:10
 * @Description
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "小程序朗读稿件分页请求")
public class MiniReadingManuscriptPageRequest extends PageRequest {


}
