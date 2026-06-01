drop database shipping;
create database shipping;
use shipping;

-- 1. customers
create table customers (
    customer_id      int auto_increment primary key,
    first_name       varchar(30)  not null,
    last_name        varchar(30)  not null,
    company_name     varchar(50)  null,
    customer_type    varchar(20)  not null,
    membership_level varchar(20)  default 'regular',
    phone            varchar(20)  not null,
    email            varchar(50)  unique not null,
    city             varchar(30)  not null,
    country          varchar(30)  not null,

    check (customer_type    in ('personal','business')),
    check (membership_level in ('regular','premium','vip','guest'))
);

-- 2. recipients
create table recipients (
    recipient_id int auto_increment primary key,
    first_name   varchar(30)  not null,
    last_name    varchar(30)  not null,
    phone        varchar(20)  not null,
    email        varchar(50)  unique not null,
    full_address varchar(100) not null,
    city         varchar(30)  not null,
    country      varchar(30)  not null
);

-- 3. stores
create table stores (
    store_id   int auto_increment primary key,
    store_name varchar(50) not null,
    phone      varchar(20) not null,
    email      varchar(50) unique not null,
    city       varchar(30) not null,
    country    varchar(30) not null
);

-- 4. internal rates (kurdish city to city, weight-based)
create table internal_rates (
    rate_id        int auto_increment primary key,
    origin_city    varchar(30)   not null,
    dest_city      varchar(30)   not null,
    min_weight_kg  decimal(10,2) not null default 0,
    max_weight_kg  decimal(10,2) not null,
    delivery_fee   decimal(10,2) not null default 0.00,
    currency       varchar(10)   default 'IQD',

    check (delivery_fee   >= 0),
    check (max_weight_kg  >  min_weight_kg),
    check (currency in ('IQD','USD'))
);

-- 5. external rates (international to iraq, transport-based)
create table external_rates (
    rate_id          int auto_increment primary key,
    origin_country   varchar(30)   not null,
    dest_country     varchar(30)   not null default 'iraq',
    transport_method varchar(20)   not null,
    min_weight_kg    decimal(10,2) not null default 0,
    max_weight_kg    decimal(10,2) not null,
    delivery_fee     decimal(10,2) not null,
    currency         varchar(10)   default 'USD',

    check (transport_method in ('air','land','sea')),
    check (delivery_fee  >= 0),
    check (max_weight_kg >  min_weight_kg),
    check (currency in ('IQD','USD'))
);

-- 6. orders
create table orders (
    order_id             int auto_increment primary key,
    customer_id          int not null,
    recipient_id         int not null,
    store_id             int not null,
    order_date           date not null,
    total_weight         decimal(10,2) not null,
    total_cost           decimal(10,2) not null,
    cost_currency        varchar(10)   default 'USD',
    order_status         varchar(20)   default 'processing',
    special_instructions varchar(200)  null,
    discount             decimal(10,2) default 0.00,
    created_at           timestamp     default current_timestamp,

    foreign key (customer_id)  references customers(customer_id),
    foreign key (recipient_id) references recipients(recipient_id),
    foreign key (store_id)     references stores(store_id),

    check (total_weight  > 0),
    check (total_cost   >= 0),
    check (discount     >= 0),
    check (cost_currency in ('USD','IQD')),
    check (order_status  in ('processing','shipped','delivered','cancelled'))
);

-- 7. parcels
create table parcels (
    parcel_id      int auto_increment primary key,
    order_id       int           not null,
    description    varchar(100)  not null,
    weight         decimal(10,2) not null,
    weight_unit    varchar(5)    default 'kg',
    fragile        char(1)       default 'n',
    declared_value decimal(10,2) not null,
    value_currency varchar(10)   default 'USD',
    quantity       int           default 1,

    foreign key (order_id) references orders(order_id),

    check (weight         > 0),
    check (declared_value >= 0),
    check (quantity       > 0),
    check (weight_unit    in ('kg','lb')),
    check (value_currency in ('USD','IQD')),
    check (fragile        in ('y','n'))
);

