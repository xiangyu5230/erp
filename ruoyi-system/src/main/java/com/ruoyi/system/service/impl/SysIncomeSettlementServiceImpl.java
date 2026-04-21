package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysIncomeSettlement;
import com.ruoyi.system.mapper.SysIncomeSettlementMapper;
import com.ruoyi.system.service.ISysIncomeSettlementService;

/**
 * 收入结算业务实现
 */
@Service
public class SysIncomeSettlementServiceImpl implements ISysIncomeSettlementService
{
    @Autowired
    private SysIncomeSettlementMapper settlementMapper;

    @Override
    public List<SysIncomeSettlement> selectIncomeSettlementList(SysIncomeSettlement query) {
        return settlementMapper.selectIncomeSettlementList(query);
    }

    @Override
    public SysIncomeSettlement selectIncomeSettlementById(Long settlementId) {
        return settlementMapper.selectIncomeSettlementById(settlementId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int createFromPurchaseReturn(Long returnId, BigDecimal amount, String returnNo) {
        if (returnId == null || StringUtils.isBlank(returnNo)) {
            throw new ServiceException("采购退货信息缺失，无法生成收入结算单。");
        }
        SysIncomeSettlement doc = new SysIncomeSettlement();
        doc.setBillType(SysIncomeSettlement.BILL_TYPE_PURCHASE_RETURN);
        doc.setAmount(amount == null ? BigDecimal.ZERO : amount);
        doc.setRelatedBillId(returnId);
        doc.setRelatedBillNo(returnNo);
        return insertWithGeneratedNo(doc);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int createFromSalesOutbound(Long outboundId, BigDecimal amount, String outboundNo) {
        if (outboundId == null || StringUtils.isBlank(outboundNo)) {
            throw new ServiceException("销售出库信息缺失，无法生成收入结算单。");
        }
        SysIncomeSettlement doc = new SysIncomeSettlement();
        doc.setBillType(SysIncomeSettlement.BILL_TYPE_SALES_OUT);
        doc.setAmount(amount == null ? BigDecimal.ZERO : amount);
        doc.setRelatedBillId(outboundId);
        doc.setRelatedBillNo(outboundNo);
        return insertWithGeneratedNo(doc);
    }

    /** 生成 IM+YYYYMMDDHHMMSS+4 位顺序号并落库 */
    private int insertWithGeneratedNo(SysIncomeSettlement doc) {
        String now = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String prefix = "IM" + now;
        String maxNo = settlementMapper.selectMaxSettlementNoByDatePrefix(prefix);
        int seq = 1;
        if (StringUtils.isNotEmpty(maxNo) && maxNo.length() >= prefix.length() + 4) {
            try {
                seq = Integer.parseInt(maxNo.substring(prefix.length(), prefix.length() + 4)) + 1;
            } catch (NumberFormatException ignore) { }
        }
        doc.setSettlementNo(prefix + String.format("%04d", seq));
        doc.setCreateBy(SecurityUtils.getUsername());
        return settlementMapper.insertIncomeSettlement(doc);
    }
}
