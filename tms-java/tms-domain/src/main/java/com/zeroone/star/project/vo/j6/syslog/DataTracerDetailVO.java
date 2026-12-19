package com.zeroone.star.project.vo.j6.syslog;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * <p>
 * 描述：单据操作记录详情显示数据对象
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "单据操作记录详情显示对象")
public class DataTracerDetailVO extends DataTracerVO {

    private static final long serialVersionUID = 1L;

    /**
     * 变更差异
     */
    @Schema(description = "变更差异，统一 diff 文本，前端可左右对比展示")
    private String diff;

    /**
     * 额外信息原始 JSON
     */
    @Schema(description = "额外信息原始 JSON", example = "{\"objectClass\":\"...\",\"before\":{},\"after\":{}}")
    private String extraData;

    /**
     * 变更对象类型
     */
    @Schema(description = "变更对象类型", example = "com.zeroone.star.affairs.trailer.entity.Bracket")
    private String objectClass;

    /**
     * 变更前对象
     */
    @Schema(description = "变更前对象，extra_data 为空时该字段为空")
    private Map<String, Object> beforeData;

    /**
     * 变更后对象
     */
    @Schema(description = "变更后对象，extra_data 为空时该字段为空")
    private Map<String, Object> afterData;

    /**
     * 浏览器标识
     */
    @Schema(description = "浏览器标识", example = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
    private String userAgent;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2026-10-14 10:23:41")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
