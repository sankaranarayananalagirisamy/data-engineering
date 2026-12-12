-- Module 1
CREATE TABLE customers (
  customer_id INTEGER,
  name        VARCHAR(100),
  city        VARCHAR(50),
  signup_date DATE
);

INSERT INTO customers (customer_id, name, city, signup_date) VALUES
  (1, 'Ada Lovelace',  'London',     DATE '1843-01-01'),
  (2, 'Alan Turing',   'Manchester', DATE '1936-05-28'),
  (3, 'Grace Hopper',  'New York',   DATE '1952-10-15'),
  (4, 'Donald Knuth',  'Milwaukee',  DATE '1968-01-01');

  -- Coding gate
select
   c.customer_id,
   c.name as customer_name,
   c.customer_id + 1000 as internal_id
from customers as c;

-- Module 2
INSERT INTO customers (customer_id, name, city, signup_date) VALUES
  (5, 'Unknown Person', NULL, DATE '2000-01-01');


select * from customers where city <> 'London';
SELECT name, city, signup_date
FROM customers
WHERE city IN ('London', 'New York')
  AND signup_date >= DATE '1900-01-01';

-- 2.coding gate
select c.name, c.city from customers as c where c.city <> 'London' or c.city is null;
select c.name, c.city from customers as c where c.city is distinct from 'London';
select c.name, c.city from customers as c where c.city = NULL;

select * from customers where NULL = NULL; -- unknown
select * from customers where NULL IS NULL; -- TRUE

-- 3. Module
select customer_id, name , city from customers order by city, name;
INSERT INTO public.customers (customer_id, name, city, signup_date) VALUES
(1, 'vihaan sharma', 'ahmedabad', '2024-09-07'),
(1, '', 'ahmedabad', '2024-09-07');

select name, city, length(name) as name_length  from customers as c where c.city = 'ahmedabad' order by c.name;

select name, city from customers limit 2;