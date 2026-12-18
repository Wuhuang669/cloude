package demo.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** 商品服务维护示例商品和以分为单位的单价。 */
@SpringBootApplication
@RestController
public class ProductApplication {
    public record Product(long id, String name, long priceFen) {}

    /** 使用命令行参数启动商品服务。 */
    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
    }

    /** GET /products/{id} 按必填路径编号查询，成功返回 200，商品不存在返回 404。 */
    @GetMapping("/products/{id}")
    public Product find(@PathVariable long id) {
        if (id == 1) return new Product(1, "键盘", 19900);
        if (id == 2) return new Product(2, "鼠标", 5900);
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
