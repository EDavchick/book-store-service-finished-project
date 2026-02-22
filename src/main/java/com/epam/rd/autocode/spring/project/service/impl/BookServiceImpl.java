package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@Slf4j
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    public BookServiceImpl(BookRepository bookRepository, ModelMapper modelMapper) {
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
    }

    private BookDTO convertBookToBookDTO(Book book) {
        BookDTO bookDTO = modelMapper.map(book, BookDTO.class);
        bookDTO.setName(book.getName());
        bookDTO.setGenre( book.getGenre());
        bookDTO.setAgeGroup(book.getAgeGroup());
        bookDTO.setPrice(book.getPrice());
        bookDTO.setPublicationDate(book.getPublicationDate());
        bookDTO.setAuthor(book.getAuthor());
        bookDTO.setPages(book.getPages());
        bookDTO.setCharacteristics(book.getCharacteristics());
        bookDTO.setDescription(book.getDescription());
        bookDTO.setLanguage(book.getLanguage());

        return bookDTO;
    }

    @Override
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(this::convertBookToBookDTO).toList();
    }

    @Override
    public BookDTO getBookByName(String name) {
        return convertBookToBookDTO(bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Book " + name + " not found")));
    }

    @Override
    public BookDTO updateBookByName(String name, BookDTO book) {
        Book existingBookEntity = bookRepository.findByName(name).orElseThrow();
        existingBookEntity.setName(book.getName());
        existingBookEntity.setGenre(book.getGenre());
        existingBookEntity.setAgeGroup(book.getAgeGroup());
        existingBookEntity.setPrice(book.getPrice());
        existingBookEntity.setPublicationDate(book.getPublicationDate());
        existingBookEntity.setAuthor(book.getAuthor());
        existingBookEntity.setPages(book.getPages());
        existingBookEntity.setCharacteristics(book.getCharacteristics());
        existingBookEntity.setDescription(book.getDescription());
        existingBookEntity.setLanguage(book.getLanguage());
        return convertBookToBookDTO(bookRepository.save(existingBookEntity));
    }

    @Override
    public void deleteBookByName(String name) {
        Book bookForDeleted = bookRepository.findByName(name).orElseThrow();
        bookRepository.delete(bookForDeleted);
    }

    @Override
    public BookDTO addBook(BookDTO book) {
        log.trace("Attempting to add book with email: {}", book.getName());

        if (bookRepository.findByName(book.getName()).isPresent()) {
            log.error("Failed to add: book {} already exists", book.getName());
            throw new AlreadyExistException("Book "  + book.getName() + " already exists");
        }

        Book newBook = modelMapper.map(book, Book.class);
//        newBook.setName(book.getName());
//        newBook.setGenre(book.getGenre());
//        newBook.setAgeGroup(book.getAgeGroup());
//        newBook.setPrice(book.getPrice());
//        newBook.setPublicationDate(book.getPublicationDate());
//        newBook.setAuthor(book.getAuthor());
//        newBook.setPages(book.getPages());
//        newBook.setCharacteristics(book.getCharacteristics());
//        newBook.setDescription(book.getDescription());
//        newBook.setLanguage(book.getLanguage());

        Book savedBook = bookRepository.save(newBook);

        log.info("Book {} was successfully saved with ID: {}",
                    savedBook.getName(), savedBook.getId());

        book = convertBookToBookDTO(savedBook);
        return book;
    }
}
