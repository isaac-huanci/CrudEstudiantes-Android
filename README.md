# CrudEstudiantes-Android

Aplicación móvil Android para la gestión de estudiantes (CRUD) con autenticación de usuarios, desarrollada en **Kotlin** y **Firebase** como proyecto del curso de Desarrollo de Aplicaciones Móviles en IDAT.

## Funcionalidades

- **Registro e inicio de sesión** con correo y contraseña (Firebase Authentication).
- **Sesión persistente:** si el usuario ya inició sesión, la app abre directamente la lista de estudiantes.
- **CRUD de estudiantes** en Cloud Firestore: crear, listar, editar y eliminar.
- **Foto del estudiante:** selección desde la galería y subida a Firebase Storage.
- **Validaciones en tiempo real** en todos los formularios (nombres, código, carrera, promedio de 0 a 20, correo y contraseña).
- **Control de duplicados:** no permite registrar dos estudiantes con el mismo código.
- **Confirmación antes de eliminar** un registro.
- **Indicadores de carga** y mensajes de éxito o error para el usuario.

## Tecnologías

| Área | Herramientas |
|---|---|
| Lenguaje | Kotlin |
| Arquitectura | MVVM (ViewModel, Repository, StateFlow) |
| Backend | Firebase Authentication, Cloud Firestore, Cloud Storage |
| Interfaz | Material Components, ViewBinding, Fragments, RecyclerView |
| Asincronía | Kotlin Coroutines |
| Imágenes | Coil |
| SDK | minSdk 24 |

## Estructura del proyecto

```
app/src/main/java/edu/pe/idat/crudestudiantes/
├── adapter/      EstudianteAdapter
├── model/        Estudiante, Usuario
├── repository/   AuthRepository, EstudianteRepository, StorageRepository
├── ui/           LoginFragment, RegistroFragment, EstudianteFragment
├── util/         Validaciones
├── viewmodel/    AuthViewModel, EstudianteViewModel
└── MainActivity
```

## Cómo ejecutar el proyecto

1. Clona el repositorio:
   ```
   git clone https://github.com/isaac-huanci/CrudEstudiantes-Android.git
   ```
2. Ábrelo con **Android Studio**.
3. Crea tu propio proyecto en [Firebase Console](https://console.firebase.google.com) y registra una app Android con el paquete `edu.pe.idat.crudestudiantes`.
4. Activa **Authentication** (correo y contraseña), **Firestore Database** y **Storage**.
5. Descarga tu archivo `google-services.json` y colócalo en la carpeta `app/`.
   > Por seguridad, este archivo no se incluye en el repositorio.
6. Sincroniza Gradle y ejecuta la app en un emulador o dispositivo.

## Capturas de pantalla

<p align="center">
  <img src="login.png" width="200" alt="Login">
  <img src="registro.png" width="200" alt="Registro">
  <img src="lista.png" width="200" alt="Lista de estudiantes">
  <img src="formulario.png" width="200" alt="Formulario">
</p>

## Autor

**Isaac Huanci Chujai**
Egresado de Desarrollo de Sistemas de Información, IDAT
[LinkedIn](https://www.linkedin.com/in/isaac-huanci-chujai-764b992b6) · isaachuancychujai@gmail.com
