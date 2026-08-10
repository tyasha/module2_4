# Прогресс модуля — HTTP / Servlets / Tomcat / REST

> Это «состояние» модуля: предмет, стек, источники, что пройдено, текущая тема, практика.
> Методология (как вести обучение) — в `CLAUDE.md`. Банк вопросов — в `review.md`.
> Обновлять по ходу: «Текущая тема» — сразу после каждой завершённой темы.

## Предмет и стек
- **Предмет**: протокол HTTP, Java Servlets, сервер приложений Tomcat, построение REST API
  поверх Servlets (без Spring), доступ к БД через Hibernate, версионирование схемы через Flyway
- **Технологии**: Java, MySQL, Hibernate, HTTP, Servlets, Maven, Flyway, Swagger
- **Официальная документация** (для точного синтаксиса):
  - Jakarta Servlet API: https://jakarta.ee/specifications/servlet/
  - Apache Tomcat: https://tomcat.apache.org/tomcat-10.1-doc/
  - Hibernate ORM: https://hibernate.org/orm/documentation/
  - Jakarta Persistence (JPA): https://jakarta.ee/specifications/persistence/
  - Flyway: https://documentation.red-gate.com/fd/flyway-documentation
  - MySQL Reference Manual: https://dev.mysql.com/doc/refman/8.4/en/
  - Maven: https://maven.apache.org/guides/
  - OpenAPI/Swagger: https://swagger.io/docs/specification/about/

## Источники обучения (материалы ментора)
Основа — материалы ментора. Текущий прогресс по основному курсу обновлять здесь.
- https://proselyte.net/tutorials/http-tutorial/ — HTTP-протокол
- https://proselyte.net/tutorials/servlets/ — Servlets
- https://proselyte.net/tomcat-for-devs/ — Tomcat для разработчика
- https://habr.com/post/26316/
- https://habr.com/post/334138/
- https://habr.com/post/333626/
- https://habr.com/post/137924/
- https://habr.com/ru/post/483202/
- https://habr.com/ru/post/351890/

**Важно (см. CLAUDE.md → «Ментор даёт старые статьи»)**: часть habr-статей 2011–2019 годов,
Proselyte-туториалы тоже писались под старые версии сервлетов. Ядро (модель запрос/ответ,
жизненный цикл сервлета, потокобезопасность, сессии) не устарело — но синтаксис/пакеты сверять
с актуальной версией: **javax.servlet → jakarta.servlet** (Tomcat 10+), `web.xml` часто заменён
аннотациями (`@WebServlet`), устаревшие практики (например, ручная синхронизация вместо
thread-safe подхода) явно проговаривать и заменять современным аналогом.

## Текущая тема
*(сюда — что разбираем прямо сейчас, что уже пройдено внутри темы, что осталось)*

2026-07-20: читает https://proselyte.net/tutorials/http-tutorial/ (первые 5 глав). Разобрали
устно: идемпотентность методов (`GET`/`PUT` идемпотентны, `POST` — нет; связал с retry при
обрыве соединения), коды `4xx` vs `5xx`, `Retry-After` при `503`, stateless-природа HTTP и
как поверх неё эмулируется состояние (cookie/session ID), зачем statelessness нужен для
горизонтального масштабирования (любой сервер за балансировщиком обрабатывает любой запрос).

2026-07-21: HTTP-тьюториал (proselyte) прочитан полностью. Дальше по порядку —
https://proselyte.net/tutorials/servlets/ → https://proselyte.net/tomcat-for-devs/ → habr-статьи
по списку источников выше (они предполагают знание Servlets/Tomcat, идут последними).

2026-07-21: Servlets-тьюториал прочитан до главы Exceptions включительно (быстрый проход,
без построчного разбора — по просьбе пользователя вечером). Устно углубили: lifecycle
(1 instance на URL-паттерн, `service()` на каждый запрос в своём потоке → почему нельзя
хранить состояние запроса в instance-полях), `ServletConfig` vs `ServletContext`,
иерархия `Servlet`→`GenericServlet`→`HttpServlet`, обработка исключений (`ServletException`
vs `IOException`, `<error-page>` в `web.xml` по exception-type/error-code, `sendError()`
vs `throw`, грabля с уже закоммиченным response). Актуализация 2026: `javax.servlet`→
`jakarta.servlet` (Tomcat 10+), `web.xml`→аннотации (`@WebServlet` и т.п.) кроме
`<error-page>` — у него аннотации-эквивалента нет. Задан вопрос на применение
(NumberFormatException в doPost без try/catch) — ответ пользователя ещё не получен,
сессия прервалась (пользователь уходил спать).
Осталось: дочитать Servlets-тьюториал дальше главы Exceptions.

