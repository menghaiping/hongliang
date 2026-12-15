package com.yoao.plugin.hl.controller.reading;

import com.yoao.boot.auth.annotation.AuthSystem;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/readingAnalysis")
@AuthSystem
@Tag(name = "readingAnalysis", description = "朗读音频解析")
public class ReadingAnalysisController {

}
