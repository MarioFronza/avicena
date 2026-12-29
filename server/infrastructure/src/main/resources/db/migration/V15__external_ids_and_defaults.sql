-- Domain identities: every aggregate gets a uuid the domain generates, the bigint
-- primary key stays internal. Rows that already exist get a random one.
-- Every id now defaults to its sequence, so inserts no longer pick ids themselves.
-- A user no longer needs a person: an administrator can exist before any staff.

ALTER TABLE public.patients ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE public.doctors ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE public.nurses ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE public.receptionists ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE public.appointments ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE public.diagnoses ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE public.users ADD COLUMN external_id uuid NOT NULL DEFAULT gen_random_uuid();

ALTER TABLE ONLY public.patients ADD CONSTRAINT patients_external_id_key UNIQUE (external_id);
ALTER TABLE ONLY public.doctors ADD CONSTRAINT doctors_external_id_key UNIQUE (external_id);
ALTER TABLE ONLY public.nurses ADD CONSTRAINT nurses_external_id_key UNIQUE (external_id);
ALTER TABLE ONLY public.receptionists ADD CONSTRAINT receptionists_external_id_key UNIQUE (external_id);
ALTER TABLE ONLY public.appointments ADD CONSTRAINT appointments_external_id_key UNIQUE (external_id);
ALTER TABLE ONLY public.diagnoses ADD CONSTRAINT diagnoses_external_id_key UNIQUE (external_id);
ALTER TABLE ONLY public.users ADD CONSTRAINT users_external_id_key UNIQUE (external_id);

ALTER TABLE public.people ALTER COLUMN id SET DEFAULT nextval('public.people_seq');
ALTER TABLE public.addresses ALTER COLUMN id SET DEFAULT nextval('public.addresses_seq');
ALTER TABLE public.patients ALTER COLUMN id SET DEFAULT nextval('public.patients_seq');
ALTER TABLE public.doctors ALTER COLUMN id SET DEFAULT nextval('public.doctors_seq');
ALTER TABLE public.nurses ALTER COLUMN id SET DEFAULT nextval('public.nurses_seq');
ALTER TABLE public.receptionists ALTER COLUMN id SET DEFAULT nextval('public.receptionists_seq');
ALTER TABLE public.specialties ALTER COLUMN id SET DEFAULT nextval('public.specialties_seq');
ALTER TABLE public.appointments ALTER COLUMN id SET DEFAULT nextval('public.appointments_seq');
ALTER TABLE public.diagnoses ALTER COLUMN id SET DEFAULT nextval('public.diagnoses_seq');
ALTER TABLE public.final_diagnoses ALTER COLUMN id SET DEFAULT nextval('public.final_diagnoses_seq');
ALTER TABLE public.users ALTER COLUMN id SET DEFAULT nextval('public.users_seq');

ALTER TABLE public.users ALTER COLUMN person_id DROP NOT NULL;
