package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.SysWarehouse;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.SysWarehouseMapper;
import com.ruoyi.system.service.ISysWarehouseService;

/**
 * 仓库信息业务实现
 */
@Service
public class SysWarehouseServiceImpl implements ISysWarehouseService
{
    /** 仓库名称/地址：汉字、英文、数字、特殊符号；长度 1-16 */
    private static final Pattern TEXT_PATTERN = Pattern.compile("^[\\s\\S]{1,16}$");

    /** 联系电话：以 1 开头的 11 位数字 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Autowired
    private SysWarehouseMapper warehouseMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public List<SysWarehouse> selectWarehouseList(SysWarehouse warehouse) {
        return warehouseMapper.selectWarehouseList(warehouse);
    }

    @Override
    public SysWarehouse selectWarehouseById(Long warehouseId) {
        return warehouseMapper.selectWarehouseById(warehouseId);
    }

    @Override
    public int insertWarehouse(SysWarehouse warehouse) {
        validateFields(warehouse, null);

        Integer maxSeq = warehouseMapper.selectMaxSeqNum();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        warehouse.setSeqNum(nextSeq);
        warehouse.setWarehouseNo(buildWarehouseNo(nextSeq));
        if (StringUtils.isEmpty(warehouse.getStatus())) {
            warehouse.setStatus("0");
        }
        warehouse.setCreateBy(SecurityUtils.getUsername());
        return warehouseMapper.insertWarehouse(warehouse);
    }

    @Override
    public int updateWarehouse(SysWarehouse warehouse) {
        SysWarehouse db = warehouseMapper.selectWarehouseById(warehouse.getWarehouseId());
        if (db == null) {
            throw new ServiceException("仓库信息不存在");
        }
        validateFields(warehouse, warehouse.getWarehouseId());

        // 仓库编号、顺序号、状态不可通过修改接口变更
        warehouse.setWarehouseNo(null);
        warehouse.setSeqNum(null);
        warehouse.setStatus(null);
        warehouse.setUpdateBy(SecurityUtils.getUsername());
        return warehouseMapper.updateWarehouse(warehouse);
    }

    @Override
    public int changeStatus(SysWarehouse warehouse) {
        SysWarehouse db = warehouseMapper.selectWarehouseById(warehouse.getWarehouseId());
        if (db == null) {
            throw new ServiceException("仓库信息不存在");
        }
        if ("1".equals(warehouse.getStatus())) {
            if (hasStockedProduct(db.getWarehouseId())) {
                throw new ServiceException("仓库存在商品，无法禁用。");
            }
            if (hasInFlightDocument(db.getWarehouseId())) {
                throw new ServiceException("仓库关联单据流转中，无法禁用。");
            }
        }
        SysWarehouse toUpdate = new SysWarehouse();
        toUpdate.setWarehouseId(warehouse.getWarehouseId());
        toUpdate.setStatus(warehouse.getStatus());
        toUpdate.setUpdateBy(SecurityUtils.getUsername());
        return warehouseMapper.updateWarehouse(toUpdate);
    }

    @Override
    public List<SysUser> selectKeeperOptions(Long excludeWarehouseId) {
        return warehouseMapper.selectAvailableKeepers(excludeWarehouseId);
    }

    // ---------- 校验辅助 ----------

    private void validateFields(SysWarehouse warehouse, Long excludeId) {
        // 仓库名称
        if (StringUtils.isBlank(warehouse.getWarehouseName())) {
            throw new ServiceException("仓库名称必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(warehouse.getWarehouseName()).matches()) {
            throw new ServiceException("仓库名称输入有误，请重新输入。");
        }
        SysWarehouse existedName = warehouseMapper.selectWarehouseByName(warehouse.getWarehouseName());
        if (existedName != null && (excludeId == null || !existedName.getWarehouseId().equals(excludeId))) {
            throw new ServiceException("仓库名称已存在，请重新输入。");
        }
        // 仓库专员
        if (warehouse.getKeeperUserId() == null) {
            throw new ServiceException("仓库管理员必填，请重新输入。");
        }
        SysUser keeper = userMapper.selectUserById(warehouse.getKeeperUserId());
        if (keeper == null || !"0".equals(keeper.getStatus())) {
            throw new ServiceException("仓库管理员输入有误，请重新输入。");
        }
        SysWarehouse existedKeeper = warehouseMapper.selectWarehouseByKeeperUserId(warehouse.getKeeperUserId());
        if (existedKeeper != null && (excludeId == null || !existedKeeper.getWarehouseId().equals(excludeId))) {
            throw new ServiceException("仓库管理员已被其他仓库选择，请重新选择。");
        }
        // 联系电话
        if (StringUtils.isBlank(warehouse.getContactPhone())) {
            throw new ServiceException("联系电话必填，请重新输入。");
        }
        if (!PHONE_PATTERN.matcher(warehouse.getContactPhone()).matches()) {
            throw new ServiceException("联系电话输入有误，请重新输入。");
        }
        // 地址
        if (StringUtils.isBlank(warehouse.getAddress())) {
            throw new ServiceException("地址必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(warehouse.getAddress()).matches()) {
            throw new ServiceException("地址输入有误，请重新输入。");
        }
    }

    private String buildWarehouseNo(int seqNum) {
        return "CK" + String.format("%03d", seqNum);
    }

    // ---------- 禁用前置校验占位 ----------

    // TODO: 待商品实际库存字段/库存表落地后实现：
    //       SELECT COUNT(*) FROM sys_product_stock WHERE warehouse_id = ? AND stock_qty > 0
    private boolean hasStockedProduct(Long warehouseId) {
        return false;
    }

    // TODO: 待采购入库/采购退货/库存调拨/销售出库/销售退货等单据表落地后实现：
    //       OR 聚合 SELECT COUNT(*) FROM 各单据表 WHERE warehouse_id = ? AND status != '审核通过'
    private boolean hasInFlightDocument(Long warehouseId) {
        return false;
    }
}
