# 水果商城系统

Spring Boot、MyBatis 和 Thymeleaf 的 Java Web 课设样例。使用 JDK 17、Maven 3.9 和 MySQL 8，默认数据库为 fruit_mall_demo。在项目根目录打开 MySQL 客户端。

## 运行

~~~powershell
mysql --default-character-set=utf8mb4 -u root -p
~~~

在 MySQL 提示符下执行以下命令。

~~~sql
SOURCE sql/schema.sql
SOURCE sql/teaching-data.sql
~~~

回到 PowerShell，设置连接本地 MySQL 的凭据并启动应用。

~~~powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = Read-Host "MySQL 用户密码" -MaskInput
mvn spring-boot:run
~~~

打开 http://127.0.0.1:8080/ 。可通过 APP_PORT 更改端口，通过 DB_HOST、DB_PORT、DB_NAME 更改数据库地址和名称。注册一个顾客账号，用两件示例商品练习购物车和下单。核对数量乘单价之后的订单金额。

控制器和自定义业务逻辑位于 src/main/java/，MyBatis SQL 位于 src/main/resources/mapper/，页面模板位于 src/main/resources/templates/。
