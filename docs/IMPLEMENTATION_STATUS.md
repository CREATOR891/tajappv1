# TAJ APP implementation status

## Product decisions
- Native Android only: Kotlin + Jetpack Compose; no WebView.
- Initial launch city: Kulob (Куляб), Tajikistan.
- Languages: Tajik, Russian, English.
- Email + password authentication; email confirmation enabled; phone number is profile data only and is not verified by SMS.
- Guest browsing; authentication required for posting, ordering, and provider/driver work.
- GPS city detection first, manual city selection fallback, editable later in settings.
- Light/dark/system themes.
- Modules: TAJ TAXI, TAJ FOOD, TAJ DELIVERY, TAJ MARKET, TAJ SERVICES, TAJ FIT, TAJ SHOPS.
- Business accounts and TAJ MARKET listings require moderator approval.
- Taxi: dispatcher-affiliated and independent drivers; request flow and driver directory; live location only with driver opt-in and during an active booking.
- Reviews after completed interactions; reports and support tickets.
- Native Android notification channels and per-category preferences.

## Verified repository state
- Existing app was a UI prototype; its login button bypassed authentication and listing dialog did not persist data.
- Supabase project is active and healthy in ap-northeast-1.
- Initial public schema tables have RLS enabled.
- A profile trigger exists; this branch's backend migration extends it to save signup full name and phone metadata.
- Supabase service module values were standardized to TAJ_FOOD (previously BOMAZAXRAK), and checks now accept the seven TAJ modules.
- Supabase security/performance/health advisor checks returned no findings at the time of inspection.

## Work started on this branch
- Shared native Supabase client configured with Auth, Postgrest, Storage and Realtime.
- Email/password authentication repository added.
- Gradle BuildConfig now reads the Supabase URL and publishable key from environment/local.properties.
- GitHub Actions APK workflow added, with Android SDK setup and debug APK artifact upload.

## Not yet complete
The current branch is a foundation, not a finished app. Remaining work includes connecting the Compose screens to repositories, role-based onboarding, public business/listing flows, taxi order acceptance and location privacy, maps/GPS, image uploads, reviews/reports, support email delivery, FCM push delivery, localization, UI tests and APK build verification.
