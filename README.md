# Task Management Backend

Bu proje, PBI-02 implementation aşaması için geliştirilmiş basit bir Task Management backend uygulamasıdır. Projede kullanıcılar oluşturulabilir, tasklar oluşturulabilir, listelenebilir, güncellenebilir ve silinebilir. Tasklar birden fazla kullanıcıya atanabilir.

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

# Uygulama varsayılan olarak şu adreste çalışır:

http://localhost:8080
# H2 Console

## H2 database console'a şu adresten erişilebilir:

http://localhost:8080/h2-console

## Bağlantı bilgileri:

JDBC URL: jdbc:h2:mem:taskdb
User Name: sa
Password: boş bırakılır

## Varsayımlar

-Authentication yapılmamıştır.
-Login/register sistemi yoktur.
-User modeli, taskların kullanıcılara atanabilmesi için eklenmiştir.
-Role bilgisi enum olarak tutulmuştur.
-TaskStatus bilgisi enum olarak tutulmuştur.
-Bir task birden fazla kullanıcıya atanabilir.
-Bu nedenle Task ve User arasında ManyToMany ilişki kurulmuştur.
-Task-user ilişkisi task_users ara tablosunda tutulur.
-H2 in-memory database kullanılmıştır.
-Uygulama kapatıldığında veriler sıfırlanır.
-createdAt ve updatedAt alanları sistem tarafından otomatik yönetilir.
-Validation controller içinde manuel if bloklarıyla değil, DTO validasyonları ve GlobalExceptionHandler üzerinden yapılır.

# API Endpointleri
## User Endpoints
Method	Path	Açıklama
POST	/api/users	Yeni kullanıcı oluşturur
GET	/api/users	Tüm kullanıcıları listeler
GET	/api/users/{id}	ID ile kullanıcı getirir

## Task Endpoints
Method	Path	Açıklama
POST	/api/tasks	Yeni task oluşturur
GET	/api/tasks	Tüm taskları listeler
GET	/api/tasks/{id}	ID ile task getirir
PUT	/api/tasks/{id}	Task günceller
DELETE	/api/tasks/{id}	Task siler

# Örnek Requestler

## User Oluşturma
{
  "name": "Deniz",
  "email": "deniz@example.com",
  "role": "USER"
}

## Task Oluşturma
{
  "title": "Rapor hazirla",
  "description": "Analiz dokumanini guncelle",
  "status": "TODO",
  "userIds": [1]
}

## Task Güncelleme
{
  "title": "Rapor hazirla guncellendi",
  "description": "Implementation asamasi yapilacak",
  "status": "IN_PROGRESS",
  "userIds": [1]
}
# Testler

Projede service katmanı için unit testler yazılmıştır.

Testleri çalıştırmak için:

mvn test

Eklenen testler:

createUser_success
createTask_success
createTask_userNotFound_throwsException

Testlerden biri hatalı senaryoyu kontrol eder. Olmayan bir userId ile task oluşturulmaya çalışılırsa UserNotFoundException fırlatılması beklenir.

# Veritabanı Tabloları

Uygulama çalıştığında H2 üzerinde şu tablolar oluşur:

USERS
TASKS
TASK_USERS

TASK_USERS tablosu, ManyToMany ilişki için kullanılan ara tablodur.