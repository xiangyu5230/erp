package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysSupplier;
import com.ruoyi.system.mapper.SysSupplierMapper;
import com.ruoyi.system.service.ISysSupplierService;

/**
 * 供应商信息业务实现
 */
@Service
public class SysSupplierServiceImpl implements ISysSupplierService
{
    /** 供应商名称/联系人/地址：汉字、英文、数字、特殊符号；长度 1-16 */
    private static final Pattern TEXT_PATTERN = Pattern.compile("^[\\s\\S]{1,16}$");

    /** 联系电话：以 1 开头的 11 位数字 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Autowired
    private SysSupplierMapper supplierMapper;

    @Override
    public List<SysSupplier> selectSupplierList(SysSupplier supplier) {
        return supplierMapper.selectSupplierList(supplier);
    }

    @Override
    public SysSupplier selectSupplierById(Long supplierId) {
        return supplierMapper.selectSupplierById(supplierId);
    }

    @Override
    public int insertSupplier(SysSupplier supplier) {
        validateFields(supplier, null);

        Integer maxSeq = supplierMapper.selectMaxSeqNum();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        supplier.setSeqNum(nextSeq);
        supplier.setSupplierNo(buildSupplierNo(nextSeq));
        if (StringUtils.isEmpty(supplier.getPayType())) {
            supplier.setPayType("货到付款");
        }
        if (StringUtils.isEmpty(supplier.getStatus())) {
            supplier.setStatus("0");
        }
        supplier.setCreateBy(SecurityUtils.getUsername());
        return supplierMapper.insertSupplier(supplier);
    }

    @Override
    public int updateSupplier(SysSupplier supplier) {
        SysSupplier db = supplierMapper.selectSupplierById(supplier.getSupplierId());
        if (db == null) {
            throw new ServiceException("供应商信息不存在");
        }
        validateFields(supplier, supplier.getSupplierId());

        supplier.setSeqNum(null); // seq_num 保持不变
        supplier.setSupplierNo(null); // 编号保持不变
        supplier.setStatus(null); // 状态由 changeStatus 独立修改
        if (StringUtils.isEmpty(supplier.getPayType())) {
            supplier.setPayType("货到付款");
        }
        supplier.setUpdateBy(SecurityUtils.getUsername());
        return supplierMapper.updateSupplier(supplier);
    }

    @Override
    public int changeStatus(SysSupplier supplier) {
        SysSupplier db = supplierMapper.selectSupplierById(supplier.getSupplierId());
        if (db == null) {
            throw new ServiceException("供应商信息不存在");
        }
        if ("1".equals(supplier.getStatus())) {
            if (hasInFlightDocument(db.getSupplierId())) {
                throw new ServiceException("供应商关联单据流转中，无法禁用。");
            }
        }
        SysSupplier toUpdate = new SysSupplier();
        toUpdate.setSupplierId(supplier.getSupplierId());
        toUpdate.setStatus(supplier.getStatus());
        toUpdate.setUpdateBy(SecurityUtils.getUsername());
        return supplierMapper.updateSupplier(toUpdate);
    }

    // ---------- 校验辅助 ----------

    private void validateFields(SysSupplier supplier, Long excludeId) {
        // 供应商名称
        if (StringUtils.isBlank(supplier.getSupplierName())) {
            throw new ServiceException("供应商名称必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(supplier.getSupplierName()).matches()) {
            throw new ServiceException("供应商名称输入有误，请重新输入。");
        }
        SysSupplier existed = supplierMapper.selectSupplierByName(supplier.getSupplierName());
        if (existed != null && (excludeId == null || !existed.getSupplierId().equals(excludeId))) {
            throw new ServiceException("供应商名称已存在，请重新输入。");
        }
        // 联系人
        if (StringUtils.isBlank(supplier.getContactName())) {
            throw new ServiceException("联系人必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(supplier.getContactName()).matches()) {
            throw new ServiceException("联系人输入有误，请重新输入。");
        }
        // 联系电话
        if (StringUtils.isBlank(supplier.getContactPhone())) {
            throw new ServiceException("联系电话必填，请重新输入。");
        }
        if (!PHONE_PATTERN.matcher(supplier.getContactPhone()).matches()) {
            throw new ServiceException("联系电话输入有误，请重新输入。");
        }
        // 地址
        if (StringUtils.isBlank(supplier.getAddress())) {
            throw new ServiceException("地址必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(supplier.getAddress()).matches()) {
            throw new ServiceException("地址输入有误，请重新输入。");
        }
    }

    private String buildSupplierNo(int seqNum) {
        return "GYS" + String.format("%03d", seqNum);
    }

    // ---------- 禁用前置校验占位 ----------

    // TODO: 待采购入库/采购退货等表落地后实现：
    //       OR 聚合 SELECT COUNT(*) FROM 各单据表 WHERE supplier_id = ? AND status != '审核通过'
    private boolean hasInFlightDocument(Long supplierId) {
        return false;
    }
}
