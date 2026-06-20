package br.com.librassign.dictionary.service;

import br.com.librassign.dictionary.client.EmbeddingClient;
import br.com.librassign.dictionary.dto.CreateSignRequest;
import br.com.librassign.dictionary.dto.SignResponse;
import br.com.librassign.dictionary.entity.Sign;
import br.com.librassign.dictionary.repository.SignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class DictionaryService {

    private final SignRepository signRepository;
    private final EmbeddingClient embeddingClient;

    /**
     * Busca semântica: converte a query do usuário em embedding e
     * encontra os sinais mais próximos por similaridade de cosseno.
     */
    public List<SignResponse> search(String query, int limit, String region) {
        float[] queryEmbedding = embeddingClient.generateEmbedding(query);
        String vectorLiteral = EmbeddingClient.toVectorLiteral(queryEmbedding);

        List<Sign> results = (region != null && !region.isBlank())
                ? signRepository.findNearestBySimilarityAndRegion(vectorLiteral, region, limit)
                : signRepository.findNearestBySimilarity(vectorLiteral, limit);

        return results.stream().map(SignResponse::from).toList();
    }

    public SignResponse findByGloss(String gloss) {
        Sign sign = signRepository.findByGlossIgnoreCase(gloss)
                .orElseThrow(() -> new NoSuchElementException("Sinal não encontrado: " + gloss));
        return SignResponse.from(sign);
    }

    public SignResponse create(CreateSignRequest request) {
        String textToEmbed = request.gloss() + " " + request.portuguese() + " " +
                (request.description() != null ? request.description() : "");
        float[] embedding = embeddingClient.generateEmbedding(textToEmbed);

        Sign sign = Sign.builder()
                .gloss(request.gloss().toUpperCase().trim())
                .portuguese(request.portuguese())
                .description(request.description())
                .region(request.region())
                .videoUrl(request.videoUrl())
                .embedding(embedding)
                .build();

        sign = signRepository.save(sign);
        return SignResponse.from(sign);
    }
}
