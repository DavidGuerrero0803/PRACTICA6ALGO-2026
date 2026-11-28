package uabc.david.practica6algo2026.Modelo;

import java.util.ArrayList;

/**
 * Esta clase modela un registro (fila) del dataset con sus 33 atributos.
 * Las celdas vacías se representan con null.
 */
public class Cancion {
    private final String songId;
    private final String performer;
    private final String song;
    private final String spotifyGenre;
    private final String spotifyTrackId;
    private final String spotifyTrackPreviewUrl;
    private final Double spotifyTrackDurationMs;
    private final String spotifyTrackExplicit;
    private final String spotifyTrackAlbum;
    private final Double danceability;
    private final Double energy;
    private final Double key;
    private final Double loudness;
    private final Double mode;
    private final Double speechiness;
    private final Double acousticness;
    private final Double instrumentalness;
    private final Double liveness;
    private final Double valence;
    private final Double tempo;
    private final Double timeSignature;
    private final Double spotifyTrackPopularity;
    private final Double peakPosition;
    private final Double weeksOnChart;
    private final String firstWeek;
    private final String lastWeek;
    private final String chartSuccessTier;
    private final String hitLongevityProfile;
    private final String acousticMoodCluster;
    private final String musicalEra;
    private final String evidenceSpan;
    private final String cotRationale;
    private final Double confidenceScore;

    /**
     * Construye la canción a partir de los campos de una fila del CSV, en el orden del encabezado.
     * Si la fila trae menos de 33 campos, los faltantes se consideran vacíos (null).
     */
    public Cancion(ArrayList<String> campos) {
        songId = aTexto(campo(campos, 0));
        performer = aTexto(campo(campos, 1));
        song = aTexto(campo(campos, 2));
        spotifyGenre = aTexto(campo(campos, 3));
        spotifyTrackId = aTexto(campo(campos, 4));
        spotifyTrackPreviewUrl = aTexto(campo(campos, 5));
        spotifyTrackDurationMs = aNumero(campo(campos, 6));
        spotifyTrackExplicit = aTexto(campo(campos, 7));
        spotifyTrackAlbum = aTexto(campo(campos, 8));
        danceability = aNumero(campo(campos, 9));
        energy = aNumero(campo(campos, 10));
        key = aNumero(campo(campos, 11));
        loudness = aNumero(campo(campos, 12));
        mode = aNumero(campo(campos, 13));
        speechiness = aNumero(campo(campos, 14));
        acousticness = aNumero(campo(campos, 15));
        instrumentalness = aNumero(campo(campos, 16));
        liveness = aNumero(campo(campos, 17));
        valence = aNumero(campo(campos, 18));
        tempo = aNumero(campo(campos, 19));
        timeSignature = aNumero(campo(campos, 20));
        spotifyTrackPopularity = aNumero(campo(campos, 21));
        peakPosition = aNumero(campo(campos, 22));
        weeksOnChart = aNumero(campo(campos, 23));
        firstWeek = aTexto(campo(campos, 24));
        lastWeek = aTexto(campo(campos, 25));
        chartSuccessTier = aTexto(campo(campos, 26));
        hitLongevityProfile = aTexto(campo(campos, 27));
        acousticMoodCluster = aTexto(campo(campos, 28));
        musicalEra = aTexto(campo(campos, 29));
        evidenceSpan = aTexto(campo(campos, 30));
        cotRationale = aTexto(campo(campos, 31));
        confidenceScore = aNumero(campo(campos, 32));
    }

    /**
     * Campo de la posición indicada, o null si la fila no trae esa columna.
     */
    private String campo(ArrayList<String> campos, int indice) {
        if (indice < campos.size()) {
            return campos.get(indice);
        }
        return null;
    }

