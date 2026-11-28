create table if not exists menu_categories (
    id uuid primary key,
    restaurant_id uuid not null,
    name varchar(100) not null,
    unique (restaurant_id, name)
);
