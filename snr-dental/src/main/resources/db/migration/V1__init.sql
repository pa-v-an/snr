create table users(id bigserial primary key, name varchar(255) not null, email varchar(255) not null unique,
  phone varchar(255), password varchar(255) not null, role varchar(255) not null);
create table treatments(id bigserial primary key, name varchar(255) not null, icon varchar(255),
  description varchar(255), price integer not null);
create table appointments(id bigserial primary key, patient_id bigint not null references users(id),
  doctor_id bigint not null references users(id), patient_name varchar(255), doctor_name varchar(255),
  treatment_name varchar(255), appointment_date date not null, appointment_time time not null, status varchar(255) not null);
-- the database itself refuses a double booking, even if two people click at the same moment
create unique index uq_active_slot on appointments(doctor_id, appointment_date, appointment_time) where status <> 'CANCELLED';
create index ix_appt_patient on appointments(patient_id);
create index ix_appt_doctor_date on appointments(doctor_id, appointment_date);
create table medical_records(id bigserial primary key, appointment_id bigint references appointments(id),
  patient_id bigint not null references users(id), doctor_name varchar(255), diagnosis varchar(2000),
  prescription varchar(2000), created_at timestamp(6));
create index ix_rec_patient on medical_records(patient_id);
create table invoices(id bigserial primary key, appointment_id bigint not null unique references appointments(id),
  patient_id bigint not null references users(id), patient_name varchar(255), description varchar(255),
  amount numeric(10,2) not null, paid boolean not null default false, created_at timestamp(6));
create index ix_inv_patient on invoices(patient_id);
