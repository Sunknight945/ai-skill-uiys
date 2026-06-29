package com.uiys.skillai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.uiys.skillai.entity.CustomerChatRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CustomerChatRecordMapper extends BaseMapper<CustomerChatRecord> {
  /**
   * 批量插入
   * @param list 实体列表
   * @return 影响行数
   */
  int insertBatch(@Param("list") List<CustomerChatRecord> list);

  /**
   * 根据主键列表批量查询
   * @param ids 主键列表
   * @return 实体列表
   */
  List<CustomerChatRecord> selectBatchByIds(@Param("ids") List<String> ids);

  /**
   * 批量更新（按主键，动态更新）
   * @param list 实体列表
   * @return 影响行数
   */
  int updateBatchById(@Param("list") List<CustomerChatRecord> list);

  /**
   * 根据主键列表删除记录（支持逻辑删除和物理删除）
   * @param ids 主键ID列表
   * @param bussDelete 是否逻辑删除：true-逻辑删除（更新deleted=1），false/null-物理删除（DELETE）
   * @return 影响行数
   */
  int deleteByPrimaryKeys(@Param("ids") List<String> ids, @Param("bussDelete") Boolean bussDelete);
}
