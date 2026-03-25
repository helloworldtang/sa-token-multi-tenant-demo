package com.example.satoken.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.example.satoken.entity.Order;
import com.example.satoken.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 认证层：需要登录
    @SaCheckLogin
    // 授权层：只有admin和finance能查看订单
    @SaCheckRole(value = {"admin", "finance"}, mode = cn.dev33.satoken.annotation.SaMode.OR)
    @GetMapping("/list")
    public Map<String, Object> listOrders(@RequestParam(required = false) String status) {
        // 数据层：MyBatis拦截器自动加tenant_id
        List<Order> orders = orderService.listByStatus(status);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", orders);
        return result;
    }

    @SaCheckLogin
    @SaCheckRole("admin")
    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody OrderService.OrderRequest request) {
        Order order = orderService.createOrder(request);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "创建成功");
        result.put("data", order);
        return result;
    }

    @SaCheckLogin
    @SaCheckRole("admin")
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "删除成功");
        return result;
    }

    @SaCheckLogin
    @SaCheckRole("admin")
    @DeleteMapping("/batch-delete")
    public Map<String, Object> batchDelete(@RequestBody List<Long> orderIds) {
        orderService.batchDelete(orderIds);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "批量删除成功");
        return result;
    }
}
