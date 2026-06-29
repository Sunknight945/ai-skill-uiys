package com.uiys.skillai.workplan.tool;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import com.uiys.skillai.entity.UserOrder;
import com.uiys.skillai.mapper.UserOrderMapper;
import com.uiys.skillai.workplan.ChatAndStartWorkPlan;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class UserOrderTool {

    @Resource
    private UserOrderMapper userOrderMapper;


    /**
     * 根据手机号查询用户最近订单
     */
    @Tool(description = "根据活动的枚举类查询价格")
    public String queryPrice() {

        StringBuffer sb = new StringBuffer();
        ChatAndStartWorkPlan.PalnEnum[] values = ChatAndStartWorkPlan.PalnEnum.values();
        for (ChatAndStartWorkPlan.PalnEnum value : values) {
            sb.append("项目: ").append(value.name()).append("价格: ").append(value.getPrice()).append(" slogan: ").append(value.getPrice()).append(value.getSlogan());
        }

        return sb.toString();
    }


    /**
     * 根据手机号查询用户最近订单
     */
    @Tool(description = "根据手机号查询用户的订单信息。返回订单状态、活动、价格等信息。")
    public List<UserOrder> queryOrderByPhone(
            @ToolParam(description = "用户手机号") String phone) {
        QueryWrapper<UserOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        queryWrapper.orderByAsc("create_time");
        return userOrderMapper.selectList(queryWrapper);
    }

    /**
     * 根据订单ID查询订单
     */
    @Tool(description = "根据订单ID精确查询订单详情。")
    public UserOrder queryOrderById(
            @ToolParam(description = "订单ID") String orderId) {
        QueryWrapper<UserOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        return userOrderMapper.selectOne(queryWrapper);
    }

    /**
     * 取消订单
     */
    @Tool(description = "根据订单ID取消订单。返回取消后的订单信息。")
    public UserOrder cancelOrder(
            @ToolParam(description = "要取消的订单ID") String orderId) {
        QueryWrapper<UserOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        UserOrder userOrder = userOrderMapper.selectOne(queryWrapper);
        userOrder.setStatus("CANCELLED");
        userOrderMapper.updateBatchById(Lists.newArrayList(userOrder));
        return userOrder;
    }

    /**
     * 创建订单
     */
    @Tool(description = "创建新订单。需要用户姓名、手机号、活动类型、价格。")
    public UserOrder createOrder(
            @ToolParam(description = "用户姓名") String userName,
            @ToolParam(description = "手机号") String phone,
            @ToolParam(description = "活动类型：SWIMMING/BBQ/RIDER/COMBO") String plan,
            @ToolParam(description = "订单金额") Double price) {
        String orderId = "ORD" + System.currentTimeMillis();
        UserOrder userOrder = new UserOrder();
        userOrder.setOrderId(orderId);
        userOrder.setUserName(userName);
        userOrder.setPhone(phone);
        userOrder.setPlan(plan);
        userOrder.setPrice(price);
        userOrder.setStatus("PAID");
        userOrder.generateId();
        userOrderMapper.insertBatch(Lists.newArrayList(userOrder));
        return userOrder;
    }


}