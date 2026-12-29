# Google Play submission notes — WellRest

## Two builds
- **play**: the AAB for Google Play (`./gradlew bundlePlayRelease`). No Shizuku: an app that grants itself
  notification access or a battery exemption risks rejection under Device and Network Abuse.
- **github**: the APK on GitHub Releases (`./gradlew assembleGithubRelease`), with one-tap Shizuku setup.

Never upload a 1.8.0 bundle to Play: it still contains Shizuku.

## Steps to publish
1. **Developer account**: new personal account at play.google.com/console/signup, using
   sylvain.rousseau.apps@gmail.com. Fee, identity and phone verification.
2. **Upload key**: add the four repository secrets listed in the README, then run Actions → Android Release.
   The GitHub release then contains `WellRest-X.Y.Z.aab`.
3. **Create the app** in Play Console: name WellRest, English (US), App, Free. Accept Play App Signing.
   The application ID `com.sylvainrousseau.wellrest` is permanent once uploaded.
4. **App content and store listing**: copy the answers below. Graphics are in `shared/store/`.
5. **Closed testing**: upload the AAB, add testers, share the opt-in link. At least 12 testers must stay opted in
   for 14 days in a row.
6. **Apply for production**, answer the questions about the test, then release.

The first AAB is uploaded by hand; later ones go to the internal track automatically once
`PLAY_SERVICE_ACCOUNT_JSON` is set.

## Play Console → App content
**Privacy policy:** https://goudurixx.github.io/wellrest/privacy-policy.html

**App access:** all functionality is available without a login. Note for reviewers: "Automatic start needs the
WHOOP app with a Strength Trainer workout in progress. Without WHOOP, tap START on the main screen to run
the same rest countdown, notification and alert."

**Data safety:** no data collected, no data shared.
- Notification content is processed only on the device and never transmitted (no INTERNET permission),
  so it is not "collected" under Play's definition.
- Encryption in transit: not applicable (no transmission). Data deletion: uninstall removes everything.

**Ads:** no. **Target audience:** 18+ (or 13+), not designed for children.
**Content rating:** questionnaire → utility, no user content → Everyone / PEGI 3.
**Health apps declaration:** fitness utility, no health data collected.

**Foreground service — type `specialUse`** (required, with a video):
- Description: "While a WHOOP strength workout is in progress (detected from the WHOOP app's
  ongoing workout notification), WellRest shows one user-visible notification: 'Ready' between
  sets, and a live rest countdown with a Skip button after each set, ending with one alert sound.
  It also offers buttons to start a rest or open the WHOOP app. The service stops as soon as the
  WHOOP workout notification disappears, or when a rest started outside a workout ends."
- Impact if deferred/interrupted: "The rest countdown would not start when a set ends, would
  freeze or disappear, and the user would not be alerted when their rest is over, which is the
  core purpose of the app."
- Why no other type fits: not media playback, location, health-sensor or data sync; a workout
  lasts far longer than the 3-minute `shortService` limit.
- Video (≤ 1 min, screen recording): start a WHOOP strength workout → WellRest 'Ready'
  notification appears → finish a set → it becomes the rest countdown → it rings → back to
  'Ready' → end the WHOOP workout → the notification disappears.

## Notification access
There is no Play declaration form for NotificationListenerService, but the User Data policy requires
the in-app prominent disclosure (implemented: shown on first launch and before opening the system
screen). Reviewers may ask why: "Core functionality — detects the end of a set from the WHOOP app's
workout notification to start the rest timer automatically. Other apps' notifications are ignored."

## Listing draft
**App name:** WellRest
**Category:** Health & Fitness. **Contact email:** sylvain.rousseau.apps@gmail.com
**Website:** https://goudurixx.github.io/wellrest/
**Graphics:** `shared/brand/icon-512.png`, `shared/store/feature-graphic.png`, `shared/store/phone-*.png`

**Short description (80):** Automatic rest timer that starts when your WHOOP set ends.

**Full description:**
Never lose track of your rest again. WellRest watches the WHOOP Strength Trainer workout
notification on your phone and starts a rest countdown the moment you finish a set. When your
rest is over, a chime plays through your headphones or speaker and the phone vibrates.

• Starts automatically at the end of each set
• Shows the next exercise and a live countdown in your notification shade
• Counts you in with a short buzz at 3, 2, 1
• Adjustable rest: 15 s to 10 min, quick presets
• Start a rest by hand anytime, from the app or the notification
• Cancels itself if you start your next set early
• Private by design: works entirely on your phone, no internet access, no account, no ads

Requires the WHOOP app with a Strength Trainer workout in progress. WellRest is an independent
app and is not affiliated with, endorsed or sponsored by WHOOP, Inc. WHOOP is a trademark of WHOOP, Inc.

## Testing (new personal developer accounts)
New personal Play accounts must run a closed test with at least 12 testers for 14 days before
applying for production access.
