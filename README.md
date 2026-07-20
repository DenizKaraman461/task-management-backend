# Task Management Backend

Bu proje; kullanıcıların oluşturulabildiği, taskların oluşturulabildiği, listelenebildiği, güncellenebildiği, silinebildiği ve birden fazla kullanıcıya atanabildiği REST API tabanlı bir backend uygulamasıdır.

Proje PBI-02 kapsamında implemente edilmiş, PBI-03 kapsamında kod inceleme ve refactoring çalışmaları yapılmış, PBI-04 kapsamında ise response, validation ve hata yönetimi yapısı standartlaştırılmıştır.

## Kullanılan Teknolojiler

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- Jakarta Validation
- JUnit 5
- Mockito
- Maven

## Projeyi Çalıştırma

Ana application class çalıştırılır:

```text
TaskManagementBackendApplication
```

Uygulama varsayılan olarak şu adreste çalışır:

```text
http://localhost:8080
```

## H2 Console

```text
http://localhost:8080/h2-console
```

```text
JDBC URL: jdbc:h2:mem:taskdb
User Name: sa
Password: boş bırakılır
```

## Varsayımlar

- Authentication ve login/register sistemi bulunmamaktadır.
- User modeli, taskların kullanıcılara atanabilmesi için eklenmiştir.
- Role ve TaskStatus bilgileri enum olarak tutulur.
- Bir task birden fazla kullanıcıya atanabilir.
- Task ve User arasında ManyToMany ilişki vardır.
- Task-user ilişkisi `task_users` ara tablosunda tutulur.
- H2 in-memory database kullanıldığı için uygulama kapatıldığında veriler sıfırlanır.
- `createdAt` ve `updatedAt` alanları sistem tarafından otomatik yönetilir.
- Validation işlemleri controller içinde manuel `if` bloklarıyla değil, DTO validasyonları ve global hata yönetimi üzerinden yapılır.

## ServiceResult Response Yapısı

Başarılı ve başarısız işlemler ortak bir `ServiceResult<T>` modeliyle temsil edilir:

```text
data
message
statusCode
success
```

Service katmanı işlem sonucunu üretir. Controller ise service tarafından belirlenen durum kodunu gerçek HTTP status kodu olarak kullanır:

```java
return ResponseEntity
        .status(result.getStatusCode())
        .body(result);
```

Bu yapı sayesinde response body içinde `404` bulunurken gerçek HTTP cevabının yanlışlıkla `200 OK` dönmesi engellenir.

### Başarılı Response Örneği

Gerçek HTTP status:

```text
201 Created
```

```json
{
  "data": {
    "id": 1,
    "title": "Rapor hazirla",
    "status": "TODO"
  },
  "message": "Task başarıyla oluşturuldu",
  "statusCode": 201,
  "success": true
}
```

### Hatalı Response Örneği

Gerçek HTTP status:

```text
404 Not Found
```

```json
{
  "data": null,
  "message": "Task not found with id: 999",
  "statusCode": 404,
  "success": false
}
```

### HTTP Durum Kodları

- `201 Created`: Yeni user veya task oluşturulduğunda
- `200 OK`: Listeleme, tek kayıt getirme ve güncelleme işlemlerinde
- `204 No Content`: Task başarıyla silindiğinde
- `400 Bad Request`: Validation, hatalı JSON veya geçersiz enum durumlarında
- `404 Not Found`: User veya task bulunamadığında
- `500 Internal Server Error`: Beklenmeyen sunucu hatalarında

> Başarılı DELETE işleminde `204 No Content` standardı gereği response body gönderilmez.

## API Endpointleri

### User Endpoints

| Method | Path | Açıklama |
|---|---|---|
| POST | `/api/users` | Yeni kullanıcı oluşturur |
| GET | `/api/users` | Tüm kullanıcıları listeler |
| GET | `/api/users/{id}` | ID ile kullanıcı getirir |

### Task Endpoints

| Method | Path | Açıklama |
|---|---|---|
| POST | `/api/tasks` | Yeni task oluşturur |
| GET | `/api/tasks` | Tüm taskları listeler |
| GET | `/api/tasks/{id}` | ID ile task getirir |
| PUT | `/api/tasks/{id}` | Task günceller |
| DELETE | `/api/tasks/{id}` | Task siler |

## Örnek Requestler

### User Oluşturma

```json
{
  "name": "Deniz",
  "email": "deniz@example.com",
  "role": "USER"
}
```

### Task Oluşturma

```json
{
  "title": "Rapor hazirla",
  "description": "Analiz dokumanini guncelle",
  "status": "TODO",
  "userIds": [1, 2]
}
```

### Task Güncelleme

```json
{
  "title": "Rapor hazirla guncellendi",
  "description": "Implementation asamasi yapilacak",
  "status": "IN_PROGRESS",
  "userIds": [1]
}
```

## API Test Scriptini Çalıştırma

Önce uygulama başlatılır, ardından proje ana klasöründe:

```powershell
powershell -ExecutionPolicy Bypass -File .\api-test.ps1
```

Script kullanıcı oluşturma, listeleme, task oluşturma, listeleme ve güncelleme işlemlerini gerçekleştirir.

H2 tabloları:

```sql
SELECT * FROM USERS;
SELECT * FROM TASKS;
SELECT * FROM TASK_USERS;
```

## PBI-03 — Code Review ve Refactoring

