package com.uiys.skillai.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.uiys.skillai.entity.UserOrder;
import com.uiys.skillai.entity.vo.UserOrderVO;
import uiys.common.data.PQVo;

import java.util.List;

public interface IUserOrderService extends IService<UserOrder> {
  /**
   * 根据ID列表查询
   * @param ids ID列表
   * @return VO列表
   */
  List<UserOrderVO> queryByIds(List<String> ids);

  /**
   * 批量创建
   * @param list VO列表
   * @return 影响行数
   */
  Integer batchCreate(List<UserOrderVO> list);

  /**
   * 批量更新
   * @param list VO列表
   * @return 影响行数
   */
  Integer batchUpdate(List<UserOrderVO> list);

  /**
   * 批量删除
   * @param ids ID列表
   * @return 影响行数
   */
  Integer batchDelete(List<String> ids);

  /**
   * 分页条件查询
   * @param pqVo 分页查询对象
   * @return 分页结果
   */
  Page<UserOrderVO> pageByCondition(PQVo<UserOrderVO> pqVo);
}
