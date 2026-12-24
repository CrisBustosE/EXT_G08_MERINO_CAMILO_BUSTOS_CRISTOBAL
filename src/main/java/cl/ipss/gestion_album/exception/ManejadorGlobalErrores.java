package cl.ipss.gestion_album.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import tools.jackson.core.JacksonException;
import tools.jackson.core.exc.InputCoercionException;
import tools.jackson.databind.exc.MismatchedInputException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Atrapa los errores de TODOS los controladores y los convierte en respuestas JSON
 * con el código HTTP correcto (400, 404, 405, 409, 413, 415, 500), sin mostrar trazas internas.
 */
@RestControllerAdvice
public class ManejadorGlobalErrores {

    // Registra los errores inesperados en la consola (para el equipo), no en la respuesta
    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalErrores.class);

    // ---------- Nuestras excepciones ----------

    /** 404: el registro buscado no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorRespuesta> manejarNoEncontrado(RecursoNoEncontradoException ex,
                                                              HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    /** 400: los datos no cumplen una regla de negocio. */
    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<ErrorRespuesta> manejarDatosInvalidos(DatosInvalidosException ex,
                                                                HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    /** 409: la operación choca con datos existentes. */
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorRespuesta> manejarConflicto(ConflictoException ex,
                                                           HttpServletRequest request) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    // ---------- Errores que lanza JPA / Hibernate ----------

    /** 404: JPA no encontró la entidad referenciada (ej: EntityManager.getReference a un id inexistente). */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorRespuesta> manejarEntidadNoEncontrada(EntityNotFoundException ex,
                                                                     HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    /** 409: la operación viola una restricción de la base de datos (ej: clave única, FK en uso). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorRespuesta> manejarIntegridadDatos(DataIntegrityViolationException ex,
                                                                 HttpServletRequest request) {
        log.warn("Violación de integridad", ex);
        return construir(HttpStatus.CONFLICT,
                "La operación viola una restricción de integridad de los datos", request, Map.of());
    }

    /** 400: una entidad violó sus anotaciones de validación al guardarse (ej: save sin @Valid previo). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorRespuesta> manejarViolacionRestriccion(ConstraintViolationException ex,
                                                                      HttpServletRequest request) {
        Map<String, String> detalles = new HashMap<>();
        ex.getConstraintViolations()
                .forEach(violacion -> detalles.put(violacion.getPropertyPath().toString(), violacion.getMessage()));

        return construir(HttpStatus.BAD_REQUEST, "Hay campos con datos inválidos", request, detalles);
    }

    // ---------- Errores que lanza Spring automáticamente ----------

    /** 400: falló una validación de los modelos (@NotBlank, @Positive, etc.). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> manejarValidacion(MethodArgumentNotValidException ex,
                                                            HttpServletRequest request) {
        // Junta cada campo con su mensaje de error
        Map<String, String> detalles = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> detalles.put(error.getField(), error.getDefaultMessage()));

        return construir(HttpStatus.BAD_REQUEST, "Hay campos con datos inválidos", request, detalles);
    }

    /** 400: el JSON está mal escrito o un dato tiene el formato incorrecto (ej: fecha). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> manejarJsonInvalido(HttpMessageNotReadableException ex,
                                                              HttpServletRequest request) {
        // El número es más grande de lo que permite un entero (ej: 99999999999)
        if (ex.getCause() instanceof InputCoercionException causa) {
            String campo = ultimoCampo(causa);
            if (campo != null) {
                String mensaje = "El campo '" + campo + "' tiene un número demasiado grande";
                return construir(HttpStatus.BAD_REQUEST, mensaje, request, Map.of(campo, mensaje));
            }
        }
        if (ex.getCause() instanceof MismatchedInputException causa) {
            String campo = ultimoCampo(causa);
            Class<?> tipo = causa.getTargetType();

            if (campo != null && tipo != null) {
                String esperado = "tiene un formato inválido";
                if (Number.class.isAssignableFrom(tipo)) esperado = "solo acepta números enteros";
                else if (tipo == LocalDate.class) esperado = "debe tener el formato AAAA-MM-DD";
                else if (tipo.isEnum()) esperado = "solo acepta: " + Arrays.toString(tipo.getEnumConstants());

                String mensaje = "El campo '" + campo + "' " + esperado;
                return construir(HttpStatus.BAD_REQUEST, mensaje, request, Map.of(campo, mensaje));
            }
        }
        return construir(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es un JSON válido", request, Map.of());
    }

    /** 400: un parámetro de la URL tiene el tipo incorrecto (ej: /api/albumes/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorRespuesta> manejarTipoIncorrecto(MethodArgumentTypeMismatchException ex,
                                                                HttpServletRequest request) {
        Class<?> tipo = ex.getRequiredType();
        String esperado = "tiene un valor inválido";
        if (tipo != null && Number.class.isAssignableFrom(tipo)) esperado = "solo acepta números";
        else if (tipo != null && tipo.isEnum()) esperado = "solo acepta: " + Arrays.toString(tipo.getEnumConstants());
        return construir(HttpStatus.BAD_REQUEST,
                "El parámetro '" + ex.getName() + "' " + esperado, request, Map.of());
    }

    /** 400: falta un parámetro obligatorio en la URL (ej: ?fecha=...). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorRespuesta> manejarParametroFaltante(MissingServletRequestParameterException ex,
                                                                   HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST,
                "Falta el parámetro obligatorio '" + ex.getParameterName() + "'", request, Map.of());
    }

    /** 404: la ruta no existe en la API. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRespuesta> manejarRutaInexistente(NoResourceFoundException ex,
                                                                 HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "La ruta solicitada no existe", request, Map.of());
    }

    /** 405: la ruta existe pero no acepta ese método HTTP (ej: DELETE donde solo hay GET). */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> manejarMetodoNoPermitido(HttpRequestMethodNotSupportedException ex,
                                                                   HttpServletRequest request) {
        return construir(HttpStatus.METHOD_NOT_ALLOWED,
                "El método " + ex.getMethod() + " no está permitido en esta ruta", request, Map.of());
    }

    /** 413: la foto supera el tamaño máximo (spring.servlet.multipart.max-file-size). */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorRespuesta> manejarArchivoMuyGrande(MaxUploadSizeExceededException ex,
                                                                  HttpServletRequest request) {
        return construir(HttpStatus.CONTENT_TOO_LARGE,
                "La foto debe ser JPG o PNG de hasta 5 MB", request, Map.of());
    }

    /** 400: falta una parte obligatoria en una solicitud multipart. */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErrorRespuesta> manejarParteFaltante(MissingServletRequestPartException ex,
                                                               HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST,
                "Falta adjuntar el archivo en el campo '" + ex.getRequestPartName() + "'", request, Map.of());
    }

    /** 415: el Content-Type no es el que espera el endpoint. */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> manejarTipoContenido(HttpMediaTypeNotSupportedException ex,
                                                               HttpServletRequest request) {
        return construir(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "El tipo de contenido de la solicitud no es soportado", request, Map.of());
    }

    /** 500: cualquier error inesperado. Se registra en consola, pero al cliente no se le muestran detalles. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> manejarErrorGeneral(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado", ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno. Intente nuevamente.", request, Map.of());
    }

    // ---------- Métodos auxiliares ----------

    /** Último campo con nombre en la ruta del error (sirve también para listas). Null si no hay. */
    private String ultimoCampo(JacksonException causa) {
        return causa.getPath().stream()
                .map(ref -> ref.getPropertyName())
                .filter(Objects::nonNull)
                .reduce((anterior, actual) -> actual)
                .orElse(null);
    }

    /** Arma la respuesta de error con el formato de ErrorRespuesta (evita repetir código). */
    private ResponseEntity<ErrorRespuesta> construir(HttpStatus estado, String mensaje,
                                                     HttpServletRequest request,
                                                     Map<String, String> detalles) {
        ErrorRespuesta cuerpo = new ErrorRespuesta(
                LocalDateTime.now(),
                estado.value(),
                estado.getReasonPhrase(),
                mensaje,
                request.getRequestURI(),
                detalles
        );
        return ResponseEntity.status(estado).body(cuerpo);
    }
}