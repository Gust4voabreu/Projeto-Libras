package br.com.librassign.chat.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Representa uma mensagem dentro de uma conversa.
 * Tabela: messages (banco chat_db)
 *
 * Tanto a mensagem do usuário quanto a resposta da IA são salvas
 * como registros separados, diferenciados pelo campo "role".
 */
@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "input_mode", length = 20)
    private InputMode inputMode;

    /** Tradução em português — preenchido quando role=ASSISTANT e entrada era gloss */
    @Column(name = "translation_pt", columnDefinition = "TEXT")
    private String translationPt;

    /** Tradução em gloss Libras — preenchido quando role=ASSISTANT e entrada era português */
    @Column(name = "translation_gloss", columnDefinition = "TEXT")
    private String translationGloss;

    /** URL do vídeo do avatar VLibras, se gerado */
    @Column(name = "vlibras_url", length = 500)
    private String vlibrasUrl;

    /** Provedor de IA que processou esta mensagem (gemini | openai | groq) */
    @Column(length = 20)
    private String provider;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public enum Role {
        USER, ASSISTANT
    }

    public enum InputMode {
        TEXT, IMAGE, VIDEO, AUDIO
    }
}
