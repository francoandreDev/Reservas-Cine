alter table cinema_reservations drop constraint cinema_reservations_status_chk;

alter table cinema_reservations
add constraint cinema_reservations_status_chk
check (status in ('HELD', 'PAID', 'PAYMENT_FAILED', 'EXPIRED', 'CANCELLED'));
