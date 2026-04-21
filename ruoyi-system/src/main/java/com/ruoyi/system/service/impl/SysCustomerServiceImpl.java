package com.ruoyi.system.service.impl;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysCustomer;
import com.ruoyi.system.mapper.SysCustomerMapper;
import com.ruoyi.system.service.ISysCustomerService;

/**
 * 客户信息业务实现
 */
@Service
public class SysCustomerServiceImpl implements ISysCustomerService
{
    /** 名称/联系人/地址：允许汉字、英文、数字、特殊符号；长度 1-16 */
    private static final Pattern TEXT_PATTERN = Pattern.compile("^[\\s\\S]{1,16}$");

    /** 联系电话：仅允许以 1 开头的 11 位数字 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    /** 默认结账方式 */
    private static final String DEFAULT_PAYMENT_METHOD = "付款发货";

    @Autowired
    private SysCustomerMapper customerMapper;

    @Override
    public List<SysCustomer> selectCustomerList(SysCustomer customer) {
        return customerMapper.selectCustomerList(customer);
    }

    @Override
    public SysCustomer selectCustomerById(Long customerId) {
        return customerMapper.selectCustomerById(customerId);
    }

    @Override
    public int insertCustomer(SysCustomer customer) {
        validateFields(customer);

        Integer maxSeq = customerMapper.selectMaxSeqNum();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        customer.setSeqNum(nextSeq);
        customer.setCustomerNo(buildCustomerNo(nextSeq));

        if (StringUtils.isEmpty(customer.getStatus())) {
            customer.setStatus("0");
        }
        if (StringUtils.isBlank(customer.getPaymentMethod())) {
            customer.setPaymentMethod(DEFAULT_PAYMENT_METHOD);
        }
        customer.setCreateBy(SecurityUtils.getUsername());
        return customerMapper.insertCustomer(customer);
    }

    @Override
    public int updateCustomer(SysCustomer customer) {
        SysCustomer db = customerMapper.selectCustomerById(customer.getCustomerId());
        if (db == null) {
            throw new ServiceException("客户不存在");
        }
        validateFields(customer);

        // 客户编号、顺序号、状态保持不变
        customer.setCustomerNo(null);
        customer.setSeqNum(null);
        customer.setStatus(null);
        if (StringUtils.isBlank(customer.getPaymentMethod())) {
            customer.setPaymentMethod(DEFAULT_PAYMENT_METHOD);
        }
        customer.setUpdateBy(SecurityUtils.getUsername());
        return customerMapper.updateCustomer(customer);
    }

    @Override
    public int changeStatus(SysCustomer customer) {
        SysCustomer db = customerMapper.selectCustomerById(customer.getCustomerId());
        if (db == null) {
            throw new ServiceException("客户不存在");
        }
        if ("1".equals(customer.getStatus()) && hasInFlightDocument(db.getCustomerId())) {
            throw new ServiceException("客户关联单据流转中，无法禁用。");
        }
        SysCustomer toUpdate = new SysCustomer();
        toUpdate.setCustomerId(customer.getCustomerId());
        toUpdate.setStatus(customer.getStatus());
        toUpdate.setUpdateBy(SecurityUtils.getUsername());
        return customerMapper.updateCustomer(toUpdate);
    }

    // ---------- 字段校验 ----------

    private void validateFields(SysCustomer customer) {
        // 客户名称
        if (StringUtils.isBlank(customer.getCustomerName())) {
            throw new ServiceException("客户名称必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(customer.getCustomerName()).matches()) {
            throw new ServiceException("客户名称输入有误，请重新输入。");
        }
        // 联系人
        if (StringUtils.isBlank(customer.getContactPerson())) {
            throw new ServiceException("联系人必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(customer.getContactPerson()).matches()) {
            throw new ServiceException("联系人输入有误，请重新输入。");
        }
        // 联系电话
        if (StringUtils.isBlank(customer.getContactPhone())) {
            throw new ServiceException("联系电话必填，请重新输入。");
        }
        if (!PHONE_PATTERN.matcher(customer.getContactPhone()).matches()) {
            throw new ServiceException("联系电话输入有误，请重新输入。");
        }
        // 地址
        if (StringUtils.isBlank(customer.getAddress())) {
            throw new ServiceException("地址必填，请重新输入。");
        }
        if (!TEXT_PATTERN.matcher(customer.getAddress()).matches()) {
            throw new ServiceException("地址输入有误，请重新输入。");
        }
    }

    private String buildCustomerNo(int seqNum) {
        return "KH" + String.format("%03d", seqNum);
    }

    // ---------- 禁用前置校验占位 ----------

    // TODO: 待销售出库/销售退货表落地后实现：
    //       OR 聚合 SELECT COUNT(*) FROM 各单据表 WHERE customer_id = ? AND status != '审核通过'
    private boolean hasInFlightDocument(Long customerId) {
        return false;
    }
}
