# Task Management Backend

Bu proje, PBI-02 implementation aşaması için geliştirilmiş basit bir Task Management backend uygulamasıdır. Projede kullanıcılar oluşturulabilir; tasklar oluşturulabilir, listelenebilir, güncellenebilir ve silinebilir. Tasklar birden fazla kullanıcıya atanabilir.

PBI-03 kapsamında mevcut kodun davranışı korunarak kod inceleme ve refactoring çalışmaları yapılmıştır.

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

Projeyi çalıştırmak için ana application class çalıştırılır:

```text
TaskManagementBackendApplication
```

Uygulama varsayılan olarak şu adreste çalışır:

```text
http://localhost:8080
```

## H2 Console

H2 database console'a şu adresten erişilebilir:

```text
http://localhost:8080/h2-console
```

Bağlantı bilgileri:

```text
JDBC URL: jdbc:h2:mem:taskdb
User Name: sa
Password: boş bırakılır
```

## Varsayımlar

- Authentication yapılmamıştır.
- Login/register sistemi yoktur.
- User modeli, taskların kullanıcılara atanabilmesi için eklenmiştir.
- Role bilgisi enum olarak tutulmuştur.
- TaskStatus bilgisi enum olarak tutulmuştur.
- Bir task birden fazla kullanıcıya atanabilir.
- Bu nedenle Task ve User arasında ManyToMany ilişki kurulmuştur.
- Task-user ilişkisi `task_users` ara tablosunda tutulur.
- H2 in-memory database kullanılmıştır.
- Uygulama kapatıldığında veriler sıfırlanır.
- `createdAt` ve `updatedAt` alanları sistem tarafından otomatik yönetilir.
- Validation controller içinde manuel if bloklarıyla değil, DTO validasyonları ve `GlobalExceptionHandler` üzerinden yapılır.

## API Response Yapısı

Başarılı ve hatalı cevaplar ortak bir `ApiResponse<T>` yapısı ile dönülür.

Örnek başarılı response:

```json
{
  "data": {
    "id": 1,
    "title": "Rapor hazirla",
    "status": "TODO"
  },
  "message": "Task başarıyla oluşturuldu",
  "statusCode": 201
}
```

Örnek hata response'u:

```json
{
  "data": null,
  "message": "Task not found with id: 999",
  "statusCode": 404
}
```

Kullanılan temel HTTP durum kodları:

- `201 Created`: Yeni user veya task oluşturulduğunda
- `200 OK`: Listeleme, tek kayıt getirme ve güncelleme işlemlerinde
- `204 No Content`: Task silme başarılı olduğunda
- `400 Bad Request`: Validation, hatalı JSON veya geçersiz enum durumlarında
- `404 Not Found`: User veya task bulunamadığında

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

Projede manuel API testlerini hızlıca çalıştırmak için `api-test.ps1` dosyası kullanılabilir.

Önce Spring Boot uygulaması çalıştırılmalıdır:

```text
TaskManagementBackendApplication.java → Run
```

Uygulama çalıştıktan sonra terminalde proje ana klasöründe aşağıdaki komut çalıştırılır:

```powershell
powershell -ExecutionPolicy Bypass -File .\api-test.ps1
```

Bu script sırasıyla şu işlemleri yapar:

- Kullanıcı oluşturur.
- Kullanıcıları listeler.
- Task oluşturur.
- Taskları listeler.
- Task günceller.
- Güncellenmiş taskları tekrar listeler.

Script çalıştıktan sonra H2 Console üzerinden tablolar kontrol edilebilir:

```sql
SELECT * FROM USERS;
SELECT * FROM TASKS;
SELECT * FROM TASK_USERS;
```

## PBI-03 Code Review ve Refactoring

PBI-03 kapsamında yeni özellik eklenmeden mevcut kodun okunabilirliği ve mimari düzeni iyileştirilmiştir.

### Yapılan Değişiklikler

- Entity ve response DTO dönüşümleri service classlarından ayrıldı.
- `UserMapper` ve `TaskMapper` classları eklendi.
- `UserService` ve `TaskService` yalnızca iş kurallarına odaklanacak şekilde sadeleştirildi.
- Service classlarında tekrar eden `mapToUserResponse` kodu kaldırıldı.
- Başarılı cevaplar `ApiResponse<T>` ile standart hale getirildi.
- `GlobalExceptionHandler` hata cevaplarını aynı response formatında dönecek şekilde güncellendi.
- Test senaryoları genişletildi.

### Neden Bu Değişiklikler Yapıldı?

Refactoring öncesinde service classları hem iş kurallarını yürütüyor hem de entity nesnelerini response DTO'lara çeviriyordu. Ayrıca `User` nesnesini `UserResponse` nesnesine çeviren aynı kod birden fazla service içinde tekrar ediyordu.

Mapping işlemlerinin ayrı mapper classlarına taşınmasıyla:

- Kod tekrarı azaltıldı.
- Sorumluluklar daha net ayrıldı.
- Service classları kısaldı ve okunabilirliği arttı.
- Mapping işlemleri tek bir yerden yönetilebilir hale geldi.

### Öncesi ve Sonrası

**Öncesi:**

- Service classları iş kurallarıyla birlikte DTO dönüşümlerini de yapıyordu.
- Aynı `User → UserResponse` dönüşüm kodu birden fazla class içinde bulunuyordu.
- Başarılı ve hatalı response body'leri ortak bir yapıya sahip değildi.

**Sonrası:**

- DTO dönüşümleri `UserMapper` ve `TaskMapper` tarafından yapılıyor.
- Service classları repository ve iş kurallarına odaklanıyor.
- Response'lar `data`, `message` ve `statusCode` alanlarını içeren ortak yapıda dönüyor.
- Refactoring sonrası uygulama davranışı değiştirilmeden bütün testler başarıyla çalışıyor.

## Testler

Projede service katmanı için unit testler yazılmıştır.

Testleri çalıştırmak için IntelliJ Maven panelinden aşağıdaki adım kullanılabilir:

```text
Lifecycle → test
```

Alternatif olarak sistemde Maven kuruluysa:

```text
mvn test
```

### TaskServiceTest

- `createTask_success`
- `createTask_userNotFound_throwsException`
- `getTaskById_success`
- `getTaskById_notFound_throwsException`
- `deleteTask_success`

### UserServiceTest

- `createUser_success`
- `getUserById_success`
- `getUserById_notFound_throwsException`
- `getAllUsers_success`

Toplam 9 test çalıştırılmıştır. Son test sonucunda:

```text
Tests run: 9
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

Başarılı ve hatalı senaryolar birlikte test edilmiştir. Refactoring sonrasında da testlerin tamamı geçtiği için uygulama davranışının korunduğu doğrulanmıştır.

## Veritabanı Tabloları

Uygulama çalıştığında H2 üzerinde şu tablolar oluşur:

- `USERS`
- `TASKS`
- `TASK_USERS`

`TASK_USERS` tablosu, ManyToMany ilişki için kullanılan ara tablodur. Aynı `TASK_ID` için birden fazla `USER_ID` bulunması, bir taskın birden fazla kullanıcıya atanabildiğini gösterir.
