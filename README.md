# Mercedes Team Hub · Лабораторна робота №3

Вебзастосунок на Java 21 і Spring Boot для роботи з таблицями `drivers` та `seasons` у PostgreSQL. Схема підіймається під час старту, а для запису й читання даних використовуються параметризовані JDBC-запити — і через вебформи, і через CLI-команди.

## Запуск

Спочатку підіймаємо базу в Docker, потім запускаємо застосунок:

```powershell
docker compose up -d
mvn spring-boot:run
```

## Зупинити контейнер без втрати даних:

```powershell
docker compose stop
```

## Робота через термінал

У командах на оновлення та видалення підставити id, який повернувся після додавання запису.

```powershell
java -jar target/lab3-0.1.0-SNAPSHOT.jar "insert drivers(full_name='George Russell', nationality='British', car_number=63)"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "insert seasons(year=2026, description='Сезон команди Mercedes')"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "read drivers()"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "read seasons()"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "update drivers(id=1, full_name='George Russell', nationality='British', car_number=63)"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "delete drivers(id=1)"
java -jar target/lab3-0.1.0-SNAPSHOT.jar "delete seasons(id=1)"
```

PostgreSQL слухає лише на локальному інтерфейсі (порт `5433`). Щоб зупинити контейнер зі збереженням даних, виконати `docker compose stop`.
