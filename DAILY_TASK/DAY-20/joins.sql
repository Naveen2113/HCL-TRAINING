
-- =====================================================
-- DAY 20: JOINS AND AGGREGATIONS
-- E-COMMERCE DATABASE
-- =====================================================

-- 1. CREATE DATABASE
CREATE DATABASE IF NOT EXISTS day20_ecommerce;
USE day20_ecommerce;

-- 2. CREATE TABLES

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    order_id INT PRIMARY KEY,
    customer_id INT,
    order_date DATE,
    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);

CREATE TABLE IF NOT EXISTS categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS suppliers (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100),
    category_id INT,
    supplier_id INT,
    FOREIGN KEY (category_id)
        REFERENCES categories(category_id),
    FOREIGN KEY (supplier_id)
        REFERENCES suppliers(supplier_id)
);

CREATE TABLE IF NOT EXISTS order_items (
    item_id INT PRIMARY KEY,
    order_id INT,
    product_id INT,
    quantity INT,
    unit_price DECIMAL(10,2),
    FOREIGN KEY (order_id)
        REFERENCES orders(order_id),
    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);

CREATE TABLE IF NOT EXISTS employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100),
    manager_id INT,
    FOREIGN KEY (manager_id)
        REFERENCES employees(employee_id)
);

-- 3. INSERT SAMPLE DATA

INSERT INTO customers VALUES
(1, 'Arun'),
(2, 'Bala'),
(3, 'Charan'),
(4, 'Divya'),
(5, 'Elango');

INSERT INTO orders VALUES
(101, 1, '2026-12-01'),
(102, 2, '2026-12-02'),
(103, 1, '2026-12-03'),
(104, 4, '2026-12-04');

INSERT INTO categories VALUES
(1, 'Electronics'),
(2, 'Clothing'),
(3, 'Books');

INSERT INTO suppliers VALUES
(1, 'ABC Suppliers'),
(2, 'XYZ Traders'),
(3, 'Global Distributors'),
(4, 'New Star Suppliers');

INSERT INTO products VALUES
(1, 'Laptop', 1, 1),
(2, 'Mobile', 1, 2),
(3, 'Shirt', 2, 1),
(4, 'Jeans', 2, 3),
(5, 'SQL Book', 3, NULL),
(6, 'Python Book', 3, 2),
(7, 'Headphones', 1, NULL);

INSERT INTO order_items VALUES
(1, 101, 1, 1, 50000),
(2, 101, 2, 2, 15000),
(3, 102, 3, 2, 1000),
(4, 103, 1, 1, 50000),
(5, 104, 6, 1, 800);

INSERT INTO employees VALUES
(1, 'Ravi', NULL),
(2, 'Kumar', 1),
(3, 'Priya', 1),
(4, 'Suresh', 2);


-- =====================================================
-- 4. TEN E-COMMERCE REPORTING QUESTIONS
-- =====================================================

-- QUESTION 1:
-- Find customers who have never placed an order.
-- Concept: LEFT JOIN + IS NULL

SELECT
    c.customer_id,
    c.customer_name
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;


-- QUESTION 2:
-- Calculate total revenue for each category.
-- Concept: INNER JOIN + GROUP BY + SUM

SELECT
    cat.category_name,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM categories cat
INNER JOIN products p
    ON cat.category_id = p.category_id
INNER JOIN order_items oi
    ON p.product_id = oi.product_id
GROUP BY cat.category_id, cat.category_name;


-- QUESTION 3:
-- Find categories whose average order value
-- is greater than 1000.
-- Concept: JOIN + GROUP BY + HAVING

SELECT
    category_name,
    AVG(category_order_total) AS average_order_value
FROM (
    SELECT
        cat.category_id,
        cat.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS category_order_total
    FROM categories cat
    INNER JOIN products p
        ON cat.category_id = p.category_id
    INNER JOIN order_items oi
        ON p.product_id = oi.product_id
    INNER JOIN orders o
        ON oi.order_id = o.order_id
    GROUP BY
        cat.category_id,
        cat.category_name,
        o.order_id
) AS category_orders
GROUP BY category_id, category_name
HAVING AVG(category_order_total) > 1000;


-- QUESTION 4:
-- Display employees and their managers.
-- Concept: SELF JOIN

SELECT
    e.employee_name AS employee,
    m.employee_name AS manager
FROM employees e
LEFT JOIN employees m
    ON e.manager_id = m.employee_id;


-- QUESTION 5:
-- Display all products and suppliers,
-- including unmatched records.
-- Concept: FULL OUTER JOIN using UNION

SELECT
    p.product_name,
    s.supplier_name
FROM products p
LEFT JOIN suppliers s
    ON p.supplier_id = s.supplier_id

UNION

SELECT
    p.product_name,
    s.supplier_name
FROM products p
RIGHT JOIN suppliers s
    ON p.supplier_id = s.supplier_id;


-- QUESTION 6:
-- Find total orders placed by each customer.
-- Concept: LEFT JOIN + COUNT + GROUP BY

SELECT
    c.customer_id,
    c.customer_name,
    COUNT(o.order_id) AS total_orders
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name;


-- QUESTION 7:
-- Find customers based on total spending.
-- Concept: INNER JOIN + SUM + ORDER BY

SELECT
    c.customer_name,
    SUM(oi.quantity * oi.unit_price) AS total_spending
FROM customers c
INNER JOIN orders o
    ON c.customer_id = o.customer_id
INNER JOIN order_items oi
    ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.customer_name
ORDER BY total_spending DESC;


-- QUESTION 8:
-- Find products that have never been ordered.
-- Concept: LEFT JOIN + IS NULL

SELECT
    p.product_id,
    p.product_name
FROM products p
LEFT JOIN order_items oi
    ON p.product_id = oi.product_id
WHERE oi.item_id IS NULL;


-- QUESTION 9:
-- Count products supplied by each supplier.
-- Concept: LEFT JOIN + COUNT + GROUP BY

SELECT
    s.supplier_id,
    s.supplier_name,
    COUNT(p.product_id) AS total_products
FROM suppliers s
LEFT JOIN products p
    ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name;


-- QUESTION 10:
-- Calculate monthly sales revenue.
-- Concept: INNER JOIN + SUM + GROUP BY

SELECT
    YEAR(o.order_date) AS sales_year,
    MONTH(o.order_date) AS sales_month,
    SUM(oi.quantity * oi.unit_price) AS monthly_revenue
FROM orders o
INNER JOIN order_items oi
    ON o.order_id = oi.order_id
GROUP BY
    YEAR(o.order_date),
    MONTH(o.order_date)
ORDER BY sales_year, sales_month;


-- =====================================================
-- 5. ADDITIONAL AGGREGATION PRACTICE
-- =====================================================

-- COUNT(*)
SELECT COUNT(*) AS total_customers
FROM customers;

-- COUNT(column)
SELECT COUNT(customer_id) AS registered_customers
FROM customers;

-- AVG()
SELECT AVG(unit_price) AS average_product_sale_price
FROM order_items;

-- SUM()
SELECT SUM(quantity * unit_price) AS overall_revenue
FROM order_items;

-- GROUP BY
SELECT
    customer_id,
    COUNT(*) AS total_orders
FROM orders
GROUP BY customer_id;

-- WHERE vs HAVING
SELECT
    customer_id,
    COUNT(*) AS total_orders
FROM orders
WHERE order_date >= '2026-12-01'
GROUP BY customer_id
HAVING COUNT(*) >= 1;
