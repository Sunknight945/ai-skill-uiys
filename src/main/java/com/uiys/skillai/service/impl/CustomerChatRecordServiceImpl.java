package com.uiys.skillai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.uiys.skillai.mapper.CustomerChatRecordMapper;
import com.uiys.skillai.service.ICustomerChatRecordService;
import com.uiys.skillai.entity.CustomerChatRecord;
import com.uiys.skillai.entity.dto.CustomerChatRecordDTO;
import com.uiys.skillai.entity.vo.CustomerChatRecordVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uiys.common.data.PQVo;
import uiys.common.exception.BusinessException;
import uiys.common.util.TransUtils;

import java.util.List;

@Service
@Slf4j
public class CustomerChatRecordServiceImpl extends ServiceImpl<CustomerChatRecordMapper, CustomerChatRecord> implements ICustomerChatRecordService {
  @Resource
  private CustomerChatRecordMapper customerchatrecordMapper;

  @Override
  public List<CustomerChatRecordVO> queryByIds(List<String> ids) {
    List<CustomerChatRecord> records = customerchatrecordMapper.selectBatchByIds(ids);
    if (records.isEmpty()) {
        throw new BusinessException("id为: " + ids + " 数据未找到.");
    }
    return records.stream()
            .map(CustomerChatRecordVO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
  }

  @Override
  public Integer batchCreate(List<CustomerChatRecordVO> list) {
    int effectedNum = 0;
    List<CustomerChatRecord> existingList = customerchatrecordMapper.selectBatchByIds(
            list.stream().map(CustomerChatRecordVO::getId).collect(java.util.stream.Collectors.toList())
    );
    List<CustomerChatRecord> entities = TransUtils.filterExistTrans(
            list,
            existingList,
            CustomerChatRecordVO::getId,
            CustomerChatRecord::getId,
            CustomerChatRecordVO::toDTO,
            CustomerChatRecordDTO::toEntity,
            CustomerChatRecord::generateId
    );
    if (entities != null && !entities.isEmpty()) {
        for (List<CustomerChatRecord> batch : Lists.partition(entities, 200)) {
            effectedNum += customerchatrecordMapper.insertBatch(batch);
        }
    }
    return effectedNum;
  }

  @Override
  public Integer batchUpdate(List<CustomerChatRecordVO> list) {
    int effectedNum = 0;
    List<CustomerChatRecord> existingList = customerchatrecordMapper.selectBatchByIds(
            list.stream().map(CustomerChatRecordVO::getId).collect(java.util.stream.Collectors.toList())
    );
    List<CustomerChatRecord> entities = TransUtils.filterTrans(
            list,
            existingList,
            CustomerChatRecordVO::getId,
            CustomerChatRecord::getId,
            CustomerChatRecordVO::toDTO,
            CustomerChatRecordDTO::toEntity
    );
    if (entities != null && !entities.isEmpty()) {
        for (List<CustomerChatRecord> batch : Lists.partition(entities, 200)) {
            effectedNum += customerchatrecordMapper.updateBatchById(batch);
        }
    }
    return effectedNum;
  }

  @Override
  public Integer batchDelete(List<String> ids) {
    int effectedNum = 0;
    List<CustomerChatRecord> existingList = customerchatrecordMapper.selectBatchByIds(ids);
    List<String> existIds = TransUtils.filterNotExist(ids, existingList, CustomerChatRecord::getId);
    if (existIds != null && !existIds.isEmpty()) {
        for (List<String> batch : Lists.partition(existIds, 200)) {
            effectedNum += customerchatrecordMapper.deleteByPrimaryKeys(batch, Boolean.FALSE);
        }
    }
    return effectedNum;
  }

  @Override
  public Page<CustomerChatRecordVO> pageByCondition(PQVo<CustomerChatRecordVO> pqVo) {
    Page<CustomerChatRecord> page = new Page(pqVo.getPageNum(), pqVo.getPageSize());
    LambdaQueryWrapper<CustomerChatRecord> wrapper = new LambdaQueryWrapper<CustomerChatRecord>();
    CustomerChatRecordVO condition = pqVo.getVo();
    if (condition != null) {
        // TODO: 根据条件填充 wrapper
    }
    Page<CustomerChatRecord> entityPage = super.page(page, wrapper);
    Page<CustomerChatRecordVO> voPage = new Page<>();
    voPage.setRecords(entityPage.getRecords().stream()
            .map(CustomerChatRecordVO::fromEntity)
            .collect(java.util.stream.Collectors.toList()));
    voPage.setTotal(entityPage.getTotal());
    voPage.setCurrent(entityPage.getCurrent());
    voPage.setSize(entityPage.getSize());
    voPage.setPages(entityPage.getPages());
    return voPage;
  }
}
