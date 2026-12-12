-- TAJ APP: standardize service module IDs and persist signup profile metadata.
alter table public.categories drop constraint if exists categories_module_check;
update public.categories set module = 'TAJ_FOOD' where module = 'BOMAZAXRAK';
alter table public.categories add constraint categories_module_check
check (module = any (array['TAJ_TAXI','TAJ_FOOD','TAJ_DELIVERY','TAJ_MARKET','TAJ_SERVICES','TAJ_FIT','TAJ_SHOPS']));

alter table public.places_and_services drop constraint if exists places_and_services_module_check;
alter table public.places_and_services add constraint places_and_services_module_check
check (module = any (array['TAJ_TAXI','TAJ_FOOD','TAJ_DELIVERY','TAJ_MARKET','TAJ_SERVICES','TAJ_FIT','TAJ_SHOPS']));

alter table public.orders drop constraint if exists orders_module_check;
alter table public.orders add constraint orders_module_check
check (module = any (array['TAJ_TAXI','TAJ_FOOD','TAJ_DELIVERY','TAJ_MARKET','TAJ_SERVICES','TAJ_FIT','TAJ_SHOPS']));

alter table public.profiles
  add column if not exists account_type text not null default 'personal',
  add column if not exists profession text;
alter table public.profiles add constraint profiles_account_type_check
check (account_type in ('personal','business','driver','courier','seller','specialist')) not valid;

create or replace function app_private.handle_new_user()
returns trigger language plpgsql security definer set search_path = ''
as $function$
begin
  insert into public.profiles (id, email, full_name, phone_number)
  values (
    new.id,
    new.email,
    nullif(trim(new.raw_user_meta_data ->> 'full_name'), ''),
    nullif(trim(new.raw_user_meta_data ->> 'phone_number'), '')
  )
  on conflict (id) do update
    set email = excluded.email,
        full_name = coalesce(public.profiles.full_name, excluded.full_name),
        phone_number = coalesce(public.profiles.phone_number, excluded.phone_number);
  return new;
end;
$function$;
