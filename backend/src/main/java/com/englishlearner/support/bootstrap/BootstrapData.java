package com.englishlearner.support.bootstrap;

import com.englishlearner.analysis.model.Chapter;
import com.englishlearner.analysis.model.ChapterRepository;
import com.englishlearner.analysis.model.QuizQuestion;
import com.englishlearner.analysis.model.QuizQuestionRepository;
import com.englishlearner.analysis.model.StudySentence;
import com.englishlearner.analysis.model.StudySentenceRepository;
import com.englishlearner.identity.invitation.InvitationCode;
import com.englishlearner.identity.invitation.InvitationCodeRepository;
import com.englishlearner.identity.user.User;
import com.englishlearner.identity.user.UserRepository;
import com.englishlearner.notebook.Notebook;
import com.englishlearner.notebook.NotebookRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapData implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(BootstrapData.class);

    private final BootstrapProperties properties;
    private final UserRepository userRepository;
    private final InvitationCodeRepository invitationRepository;
    private final NotebookRepository notebookRepository;
    private final ChapterRepository chapterRepository;
    private final StudySentenceRepository sentenceRepository;
    private final QuizQuestionRepository quizRepository;
    private final PasswordEncoder passwordEncoder;

    public BootstrapData(BootstrapProperties properties,
                         UserRepository userRepository,
                         InvitationCodeRepository invitationRepository,
                         NotebookRepository notebookRepository,
                         ChapterRepository chapterRepository,
                         StudySentenceRepository sentenceRepository,
                         QuizQuestionRepository quizRepository,
                         PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.invitationRepository = invitationRepository;
        this.notebookRepository = notebookRepository;
        this.chapterRepository = chapterRepository;
        this.sentenceRepository = sentenceRepository;
        this.quizRepository = quizRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.enabled()) {
            return;
        }

        ensureInvitationCode();
        ensureUser();
        ensureAdminUser();
        ensureNotebooks();
    }

    private void ensureInvitationCode() {
        if (properties.invitationCode() == null || properties.invitationCode().isBlank()) {
            return;
        }
        if (invitationRepository.findByCode(properties.invitationCode()).isPresent()) {
            return;
        }

        InvitationCode invitation = new InvitationCode();
        invitation.setCode(properties.invitationCode());
        invitation.setMaxUses(Math.max(1, properties.invitationMaxUses()));
        invitation.setUsedCount(0);
        invitation.setCreatedBy(properties.username());
        invitation.setCreatedAt(LocalDateTime.now());
        invitation.setExpiresAt(LocalDateTime.now().plusDays(Math.max(1, properties.invitationValidDays())));
        invitationRepository.save(invitation);
        log.info("Bootstrap invitation code created: {}", invitation.getCode());
    }

    private void ensureUser() {
        if (properties.username() == null || properties.username().isBlank()) {
            return;
        }
        if (properties.password() == null || properties.password().isBlank()) {
            return;
        }
        if (userRepository.findByUsername(properties.username()).isPresent()) {
            return;
        }
        if (properties.email() != null && userRepository.findByEmail(properties.email()).isPresent()) {
            return;
        }

        User user = new User();
        user.setUsername(properties.username());
        user.setEmail(properties.email());
        user.setPassword(passwordEncoder.encode(properties.password()));
        user.setRole("USER");
        user.setInvitationCode(properties.invitationCode());
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        log.info("Bootstrap user created: {}", user.getUsername());
    }

    private void ensureAdminUser() {
        if (properties.adminUsername() == null || properties.adminUsername().isBlank()) {
            return;
        }
        if (properties.adminPassword() == null || properties.adminPassword().isBlank()) {
            return;
        }
        if (userRepository.findByUsername(properties.adminUsername()).isPresent()) {
            return;
        }
        if (properties.adminEmail() != null && userRepository.findByEmail(properties.adminEmail()).isPresent()) {
            return;
        }

        User admin = new User();
        admin.setUsername(properties.adminUsername());
        admin.setEmail(properties.adminEmail());
        admin.setPassword(passwordEncoder.encode(properties.adminPassword()));
        admin.setRole("ADMIN");
        admin.setInvitationCode("ADMIN_BOOTSTRAP");
        admin.setCreatedAt(LocalDateTime.now());
        userRepository.save(admin);
        log.info("Bootstrap admin created: {}", admin.getUsername());
    }

    private void ensureNotebooks() {
        if (properties.username() == null || properties.username().isBlank()) {
            return;
        }
        if (userRepository.findByUsername(properties.username()).isEmpty()) {
            return;
        }

        Notebook publicNotebook = ensureNotebook(
            properties.username(),
            "City Walks: Stories and Dialogues",
            true,
            "Short essays about cities with travel vocabulary and dialogue practice.",
            List.of("travel", "dialogue", "urban"),
            List.of("Travel", "Lifestyle"),
            2,
            88.5
        );

        Notebook privateNotebook = ensureNotebook(
            properties.username(),
            "Private Journal: Morning Routine",
            false,
            "Personal notes and daily phrases for a calm start.",
            List.of("routine", "personal"),
            List.of("Daily Practice"),
            1,
            0.0
        );

        if (publicNotebook != null) {
            ensureNotebookContent(publicNotebook, false);
        }
        if (privateNotebook != null) {
            ensureNotebookContent(privateNotebook, true);
        }
    }

    private Notebook ensureNotebook(String owner,
                                    String title,
                                    boolean isPublic,
                                    String description,
                                    List<String> tags,
                                    List<String> categories,
                                    int difficulty,
                                    double hotScore) {
        var existing = notebookRepository.findByOwnerAndTitle(owner, title).orElse(null);
        if (existing != null) {
            boolean changed = false;
            if (isPublic) {
                if (!existing.isPublic()) {
                    existing.setPublic(true);
                    changed = true;
                }
                if (!Boolean.TRUE.equals(existing.getPublicApproved())) {
                    existing.setPublicApproved(true);
                    existing.setPublicRequestedAt(LocalDateTime.now().minusDays(1));
                    existing.setPublicReviewedAt(LocalDateTime.now().minusDays(1));
                    existing.setPublicReviewedBy("bootstrap");
                    existing.setPublicReviewNote("auto-approved");
                    existing.setPublishedAt(LocalDateTime.now().minusDays(1));
                    changed = true;
                }
            } else if (existing.getPublicApproved() == null) {
                existing.setPublicApproved(false);
                changed = true;
            }
            if (changed) {
                existing.setUpdatedAt(LocalDateTime.now());
                existing = notebookRepository.save(existing);
            }
            return existing;
        }

        LocalDateTime now = LocalDateTime.now();
        Notebook notebook = new Notebook();
        notebook.setTitle(title);
        notebook.setDescription(description);
        notebook.setOwner(owner);
        notebook.setTags(tags);
        notebook.setCategories(categories);
        notebook.setPublic(isPublic);
        notebook.setPublicApproved(isPublic);
        notebook.setPublicRequestedAt(isPublic ? now.minusDays(1) : null);
        notebook.setPublicReviewedAt(isPublic ? now.minusDays(1) : null);
        notebook.setPublicReviewedBy(isPublic ? "bootstrap" : null);
        notebook.setPublicReviewNote(isPublic ? "auto-approved" : null);
        notebook.setPublishedAt(isPublic ? now : null);
        notebook.setCreatedAt(now.minusDays(isPublic ? 7 : 2));
        notebook.setUpdatedAt(now);
        notebook.setViewCount(isPublic ? 120L : 3L);
        notebook.setLikeCount(isPublic ? 45L : 0L);
        notebook.setFavoriteCount(isPublic ? 20L : 0L);
        notebook.setCloneCount(isPublic ? 3L : 0L);
        notebook.setAverageRating(isPublic ? 4.5 : 0.0);
        notebook.setRatingCount(isPublic ? 12 : 0);
        notebook.setDifficultyLevel(difficulty);
        notebook.setCompletionRate(isPublic ? 0.32 : 0.1);
        notebook.setChapterCount(0);
        notebook.setSentenceCount(0);
        notebook.setQuizCount(0);
        notebook.setHotScore(hotScore);
        notebook.setHotScoreUpdatedAt(now);
        notebook.setHasChapterStructure(true);
        notebook.setHasQuizBank(true);
        notebook.setHasAudioResources(false);
        notebook.setFileExists(false);
        notebook.setAnalyzed(true);
        Notebook saved = notebookRepository.save(notebook);
        log.info("Bootstrap notebook created: {}", saved.getTitle());
        return saved;
    }

    private void ensureNotebookContent(Notebook notebook, boolean personalTone) {
        if (!chapterRepository.findByNotebookIdOrderByOrderAsc(notebook.getId()).isEmpty()) {
            return;
        }

        Chapter chapterOne = new Chapter();
        chapterOne.setNotebookId(notebook.getId());
        chapterOne.setOrder(1);
        chapterOne.setTitle(personalTone ? "Morning Flow" : "Arriving in the City");
        chapterOne.setSummary(personalTone
            ? "Simple phrases to start the day with intention."
            : "First impressions, transit phrases, and greetings.");
        chapterOne.setSentenceCount(3);
        chapterOne.setQuizCount(1);
        chapterOne.setDifficultyLevel(notebook.getDifficultyLevel() == null ? 1 : notebook.getDifficultyLevel());
        chapterOne.setCompleted(false);
        chapterOne.setCreatedAt(LocalDateTime.now());
        chapterRepository.save(chapterOne);

        Chapter chapterTwo = new Chapter();
        chapterTwo.setNotebookId(notebook.getId());
        chapterTwo.setOrder(2);
        chapterTwo.setTitle(personalTone ? "Evening Reflection" : "Late-night Food Scene");
        chapterTwo.setSummary(personalTone
            ? "Wind down with short reflections and gratitude notes."
            : "Ordering food, describing tastes, and casual chat.");
        chapterTwo.setSentenceCount(3);
        chapterTwo.setQuizCount(1);
        chapterTwo.setDifficultyLevel(notebook.getDifficultyLevel() == null ? 1 : notebook.getDifficultyLevel());
        chapterTwo.setCompleted(false);
        chapterTwo.setCreatedAt(LocalDateTime.now());
        chapterRepository.save(chapterTwo);

        List<StudySentence> sentences = List.of(
            buildSentence(chapterOne.getId(), 1,
                personalTone ? "I open the window and let the air in." : "The subway map looks complex at first glance.",
                personalTone ? "Meaning: Start the day by letting in fresh air." : "Meaning: The transit map appears detailed.",
                List.of("window", "air", "start")),
            buildSentence(chapterOne.getId(), 2,
                personalTone ? "Today I will move at a steady pace." : "I ask for the quickest route to the station.",
                personalTone ? "Meaning: Keep a calm and steady rhythm." : "Meaning: Request the fastest way.",
                List.of("steady", "pace", "route")),
            buildSentence(chapterOne.getId(), 3,
                personalTone ? "Coffee in hand, I review my plan." : "A friendly local greets me with a smile.",
                personalTone ? "Meaning: Check plans with a calm mindset." : "Meaning: Someone welcomes me warmly.",
                List.of("coffee", "plan", "smile")),
            buildSentence(chapterTwo.getId(), 1,
                personalTone ? "I note three things that went well." : "The night market smells of grilled herbs.",
                personalTone ? "Meaning: List positive moments from today." : "Meaning: The aroma is inviting.",
                List.of("note", "market", "smells")),
            buildSentence(chapterTwo.getId(), 2,
                personalTone ? "I prepare tomorrow's outfit in advance." : "We share a table and compare favorite dishes.",
                personalTone ? "Meaning: Set up tomorrow to reduce stress." : "Meaning: Discuss meals together.",
                List.of("prepare", "table", "dishes")),
            buildSentence(chapterTwo.getId(), 3,
                personalTone ? "A quiet walk helps me reset." : "Dessert feels lighter after a long walk.",
                personalTone ? "Meaning: Walking is a gentle reset." : "Meaning: Sweets taste lighter after movement.",
                List.of("quiet", "walk", "dessert"))
        );
        sentenceRepository.saveAll(sentences);

        QuizQuestion quizOne = new QuizQuestion();
        quizOne.setChapterId(chapterOne.getId());
        quizOne.setQuestion(personalTone
            ? "Complete: Today I will move at a _____ pace."
            : "Complete: I ask for the quickest _____ to the station.");
        quizOne.setAnswer(personalTone ? "steady" : "route");
        quizRepository.save(quizOne);

        QuizQuestion quizTwo = new QuizQuestion();
        quizTwo.setChapterId(chapterTwo.getId());
        quizTwo.setQuestion(personalTone
            ? "Complete: I note three things that went _____."
            : "Complete: The night market smells of grilled _____.");
        quizTwo.setAnswer(personalTone ? "well" : "herbs");
        quizRepository.save(quizTwo);

        notebook.setChapterCount(2);
        notebook.setSentenceCount(6);
        notebook.setQuizCount(2);
        notebook.setUpdatedAt(LocalDateTime.now());
        notebookRepository.save(notebook);
    }

    private StudySentence buildSentence(String chapterId,
                                        int order,
                                        String sentenceEn,
                                        String sentenceCn,
                                        List<String> vocabulary) {
        StudySentence sentence = new StudySentence();
        sentence.setChapterId(chapterId);
        sentence.setSentenceEn(sentenceEn);
        sentence.setSentenceCn(sentenceCn);
        sentence.setDifficulty(1);
        sentence.setVocabulary(vocabulary);
        sentence.setOrder(order);
        return sentence;
    }
}
