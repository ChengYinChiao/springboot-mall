package com.teiyinkyou.springbootmall.dao;

import com.teiyinkyou.springbootmall.dto.OrderQueryParams;
import com.teiyinkyou.springbootmall.model.Order;
import com.teiyinkyou.springbootmall.model.OrderItem;

import java.util.List;

public interface OrderDao {

    Integer countOrder(OrderQueryParams orderQueryParams);

    List<Order> getOrders(OrderQueryParams orderQueryParams);

    Order getOrderById(Integer orderId);

    List<OrderItem> getOrderItemsByOrderId(Integer orderId);

    Integer createOrder(Integer useId, Integer totalAmount);

    void createOrderItems(Integer orderId, List<OrderItem> orderItemList);
}