2026-07-22/23: дочитан Servlets-тьюториал полностью (RequestDispatcher forward/include/
sendRedirect + POST-redirect-GET, Sessions/HttpSession/JSESSIONID, Filters/chain of
responsibility), плюс полный разбор всех оставшихся глав (Sample App, HTTP Codes, Client
Request, Server Response, Form Handling, Cookies, Database Operations, Date/Time,
Auto-Refresh, Redirect, Page Visits Counter, i18n, File Upload, Email) — статьи прочитаны
через WebFetch для строгой фактической актуализации (без додумывания). Найдены и разобраны
вместе с пользователем реальные баги/анахронизмы в источниках: предсказуемый session_id
(`getRemoteAddr()+new Date()`), голый `Statement` вместо `PreparedStatement`, избыточный
`volatile`+`synchronized` на одном поле, самопротиворечие в главе Redirect (текст обещает
`sendRedirect`, код использует ручной 301), баг в `new Locale("uk_UA")`, устаревший
Commons FileUpload 1.2.2 вместо встроенного Servlet 3.0 `Part`, `javax.mail` 1.4 вместо
`jakarta.mail` + Gmail больше не принимает пароль по SMTP.

Прочитана свежая (март 2026) статья proselyte.net/tomcat-for-devs/ — НЕ legacy, актуальна
как есть. Разобрали архитектуру (Connector/Engine/Host/Context/Wrapper), thread-per-request
модель и её пределы, virtual threads (Java 21+/Loom) в Tomcat 10.1+, сравнение с
Jetty/Undertow/Netty.

Прочитаны 6 habr-статей: 26316 (портлеты — мёртвая технология, не копали глубоко), 334138 и
333626 (повтор материала из proselyte, не разбирали повторно), 137924 (HTTP-basics, уровень
уже пройденного HTTP-тьюториала), 483202 и 351890 (REST) — разобраны подробно: HATEOAS и
Richardson Maturity Model (то, что называют "REST API" — почти всегда не REST по Филдингу),
URI vs media-type версионирование, offset vs cursor пагинация, анахронизмы WADL и OAuth 1.0.

**Теория (HTTP/Servlets/Tomcat/REST) по списку источников ментора закрыта полностью.**
Дальше — практика: разметка модели (`User`/`Event`/`File`) и слоёв под задачу ментора.

## Практика

### Задача от ментора
Реализовать REST API, взаимодействующее с файловым хранилищем: доступ к файлам и история
загрузок.

**Сущности**:
- `User` — id, name, список Event
- `Event` — id, User, File
- `File` — id, name, filePath

**Требования**:
- CRUD для каждой сущности
- Подход MVC
- Сборка — Maven
- БД — Hibernate (аннотации, без XML-конфига маппинга)
- Инициализация схемы БД — Flyway
- Взаимодействие с клиентом — через Postman
- Документация API — Swagger

**Технологии**: Java, MySQL, Hibernate, HTTP, Servlets, Maven, Flyway, Swagger.

### Статус практики
Теория закрыта (HTTP/Servlets/Tomcat/REST-концепции). Начинаем: разметка модели и слоёв.

2026-07-26/27: спроектированы связи (`Event` — владеющая сторона обеих связей, `user_id`/
`file_id`; `File`↔`Event` — один-ко-многим, не один-к-одному, из-за "истории загрузок").
Написаны сущности `User`/`Event`/`File` (пакет `model`, аннотации Hibernate, Lombok) —
перенос+адаптация из module2_3, с рабочим Socratic-разбором найденных багов копипаста:
`mappedBy` в `File.events` указывал на несуществующее поле `writer` (leftover из module2_3),
`Event` использовал `GenerationType.SEQUENCE` — не годится для чистого MySQL (нет нативных
sequences, в отличие от Postgres) → переведено на `IDENTITY`, как у остальных.
Перенесён `HibernateUtil` (синглтон `SessionFactory`, Flyway `migrate()` до
`buildSessionFactory()`, `hbm2ddl.auto=none` — Flyway единолично владеет схемой), под
MySQL: `MySQLDialect` (без версии, в отличие от Hibernate 5 `MySQL8Dialect`), `db.properties`
под docker-compose (`jdbc:mysql://localhost:3306/module2_4`, `app`/`app`).
Написаны 3 Flyway-миграции (`V1__create_user_table`, `V2__create_file_table`,
`V3__create_event_table`) — тоже copy-paste-адаптация с реальными багами по пути:
`BIGSERIAL` (postgres-only тип, в MySQL не существует) → `INT ... AUTO_INCREMENT`;
инлайновый `user_id BIGINT REFERENCES user(id)` в MySQL синтаксически валиден, но
**молча игнорируется** (не создаёт настоящий FK) — нужен отдельный table-level
`FOREIGN KEY (col) REFERENCES tbl(col)` после списка колонок; плюс рассинхрон типов
(`BIGINT` в FK-колонках против `INT` у PK).
Добавлен `flyway-maven-plugin` в `pom.xml` (`mvn flyway:migrate`) для ручного накатывания
миграций в обход деплоя в Tomcat. **Миграции реально прогнаны на живом MySQL в Docker,
проверено `SHOW CREATE TABLE` — оба `CONSTRAINT ... FOREIGN KEY` на месте.**
Repository-слой написан (`GenericRepository<T,ID>` + `AbstractHibernateRepository<T,ID>` +
3 интерфейса + 3 `*RepositoryImpl`, перенос+адаптация из module2_3). Найдены и исправлены
реальные баги copy-paste: несогласованный тип id (`Long` вместо `Integer`, как в сущностях),
`FileRepositoryImpl` с конструктором, требующим параметр (не совпадал с `User`/`EventRepositoryImpl`).

