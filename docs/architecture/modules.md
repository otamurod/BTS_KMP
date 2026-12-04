# BTS module architecture

This document describes the current module boundaries and the dependency direction for the Kotlin Multiplatform order
application.

## Module list

| Layer   | Module                  | Responsibility                                                                                     |
|---------|-------------------------|----------------------------------------------------------------------------------------------------|
| App     | `androidApp`            | Android application host and `Application`-scoped Koin startup.                                    |
| App     | `shared`                | Compose Multiplatform entry point, shared app wiring, and iOS framework entry point.               |
| Core    | `core/domain`           | Geographic models and location, driving route, and geocoding contracts.                                                |
| Core | `core/data` | Native location, routing, and geocoding adapters with Koin bindings. |
| Core | `core/ui` | Native map view adapters and shared marker artwork. |
| Data    | `data/database`         | Room database, entities, DAOs, schemas, platform builders, and database DI.                        |
| Feature | `feature/orders/domain` | Order models and `OrdersInteractorApi` and `OrdersRepositoryApi` contracts.                        |
| Feature | `feature/orders/data`   | Room data source, mappers, repository and interactor implementations, sample seeding, and data DI. |
| Feature | `feature/orders/ui`     | Compose screens, ViewModels, immutable UI state, previews, and UI DI.                              |
| Host    | `iosApp`                | Native iOS application host that mounts the shared framework.                                      |

## Dependency direction

```text
androidApp / iosApp
          │
          ▼
       shared
       ├── feature/orders/ui ──► feature/orders/domain ──► core/domain
       ├── feature/orders/data ──► feature/orders/domain
       │                         └── data/database
       ├── core/data ──► core/domain
       ├── core/ui ──► core/domain
       └── data/database
```

The UI module depends on domain contracts and models. It never imports the data implementation. The data module
implements domain contracts and is the only feature layer that reaches the database module. The composition root
assembles all implementations through Koin.

Navigation lives in `shared` and uses typed Navigation 3 routes for the list, new order, and order detail ID. The
list route retains its search state and lazy-list position while detail is open.

## Runtime data flow

```text
OrdersScreen
    ▼
OrdersViewModel
    ▼
OrdersInteractorApi
    ▼
OrdersInteractor
    ▼
OrdersRepositoryApi
    ▼
OrdersRepository
    ▼
OrderDbDataSource ──► OrderDbMapper ──► OrdersDao ──► Room
```

The repository coordinates data sources and does not access Room directly. The data source owns DAO calls and
entity-to-domain mapping. `SampleDataProvider` is a pure domain fixture source injected into the data source for
first-run local seeding and consumed by the UI preview without introducing a UI-to-data dependency.

## Dependency injection

`shared` exposes `initKoin`. Android calls it from `BtsApplication` with the Android context. iOS calls it before
creating the shared Compose view controller.

The root Koin setup includes:

- `databaseModule`, with Android and iOS actual implementations.
- `locationModule`, with Android and iOS native foreground location implementations.
- `ordersDataModule`, which includes data source, repository, and interactor modules.
- `ordersUiModule`, which registers the list, detail, and creation ViewModels.

Implementations remain internal where they cross only within their feature module. Public boundaries use `*Api`
contracts.

