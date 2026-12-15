package com.zeroone.star.affairs.trailer.service.impl;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.trailer.convert.TrailerConvertMapper;
import com.zeroone.star.affairs.trailer.entity.Bracket;
import com.zeroone.star.affairs.trailer.mapper.BracketMapper;
import com.zeroone.star.affairs.trailer.service.ITrailerService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.trailer.TrailerActionResult;
import com.zeroone.star.project.dto.j6.trailer.TrailerAddDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAssignDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerAuditDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerBusinessModeDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerIdsDTO;
import com.zeroone.star.project.dto.j6.trailer.TrailerModifyDTO;
import com.zeroone.star.project.vo.j6.trailer.TrailerVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 描述：挂车服务实现类，负责挂车批量审核、批量分配、批量删除、新增修改等业务处理
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-trailer 的 action 包原样迁入，仅调整包路径与表映射
 * （t_trailer 不存在于库中，统一改为 t_bracket）。
 * </p>
 *
 * @author Eureka
 * @version 1.0.0
 */
@Service
public class TrailerServiceImpl extends ServiceImpl<BracketMapper, Bracket> implements ITrailerService {

    /**
     * 审核状态：待审核
     */
    private static final int AUDIT_STATUS_WAIT = 1;

    /**
     * 创建人类型：系统用户
     */
    private static final int CREATE_USER_TYPE = 1;

    /**
     * 创建人类型描述
     */
    private static final String CREATE_USER_TYPE_DESC = "系统用户";

    /**
     * 无法从登录态取到企业时的兜底值（与车辆新增保持一致）
     */
    private static final long DEFAULT_ENTERPRISE_ID = 0L;

    @Resource
    private TrailerConvertMapper trailerConvertMapper;

    @Resource
    private UserHolder userHolder;

    /**
     * 批量审核
     *
     * @param dto 批量审核参数
     * @return 审核结果
     */
    @Transactional
    @Override
    public TrailerActionResult batchAudit(TrailerAuditDTO dto) {

        // 获取挂车ID列表
        List<Long> trailerIds = dto.getTrailerIds();

        // 检查挂车id是否为空
        if (trailerIds == null || trailerIds.isEmpty()) {
            return new TrailerActionResult(false, null, "挂车ID列表不能为空");
        }

        // 检查审核状态是否合法
        if (dto.getTrailerAuditStatus() == null || dto.getTrailerAuditStatus() == 1) {
            return new TrailerActionResult(false, null, "审核状态不能为空");
        }

        // 驳回审核时需要填写驳回备注, 否则返回错误
        if (dto.getTrailerAuditStatus() == 3) {
            if (dto.getTrailerAuditRemark() == null || dto.getTrailerAuditRemark().isBlank()) {
                return rollbackFailure(null, "请填写驳回备注");
            }
        }

        // 遍历挂车ID列表，进行审核更新
        for (Long trailerId : trailerIds) {
            // 构建挂车更新条件包装器
            LambdaUpdateWrapper<Bracket> wrapper = unionWrapper(trailerId, dto.getUpdateTime(),
                    dto.getUpdateUserId(), dto.getUpdateUserName());

            // 设置审核状态更新条件
            wrapper.eq(Bracket::getAuditStatus, 1)
                    .set(Bracket::getAuditStatus, dto.getTrailerAuditStatus())
                    .set(Bracket::getAuditRemark, dto.getTrailerAuditRemark());

            // 获取更新失败的原因
            if (!update(wrapper)) {
                String reason;

                Bracket trailer = getById(trailerId);
                if (trailer == null) {
                    reason = "挂车: " + trailerId + "---不存在";
                } else if (Boolean.TRUE.equals(trailer.getDeletedFlag())) {
                    reason = "挂车: " + trailerId + "---已被删除";
                } else if (trailer.getAuditStatus() == 2 || trailer.getAuditStatus() == 3) {
                    reason = "挂车: " + trailerId + "---已经被审核过";
                } else {
                    reason = "更新失败,请稍后再试";
                }

                return rollbackFailure(trailerId, reason);
            }
        }
        return new TrailerActionResult(true, null, "审核成功");
    }