**Важная находка (баг был и в module2_3, не пойман ни там, ни при сдаче)**:
`executeInTransaction()` держал `try (Session session = ...) {...} catch (RuntimeException e)
{ tx.rollback(); throw e; }` — session закрывается try-with-resources ДО того, как выполнится
`catch` того же `try` (JLS-семантика, неочевидно). `tx.rollback()` на уже закрытой сессии кидал
`IllegalStateException` ("connection is closed"), маскируя настоящую причину сбоя (например,
`ConstraintViolationException` от нарушенного UNIQUE). Подтверждено экспериментально —
временным тестом на дубликате `File.name`, до фикса реальная причина терялась, после —
доходит до вызывающего кода как есть. Исправлено: вложенный `try{commit}catch{rollback;throw}`
внутри `try(session)`, а не общий catch снаружи. Добавлено в `review.md`.

Service-слой написан пользователем самостоятельно (интерфейсы + `*ServiceImpl` в пакете
`service.impl`), я только заранее подготовил каркас (сигнатуры интерфейсов + заготовки методов
с TODO). Паттерн одинаковый по всем трём (`User`/`File`/`Event`): `getById` — find-or-throw
`*NotFoundException`, `delete` — проверка `boolean` из репозитория вместо игнорирования,
`update` — подгрузить существующую сущность через `getById` (снимает вопрос о `merge`
по чужому/пустому id) и применить сеттеры входящих полей, `add`/`getAll` — прямой проброс
в репозиторий. Для `Event` отдельно: и `add`, и `update` перед сохранением проверяют через
`userService.getById`/`fileService.getById`, что связанные `User`/`File` реально существуют —
иначе вместо понятного `*NotFoundException` наружу вылезло бы сырое исключение Hibernate/JDBC
о нарушенном FK-constraint (это заметили и исправили в `update`, в `add` уже было).
`mvn compile` — зелёный.

Servlet-слой написан (`servlet/UserServlet`, `FileServlet`, `EventServlet`, все на `@WebServlet`
с `urlPattern` вида `/users/*`, различение списка/по id через `getPathInfo()` + `substring(1)` +
`Integer.parseInt`, тело запроса/ответа — через `ObjectMapper` напрямую, без DTO). `UserServlet`
разбирали построчно (Socratic), `FileServlet`/`EventServlet` пользователь писал сам по образцу
(я только давал каркас класса с TODO по методам — не бизнес-логику).
Добавлен `servlet/ExceptionHandlingFilter` (`@WebFilter("/*")`) — общий перехватчик для всех
сервлетов, снят advice от Spring (`@ControllerAdvice`/`@ExceptionHandler`) на голых сервлетах.
Внутри: `UTF-8` на request/response + `Content-Type: application/json`, `catch (NotFoundException)`
→ `404` + JSON `{"error", "status"}`, отдельный `catch (RuntimeException)` → `500` со статичным
текстом (не `e.getMessage()` — риск утечки внутренних деталей вроде текста SQL-ошибки наружу),
плюс `Logger.SEVERE` с полным stacktrace для непредвиденных ошибок. Ради единого `catch` введён
`exception.NotFoundException` (abstract, `extends RuntimeException`) — `User/Event/FileEntity
NotFoundException` теперь наследуют его вместо `RuntimeException` напрямую.
Из каждого сервлета убран try/catch на `*NotFoundException` — целиком на фильтре.

