# Diagrama de Clases Completo — EduMentor Hub (Backend)

Diagrama UML completo del backend (`cr.ac.ucr.edumentor`) organizado por paquetes: controladores REST (`controller`), DTOs de entrada y salida (`dto_request`, `dto_response`), servicios con métodos de negocio (`service`), seguridad y manejo global de errores (`security_config`), repositorios JPA (`repository`) y entidades/enumeraciones de dominio (`entity`).

![Diagrama de Clases Completo](./diagrama-clases-completo.png)

```mermaid
classDiagram
    direction TB

    namespace controller {
        class AuthController {
            -AuthService authService
            +register(RegisterRequest) AuthResponse
            +login(LoginRequest) AuthResponse
        }
        class UsuarioController {
            -UsuarioService usuarioService
            +me(Usuario) UsuarioResponse
            +listTutores() List~TutorResponse~
            +list() List~UsuarioResponse~
            +getById(Long) UsuarioResponse
        }
        class MateriaController {
            -MateriaService service
            +list() List~MateriaResponse~
            +getById(Long) MateriaResponse
            +create(MateriaRequest) ResponseEntity~MateriaResponse~
            +update(Long, MateriaRequest) MateriaResponse
            +delete(Long) ResponseEntity~Void~
        }
        class DisponibilidadController {
            -DisponibilidadService service
            +list(Long) List~DisponibilidadResponse~
            +getById(Long) DisponibilidadResponse
            +create(Usuario, DisponibilidadRequest) ResponseEntity~DisponibilidadResponse~
            +update(Long, Usuario, DisponibilidadRequest) DisponibilidadResponse
            +delete(Long, Usuario) ResponseEntity~Void~
        }
        class SesionController {
            -SesionService service
            +list(Usuario) List~SesionResponse~
            +getById(Long, Usuario) SesionResponse
            +create(Usuario, SesionRequest) ResponseEntity~SesionResponse~
            +confirmar(Long, Usuario) SesionResponse
            +rechazar(Long, Usuario) SesionResponse
            +cancelar(Long, Usuario) SesionResponse
            +iniciar(Long, Usuario) SesionResponse
            +finalizar(Long, Usuario, FinalizarSesionRequest) SesionResponse
        }
        class RecursoController {
            -RecursoService service
            +list(Long, Usuario) List~RecursoResponse~
            +create(Long, Usuario, RecursoRequest) RecursoResponse
        }
        class EvaluacionController {
            -EvaluacionService service
            +create(Long, Usuario, EvaluacionRequest) EvaluacionResponse
            +getBySesion(Long, Usuario) EvaluacionResponse
            +getCalificacion(Long) CalificacionTutorResponse
        }
    }

    namespace dto_request {
        class LoginRequest {
            <<record>>
            +String email
            +String password
        }
        class RegisterRequest {
            <<record>>
            +String carne
            +String email
            +String password
            +String nombre
            +String apellido
            +Rol rol
        }
        class MateriaRequest {
            <<record>>
            +String codigoMateria
            +String nombreMateria
            +String carrera
            +Integer creditos
        }
        class DisponibilidadRequest {
            <<record>>
            +Integer diaSemana
            +LocalTime horaInicio
            +LocalTime horaFin
            +Boolean estaActivo
        }
        class SesionRequest {
            <<record>>
            +Long tutorId
            +Long materiaId
            +LocalDateTime fechaHora
            +Integer duracionMinutos
            +Modalidad modalidad
        }
        class FinalizarSesionRequest {
            <<record>>
            +String resumen
        }
        class RecursoRequest {
            <<record>>
            +String titulo
            +String urlRecurso
            +String tipoArchivo
        }
        class EvaluacionRequest {
            <<record>>
            +Integer calificacionEstrellas
            +String comentario
        }
    }

    namespace dto_response {
        class AuthResponse {
            <<record>>
            +String token
            +UsuarioResponse user
        }
        class UsuarioResponse {
            <<record>>
            +Long id
            +String carne
            +String email
            +String nombre
            +String apellido
            +Rol rol
            +from(Usuario) UsuarioResponse
        }
        class TutorResponse {
            <<record>>
            +Long id
            +String nombre
            +String apellido
            +from(Usuario) TutorResponse
        }
        class MateriaResponse {
            <<record>>
            +Long id
            +String codigoMateria
            +String nombreMateria
            +String carrera
            +Integer creditos
            +from(Materia) MateriaResponse
        }
        class DisponibilidadResponse {
            <<record>>
            +Long id
            +Long tutorId
            +Integer diaSemana
            +LocalTime horaInicio
            +LocalTime horaFin
            +Boolean estaActivo
            +from(DisponibilidadTutor) DisponibilidadResponse
        }
        class SesionResponse {
            <<record>>
            +Long id
            +Long estudianteId
            +Long tutorId
            +Long materiaId
            +LocalDateTime fechaHora
            +Integer duracionMinutos
            +EstadoSesion estado
            +Modalidad modalidad
            +String resumen
            +from(SesionTutoria) SesionResponse
        }
        class RecursoResponse {
            <<record>>
            +Long id
            +Long sesionId
            +String titulo
            +String urlRecurso
            +String tipoArchivo
            +from(RecursoEstudio) RecursoResponse
        }
        class EvaluacionResponse {
            <<record>>
            +Long id
            +Long sesionId
            +Integer calificacionEstrellas
            +String comentario
            +LocalDateTime fechaEvaluacion
            +from(EvaluacionTutoria) EvaluacionResponse
        }
        class CalificacionTutorResponse {
            <<record>>
            +Long tutorId
            +Double promedio
            +long totalEvaluaciones
        }
    }

    namespace service {
        class AuthService {
            -UsuarioRepository usuarioRepository
            -PasswordEncoder passwordEncoder
            -AuthenticationManager authenticationManager
            -JwtService jwtService
            +register(RegisterRequest) AuthResponse
            +login(LoginRequest) AuthResponse
        }
        class UsuarioService {
            -UsuarioRepository usuarioRepository
            +getById(Long) UsuarioResponse
            +listTutores() List~TutorResponse~
            +list() List~UsuarioResponse~
        }
        class MateriaService {
            -MateriaRepository repository
            +list() List~MateriaResponse~
            +getById(Long) MateriaResponse
            +create(MateriaRequest) MateriaResponse
            +update(Long, MateriaRequest) MateriaResponse
            +delete(Long) void
        }
        class DisponibilidadService {
            -DisponibilidadRepository repository
            +list(Long) List~DisponibilidadResponse~
            +getById(Long) DisponibilidadResponse
            +create(Usuario, DisponibilidadRequest) DisponibilidadResponse
            +update(Long, Usuario, DisponibilidadRequest) DisponibilidadResponse
            +delete(Long, Usuario) void
        }
        class SesionService {
            -SesionRepository sesiones
            -UsuarioRepository usuarios
            -MateriaRepository materias
            -DisponibilidadRepository disponibilidades
            +list(Usuario) List~SesionResponse~
            +getById(Long, Usuario) SesionResponse
            +create(Usuario, SesionRequest) SesionResponse
            +confirmar(Long, Usuario) SesionResponse
            +rechazar(Long, Usuario) SesionResponse
            +cancelar(Long, Usuario) SesionResponse
            +iniciar(Long, Usuario) SesionResponse
            +finalizar(Long, Usuario, FinalizarSesionRequest) SesionResponse
        }
        class RecursoService {
            -RecursoRepository recursos
            -SesionRepository sesiones
            -SesionService sesionService
            +list(Long, Usuario) List~RecursoResponse~
            +create(Long, Usuario, RecursoRequest) RecursoResponse
        }
        class EvaluacionService {
            -EvaluacionRepository evaluaciones
            -SesionRepository sesiones
            -UsuarioRepository usuarios
            -SesionService sesionService
            +create(Long, Usuario, EvaluacionRequest) EvaluacionResponse
            +getBySesion(Long, Usuario) EvaluacionResponse
            +getCalificacion(Long) CalificacionTutorResponse
        }
    }

    namespace security_config {
        class WebConfig {
            +securityFilterChain(...) SecurityFilterChain
            +userDetailsService(UsuarioRepository) UserDetailsService
            +passwordEncoder() PasswordEncoder
            +authenticationManager(AuthenticationConfiguration) AuthenticationManager
            +corsConfigurationSource(List~String~) CorsConfigurationSource
        }
        class JwtService {
            -SecretKey secretKey
            -Duration expiration
            +generateToken(Usuario) String
            +validateAndGetSubject(String) Optional~String~
        }
        class JwtAuthenticationFilter {
            -JwtService jwtService
            -UserDetailsService userDetailsService
            #doFilterInternal(req, res, chain) void
        }
        class GlobalExceptionHandler {
            +handleInvalidInput(Exception) ProblemDetail
            +handleUnexpected(Exception) ResponseEntity~ProblemDetail~
            +handleDataIntegrity(DataIntegrityViolationException) ProblemDetail
            +handleValidation(MethodArgumentNotValidException) ProblemDetail
            +handleAuthentication(AuthenticationException) ProblemDetail
            +handleAccessDenied(AccessDeniedException) ProblemDetail
        }
    }

    namespace repository {
        class UsuarioRepository {
            <<interface>>
            +findByEmailIgnoreCase(String) Optional~Usuario~
            +findByIdForUpdate(Long) Optional~Usuario~
            +existsByEmailIgnoreCase(String) boolean
            +existsByCarneIgnoreCase(String) boolean
            +findByRolOrderByApellidoAscNombreAsc(Rol) List~Usuario~
        }
        class MateriaRepository {
            <<interface>>
            +existsByCodigoMateriaIgnoreCaseAndIdNot(String, Long) boolean
        }
        class DisponibilidadRepository {
            <<interface>>
            +findByTutorIdOrderByDiaSemanaAscHoraInicioAsc(Long) List~DisponibilidadTutor~
        }
        class SesionRepository {
            <<interface>>
            +findByEstudianteIdOrTutorIdOrderByFechaHoraAsc(Long, Long) List~SesionTutoria~
            +findTutorIdById(Long) Optional~Long~
            +findPosiblesTraslapes(Long, Long, LocalDateTime, List~EstadoSesion~) List~SesionTutoria~
        }
        class RecursoRepository {
            <<interface>>
            +findBySesionIdOrderByIdAsc(Long) List~RecursoEstudio~
        }
        class EvaluacionRepository {
            <<interface>>
            +findBySesionId(Long) Optional~EvaluacionTutoria~
            +calificacionPorTutor(Long) CalificacionTutorResponse
        }
    }

    namespace entity {
        class UserDetails {
            <<interface>>
            +getAuthorities() Collection~GrantedAuthority~
            +getPassword() String
            +getUsername() String
        }
        class Rol {
            <<enumeration>>
            ESTUDIANTE
            TUTOR
            COORDINADOR
        }
        class EstadoSesion {
            <<enumeration>>
            REQUESTED
            CONFIRMED
            REJECTED
            CANCELLED
            IN_SESSION
            COMPLETED
            REVIEWED
        }
        class Modalidad {
            <<enumeration>>
            VIRTUAL
            PRESENCIAL
        }
        class Usuario {
            -Long id
            -String carne
            -String email
            -String passwordHash
            -String nombre
            -String apellido
            -Rol rol
            +getAuthorities() Collection~GrantedAuthority~
            +getPassword() String
            +getUsername() String
        }
        class Materia {
            -Long id
            -String codigoMateria
            -String nombreMateria
            -String carrera
            -Integer creditos
        }
        class DisponibilidadTutor {
            -Long id
            -Usuario tutor
            -Integer diaSemana
            -LocalTime horaInicio
            -LocalTime horaFin
            -Boolean estaActivo
        }
        class SesionTutoria {
            -Long id
            -Usuario estudiante
            -Usuario tutor
            -Materia materia
            -LocalDateTime fechaHora
            -Integer duracionMinutos
            -EstadoSesion estado
            -Modalidad modalidad
            -String resumen
        }
        class RecursoEstudio {
            -Long id
            -SesionTutoria sesion
            -String titulo
            -String urlRecurso
            -String tipoArchivo
        }
        class EvaluacionTutoria {
            -Long id
            -SesionTutoria sesion
            -Integer calificacionEstrellas
            -String comentario
            -LocalDateTime fechaEvaluacion
        }
    }

    AuthController --> AuthService
    UsuarioController --> UsuarioService
    MateriaController --> MateriaService
    DisponibilidadController --> DisponibilidadService
    SesionController --> SesionService
    RecursoController --> RecursoService
    EvaluacionController --> EvaluacionService

    AuthController ..> LoginRequest
    AuthController ..> RegisterRequest
    MateriaController ..> MateriaRequest
    DisponibilidadController ..> DisponibilidadRequest
    SesionController ..> SesionRequest
    SesionController ..> FinalizarSesionRequest
    RecursoController ..> RecursoRequest
    EvaluacionController ..> EvaluacionRequest

    AuthService ..> AuthResponse
    AuthResponse --> UsuarioResponse
    UsuarioService ..> UsuarioResponse
    UsuarioService ..> TutorResponse
    MateriaService ..> MateriaResponse
    DisponibilidadService ..> DisponibilidadResponse
    SesionService ..> SesionResponse
    RecursoService ..> RecursoResponse
    EvaluacionService ..> EvaluacionResponse
    EvaluacionService ..> CalificacionTutorResponse

    AuthService --> UsuarioRepository
    AuthService --> JwtService
    UsuarioService --> UsuarioRepository
    MateriaService --> MateriaRepository
    DisponibilidadService --> DisponibilidadRepository
    SesionService --> SesionRepository
    SesionService --> UsuarioRepository
    SesionService --> MateriaRepository
    SesionService --> DisponibilidadRepository
    RecursoService --> RecursoRepository
    RecursoService --> SesionRepository
    RecursoService --> SesionService
    EvaluacionService --> EvaluacionRepository
    EvaluacionService --> SesionRepository
    EvaluacionService --> UsuarioRepository
    EvaluacionService --> SesionService

    WebConfig ..> JwtAuthenticationFilter
    WebConfig ..> JwtService
    WebConfig ..> UsuarioRepository
    JwtAuthenticationFilter --> JwtService
    JwtService ..> Usuario

    UsuarioRepository ..> Usuario
    MateriaRepository ..> Materia
    DisponibilidadRepository ..> DisponibilidadTutor
    SesionRepository ..> SesionTutoria
    RecursoRepository ..> RecursoEstudio
    EvaluacionRepository ..> EvaluacionTutoria

    UserDetails <|.. Usuario : implements
    Usuario --> "1" Rol : rol
    DisponibilidadTutor "0..*" --> "1" Usuario : tutor
    SesionTutoria "0..*" --> "1" Usuario : estudiante
    SesionTutoria "0..*" --> "1" Usuario : tutor
    SesionTutoria "0..*" --> "1" Materia : materia
    SesionTutoria --> "1" EstadoSesion : estado
    SesionTutoria --> "1" Modalidad : modalidad
    RecursoEstudio "0..*" --> "1" SesionTutoria : sesion
    EvaluacionTutoria "0..1" --> "1" SesionTutoria : sesion
```
