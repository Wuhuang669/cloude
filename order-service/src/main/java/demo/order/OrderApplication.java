package demo.order;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

/** 订单服务从商品服务获取单价，在本进程保存订单快照。 */
@SpringBootApplication
@RestController
public class OrderApplication {
    public record Request(long productId, int quantity) {}
    public record Product(long id, String name, long priceFen) {}
    public record Order(UUID id, Product product, int quantity, long totalFen) {}

    private final Map<UUID, Order> orders = new ConcurrentHashMap<>();
    private final RestTemplate client;

    /** 根据商品服务地址配置客户端，限制连接和读取的等待时间。 */
    public OrderApplication(RestTemplateBuilder builder, @Value("${product.url}") String url) {
        client = builder.rootUri(url).connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(3)).build();
    }

    /** 使用命令行参数启动订单服务。 */
    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }

    /** POST /orders 请求体示例 {"productId":1,"quantity":2}，两项必填。
     * 商品编号须为正，数量为 1 到 99。成功返回 201，参数错误 400，商品不存在 404，依赖异常 503。
     */
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@RequestBody Request request) {
        if (request.productId() <= 0 || request.quantity() < 1 || request.quantity() > 99) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Product product;
        try {
            product = client.getForObject("/products/{id}", Product.class, request.productId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "商品服务不可用", ex);
        }
        if (product == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);

        // 保存成交时的商品信息，后续查询无需再次访问商品服务。
        Order order = new Order(UUID.randomUUID(), product, request.quantity(),
                Math.multiplyExact(product.priceFen(), request.quantity()));
        orders.put(order.id(), order);
        return order;
    }

    /** GET /orders/{id} 按必填 UUID 查询订单，成功返回 200，格式错误 400，不存在 404。 */
    @GetMapping("/orders/{id}")
    public Order find(@PathVariable UUID id) {
        Order order = orders.get(id);
        if (order == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return order;
    }
}
