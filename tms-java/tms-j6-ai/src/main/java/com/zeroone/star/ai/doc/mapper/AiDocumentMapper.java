package com.zeroone.star.ai.doc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroone.star.ai.doc.entity.AiDocumentDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 描述：AI 单据识别记录 Mapper
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 千江月
 * @version 1.0.0
 */
@Mapper
public interface AiDocumentMapper extends BaseMapper<AiDocumentDO> {
}