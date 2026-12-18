# cloude 微服务入门

使用 JDK 17 和 Spring Boot 3.5.16。用 IDEA 打开根 pom.xml，加载 Maven 项目后依次运行 ProductApplication 和 OrderApplication。也可以在根目录执行 mvn package，然后在两个终端分别运行以下命令。

```powershell
java -jar product-service/target/product-service-1.0-SNAPSHOT.jar
java -jar order-service/target/order-service-1.0-SNAPSHOT.jar
```

## 用 PowerShell 体验下单

```powershell
Invoke-RestMethod http://localhost:8081/products/1
$order = Invoke-RestMethod http://localhost:8082/orders -Method Post -ContentType application/json -Body '{"productId":1,"quantity":2}'
Invoke-RestMethod "http://localhost:8082/orders/$($order.id)"
```

商品服务提供键盘（编号 1，199 元）和鼠标（编号 2，59 元）。订单服务通过 HTTP 获取商品单价，购买两把键盘应返回 totalFen 为 39800，金额单位为分。可用环境变量 PRODUCT_URL 指定商品服务地址。

数量范围为 1 到 99，越界返回 400。未知商品返回 404。停止商品服务后，新下单返回 503，已有订单仍可查询。订单保存在内存中，重启订单服务后清空。