    /**
     * Texto sin espacios sobrantes; una celda vacía se convierte en null.
     */
    private String aTexto(String celda) {
        if (celda == null) {
            return null;
        }
        String limpio = celda.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    /**
     * Número de la celda (si está vacía o no es un número válido devuelve null).
     */
    private Double aNumero(String celda) {
        String limpio = aTexto(celda);
        if (limpio == null) {
            return null;
        }
        try {
            double valor = Double.parseDouble(limpio);
            return Double.isNaN(valor) ? null : valor;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Indica si la columna es numérica (Double) o de texto (String).
     */
    public boolean esNumerica(String columna) {
        switch (columna) {
            case "spotify_track_duration_ms":
            case "danceability":
            case "energy":
            case "key":
            case "loudness":
            case "mode":
            case "speechiness":
            case "acousticness":
            case "instrumentalness":
            case "liveness":
            case "valence":
            case "tempo":
            case "time_signature":
            case "spotify_track_popularity":
            case "peak_position":
            case "weeks_on_chart":
            case "confidence_score":
                return true;
            default:
                return false;
        }
    }

    /**
     * Indica si la celda de esta columna está vacía (null).
     */
    public boolean esVacia(String columna) {
        return getValor(columna) == null;
    }

    /**
     * Valor de cualquier columna por su nombre: un Double para columnas numéricas y un String para
     * columnas de texto. Devuelve null si la celda está vacía.
     */
    public Object getValor(String columna) {
        switch (columna) {
            case "song_id": return getSongId();
            case "performer": return getPerformer();
            case "song": return getSong();
            case "spotify_genre": return getSpotifyGenre();
            case "spotify_track_id": return getSpotifyTrackId();
            case "spotify_track_preview_url": return getSpotifyTrackPreviewUrl();
            case "spotify_track_duration_ms": return getSpotifyTrackDurationMs();
            case "spotify_track_explicit": return getSpotifyTrackExplicit();
            case "spotify_track_album": return getSpotifyTrackAlbum();
            case "danceability": return getDanceability();
            case "energy": return getEnergy();
            case "key": return getKey();
            case "loudness": return getLoudness();
            case "mode": return getMode();
            case "speechiness": return getSpeechiness();
            case "acousticness": return getAcousticness();
            case "instrumentalness": return getInstrumentalness();
            case "liveness": return getLiveness();
            case "valence": return getValence();
            case "tempo": return getTempo();
            case "time_signature": return getTimeSignature();
            case "spotify_track_popularity": return getSpotifyTrackPopularity();
            case "peak_position": return getPeakPosition();
            case "weeks_on_chart": return getWeeksOnChart();
            case "first_week": return getFirstWeek();
            case "last_week": return getLastWeek();
            case "chart_success_tier": return getChartSuccessTier();
            case "hit_longevity_profile": return getHitLongevityProfile();
            case "acoustic_mood_cluster": return getAcousticMoodCluster();
            case "musical_era": return getMusicalEra();
            case "evidence_span": return getEvidenceSpan();
            case "cot_rationale": return getCotRationale();
            case "confidence_score": return getConfidenceScore();
            default: throw new IllegalArgumentException("Columna desconocida: " + columna);
        }
    }

    /**
     * Valor de una columna numérica como Double (null si la celda está vacía).
     */
    public Double getValorNumerico(String columna) {
        if (!esNumerica(columna)) {
            throw new IllegalArgumentException("La columna " + columna + " no es numérica");
        }
        return (Double) getValor(columna);
    }

    /**
     * Valor de una columna de texto como String (null si la celda está vacía).
     */
    public String getValorTexto(String columna) {
        Object valor = getValor(columna);
        return valor == null ? null : valor.toString();
    }

    public String getSongId() { return songId; }
    public String getPerformer() { return performer; }
    public String getSong() { return song; }
    public String getSpotifyGenre() { return spotifyGenre; }
    public String getSpotifyTrackId() { return spotifyTrackId; }
    public String getSpotifyTrackPreviewUrl() { return spotifyTrackPreviewUrl; }
    public Double getSpotifyTrackDurationMs() { return spotifyTrackDurationMs; }
    public String getSpotifyTrackExplicit() { return spotifyTrackExplicit; }
    public String getSpotifyTrackAlbum() { return spotifyTrackAlbum; }
    public Double getDanceability() { return danceability; }
    public Double getEnergy() { return energy; }
    public Double getKey() { return key; }
    public Double getLoudness() { return loudness; }
    public Double getMode() { return mode; }
    public Double getSpeechiness() { return speechiness; }
    public Double getAcousticness() { return acousticness; }
    public Double getInstrumentalness() { return instrumentalness; }
    public Double getLiveness() { return liveness; }
    public Double getValence() { return valence; }
    public Double getTempo() { return tempo; }
    public Double getTimeSignature() { return timeSignature; }
    public Double getSpotifyTrackPopularity() { return spotifyTrackPopularity; }
    public Double getPeakPosition() { return peakPosition; }
    public Double getWeeksOnChart() { return weeksOnChart; }
    public String getFirstWeek() { return firstWeek; }
    public String getLastWeek() { return lastWeek; }
    public String getChartSuccessTier() { return chartSuccessTier; }
    public String getHitLongevityProfile() { return hitLongevityProfile; }
    public String getAcousticMoodCluster() { return acousticMoodCluster; }
    public String getMusicalEra() { return musicalEra; }
    public String getEvidenceSpan() { return evidenceSpan; }
    public String getCotRationale() { return cotRationale; }
    public Double getConfidenceScore() { return confidenceScore; }
}
