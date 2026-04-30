package org.example.orderservice.contrller;

import org.example.orderservice.DTO.*;
import org.example.orderservice.client.PaymentClient;
import org.example.orderservice.exception.DuplicateActiveOrderException;
import org.example.orderservice.models.Item;
import org.example.orderservice.models.Order;
import org.example.orderservice.models.TransactionStatus;
import org.example.orderservice.security.CallbackJwtChecker;
import org.example.orderservice.service.BookService;
import org.example.orderservice.service.ItemService;
import org.example.orderservice.service.Mapper;
import org.example.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final BookService bookService;
    private final ItemService itemService;
    private final PaymentClient paymentClient;
    private final CallbackJwtChecker callbackJwtChecker;

    @Value("${orderServiceUrl}")
    private String myUrl;
    @Value("${frontendUrl}")
    private String frontendURL;

    @Autowired
    public OrderController(OrderService orderService, BookService bookService, ItemService itemService, PaymentClient paymentClient, CallbackJwtChecker callbackJwtChecker) {
        this.orderService = orderService;
        this.bookService = bookService;
        this.itemService = itemService;
        this.paymentClient = paymentClient;
        this.callbackJwtChecker = callbackJwtChecker;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody List<ItemDTO> itemDTOS, @AuthenticationPrincipal Jwt jwt) {
        Long amount = bookService.getAmount(itemDTOS);//тут перевіряється чи ціна соответстує дійсності і рахується сума

        List<Item> itemList = Mapper.dtoToItems(itemDTOS);

        Order order = new Order(amount, null, TransactionStatus.CREATED, UUID.fromString(jwt.getSubject()));

        itemList.forEach(i -> i.setOrder(order));
        order.setItems(itemList);

        try {
            orderService.createOder(order);
            itemService.save(itemList);

        } catch (DataAccessException ex) {
            if (itemService.isDuplicateActiveOrder(ex)) {
                throw new DuplicateActiveOrderException(
                        "Active order for this book already exists"
                );
            }
            throw ex;
        }
        return ResponseEntity.ok(Map.of("order_id", order.getId()));

    }


    @PostMapping("/{id}/pay")
    public ResponseEntity<?> pay(@PathVariable("id") Long id) {
        Order order = orderService.getOrderById(id);
//        order.markAsPending(this.orderService);


        StartTransactionResponseDto pay = paymentClient.pay(
                new StartTransactionDto(
                        order.getId(),
                        order.getAmount(),
                        myUrl + "/api/orders/callback", frontendURL));

        return ResponseEntity
                .status(HttpStatus.SEE_OTHER) // 303
                .location(URI.create(pay.getPayment_url()))
                .build();
    }


    @PostMapping("/callback")
    public ResponseEntity<?> callback(@RequestBody CallbackResponse callback) {
        Order order = orderService.getOrderById(callback.getId());
        if (callbackJwtChecker.check(callback)) {
            order.setStatus(TransactionStatus.SUCCESS);
            orderService.update(order);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @GetMapping("my-books")
    public ResponseEntity<?> getMyBayedItems(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                orderService.getItemsByUserId(UUID.fromString(jwt.getSubject()))
                        .stream()
                        .filter(item -> item.getOrder().getStatus().equals(TransactionStatus.SUCCESS))
                        .map(item -> {
                            ItemDTO dto = new ItemDTO(item.getBookId(), item.getName(), item.getPrice());
                            return dto;
                        })
                        .toList()
        );
    }

    @GetMapping("/check")
    public ResponseEntity<?> check(@RequestParam("userId") UUID userId, @RequestParam("bookId") UUID bookId) {
        return ResponseEntity.ok(itemService.check(userId, bookId));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        List<Order> orders = orderService.getOrdersByUserId(UUID.fromString(jwt.getSubject()));
        List<OrderDTO> orderDTOS = orders.stream().map(order -> {
            OrderDTO dto = Mapper.OrderToOrderDTO(order);
            dto.setItems(order.getItems().stream().map(Mapper::ItemToDTO).toList());
            return dto;
        }).toList();
        return ResponseEntity.ok(orderDTOS);
    }
}
