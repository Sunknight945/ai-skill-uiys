package com.uiys.skillai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.uiys.skillai.entity.UserOrder;
import com.uiys.skillai.entity.dto.UserOrderDTO;
import com.uiys.skillai.entity.vo.UserOrderVO;
import com.uiys.skillai.mapper.UserOrderMapper;
import com.uiys.skillai.service.IUserOrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uiys.common.data.PQVo;
import uiys.common.exception.BusinessException;
import uiys.common.util.TransUtils;

import java.util.List;

@Service
@Slf4j
public class UserOrderServiceImpl extends ServiceImpl<UserOrderMapper, UserOrder> implements IUserOrderService {
  @Resource
  private UserOrderMapper userorderMapper;

  @Override
  public List<UserOrderVO> queryByIds(List<String> ids) {
    List<UserOrder> records = userorderMapper.selectBatchByIds(ids);
    if (records.isEmpty()) {
        throw new BusinessException("id为: " + ids + " 数据未找到.");
    }
    return records.stream()
            .map(UserOrderVO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
  }

  @Override
  public Integer batchCreate(List<UserOrderVO> list) {
    int effectedNum = 0;
    List<UserOrder> existingList = userorderMapper.selectBatchByIds(
            list.stream().map(UserOrderVO::getId).collect(java.util.stream.Collectors.toList())
    );
    List<UserOrder> entities = TransUtils.filterExistTrans(
            list,
            existingList,
            UserOrderVO::getId,
            UserOrder::getId,
            UserOrderVO::toDTO,
            UserOrderDTO::toEntity,
            UserOrder::generateId
    );
    if (entities != null && !entities.isEmpty()) {
        for (List<UserOrder> batch : Lists.partition(entities, 200)) {
            effectedNum += userorderMapper.insertBatch(batch);
        }
    }
    return effectedNum;
  }

  @Override
  public Integer batchUpdate(List<UserOrderVO> list) {
    int effectedNum = 0;
    List<UserOrder> existingList = userorderMapper.selectBatchByIds(
            list.stream().map(UserOrderVO::getId).collect(java.util.stream.Collectors.toList())
    );
    List<UserOrder> entities = TransUtils.filterTrans(
            list,
            existingList,
            UserOrderVO::getId,
            UserOrder::getId,
            UserOrderVO::toDTO,
            UserOrderDTO::toEntity
    );
    if (entities != null && !entities.isEmpty()) {
        for (List<UserOrder> batch : Lists.partition(entities, 200)) {
            effectedNum += userorderMapper.updateBatchById(batch);
        }
    }
    return effectedNum;
  }

  @Override
  public Integer batchDelete(List<String> ids) {
    int effectedNum = 0;
    List<UserOrder> existingList = userorderMapper.selectBatchByIds(ids);
    List<String> existIds = TransUtils.filterNotExist(ids, existingList, UserOrder::getId);
    if (existIds != null && !existIds.isEmpty()) {
        for (List<String> batch : Lists.partition(existIds, 200)) {
            effectedNum += userorderMapper.deleteByPrimaryKeys(batch, Boolean.FALSE);
        }
    }
    return effectedNum;
  }

  @Override
  public Page<UserOrderVO> pageByCondition(PQVo<UserOrderVO> pqVo) {
    Page<UserOrder> page = new Page(pqVo.getPageNum(), pqVo.getPageSize());
    LambdaQueryWrapper<UserOrder> wrapper = new LambdaQueryWrapper<UserOrder>();
    UserOrderVO condition = pqVo.getVo();
    if (condition != null) {
        // TODO: 根据条件填充 wrapper
    }
    Page<UserOrder> entityPage = super.page(page, wrapper);
    Page<UserOrderVO> voPage = new Page<>();
    voPage.setRecords(entityPage.getRecords().stream()
            .map(UserOrderVO::fromEntity)
            .collect(java.util.stream.Collectors.toList()));
    voPage.setTotal(entityPage.getTotal());
    voPage.setCurrent(entityPage.getCurrent());
    voPage.setSize(entityPage.getSize());
    voPage.setPages(entityPage.getPages());
    return voPage;
  }
}