    /**
     * 批量分配
     *
     * @param dto 挂车分配参数
     * @return 操作结果
     */
    @Transactional
    @Override
    public TrailerActionResult batchAssign(TrailerAssignDTO dto) {

        // 获取挂车ID列表
        List<Long> trailerIds = dto.getTrailerIds();

        // 判断挂车ID列表是否为空
        if (trailerIds == null || trailerIds.isEmpty()) {
            return new TrailerActionResult(false, null, "挂车ID列表不能为空");
        }

        // 判断负责人ID是否为空
        if (dto.getManagerId() == null) {
            return new TrailerActionResult(false, null, "负责人ID不能为空");
        }

        // 判断负责人是否存在
        if (!baseMapper.existsAssignableManager(dto.getManagerId())) {
            return new TrailerActionResult(false, null, "负责人ID不存在");
        }

        // 遍历挂车ID列表，进行分配更新
        for (Long trailerId : trailerIds) {
            // 构建挂车更新条件包装器
            LambdaUpdateWrapper<Bracket> wrapper = unionWrapper(trailerId, dto.getUpdateTime(),
                    dto.getUpdateUserId(), dto.getUpdateUserName());

            // 设置负责人ID更新条件
            wrapper.set(Bracket::getManagerId, dto.getManagerId());

            // 获取更新失败的原因
            if (!update(wrapper)) {
                String reason;

                Bracket trailer = getById(trailerId);
                if (trailer == null) {
                    reason = "挂车: " + trailerId + "---不存在";
                } else if (Boolean.TRUE.equals(trailer.getDeletedFlag())) {
                    reason = "挂车: " + trailerId + "---已被删除";
                } else {
                    reason = "分配失败,请稍后再试";
                }
                return rollbackFailure(trailerId, reason);
            }
        }
        return new TrailerActionResult(true, null, "分配成功");
    }

    /**
     * 批量删除
     *
     * @param dto 批量删除参数
     * @return 操作结果
     */
    @Transactional
    @Override
    public TrailerActionResult batchDelete(TrailerIdsDTO dto) {

        // 获取挂车ID列表
        List<Long> trailerIds = dto.getTrailerIds();

        // 判断挂车ID列表是否为空
        if (trailerIds == null || trailerIds.isEmpty()) {
            return new TrailerActionResult(false, null, "挂车ID列表不能为空");
        }

        // 遍历挂车ID列表，进行删除更新
        for (Long trailerId : trailerIds) {
            // 构建挂车更新条件包装器
            LambdaUpdateWrapper<Bracket> wrapper = unionWrapper(trailerId, dto.getUpdateTime(),
                    dto.getUpdateUserId(), dto.getUpdateUserName());

            // 设置删除标志
            wrapper.set(Bracket::getDeletedFlag, 1);

            // 获取更新失败的原因
            if (!update(wrapper)) {
                String reason;

                Bracket trailer = getById(trailerId);
                if (trailer == null) {
                    reason = "挂车: " + trailerId + "---不存在";
                } else if (Boolean.TRUE.equals(trailer.getDeletedFlag())) {
                    reason = "挂车: " + trailerId + "---已被删除";
                } else {
                    reason = "删除失败,请稍后再试";
                }
                return rollbackFailure(trailerId, reason);
            }
        }
        return new TrailerActionResult(true, null, "删除成功");
    }

