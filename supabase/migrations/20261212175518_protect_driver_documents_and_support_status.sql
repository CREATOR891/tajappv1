-- Protect private driver documents from owner-side status escalation.
drop policy if exists "Drivers manage own private documents" on public.taxi_driver_documents;
create policy "Drivers and admins read private driver documents" on public.taxi_driver_documents
for select to authenticated using(user_id=(select auth.uid()) or app_private.is_admin());
create policy "Drivers submit private documents for review" on public.taxi_driver_documents
for insert to authenticated with check(user_id=(select auth.uid()) and document_status='pending');
create policy "Drivers and admins update private documents" on public.taxi_driver_documents
for update to authenticated
using(app_private.is_admin() or (user_id=(select auth.uid()) and document_status in ('pending','rejected')))
with check(app_private.is_admin() or (user_id=(select auth.uid()) and document_status='pending'));
create policy "Admins delete private driver documents" on public.taxi_driver_documents
for delete to authenticated using(app_private.is_admin());

drop policy if exists "Signed-in users create support tickets" on public.support_tickets;
create policy "Signed-in users create support tickets" on public.support_tickets
for insert to authenticated with check(user_id=(select auth.uid()) and status='open');
