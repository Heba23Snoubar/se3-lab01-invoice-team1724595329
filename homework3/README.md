# Homework 3 — Book Management API

![Homework 3 CI](https://github.com/Heba23Snoubar/se3-lab01-invoice-team1724595329/actions/workflows/homework3-ci.yml/badge.svg)

تطبيق REST API لإدارة الكتب مبني بـ **Spring Boot** على معمارية ثلاث طبقات (Controller → Service → Repository)، مع **GitHub Actions** للبناء التلقائي و**Docker** للتشغيل. التخزين داخل الذاكرة، فتُفقد البيانات عند إعادة تشغيل التطبيق.

العمليات الثلاث المتاحة:

1. عرض قائمة الكتب.
2. إضافة كتاب جديد (مع التحقق من العنوان والمؤلف).
3. حذف كتاب بمعرّفه.

## المتطلبات

اختر إحدى الطريقتين:

- **Java 17** و**Maven 3.9** أو أحدث، أو
- **Docker** (مع Docker Compose) فقط.

## خطوات التشغيل

نفّذ الأوامر التالية من مجلد `homework3/`.

### 1. محلياً عبر Maven

```powershell
mvn spring-boot:run
```

يعمل التطبيق على `http://localhost:8080`.

### 2. بناء ملف jar وتشغيله

```powershell
mvn -B package
java -jar target/book-api.jar
```

### 3. عبر Docker

```powershell
docker compose up --build
```

لإيقافه:

```powershell
docker compose down
```

## واجهة API

| العملية | الطريقة والمسار | النجاح | الأخطاء |
|---|---|---|---|
| عرض الكتب | `GET /api/books` | `200 OK` وقائمة JSON | — |
| إضافة كتاب | `POST /api/books` | `201 Created` والكتاب مع `id` | `400` إذا كان `title` أو `author` فارغاً أو مفقوداً |
| حذف كتاب | `DELETE /api/books/{id}` | `204 No Content` | `404` إذا لم يوجد المعرّف |

> في PowerShell على Windows استخدم `curl.exe` بدلاً من `curl`. أوامر POST تمرّر JSON عبر الإدخال القياسي لتفادي مشاكل علامات الاقتباس.

### عرض الكتب

```powershell
curl.exe -i http://localhost:8080/api/books
```

الاستجابة عند عدم وجود كتب: `200 OK`

```json
[]
```

### إضافة كتاب صحيح

```powershell
'{"title":"Clean Code","author":"Robert C. Martin","isbn":"9780132350884","publishedYear":2008}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

الاستجابة: `201 Created`

```json
{
  "id": 1,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "publishedYear": 2008
}
```

### إضافة كتاب غير صالح (400)

```powershell
'{"author":"Robert C. Martin"}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

الاستجابة: `400 Bad Request`

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "title must not be empty"
}
```

وبالمثل يُرفض الكتاب دون مؤلف أو بمؤلف مكوّن من مسافات فقط، بالرسالة `author must not be empty`.

### حذف كتاب موجود

```powershell
curl.exe -i -X DELETE http://localhost:8080/api/books/1
```

الاستجابة: `204 No Content` دون جسم.

### حذف كتاب غير موجود (404)

```powershell
curl.exe -i -X DELETE http://localhost:8080/api/books/999999
```

الاستجابة: `404 Not Found`

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Book not found with id: 999999"
}
```

أمثلة إضافية في [`docs/api-examples.md`](docs/api-examples.md).

## هيكل المشروع

```text
homework3/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── docs/
│   ├── api-examples.md
│   ├── architecture.md
│   └── screenshots/
└── src/main/java/com/se3/bookapi/
    ├── BookApiApplication.java
    ├── controller/      BookController, GlobalExceptionHandler
    ├── service/         BookService, BookServiceImpl
    ├── repository/      BookRepository, InMemoryBookRepository
    ├── model/           Book
    └── exception/       BookNotFoundException, InvalidBookException
```

### الطبقات الثلاث

- **Controller (Presentation):** يستقبل طلبات HTTP ويحوّلها إلى استدعاءات للـ Service، ويعيد الاستجابة. ويحوّل `GlobalExceptionHandler` الاستثناءات إلى `400` و`404`.
- **Service (Business):** يحتوي منطق العمل، وهو التحقق من أن العنوان والمؤلف غير فارغين، وإطلاق الاستثناء المناسب.
- **Repository (Data):** يخزّن الكتب ويسترجعها، والتنفيذ الحالي `InMemoryBookRepository` يحفظ البيانات في الذاكرة.

تتواصل الطبقات عبر Interfaces مع Constructor Injection. التفاصيل الكاملة في [`docs/architecture.md`](docs/architecture.md).

## التكامل المستمر (CI)

- **اسم الـ workflow:** `Homework 3 CI`، وملفه `.github/workflows/homework3-ci.yml` في جذر المستودع.
- **متى يعمل:** عند كل `push`، ويدوياً من تبويب Actions (`workflow_dispatch`).
- **ما يفعله:** يسحب الكود، ثم يجهّز Java 17 (Temurin)، ثم ينفّذ `mvn -B package` داخل مجلد `homework3/`.

![نجاح الـ Pipeline](docs/screenshots/pipeline-success.png)

## التشغيل عبر Docker

![التطبيق يعمل عبر Docker](docs/screenshots/docker-running.png)

## أعضاء الفريق

| الاسم | GitHub |
|---|---|
| هبة الله محمد سمير سنوبر | [Heba23Snoubar](https://github.com/Heba23Snoubar) |
| عامر ابراهيم برهوق | [amerbarhouk](https://github.com/amerbarhouk) |
| خديجة بشار حسون | [khadijheh](https://github.com/khadijheh) |
| هبة عبد الكريم عباس | [Heba-Abbas](https://github.com/Heba-Abbas) |
| أحمد خيران خالد | [ahmad-khaled-dev](https://github.com/ahmad-khaled-dev) |
