# Mobilitybox Ticketing for Android (Kotlin)

[![](https://jitpack.io/v/themobilitybox/MobilityboxTicketingAndroidSDK.svg)](https://jitpack.io/#themobilitybox/MobilityboxTicketingAndroidSDK)

Documentation in our [Wiki](https://github.com/themobilitybox/MobilityboxTicketingAndroidSDK/wiki)

## Ticket JSON (de)serialization

`MobilityboxTicket` exposes a stable, round-trippable JSON API backed by the SDK's own Gson
configuration, so the output matches the shape the Mobilitybox backend emits as `service_json`.
Use it to persist a ticket (DB/disk) or transport it, instead of reflecting your own Gson into the
SDK's data classes.

```kotlin
// Serialize to canonical Mobilitybox ticket JSON (same shape as backend `service_json`)
val json: String = ticket.toJson()

// Parse it back (inverse of toJson)
val restored: MobilityboxTicket = MobilityboxTicket.fromJson(json)
```

```java
// Java
String json = ticket.toJson();
MobilityboxTicket restored = MobilityboxTicket.fromJson(json);
```

Runtime-only fields (`createdAt`, `wasReactivated`) are excluded from the JSON, so
`toJson()` → `fromJson()` is stable.
