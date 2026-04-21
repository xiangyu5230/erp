package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.SysPurchaseIn;
import com.ruoyi.system.domain.SysPurchaseInItem;
import com.ruoyi.system.domain.SysPurchaseInLog;

public interface SysPurchaseInMapper
{
    List<SysPurchaseIn> selectPurchaseInList(SysPurchaseIn query);

    SysPurchaseIn selectPurchaseInById(Long inId);

    String selectMaxInNoByDatePrefix(String datePrefix);

    int insertPurchaseIn(SysPurchaseIn purchaseIn);

    int updatePurchaseIn(SysPurchaseIn purchaseIn);

    int deletePurchaseInById(Long inId);

    // ---------- 明细 ----------
    List<SysPurchaseInItem> selectItemsByInId(Long inId);

    int batchInsertItems(List<SysPurchaseInItem> items);

    int deleteItemsByInId(Long inId);

    // ---------- 操作记录 ----------
    List<SysPurchaseInLog> selectLogsByInId(Long inId);

    int insertLog(SysPurchaseInLog log);
}
