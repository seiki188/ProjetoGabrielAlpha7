package org.biblioteca.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.biblioteca.dto.LivroDadosDTO;
import org.biblioteca.exception.IntegracaoException;
import org.biblioteca.util.DateUtils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Integração com a API OpenLibrary para busca de dados a partir do ISBN.
 */
public class OpenLibraryService {

    private static final String BASE_URL = "https://openlibrary.org";
    private final HttpClient httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Busca os dados de um livro na OpenLibrary pelo ISBN.
     *
     * @param isbn ISBN de 10 ou 13 dígitos
     * @return DTO com título, editora, data de publicação e autores
     * @throws IntegracaoException se a API falhar ou o ISBN não for encontrado
     */
    public LivroDadosDTO buscarPorIsbn(String isbn) {
        String url = BASE_URL + "/isbn/" + isbn + ".json";

        JsonNode root = get(url);

        String titulo = root.path("title").asText(null);
        String editora = root.path("publishers").isArray() && root.path("publishers").size() > 0 ? root.path("publishers").get(0).asText(null) : null;

        LocalDate dataPublicacao = DateUtils.parsearDataIngles(root.path("publish_date").asText(null));

        List<String> autores = new ArrayList<>();
        for (JsonNode autorNode : root.path("authors")) {
            String key = autorNode.path("key").asText();
            String nomeAutor = buscarNomeAutor(key);
            if (nomeAutor != null) autores.add(nomeAutor);
        }

        return new LivroDadosDTO(titulo, isbn, editora, dataPublicacao, autores);

    }


    private String buscarNomeAutor(String key) {
        JsonNode autor = get(BASE_URL + key + ".json");
        return autor.path("name").asText(null);
    }

    private JsonNode get(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().timeout(Duration.ofSeconds(10)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404)
                throw new IntegracaoException("OpenLibrary", 404,
                        "ISBN não encontrado.");

            if (response.statusCode() == 503)
                throw new IntegracaoException("OpenLibrary", 503,
                        "API temporariamente indisponível.");
            if (response.statusCode() < 200 || response.statusCode() >= 300)
                throw new IntegracaoException("OpenLibrary",
                        response.statusCode(), "Erro HTTP " + response.statusCode());


            JsonNode root = mapper.readTree(response.body());
            if (root.has("error"))
                throw new IntegracaoException("OpenLibrary",
                        "ISBN não encontrado na OpenLibrary");

            return root;
        } catch (HttpTimeoutException e) {
            throw new IntegracaoException("OpenLibrary",
                    "A API da OpenLibrary está demorando muito. Tente novamente mais tarde.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IntegracaoException("OpenLibrary",
                    "Requisição interrompida.", e);
        } catch (IOException e) {
            throw new IntegracaoException("OpenLibrary",
                    "Erro de comunicação com a OpenLibrary.", e);
        }
    }
}