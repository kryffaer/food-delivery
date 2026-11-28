create table if not exists payments (
    order_id uuid primary key,
    customer_id uuid not null,
    amount numeric(18,2) not null check (amount > 0),
    approved boolean not null
);
create table if not exists payment_outbox (
    order_id uuid primary key references payments(order_id),
    payload text not null,
    created_at timestamptz not null default now(),
    sent_at timestamptz
);


create table if not exists payment_methods (
    id uuid primary key,
    customer_id uuid not null,
    label varchar(80) not null,
    provider varchar(30) not null check (provider in ('DEMO_CARD', 'DEMO_WALLET'))
);
create index if not exists payment_methods_customer_idx on payment_methods(customer_id);
create table if not exists refunds (
    order_id uuid primary key references payments(order_id),
    amount numeric(18,2) not null check (amount > 0),
    created_at timestamptz not null default now()
);
