# vueshop 商城后端

为 Vue 商城前端提供完整的 Spring Boot 后端接口。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| Spring Boot | 3.5.14 |
| JDK | 17 |
| MyBatis-Plus | 3.5.8 |
| MySQL | 8.0 |
| Redis | 7.x |
| JWT (jjwt) | 0.12.6 |
| Spring Security | 6.x |

## 模块

- 用户中心：注册 / 登录（JWT）/ 个人信息
- 商品展示：分页查询 / 分类过滤 / 关键词搜索 / 详情
- 商品分类：分类树
- 购物车：增删改查，Redis Hash 为主存储 + 同步落库 MySQL（Redis 不可用自动降级）
- 订单：购物车下单 / 立即购买 / 详情 / 列表 / 取消 / 删除，事务扣减与恢复库存
- 收货地址：增删改查 + 默认地址

## 目录结构

```
src/main/java/com/vueshop/
├── VueshopApplication.java   # 启动类（@MapperScan）
├── common/                   # Result / BusinessException / GlobalExceptionHandler
├── config/                   # SecurityConfig / MybatisPlusConfig
├── security/                 # JwtUtil / JwtAuthenticationFilter / SecurityUtils
├── entity/                   # 7 张表实体
├── mapper/                   # MyBatis-Plus Mapper
├── dto/                      # 请求参数
├── vo/                       # 响应视图
├── service/ + impl/          # 业务逻辑
└── controller/               # REST 接口
```

## 环境准备

1. JDK 17+、Maven 3.9+、MySQL 8.0、Redis 7.x。
2. 创建数据库与初始化数据：

   ```bash
   mysql -uroot -p < sql/schema.sql
   mysql -uroot -p < sql/data.sql
   ```

3. 按需修改 `src/main/resources/application.yml` 中的数据库账号密码与 Redis 地址。

## 启动

```bash
mvn spring-boot:run
```

后端默认端口 **8081**，前端（Vue dev server）默认 8080，已在 CORS 中放行 `http://localhost:8080`。

## 接口约定

统一响应格式：

```json
{ "code": 200, "msg": "success", "data": ... }
```

| 状态码 | 含义 |
| --- | --- |
| 200 | 成功 |
| 400 | 业务/参数错误 |
| 401 | 未登录或登录已过期 |
| 403 | 无权限 |
| 500 | 服务器内部错误 |

### 认证（公开）

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| POST | /user/register | 注册，body: `{username, password, phone, email}` |
| POST | /user/login | 登录，body: `{username, password}`，返回 `data` 为 JWT 字符串 |
| GET | /user/info | 当前用户信息（需登录） |

### 商品 / 分类（公开只读）

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | /product?categoryId=&keyword=&page=&size= | 分页查询上架商品 |
| GET | /product/{id} | 商品详情 |
| GET | /category/tree | 分类树 |
| GET | /category | 分类平铺列表 |

### 购物车（需登录，Header: `Authorization: Bearer <token>`）

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | /cart | 购物车列表 |
| POST | /cart | 添加，body: `{productId, quantity}` |
| PUT | /cart/{productId} | 更新数量/选中，body: `{quantity?, isSelected?}` |
| DELETE | /cart/{productId} | 删除 |

### 收货地址（需登录）

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | /address | 列表 |
| POST | /address | 新增，body: `{recipientName, phone, detailAddress, isDefault?}` |
| PUT | /address/{id} | 修改 |
| DELETE | /address/{id} | 删除 |
| PUT | /address/{id}/default | 设为默认 |

### 订单（需登录）

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| POST | /order/create | 购物车下单，body: `{addressId, remark?, items:[{productId, quantity, cartItemId?}]}` |
| POST | /order/buyNow | 立即购买（仅一件商品，不经过购物车），body 同创建订单 |
| GET | /order/detail/{orderId} | 订单详情 |
| GET | /order/list?page=1&size=10&status= | 订单列表（状态可选：待付款/已支付/已发货/已完成/已取消） |
| PUT | /order/cancel/{orderId} | 取消待付款订单并恢复库存 |
| DELETE | /order/delete/{orderId} | 删除已取消或已完成订单 |

## 关键设计说明

- **购物车**：Redis Hash `cart:{userId}`（field=productId，value=JSON），读写 Redis，写操作同步落库 MySQL；Redis 不可用或为空时自动从 MySQL 重建，保证数据不丢失。
- **订单状态**：使用中文字符串 `待付款` / `已支付` / `已发货` / `已完成` / `已取消`，与 `orders.status` 枚举一致。
- **库存**：`IProductService.updateStock(productId, changeAmount)` 统一处理，下单传负数扣减，取消订单传正数恢复；库存不足抛业务异常。
- **事务**：`createOrder`、`cancelOrder`、`deleteOrder` 均标注 `@Transactional`，订单、订单项、库存和购物车操作同事务提交或回滚。
- **密码**：BCrypt 加密存储。
- **相对课件原始 SQL 的修正**：`order_item` 外键由指向不存在的 `order` 表改为 `orders`；`orders` 表新增 `remark` 字段保存订单留言。
