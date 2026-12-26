# AgroPlus
my final project

## Farmer data storage

Farmer-entered records are stored in Cloud Firestore under the authenticated
Firebase user:

- `users/{uid}`: farmer profile and application preferences.
- `users/{uid}/farms/{documentId}`: farm profile, soil, and water details.
- `users/{uid}/crops/{documentId}`: crop and growth progress records.
- `users/{uid}/equipment/{documentId}`: farm equipment.
- `users/{uid}/activities/{documentId}`: farm and calendar activities.
- `users/{uid}/farmPlans/active`: the farmer's current farm setup plan.
- `users/{uid}/observations/{documentId}`: crop growth observations.
- `landListings/{listingId}`: land listings published by an administrator for
  the Smart Land Finder. Only records with `status: "available"` and
  `verified: true` are shown to farmers.

Each `landListings` document must contain `name`, `location`, `deal` (`"Buy"`
or `"Rent"`), `areaAcres` (number), `soilType`, `waterAvailability`,
`priceLakhs` (number), `sourceName`, `verifiedAt` (ISO-8601 date/time string),
`status`, and `verified` (boolean). Use the dashboard's exact filter values
for `soilType` (`"Black Soil"`, `"Red Soil"`, `"Sandy Soil"`, `"Clayey Soil"`,
or `"Loamy Soil"`) and `waterAvailability` (`"Low"`, `"Moderate"`, or
`"High"`). `description` is optional. Enter real, verified offers only; the
app does not create or estimate listings.

The JavaFX client uses the Firebase Authentication ID token for Firestore REST
requests. Configure Firestore Security Rules so a signed-in user can access
only documents beneath their own `users/{uid}` path and can read the published
`landListings` collection. Restrict listing writes to a trusted administrator
(for example, using an admin custom claim); do not allow farmers to mark their
own listings as verified. Do not package a Firebase service-account private key
in the desktop client; rotate any key that has already been exposed.

For example, add a root-level rule like this to the existing Firestore rules
and ensure trusted listing publishers receive the `admin` custom claim:

```text
match /landListings/{listingId} {
  allow read: if request.auth != null;
  allow write: if request.auth != null
               && request.auth.token.admin == true;
}
```

Growth progress, observations, farms, and activities are farmer-entered data.
They are not automatic IoT sensor readings. Weather and marketplace checkout
remain informational/demo flows and are not saved as real readings or orders.