-- 8. delivery agents
create table delivery_agents (
    agent_id     int auto_increment primary key,
    first_name   varchar(30) not null,
    last_name    varchar(30) not null,
    phone        varchar(20) not null,
    vehicle_type varchar(20),
    city         varchar(30),
    status       varchar(20) default 'available',

    check (vehicle_type in ('motorcycle','car','van','truck')),
    check (status       in ('available','busy','off duty'))
);

-- 9. shipments
create table shipments (
    shipment_id        int auto_increment primary key,
    order_id           int           not null,
    internal_rate_id   int           null,
    external_rate_id   int           null,
    tracking_number    varchar(30)   unique,
    ship_date          date          not null,
    estimated_delivery date,
    shipment_status    varchar(20)   default 'processing',
    shipment_type      varchar(20)   not null,
    delivery_type      varchar(20)   not null,
    transport_method   varchar(20)   null,
    priority_level     varchar(20)   default 'normal',
    internal_fee       decimal(10,2) not null default 0.00,
    external_fee       decimal(10,2) not null default 0.00,
    delivery_fee       decimal(10,2) not null,
    fee_currency       varchar(10)   default 'IQD',
    created_at         timestamp     default current_timestamp,

    foreign key (order_id)         references orders(order_id),
    foreign key (internal_rate_id) references internal_rates(rate_id),
    foreign key (external_rate_id) references external_rates(rate_id),

    check (shipment_status  in ('processing','shipped','in transit','delivered','cancelled')),
    check (shipment_type    in ('internal','external')),
    check (delivery_type    in ('home','pickup')),
    check (transport_method is null or transport_method in ('air','land','sea')),
    check (priority_level   in ('normal','express','urgent')),
    check (internal_fee    >= 0),
    check (external_fee    >= 0),
    check (delivery_fee    >= 0),
    check (fee_currency     in ('IQD','USD'))
);
-- 10. tracking updates
create table tracking_updates (
    tracking_id  int auto_increment primary key,
    shipment_id  int          not null,
    location     varchar(50)  not null,
    status       varchar(30)  not null,
    update_date  date         not null,
    remarks      varchar(100),

    foreign key (shipment_id) references shipments(shipment_id),

    check (status in ('processing','in transit','delivered','cancelled'))
);

-- 11. payments
create table payments (
    payment_id            int auto_increment primary key,
    order_id              int           not null,
    amount                decimal(12,2) not null,
    payment_currency      varchar(10)   default 'IQD',
    exchange_rate         decimal(10,2),
    payment_method        varchar(20)   not null,
    payment_status        varchar(20)   default 'pending',
    payment_date          date          not null,
    transaction_reference varchar(50)   unique,
    created_at            timestamp     default current_timestamp,

    foreign key (order_id) references orders(order_id),

    check (amount >= 0),
    check (payment_currency in ('IQD','USD')),
    check (payment_method   in ('card','cash','paypal')),
    check (payment_status   in ('pending','paid','failed','refunded'))
);

-- 12. shipment assignments
create table shipment_assignments (
    assignment_id     int auto_increment primary key,
    shipment_id       int         not null,
    agent_id          int         not null,
    assigned_date     date        not null,
    assignment_status varchar(20) default 'assigned',

    foreign key (shipment_id) references shipments(shipment_id),
    foreign key (agent_id)    references delivery_agents(agent_id),

    check (assignment_status in ('assigned','completed','cancelled'))
);
-- 13. Employees
create table employees (
    employee_id int auto_increment primary key,
    first_name varchar(30) not null,
    last_name varchar(30) not null,
    username varchar(30) unique,
    password varchar(50),
    phone varchar(20),
    email varchar(50),
    job_title varchar(40) not null,
    department varchar(40) not null,
    salary decimal(10,2) default 0,
    work_hours int default 0,
    system_role varchar(20) null,
    status varchar(20) default 'active',
    created_at timestamp default current_timestamp,
    check (system_role in ('superadmin','admin') or system_role is null)
);