**Реальный прогон через Postman после деплоя в Tomcat (brew, IntelliJ Tomcat Server) подтвердил
риск из предыдущего абзаца**: `GET /events/1` падал `LazyInitializationException` (сессия Hibernate
закрывается в `try-with-resources` репозитория до того, как Jackson дошёл до сериализации
`Event.user`/`Event.file`, изначально `FetchType.LAZY`), а после перевода на `EAGER` — вылезла
следующая слоем глубже: `User.events`/`File.events` (`@OneToMany`, LAZY по умолчанию) — тоже
`LazyInitializationException`, а если бы сделали и их `EAGER` — была бы бесконечная рекурсия
(`User → events → Event → user → events → ...`).
**Решение — добавлен слой DTO** (обсудили на пальцах: Entity — это "склад" Hibernate/БД, DTO —
"витрина" для клиента, они не обязаны совпадать 1:1, и это разрывает и проблему сессии, и
рекурсию, так как DTO собирается, пока сессия ещё жива, и не содержит обратных ссылок).
Добавлены `dto/UserDto`, `FileDto`, `EventDto` (records; `EventDto` — плоский, `userId`/`fileId`,
не вложенные объекты) и `mapper/UserMapper`, `FileMapper`, `EventMapper` (статические `toDto`/
`toEntity`, написаны пользователем кроме итоговой перекладки в сервлетах — их дописал я в конце
сессии по явной просьбе, чисто механическая правка типов без новой логики). Сервлеты теперь
читают/пишут DTO, конвертируя на границе с сервисом.
`Event.user`/`Event.file` оставлены `FetchType.EAGER` (де-факто дефолт JPA для `@ManyToOne`) —
это и раньше нужно было для того, чтобы `EventMapper.toDto` мог прочитать `getUser().getId()`
без ошибки сессии. `@JsonIgnore` на `events`-коллекциях не понадобился — раз Jackson теперь
вообще не видит Entity, а видит только DTO.

`EventDto` пересмотрен по ходу: изначально плоский (`userId`/`fileId`), затем по инициативе
пользователя переделан на вложенные `UserDto user, FileDto file` (полные данные удобнее для
клиента API "истории загрузок" — не нужно делать отдельные запросы за именем пользователя/файла;
безопасно, потому что это DTO без обратных ссылок, а не Entity).
По пути всплыл `FetchType.LAZY`→`EAGER` на `Event.user`/`Event.file` в `Event.java` — пропадал
после промежуточной правки (не пересохранился), пришлось накатывать второй раз.
**Финально проверено вживую через Postman после деплоя в Tomcat**: `GET /users`, `GET /files`,
`GET /events`, `GET /events/1` — все отдают чистый плоский JSON через DTO, без
`LazyInitializationException` и без рекурсии.

Открытый вопрос (не решали, зафиксировать на будущее): `UserDto`/`FileDto` сейчас не содержат
`events` — история загрузок доступна только через общий `GET /events`, не через "события этого
пользователя" в одном ответе. Технически добавить `List<EventDto> events` в `UserDto` безопасно
(без рекурсии — `EventDto.user` плоский, без обратной ссылки), но требует решить fetch-стратегию
для `User.events`/`File.events` (сейчас LAZY) — обдумать отдельно, не на скорую руку.

2026-07-30: mock-собес по транскрипции созвона ментора с другим учеником (Эльнар, модуль 2.4) —
те же темы, но переформулированные и с актуализацией 2026. Прошли: структура HTTP-сообщения
(request line / headers / пустая строка / body), зачем `Host` (virtual hosting) → TLS SNI и ECH,
HTTP/2 `:authority`, HTTP/3 поверх QUIC; коды ответа по сценарию (400 vs 422, 201 + `Location`,
202 для асинхронщины, 500 и кто его формирует); cookies (`Set-Cookie` vs `Cookie`, асимметрия
атрибутов, `HttpOnly`/`Secure`/`SameSite`, дефолт `SameSite=Lax` и смерть third-party cookies);
HATEOAS и Richardson level 2; stateless за балансировщиком (JWT + отзыв через blacklist или
short-lived access + refresh, sticky sessions, общее хранилище сессий); Tomcat (war vs war
exploded, сканирование `WEB-INF/classes`/`lib` на старте вместо полной рефлексии,
`metadata-complete`, context path / servlet path / path info); иерархия
`Servlet`→`GenericServlet`→`HttpServlet` и диспетчеризация в `doGet` через `getMethod()`;
один instance сервлета + гонка, критерий «опасно не поле, а изменяемое состояние запроса в поле»
(`ObjectMapper`/сервис — stateless, потокобезопасны после настройки).
Провисло (в `review.md` новыми карточками): структура HTTP-запроса, 400 vs 422, 201 + `Location`,
атрибуты cookie, нижние уровни OSI.

**Начат разбор практики по сценарию ментора — главный пробел**: `POST /files` сейчас принимает
JSON `{name, filePath}` и пишет только строку в БД — реального файла на сервере нет. По задаче
клиент должен слать физический файл, сервер — сохранять его в свою папку, затем писать запись в
`files` и создавать `event` (userId из заголовка запроса). Обсудили, что путь задаёт клиент →
path traversal (CWE-22) в обе стороны (запись вне папки хранения, чтение любого файла на отдаче).
Дошли до вопроса «кто должен решать имя и папку на диске» — ответ пользователя не получен,
сессия прервана по времени. Отсюда продолжать в следующий раз.

Осталось: реальный upload файла + связка `File`/`Event`/`User` по сценарию ментора,
валидация входных данных (например, `POST` без `name` сейчас долетит до
`NOT NULL`-constraint БД некрасивой ошибкой), Swagger.

