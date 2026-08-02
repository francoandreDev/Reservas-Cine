create table cinema_auditoriums (
    id uuid primary key,
    name text not null check (length(trim(name)) > 0)
);

create table cinema_seats (
    auditorium_id uuid not null references cinema_auditoriums (id) on delete cascade,
    code text not null check (length(trim(code)) > 0),
    primary key (auditorium_id, code)
);

create table cinema_screenings (
    id uuid primary key,
    movie_title text not null check (length(trim(movie_title)) > 0),
    auditorium_id uuid not null references cinema_auditoriums (id),
    starts_at timestamptz not null,
    ends_at timestamptz not null,
    check (ends_at > starts_at)
);

create table cinema_reservations (
    id uuid primary key,
    screening_id uuid not null references cinema_screenings (id) on delete cascade,
    customer_id uuid not null,
    created_at timestamptz not null default now()
);

create table cinema_reserved_seats (
    screening_id uuid not null references cinema_screenings (id) on delete cascade,
    seat_code text not null,
    reservation_id uuid not null references cinema_reservations (id) on delete cascade,
    primary key (screening_id, seat_code)
);

create index cinema_reservations_screening_id_idx on cinema_reservations (screening_id);
create index cinema_reserved_seats_reservation_id_idx on cinema_reserved_seats (reservation_id);
