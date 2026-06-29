package com.uiys.skillai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.uiys.skillai.entity.User;
import com.uiys.skillai.entity.dto.UserDTO;
import com.uiys.skillai.entity.vo.UserVO;
import com.uiys.skillai.mapper.UserMapper;
import com.uiys.skillai.service.IUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import uiys.common.data.PQVo;
import uiys.common.exception.BusinessException;
import uiys.common.util.TransUtils;

import java.util.List;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {
  @Resource
  private UserMapper userMapper;

  @Override
  public List<UserVO> queryByIds(List<String> ids) {
    List<User> records = userMapper.selectBatchByIds(ids);
    if (records.isEmpty()) {
        throw new BusinessException("id为: " + ids + " 数据未找到.");
    }
    return records.stream()
            .map(UserVO::fromEntity)
            .collect(java.util.stream.Collectors.toList());
  }

  @Override
  public Integer batchCreate(List<UserVO> list) {
    int effectedNum = 0;
    List<User> existingList = userMapper.selectBatchByIds(
            list.stream().map(UserVO::getId).collect(java.util.stream.Collectors.toList())
    );
    List<User> entities = TransUtils.filterExistTrans(
            list,
            existingList,
            UserVO::getId,
            User::getId,
            UserVO::toDTO,
            UserDTO::toEntity,
            User::generateId
    );
    if (entities != null && !entities.isEmpty()) {
        for (List<User> batch : Lists.partition(entities, 200)) {
            effectedNum += userMapper.insertBatch(batch);
        }
    }
    return effectedNum;
  }

  @Override
  public Integer batchUpdate(List<UserVO> list) {
    int effectedNum = 0;
    List<User> existingList = userMapper.selectBatchByIds(
            list.stream().map(UserVO::getId).collect(java.util.stream.Collectors.toList())
    );
    List<User> entities = TransUtils.filterTrans(
            list,
            existingList,
            UserVO::getId,
            User::getId,
            UserVO::toDTO,
            UserDTO::toEntity
    );
    if (entities != null && !entities.isEmpty()) {
        for (List<User> batch : Lists.partition(entities, 200)) {
            effectedNum += userMapper.updateBatchById(batch);
        }
    }
    return effectedNum;
  }

  @Override
  public Integer batchDelete(List<String> ids) {
    int effectedNum = 0;
    List<User> existingList = userMapper.selectBatchByIds(ids);
    List<String> existIds = TransUtils.filterNotExist(ids, existingList, User::getId);
    if (existIds != null && !existIds.isEmpty()) {
        for (List<String> batch : Lists.partition(existIds, 200)) {
            effectedNum += userMapper.deleteByPrimaryKeys(batch, Boolean.FALSE);
        }
    }
    return effectedNum;
  }

  @Override
  public Page<UserVO> pageByCondition(PQVo<UserVO> pqVo) {
    Page<User> page = new Page(pqVo.getPageNum(), pqVo.getPageSize());
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>();
    UserVO condition = pqVo.getVo();
    if (condition != null) {
        // TODO: 根据条件填充 wrapper
    }
    Page<User> entityPage = super.page(page, wrapper);
    Page<UserVO> voPage = new Page<>();
    voPage.setRecords(entityPage.getRecords().stream()
            .map(UserVO::fromEntity)
            .collect(java.util.stream.Collectors.toList()));
    voPage.setTotal(entityPage.getTotal());
    voPage.setCurrent(entityPage.getCurrent());
    voPage.setSize(entityPage.getSize());
    voPage.setPages(entityPage.getPages());
    return voPage;
  }
}
