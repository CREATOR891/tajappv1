# TAJ APP implementation status

## Product decisions
- Native Android only: Kotlin + Jetpack Compose; no WebView.
- First launch city: Kulob (Куляб), Tajikistan.
- Languages: Tajik, Russian, English.
- Email + password; email confirmation; phone is profile data only, no SMS verification.
- Guest browsing; posting, ordering and provider work require authentication.
- GPS city detection first, manual selection fallback, city can be changed in settings.
- Light/dark/system themes.
- Modules: TAJ TAXI, TAJ FOOD, TAJ DELIVERY, TAJ MARKET, TAJ SERVICES, TAJ FIT, TAJ SHOPS.
- TAJ TAXI supports company-dispatch and independent driver profiles; both driver request and directory flows are planned.
- TAJ MARKET posts require photo(s), title, description, price, city and contact phone; posts require moderation.
- Business accounts require moderator approval.
- Reviews and comments, user reports, support tickets, Android push notification categories.
- Driver location must be shared only by opt-in and only with the customer for an active assigned order.

## Verified Supabase state
- Project ref: `fitgnxasgqezbffwibcg`; status `ACTIVE_HEALTHY`; region `ap-northeast-1`.
- Existing 11 tables have RLS enabled; 8 new tables were added for business accounts, market listings, taxi drivers, private driver documents, live driver locations, reports, support tickets and push device preferences.
- Signup trigger now copies full name and phone from Auth metadata into `profiles`.
- Service module IDs standardized to the seven `TAJ_*` values; legacy food categories were migrated from `BOMAZAXRAK` to `TAJ_FOOD`.
- Admin/moderator registry is private in `app_private.admin_users`; it has no public client write access.
- Driver license paths are stored in a separate private table; live coordinates are scoped to the driver and the customer on an active assigned order.
- RLS policy composition was revised after the advisor flagged overlapping policies. The latest Supabase security/performance/health checks returned no findings.
- Support tickets are stored in the database; email delivery to the support mailbox is not yet connected.

## Work on branch `rebuild/native-foundation`
- Added a shared native Supabase client with Auth, Postgrest, Storage and Realtime.
- Added an email/password Auth repository and connected the Compose login/register UI.
- Registration collects full name and phone; phone is not used for SMS authentication.
- Added a guest-mode entry point and removed the global floating plus button.
- Added initial data repositories for approved TAJ MARKET listings, approved business profiles and approved online taxi drivers.
- Enabled the Kotlin serialization compiler plugin for typed Supabase DTOs.
- Gradle BuildConfig reads the Supabase URL and publishable key from environment/local.properties.
- Added a GitHub Actions workflow to build and upload a debug APK.

## Not yet complete / not yet verified
- A full Gradle/GitHub Actions build has not yet been confirmed; no workflow run is visible in the connected run lookup.
- The current home screen still needs replacement with service-specific, data-backed screens.
- Remaining work includes city/profile onboarding, listing and business repositories/UI, taxi order dispatch/acceptance, maps/GPS permissions, image uploads, order-bound reviews, support email delivery, Firebase Cloud Messaging, localization resources, notification channels, persistence of preferences, admin UI, tests and APK verification.
- No production APK is being described as ready until the build and runtime flows pass.
