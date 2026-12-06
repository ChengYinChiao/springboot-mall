package com.teiyinkyou.springbootmall.service;

import com.teiyinkyou.springbootmall.dto.CreateOrderRequest;

public interface OrderService {

    Integer createOrder(Integer userId, CreateOrderRequest createOrderRequest);
}
