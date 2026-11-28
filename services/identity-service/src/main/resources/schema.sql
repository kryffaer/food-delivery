create table if not exists delivery_addresses (
    id uuid primary key,
    customer_id uuid not null,
    label varchar(80) not null,
    address varchar(255) not null
);
create index if not exists delivery_addresses_customer_idx on delivery_addresses(customer_id);