    /**
     * 新增挂车。
     * <p>
     * 迁移说明：由 tms-j6-trailer 的 {@code addTrailer} 迁入。源实现基于错误的
     * {@code Trailer}（t_trailer）实体，且把企业、创建人等字段留作 TODO；
     * 迁入时改为写入 {@code t_bracket}，并按本模块统一约定补齐主键、企业隔离与创建人信息，
     * 否则新增记录会因缺少 enterprise_id 而在企业隔离的列表查询中不可见。
     * </p>
     *
     * @param addDTO 新增参数
     * @return 新增后的挂车视图对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TrailerVO addTrailer(TrailerAddDTO addDTO) {
        Bracket bracket = trailerConvertMapper.trailerAddDTOToBracket(addDTO);

        // t_bracket 主键为 INPUT 策略且表无自增，保存前必须显式生成
        bracket.setBracketId(IdWorker.getId());
        // 新增后进入待审核，与源实现一致
        bracket.setAuditStatus(AUDIT_STATUS_WAIT);
        bracket.setDeletedFlag(Boolean.FALSE);

        LocalDateTime now = LocalDateTime.now();
        bracket.setCreateTime(now);
        bracket.setUpdateTime(now);
        fillCreateUser(bracket);

        if (!save(bracket)) {
            throw new IllegalStateException("挂车新增失败");
        }
        return trailerConvertMapper.bracketToTrailerVO(bracket);
    }

    /**
     * 修改挂车。
     * <p>
     * 迁移说明：由 tms-j6-trailer 的 {@code modifyTrailer} 迁入，改为按 t_bracket 更新。
     * 与源实现的一处差异：源实现修改后保留原审核状态，但本模块接口约定与车辆新增修改
     * 一致要求「修改后重新进入待审核」，故此处显式重置为待审核（详见改动说明）。
     * </p>
     *
     * @param modifyDTO 修改参数
     * @return 修改后的挂车视图对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TrailerVO modifyTrailer(TrailerModifyDTO modifyDTO) {
        // 1.校验挂车是否存在
        Bracket existBracket = getById(modifyDTO.getTrailerId());
        if (existBracket == null) {
            throw new IllegalArgumentException("挂车不存在");
        }

        // 2.DTO -> DO，仅提交非空字段（MyBatis-Plus 默认忽略 null 字段）
        Bracket bracket = trailerConvertMapper.trailerModifyDTOToBracket(modifyDTO);
        bracket.setAuditStatus(AUDIT_STATUS_WAIT);
        bracket.setUpdateTime(LocalDateTime.now());
        fillUpdateUser(bracket);

        // 3.更新数据库
        if (!updateById(bracket)) {
            throw new IllegalStateException("挂车修改失败");
        }

        // 4.查询最新数据并返回
        Bracket updatedBracket = getById(modifyDTO.getTrailerId());
        return trailerConvertMapper.bracketToTrailerVO(updatedBracket == null ? bracket : updatedBracket);
    }

    /**
     * 修改挂车经营方式（支持批量）。
     * <p>
     * 迁移说明：由 tms-j6-trailer 的 {@code modifyBusinessMode} 迁入，
     * 更新条件与返回值语义（有记录被更新即为成功）保持不变。
     * </p>
     *
     * @param businessModeDTO 经营方式修改参数
     * @return 是否有记录被更新
     */
    @Override
    public boolean modifyBusinessMode(TrailerBusinessModeDTO businessModeDTO) {
        List<Long> trailerIds = businessModeDTO.getTrailerIds();
        if (trailerIds == null || trailerIds.isEmpty()) {
            return false;
        }
        LambdaUpdateWrapper<Bracket> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Bracket::getBracketId, trailerIds)
                .set(Bracket::getBusinessMode, businessModeDTO.getBusinessMode());
        return update(updateWrapper);
    }

    /**
     * 填充创建人信息，取不到登录态时退化为系统账号，保证新增不被登录态阻塞。
     *
     * @param bracket 挂车 DO
     */
    private void fillCreateUser(Bracket bracket) {
        UserDTO user = userHolder.getCurrentUser();
        bracket.setEnterpriseId(user == null || user.getEnterpriseId() == null
                ? DEFAULT_ENTERPRISE_ID : user.getEnterpriseId());
        bracket.setCreateUserId(Convert.toLong(user == null ? null : user.getId(), 0L));
        bracket.setCreateUserName(user == null ? "系统" : user.getUsername());
        bracket.setCreateUserType(CREATE_USER_TYPE);
        bracket.setCreateUserTypeDesc(CREATE_USER_TYPE_DESC);
        bracket.setUpdateUserId(bracket.getCreateUserId());
        bracket.setUpdateUserName(bracket.getCreateUserName());
    }

    /**
     * 填充更新人信息。
     *
     * @param bracket 挂车 DO
     */
    private void fillUpdateUser(Bracket bracket) {
        UserDTO user = userHolder.getCurrentUser();
        bracket.setUpdateUserId(Convert.toLong(user == null ? null : user.getId(), 0L));
        bracket.setUpdateUserName(user == null ? "系统" : user.getUsername());
    }

    /**
     * 将当前事务标记为仅回滚，并返回失败结果。
     *
     * @param trailerId 挂车ID
     * @param reason    失败原因
     * @return 包含失败标识、挂车ID和失败原因的返回结果
     */
    private TrailerActionResult rollbackFailure(Long trailerId, String reason) {
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        return new TrailerActionResult(false, trailerId, reason);
    }

    /**
     * 构建挂车更新条件包装器,复用wrapper构建代码
     *
     * @param trailerId      挂车ID
     * @param updateTime     更新时间
     * @param updateUserId   更新人ID
     * @param updateUserName 更新人姓名
     * @return 挂车更新条件包装器
     */
    private LambdaUpdateWrapper<Bracket> unionWrapper(Long trailerId, LocalDateTime updateTime,
                                                      Long updateUserId, String updateUserName) {
        LambdaUpdateWrapper<Bracket> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Bracket::getBracketId, trailerId)
                .eq(Bracket::getDeletedFlag, 0)
                .set(Bracket::getUpdateTime, updateTime)
                .set(Bracket::getUpdateUserId, updateUserId)
                .set(Bracket::getUpdateUserName, updateUserName);

        return wrapper;
    }
}