-- 14 Return requests
alter table customers add column image_path varchar(300) null;
alter table delivery_agents add column image_path varchar(300) null;

create table return_requests (
    return_id      int auto_increment primary key,
    order_id       int not null,
    reason         varchar(200),
    image_path     varchar(300),
    request_date   date not null,
    status         varchar(20) default 'pending',

    foreign key (order_id) references orders(order_id),
    check (status in ('pending','approved','rejected'))
);
drop table return_requests;

-- insert customers
insert into customers (first_name, last_name, company_name, customer_type, membership_level, phone, email, city, country) values
('zara',    'dara',    null,                   'personal', 'vip',     '07701234567',    'zara.dara@gmail.com',        'sulaymaniyah', 'iraq'),
('ali',     'hassan',  null,                   'personal', 'regular', '07502345678',    'ali.hassan@gmail.com',       'erbil',        'iraq'),
('sara',    'karim',   null,                   'personal', 'premium', '07803456789',    'sara.karim@gmail.com',       'duhok',        'iraq'),
('omar',    'salih',   'salih electronics',    'business', 'vip',     '07704567890',    'sales@salihelectronics.com', 'baghdad',      'iraq'),
('dilan',   'ahmed',   'dilan fashion store',  'business', 'premium', '07705678901',    'contact@dilanfashion.com',   'sulaymaniyah', 'iraq'),
('michael', 'lee',     null,                   'personal', 'regular', '+971501234567',  'michael.lee@gmail.com',      'dubai',        'uae'),
('ayla',    'demir',   null,                   'personal', 'regular', '+905551112233',  'ayla.demir@gmail.com',       'istanbul',     'turkey'),
('john',    'smith',   'smith trading ltd',    'business', 'premium', '+442071234567',  'john@smithtrading.co.uk',    'london',       'uk'),
('emma',    'wilson',  null,                   'personal', 'guest',   '+12025550123',   'emma.wilson@gmail.com',      'new york',     'usa'),
('chen',    'wei',     'wei import company',   'business', 'vip',     '+8613812345678', 'chen@weiimports.cn',         'beijing',      'china');

-- insert recipients
insert into recipients (first_name, last_name, phone, email, full_address, city, country) values
('rana',    'hassan',  '07701111111', 'rana.hassan@gmail.com',  '12 bakhtiari st, near azadi park', 'sulaymaniyah', 'iraq'),
('karwan',  'ali',     '07702222222', 'karwan.ali@gmail.com',   '45 100m st, ankawa',               'erbil',        'iraq'),
('shilan',  'omar',    '07703333333', 'shilan.omar@gmail.com',  '7 zakho rd, barzan district',      'duhok',        'iraq'),
('ahmed',   'karim',   '07704444444', 'ahmed.karim@gmail.com',  '88 rasheed st, bab al-muadham',    'baghdad',      'iraq'),
('nadia',   'salih',   '07705555555', 'nadia.salih@gmail.com',  '3 sarchinar blvd',                 'sulaymaniyah', 'iraq'),
('luqman',  'hamid',   '07706666666', 'luqman.hamid@gmail.com', '21 kirkuk rd',                     'sulaymaniyah', 'iraq'),
('hana',    'aziz',    '07707777777', 'hana.aziz@gmail.com',    '5 pramerd district',               'sulaymaniyah', 'iraq'),
('dara',    'mustafa', '07708888888', 'dara.mustafa@gmail.com', '99 gulan st',                      'erbil',        'iraq'),
('solin',   'nawzad',  '07709999999', 'solin.nawzad@gmail.com', '14 mam khalid st',                 'duhok',        'iraq'),
('twana',   'rasul',   '07700000000', 'twana.rasul@gmail.com',  '60 july 14th st',                  'baghdad',      'iraq');

