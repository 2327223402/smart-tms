package com.zeroone.star.affairs.team.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.project.dto.PageDTO;
import com.zeroone.star.project.query.j6.team.FleetPageQuery;
import com.zeroone.star.project.vo.j6.team.FleetDetailVO;
import com.zeroone.star.project.vo.j6.team.FleetListVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * <p>
 * 描述：车队查询服务，负责查询数据并转换成接口返回的对象
 * </p>
 * <p>
 * 迁移说明：由 team 服务原样迁入 tms-j6-affairs，查询条件、企业隔离、
 * 脱敏规则与排序方式保持一致。
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author nono
 * @version 1.0.0
 */
@Service
public class FleetQueryService {

    private final FleetMapper fleetMapper;

    public FleetQueryService(FleetMapper fleetMapper) {
        this.fleetMapper = fleetMapper;
    }

    /**
     * 查询当前企业下未删除的车队基本信息。
     *
     * @param fleetId      车队 ID
     * @param enterpriseId 从当前登录用户取得的企业 ID
     * @return 车队基本信息，查不到时返回 null，由 Controller 转成 404
     */
    public FleetDetailVO findDetail(long fleetId, long enterpriseId) {
        if (fleetId <= 0 || enterpriseId <= 0) {
            throw new IllegalArgumentException("车队 ID 和企业 ID 必须为正数");
        }
        // 只查询这一步要返回的字段，并用企业 ID 限定查询范围。
        Fleet fleet = fleetMapper.selectOne(Wrappers.<Fleet>lambdaQuery()
                .select(Fleet::getFleetId, Fleet::getFleetName,
                        Fleet::getShorthandCode, Fleet::getManagerId,
                        Fleet::getRemark, Fleet::getCreateTime,
                        Fleet::getCaptainName, Fleet::getCaptainPhone,
                        Fleet::getCaptainIdCard, Fleet::getAuditStatus,
                        Fleet::getCreateUserName)
                .eq(Fleet::getFleetId, fleetId)
                .eq(Fleet::getEnterpriseId, enterpriseId)
                .eq(Fleet::getDeletedFlag, false));

        if (fleet == null) {
            return null;
        }

        // 把数据库实体转换为接口响应对象。
        FleetDetailVO detail = new FleetDetailVO();
        detail.setFleetId(fleet.getFleetId());
        detail.setFleetName(fleet.getFleetName());
        detail.setShorthandCode(fleet.getShorthandCode());
        detail.setManagerId(fleet.getManagerId());
        // 已分配负责人时，才查询该企业下的员工姓名。
        if (fleet.getManagerId() != null) {
            detail.setManagerName(
                    fleetMapper.findManagerName(fleet.getManagerId(), enterpriseId));
        }
        detail.setRemark(fleet.getRemark());
        detail.setCreateTime(fleet.getCreateTime());
        detail.setCaptainName(fleet.getCaptainName());
        detail.setAuditStatus(fleet.getAuditStatus());
        detail.setCreateUserName(fleet.getCreateUserName());
        // 默认返回脱敏值，复用列表查询已经写好的脱敏方法。
        detail.setCaptainPhone(maskMiddle(fleet.getCaptainPhone(), 3, 4));
        detail.setCaptainIdCard(maskMiddle(fleet.getCaptainIdCard(), 3, 4));
        return detail;
    }

