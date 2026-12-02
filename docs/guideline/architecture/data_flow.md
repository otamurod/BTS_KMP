# Data and persistence guidance

Keep the order data flow layered.

```text
UI → InteractorApi → Interactor → RepositoryApi → Repository → DataSource → DAO
```

- Domain modules contain business models and `*Api` contracts.
- Data modules contain implementations, Room entities, data sources, and mappers.
- Repositories coordinate data sources and never call DAOs directly.
- Data sources call DAOs and invoke source-specific mappers.
- Mappers convert between Room entities and domain models without business rules.
- Room builders and database modules stay in `data/database`.
- Platform database construction belongs in `androidMain` and `iosMain`.

`SampleDataProvider` contains deterministic, platform-independent order fixtures. The data source converts those domain
orders to Room entities before seeding an empty database. Production code does not construct sample entities in the UI
or database DAO.

