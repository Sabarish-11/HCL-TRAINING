
-- =====================================================
-- DAY 20: JOINS AND AGGREGATIONS
-- Database: day20_ecommerce
-- Section 1: Create tables
-- =====================================================

-- 1. Customers
CREATE TABLE customers (
    customer_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    city VARCHAR(100)
);

-- 2. Categories
CREATE TABLE categories (
    category_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_name VARCHAR(100) UNIQUE NOT NULL
);

-- 3. Suppliers
CREATE TABLE suppliers (
    supplier_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    city VARCHAR(100)
);

-- 4. Products
CREATE TABLE products (
    product_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_name VARCHAR(150) NOT NULL,
    category_id INT REFERENCES categories(category_id),
    supplier_id INT REFERENCES suppliers(supplier_id),
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
);

-- 5. Orders
CREATE TABLE orders (
    order_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id INT NOT NULL REFERENCES customers(customer_id),
    order_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL
);

-- 6. Order items
CREATE TABLE order_items (
    order_item_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id INT NOT NULL REFERENCES orders(order_id),
    product_id INT NOT NULL REFERENCES products(product_id),
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0)
);

-- 7. Employees (self-join practice)
CREATE TABLE employees (
    employee_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    manager_id INT REFERENCES employees(employee_id),
    job_title VARCHAR(100)
);

-- =====================================================
-- SECTION 2: INSERT SAMPLE DATA
-- =====================================================

-- 1. Customers
INSERT INTO customers (customer_name, email, city) VALUES
('Alice Johnson', 'alice@example.com', 'Bengaluru'),
('Bob Smith', 'bob@example.com', 'Mumbai'),
('Carol Davis', 'carol@example.com', 'Hyderabad'),
('David Wilson', 'david@example.com', 'Chennai'),
('Emma Brown', 'emma@example.com', 'Pune'),
('Frank Thomas', 'frank@example.com', 'Delhi');

-- 2. Categories
INSERT INTO categories (category_name) VALUES
('Electronics'),
('Books'),
('Home and Kitchen'),
('Sports'),
('Clothing');

-- 3. Suppliers
INSERT INTO suppliers (supplier_name, city) VALUES
('TechSource', 'Bengaluru'),
('Global Books', 'Delhi'),
('HomeCraft', 'Mumbai'),
('SportsWorld', 'Chennai'),
('Fashion Hub', 'Pune');

-- 4. Products
INSERT INTO products
(product_name, category_id, supplier_id, price) VALUES
('Laptop', 1, 1, 800.00),
('Wireless Mouse', 1, 1, 25.00),
('SQL Programming Book', 2, 2, 40.00),
('Fiction Novel', 2, 2, 15.00),
('Coffee Maker', 3, 3, 75.00),
('Yoga Mat', 4, NULL, 30.00);

-- 5. Orders
INSERT INTO orders (customer_id, order_date, status) VALUES
(1, '2026-11-01', 'COMPLETED'),
(1, '2026-11-05', 'COMPLETED'),
(2, '2026-11-10', 'COMPLETED'),
(3, '2026-11-15', 'PENDING'),
(5, '2026-12-01', 'COMPLETED');

-- 6. Order items
INSERT INTO order_items
(order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 800.00),
(1, 2, 2, 25.00),
(2, 3, 1, 40.00),
(2, 4, 1, 15.00),
(3, 5, 1, 75.00),
(3, 6, 2, 30.00),
(4, 2, 1, 25.00),
(4, 4, 2, 15.00),
(5, 1, 1, 780.00),
(5, 3, 2, 40.00);

-- 7. Employees
INSERT INTO employees (employee_name, manager_id, job_title) VALUES
('John Manager', NULL, 'Department Manager'),
('Priya Sharma', 1, 'Team Lead'),
('Rahul Kumar', 1, 'Developer'),
('Sneha Patel', 2, 'Developer'),
('Arun Kumar', 2, 'Tester');

-- =====================================================
-- SECTION 3: JOINS AND AGGREGATIONS
-- =====================================================

-- JOIN DEMONSTRATION 1: INNER JOIN
-- Display customers who have placed orders

SELECT
    c.customer_id,
    c.customer_name,
    o.order_id,
    o.order_date,
    o.status
FROM customers c
INNER JOIN orders o
    ON c.customer_id = o.customer_id
ORDER BY c.customer_id, o.order_id;


-- JOIN DEMONSTRATION 2: LEFT JOIN
-- Find customers who have never placed an order

SELECT
    c.customer_id,
    c.customer_name,
    c.city
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;


-- JOIN DEMONSTRATION 3: RIGHT JOIN
-- Display all suppliers and their products

SELECT
    s.supplier_id,
    s.supplier_name,
    p.product_name