-- insert stores
insert into stores (store_name, phone, email, city, country) values
('sulaymaniyah main branch', '07711000001', 'suly@shippingco.com',    'sulaymaniyah', 'iraq'),
('erbil branch',             '07711000002', 'erbil@shippingco.com',   'erbil',        'iraq'),
('duhok branch',             '07711000003', 'duhok@shippingco.com',   'duhok',        'iraq'),
('baghdad branch',           '07711000004', 'baghdad@shippingco.com', 'baghdad',      'iraq'),
('dubai office',             '+97141000005','dubai@shippingco.com',   'dubai',        'uae');

-- insert internal rates (city to city, weight bands)
insert into internal_rates (origin_city, dest_city, min_weight_kg, max_weight_kg, delivery_fee, currency) values
('sulaymaniyah', 'erbil',         0,  2,  3000, 'IQD'),
('sulaymaniyah', 'erbil',         2,  5,  5000, 'IQD'),
('sulaymaniyah', 'erbil',         5, 20,  8000, 'IQD'),
('sulaymaniyah', 'duhok',         0,  2,  4000, 'IQD'),
('sulaymaniyah', 'duhok',         2,  5,  6500, 'IQD'),
('sulaymaniyah', 'duhok',         5, 20, 10000, 'IQD'),
('sulaymaniyah', 'baghdad',       0,  2,  5000, 'IQD'),
('sulaymaniyah', 'baghdad',       2,  5,  8000, 'IQD'),
('sulaymaniyah', 'baghdad',       5, 20, 13000, 'IQD'),
('erbil',        'sulaymaniyah',  0,  2,  3000, 'IQD'),
('erbil',        'sulaymaniyah',  2,  5,  5000, 'IQD'),
('erbil',        'duhok',         0,  2,  2500, 'IQD'),
('erbil',        'duhok',         2,  5,  4000, 'IQD'),
('erbil',        'baghdad',       0,  2,  5000, 'IQD'),
('erbil',        'baghdad',       2,  5,  8000, 'IQD'),
('duhok',        'sulaymaniyah',  0,  2,  4000, 'IQD'),
('duhok',        'erbil',         0,  2,  2500, 'IQD'),
('baghdad',      'sulaymaniyah',  0,  2,  5000, 'IQD'),
('baghdad',      'erbil',         0,  2,  5000, 'IQD');

-- insert external rates (country to iraq)
insert into external_rates (origin_country, dest_country, transport_method, min_weight_kg, max_weight_kg, delivery_fee, currency) values
('china',  'iraq', 'air',  0,  1,  8.00, 'USD'),
('china',  'iraq', 'air',  1,  5, 14.00, 'USD'),
('china',  'iraq', 'air',  5, 20, 25.00, 'USD'),
('china',  'iraq', 'land', 0,  5,  6.00, 'USD'),
('china',  'iraq', 'land', 5, 20, 12.00, 'USD'),
('turkey', 'iraq', 'land', 0,  5,  5.00, 'USD'),
('turkey', 'iraq', 'land', 5, 20,  9.00, 'USD'),
('turkey', 'iraq', 'air',  0,  5,  7.00, 'USD'),
('uk',     'iraq', 'air',  0,  1, 12.00, 'USD'),
('uk',     'iraq', 'air',  1,  5, 20.00, 'USD'),
('uk',     'iraq', 'air',  5, 20, 35.00, 'USD'),
('uae',    'iraq', 'air',  0,  5,  7.00, 'USD'),
('uae',    'iraq', 'air',  5, 20, 13.00, 'USD'),
('uae',    'iraq', 'land', 0,  5,  4.00, 'USD'),
('usa',    'iraq', 'air',  0,  1, 15.00, 'USD'),
('usa',    'iraq', 'air',  1,  5, 28.00, 'USD'),
('usa',    'iraq', 'sea',  0, 20, 18.00, 'USD');

