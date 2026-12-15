package com.zeroone.star.affairs.trailer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.trailer.entity.Bracket;
import com.zeroone.star.affairs.trailer.mapper.BracketMapper;
import com.zeroone.star.affairs.trailer.service.ITrailerQueryService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.dto.bracket.BracketDetailDTO;
import com.zeroone.star.project.dto.bracket.BracketExportVO;
import com.zeroone.star.project.query.bracket.BracketQueryForm;
import com.zeroone.star.project.vo.bracket.BracketVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 描述：挂车查询业务
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-trailer 原样迁入，仅调整包路径。
 * </p>
 *
 * @author 岛
 * @version 1.0.0
 */
@Service
public class TrailerQueryServiceImpl
        extends ServiceImpl<BracketMapper, Bracket>
        implements ITrailerQueryService {

    @Resource
    private UserHolder userHolder;

    @Override
    public PageDTO<BracketVO> queryPage(BracketQueryForm form) {
        //1.分页对象：第几页，每页几条
        Page<Bracket> page = new Page<>(form.getPageIndex(), form.getPageSize());
        LambdaQueryWrapper<Bracket> wrapper = buildWrapper(form);

        //4.查库（自动执行 LIMIT + COUNT）(执行：一条SQL查数据 + 一条SQL查总数)
        Page<Bracket> result = this.page(page, wrapper);

        //5. DO -> VO，返回PageDTO
        return PageDTO.create(result, BracketVO::new);
    }

    /**
     * 条件构造：列表、导出公用（保证”导出的就是列表筛出来的“）
     *
     * @param form 查询条件
     * @return 查询包装器
     */
    private LambdaQueryWrapper<Bracket> buildWrapper(BracketQueryForm form) {
        //2.动态条件（条件构造器：不写SQL，往里面add条件）
        LambdaQueryWrapper<Bracket> wrapper = new LambdaQueryWrapper<>();

        //2.1 逻辑删除：永远只查未删除的
        wrapper.eq(Bracket::getDeletedFlag, false);

        //2.2 企业隔离：只查当前登录用户所属企业的数据
        UserDTO user = userHolder.getCurrentUser();
        if (user != null && user.getEnterpriseId() != null) {
            wrapper.eq(Bracket::getEnterpriseId, user.getEnterpriseId());
        }

        //2.3 关键字：匹配车牌号 或 创建人（括号包起来，避免 or 把前面的条件失效）
        if (StrUtil.isNotBlank(form.getKeyword())) {
            String kw = form.getKeyword().trim();
            wrapper.and(w -> w.like(Bracket::getBracketNo, kw)
                    .or()
                    .like(Bracket::getCreateUserName, kw));

        }

        //2.4其余条件： 填了才加
        wrapper.like(StrUtil.isNotBlank(form.getBracketNo()),
                Bracket::getBracketNo, form.getBracketNo());
        wrapper.like(StrUtil.isNotBlank(form.getType()),
                Bracket::getType, form.getType());
        wrapper.eq(form.getBusinessMode() != null,
                Bracket::getBusinessMode, form.getBusinessMode());
        wrapper.eq(form.getAuditStatus() != null,
                Bracket::getAuditStatus, form.getAuditStatus());
        wrapper.eq(form.getPlateColorCode() != null,
                Bracket::getPlateColorCode, form.getPlateColorCode());

        //2.5到期时间区间：LocalDate ->LocalDateTime
        if (form.getExpireTimeStart() != null) {
            wrapper.ge(Bracket::getExpireTime, form.getExpireTimeStart().atStartOfDay());
        }
        if (form.getExpireTimeEnd() != null) {
            wrapper.le(Bracket::getExpireTime, form.getExpireTimeEnd().atTime(LocalTime.MAX));
        }

        //3.排序：新建的在前
        wrapper.orderByDesc(Bracket::getCreateTime);
        return wrapper;
    }

    @Override
    public BracketDetailDTO queryDetail(Long bracketId) {
        //按主键查询
        Bracket bracket = this.getById(bracketId);

        //查不到 或 已删除 -> 返回 null，由 Controller 转成错误提示
        if (bracket == null || Boolean.TRUE.equals(bracket.getDeletedFlag())) {
            return null;
        }

        //同名字段自动复制
        return BeanUtil.copyProperties(bracket, BracketDetailDTO.class);
    }

    @Override
    public List<BracketExportVO> queryForExport(BracketQueryForm form) {
        //同一套条件，但不传Page -> 查全量
        List<Bracket> list = this.list(buildWrapper(form));

        ArrayList<BracketExportVO> result = new ArrayList<>(list.size());
        for (Bracket bracket : list) {
            BracketExportVO vo = BeanUtil.copyProperties(bracket, BracketExportVO.class);
            //枚举值 -> 中文描述
            vo.setBusinessModeDesc(businessModeDesc(bracket.getBusinessMode()));
            vo.setAudiStatusDesc(audiStatusDesc(bracket.getAuditStatus()));
            result.add(vo);
        }
        return result;
    }

    /**
     * 经营方式 1内管 2挂靠 3外派
     *
     * @param mode 经营方式编码
     * @return 中文描述
     */
    private String businessModeDesc(Integer mode) {
        if (mode == null) {
            return "";
        }
        return switch (mode) {
            case 1 -> "内管";
            case 2 -> "挂靠";
            case 3 -> "外派";
            default -> "";
        };
    }

    /**
     * 审核状态 1待审核 2审核通过 3驳回
     *
     * @param status 审核状态编码
     * @return 中文描述
     */
    private String audiStatusDesc(Integer status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "审核通过";
            case 3 -> "驳回";
            default -> "";
        };
    }
}
