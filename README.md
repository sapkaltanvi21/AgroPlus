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

The JavaFX client uses the Firebase Authentication ID token for Firestore REST
requests. Configure Firestore Security Rules so a signed-in user can access
only documents beneath their own `users/{uid}` path. Do not package a Firebase
service-account private key in the desktop client; rotate any key that has
already been exposed.

Growth progress, observations, farms, and activities are farmer-entered data.
They are not automatic IoT sensor readings. Weather and marketplace checkout
remain informational/demo flows and are not saved as real readings or orders.
