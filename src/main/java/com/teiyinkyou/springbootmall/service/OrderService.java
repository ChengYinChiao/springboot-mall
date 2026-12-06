package com.teiyinkyou.springbootmall.service;

import com.teiyinkyou.springbootmall.dto.CreateOrderRequest;
import com.teiyinkyou.springbootmall.dto.OrderQueryParams;
import com.teiyinkyou.springbootmall.model.Order;

import java.util.List;

public interface OrderService {

    Integer countOrder(OrderQueryParams orderQueryParams);

    List<Order> getOrders(OrderQueryParams orderQueryParams);

    Order getOrderById(Integer orderId);

    Integer createOrder(Integer userId, CreateOrderRequest createOrderRequest);
}
