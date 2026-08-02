alter table cinema_reservations add column status text not null default 'HELD';

alter table cinema_reservations
add constraint cinema_reservations_status_chk
check (status in ('HELD', 'PAID', 'PAYMENT_FAILED', 'EXPIRED'));