2026-08-01: **реальная сдача модуля ментору провалена** — разбирали транскрипцию звонка
(запись `20260730_YakovByakov.mp4`, речь распознана автоматически, встречаются фонетические
артефакты типа "серлет"→servlet, "пасс-инфо"→`getPathInfo`). Ключевое: ментор смотрел код ДО
перехода на DTO/аннотации (упоминал `web.xml` — сейчас в репо его нет и не было ни в одном
коммите, сервлеты всегда были на `@WebServlet`; пользователь подтвердил, что web.xml по факту
не нужен — версию просто вносим в urlPattern аннотации).

Список замечаний ментора и статус исправления:
1. ✅ Версионирование URL: `@WebServlet` во всех трёх сервлетах переведён на
   `/api/v1/users|files|events/*`. По ходу разобрали, что источник (habr 351890, раздел 4)
   формально рекомендует версионирование через `Accept`-заголовок/media-type как "наиболее
   предпочтительное", а URI-версионирование критикует (ломает существующие URI, негибко) —
   но для задачи ментора и простоты Postman делаем как он просил, URI-based.
2. ✅ Дублирование парсинга id из `pathInfo` вынесено в `util/ControllerUtils.parseId(request)`
   (написал пользователь, я поймал баг — метод был `private`, не вызывался из другого пакета).
   Подставлено во все `doGet`/`doPut`/`doDelete` трёх сервлетов, `mvn compile` зелёный.
3. ✅ Добавлен `servlet/UserFilter` (`@WebFilter("/api/v1/*")`) — проверяет наличие хедера
   `User-Id`, при отсутствии `400 Bad Request` + JSON `{"error","status"}` (по аналогии с
   `ExceptionHandlingFilter`), иначе пропускает дальше по цепочке. Пользователь сначала выставил
   `401 Unauthorized` — поправили на `400` (проговорили разницу: 400 — запрос физически
   некорректен/неполон, 401/403 — про идентификацию/доступ, а `404` — про несуществующий
   ресурс, не про отсутствующий хедер). **Не решено**: `UserFilter` и `ExceptionHandlingFilter`
   оба на `@WebFilter`-аннотациях — порядок вызова между ними спецификацией не гарантирован без
   явного упорядочивания (в проде это может аукнуться, если один фильтр рассчитывает, что другой
   уже отработал). Зафиксировать отдельным review-вопросом на будущее.
4. 🔶 **В работе, не доделано**: реальный upload файла в `FileServlet.doPost`. Разобрали
   Сократически: почему нельзя доверять клиенту имя/путь на диске (path traversal, CWE-22,
   `../../`), что оригинальное имя от клиента идёт в `File.name` (для отображения), а путь на
   диске генерирует сам сервер (потенциально `UUID`, чтобы не было коллизий/traversal). Пользователь
   дошёл до этих выводов сам. Дал скелет метода с `@MultipartConfig`/`Part`/`Files.copy` и
   TODO-заглушками (генерация имени, `userService.getById(userId)` из хедера, сборка
   `File`/`Event` сущностей, `eventService.add`) — **не дозаполнены и не проверены компиляцией**.
   **Начать следующую сессию с этого файла.**
5–9. **Не начаты** (транзакция на File+Event, MapStruct, `application.yml`, SLF4J, unit-тесты
   на контроллер) — по списку ментора, ждут своей очереди после доделки upload.

Рефлексия сессии (ответы пользователя): не собрана — сессия прервана пользователем словом
"завтра доделаем" до того, как успели задать. Задать в начале следующей сессии как часть
закрытия, если пользователь не против ретроактивно.

2026-08-02: без повторения (по просьбе пользователя), продолжили с задачи 4.
1. ✅ Доделан upload файла (`FileServlet.doPost`): `@MultipartConfig` + `Part`, серверное
   имя на диске (`UUID + originalName`) отдельно от `File.name` (оригинальное имя от клиента) —
   разобрали через Сократ path traversal (CWE-22) и то, что клиенту нельзя доверять путь/имя
   на диске. Бизнес-логика (диск + User + File + Event) вынесена из сервлета в сервисы —
   пользователь сам поднял вопрос "разве это не забота сервиса, а не контроллера" и сам дал
   верный ответ на архитектуру.
