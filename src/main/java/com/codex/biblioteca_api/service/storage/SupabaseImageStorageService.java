package com.codex.biblioteca_api.service.storage;

import com.codex.biblioteca_api.config.storage.SupabaseS3Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
public class SupabaseImageStorageService {

    private static final Logger LOG = LoggerFactory.getLogger(SupabaseImageStorageService.class);
    private static final String PREFIJO_PORTADAS = "book-covers/";
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final DateTimeFormatter AWS_DATE = DateTimeFormatter
            .ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter AWS_DAY = DateTimeFormatter
            .ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final HttpClient httpClient;
    private final SupabaseS3Properties properties;

    public SupabaseImageStorageService(HttpClient supabaseS3HttpClient, SupabaseS3Properties properties) {
        this.httpClient = supabaseS3HttpClient;
        this.properties = properties;
    }

    public ImagenSubida subir(MultipartFile archivo) {
        URI endpoint = validarConfiguracion();
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una imagen para subir");
        }
        if (archivo.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "La imagen supera el tamaño permitido");
        }

        byte[] contenido;
        try {
            contenido = archivo.getBytes();
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer la imagen", ex);
        }

        TipoImagen tipo = detectarTipo(contenido);
        if (tipo == null) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "El archivo no tiene un formato de imagen compatible");
        }

        String llaveObjeto = PREFIJO_PORTADAS + UUID.randomUUID() + tipo.extension();
        enviarFirmado("PUT", endpoint, llaveObjeto, tipo.contentType(), contenido);

        String basePublica = construirBasePublica(endpoint);
        String url = basePublica + "/" + properties.bucket() + "/" + llaveObjeto;
        return new ImagenSubida(url, llaveObjeto);
    }

    /**
     * Elimina una imagen previamente subida a partir de su URL pública. Es "mejor esfuerzo":
     * un fallo de limpieza se registra pero no interrumpe la operación del usuario.
     * Solo se borran objetos propios (prefijo book-covers/ del bucket configurado); las URL
     * externas o antiguas se ignoran.
     */
    public void eliminarSilencioso(String urlPublica) {
        if (urlPublica == null || urlPublica.isBlank()) {
            return;
        }
        try {
            URI endpoint = validarConfiguracion();
            String prefijo = construirBasePublica(endpoint) + "/" + properties.bucket() + "/" + PREFIJO_PORTADAS;
            if (!urlPublica.startsWith(prefijo)) {
                return;
            }
            String llaveObjeto = PREFIJO_PORTADAS + urlPublica.substring(prefijo.length());
            enviarFirmado("DELETE", endpoint, llaveObjeto, null, new byte[0]);
        } catch (RuntimeException ex) {
            LOG.warn("No se pudo eliminar la imagen huérfana {}: {}", urlPublica, ex.getMessage());
        }
    }

    private void enviarFirmado(String metodo, URI endpoint, String llaveObjeto, String tipoContenido, byte[] contenido) {
        Instant ahora = Instant.now();
        String fechaAws = AWS_DATE.format(ahora);
        String fecha = AWS_DAY.format(ahora);
        String alcance = fecha + "/" + properties.region() + "/s3/aws4_request";
        String hashContenido = sha256Hex(contenido);
        String host = endpoint.getRawAuthority().toLowerCase(Locale.ROOT);
        String rutaBase = endpoint.getRawPath() == null ? "" : endpoint.getRawPath().replaceAll("/+$", "");
        String rutaObjeto = rutaBase + "/" + codificarSegmento(properties.bucket()) + "/"
                + codificarRuta(llaveObjeto);
        URI uriObjeto = URI.create(endpoint.getScheme() + "://" + endpoint.getRawAuthority() + rutaObjeto);

        // Los encabezados canónicos van en orden alfabético; content-type solo existe al subir.
        List<String> canonicos = new java.util.ArrayList<>();
        if (tipoContenido != null) {
            canonicos.add("content-type:" + tipoContenido);
        }
        canonicos.add("host:" + host);
        canonicos.add("x-amz-content-sha256:" + hashContenido);
        canonicos.add("x-amz-date:" + fechaAws);
        String encabezadosCanonicos = String.join("\n", canonicos);
        String encabezadosFirmados = (tipoContenido != null ? "content-type;" : "")
                + "host;x-amz-content-sha256;x-amz-date";
        String solicitudCanonica = metodo + "\n" + rutaObjeto + "\n\n"
                // CanonicalHeaders termina con LF y el separador previo a SignedHeaders
                // agrega otro LF; debe quedar una línea vacía entre ambos bloques.
                + encabezadosCanonicos + "\n\n" + encabezadosFirmados + "\n" + hashContenido;
        String cadenaAFirmar = "AWS4-HMAC-SHA256\n" + fechaAws + "\n" + alcance + "\n"
                + sha256Hex(solicitudCanonica.getBytes(StandardCharsets.UTF_8));
        String firma = HexFormat.of().formatHex(firmarCadena(claveFirma(fecha), cadenaAFirmar));
        String autorizacion = "AWS4-HMAC-SHA256 Credential=" + properties.accessKey() + "/" + alcance
                + ", SignedHeaders=" + encabezadosFirmados + ", Signature=" + firma;

        HttpRequest.Builder constructor = HttpRequest.newBuilder(uriObjeto)
                .timeout(Duration.ofSeconds(90))
                .header("x-amz-content-sha256", hashContenido)
                .header("x-amz-date", fechaAws)
                .header("Authorization", autorizacion);
        if (tipoContenido != null) {
            constructor.header("Content-Type", tipoContenido);
        }
        HttpRequest solicitud = ("DELETE".equals(metodo)
                ? constructor.DELETE()
                : constructor.PUT(HttpRequest.BodyPublishers.ofByteArray(contenido))).build();
        try {
            HttpResponse<Void> respuesta = httpClient.send(solicitud, HttpResponse.BodyHandlers.discarding());
            if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Supabase Storage rechazó la operación (HTTP " + respuesta.statusCode() + ")");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "La operación con Supabase fue interrumpida", ex);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No fue posible conectar con Supabase Storage", ex);
        }
    }

    private byte[] claveFirma(String fecha) {
        byte[] claveFecha = hmac(("AWS4" + properties.secretKey()).getBytes(StandardCharsets.UTF_8), fecha);
        byte[] claveRegion = hmac(claveFecha, properties.region());
        byte[] claveServicio = hmac(claveRegion, "s3");
        return hmac(claveServicio, "aws4_request");
    }

    private byte[] firmarCadena(byte[] clave, String cadena) {
        return hmac(clave, cadena);
    }

    private byte[] hmac(byte[] clave, String valor) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clave, "HmacSHA256"));
            return mac.doFinal(valor.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo firmar la solicitud S3", ex);
        }
    }

    private String sha256Hex(byte[] valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No está disponible SHA-256", ex);
        }
    }

    private String codificarRuta(String ruta) {
        String[] segmentos = ruta.split("/", -1);
        StringBuilder codificada = new StringBuilder();
        for (int i = 0; i < segmentos.length; i++) {
            if (i > 0) {
                codificada.append('/');
            }
            codificada.append(codificarSegmento(segmentos[i]));
        }
        return codificada.toString();
    }

    private String codificarSegmento(String segmento) {
        StringBuilder codificado = new StringBuilder();
        for (byte valor : segmento.getBytes(StandardCharsets.UTF_8)) {
            int b = valor & 0xff;
            if ((b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z') || (b >= '0' && b <= '9')
                    || b == '-' || b == '_' || b == '.' || b == '~') {
                codificado.append((char) b);
            } else {
                codificado.append('%').append("0123456789ABCDEF".charAt(b >>> 4))
                        .append("0123456789ABCDEF".charAt(b & 0x0f));
            }
        }
        return codificado.toString();
    }

    private TipoImagen detectarTipo(byte[] bytes) {
        if (coincide(bytes, PNG_MAGIC)) {
            return new TipoImagen("image/png", ".png");
        }
        if (bytes.length >= 3
                && (bytes[0] & 0xff) == 0xff
                && (bytes[1] & 0xff) == 0xd8
                && (bytes[2] & 0xff) == 0xff) {
            return new TipoImagen("image/jpeg", ".jpg");
        }
        if (empiezaCon(bytes, "GIF87a") || empiezaCon(bytes, "GIF89a")) {
            return new TipoImagen("image/gif", ".gif");
        }
        if (bytes.length >= 12 && empiezaCon(bytes, "RIFF") && contieneAscii(bytes, 8, "WEBP")) {
            return new TipoImagen("image/webp", ".webp");
        }
        if (bytes.length >= 12 && contieneAscii(bytes, 4, "ftyp")
                && (contieneAscii(bytes, 8, "avif") || contieneAscii(bytes, 8, "avis"))) {
            return new TipoImagen("image/avif", ".avif");
        }
        if (bytes.length >= 12 && contieneAscii(bytes, 4, "ftyp")
                && (contieneAscii(bytes, 8, "heic") || contieneAscii(bytes, 8, "heix")
                || contieneAscii(bytes, 8, "hevc") || contieneAscii(bytes, 8, "hevx")
                || contieneAscii(bytes, 8, "mif1") || contieneAscii(bytes, 8, "msf1"))) {
            return new TipoImagen("image/heic", ".heic");
        }
        if (empiezaCon(bytes, "BM")) {
            return new TipoImagen("image/bmp", ".bmp");
        }
        if (bytes.length >= 4 && ((bytes[0] == 'I' && bytes[1] == 'I' && bytes[2] == 42 && bytes[3] == 0)
                || (bytes[0] == 'M' && bytes[1] == 'M' && bytes[2] == 0 && bytes[3] == 42))) {
            return new TipoImagen("image/tiff", ".tiff");
        }
        if (bytes.length >= 4 && bytes[0] == 0 && bytes[1] == 0 && bytes[2] == 1 && bytes[3] == 0) {
            return new TipoImagen("image/x-icon", ".ico");
        }
        if (esSvg(bytes)) {
            return new TipoImagen("image/svg+xml", ".svg");
        }
        return null;
    }

    private boolean empiezaCon(byte[] bytes, String texto) {
        return contieneAscii(bytes, 0, texto);
    }

    private boolean contieneAscii(byte[] bytes, int inicio, String texto) {
        if (bytes.length < inicio + texto.length()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (bytes[inicio + i] != (byte) texto.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private boolean esSvg(byte[] bytes) {
        int inicio = 0;
        if (bytes.length >= 3 && (bytes[0] & 0xff) == 0xef
                && (bytes[1] & 0xff) == 0xbb && (bytes[2] & 0xff) == 0xbf) {
            inicio = 3;
        }
        String comienzo = new String(bytes, inicio, Math.min(bytes.length - inicio, 512), StandardCharsets.UTF_8)
                .stripLeading().toLowerCase(Locale.ROOT);
        if (comienzo.startsWith("<?xml")) {
            int cierre = comienzo.indexOf("?>");
            if (cierre >= 0) {
                comienzo = comienzo.substring(cierre + 2).stripLeading();
            }
        }
        return comienzo.startsWith("<svg") || comienzo.startsWith("<!--") && comienzo.contains("<svg");
    }

    private boolean coincide(byte[] bytes, byte[] firma) {
        if (bytes.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (bytes[i] != firma[i]) {
                return false;
            }
        }
        return true;
    }

    private URI validarEndpoint(String valor) {
        URI uri;
        try {
            uri = URI.create(valor);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "SUPABASE_S3_ENDPOINT no es una URL válida", ex);
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || uri.getRawUserInfo() != null || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "SUPABASE_S3_ENDPOINT debe ser una URL HTTPS sin usuario, query o fragmento");
        }
        return uri;
    }

    private URI validarConfiguracion() {
        if (esVacio(properties.endpoint()) || esVacio(properties.region()) || esVacio(properties.bucket())
                || esVacio(properties.accessKey()) || esVacio(properties.secretKey())) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Falta configurar endpoint, región, bucket o credenciales S3 en el backend");
        }
        if (!properties.bucket().matches("[A-Za-z0-9.-]{3,63}")) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "SUPABASE_S3_BUCKET no tiene un nombre válido");
        }
        URI endpoint = validarEndpoint(properties.endpoint());
        String host = endpoint.getHost().toLowerCase(Locale.ROOT);
        String sufijoS3 = ".storage.supabase.co";
        if (!host.endsWith(sufijoS3) || host.substring(0, host.length() - sufijoS3.length()).isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El endpoint S3 no permite derivar la URL pública de Supabase");
        }
        return endpoint;
    }

    private String construirBasePublica(URI endpoint) {
        String host = endpoint.getHost().toLowerCase(Locale.ROOT);
        String sufijoS3 = ".storage.supabase.co";
        String referenciaProyecto = host.substring(0, host.length() - sufijoS3.length());
        return "https://" + referenciaProyecto + ".supabase.co/storage/v1/object/public";
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    public record ImagenSubida(String url, String key) {
    }

    private record TipoImagen(String contentType, String extension) {
    }
}
