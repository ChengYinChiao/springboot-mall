package com.teiyinkyou.springbootmall.service.impl;

import com.teiyinkyou.springbootmall.dao.OrderDao;
import com.teiyinkyou.springbootmall.dao.ProductDao;
import com.teiyinkyou.springbootmall.dao.UserDao;
import com.teiyinkyou.springbootmall.dto.BuyItem;
import com.teiyinkyou.springbootmall.dto.CreateOrderRequest;
import com.teiyinkyou.springbootmall.dto.OrderQueryParams;
import com.teiyinkyou.springbootmall.model.Order;
import com.teiyinkyou.springbootmall.model.OrderItem;
import com.teiyinkyou.springbootmall.model.Product;
import com.teiyinkyou.springbootmall.model.User;
import com.teiyinkyou.springbootmall.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderServiceImpl implements OrderService {

    private final static Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderDao orderDao;

    @Autowired
    private ProductDao productDao;

    @Autowired
    private UserDao userDao;


    @Override
    public Integer countOrder(OrderQueryParams orderQueryParams) {
        return orderDao.countOrder(orderQueryParams);
    }

    @Override
    public List<Order> getOrders(OrderQueryParams orderQueryParams) {
        List<Order> orderList = orderDao.getOrders(orderQueryParams);

        for (Order order : orderList) {
            List<OrderItem> orderItemList = orderDao.getOrderItemsByOrderId(order.getOrderId());

            order.setOrderItemList(orderItemList);
        }

        return orderList;
    }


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

        // 檢查 user 是否存在
        User user = userDao.getUserById(userId);

        if (user == null) {
            log.warn("該 user {} 不存在", userId);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        int totalAmount = 0;
        List<OrderItem> orderItemList = new ArrayList<>();

        // 計算訂單總金額
        for (BuyItem buyItem : createOrderRequest.getBuyItemList()) {
            // 根據前端所傳過來的 productId 的值，先去資料庫中查詢這個 product 的數據出來
            Product product = productDao.getProductById(buyItem.getProductId());


            // 檢查 product 是否存在、庫存是否足夠
            if (product == null) {
                log.warn("商品 {} 不存在", buyItem.getProductId());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            } else if (product.getStock() < buyItem.getQuantity()) {
                log.warn("商品 {} 庫存數量不足，無法購買。剩餘庫存 {} ，欲購買數量 {}",
                        buyItem.getProductId(), product.getStock(), buyItem.getQuantity());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }

            // 扣除商品庫存
            productDao.updateStock(product.getProductId(), product.getStock() - buyItem.getQuantity());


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
