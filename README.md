# 📚 Online Library — Мікросервісний книжковий магазин
![Architecture](images/Architech.png)
Повноцінна платформа онлайн-бібліотеки, де користувачі можуть переглядати каталог книг, додавати їх до кошика, оплачувати замовлення та завантажувати придбані книги. Побудована на мікросервісній архітектурі з розгортанням у Kubernetes.

![Архітектура системи](Architech.png)

---

## 🏗️ Архітектура

Система складається з 4 основних сервісів, кожен із яких розгортається як окремий контейнер у кластері Kubernetes:

| Сервіс | Порт | Опис |
|---|---|---|
| **library-frontend** | `80` | React SPA — інтерфейс користувача |
| **library-backend** | `8081` | Основний бекенд — каталог книг, файлове сховище |
| **order-service** | `8083` | Сервіс замовлень — кошик, оплата, історія |
| **payment-provider** | `8082` | Платіжний провайдер — інтеграція з Monobank API |

### Інфраструктурні компоненти

| Компонент | Призначення |
|---|---|
| **PostgreSQL 15** | Реляційна база даних |
| **Keycloak 24** | Аутентифікація та авторизація (OAuth 2.0 / OpenID Connect) |
| **MinIO** | S3-сумісне об'єктне сховище для файлів книг та зображень |
| **Apache Kafka** | Брокер повідомлень для асинхронної комунікації між order-service та payment-provider |
| **NGINX Ingress** | API Gateway / реверс-проксі |

---

## 🛠️ Технологічний стек

### Backend
- **Java 17**
- **Spring Boot** (3.3.0 / 4.0.x)
- **Spring Security** + OAuth 2.0 Resource Server
- **Spring Data JPA** + Hibernate
- **Spring Kafka**
- **MinIO SDK** для роботи з об'єктним сховищем
- **Maven** — система збірки

### Frontend
- **React 18** + **Vite 5**
- **React Router 7** — маршрутизація
- **Axios** — HTTP-клієнт
- **Keycloak JS** — автентифікація на клієнті
- **Lucide React** — іконки

### Інфраструктура
- **Docker** — контейнеризація
- **Kubernetes** — оркестрація
- **NGINX Ingress Controller** — маршрутизація трафіку
- **Docker Compose** — локальна розробка

---

## 📁 Структура проєкту

```
mega-project/
├── library-frontend/       # React SPA (Vite)
│   ├── src/
│   │   ├── components/     # BookCard, BookForm, Navbar
│   │   ├── pages/          # Home, BookDetails, Cart, MyBooks, Orders, AdminDashboard
│   │   ├── providers/      # AuthProvider, CartProvider
│   │   ├── services/       # api.js — Axios інстанси
│   │   └── keycloak.js     # Конфігурація Keycloak
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── library-backend/        # Spring Boot — каталог книг
│   ├── src/main/java/org/example/librarybackend/
│   │   ├── controller/     # BookController, StoregController
│   │   ├── model/          # Book, UploadResponse
│   │   ├── service/        # BookService, FileService, ImagesService
│   │   ├── repository/
│   │   ├── client/         # OrderClient
│   │   ├── config/
│   │   └── security/
│   ├── Dockerfile
│   ├── docker-compose.yml  # Конфігурація для всього стеку
│   └── pom.xml
│
├── order-service/          # Spring Boot — сервіс замовлень
│   ├── src/main/java/org/example/orderservice/
│   │   ├── contrller/      # OrderController
│   │   ├── models/         # Order, Item, TransactionStatus
│   │   ├── service/        # OrderService, BookService, ItemService
│   │   ├── client/         # PaymentClient
│   │   ├── DTO/
│   │   ├── exception/
│   │   └── security/
│   ├── Dockerfile
│   └── pom.xml
│
├── paymentProvider/        # Spring Boot — платіжний сервіс
│   ├── src/main/java/org/example/paymentprovider/
│   │   ├── conroller/      # PayController, Controller, SecurityController
│   │   ├── models/         # Transaction, MonoStatement, TransactionStatus
│   │   ├── services/       # TransactionService
│   │   ├── Clients/
│   │   ├── DTO/
│   │   ├── sheduler/
│   │   └── security/
│   ├── Dockerfile
│   └── pom.xml
│
├── k8s/                    # Kubernetes маніфести
│   ├── namespace.yml
│   ├── Ingress.yml
│   ├── Kafka.yml
│   ├── Keycloak.yml
│   ├── PostgreSQL.yml
│   ├── MinIO.yml
│   ├── MinIO-ingress.yml
│   ├── Library-beckend.yml
│   ├── Library-frontend.yml
│   ├── Order-service.yml
│   └── Payment-provider.yml
│
├── Architech.png           # Діаграма архітектури
├── docker-compose.yml      # (у library-backend/)
└── README.md
```

---

## 🔌 API Endpoints

### Library Backend (`:8081`)

| Метод | Шлях | Опис |
|---|---|---|
| `GET` | `/api/books` | Отримати всі книги |
| `GET` | `/api/books/{id}` | Отримати книгу за ID |
| `POST` | `/api/books` | Створити нову книгу |
| `PUT` | `/api/books/{id}` | Оновити книгу |
| `DELETE` | `/api/books/{id}` | Видалити книгу |
| `POST` | `/api/books/getAmount` | Отримати суму за список книг |
| `GET` | `/api/books/download?bookId={id}` | Завантажити придбану книгу 🔒 |
| `GET` | `/api/files/upload-url?fileName={name}` | Отримати presigned URL для завантаження файлу |
| `GET` | `/api/images/upload-url?fileName={name}` | Отримати presigned URL для завантаження зображення |

### Order Service (`:8083`)

