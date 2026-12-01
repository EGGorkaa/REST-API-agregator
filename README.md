# REST API Aggregator (этап 1)

Консольное Java-приложение: опрашивает несколько открытых REST API, приводит ответы
к единой модели, сохраняет в CSV или JSON и читает данные обратно из файла.

## Выбранные API

Все три API открытые, ключ не нужен.

| Источник (`name`) | API | Параметры запроса | Вложенные данные | Что меняется |
|---|---|---|---|---|
| `weather` | [Open-Meteo](https://open-meteo.com/) `GET /v1/forecast` | `latitude`, `longitude`, `current` | объекты `current`, `current_units` | погода меняется со временем и от координат |
| `books` | [Open Library](https://openlibrary.org/dev/docs/api/search) `GET /search.json` | `q`, `limit`, `fields` | массив `docs[]`, в нём массив `author_name[]` | выдача зависит от запроса |
| `currency` | [Frankfurter](https://frankfurter.dev/) `GET /v1/latest` | `base`, `symbols` | объект `rates{}` | курсы обновляются по рабочим дням |

## Единая модель

`DataRecord`: `source`, `requestParams`, `fetchedAt`, `title`, `value`, `unit`, `details`.
Одно главное числовое значение вынесено в `value`/`unit`, всё остальное, что специфично
для API, лежит в `details`. Один опрос может дать несколько записей
(книги: по записи на книгу, валюты: по записи на валюту).

## Сборка и запуск

Требования: JDK 21+ и Maven 3.9+.

```
mvn clean package
```

Запуск (из корня проекта; файлы результатов появятся в `data/`):

```
java -jar target/api-aggregator-1.0-SNAPSHOT.jar <команда> [опции]
```

### Команды

| Команда | Описание |
|---|---|
| `poll --sources <имена через запятую или all> --format <csv\|json> --mode <overwrite\|append>` | опрашивает API и сохраняет результат. Все три опции обязательны |
| `show --format <csv\|json> [--source <имя>]` | выводит содержимое файла на экран, целиком или по одному API |
| `sources` | список доступных источников |
| `help` | справка |

`--mode overwrite` создаёт файл заново, `--mode append` дописывает в существующий.
Файлы: `data/results.csv` и `data/results.json`.

Примеры:

```
java -jar target/api-aggregator-1.0-SNAPSHOT.jar poll --sources all --format csv --mode overwrite
java -jar target/api-aggregator-1.0-SNAPSHOT.jar poll --sources weather,books --format json --mode append
java -jar target/api-aggregator-1.0-SNAPSHOT.jar show --format csv
java -jar target/api-aggregator-1.0-SNAPSHOT.jar show --format json --source books
```

Коды возврата: `0` успех; `1` ошибка выполнения (в том числе если часть источников не ответила,
при этом ответившие всё равно сохраняются); `2` неправильный вызов программы.

Запуск без сборки jar: `mvn -q compile exec:java "-Dexec.mainClass=ru.kursach.aggregator.cli.Main" "-Dexec.args=sources"`.

## Тесты

```
mvn test
```

Сеть в тестах не используется: HTTP-клиент подменяется (`ApiHttpClient` это интерфейс).

## Архитектура

```
cli/       только консоль: разбор аргументов, вывод, коды возврата, точка входа Main
config/    ApplicationFactory: единственное место, где создаются и связываются объекты ядра
core/
  model/     DataRecord: единая модель
  http/      ApiHttpClient (интерфейс), JdkApiHttpClient, UrlBuilder, ApiException
  source/    DataSource (интерфейс) и по пакету на каждый API: Source + Mapper
  storage/   Storage (интерфейс), CsvStorage, JsonStorage, StorageFactory, WriteMode
  service/   AggregationService (агрегация), SourceRegistry (реестр источников)
```

Зависимости направлены в одну сторону: `cli -> core`. Ядро (`core`, `config`) ничего не знает о консоли.

Поток данных: `CLI -> AggregationService -> DataSource -> ApiHttpClient (HTTP) -> Mapper (JSON -> DataRecord) -> Storage (файл)`.

### Как добавить новый API

1. Создать класс `XxxSource implements DataSource` и `XxxMapper` в новом пакете `core/source/xxx`.
2. Добавить `new XxxSource(...)` в список источников в `ApplicationFactory`.

Существующие классы (агрегатор, CLI, хранилища, реестр) менять не нужно.

### Принятые решения

- **CSV:** словари `requestParams` и `details` хранятся в ячейках как JSON-строки. Так разные API с разными полями живут в одной таблице с фиксированным заголовком, а запятые и кавычки экранирует Commons CSV (RFC 4180).
- **JSON:** файл содержит один массив записей. Дозапись читает массив и записывает его заново через временный файл, чтобы сбой не повредил старые данные.
- **Устойчивость:** сбой одного API не отменяет остальные. Если не получено ни одной записи, файл не изменяется.
- **Потокобезопасность заложена заранее:** методы хранилищ `synchronized`, а `FileStorageFactory` отдаёт один экземпляр на формат.
