
# Многопоточный агрегатор данных из REST API

## Описание проекта

Консольное Java-приложение для получения данных из нескольких открытых REST API, преобразования ответов к единой модели и сохранения результатов в файлы JSON или CSV.

Проект разрабатывается в рамках курсовой работы «Разработка многопоточного агрегатора данных из REST API».

На текущем этапе реализована однопоточная версия приложения. Архитектура разделена на отдельные компоненты, что позволяет в дальнейшем добавить многопоточную обработку.

## Используемые API

Для получения данных используются три открытых REST API, не требующих API-ключа.

| Источник | API | Получаемые данные |
|---|---|---|
| `weather` | [Open-Meteo](https://open-meteo.com/) | Текущая погода и погодные показатели |
| `crypto` | [CoinGecko](https://www.coingecko.com/en/api) | Информация о криптовалютах и их стоимости |
| `geo` | [Nominatim](https://nominatim.org/release-docs/latest/api/Search/) | Географическая информация и координаты мест |

## Основные возможности

- Получение данных из нескольких REST API.
- Преобразование ответов API к единой модели `AggregatedRecord`.
- Использование общего интерфейса `DataSource` для источников данных.
- Выполнение HTTP-запросов с помощью стандартного Java HTTP Client.
- Сохранение результатов в форматах JSON и CSV.
- Чтение ранее сохранённых данных.
- Создание нового файла или добавление данных к существующим.
- Обработка ошибок при обращении к API.
- Выбор источников и формата хранения через аргументы командной строки.

## Технологии

- Java 21+
- Maven
- Jackson — обработка JSON и поддержка Java Time.
- Java HTTP Client — выполнение HTTP-запросов.
- CSV — хранение данных в табличном формате.

## Требования

Для сборки и запуска проекта необходимы:
- JDK 21 или новее.
- Maven 3.9 или новее.
- Подключение к интернету для обращения к REST API.

## Сборка проекта

Клонирование репозитория:

```bash
git clone https://github.com/EGGorkaa/REST-API-agregator.git
cd REST-API-agregator
```

Сборка:

```bash
mvn clean package
```

После успешной сборки создаётся исполняемый JAR-файл:

```text
target/rest-aggregator-1.0.0.jar
```

## Запуск приложения

Приложение можно запустить через Maven:

```bash
mvn exec:java "-Dexec.args=fetch --apis weather --format json --mode create --file data.json"
```

Также можно запустить собранный JAR-файл:

```bash
java -jar target/rest-aggregator-1.0.0.jar fetch --apis weather --format json --mode create --file data.json
```

## Команды приложения

### Получение данных — `fetch`

Команда `fetch` выполняет запросы к выбранным API и сохраняет полученные данные в файл.

Общий формат:

```text
fetch --apis <источники> --format <json|csv> --mode <create|append> --file <путь>
```

Параметры:

| Параметр | Описание |
|---|---|
| `--apis` | Источники данных: `weather`, `crypto`, `geo`. Можно указать несколько через запятую |
| `--format` | Формат файла: `json` или `csv` |
| `--mode` | Режим записи: `create` — создать файл заново, `append` — добавить данные |
| `--file` | Путь к файлу для сохранения результатов |

Примеры:

Получение данных о погоде в JSON:

```bash
mvn exec:java "-Dexec.args=fetch --apis weather --format json --mode create --file data.json"
```

Получение данных из всех трёх API:

```bash
mvn exec:java "-Dexec.args=fetch --apis weather,crypto,geo --format json --mode create --file all-data.json"
```

Сохранение данных о погоде в CSV:

```bash
mvn exec:java "-Dexec.args=fetch --apis weather --format csv --mode create --file data.csv"
```

Добавление новых данных в существующий файл:

```bash
mvn exec:java "-Dexec.args=fetch --apis weather --format json --mode append --file data.json"
```

### Чтение данных — `read`

Команда `read` загружает ранее сохранённые данные и выводит их в консоль.

Общий формат:

```text
read --format <json|csv> --file <путь>
```

Примеры:

Чтение JSON:

```bash
mvn exec:java "-Dexec.args=read --format json --file data.json"
```

Чтение CSV:

```bash
mvn exec:java "-Dexec.args=read --format csv --file data.csv"
```

## Структура проекта

```text
src/main/java/ru/course/aggregator/
│
├── Main.java
├── ApplicationFactory.java
│
├── cli/
│   └── CliApplication.java
│
├── http/
│   ├── ApiHttpClient.java
│   └── JdkApiHttpClient.java
│
├── model/
│   └── AggregatedRecord.java
│
├── service/
│   └── AggregationService.java
│
├── source/
│   ├── DataSource.java
│   ├── WeatherSource.java
│   ├── CryptoSource.java
│   └── GeoSource.java
│
└── storage/
    ├── Storage.java
    ├── JsonStorage.java
    └── CsvStorage.java
```

## Архитектура приложения

Приложение построено с использованием объектно-ориентированного подхода и разделением ответственности между компонентами.

- **CLI** — обработка аргументов командной строки и взаимодействие с пользователем.
- **HTTP** — выполнение HTTP-запросов к внешним API.
- **Model** — единая модель `AggregatedRecord` для представления полученных данных.
- **Source** — отдельные классы для работы с каждым REST API.
- **Service** — координация получения и агрегации данных.
- **Storage** — интерфейс и реализации для сохранения и чтения JSON и CSV.
- **ApplicationFactory** — создание объектов приложения и связывание зависимостей.

Поток обработки данных:

```text
CLI
 |
 v
AggregationService
 |
 v
DataSource
 |
 v
ApiHttpClient
 |
 v
REST API
 |
 v
Преобразование ответа в AggregatedRecord
 |
 v
Storage
 |
 v
JSON / CSV
```

Зависимости между основными компонентами передаются через конструкторы. Создание и связывание объектов приложения сосредоточено в `ApplicationFactory`.

## Текущий этап разработки

На первом этапе реализована однопоточная версия агрегатора:

- работа с тремя REST API;
- единая модель данных;
- получение и преобразование ответов API;
- сохранение и чтение JSON и CSV;
- консольный интерфейс;
- разделение приложения на логические компоненты.

Многопоточность является следующим этапом развития проекта и в текущей версии ещё не реализована.
