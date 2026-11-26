CREATE DATABASE fruit_mall_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fruit_mall_demo;

CREATE TABLE t_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(32)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '口令摘要（SHA-256 加盐迭代）',
    salt        VARCHAR(16)  NOT NULL COMMENT '盐值',
    real_name   VARCHAR(32)  DEFAULT NULL COMMENT '姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(64)  DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    role        VARCHAR(16)  NOT NULL DEFAULT 'CUSTOMER' COMMENT 'CUSTOMER顾客/MERCHANT商家/ADMIN管理员',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role (role)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

CREATE TABLE t_shop (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    merchant_id BIGINT       NOT NULL COMMENT '商家用户 id',
    shop_name   VARCHAR(64)  NOT NULL COMMENT '店铺名称',
    logo        VARCHAR(255) DEFAULT NULL COMMENT '店铺 logo',
    intro       VARCHAR(255) DEFAULT NULL COMMENT '店铺简介',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1营业 0停业',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_merchant (merchant_id),
    CONSTRAINT fk_shop_merchant FOREIGN KEY (merchant_id) REFERENCES t_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='店铺表';

CREATE TABLE t_category (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(32) NOT NULL COMMENT '分类名称',
    sort_no     INT         NOT NULL DEFAULT 99 COMMENT '排序号，越小越靠前',
    icon        VARCHAR(64) DEFAULT NULL COMMENT '分类图标',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品分类表';

CREATE TABLE t_product (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    shop_id        BIGINT        NOT NULL COMMENT '所属店铺',
    category_id    BIGINT        NOT NULL COMMENT '所属分类',
    name           VARCHAR(128)  NOT NULL COMMENT '商品名称',
    subtitle       VARCHAR(255)  DEFAULT NULL COMMENT '卖点副标题',
    price          DECIMAL(10, 2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10, 2) DEFAULT NULL COMMENT '划线原价',
    unit           VARCHAR(8)    NOT NULL DEFAULT '份' COMMENT '计量单位',
    stock          INT           NOT NULL DEFAULT 0 COMMENT '库存',
    sales          INT           NOT NULL DEFAULT 0 COMMENT '累计销量',
    origin         VARCHAR(64)   DEFAULT NULL COMMENT '产地',
    description    TEXT          COMMENT '商品详情',
    cover_image    VARCHAR(255)  DEFAULT NULL COMMENT '主图地址',
    shelf_status   TINYINT       NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    create_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_shop (shop_id),
    KEY idx_category (category_id),
    KEY idx_shelf (shelf_status),
    CONSTRAINT fk_product_shop FOREIGN KEY (shop_id) REFERENCES t_shop (id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES t_category (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品表';

CREATE TABLE t_address (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '所属用户',
    receiver    VARCHAR(32)  NOT NULL COMMENT '收货人',
    phone       VARCHAR(20)  NOT NULL COMMENT '联系电话',
    region      VARCHAR(128) NOT NULL COMMENT '省市区',
    detail      VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default  TINYINT      NOT NULL DEFAULT 0 COMMENT '1默认地址',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id),
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES t_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='收货地址表';

CREATE TABLE t_cart_item (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '用户 id',
    product_id  BIGINT   NOT NULL COMMENT '商品 id',
    quantity    INT      NOT NULL DEFAULT 1 COMMENT '数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES t_user (id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES t_product (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='购物车表';

CREATE TABLE t_order (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no         VARCHAR(32)   NOT NULL COMMENT '订单号',
    user_id          BIGINT        NOT NULL COMMENT '下单用户',
    shop_id          BIGINT        NOT NULL COMMENT '所属店铺',
    total_amount     DECIMAL(10, 2) NOT NULL COMMENT '商品金额',
    freight          DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    pay_amount       DECIMAL(10, 2) NOT NULL COMMENT '应付金额',
    status           VARCHAR(16)   NOT NULL COMMENT 'PENDING_PAY/PAID/SHIPPED/FINISHED/CANCELLED',
    receiver_name    VARCHAR(32)   NOT NULL COMMENT '收货人',
    receiver_phone   VARCHAR(20)   NOT NULL COMMENT '联系电话',
    receiver_address VARCHAR(255)  NOT NULL COMMENT '收货地址',
    remark           VARCHAR(255)  DEFAULT NULL COMMENT '订单备注',
    pay_time         DATETIME      DEFAULT NULL COMMENT '支付时间',
    ship_time        DATETIME      DEFAULT NULL COMMENT '发货时间',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_shop (shop_id),
    KEY idx_status (status),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES t_user (id),
    CONSTRAINT fk_order_shop FOREIGN KEY (shop_id) REFERENCES t_shop (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='订单表';

CREATE TABLE t_order_item (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id      BIGINT        NOT NULL COMMENT '订单 id',
    product_id    BIGINT        NOT NULL COMMENT '商品 id',
    product_name  VARCHAR(128)  NOT NULL COMMENT '下单时商品名',
    product_image VARCHAR(255)  DEFAULT NULL COMMENT '下单时商品图',
    price         DECIMAL(10, 2) NOT NULL COMMENT '成交单价',
    quantity      INT           NOT NULL COMMENT '数量',
    subtotal      DECIMAL(10, 2) NOT NULL COMMENT '小计',
    PRIMARY KEY (id),
    KEY idx_order (order_id),
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES t_order (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='订单明细表';
