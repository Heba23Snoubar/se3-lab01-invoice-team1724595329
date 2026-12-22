# Testing:

شغّل التطبيق من مجلد `homework3/`:

```powershell
docker compose up -d --build
```

الأمثلة التالية تستخدم `http://localhost:8080`. ابدأ التطبيق من جديد للحصول على قائمة فارغة ومعرّف كتاب يبدأ عادةً من `1`، لأن التخزين داخل الذاكرة.

## 1. قراءة قائمة فارغة

```powershell
curl.exe -i http://localhost:8080/api/books
```

المتوقع: `200 OK` وجسم الاستجابة:

```json
[]
```

## 2. إضافة كتاب صحيح

```powershell
'{"title":"Clean Code","author":"Robert C. Martin","isbn":"9780132350884","publishedYear":2008}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

المتوقع: `201 Created` وجسم استجابة يتضمن الكتاب ومعرّفًا مُنشأً من الخادم، مثل:

```json
{
  "id": 1,
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884",
  "publishedYear": 2008
}
```

قد يختلف `id` إذا لم تبدأ التجربة بمخزن فارغ.

## 3. إضافة كتاب دون عنوان

```powershell
'{"author":"Robert C. Martin"}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

المتوقع: `400 Bad Request` ورسالة `title must not be empty`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "title must not be empty"
}
```

## 4. إضافة كتاب بعنوان فارغ

```powershell
'{"title":"   ","author":"Robert C. Martin"}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

المتوقع: `400 Bad Request` ورسالة `title must not be empty`.

## 5. إضافة كتاب دون مؤلف

```powershell
'{"title":"Clean Code"}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

المتوقع: `400 Bad Request` ورسالة `author must not be empty`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "author must not be empty"
}
```

## 6. إضافة كتاب بمؤلف فارغ

```powershell
'{"title":"Clean Code","author":"   "}' | curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" --data-binary '@-'
```

المتوقع: `400 Bad Request` ورسالة `author must not be empty`.

## 7. قراءة الكتب بعد الإضافة

```powershell
curl.exe -i http://localhost:8080/api/books
```

المتوقع: `200 OK` وقائمة تحتوي الكتاب الذي أُضيف بنجاح. لا تظهر محاولات الإضافة غير الصالحة في القائمة.

## 8. حذف كتاب موجود

استخدم المعرّف الذي أعاده طلب الإضافة الصحيح:

```powershell
curl.exe -i -X DELETE http://localhost:8080/api/books/1
```

المتوقع: `204 No Content` دون جسم للاستجابة.

## 9. حذف كتاب غير موجود

```powershell
curl.exe -i -X DELETE http://localhost:8080/api/books/999999
```

المتوقع: `404 Not Found` ورسالة تتضمن المعرّف، مثل:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Book not found with id: 999999"
}
```

في PowerShell على Windows استخدم `curl.exe` بدلًا من `curl`. أوامر POST أعلاه تمرّر JSON عبر الإدخال القياسي لتفادي مشكلات تهريب علامات الاقتباس.