-- insert delivery agents
insert into delivery_agents (first_name, last_name, phone, vehicle_type, city, status) values
('soran',    'hussein', '07711100001', 'motorcycle', 'sulaymaniyah', 'available'),
('hiwa',     'jamal',   '07711100002', 'car',        'sulaymaniyah', 'available'),
('rebwar',   'aziz',    '07711100003', 'van',        'erbil',        'available'),
('sirwan',   'karim',   '07711100004', 'motorcycle', 'erbil',        'busy'),
('bakhtiar', 'omar',    '07711100005', 'car',        'duhok',        'available'),
('shaho',    'rashid',  '07711100006', 'truck',      'baghdad',      'available'),
('daban',    'salih',   '07711100007', 'motorcycle', 'sulaymaniyah', 'off duty'),
('peshawa',  'mustafa', '07711100008', 'van',        'sulaymaniyah', 'available');

-- insert orders
insert into orders (customer_id, recipient_id, store_id, order_date, total_weight, total_cost, cost_currency, order_status, special_instructions, discount) values
(1,  1,  1, '2025-01-10', 2.50,  45000, 'IQD', 'delivered',  null,                              0),
(2,  2,  2, '2025-01-12', 1.20,  20000, 'IQD', 'delivered',  'leave at door if no answer',      0),
(3,  3,  3, '2025-01-15', 5.00,  80000, 'IQD', 'delivered',  null,                              5000),
(4,  4,  4, '2025-01-18', 10.00, 35.00, 'USD', 'shipped',    'fragile items handle with care',  0),
(5,  5,  1, '2025-01-20', 3.00,  55000, 'IQD', 'processing', null,                              0),
(1,  6,  1, '2025-01-22', 0.80,  15000, 'IQD', 'shipped',    null,                              0),
(8,  7,  1, '2025-01-25', 4.50,  28.00, 'USD', 'processing', 'customer will call ahead',        0),
(10, 8,  2, '2025-01-28', 8.00,  42.00, 'USD', 'processing', null,                              3.00),
(2,  9,  3, '2025-02-01', 1.50,  25000, 'IQD', 'processing', null,                              0),
(5,  10, 1, '2025-02-03', 6.00,  90000, 'IQD', 'processing', 'business delivery weekdays only', 10000);

-- insert parcels
insert into parcels (order_id, description, weight, weight_unit, fragile, declared_value, value_currency, quantity) values
(1,  'women clothing',        2.50, 'kg', 'n', 30.00,  'USD', 3),
(2,  'phone accessories',     1.20, 'kg', 'n', 15.00,  'USD', 2),
(3,  'glass home decor',      5.00, 'kg', 'y', 60.00,  'USD', 4),
(4,  'electronic components', 6.00, 'kg', 'y', 200.00, 'USD', 1),
(4,  'spare parts',           4.00, 'kg', 'n', 80.00,  'USD', 5),
(5,  'fabric rolls',          3.00, 'kg', 'n', 40.00,  'USD', 2),
(6,  'cosmetics',             0.80, 'kg', 'n', 20.00,  'USD', 6),
(7,  'books',                 4.50, 'kg', 'n', 50.00,  'USD', 8),
(8,  'computer parts',        8.00, 'kg', 'y', 350.00, 'USD', 2),
(9,  'kids toys',             1.50, 'kg', 'n', 25.00,  'USD', 3),
(10, 'shoes',                 3.50, 'kg', 'n', 70.00,  'USD', 4),
(10, 'bags',                  2.50, 'kg', 'n', 55.00,  'USD', 2);

