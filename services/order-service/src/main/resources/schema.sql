create table if not exists carts (
    customer_id uuid primary key,
    restaurant_id uuid not null,
    lines jsonb not null
);
