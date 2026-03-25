package com.example.satoken.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.satoken.entity.Order;
import com.example.satoken.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    public Order createOrder(OrderRequest request) {
        // 1. 从session获取当前租户ID（认证层）
        Long tenantId = (Long) StpUtil.getSession().get("tenantId");

        // 2. 构建订单实体
        Order order = new Order();
        order.setTenantId(tenantId);  // 绑定租户
        order.setOrderNo(generateOrderNo());
        order.setAmount(request.getAmount());
        order.setStatus(0);

        // 3. 插入数据库（数据层：拦截器确保隔离）
        orderMapper.insert(order);

        return order;
    }

    public List<Order> listByStatus(String status) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        return orderMapper.selectList(wrapper);
    }

    public void deleteOrder(Long orderId) {
        orderMapper.deleteById(orderId);
    }

    public void batchDelete(List<Long> orderIds) {
        // 先查询属于当前租户的订单ID（安全做法）
        Long tenantId = (Long) StpUtil.getSession().get("tenantId");
        List<Long> validOrderIds = orderMapper.selectList(
            new QueryWrapper<Order>()
                .eq("tenant_id", tenantId)
                .in("id", orderIds)
        ).stream().map(Order::getId).collect(Collectors.toList());

        // 再删除
        orderMapper.deleteBatchIds(validOrderIds);
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static class OrderRequest {
        private java.math.BigDecimal amount;

        public java.math.BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(java.math.BigDecimal amount) {
            this.amount = amount;
        }
    }
}
