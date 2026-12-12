-- TAJ APP: business accounts, moderated market listings, taxi profiles,
-- private driver documents, opt-in active-order locations, support, reports and push tokens.
create schema if not exists app_private;
create table if not exists app_private.admin_users (
  user_id uuid primary key references auth.users(id) on delete cascade,
  role text not null default 'moderator' check (role in ('admin','moderator')),
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);
alter table app_private.admin_users enable row level security;
revoke all on app_private.admin_users from public, anon, authenticated;
create or replace function app_private.is_admin()
returns boolean language sql stable security definer set search_path = ''
as $function$
  select exists (select 1 from app_private.admin_users a
    where a.user_id=(select auth.uid()) and a.is_active=true);
$function$;
grant usage on schema app_private to anon, authenticated;
grant execute on function app_private.is_admin() to anon, authenticated;

create table if not exists public.business_profiles (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null unique references auth.users(id) on delete cascade,
  business_name text not null check(length(trim(business_name)) between 2 and 120),
  business_type text not null,
  city_id uuid not null references public.cities(id),
  address text not null,
  latitude double precision check(latitude is null or latitude between -90 and 90),
  longitude double precision check(longitude is null or longitude between -180 and 180),
  phone text not null, description text, logo_path text,
  gallery_paths text[] not null default '{}',
  opening_hours jsonb not null default '{}'::jsonb,
  status text not null default 'pending' check(status in ('pending','approved','rejected')),
  moderation_note text, reviewed_at timestamptz,
  reviewed_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index if not exists business_profiles_city_status_idx on public.business_profiles(city_id,status);
alter table public.business_profiles enable row level security;
create policy "Approved businesses and owners can read" on public.business_profiles
for select to anon,authenticated using(status='approved' or owner_id=(select auth.uid()) or app_private.is_admin());
create policy "Owners submit business for review" on public.business_profiles
for insert to authenticated with check(owner_id=(select auth.uid()) and status='pending');
create policy "Owners edit unapproved business submissions" on public.business_profiles
for update to authenticated using(owner_id=(select auth.uid()) and status in ('pending','rejected'))
with check(owner_id=(select auth.uid()) and status='pending');
create policy "Admins moderate business profiles" on public.business_profiles
for all to authenticated using(app_private.is_admin()) with check(app_private.is_admin());

create table if not exists public.market_listings (
  id uuid primary key default gen_random_uuid(),
  seller_id uuid not null references auth.users(id) on delete cascade,
  city_id uuid not null references public.cities(id),
  category text not null,
  title text not null check(length(trim(title)) between 2 and 120),
  description text not null check(length(trim(description)) between 5 and 3000),
  price numeric(12,2) not null check(price>=0),
  currency text not null default 'TJS' check(currency='TJS'),
  phone text not null,
  image_paths text[] not null check(cardinality(image_paths)>=1),
  status text not null default 'pending' check(status in ('pending','approved','rejected')),
  moderation_note text, reviewed_at timestamptz,
  reviewed_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index if not exists market_listings_city_status_created_idx on public.market_listings(city_id,status,created_at desc);
create index if not exists market_listings_seller_created_idx on public.market_listings(seller_id,created_at desc);
alter table public.market_listings enable row level security;
create policy "Approved listings and owners can read" on public.market_listings
for select to anon,authenticated using(status='approved' or seller_id=(select auth.uid()) or app_private.is_admin());
create policy "Sellers submit listings for review" on public.market_listings
for insert to authenticated with check(seller_id=(select auth.uid()) and status='pending');
create policy "Sellers edit unapproved listings" on public.market_listings
for update to authenticated using(seller_id=(select auth.uid()) and status in ('pending','rejected'))
with check(seller_id=(select auth.uid()) and status='pending');
create policy "Admins moderate market listings" on public.market_listings
for all to authenticated using(app_private.is_admin()) with check(app_private.is_admin());

create table if not exists public.taxi_drivers (
  user_id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null, phone text not null,
  city_id uuid not null references public.cities(id),
  dispatcher_type text not null check(dispatcher_type in ('company','independent')),
  dispatcher_name text,
  car_make text not null, car_model text not null, car_color text, car_plate text not null,
  car_photo_paths text[] not null default '{}',
  is_online boolean not null default false,
  moderation_status text not null default 'pending' check(moderation_status in ('pending','approved','rejected')),
  moderation_note text, reviewed_at timestamptz,
  reviewed_by uuid references auth.users(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  check(dispatcher_type='independent' or nullif(trim(dispatcher_name),'') is not null)
);
create index if not exists taxi_drivers_city_status_online_idx on public.taxi_drivers(city_id,moderation_status,is_online);
alter table public.taxi_drivers enable row level security;
create policy "Approved drivers and owners can read" on public.taxi_drivers
for select to anon,authenticated using((moderation_status='approved' and is_online=true) or user_id=(select auth.uid()) or app_private.is_admin());
create policy "Drivers submit profile for review" on public.taxi_drivers
for insert to authenticated with check(user_id=(select auth.uid()) and moderation_status='pending');
create policy "Drivers edit unapproved profile" on public.taxi_drivers
for update to authenticated using(user_id=(select auth.uid()) and moderation_status in ('pending','rejected'))
with check(user_id=(select auth.uid()) and moderation_status='pending');
create policy "Admins moderate taxi drivers" on public.taxi_drivers
for all to authenticated using(app_private.is_admin()) with check(app_private.is_admin());

create table if not exists public.taxi_driver_documents (
  user_id uuid primary key references public.taxi_drivers(user_id) on delete cascade,
  license_file_path text not null,
  submitted_at timestamptz not null default now(),
  document_status text not null default 'pending' check(document_status in ('pending','approved','rejected')),
  reviewed_at timestamptz, reviewed_by uuid references auth.users(id)
);
alter table public.taxi_driver_documents enable row level security;
create policy "Drivers manage own private documents" on public.taxi_driver_documents
for all to authenticated using(user_id=(select auth.uid()) or app_private.is_admin())
with check(user_id=(select auth.uid()) or app_private.is_admin());

alter table public.orders add column if not exists driver_user_id uuid references auth.users(id);
alter table public.orders add column if not exists provider_user_id uuid references auth.users(id);
create table if not exists public.taxi_driver_locations (
  user_id uuid primary key references public.taxi_drivers(user_id) on delete cascade,
  latitude double precision not null check(latitude between -90 and 90),
  longitude double precision not null check(longitude between -180 and 180),
  sharing_order_id uuid references public.orders(id) on delete set null,
  updated_at timestamptz not null default now()
);
alter table public.taxi_driver_locations enable row level security;
create policy "Driver and active customer can read live location" on public.taxi_driver_locations
for select to authenticated using(user_id=(select auth.uid()) or app_private.is_admin() or exists(
  select 1 from public.orders o where o.id=sharing_order_id and o.driver_user_id=user_id
  and o.user_id=(select auth.uid()) and o.status in ('accepted','preparing','on_the_way')
));
create policy "Drivers control own live location" on public.taxi_driver_locations
for all to authenticated using(user_id=(select auth.uid()) or app_private.is_admin())
with check((user_id=(select auth.uid()) and (sharing_order_id is null or exists(
  select 1 from public.orders o where o.id=sharing_order_id and o.driver_user_id=(select auth.uid())
  and o.status in ('accepted','preparing','on_the_way')))) or app_private.is_admin());

create table if not exists public.user_reports (
  id uuid primary key default gen_random_uuid(),
  reporter_id uuid not null references auth.users(id) on delete cascade,
  reported_user_id uuid references auth.users(id) on delete set null,
  target_type text not null check(target_type in ('user','listing','business','driver','order','review')),
  target_id uuid, reason text not null, details text,
  status text not null default 'pending' check(status in ('pending','reviewed','resolved','dismissed')),
  created_at timestamptz not null default now(),
  reviewed_at timestamptz, reviewed_by uuid references auth.users(id)
);
alter table public.user_reports enable row level security;
create policy "Users submit reports" on public.user_reports
for insert to authenticated with check(reporter_id=(select auth.uid()));
create policy "Users read own reports" on public.user_reports
for select to authenticated using(reporter_id=(select auth.uid()) or app_private.is_admin());
create policy "Admins manage reports" on public.user_reports
for all to authenticated using(app_private.is_admin()) with check(app_private.is_admin());

create table if not exists public.support_tickets (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references auth.users(id) on delete set null,
  contact_email text,
  category text not null check(category in ('bug','complaint','account','payment','other')),
  subject text not null,
  message text not null check(length(trim(message)) between 5 and 5000),
  status text not null default 'open' check(status in ('open','in_progress','resolved','closed')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
alter table public.support_tickets enable row level security;
create policy "Signed-in users create support tickets" on public.support_tickets
for insert to authenticated with check(user_id=(select auth.uid()));
create policy "Users read own support tickets" on public.support_tickets
for select to authenticated using(user_id=(select auth.uid()) or app_private.is_admin());
create policy "Admins manage support tickets" on public.support_tickets
for all to authenticated using(app_private.is_admin()) with check(app_private.is_admin());

create table if not exists public.push_devices (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  token text not null unique,
  platform text not null default 'android' check(platform='android'),
  enabled_categories jsonb not null default '{"TAJ_TAXI":true,"TAJ_DELIVERY":true,"TAJ_MARKET":true,"TAJ_FIT":true,"TAJ_APP":true}'::jsonb,
  last_seen_at timestamptz not null default now(),
  created_at timestamptz not null default now()
);
create index if not exists push_devices_user_idx on public.push_devices(user_id);
alter table public.push_devices enable row level security;
create policy "Users manage own push devices" on public.push_devices
for all to authenticated using(user_id=(select auth.uid())) with check(user_id=(select auth.uid()));

create trigger business_profiles_set_updated_at before update on public.business_profiles
for each row execute function app_private.set_updated_at();
create trigger market_listings_set_updated_at before update on public.market_listings
for each row execute function app_private.set_updated_at();
create trigger taxi_drivers_set_updated_at before update on public.taxi_drivers
for each row execute function app_private.set_updated_at();
create trigger support_tickets_set_updated_at before update on public.support_tickets
for each row execute function app_private.set_updated_at();

grant select on public.business_profiles,public.market_listings,public.taxi_drivers to anon,authenticated;
grant insert,update,select on public.business_profiles,public.market_listings,public.taxi_drivers to authenticated;
grant select,insert,update on public.taxi_driver_documents,public.taxi_driver_locations,
  public.user_reports,public.support_tickets,public.push_devices to authenticated;