PBI-03 kapsamında yeni bir iş özelliği eklenmeden mevcut kodun okunabilirliği ve mimari düzeni iyileştirilmiştir.

### Kod İncelemesinde Belirlenen Noktalar

- Entity → response DTO dönüşüm kodları service classlarında bulunuyordu.
- Aynı User → UserResponse dönüşümü birden fazla yerde tekrar ediyordu.
- Service classları hem iş kurallarından hem de mapping işlemlerinden sorumluydu.
- Response üretim sorumlulukları katmanlar arasında yeterince net ayrılmamıştı.
- Test kapsamının genişletilmesi gerekiyordu.

### Yapılan Refactoring

- `UserMapper` ve `TaskMapper` classları eklendi.
- Entity → response DTO dönüşümleri mapper katmanına taşındı.
- Tekrarlayan mapping kodları service classlarından kaldırıldı.
- `UserService` ve `TaskService` iş kuralları ile repository işlemlerine odaklanacak şekilde sadeleştirildi.
- Ortak sonuç modeli olarak `ServiceResult<T>` kullanıldı.
- Controllerlar, service sonucundaki `statusCode` değerini gerçek HTTP response statusu olarak kullanacak şekilde düzenlendi.
- Unit testler TP, TN, FP ve FN senaryolarıyla genişletildi.

### Neden Yapıldı?

- Kod tekrarı azaltıldı.
- Sorumluluklar daha net ayrıldı.
- Service classları kısaldı.
- Okunabilirlik arttı.
- DTO dönüşümleri tek bir yerden yönetilebilir hale geldi.
- Bakım maliyeti azaltıldı.

### Öncesi ve Sonrası

**Öncesi**

```text
Controller
    ↓
Service → iş kuralları + repository işlemleri + DTO mapping
    ↓
Response DTO
```

**Sonrası**

```text
Controller → gerçek HTTP statusu döndürür
    ↓
Service → iş kuralları + ServiceResult
    ↓
Mapper → Entity → Response DTO
    ↓
Repository
```

İş kuralları ve endpointlerin temel amaçları korunmuştur. Refactoring sonrasında tüm unit testlerin geçmesiyle mevcut davranış doğrulanmıştır.

## PBI-04 — Global Error Handling ve Validation

PBI-04 kapsamında hata yönetimi ve validation response yapısı standartlaştırılmıştır.

### Global Hata Yönetimi

`GlobalExceptionHandler`, controllerlara ulaşan framework ve uygulama hatalarını merkezi olarak yönetir.

Temel hata tipleri:

- `MethodArgumentNotValidException`: DTO validation hataları
- `HttpMessageNotReadableException`: Hatalı JSON veya geçersiz enum değerleri
- `Exception`: Beklenmeyen genel hatalar

Business seviyesindeki bulunamama ve geçersiz ilişki sonuçları service katmanında `ServiceResult.failure(...)` ile aynı response formatında üretilir.

Client tarafına stack trace, SQL hatası, Java class/package bilgisi veya internal exception detayı gönderilmez.

### Tutarlı Hata Response Formatı

```json
{
  "data": null,
  "message": "Hatanın kullanıcıya uygun açıklaması",
  "statusCode": 400,
  "success": false
}
```

### Örnek Hata Çıktıları

#### Validation Hatası — 400

```json
{
  "data": null,
  "message": "Title is required",
  "statusCode": 400,
  "success": false
}
```

#### Geçersiz JSON veya Enum — 400

```json
{
  "data": null,
  "message": "Request body geçersiz veya enum değeri hatalı",
  "statusCode": 400,
  "success": false
}
```

#### Kayıt Bulunamadı — 404

```json
{
  "data": null,
  "message": "Task not found with id: 999",
  "statusCode": 404,
  "success": false
}
```

#### Beklenmeyen Hata — 500

```json
{
  "data": null,
  "message": "Beklenmeyen bir hata oluştu",
  "statusCode": 500,
  "success": false
}
```

### Controllerların Sadeleşmesi

Controllerlar iş kuralı veya hata mesajı üretmez. Yalnızca requesti alır, service metodunu çağırır ve service sonucundaki gerçek HTTP durum kodunu response olarak döndürür.

## Unit Testler

Service katmanı için toplam 24 unit test bulunmaktadır.

### Test Matrisi

Altı farklı senaryonun her biri için TP, TN, FP ve FN kontrolleri uygulanmıştır:

1. `getUserById` — user var/yok
2. `createTask` — atanacak user var/yok
3. `getTaskById` — task var/yok
4. `updateTask` — güncellenecek task var/yok
5. `updateTask` — atanacak user var/yok
6. `deleteTask` — task var/yok

### TP, TN, FP ve FN

- **TP:** Kayıt gerçekten var ve service başarılı sonuç döndürür.
- **TN:** Kayıt gerçekten yok ve service başarısız sonuç döndürür.
- **FP kontrolü:** Kayıt yokken service'in yanlışlıkla başarılı sonuç döndürmediği doğrulanır.
- **FN kontrolü:** Kayıt varken service'in yanlışlıkla başarısız sonuç döndürmediği doğrulanır.

Testleri çalıştırmak için:

```powershell
mvn clean test
```

Son test sonucu:

```text
TaskServiceTest: 20
UserServiceTest: 4

Tests run: 24
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

## Veritabanı Tabloları

- `USERS`
- `TASKS`
- `TASK_USERS`

`TASK_USERS` tablosu ManyToMany ilişki için kullanılan ara tablodur.