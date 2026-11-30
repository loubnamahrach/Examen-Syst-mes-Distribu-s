# Système Distribué E-Commerce - Architecture Événementielle (CQRS & Event Sourcing)

Ce projet implémente une architecture de micro-services pilotée par les événements, basée sur les patterns **CQRS** (*Command Query Responsibility Segregation*) et **Event Sourcing**, utilisant **Spring Cloud**, **Axon Framework**, **Axon Server**, **Apache Kafka** et **MySQL**.

---

## 1. Architecture Technique Globale

Le système repose sur un ensemble de micro-services découplés :
* **Services d'infrastructure technique :**
  * **Axon Server** : Event Store et gestionnaire de routage des Commands, Events et Queries.
  * **Kafka Broker & Zookeeper** : Broker de messages pour la diffusion d'événements et le streaming en temps réel.
  * **Discovery Service (Netflix Eureka)** : Enregistrement et découverte dynamique des micro-services.
  * **API Gateway (Spring Cloud Gateway)** : Point d'entrée unique, routage dynamique, répartition de charge et filtrage de sécurité.
  * **Authentication & Authorization (Keycloak / OAuth2 OIDC / JWT)** : Gestion centralisée des identités et sécurisation des accès.
* **Micro-services fonctionnels (Métiers) :**
  * **Customer-Service** : Gestion des clients (Commandes, Événements, Projections JPA, API REST).
  * **Inventory-Service** : Gestion des catégories et produits (Stock, Prix, États).
  * **Order-Service** : Gestion des commandes et lignes de commandes.
  * **Analytics-Service** : Traitement temps réel par fenêtrage temporel (Kafka Streams).
* **Frontend Web :**
  * Interface utilisateur développée en **Angular / React** permettant l'interaction avec le système via la Gateway.

```mermaid
flowchart TD
    Client["Client Web / Mobile (Angular / React)"] -->|HTTP / REST| Gateway["Spring Cloud Gateway (Port 8888)"]
    
    subgraph Securite ["Sécurité"]
        Keycloak["Keycloak / OAuth2 OIDC (Port 8080)"]
    end
    Gateway -.->|Token Validation| Keycloak

    subgraph Registre ["Découverte de Services"]
        Eureka["Eureka Server (Port 8761)"]
    end
    Gateway --> Eureka

    subgraph Infrastructure_Event ["Event Store & Message Bus"]
        AxonServer["Axon Server (Ports 8024 / 8124)"]
        Kafka["Kafka Broker (Port 9092)"]
    end

    subgraph Microservices ["Micro-services Métiers (CQRS / Event Sourcing)"]
        CustomerService["Customer-Service (Port 8081)"]
        InventoryService["Inventory-Service (Port 8082)"]
        OrderService["Order-Service (Port 8083)"]
    end

    subgraph Analytics ["Streaming & Analytics"]
        AnalyticsService["Analytics-Service (Kafka Streams) (Port 8084)"]
    end

    Gateway --> CustomerService
    Gateway --> InventoryService
    Gateway --> OrderService

    CustomerService <--> AxonServer
    InventoryService <--> AxonServer
    OrderService <--> AxonServer

    OrderService -->|Publish Order Events| Kafka
    Kafka -->|Consume Streams| AnalyticsService

    CustomerService -.-> Eureka
    InventoryService -.-> Eureka
    OrderService -.-> Eureka
    AnalyticsService -.-> Eureka
```

---

## 2. Diagramme de Classe Global du Projet

Chaque micro-service métier est subdivisé en :
1. **Partie Command** : Commandes, Handlers, Agrégat Axon, Événements.
2. **Partie Query** : Entités JPA, Projections, Handlers d'événements, DTOs, Repository.

```mermaid
classDiagram
    %% Micro-service Customer
    namespace Customer_Service {
        class Customer {
            +String id
            +String name
            +String address
            +String email
            +String phone
        }
    }

    %% Micro-service Inventory
    namespace Inventory_Service {
        class Category {
            +String id
            +String name
            +String description
            +List~Product~ products
        }

        class Product {
            +String id
            +String name
            +double price
            +int quantity
            +ProductState state
            +Category category
        }

        class ProductState {
            <<enumeration>>
            AVAILABLE
            OUT_OF_STOCK
            PRODUCTION
            ABANDONED
        }
    }

    %% Micro-service Order
    namespace Order_Service {
        class Order {
            +String id
            +Date orderDate
            +Date deliveryDate
            +String deliveryAddress
            +OrderStatus status
            +String customerId
            +List~OrderItem~ orderItems
        }

        class OrderItem {
            +String id
            +String productId
            +int quantity
            +double unitPrice
            +double discount
            +Order order
        }

        class OrderStatus {
            <<enumeration>>
            CREATED
            ACTIVATED
            ABANDONED
            PREPARING
            SHIPPED
            DELIVERED
        }
    }

    Category "1" -- "0..*" Product : contains
    Product --> ProductState
    Order "1" -- "1..*" OrderItem : contains
    Order --> OrderStatus
```

---

## 3. Structure du Répertoire du Projet

```text
.
├── docker-compose.yml          # Déploiement des services middleware (Axon Server, Kafka, Zookeeper, MySQL)
├── discovery-service/          # Micro-service Eureka Discovery Server
├── gateway-service/            # Micro-service Spring Cloud Gateway
├── customer-service/           # Micro-service Customer (CQRS / Axon / MySQL)
├── inventory-service/          # Micro-service Inventory (CQRS / Axon / MySQL)
├── order-service/              # Micro-service Order (CQRS / Axon / Kafka / MySQL)
├── analytics-service/          # Micro-service Kafka Streams Analytics
└── frontend/                   # Application Frontend
```
