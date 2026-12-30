package com.hcltraining.booksapi;

import com.hcltraining.booksapi.dto.BookRequest;
import com.hcltraining.booksapi.entity.BookEntity;
import com.hcltraining.booksapi.entity.AuthorEntity;
import com.hcltraining.booksapi.repository.AuthorRepository;
import com.hcltraining.booksapi.repository.BookRepository;
import com.hcltraining.booksapi.service.BookService;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BooksJpaPersistenceTests {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void persistsTextIsbnAndSupportsDerivedJpqlAndNativeQueries() {
        String suffix = UUID.randomUUID().toString();
        String authorName = "Jpa Author " + suffix;
        String title = "Persistence search " + suffix;
        double highPrice = 750_123.25;

        var created = bookService.create(new BookRequest(
                title, authorName, "978-0-13468599-1", highPrice));
        entityManager.flush();
        entityManager.clear();

        BookEntity reloaded = bookRepository.findById(created.id()).orElseThrow();
        assertThat(reloaded.getIsbn()).isEqualTo("978-0-13468599-1");
        assertThat(reloaded.getAuthor().getId()).isNotNull();
        assertThat(bookRepository.findByAuthorNameContainingIgnoreCase(
                authorName.substring(4, 20).toLowerCase()))
                .extracting(BookEntity::getId)
                .contains(created.id());
        assertThat(bookRepository.searchTitleOrIsbn(title))
                .extracting(BookEntity::getId)
                .contains(created.id());
        assertThat(bookRepository.searchTitleOrIsbn("978-0-13468599-1"))
                .extracting(BookEntity::getId)
                .contains(created.id());
        assertThat(bookRepository.findAtOrAbovePrice(highPrice))
                .extracting(BookEntity::getId)
                .contains(created.id());
    }

    @Test
    void authorCascadePersistsBookAndTheOwningSideStoresTheForeignKey() {
        String suffix = UUID.randomUUID().toString();
        AuthorEntity author = new AuthorEntity("Cascade " + suffix);
        BookEntity book = new BookEntity("Cascade book " + suffix,
                author.getName(), "9780134685991", 12.50);
        author.addBook(book);
        AuthorEntity saved = authorRepository.saveAndFlush(author);
        assertThatThrownBy(() -> saved.removeBook(book))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must keep an author");
        assertThat(book.getAuthor()).isSameAs(saved);
        assertThat(saved.getBooks()).contains(book);
        entityManager.clear();
        BookEntity reloaded = bookRepository.findWithAuthorById(book.getId()).orElseThrow();
        assertThat(reloaded.getAuthor().getId()).isEqualTo(saved.getId());
        assertThat(reloaded.getAvailableCopies()).isEqualTo(5);
    }

    @Test
    void authorAssociationIsLazyOutsideFetchQueries() {
        var created = bookService.create(new BookRequest("Lazy " + UUID.randomUUID(),
                "Lazy Author " + UUID.randomUUID(), "9780134685991", 19.00));
        entityManager.flush();
        entityManager.clear();
        BookEntity loaded = bookRepository.findById(created.id()).orElseThrow();
        assertThat(entityManager.getEntityManagerFactory().getPersistenceUnitUtil()
                .isLoaded(loaded, "author")).isFalse();
        assertThat(loaded.getAuthor().getName()).isEqualTo(created.author());
    }

    @Test
    void paginatedQuerySortsAndFetchesAuthorsInBoundedQueries() {
        String suffix = UUID.randomUUID().toString();
        bookService.create(new BookRequest("Zed " + suffix, "Page Author " + suffix,
                "9780134685991", 10.0));
        bookService.create(new BookRequest("Alpha " + suffix, "Page Author " + suffix,
                "9780134685992", 11.0));
        entityManager.flush();
        entityManager.clear();
        var statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        var result = bookService.findPage(
                org.springframework.data.domain.PageRequest.of(0, 10,
                        org.springframework.data.domain.Sort.by("title")), suffix);
        assertThat(result.getContent()).extracting(com.hcltraining.booksapi.model.Book::title)
                .containsExactly("Alpha " + suffix, "Zed " + suffix);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(statistics.getPrepareStatementCount())
                .as("one fetch-joined content query and one count query, no author N+1")
                .isLessThanOrEqualTo(2);
    }

    @Test
    void paginatedEndpointEnforcesTheSafeSortAllowlist() throws Exception {
        mockMvc.perform(get("/api/books/page").with(TestAuth.user())
                        .param("page", "0").param("size", "1")
                        .param("sort", "title").param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1));
        mockMvc.perform(get("/api/books/page").with(TestAuth.user())
                        .param("sort", "author.id"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void committedBookCanBeReadInASeparateTransaction() {
        String authorName = "Committed Author " + UUID.randomUUID();
        String title = "Committed book " + UUID.randomUUID();
        TransactionTemplate transaction = newNewTransaction();

        Long bookId = transaction.execute(status -> bookService.create(
                new BookRequest(title, authorName, "9780134685991", 31.25)).id());

        try {
            var readInNewTransaction = transaction.execute(
                    status -> bookService.findById(bookId));
            assertThat(readInNewTransaction).isNotNull();
            assertThat(readInNewTransaction.title()).isEqualTo(title);
            assertThat(readInNewTransaction.author()).isEqualTo(authorName);
        } finally {
            transaction.execute(status -> {
                bookService.delete(bookId);
                authorRepository.findByName(authorName)
                        .ifPresent(authorRepository::delete);
                return null;
            });
        }
    }

    @Test
    void failedBookInsertRollsBackNewAuthorRegistration() {
        String authorName = "Rollback Author " + UUID.randomUUID();
        TransactionTemplate transaction = newNewTransaction();

        assertThatThrownBy(() -> transaction.execute(status -> bookService.create(
                new BookRequest("Invalid ISBN storage", authorName, null, 10.0))))
                .isInstanceOf(RuntimeException.class);

        var authorAfterRollback = transaction.execute(
                status -> authorRepository.findByName(authorName));
        assertThat(authorAfterRollback).isEmpty();
    }

    @Test
    void authorEndpointsKeepIdsAndAuthorsAfterTheirLastBookIsDeleted() throws Exception {
        String authorName = "Stable Author " + UUID.randomUUID();
        String response = mockMvc.perform(post("/api/books")
                        .with(TestAuth.admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson("Stable ID book", authorName,
                                "9780134685991", "44.50")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author").value(authorName))
                .andReturn().getResponse().getContentAsString();
        long bookId = extractId(response);

        String authors = mockMvc.perform(get("/api/authors").with(TestAuth.user()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        long authorId = extractAuthorId(authors, authorName);

        mockMvc.perform(get("/api/authors/{authorId}/books", authorId)
                        .with(TestAuth.user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(bookId));

        mockMvc.perform(delete("/api/books/{id}", bookId).with(TestAuth.admin()))
                .andExpect(status().isNoContent());

        String authorsAfterDelete = mockMvc.perform(get("/api/authors")
                        .with(TestAuth.user()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(extractAuthorId(authorsAfterDelete, authorName)).isEqualTo(authorId);

        mockMvc.perform(get("/api/authors/{authorId}/books", authorId)
                        .with(TestAuth.user()))
                .andExpect(status().isNotFound());
        assertThat(authorRepository.findById(authorId)).isPresent();
    }

    private static long extractAuthorId(String json, String authorName) {
        Pattern pattern = Pattern.compile(
                "\\{\\s*\"id\"\\s*:\\s*(\\d+)\\s*,\\s*\"name\"\\s*:\\s*\""
                        + Pattern.quote(authorName) + "\"\\s*}");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new AssertionError("Author was not present in /api/authors response");
        }
        return Long.parseLong(matcher.group(1));
    }

    private static long extractId(String json) {
        Matcher matcher = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)")
                .matcher(json);
        if (!matcher.find()) {
            throw new AssertionError("Book ID was not present in create response");
        }
        return Long.parseLong(matcher.group(1));
    }

    private static String bookJson(String title, String author,
                                   String isbn, String price) {
        return "{\"title\":\"" + title + "\",\"author\":\"" + author
                + "\",\"isbn\":\"" + isbn + "\",\"price\":" + price + "}";
    }

    private TransactionTemplate newNewTransaction() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return transaction;
    }
}
