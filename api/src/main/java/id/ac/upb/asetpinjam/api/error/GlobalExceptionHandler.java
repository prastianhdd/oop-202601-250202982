package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan yang diuji:
 * AsetTidakDitemukanException -> 404; AsetSudahAdaException -> 409;
 * MethodArgumentNotValidException (validasi @Valid) -> 400 dengan "kesalahan" berisi pesan per field;
 * IllegalArgumentException (mis. dari AsetFactory) -> 400.
 *
 * <p>TODO: tambahkan metode @ExceptionHandler untuk masing-masing.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public org.springframework.http.ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(404, e.getMessage(), Map.of()));
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public org.springframework.http.ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return org.springframework.http.ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(409, e.getMessage(), Map.of()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<KesalahanApi> argumenTidakValid(IllegalArgumentException e) {
        return org.springframework.http.ResponseEntity.badRequest()
                .body(new KesalahanApi(400, e.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public org.springframework.http.ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = e.getBindingResult().getFieldErrors().stream()
                .collect(java.util.stream.Collectors.toMap(
                        error -> error.getField(), error -> error.getDefaultMessage(), (pertama, kedua) -> pertama));
        return org.springframework.http.ResponseEntity.badRequest()
                .body(new KesalahanApi(400, "Validasi gagal", kesalahan));
    }
}