-- insert shipments
insert into shipments (order_id, internal_rate_id, external_rate_id, tracking_number, ship_date, estimated_delivery, shipment_status, shipment_type, delivery_type, transport_method, priority_level, internal_fee, external_fee, delivery_fee, fee_currency) values
(1,  1,    null, 'TRK-2025-000001', '2025-01-10', '2025-01-12', 'delivered',  'internal', 'home',   null,  'normal',  3000, 0,     3000,  'IQD'),
(2,  10,   null, 'TRK-2025-000002', '2025-01-12', '2025-01-13', 'delivered',  'internal', 'home',   null,  'normal',  3000, 0,     3000,  'IQD'),
(3,  4,    null, 'TRK-2025-000003', '2025-01-15', '2025-01-17', 'delivered',  'internal', 'home',   null,  'express', 4000, 0,     4000,  'IQD'),
(4,  null, 3,    'TRK-2025-000004', '2025-01-18', '2025-01-25', 'shipped',    'external', 'pickup', 'air', 'normal',  0,    25.00, 25.00, 'USD'),
(5,  1,    null, 'TRK-2025-000005', '2025-01-20', '2025-01-22', 'processing', 'internal', 'home',   null,  'normal',  3000, 0,     3000,  'IQD'),
(6,  null, null, 'TRK-2025-000006', '2025-01-22', '2025-01-23', 'shipped',    'internal', 'pickup', null,  'normal',  0,    0,     0,     'IQD'),
(7,  1,    9,    'TRK-2025-000007', '2025-01-25', '2025-02-05', 'processing', 'external', 'home',   'air', 'express', 3000, 12.00, 12.00, 'USD'),
(8,  null, 3,    'TRK-2025-000008', '2025-01-28', '2025-02-10', 'processing', 'external', 'pickup', 'air', 'normal',  0,    25.00, 25.00, 'USD'),
(9,  4,    null, 'TRK-2025-000009', '2025-02-01', '2025-02-03', 'processing', 'internal', 'home',   null,  'normal',  4000, 0,     4000,  'IQD'),
(10, 1,    null, 'TRK-2025-000010', '2025-02-03', '2025-02-05', 'processing', 'internal', 'home',   null,  'urgent',  3000, 0,     3000,  'IQD');

-- insert tracking updates
insert into tracking_updates (shipment_id, location, status, update_date, remarks) values
(1, 'sulaymaniyah branch',  'processing', '2025-01-10', 'order received and packed'),
(1, 'sulaymaniyah branch',  'in transit', '2025-01-11', 'picked up by agent soran'),
(1, 'erbil branch',         'delivered',  '2025-01-12', 'delivered to recipient'),
(2, 'erbil branch',         'processing', '2025-01-12', 'order received'),
(2, 'erbil - ankawa',       'delivered',  '2025-01-13', 'left at door per request'),
(3, 'sulaymaniyah branch',  'processing', '2025-01-15', 'fragile packed with extra foam'),
(3, 'duhok branch',         'in transit', '2025-01-16', 'in transit'),
(3, 'duhok branch',         'delivered',  '2025-01-17', 'delivered successfully'),
(4, 'dubai office',         'processing', '2025-01-18', 'awaiting airline manifest'),
(4, 'dubai airport',        'in transit', '2025-01-20', 'departed dubai'),
(4, 'sulaymaniyah airport', 'in transit', '2025-01-22', 'cleared customs'),
(5, 'sulaymaniyah branch',  'processing', '2025-01-20', 'order received'),
(6, 'sulaymaniyah branch',  'processing', '2025-01-22', 'ready for pickup'),
(6, 'sulaymaniyah branch',  'in transit', '2025-01-23', 'out for delivery'),
(7, 'london office',        'processing', '2025-01-25', 'collected from sender'),
(8, 'beijing warehouse',    'processing', '2025-01-28', 'packed and ready');

