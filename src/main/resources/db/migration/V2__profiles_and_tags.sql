create table profiles
(
    id             bigint primary key,
    bio            TEXT,
    phone_number   varchar(15)            null,
    date_of_birth  DATE,
    loyalty_points int unsigned default 0 null,
    foreign key (id) references users (id)
);

create table tags
(
    id   int auto_increment
        primary key,
    name varchar(255) not null
);
create table user_tags
(
    user_id bigint not null,
    tag_id  int    not null,
    PRIMARY KEY (user_id, tag_id),
    FOREIGN KEY (user_id) REFERENCES users (id) on delete cascade,
    FOREIGN KEY (tag_id) REFERENCES tags (id) on delete cascade
);
