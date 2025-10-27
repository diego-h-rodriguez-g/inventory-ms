[docker-compose.yaml](..%2Fproducts-ms%2Fproducts-ms%2Fdocker-compose.yaml)
[Dockerfile](..%2Fproducts-ms%2Fproducts-ms%2FDockerfile)# Products Microservice - Linktic

Microservicio encargado de la gestión de inventario dentro **Linktic**.  
Desarrollado con **Java 21**, **Spring Boot 3**, **PostgreSQL**, **Docker** y siguiendo la **especificación JSON:API**.

---

## Contenido

1. [Arquitectura general](#arquitectura-general)
2. [Decisiones técnicas y justificaciones](#decisiones-técnicas-y-justificaciones)
3. [Instalación y ejecución](#instalación-y-ejecución)
4. [Autenticación por API Key](#autenticación-por-api-key)
5. [Diagrama de arquitectura](#Diagrama-de-arquitectura)
6. [Autor](#autor)

---

## Arquitectura general

El microservicio **Inventory** sigue una arquitectura basada en microservicios y utiliza el patrón CSR (
Controlador/Service/Repository) y buenas prácticas como principio SOLID. Utiliza *Mockito/Junit* para las pruebas
unitarias y *jaococo* para la visualización de la cobertura

## Decisiones técnicas y justificaciones


El microservicio está diseñado para ser **autónomo y desplegable de forma independiente**,
siguiendo los principios de una arquitectura **de microservicios desacoplada**.

---

## ⚙️ Decisiones técnicas y justificaciones

| Componente / Tecnología | Decisión                                        | Justificación                                                     |
|--------------------------|-------------------------------------------------|-------------------------------------------------------------------|
| **Java 21** | Versión LTS                                     | Compatibilidad a largo plazo                                      |
| **Spring Boot 3.3.x** | Framework versión más reciente                  | Configuraciónde dependencias                                      |
| **Gradle 8.14.3** | Sistema de construcción                         | Más rápido y moderno que Maven                                    |
| **PostgreSQL** | Base de datos relacional                        | Fiabilidad y cubrimiento de principios ACID                       |
| **Spring Security + API Key** | Seguridad del microservicio                     | Uso de apikey cómo mecanismo básico de autenticación              |
| **SpringDoc OpenAPI** | Documentación Swagger            | Documentación de los endpoints                                    |
| **Docker + Docker Compose** | Contenerización                                 | Levantamiento de la app y su BD en ambiente local                 |
| **JSON:API** | Estandarización de respuestas REST              | Promueve consistencia y fácil integración con otros servicios     |

---

## Instalación y ejecución

### Requisitos previos
- **Docker Desktop**
- **Gradle 8.14.3**
- **Java 21**

###  Paso a paso

1. **Clonar el repositorio**

       git clone https://github.com/diego-h-rodriguez-g/inventory-ms.git
       cd products-ms
2. Suba primero el proyecto de **products-ms** puesto que es el encargado de crear la base de datos
 
3. Verificar que el puerto sea el 8081 en application.yaml
   
       server:
         port: 8081

4. Bajar instancias de docker anteriores
       
       docker compose down

5. Construir la imagen (Solo es necesario si el código ha sido modificado)

       docker compose build

6. Levantar la aplicación
       
       docker compose up

7. Acceder a la aplicación vía swagger o colección de postman adjunta

       http://localhost:8081/linktic_products/swagger-ui.html 

8. Para ejecutar test unitarios
        
        ./gradlew clean build jacocoTestReport

9. Para ver el informe de pruebas unitarias
   
         ubicación en PC/products-ms/build/reports/jacoco/test/html/index.html#dn-c


### Autenticación por API Key
     
       http://localhost:8081/linktic_products/swagger-ui.html 

### Diagrama de arquitectura

      +---------------------+         HTTP (x-api-key)         +---------------------+
      |                     |  <-----------------------------> |                     |
      |  inventory-ms       |                                  |   products-ms       |
      |  Reduce inventario  |   Consulta stock y actualiza     |   CRUD productos    |
      |  Consulta cantidades|   producto a través del API      |   y expone datos    |
      +---------+-----------+                                  +----------+----------+
      |         |                                              |
      |         |                                              |
      |         +----------+       +---------------------------+
      |                    |       |
      |        +--------------------------------------+
      |        |         PostgreSQL (Base de Datos)   |
      |        +--------------------------------------+
      |
      [Docker Network: products-ms_products-network]

### Autor

Diego H. Rodríguez G.

