package nghia0106.Service;

import lombok.extern.slf4j.Slf4j;
import nghia0106.Entity.Product;
import nghia0106.Repository.productRepo;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductAdvisorService {

    private final productRepo productRepo;
    private final ChatModel chatModel;
    private final EmbeddingModel embeddingModel;
    private VectorStore vectorStore;
    private volatile boolean vectorStoreReady;

    @Autowired
    public ProductAdvisorService(productRepo productRepo,
                                 @Autowired(required = false) ChatModel chatModel,
                                 @Autowired(required = false) EmbeddingModel embeddingModel) {
        this.productRepo = productRepo;
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    /**
     * Không gọi Ollama lúc startup — tránh crash khi Ollama chưa chạy.
     */
    public synchronized void refreshCatalog() {
        vectorStoreReady = false;
        vectorStore = null;

        if (embeddingModel == null) {
            log.warn("EmbeddingModel chưa sẵn sàng — bỏ qua RAG vector store (cần Ollama + nomic-embed-text)");
            return;
        }

        try {
            vectorStore = SimpleVectorStore.builder(embeddingModel).build();
            List<Product> products = productRepo.findAll().stream()
                    .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                    .collect(Collectors.toList());

            List<Document> docs = new ArrayList<>();
            for (Product p : products) {
                String category = p.getCategory() != null ? p.getCategory().getCategoryName() : "Khác";
                String text = """
                        Tên: %s
                        Danh mục: %s
                        Giá: %,d VND
                        Mô tả: %s
                        Đánh giá: %d/5
                        """.formatted(
                        p.getProductName(),
                        category,
                        p.getPrice() != null ? p.getPrice() : 0,
                        p.getDescription() != null ? p.getDescription() : "Không có mô tả",
                        p.getRating()
                );
                docs.add(new Document(String.valueOf(p.getProductId()), text, Map.of(
                        "productId", p.getProductId(),
                        "name", p.getProductName(),
                        "price", p.getPrice() != null ? p.getPrice() : 0
                )));
            }
            if (!docs.isEmpty()) {
                vectorStore.add(docs);
                vectorStoreReady = true;
                log.info("RAG catalog loaded: {} products", docs.size());
            }
        } catch (Exception ex) {
            vectorStore = null;
            vectorStoreReady = false;
            log.warn("Không tải RAG (Ollama có thể chưa chạy): {}", ex.getMessage());
        }
    }

    public Map<String, String> advise(String userMessage) {
        if (userMessage == null || userMessage.isBlank()) {
            return Map.of(
                    "reply", "Bạn muốn gợi ý món kem/trà sữa nào? Hãy mô tả khẩu vị hoặc ngân sách nhé!",
                    "sources", ""
            );
        }

        if (!vectorStoreReady) {
            refreshCatalog();
        }

        try {
            if (vectorStoreReady && chatModel != null) {
                List<Document> retrieved = vectorStore.similaritySearch(
                        SearchRequest.query(userMessage).withTopK(5));

                String context = retrieved.stream()
                        .map(Document::getText)
                        .collect(Collectors.joining("\n---\n"));

                String sources = retrieved.stream()
                        .map(d -> d.getMetadata().getOrDefault("name", "").toString())
                        .filter(s -> !s.isBlank())
                        .distinct()
                        .collect(Collectors.joining(", "));

                String systemPrompt = """
                        Bạn là trợ lý tư vấn của cửa hàng kem trà sữa BingChun.
                        Chỉ gợi ý sản phẩm dựa trên dữ liệu được cung cấp bên dưới.
                        Trả lời ngắn gọn, thân thiện, bằng tiếng Việt.

                        Dữ liệu sản phẩm (RAG):
                        %s
                        """.formatted(context.isBlank() ? "Chưa có dữ liệu sản phẩm." : context);

                String reply = chatModel.call(new Prompt(systemPrompt + "\n\nKhách hàng: " + userMessage))
                        .getResult()
                        .getOutput()
                        .getText();

                return Map.of("reply", reply, "sources", sources);
            }
        } catch (Exception ex) {
            log.warn("Ollama chat failed, using fallback: {}", ex.getMessage());
        }

        return Map.of(
                "reply", fallbackReply(userMessage),
                "sources", fallbackSources(userMessage)
        );
    }

    private String fallbackReply(String userMessage) {
        List<Product> products = productRepo.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .sorted(Comparator.comparing(Product::getRating).reversed())
                .limit(5)
                .collect(Collectors.toList());

        List<Product> matched = products.stream()
                .filter(p -> containsAny(userMessage, p.getProductName(), p.getDescription()))
                .limit(3)
                .collect(Collectors.toList());

        if (matched.isEmpty()) {
            matched = products.stream().limit(3).collect(Collectors.toList());
        }

        if (matched.isEmpty()) {
            return "Hiện chưa có dữ liệu sản phẩm. Khi bật Ollama, chạy: ollama pull llama3.2 && ollama pull nomic-embed-text";
        }

        StringBuilder sb = new StringBuilder("Gợi ý từ menu BingChun");
        if (!vectorStoreReady) {
            sb.append(" (Ollama chưa kết nối — chế độ gợi ý nhanh)");
        }
        sb.append(":\n");
        for (Product p : matched) {
            sb.append("• ").append(p.getProductName())
                    .append(" — ").append(String.format("%,d", p.getPrice())).append("đ\n");
        }
        return sb.toString().trim();
    }

    private String fallbackSources(String userMessage) {
        return productRepo.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .filter(p -> containsAny(userMessage, p.getProductName(), p.getDescription()))
                .map(Product::getProductName)
                .limit(3)
                .collect(Collectors.joining(", "));
    }

    private boolean containsAny(String query, String... texts) {
        if (query == null) return false;
        String q = query.toLowerCase(Locale.ROOT);
        for (String t : texts) {
            if (t != null && !t.isBlank() && q.contains(t.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }
}
