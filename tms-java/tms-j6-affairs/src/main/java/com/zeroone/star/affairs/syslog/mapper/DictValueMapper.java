package com.zeroone.star.affairs.syslog.mapper;

import com.zeroone.star.project.vo.j6.syslog.DictOptionVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 描述：数据字典查询 Mapper（只读 t_dict_key / t_dict_value）
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
public interface DictValueMapper {

    /**
     * 按字典键编码 + 值编码查询字典名称
     *
     * @param keyCode   字典键编码（t_dict_key.key_code）
     * @param valueCode 字典值编码（t_dict_value.value_code）
     * @return 字典名称，不存在时返回 null
     */
    @Select("SELECT v.value_name FROM t_dict_value v "
            + "INNER JOIN t_dict_key k ON k.dict_key_id = v.dict_key_id "
            + "WHERE k.key_code = #{keyCode} AND k.deleted_flag = 0 AND v.deleted_flag = 0 "
            + "AND v.value_code = #{valueCode} "
            + "ORDER BY v.sort ASC, v.dict_value_id ASC LIMIT 1")
    String selectValueName(@Param("keyCode") String keyCode, @Param("valueCode") String valueCode);

    /**
     * 查询某个字典键下的全部可选值
     *
     * @param keyCode 字典键编码
     * @return 按 sort 升序排列的选项列表，无数据时返回空列表
     */
    @Select("SELECT v.value_code AS code, v.value_name AS name FROM t_dict_value v "
            + "INNER JOIN t_dict_key k ON k.dict_key_id = v.dict_key_id "
            + "WHERE k.key_code = #{keyCode} AND k.deleted_flag = 0 AND v.deleted_flag = 0 "
            + "ORDER BY v.sort ASC, v.dict_value_id ASC")
    List<DictOptionVO> selectOptions(@Param("keyCode") String keyCode);
}
