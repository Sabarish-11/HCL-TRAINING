-- =====================================================
-- DAY 21: VIEWS, INDEXING AND CONSTRAINTS
-- Database: day20_ecommerce
-- =====================================================

-- SECTION 1: ADD BUSINESS-RULE CONSTRAINTS

-- Supplier names must be unique.
ALTER TABLE suppliers
ADD CONSTRAINT uq_suppliers_name UNIQUE (supplier_name);

-- Orders may only use approved statuses.
ALTER TABLE orders
ADD CONSTRAINT chk_orders_status
CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED'));

-- New orders default to PENDING.
ALTER TABLE orders
ALTER COLUMN status SET DEFAULT 'PENDING';

-- Employees cannot manage themselves.
ALTER TABLE employees
ADD CONSTRAINT chk_employee_not_own_manager
CHECK (manager_id IS NULL OR manager_id <> employee_id);


-- SECTION 2: FOREIGN-KEY DELETE BEHAVIOURS

-- Deleting an order also deletes its order items.
ALTER TABLE order_items
DROP CONSTRAINT order_items_order_id_fkey;

ALTER TABLE order_items
ADD CONSTRAINT fk_order_items_order
FOREIGN KEY (order_id)
REFERENCES orders(order_id)
ON DELETE CASCADE;

-- Deleting a supplier keeps its products but clears supplier_id.
ALTER TABLE products
DROP CONSTRAINT products_supplier_id_fkey;

ALTER TABLE products
ADD CONSTRAINT fk_products_supplier
FOREIGN KEY (supplier_id)
REFERENCES suppliers(supplier_id)
ON DELETE SET NULL;

-- A customer with orders cannot be deleted.
ALTER TABLE orders
DROP CONSTRAINT orders_customer_id_fkey;

ALTER TABLE orders
ADD CONSTRAINT fk_orders_customer
FOREIGN KEY (customer_id)
REFERENCES customers(customer_id)
ON DELETE RESTRICT;

-- End of Section 1 and Section 2.


-- =====================================================
-- SECTION 3: COMPOSITE INDEXES
-- =====================================================

-- Supports customer order-history queries filtered by customer and date.
CREATE INDEX idx_orders_customer_order_date
ON orders (customer_id, order_date);

-- Supports order-line lookups by order and product.
CREATE INDEX idx_order_items_order_product
ON order_items (order_id, product_id);


-- =====================================================
-- SECTION 4: REPORTING VIEW
-- =====================================================

-- Summarises order count and spending for every customer,
-- including customers who have not placed any orders.
CREATE OR REPLACE VIEW customer_order_summary AS
SELECT
    c.customer_id,
    c.customer_name,
    c.email,
    COUNT(DISTINCT o.order_id) AS total_orders,
    COALESCE(
        SUM(oi.quantity * oi.unit_price),
        0
    )::NUMERIC(12,2) AS total_spent
FROM customers c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id
LEFT JOIN order_items oi
    ON oi.order_id = o.order_id
GROUP BY
    c.customer_id,
    c.customer_name,
    c.email;

-- End of Day 21 schema changes.

-- =====================================================
-- SECTION 5: CONSTRAINT REJECTION TESTS
-- Each test must fail with its expected constraint error.
-- No invalid test records are retained.
-- =====================================================

DO $$
DECLARE
    test_employee_id INTEGER;
BEGIN

    -- 1. UNIQUE: duplicate supplier name.
    BEGIN
        INSERT INTO suppliers (supplier_name)
        SELECT supplier_name FROM suppliers LIMIT 1;

        RAISE EXCEPTION 'FAIL: Duplicate supplier name was accepted';
    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE 'PASS: Duplicate supplier name rejected';
    END;

    -- 2. CHECK: invalid order status.
    BEGIN
        INSERT INTO orders (customer_id, order_date, status)
        SELECT customer_id, CURRENT_DATE, 'INVALID'
        FROM customers LIMIT 1;

        RAISE EXCEPTION 'FAIL: Invalid order status was accepted';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: Invalid order status rejected';
    END;

    -- 3. CHECK: employee cannot manage themselves.
    SELECT COALESCE(MAX(employee_id), 0) + 1000
    INTO test_employee_id
    FROM employees;

    BEGIN
        INSERT INTO employees
            (employee_id, employee_name, manager_id, job_title)
        OVERRIDING SYSTEM VALUE
        VALUES
            (test_employee_id, 'Constraint Test', test_employee_id, 'Test');

        RAISE EXCEPTION 'FAIL: Employee self-management was accepted';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: Employee self-management rejected';
    END;

    -- 4. FOREIGN KEY: order references a nonexistent customer.
    BEGIN
        INSERT INTO orders (customer_id, order_date, status)
        VALUES (2147483647, CURRENT_DATE, 'PENDING');

        RAISE EXCEPTION 'FAIL: Invalid customer reference was accepted';
    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE 'PASS: Invalid customer reference rejected';
    END;

    -- 5. NOT NULL: supplier name cannot be NULL.
    BEGIN
        INSERT INTO suppliers (supplier_name)
        VALUES (NULL);

        RAISE EXCEPTION 'FAIL: NULL supplier name was accepted';
    EXCEPTION
        WHEN not_null_violation THEN
            RAISE NOTICE 'PASS: NULL supplier name rejected';
    END;

    -- 6. CHECK: product price cannot be negative.
    BEGIN
        INSERT INTO products (product_name, price)
        VALUES ('Constraint Test Product', -1);

        RAISE EXCEPTION 'FAIL: Negative product price was accepted';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: Negative product price rejected';
    END;

    -- 7. CHECK: order-item quantity must be positive.
    BEGIN
        INSERT INTO order_items (order_id, product_id, quantity, unit_price)
        SELECT o.order_id, p.product_id, 0, 1
        FROM orders o CROSS JOIN products p
        LIMIT 1;

        RAISE EXCEPTION 'FAIL: Zero order-item quantity was accepted';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: Zero order-item quantity rejected';
    END;

    -- 8. CHECK: order-item unit price cannot be negative.
    BEGIN
        INSERT INTO order_items (order_id, product_id, quantity, unit_price)
        SELECT o.order_id, p.product_id, 1, -1
        FROM orders o CROSS JOIN products p
        LIMIT 1;

        RAISE EXCEPTION 'FAIL: Negative unit price was accepted';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS: Negative order-item unit price rejected';
    END;

    -- 9. UNIQUE: duplicate customer email.
    BEGIN
        INSERT INTO customers (customer_name, email)
        SELECT 'Constraint Test Customer', email
        FROM customers LIMIT 1;

        RAISE EXCEPTION 'FAIL: Duplicate customer email was accepted';
    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE 'PASS: Duplicate customer email rejected';
    END;

    -- 10. PRIMARY KEY: duplicate category ID.
    BEGIN
        INSERT INTO categories (category_id, category_name)
        OVERRIDING SYSTEM VALUE
        SELECT category_id, 'Constraint Test Category'
        FROM categories LIMIT 1;

        RAISE EXCEPTION 'FAIL: Duplicate category ID was accepted';
    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE 'PASS: Duplicate category primary key rejected';
    END;

END $$;

-- End of Day 21 constraint rejection tests.