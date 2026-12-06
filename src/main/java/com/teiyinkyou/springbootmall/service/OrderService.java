package com.teiyinkyou.springbootmall.service;

import com.teiyinkyou.springbootmall.dto.CreateOrderRequest;
import com.teiyinkyou.springbootmall.model.Order;

public interface OrderService {

    Order getOrderById(Integer orderId);

    Integer createOrder(Integer userId, CreateOrderRequest createOrderRequest);
}
