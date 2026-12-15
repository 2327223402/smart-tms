package com.zeroone.star.affairs.team.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroone.star.affairs.team.convert.FleetConvertMapper;
import com.zeroone.star.affairs.team.entity.Fleet;
import com.zeroone.star.affairs.team.entity.FleetBank;
import com.zeroone.star.affairs.team.enums.FleetAuditStatus;
import com.zeroone.star.affairs.team.exception.FleetBizException;
import com.zeroone.star.affairs.team.mapper.FleetBankMapper;
import com.zeroone.star.affairs.team.mapper.FleetMapper;
import com.zeroone.star.affairs.team.service.FleetService;
import com.zeroone.star.project.components.user.UserDTO;
import com.zeroone.star.project.components.user.UserHolder;
import com.zeroone.star.project.dto.j6.team.FleetAddDTO;
import com.zeroone.star.project.dto.j6.team.FleetAuditDTO;
import com.zeroone.star.project.dto.j6.team.FleetBankDTO;
import com.zeroone.star.project.dto.j6.team.FleetUpdateDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * <p>
 * 车队服务实现
 * </p>
 * <p>
 * 负责新增、修改、批量审核车队，以及银行卡主子表事务同步。
 * </p>
 * <p>
 * 迁移说明：由 tms-j6-team 原样迁入。原实现直接依赖 MyBatis-Plus 的默认审计填充，
 * 迁入后仍显式写入审计字段，保证主表与银行卡的创建人、创建时间一致。
 * </p>
 *
 * @author 椰鱼粥
 * @version 1.0.0
 */