-- insert payments
insert into payments (order_id, amount, payment_currency, exchange_rate, payment_method, payment_status, payment_date, transaction_reference) values
(1,  45000, 'IQD', null, 'cash',   'paid',    '2025-01-10', 'PAY-2025-001'),
(2,  20000, 'IQD', null, 'card',   'paid',    '2025-01-12', 'PAY-2025-002'),
(3,  80000, 'IQD', null, 'cash',   'paid',    '2025-01-15', 'PAY-2025-003'),
(4,  35.00, 'USD', 1310, 'paypal', 'paid',    '2025-01-18', 'PAY-2025-004'),
(5,  55000, 'IQD', null, 'cash',   'pending', '2025-01-20', 'PAY-2025-005'),
(6,  15000, 'IQD', null, 'card',   'paid',    '2025-01-22', 'PAY-2025-006'),
(7,  28.00, 'USD', 1310, 'card',   'pending', '2025-01-25', 'PAY-2025-007'),
(8,  42.00, 'USD', 1310, 'paypal', 'pending', '2025-01-28', 'PAY-2025-008'),
(9,  25000, 'IQD', null, 'cash',   'pending', '2025-02-01', 'PAY-2025-009'),
(10, 90000, 'IQD', null, 'card',   'pending', '2025-02-03', 'PAY-2025-010');

-- insert into shipment assignments
insert into shipment_assignments (shipment_id, agent_id, assigned_date, assignment_status) values
(1,  1, '2025-01-11', 'completed'),
(2,  3, '2025-01-12', 'completed'),
(3,  5, '2025-01-16', 'completed'),
(5,  2, '2025-01-20', 'assigned'),
(6,  1, '2025-01-23', 'assigned'),
(9,  5, '2025-02-01', 'assigned'),
(10, 8, '2025-02-03', 'assigned');

-- insert into Employees
insert into employees
(first_name, last_name, username, password, phone, email, job_title, department, salary, work_hours, system_role, status) values
('Yara', 'Dara', 'yara', 'Admin123','770100100', 'Admin26@gmail.com','Manager', 'Management',1200000, 40, 'superadmin', 'active'),
('Soran', 'Staff', 'soran', 'Staff123','770200200', 'staff@shipco.com','System Admin', 'Administration',850000, 40, 'admin', 'active'),
('Rojin', 'Hama', null, null,'770300300', 'hr@shipco.com','HR', 'Human Resources',800000, 35, null, 'active'),
('Ari', 'Karim', null, null,'770400400', 'accountant@shipco.com','Accountant', 'Finance',900000, 40, null, 'active'),
('Alan', 'Osman', null, null,'770500500', 'delivery@shipco.com','Delivery Agent', 'Delivery',650000, 45, null, 'active'),
('Sara', 'Ali', null, null,'770600600', 'warehouse@shipco.com','Warehouse Staff', 'Warehouse',700000, 40, null, 'active');

-- display all tables
select * from customers;
select * from recipients;
select * from stores;
select * from internal_rates;
select * from external_rates;
select * from orders;
select * from parcels;
select * from shipments;
select * from tracking_updates;
select * from payments;
select * from delivery_agents;
select * from shipment_assignments;

-- Some Queries 

-- 1. full order summary: customer, recipient, status, cost


-- 2. track a shipment by tracking number
select s.tracking_number, tu.location, tu.status, tu.update_date, tu.remarks
from shipments s
join tracking_updates tu on s.shipment_id = tu.shipment_id
where s.tracking_number = 'TRK-2025-000001'
order by tu.update_date;

-- 3. total revenue collected so far
select payment_currency, sum(amount) as total_collected
from payments
where payment_status = 'paid'
group by payment_currency;

-- 4. which agents are currently available
select first_name, last_name, vehicle_type, city
from delivery_agents
where status = 'available';

-- 5. all external shipments with their transport method and fees
select o.order_id, s.tracking_number, s.transport_method,
       s.external_fee, s.internal_fee, s.fee_currency, s.shipment_status
from shipments s
join orders o on s.order_id = o.order_id
where s.shipment_type = 'external';

-- 6. vip and premium customers with their order count


-- 7. fragile parcels that need careful handling
select p.description, p.weight, o.order_id, s.tracking_number
from parcels p
join orders o on p.order_id = o.order_id
join shipments s on o.order_id = s.order_id
where p.fragile = 'y';

