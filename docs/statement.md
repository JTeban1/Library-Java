# 📘 Guía de la Prueba de Desempeño – Módulo 5.1 Java

**Nombre de la prueba:** LibroNova – Sistema de Gestión de Bibliotecas  
**Módulo de formación:** Módulo 5.1 - Java  


## 🎯 Temas abordados

- Java SE (versión 17 o superior)
- Programación orientada a objetos (POO)
- Interfaces gráficas simples con JOptionPane
- JDBC y transacciones (MySQL o PostgreSQL)
- Arquitectura por capas (controller, service, dao, model)
- Manejo de archivos `.properties`, `.csv` y logs
- Excepciones personalizadas y validaciones de negocio
- Pruebas unitarias con JUnit 5

---

## 🧰 Herramientas y recursos

**Hardware requerido:**

**Software requerido:**
- NetBeans o IntelliJ IDEA
- JDK 17 o superior
- Maven
- MySQL o PostgreSQL + conector JDBC
- JUnit 5
- Git y GitHub
- Docker (opcional)

**Recursos adicionales:**

---

## 🎓 Objetivo de la prueba

Identificar tus capacidades para aplicar los conocimientos teóricos y prácticos adquiridos en Java SE, desarrollando una aplicación funcional de escritorio para la **gestión de bibliotecas**, aplicando POO, persistencia con JDBC, manejo de excepciones, pruebas unitarias y documentación técnica.

La prueba busca medir tu dominio para:
- Desarrollar una aplicación Java SE aplicando POO, archivos, excepciones y pruebas.
- Implementar un sistema de gestión de bibliotecas con control de libros, usuarios y préstamos.
- Aplicar buenas prácticas con arquitectura por capas.
- Documentar correctamente la aplicación con un README.md profesional.
- Defender técnicamente tu solución en una sustentación individual.

---

## 🧩 Estructura de la prueba

El caso de uso a resolver será **LibroNova**, un sistema interno para administrar préstamos y catálogos de libros, socios, usuarios y préstamos con control de roles y validaciones de negocio.

---

### 📍 Parte 1 – Análisis de requisitos
- Identificación de entidades: Libro, Usuario, Socio, Préstamo.
- Diseño de diagrama de clases y de casos de uso.

### 💾 Parte 2 – Modelado y persistencia de datos
- Creación de modelos en Java aplicando POO.
- Implementación de CRUD con JDBC y PreparedStatement.
- Uso de transacciones para operaciones críticas (préstamos y devoluciones).

### 💬 Parte 3 – Interfaz y validaciones
- Construcción de menús con JOptionPane.
- Validaciones de negocio: ISBN único, stock disponible, socio activo.
- Manejo de excepciones con mensajes al usuario y logs en archivo.

### 🗂 Parte 4 – Archivos y configuración
- Archivo `config.properties` con parámetros de conexión y negocio.
- Exportación de reportes CSV: catálogo de libros y préstamos vencidos.
- Registro de actividad y errores en `app.log`.

### 🧪 Parte 5 – Pruebas unitarias y documentación
- Pruebas unitarias con JUnit 5: validación de stock y cálculo de multas.
- Elaboración de `README.md` con pasos, requisitos y capturas.
- Sustentación individual del proyecto.


## 🌐 Idioma

Todo el código, nombres de clases, métodos y variables deben estar en **inglés**.  

## 🧮 Evaluación

**Criterios de la rúbrica (ver Moodle):**
- Arquitectura por capas
- Persistencia JDBC (CRUD y transacciones)
- Validaciones y manejo de excepciones
- Pruebas unitarias
- Documentación profesional
- Uso de Git
- Defensa técnica

---


