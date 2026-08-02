alter table cinema_reservations add column expires_at timestamptz;

update cinema_reservations
set expires_at = created_at + interval '15 minutes'
where expires_at is null;

alter table cinema_reservations alter column expires_at set not null;

create index cinema_reservations_expires_at_idx on cinema_reservations (expires_at);
