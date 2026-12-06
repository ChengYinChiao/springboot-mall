package com.teiyinkyou.springbootmall.service.impl;

import com.teiyinkyou.springbootmall.dao.OrderDao;
import com.teiyinkyou.springbootmall.dao.ProductDao;
import com.teiyinkyou.springbootmall.dto.BuyItem;
import com.teiyinkyou.springbootmall.dto.CreateOrderRequest;
import com.teiyinkyou.springbootmall.model.Order;
import com.teiyinkyou.springbootmall.model.OrderItem;
import com.teiyinkyou.springbootmall.model.Product;
import com.teiyinkyou.springbootmall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private ProductDao productDao;

    public Order getOrderById(Integer orderId) {
        // 取得 Order table 中的數據
        Order order = orderDao.getOrderById(orderId);

        // 取得 Order_item table 中的數據
        List<OrderItem> orderItemList = orderDao.getOrderItemsByOrderId(orderId);

        // 設定訂單的商品資訊
        order.setOrderItemList(orderItemList);

        return order;
    }

    // 加上 @Transactional 註解確保兩張Table同時新增成功或失敗
    @Transactional
    @Override
    public Integer createOrder(Integer userId, CreateOrderRequest createOrderRequest) {
        int totalAmount = 0;
        List<OrderItem> orderItemList = new ArrayList<>();

        // 計算訂單總金額
        for (BuyItem buyItem : createOrderRequest.getBuyItemList()) {
            // 根據前端所傳過來的 productId 的值，先去資料庫中查詢這個 product 的數據出來
            Product product = productDao.getProductById(buyItem.getProductId());

            // 計算總價錢
            int amount = buyItem.getQuantity() * product.getPrice();
            totalAmount = totalAmount + amount;

            // 把 BuyItem 轉換成 OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(buyItem.getProductId());
            orderItem.setQuantity(buyItem.getQuantity());
            orderItem.setAmount(amount);

            orderItemList.add(orderItem);
        }

        // 創建訂單
        // 先在 Order table 中創建一筆數據出來
        Integer orderId = orderDao.createOrder(userId, totalAmount);

        // 接著到 order_item table 中創建數據出來
        orderDao.createOrderItems(orderId, orderItemList);

        return orderId;
    }
}