FROM products p
RIGHT JOIN suppliers s
    ON p.supplier_id = s.supplier_id
ORDER BY s.supplier_id, p.product_id;


-- JOIN DEMONSTRATION 4: FULL OUTER JOIN
-- Display all products and suppliers, including unmatched records

SELECT
    p.product_id,
    p.product_name,
    s.supplier_id,
    s.supplier_name
FROM products p
FULL OUTER JOIN suppliers s
    ON p.supplier_id = s.supplier_id
ORDER BY s.supplier_id NULLS LAST, p.product_id;


-- JOIN DEMONSTRATION 5: SELF JOIN
-- Display employees and their managers

SELECT
    e.employee_id,
    e.employee_name AS employee,
    e.job_title,
    m.employee_name AS manager
FROM employees e
LEFT JOIN employees m
    ON e.manager_id = m.employee_id
ORDER BY e.employee_id;


-- REPORT Q1: Count orders placed by each customer

SELECT
    c.customer_id,
    c.customer_name,
    COUNT(o.order_id) AS total_orders
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;


-- REPORT Q2: Calculate revenue generated by each category

SELECT
    c.category_id,
    c.category_name,
    COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS total_revenue
FROM categories c
LEFT JOIN products p
    ON c.category_id = p.category_id
LEFT JOIN order_items oi
    ON p.product_id = oi.product_id
GROUP BY c.category_id, c.category_name
ORDER BY c.category_id;


-- REPORT Q3: Find categories with average order revenue greater than 50

WITH category_order_totals AS (
    SELECT
        c.category_id,
        c.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS order_revenue
    FROM categories c
    INNER JOIN products p
        ON c.category_id = p.category_id
    INNER JOIN order_items oi
        ON p.product_id = oi.product_id
    INNER JOIN orders o
        ON oi.order_id = o.order_id
    GROUP BY c.category_id, c.category_name, o.order_id
)
SELECT
    category_id,
    category_name,
    ROUND(AVG(order_revenue), 2) AS average_order_revenue
FROM category_order_totals
GROUP BY category_id, category_name
HAVING AVG(order_revenue) > 50
ORDER BY category_id;


-- REPORT Q4: Find products that have never been ordered

SELECT
    p.product_id,
    p.product_name,
    p.price
FROM products p
LEFT JOIN order_items oi
    ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL
ORDER BY p.product_id;


-- REPORT Q5: Calculate monthly sales revenue

SELECT
    DATE_TRUNC('month', o.order_date)::DATE AS sales_month,
    COUNT(DISTINCT o.order_id) AS total_orders,
    SUM(oi.quantity * oi.unit_price) AS monthly_revenue
FROM orders o
INNER JOIN order_items oi
    ON o.order_id = oi.order_id
GROUP BY DATE_TRUNC('month', o.order_date)
ORDER BY sales_month;


-- REPORT Q6: Calculate average product price per category

SELECT
    c.category_id,
    c.category_name,
    COUNT(p.product_id) AS total_products,
    COALESCE(ROUND(AVG(p.price), 2), 0) AS average_price
FROM categories c
LEFT JOIN products p
    ON c.category_id = p.category_id
GROUP BY c.category_id, c.category_name
ORDER BY c.category_id;


-- REPORT Q7: Summarize products supplied by each supplier

SELECT
    s.supplier_id,
    s.supplier_name,
    COUNT(p.product_id) AS total_products,
    COALESCE(ROUND(AVG(p.price), 2), 0) AS average_product_price
FROM suppliers s
LEFT JOIN products p
    ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name
ORDER BY s.supplier_id;

-- =====================================================
-- END OF DAY 20 DAILY TASK QUERIES
-- =====================================================

-- REPORT Q8: Calculate total spending by each customer

SELECT
    c.customer_id,
    c.customer_name,
    COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS total_spending
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
LEFT JOIN order_items oi
    ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id;


-- REPORT Q9: Find orders containing more than one product line

SELECT
    o.order_id,
    COUNT(oi.order_item_id) AS product_lines,
    SUM(oi.quantity * oi.unit_price) AS order_total
FROM orders o
INNER JOIN order_items oi
    ON o.order_id = oi.order_id
GROUP BY o.order_id
HAVING COUNT(oi.order_item_id) > 1
ORDER BY o.order_id;


-- REPORT Q10: Count products in each category with at least two products

SELECT
    c.category_id,
    c.category_name,
    COUNT(p.product_id) AS total_products
FROM categories c
LEFT JOIN products p
    ON c.category_id = p.category_id
GROUP BY c.category_id, c.category_name
HAVING COUNT(p.product_id) >= 2
ORDER BY c.category_id;