| Метод | Шлях | Опис |
|---|---|---|
| `POST` | `/api/orders` | Створити замовлення 🔒 |
| `POST` | `/api/orders/{id}/pay` | Оплатити замовлення 🔒 |
| `POST` | `/api/orders/callback` | Callback від платіжного провайдера |
| `GET` | `/api/orders/my-books` | Мої куплені книги 🔒 |
| `GET` | `/api/orders/my-orders` | Мої замовлення 🔒 |
| `GET` | `/api/orders/check?userId={}&bookId={}` | Перевірити покупку |

### Payment Provider (`:8082`)

| Метод | Шлях | Опис |
|---|---|---|
| `GET` | `/api/payment/pay?id={id}` | Сторінка оплати (Thymeleaf UI) |

> 🔒 — потребує JWT-токен (Keycloak)

---

## 🚀 Запуск проєкту

### Передумови

- **Java 17+**
- **Maven 3.9+**
- **Node.js 20+** & **npm**
- **Docker** & **Docker Compose**
- **Kubernetes** (minikube / Docker Desktop) + **kubectl**
- **NGINX Ingress Controller**

---

### Варіант 1: Docker Compose (локальна розробка)

1. **Збірка бекенд-сервісів:**

```bash
# Library Backend
cd library-backend
mvn clean install -DskipTests
docker build -t library-backend .

# Order Service
cd ../order-service
mvn clean install -DskipTests
docker build -t order-service .

# Payment Provider
cd ../paymentProvider
mvn clean install -DskipTests
docker build -t payment-provider .

# Frontend
cd ../library-frontend
docker build -t library-frontend .
```

2. **Запуск усіх сервісів:**

```bash
cd library-backend
docker-compose up -d
```

3. **Доступ до сервісів:**

| Сервіс | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Library Backend API | http://localhost:8081 |
| Order Service API | http://localhost:8083 |
| Payment Provider | http://localhost:8082 |
| Keycloak Admin | http://localhost:8080 |
| MinIO Console | http://localhost:9001 |

---

### Варіант 2: Kubernetes

1. **Збірка Docker-образів** (аналогічно Docker Compose)

2. **Застосування маніфестів:**

```bash
kubectl apply -f k8s/namespace.yml
kubectl apply -f k8s/PostgreSQL.yml
kubectl apply -f k8s/Kafka.yml
kubectl apply -f k8s/Keycloak.yml
kubectl apply -f k8s/MinIO.yml
kubectl apply -f k8s/MinIO-ingress.yml
kubectl apply -f k8s/Library-beckend.yml
kubectl apply -f k8s/Order-service.yml
kubectl apply -f k8s/Payment-provider.yml
kubectl apply -f k8s/Library-frontend.yml
kubectl apply -f k8s/Ingress.yml
```

3. **Доступ через Ingress:**

Усі сервіси доступні через єдиний хост: `http://api.library.localhost`

| Шлях | Сервіс |
|---|---|
| `/app/*` | Frontend |
| `/api/books/*` | Library Backend |
| `/api/orders/*` | Order Service |
| `/api/payment/*` | Payment Provider |
| `/realms/*` | Keycloak |

---

### Швидкий перезапуск (CI/CD)

Для пересборки та редеплою окремого сервісу:

```bash
# Приклад для library-backend
cd library-backend
mvn clean install -DskipTests
docker build -t library-backend .
kubectl rollout restart deployment library-backend -n library
```

---

## ⚙️ Конфігурація

### Змінні середовища (Backend)

| Змінна | За замовчуванням | Опис |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/library_db` | URL бази даних |
| `DB_USER` | `user` | Користувач БД |
| `DB_PASSWORD` | `password` | Пароль БД |
| `KEYCLOAK_URL` | `http://localhost:8080/realms/library` | Issuer URI Keycloak |
| `FILE_SERVICE_URL` | `http://localhost:9000` | URL MinIO |
| `FILE_SERVICE_ACCESS_KEY` | `admin` | MinIO access key |
| `FILE_SERVICE_SECRET_KEY` | `password123` | MinIO secret key |
| `ORDER_SERVICE_URL` | `http://localhost:8083` | URL Order Service |
| `FRONT_END_URL` | `http://localhost:3000` | URL фронтенду |

### Змінні середовища (Frontend)

| Змінна | Значення | Опис |
|---|---|---|
| `VITE_KEYCLOAK_URL` | `http://api.library.localhost` | URL Keycloak |
| `VITE_KEYCLOAK_REALM` | `library` | Realm Keycloak |
| `VITE_KEYCLOAK_CLIENT_ID` | `frontend-client` | Client ID |
| `VITE_API_URL` | `http://api.library.localhost` | API бекенду |
| `VITE_ORDER_API_URL` | `http://api.library.localhost` | API замовлень |

---

## 🔐 Автентифікація

Проєкт використовує **Keycloak** як Identity Provider:

- **Realm:** `library`
- **Frontend Client:** `frontend-client` (public client, PKCE)
- **Backend Client:** `library-service` (confidential, service account)
- Усі захищені ендпоінти вимагають JWT-токен у заголовку `Authorization: Bearer <token>`
- Міжсервісна комунікація захищена за допомогою JWT RSA (Kafka callbacks)

---

## 💳 Процес оплати

```
Користувач → Кошик → Створити замовлення (POST /api/orders)
    → Оплата (POST /api/orders/{id}/pay)
        → Redirect на Payment Provider UI
            → Monobank API (переказ коштів)
                → Kafka → Callback до Order Service
                    → Статус замовлення: SUCCESS
                        → Книга доступна для завантаження
```

---

## 📜 Ліцензія

Цей проєкт створено в навчальних цілях.
# Library
