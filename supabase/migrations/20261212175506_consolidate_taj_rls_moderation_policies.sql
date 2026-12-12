-- Consolidate permissive RLS policies and prevent owner-side moderation.
drop policy if exists "Admins moderate business profiles" on public.business_profiles;
drop policy if exists "Owners edit unapproved business submissions" on public.business_profiles;
create policy "Owners and admins update business profiles" on public.business_profiles
for update to authenticated
using(app_private.is_admin() or (owner_id=(select auth.uid()) and status in ('pending','rejected')))
with check(app_private.is_admin() or (owner_id=(select auth.uid()) and status='pending'));

drop policy if exists "Admins moderate market listings" on public.market_listings;
drop policy if exists "Sellers edit unapproved listings" on public.market_listings;
create policy "Sellers and admins update market listings" on public.market_listings
for update to authenticated
using(app_private.is_admin() or (seller_id=(select auth.uid()) and status in ('pending','rejected')))
with check(app_private.is_admin() or (seller_id=(select auth.uid()) and status='pending'));

drop policy if exists "Admins moderate taxi drivers" on public.taxi_drivers;
drop policy if exists "Drivers edit unapproved profile" on public.taxi_drivers;
create policy "Drivers and admins update taxi profiles" on public.taxi_drivers
for update to authenticated
using(app_private.is_admin() or (user_id=(select auth.uid()) and moderation_status in ('pending','rejected')))
with check(app_private.is_admin() or (user_id=(select auth.uid()) and moderation_status='pending'));

drop policy if exists "Drivers control own live location" on public.taxi_driver_locations;
create policy "Drivers insert own live location" on public.taxi_driver_locations
for insert to authenticated with check(user_id=(select auth.uid()) and
(sharing_order_id is null or exists(select 1 from public.orders o where o.id=sharing_order_id
and o.driver_user_id=(select auth.uid()) and o.status in ('accepted','preparing','on_the_way'))));
create policy "Drivers update own live location" on public.taxi_driver_locations
for update to authenticated using(user_id=(select auth.uid()) or app_private.is_admin())
with check(app_private.is_admin() or (user_id=(select auth.uid()) and
(sharing_order_id is null or exists(select 1 from public.orders o where o.id=sharing_order_id
and o.driver_user_id=(select auth.uid()) and o.status in ('accepted','preparing','on_the_way')))));
create policy "Drivers delete own live location" on public.taxi_driver_locations
for delete to authenticated using(user_id=(select auth.uid()) or app_private.is_admin());

drop policy if exists "Admins manage reports" on public.user_reports;
create policy "Admins update reports" on public.user_reports
for update to authenticated using(app_private.is_admin()) with check(app_private.is_admin());
create policy "Admins delete reports" on public.user_reports
for delete to authenticated using(app_private.is_admin());

drop policy if exists "Admins manage support tickets" on public.support_tickets;
create policy "Admins update support tickets" on public.support_tickets
for update to authenticated using(app_private.is_admin()) with check(app_private.is_admin());
create policy "Admins delete support tickets" on public.support_tickets
for delete to authenticated using(app_private.is_admin());

drop policy if exists "Approved businesses and owners can read" on public.business_profiles;
create policy "Approved businesses and owners can read" on public.business_profiles
for select to anon,authenticated using(status='approved' or owner_id=(select auth.uid()) or app_private.is_admin());
drop policy if exists "Approved listings and owners can read" on public.market_listings;
create policy "Approved listings and owners can read" on public.market_listings
for select to anon,authenticated using(status='approved' or seller_id=(select auth.uid()) or app_private.is_admin());
drop policy if exists "Approved drivers and owners can read" on public.taxi_drivers;
create policy "Approved drivers and owners can read" on public.taxi_drivers
for select to anon,authenticated using((moderation_status='approved' and is_online=true) or user_id=(select auth.uid()) or app_private.is_admin());
drop policy if exists "Users read own reports" on public.user_reports;
create policy "Users read own reports" on public.user_reports
for select to authenticated using(reporter_id=(select auth.uid()) or app_private.is_admin());
drop policy if exists "Users read own support tickets" on public.support_tickets;
create policy "Users read own support tickets" on public.support_tickets
for select to authenticated using(user_id=(select auth.uid()) or app_private.is_admin());