@Service
@Slf4j
public class FleetServiceImpl extends ServiceImpl<FleetMapper, Fleet>
        implements FleetService {

    @Resource
    private FleetBankMapper fleetBankMapper;

    @Resource
    private FleetConvertMapper fleetConvertMapper;

    @Resource
    private UserHolder userHolder;

    /**
     * 新增车队及银行卡
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFleet(FleetAddDTO dto) {
        UserDTO currentUser = getCurrentUser();
        Long enterpriseId = getEnterpriseId(currentUser);
        Long userId = getUserId(currentUser);

        validateManager(enterpriseId, dto.getManagerId());
        validateBankList(dto.getBankList());
        checkUnique(
                enterpriseId,
                dto.getFleetName(),
                dto.getShorthandCode(),
                null
        );

        LocalDateTime now = LocalDateTime.now();

        // DTO -> DO
        Fleet fleet = fleetConvertMapper.fleetAddDtoToFleet(dto);
        normalizeFleet(fleet);

        // 服务端字段，不能由前端传入
        fleet.setEnterpriseId(enterpriseId);
        fleet.setAuditStatus(FleetAuditStatus.PENDING.getCode());
        fleet.setAuditRemark(null);
        fleet.setDeletedFlag(Boolean.FALSE);

        // 显式设置审计字段，避免依赖全局填充策略
        fleet.setCreateUserId(userId);
        fleet.setCreateUserName(currentUser.getUsername());
        fleet.setUpdateUserId(userId);
        fleet.setUpdateUserName(currentUser.getUsername());
        fleet.setCreateTime(now);
        fleet.setUpdateTime(now);

        // fleet_id 为 ASSIGN_ID 策略，save 时自动生成主键
        if (!save(fleet)) {
            throw new FleetBizException("新增车队失败");
        }

        // 主表保存后拿到 fleet_id，再批量保存银行卡
        if (!CollectionUtils.isEmpty(dto.getBankList())) {
            List<FleetBank> bankList =
                    new ArrayList<>(dto.getBankList().size());

            for (FleetBankDTO bankDTO : dto.getBankList()) {
                bankList.add(buildNewBank(fleet.getFleetId(), bankDTO, now));
            }

            fleetBankMapper.insertBatch(bankList);
        }
    }

    /**
     * 修改车队及银行卡
     * 执行顺序
     * 1. 开启事务
     * 2. FOR UPDATE 锁定车队
     * 3. 校验负责人
     * 4. 校验银行卡
     * 5. 名称、速记码查重
     * 6. 动态更新 t_fleet
     * 7. 同步 t_fleet_bank
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFleet(FleetUpdateDTO dto) {
        UserDTO currentUser = getCurrentUser();
        Long enterpriseId = getEnterpriseId(currentUser);
        Long userId = getUserId(currentUser);

        // FOR UPDATE 必须在当前事务中执行
        Fleet existing = baseMapper.selectByIdAndEnterpriseForUpdate(
                dto.getFleetId(),
                enterpriseId
        );
        if (existing == null) {
            throw new FleetBizException(
                    "车队不存在、已删除或不属于当前企业"
            );
        }

        validateManager(enterpriseId, dto.getManagerId());
        validateBankList(dto.getBankList());

        // 修改时排除自身ID
        checkUnique(
                enterpriseId,
                dto.getFleetName(),
                dto.getShorthandCode(),
                dto.getFleetId()
        );

        LocalDateTime now = LocalDateTime.now();
        Fleet fleet = fleetConvertMapper.fleetUpdateDtoToFleet(dto);
        fleet.setFleetId(dto.getFleetId());
        fleet.setEnterpriseId(enterpriseId);
        normalizeFleet(fleet);

        // 修改后重新进入待审核
        fleet.setAuditStatus(FleetAuditStatus.PENDING.getCode());
        fleet.setAuditRemark(null);

        // 自定义 UPDATE 不触发 fill，必须手动设置更新审计字段
        fleet.setUpdateUserId(userId);
        fleet.setUpdateUserName(currentUser.getUsername());
        fleet.setUpdateTime(now);

        int affected = baseMapper.updateFleetInfo(fleet);
        if (affected != 1) {
            throw new FleetBizException("车队修改失败，请刷新后重试");
        }

        syncBanks(dto.getFleetId(), enterpriseId, dto.getBankList(), now);
    }

    /**
     * 批量修改审核状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modifyFleetAuditStatus(FleetAuditDTO dto) {
        List<Long> fleetIds = dto.getFleetIdList();

        // 防御空集合，避免生成 IN ()
        if (CollectionUtils.isEmpty(fleetIds)) {
            log.warn("车队审核列表为空，返回0");
            return;
        }

        // 防御重复ID
        if (new HashSet<>(fleetIds).size() != fleetIds.size()) {
            throw new FleetBizException("审核列表中不能出现重复车队");
        }

        FleetAuditStatus targetStatus =
                FleetAuditStatus.fromCode(dto.getAuditStatus());

        if (targetStatus != FleetAuditStatus.APPROVED
                && targetStatus != FleetAuditStatus.REJECTED) {
            throw new FleetBizException("审核状态只能为2(通过)或3(驳回)");
        }

        if (targetStatus == FleetAuditStatus.REJECTED
                && !StringUtils.hasText(dto.getAuditRemark())) {
            throw new FleetBizException("审核驳回时必须填写审核备注");
        }

        UserDTO currentUser = getCurrentUser();
        Long enterpriseId = getEnterpriseId(currentUser);
        Long userId = getUserId(currentUser);

        int affected = baseMapper.auditPendingFleets(
                fleetIds,
                enterpriseId,
                FleetAuditStatus.PENDING.getCode(),
                targetStatus.getCode(),
                trimToNull(dto.getAuditRemark()),
                userId,
                currentUser.getUsername(),
                LocalDateTime.now()
        );

        if (affected != fleetIds.size()) {
            throw new FleetBizException(
                    "部分车队不存在、已删除或已经审核，请刷新后重新操作"
            );
        }

    }

    /**
     * 校验负责人
     * managerId 为空时不校验
     */
    private void validateManager(Long enterpriseId, Long managerId) {
        if (managerId == null) {
            return;
        }

        Long count = baseMapper.countValidEmployee(managerId, enterpriseId);
        if (count == null || count == 0) {
            throw new FleetBizException(
                    "负责人不存在、已禁用、已离职或不属于当前企业"
            );
        }
    }

    /**
     * 名称、速记码查重
     * 修改时 excludeFleetId 排除自身
     */
    private void checkUnique(
            Long enterpriseId,
            String fleetName,
            String shorthandCode,
            Long excludeFleetId
    ) {
        Long nameCount = baseMapper.countByFleetName(
                enterpriseId,
                trim(fleetName),
                excludeFleetId
        );
        if (nameCount != null && nameCount > 0) {
            throw new FleetBizException("车队名称已存在");
        }

        Long codeCount = baseMapper.countByShorthandCode(
                enterpriseId,
                trim(shorthandCode),
                excludeFleetId
        );
        if (codeCount != null && codeCount > 0) {
            throw new FleetBizException("速记码已存在");
        }
    }

    /**
     * 同步银行卡
     * null：不修改
     * 空列表：全部软删除
     * 非空列表：新增、更新、软删除不在列表中的银行卡
     */
    private void syncBanks(
            Long fleetId,
            Long enterpriseId,
            List<FleetBankDTO> bankList,
            LocalDateTime now
    ) {
        if (bankList == null) {
            return;
        }

        List<FleetBank> existingBanks =
                fleetBankMapper.selectByFleetIdAndEnterprise(
                        fleetId,
                        enterpriseId
                );

        Map<Long, FleetBank> existingMap = new LinkedHashMap<>();
        for (FleetBank bank : existingBanks) {
            existingMap.put(bank.getBankId(), bank);
        }

        Set<Long> retainedBankIds = new HashSet<>();
        List<FleetBank> newBanks = new ArrayList<>();

        for (FleetBankDTO bankDTO : bankList) {
            if (bankDTO.getBankId() == null) {
                newBanks.add(buildNewBank(fleetId, bankDTO, now));
                continue;
            }

            if (!retainedBankIds.add(bankDTO.getBankId())) {
                throw new FleetBizException("银行卡ID不能重复");
            }

            FleetBank existingBank = existingMap.get(bankDTO.getBankId());
            if (existingBank == null) {
                throw new FleetBizException(
                        "银行卡不存在、已删除或不属于当前车队"
                );
            }

            FleetBank bank =
                    fleetConvertMapper.fleetBankDtoToFleetBank(bankDTO);
            bank.setFleetId(fleetId);
            bank.setDeletedFlag(Boolean.FALSE);
            normalizeBank(bank);
            bank.setUpdateTime(now);

            int affected = fleetBankMapper.updateBankInfo(bank);
            if (affected != 1) {
                throw new FleetBizException(
                        "银行卡修改失败，请刷新后重试"
                );
            }
        }

        List<Long> deleteBankIds = existingBanks.stream()
                .map(FleetBank::getBankId)
                .filter(bankId -> !retainedBankIds.contains(bankId))
                .toList();

        if (!deleteBankIds.isEmpty()) {
            fleetBankMapper.softDeleteByIds(fleetId, deleteBankIds, now);
        }

        if (!newBanks.isEmpty()) {
            fleetBankMapper.insertBatch(newBanks);
        }
    }

    /**
     * 构造新银行卡
     * 自定义批量插入不会触发 ASSIGN_ID，所以手动生成 bankId
     */
    private FleetBank buildNewBank(
            Long fleetId,
            FleetBankDTO dto,
            LocalDateTime now
    ) {
        FleetBank bank = fleetConvertMapper.fleetBankDtoToFleetBank(dto);
        bank.setBankId(IdWorker.getId());
        bank.setFleetId(fleetId);
        bank.setDeletedFlag(Boolean.FALSE);
        normalizeBank(bank);
        bank.setCreateTime(now);
        bank.setUpdateTime(now);
        return bank;
    }

    /**
     * 银行卡业务校验
     */
    private void validateBankList(List<FleetBankDTO> bankList) {
        if (bankList == null) {
            return;
        }

        if (bankList.stream().anyMatch(Objects::isNull)) {
            throw new FleetBizException("银行卡信息不能为空");
        }

        long defaultCount = bankList.stream()
                .filter(item -> Boolean.TRUE.equals(item.getDefaultFlag()))
                .count();
        if (defaultCount > 1) {
            throw new FleetBizException("最多只能有一张默认银行卡");
        }
    }

    /**
     * 整理车队字段
     */
    private void normalizeFleet(Fleet fleet) {
        if (fleet.getFleetName() != null) {
            fleet.setFleetName(fleet.getFleetName().trim());
        }
        if (fleet.getShorthandCode() != null) {
            fleet.setShorthandCode(fleet.getShorthandCode().trim());
        }
        if (fleet.getCaptainName() != null) {
            fleet.setCaptainName(fleet.getCaptainName().trim());
        }
        if (fleet.getCaptainPhone() != null) {
            fleet.setCaptainPhone(fleet.getCaptainPhone().trim());
        }
        if (fleet.getCaptainIdCard() != null) {
            fleet.setCaptainIdCard(fleet.getCaptainIdCard().trim());
        }
        if (fleet.getCaptainIdCardBackPic() != null) {
            fleet.setCaptainIdCardBackPic(
                    fleet.getCaptainIdCardBackPic().trim()
            );
        }
        if (fleet.getCaptainIdCardFrontPic() != null) {
            fleet.setCaptainIdCardFrontPic(
                    fleet.getCaptainIdCardFrontPic().trim()
            );
        }
        if (fleet.getProvince() != null) {
            fleet.setProvince(fleet.getProvince().trim());
        }
        if (fleet.getProvinceName() != null) {
            fleet.setProvinceName(fleet.getProvinceName().trim());
        }
        if (fleet.getCity() != null) {
            fleet.setCity(fleet.getCity().trim());
        }
        if (fleet.getCityName() != null) {
            fleet.setCityName(fleet.getCityName().trim());
        }
        if (fleet.getDistrict() != null) {
            fleet.setDistrict(fleet.getDistrict().trim());
        }
        if (fleet.getDistrictName() != null) {
            fleet.setDistrictName(fleet.getDistrictName().trim());
        }
        if (fleet.getRemark() != null) {
            fleet.setRemark(fleet.getRemark().trim());
        }
    }

    /**
     * 整理银行卡字段
     */
    private void normalizeBank(FleetBank bank) {
        if (bank.getBankType() != null) {
            bank.setBankType(bank.getBankType().trim());
        }
        if (!StringUtils.hasText(bank.getBankName())
                && StringUtils.hasText(bank.getBankType())) {
            bank.setBankName(bank.getBankType());
        } else if (bank.getBankName() != null) {
            bank.setBankName(bank.getBankName().trim());
        }
        if (bank.getBankBranchName() != null) {
            bank.setBankBranchName(bank.getBankBranchName().trim());
        }
        if (bank.getAccountName() != null) {
            bank.setAccountName(bank.getAccountName().trim());
        }
        if (bank.getBankAccount() != null) {
            bank.setBankAccount(bank.getBankAccount().trim());
        }
        if (bank.getAttachment() != null) {
            bank.setAttachment(bank.getAttachment().trim());
        }
        if (bank.getDefaultFlag() == null) {
            bank.setDefaultFlag(Boolean.FALSE);
        }
    }

    private UserDTO getCurrentUser() {
        UserDTO user = userHolder.getCurrentUser();
        if (user == null) {
            throw new FleetBizException("用户未登录或登录已失效");
        }
        if (!StringUtils.hasText(user.getUsername())) {
            throw new FleetBizException("无法获取当前用户名");
        }
        return user;
    }

    private Long getEnterpriseId(UserDTO user) {
        if (user.getEnterpriseId() == null) {
            throw new FleetBizException("无法获取当前企业ID");
        }
        return user.getEnterpriseId();
    }

    private Long getUserId(UserDTO user) {
        try {
            return Long.valueOf(user.getId());
        } catch (Exception e) {
            throw new FleetBizException("无法获取当前用户ID");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