2. ✅ Транзакция File+Event: `FileRepository.addWithEvent(file, event)` — использует уже
   существующий `cascade = {PERSIST, MERGE}` на `File.events` (заложен в модель ещё раньше) —
   один `session.persist(file)` внутри одной транзакции каскадом сохраняет и `Event`. Разобрали
   границу ответственности: раньше `EventServiceImpl.uploadFile` делал `fileService.upload()`
   (свой `add()`→своя транзакция) + `eventRepository.add()` (ещё одна транзакция) — разбили на
   `FileService.writeToDisk()` (только I/O, transient `File`, без сохранения) +
   `FileService.saveWithEvent(file, event)` → `FileRepository.addWithEvent`.
   **Важный разбор архитектуры (пользователь сам поднял вопрос)**: транзакционная граница
   физически осталась в repository-слое (`AbstractHibernateRepository.executeInTransaction`,
   private→protected), а не "переехала на сервис" в смысле декларативного `@Transactional`
   (в голом Hibernate без Spring такого нет). Разобрали через WebSearch устоявшийся паттерн
   для этого стека — **session-per-request / unit-of-work через Filter** (`Session` открывается
   в фильтре на весь запрос, привязывается к потоку через `getCurrentSession()`, repository-слой
   больше не открывает свою сессию на каждый вызов — "session-per-operation" явно назван
   антипаттерном в источниках). Это более общее и идиоматичное решение, но требует полного
   рефакторинга `AbstractHibernateRepository`. **Осознанно отложено** — ментор на созвоне
   буквально сказал "неважно, какая приблуда, лишь бы на уровне сервиса логика была
   транзакционная и не получилось разъехаться" — точечный фикс через cascade этому критерию
   удовлетворяет. **Технический долг на будущее**: перейти на session-per-request, если будет
   время/понадобится для собеса.
3. ✅ MapStruct подключён (`pom.xml`: `mapstruct` + `mapstruct-processor` +
   `lombok-mapstruct-binding` в annotationProcessorPaths, лежит ПОСЛЕ lombok в списке — важно
   для правильного порядка обработки аннотаций). `UserMapper`/`FileMapper`/`EventMapper`
   переведены с ручных статических методов на `@Mapper`-интерфейсы + `INSTANCE = Mappers
   .getMapper(...)`, `EventMapper` — `uses = {UserMapper.class, FileMapper.class}` для
   вложенного маппинга `User`/`File` внутри `Event`. Все вызовы в трёх сервлетах переведены с
   `XMapper.method()` на `XMapper.INSTANCE.method()`. Сгенерированный код проверен вживую
   (`target/generated-sources/.../EventMapperImpl.java`) — идентичен тому, что раньше писали
   руками.
4. ✅ `db.properties` → `db/application.yml` (структура `db: {url, user, password}`),
   `HibernateUtil` теперь сам построчно парсит YAML (`key: value`, без библиотек — по просьбе
   ментора "сам его парсь"), никакой зависимости на SnakeYAML/Jackson-YAML не добавляли.
5. ✅ SLF4J подключён (`slf4j-api` + `logback-classic`, `src/main/resources/logback.xml` —
   консольный аппендер). `ExceptionHandlingFilter` переведён с `java.util.logging.Logger` на
   `org.slf4j.Logger`. Разобрали, почему SLF4J называют "фасадом" — сам API почти без логики,
   реальная работа у backend'а снизу (logback), backend можно сменить не трогая код с
   `logger.error(...)`.
6. 🔶 **Задача 9 (unit-тесты на контроллер) — в работе**, не начата фактически. Требует
   мокать `HttpServletRequest`/`HttpServletResponse`/`PrintWriter` через Mockito — новый навык
   для пользователя в этом модуле, ещё не тренировали.

