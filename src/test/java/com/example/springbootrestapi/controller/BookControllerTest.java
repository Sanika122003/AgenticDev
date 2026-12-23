package com.example.springbootrestapi.controller;

import com.example.springbootrestapi.entity.Book;
import com.example.springbootrestapi.repository.BookRepository;
import com.example.springbootrestapi.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private BookRepository bookRepository;

    @Test
    void createBookAcceptsPositivePrice() throws Exception {
        when(bookService.saveBook(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Clean Code",
                                  "author": "Robert Martin",
                                  "price": 25
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(25.0));

        verify(bookService).saveBook(any(Book.class));
    }

    @Test
    void createBookRejectsZeroPrice() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Clean Code",
                                  "author": "Robert Martin",
                                  "price": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").value("price must be greater than 0"));

        verify(bookService, never()).saveBook(any(Book.class));
    }

    @Test
    void createBookRejectsNegativePrice() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Clean Code",
                                  "author": "Robert Martin",
                                  "price": -25
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.price").value("price must be greater than 0"));

        verify(bookService, never()).saveBook(any(Book.class));
    }

    @Test
    void getBooksByAuthorReturnsAllMatches() throws Exception {
        when(bookService.getBooksByAuthor("robert martin")).thenReturn(List.of(
                new Book("Clean Code", "Robert Martin", 25.0),
                new Book("Clean Architecture", "ROBERT MARTIN", 30.0)));

        mockMvc.perform(get("/api/books/author/robert martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].title").value("Clean Architecture"));
    }

    @Test
    void getBooksByAuthorReturnsEmptyListWhenNoMatch() throws Exception {
        when(bookService.getBooksByAuthor("Nobody")).thenReturn(List.of());

        mockMvc.perform(get("/api/books/author/Nobody"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
