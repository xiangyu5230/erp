package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysPaymentSettle;
import com.ruoyi.system.domain.SysPurchaseIn;
import com.ruoyi.system.mapper.SysPaymentSettleMapper;
import com.ruoyi.system.service.ISysPaymentSettleService;

/**
 * 支出结算单业务实现
 */
@Service
public class SysPaymentSettleServiceImpl implements ISysPaymentSettleService
{
    @Autowired private SysPaymentSettleMapper paymentSettleMapper;

    @Override
    public List<SysPaymentSettle> selectPaymentSettleList(SysPaymentSettle query) {
        return paymentSettleMapper.selectPaymentSettleList(query);
    }

    @Override
    public SysPaymentSettle selectPaymentSettleById(Long settleId) {
        return paymentSettleMapper.selectPaymentSettleById(settleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateForPurchaseIn(SysPurchaseIn purchaseIn) {
        if (purchaseIn == null || purchaseIn.getInId() == null) {
            throw new ServiceException("采购入库单信息不完整，无法生成支出结算单。");
        }
        BigDecimal amount = purchaseIn.getTotalAmount() == null ? BigDecimal.ZERO : purchaseIn.getTotalAmount();
        return insertSettle("0", amount, purchaseIn.getInId(), purchaseIn.getInNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateForSaleReturn(Long returnId, String returnNo, BigDecimal amount) {
        if (returnId == null) {
            throw new ServiceException("销售退货单信息不完整，无法生成支出结算单。");
        }
        BigDecimal a = amount == null ? BigDecimal.ZERO : amount;
        return insertSettle("1", a, returnId, returnNo);
    }

    // ================= 辅助 =================

    /** 生成结算单通用方法，docType：0 采入支出 1 销退支出 2 其他支出 */
    private int insertSettle(String docType, BigDecimal amount, Long sourceDocId, String sourceDocNo) {
        SysPaymentSettle settle = new SysPaymentSettle();
        settle.setSettleNo(generateSettleNo());
        settle.setDocType(docType);
        settle.setAmount(amount);
        settle.setSourceDocId(sourceDocId);
        settle.setSourceDocNo(sourceDocNo);

        LoginUser login = SecurityUtils.getLoginUser();
        SysUser user = login.getUser();
        String nickName = user != null ? StringUtils.defaultString(user.getNickName(), login.getUsername()) : login.getUsername();
        settle.setCreateBy(login.getUsername());
        settle.setCreateByName(nickName);

        return paymentSettleMapper.insertPaymentSettle(settle);
    }

    /** 生成支出结算单号：OM + YYYYMMDDHHMMSS + 4 位顺序号 */
    private String generateSettleNo() {
        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "OM" + now;
        String maxNo = paymentSettleMapper.selectMaxSettleNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) {
                // 不可解析则回退 1
            }
        }
        return prefix + String.format("%04d", seq);
    }
}
