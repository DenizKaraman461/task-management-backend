# Task Management Backend

Bu proje, PBI-02 implementation aşaması için geliştirilmiş basit bir Task Management backend uygulamasıdır. Projede kullanıcılar oluşturulabilir, tasklar oluşturulabilir, listelenebilir, güncellenebilir ve silinebilir. Tasklar birden fazla kullanıcıya atanabilir.

## Kullanılan Teknolojiler

* Java 21
* Spring Boot
* Spring Web
* Spring Data JPA
* H2 Database
* Jakarta Validation
* JUnit 5
* Mockito
* Maven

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

* Authentication yapılmamıştır.
* Login/register sistemi yoktur.
* User modeli, taskların kullanıcılara atanabilmesi için eklenmiştir.
* Role bilgisi enum olarak tutulmuştur.
* TaskStatus bilgisi enum olarak tutulmuştur.
* Bir task birden fazla kullanıcıya atanabilir.
* Bu nedenle Task ve User arasında ManyToMany ilişki kurulmuştur.
* Task-user ilişkisi `task_users` ara tablosunda tutulur.
* H2 in-memory database kullanılmıştır.
* Uygulama kapatıldığında veriler sıfırlanır.
* `createdAt` ve `updatedAt` alanları sistem tarafından otomatik yönetilir.
* Validation controller içinde manuel if bloklarıyla değil, DTO validasyonları ve GlobalExceptionHandler üzerinden yapılır.

## API Endpointleri

### User Endpoints

| Method | Path              | Açıklama                   |
| ------ | ----------------- | -------------------------- |
| POST   | `/api/users`      | Yeni kullanıcı oluşturur   |
| GET    | `/api/users`      | Tüm kullanıcıları listeler |
| GET    | `/api/users/{id}` | ID ile kullanıcı getirir   |

### Task Endpoints

| Method | Path              | Açıklama              |
| ------ | ----------------- | --------------------- |
| POST   | `/api/tasks`      | Yeni task oluşturur   |
| GET    | `/api/tasks`      | Tüm taskları listeler |
| GET    | `/api/tasks/{id}` | ID ile task getirir   |
| PUT    | `/api/tasks/{id}` | Task günceller        |
| DELETE | `/api/tasks/{id}` | Task siler            |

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
  "userIds": [1]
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

* Kullanıcı oluşturur.
* Kullanıcıları listeler.
* Task oluşturur.
* Taskları listeler.
* Task günceller.
* Güncellenmiş taskları tekrar listeler.

Script çalıştıktan sonra H2 Console üzerinden tablolar kontrol edilebilir:

```sql
SELECT * FROM USERS;
SELECT * FROM TASKS;
SELECT * FROM TASK_USERS;
```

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

Eklenen testler:

* `createUser_success`
* `createTask_success`
* `createTask_userNotFound_throwsException`

Testlerden biri hatalı senaryoyu kontrol eder. Olmayan bir userId ile task oluşturulmaya çalışılırsa `UserNotFoundException` fırlatılması beklenir.

## Veritabanı Tabloları

Uygulama çalıştığında H2 üzerinde şu tablolar oluşur:

* `USERS`
* `TASKS`
* `TASK_USERS`

`TASK_USERS` tablosu, ManyToMany ilişki için kullanılan ara tablodur.
