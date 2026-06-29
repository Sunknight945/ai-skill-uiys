package com.uiys.skillai.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uiys.skillai.service.IUserService;
import com.uiys.skillai.entity.vo.UserVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import uiys.common.data.PQVo;
import uiys.common.exception.BusinessException;
import uiys.common.web.Result;

import java.util.List;

@RestController("UserControllerGen")
@RequestMapping("/api/user")
@Slf4j
@Tag(
    name = "User Controller",
    description = "User 管理接口"
)
public class UserController {
  @Resource
  private IUserService userService;

  @PostMapping("/create")
  public Result<String> create(@RequestBody @Valid UserVO vo) {
    try {
        if (vo == null) {
            throw new BusinessException("请求参数不能为空");
        }
        // VO -> DTO -> Entity (Service 内部完成)
        Integer effectedNum = userService.batchCreate(java.util.Collections.singletonList(vo));
        if (0 == effectedNum) {
            throw new BusinessException("保存失败");
        }
        return Result.success("创建成功: " + effectedNum + " 条.");
    } catch (Exception e) {
        return Result.error(500, "创建失败: " + e.getMessage());
    }
  }

  @PostMapping("/deleteByIds")
  public Result<String> deleteByIds(@RequestParam List<String> ids) {
    try {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("删除时ID不能为空");
        }
        Integer effectedNum = userService.batchDelete(ids);
        if (0 == effectedNum) {
            throw new BusinessException("删除失败");
        }
        return Result.success("删除成功: " + effectedNum + " 条.");
    } catch (Exception e) {
        return Result.error(500, "删除失败: " + e.getMessage());
    }
  }

  @PostMapping("/update")
  public Result<String> update(@RequestBody @Valid UserVO vo) {
    try {
        if (vo == null) {
            throw new BusinessException("请求参数不能为空");
        }
        Integer effectedNum = userService.batchUpdate(java.util.Collections.singletonList(vo));
        if (0 == effectedNum) {
            throw new BusinessException("更新失败");
        }
        return Result.success("更新成功: " + effectedNum + " 条.");
    } catch (Exception e) {
        return Result.error(500, "更新失败: " + e.getMessage());
    }
  }

  @PostMapping("/queryByIds")
  public Result<List<UserVO>> queryByIds(@RequestParam List<String> ids) {
    try {
        List<UserVO> vos = userService.queryByIds(ids);
        return Result.success(vos);
    } catch (Exception e) {
        return Result.error(500, "查询失败: " + e.getMessage());
    }
  }

  @PostMapping("/page")
  public Result<Page<UserVO>> page(@RequestBody PQVo<UserVO> query) {
    try {
        return Result.success(userService.pageByCondition(query));
    } catch (Exception e) {
        return Result.error(500, "分页查询失败: " + e.getMessage());
    }
  }
}