По просьбе пользователя ("давай ещё раз разберём сервисы и сервлеты") — независимый ревью всего
слоя (service/repository/servlet) отдан модели Fable (агент, свежий взгляд, без моих выводов —
только транскрипт цитаты ментора про транзакции + текущий код). Разбор подтвердил: session-per-
-operation — системный паттерн всего repository-слоя, не разовая небрежность; `addWithEvent`
формально закрывает то, что просил ментор дословно ("неважно какая приблуда, лишь бы на уровне
сервиса не разъехалось"); session-per-request сейчас — избыточный риск для пересдачи; предложил
средний вариант (`UnitOfWork`-примитив в сервисном слое) как техдолг на будущее, не для сейчас.
Также поднял реальную (не бывшую в списке ментора) дыру: `FileService.writeToDisk()` пишет файл
на диск ДО транзакции — если БД упадёт, файл-сирота остаётся на диске. **Отложено как техдолг**,
не исправляли сейчас.

Проверили руками главный открытый вопрос Fable: работает ли `EventServiceImpl.add()` (прямой
`POST /api/v1/events`) с detached `User`/`File` (как их собирает MapStruct из DTO, без cascade
на этой связи) — написан и прогнан против реальной MySQL (docker-compose поднят) тест
`EventDetachedSanityCheckTest`, **зелёный**: Hibernate корректно вставляет `event` по чужим id
без `TransientPropertyValueException`. Вывод: `UnitOfWork`-рефакторинг НЕ нужен, `addWithEvent`
остаётся единственным и достаточным фиксом транзакционности.

По ходу подготовки теста пользователь сам поймал баг: я по инерции использовал
`fileService.add(new File(name, path))` в тесте — а это ровно тот антипаттерн ("создать File-
запись без реального файла на диске"), который весь день чинили. `FileService.add(File)` и
`FileRepository`-based `add` в сервисном фасаде **убраны полностью** — File теперь создаётся
только через `writeToDisk`+`saveWithEvent` (upload-флоу) либо напрямую через repository (только
для test fixture setup, не production-путь). `FileService`/`FileServiceImpl` больше не содержат
`add()`, полная пересборка+все тесты — зелёные.

**Реальный прогон через Postman (после сборки war и деплоя в Tomcat через IntelliJ)**: поймали
баг в `UserFilter` — он висел на `@WebFilter("/api/v1/*")`, то есть требовал `User-Id` хедер
даже на `POST /api/v1/users` (создание юзера) — курица и яйцо, для создания юзера ещё не может
быть его id. Разобрали с пользователем: хедер по смыслу сценария ментора нужен только там, где
важно "кто выполняет действие" (файлы/события), не при создании самого юзера. Сужено на
`@WebFilter(urlPatterns = {"/api/v1/files/*", "/api/v1/events/*"})`. `postman_collection.json`
приведён в соответствие текущему API: `/api/v1` в путях, `User-Id` хедер на File/Event-запросах,
"Create file" заменён на multipart "Upload file" (JSON-создание файла больше не существует).

**Задача 9 (тесты на контроллер) закрыта.** Добавлены package-private тестовые конструкторы во
все три сервлета (`UserServlet(UserService)`, `FileServlet(FileService, EventService)`,
`EventServlet(EventService)`) — дефолтный публичный конструктор для Tomcat остался, он просто
делегирует в тестовый с `new *ServiceImpl()`. Написаны `UserServletTest`/`FileServletTest`/
`EventServletTest` (по 5 тестов каждый — `doGet` без id/с id, `doPost`, `doPut`, `doDelete`) в
стиле `module2_3` (`@ExtendWith(MockitoExtension.class)`, `@Mock`-поля, `@DisplayName` на
русском, `verify(...)`), мокали `HttpServletRequest`/`HttpServletResponse`/`Part` через
Mockito, тело ответа перехватывали через `PrintWriter`+`StringWriter`. Все 15 тестов зелёные.

**По пути тест поймал реальный баг**: `EventServletTest` на `doPost`/`doPut` с телом
`{"user": {"id": 1}, "file": {"id": 1}}` (ровно как в старой Postman-коллекции) падал
`NullPointerException: name is marked non-null but is null` — `EventDto.toEntity()` через
`UserMapper`/`FileMapper` пытался проставить `null` в `@NonNull`-поле `User.name`/`File.name`,
потому что клиент на создание Event реально передаёт только id, а `EventDto` (спроектированный
для ОТВЕТА, с полными вложенными `UserDto`/`FileDto` — см. запись от 2026-07-27) использовался
и для входа тоже. Пофиксили правильно (не ослабляя `@NonNull` на сущности): завели отдельный
`dto/EventCreateDto` (плоский, `userId`/`fileId` — как EventDto и был ДО переделки на вложенный),
новый метод `EventMapper.toEntity(EventCreateDto)` с `@Mapping(target = "user.id", source =
"userId")` (MapStruct сам собирает вложенный `User`/`File` через no-arg конструктор + сеттер).
`EventServlet.doPost`/`doPut` переведены на `EventCreateDto`, `EventDto` остался только для
ответов (GET). Тесты и Postman-коллекция обновлены под новый плоский формат тела.

**Технический долг, зафиксированный, но НЕ исправленный сегодня** (осознанно отложено,
не в скоупе того, что просил ментор):
1. `FileService.writeToDisk()` пишет файл на диск ДО транзакции БД — при падении транзакции
   файл-сирота остаётся на диске (найдено независимым ревью через Fable).
2. TOCTOU-гонка в `EventServiceImpl.uploadFile`: `userService.getById(userId)` и реальная запись
   идут в разных транзакциях/сессиях — если юзера удалят между ними, вставка `Event` упадёт на
   FK-constraint (`500`, а не аккуратный `404`). Разобрали: FK-ограничение в InnoDB защищает от
   реального рассинхрона данных независимо от границ транзакции (сама проверка `SELECT` без
   лока всё равно не защищает), просто гонка даёт `500` вместо `404`. Настоящий фикс — pessimistic
   locking на чтении, не просто объединение транзакций.
3. Session-per-operation как системный паттерн всего `AbstractHibernateRepository` — более
   идиоматичное решение (session-per-request через Filter) обсудили, не делали ввиду объёма
   риска для пересдачи. `UnitOfWork`-примитив как средний вариант — тоже не реализован, проверено
   тестом, что текущий `addWithEvent` достаточен.

**Все 9 пунктов списка ментора закрыты**: версионирование URL, утилита для id, Filter на хедер,
реальный upload, транзакция File+Event, MapStruct, application.yml, SLF4J, тесты на контроллер.

**2026-08-10 — код-ревью ментора (устно, звонок) и правки по нему.** Модуль сдан на созвон,
теория (HTTP 1.0→3.0, устройство Tomcat: Coyote/Catalina/Jasper, иерархия Engine→Host→Context→
Wrapper, Filter для auth) в целом принята, одна неточность поймана и разобрана: перепутал
дефолтный размер пула потоков Tomcat (сказал 100/200, на деле `minSpareThreads`=10 с расширением
до `maxThreads`=200) — карточка добавлена в `review.md`. По практике ментор дал 9 замечаний,
все внесены:
1. Бизнес-логика убрана из `FileServlet.doPost` — раньше сервлет сам звал `EventService`,
   парсил `User-Id` через `Integer.parseInt`. Теперь: `ControllerUtils.parseUserId()` (по
   аналогии с уже существующим `parseId`) вытаскивает и валидирует id из хедера, а вся оркестрация
   (найти юзера → записать на диск → сохранить File+Event) переехала в
   `FileServiceImpl.uploadFile(...)`, которая возвращает готовый `FileDto` — сервлет теперь
   только маршрутизирует запрос/ответ.
2. `EventService` "оглупили": `uploadFile(...)` переехал в `FileService` целиком (включая
   `writeToDisk`, ставший приватным). У `EventService` из бизнес-методов остался только `add`
   (прямое создание события) — как и раньше, транзакционность File+Event обеспечивает
   `FileRepository.addWithEvent` (один `executeInTransaction` на оба persist через cascade).
3. `EventServlet`: `doPut`/`doDelete` удалены — событие теперь read-only снаружи (`GET`+`POST`),
   апдейтить/удалять аудит-запись через API нельзя. Заодно убраны `EventService.update/delete`
   (мёртвый код без вызывающих).
4. `FileServlet`: `doPut` удалён (обновлять сам файл не имеет смысла), `FileService.update`
   тоже убран как мёртвый код. `doDelete` для файла остался.
5. Добавлен двухстейджевый `Dockerfile` (`maven:3.9-eclipse-temurin-25` → сборка `.war`,
   `tomcat:11-jdk25-temurin` → запуск, war кладётся как `ROOT.war`, т.к. Postman-коллекция и
   `@WebServlet`-маппинги ожидают `/api/v1/...` без префикса контекста).
6. `docker-compose.yml`: добавлен `healthcheck` на `db` (`mysqladmin ping`) и сервис `app`
   (`build: .`) с `depends_on: db: condition: service_healthy`, конфиг через `APP_URL`/
   `APP_USER`/`APP_PASSWORD`/`APP_UPLOAD_DIR` (уже поддерживалось `AppConfig`, просто раньше не
   использовалось для контейнера приложения).

Все тесты (`mvn clean test`) зелёные после рефакторинга, `EventServletTest`/`FileServletTest`
обновлены под новые сигнатуры конструкторов и возврат `FileDto` из `uploadFile`.

**Разобрали диф построчно после правок** (по просьбе пользователя, Сократом — не пересказом).
По ходу разбора пользователь сам уточнил формулировку ментора точнее меня: «можешь только
получить его» про `Event` — значит вообще без ручного создания, не только без update/delete.
Убрал `doPost` у `EventServlet`, `EventService.add`, `EventCreateDto`, лишний маппинг в
`EventMapper` — событие теперь рождается только как побочный эффект `FileService.uploadFile`.

**Не трогали (осознанно, не входило в список ментора)**: техдолг #1 и #2 ниже (файл-сирота на
диске при падении транзакции, TOCTOU на чтении юзера) — по-прежнему открыты, проговорили вслух
почему (два разных ресурса — файловая система и БД — не участвуют в одной транзакции, нужен
compensating action / outbox, overkill для учебного проекта).

**Docker прогнан живьём и работает**: `docker compose up --build` поднял `db`+`app`, оба тега
образов (`maven:3.9-eclipse-temurin-25`, `tomcat:11-jdk25-temurin`) существуют и тянутся.
Поймали реальный баг при первом ручном тесте через Postman: `base_url` в
`postman_collection.json` был `http://localhost:8080/module2_4` — хвост от старого локального
деплоя через IntelliJ (там war реально разворачивался под контекстом `/module2_4`). В контейнере
war лежит как `ROOT.war` (контекст пустой), поэтому `base_url` поправлен на `http://localhost:8080`.

## Пройденные темы
*(детальный журнал по темам — заполняется по ходу, как в модуле 2.3)*

*(пока пусто)*

## Заметки
*(технические детали окружения, версии, решения по инфраструктуре — актуализировать,
устаревшее вычищать)*

- Проект — отдельный Maven-модуль `module2_4`, packaging `war` (Servlets требуют контейнер).
- БД — MySQL в Docker (см. `docker-compose.yml`), в отличие от PostgreSQL в модуле 2.3 —
  повод явно ловить синтаксические различия (например, отсутствие `SEQUENCE` в MySQL, см.
  review-карточку про IDENTITY/SEQUENCE из модуля 2.3).
- `jakarta.servlet-api` подключён со `scope=provided` — реализацию даёт контейнер (Tomcat),
  в собранный `.war` API-джарник попадать не должен.