    /**
     * 分页查询指定企业下未删除的车队。
     *
     * @param query        分页参数
     * @param enterpriseId 企业 ID，由登录信息提供
     * @return 分页结果
     */
    public PageDTO<FleetListVO> findPage(FleetPageQuery query, long enterpriseId) {

        // Service 自己也检查参数，避免被其他代码直接调用时传入无效值。
        if (query == null || enterpriseId <= 0
                || query.getPageIndex() < 1 || query.getPageSize() < 1) {
            throw new IllegalArgumentException("企业 ID、页码和每页条数必须有效");
        }

        // 指定页码和每页条数，分页插件负责生成分页 SQL。
        Page<Fleet> page = new Page<>(
                query.getPageIndex(), query.getPageSize());

        // 检查日期范围，避免开始日期晚于结束日期。
        if (query.getCreateStartDate() != null
                && query.getCreateEndDate() != null
                && query.getCreateStartDate().isAfter(query.getCreateEndDate())) {
            throw new IllegalArgumentException("开始日期不能晚于结束日期");
        }

        if (query.getAuditStatus() != null
                && (query.getAuditStatus() < 1 || query.getAuditStatus() > 3)) {
            throw new IllegalArgumentException("审核状态只能是 1、2、3");
        }

        LambdaQueryWrapper<Fleet> wrapper = Wrappers.<Fleet>lambdaQuery()
                .select(Fleet::getFleetId, Fleet::getFleetName,
                        Fleet::getCaptainName, Fleet::getCaptainPhone,
                        Fleet::getCaptainIdCard, Fleet::getProvinceName,
                        Fleet::getCityName, Fleet::getDistrictName,
                        Fleet::getAuditStatus, Fleet::getCreateUserName,
                        Fleet::getCreateTime)
                // 无论有没有筛选条件，都限制企业和删除状态。
                .eq(Fleet::getEnterpriseId, enterpriseId)
                .eq(Fleet::getDeletedFlag, false);

        // 一个关键词，匹配车队名称、车队长、联系方式或创建人。
        // and 会把这些 OR 条件括起来，保证它们不能绕过企业限制。
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like(Fleet::getFleetName, keyword)
                    .or().like(Fleet::getCaptainName, keyword)
                    .or().like(Fleet::getCaptainPhone, keyword)
                    .or().like(Fleet::getCreateUserName, keyword));
        }

        // 地区按编码筛选，而不是按展示名称筛选。
        if (StringUtils.hasText(query.getProvince())) {
            wrapper.eq(Fleet::getProvince, query.getProvince().trim());
        }
        if (StringUtils.hasText(query.getCity())) {
            wrapper.eq(Fleet::getCity, query.getCity().trim());
        }

        if (query.getAuditStatus() != null) {
            wrapper.eq(Fleet::getAuditStatus, query.getAuditStatus());
        }

        // 开始日期：从当天 00:00:00 起。
        if (query.getCreateStartDate() != null) {
            wrapper.ge(Fleet::getCreateTime,
                    query.getCreateStartDate().atStartOfDay());
        }

        // 结束日期：小于次日 00:00:00，包含结束当天的全部时间。
        if (query.getCreateEndDate() != null) {
            wrapper.lt(Fleet::getCreateTime,
                    query.getCreateEndDate().plusDays(1).atStartOfDay());
        }

        wrapper.orderByDesc(Fleet::getCreateTime, Fleet::getFleetId);
        fleetMapper.selectPage(page, wrapper);

        // 数据库实体转换为列表响应，电话和身份证号在返回前脱敏。
        List<FleetListVO> rows = page.getRecords().stream().map(fleet -> {
            FleetListVO vo = new FleetListVO();
            vo.setFleetId(fleet.getFleetId());
            vo.setFleetName(fleet.getFleetName());
            vo.setCaptainName(fleet.getCaptainName());
            vo.setCaptainPhone(maskMiddle(fleet.getCaptainPhone(), 3, 4));
            vo.setCaptainIdCard(maskMiddle(fleet.getCaptainIdCard(), 3, 4));
            vo.setProvinceName(fleet.getProvinceName());
            vo.setCityName(fleet.getCityName());
            vo.setDistrictName(fleet.getDistrictName());
            vo.setAuditStatus(fleet.getAuditStatus());
            vo.setCreateUserName(fleet.getCreateUserName());
            vo.setCreateTime(fleet.getCreateTime());
            return vo;
        }).toList();

        // 即使查不到数据，rows 也返回空列表。
        PageDTO<FleetListVO> result = new PageDTO<>();
        result.setPageIndex(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        result.setRows(rows);

        return result;
    }

    /**
     * 保留字符串两端，中间替换为星号。
     * 长度不足时全部隐藏，避免异常格式的数据原样返回。
     */
    private String maskMiddle(String value, int left, int right) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.length() <= left + right) {
            return "*".repeat(value.length());
        }
        return value.substring(0, left)
                + "*".repeat(value.length() - left - right)
                + value.substring(value.length() - right);
    }
}
