package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.impl.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceImplTest {
    @Mock
    private BookRepository bookRepository;
    @InjectMocks
    private BookServiceImpl bookService;
    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @Test
    void testGetAllBooks() {
        // arrange
        List<Book> books = List.of(
                new Book(1L, "War and Peace", "Classic", AgeGroup.ADULT,
                        BigDecimal.valueOf(3), LocalDate.of(2020, 5, 12),
                        "Lev Tolstoy", 870, "Great book for adult",
                        "In Russia's struggle with Napoleon, Tolstoy saw a tragedy that involved " +
                                "all mankind.", Language.OTHER),
                new Book(2L, "Winnie-the-Pooh", "Children", AgeGroup.CHILD,
                        BigDecimal.valueOf(2), LocalDate.of(2021, 11, 23),
                        "Alan Alexander Milne", 161, "Great book for children adult",
                        "The adventures of Christopher Robin and his friends in which Pooh Bear uses a " +
                                "balloon to get honey, Piglet meets a Heffalump, and Eeyore has a birthday.",
                        Language.OTHER)
        );
        // mocked
        when(bookRepository.findAll()).thenReturn(books);

        // act
        List<BookDTO> bookDTOS = bookService.getAllBooks();

        // assert
        assertNotNull(books);
        assertEquals(2, bookDTOS.size());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void testGetBookByName() {
        // arrange
        Book book = new Book(1L, "War and Peace", "Classic", AgeGroup.ADULT,
                BigDecimal.valueOf(3), LocalDate.of(2020, 5, 12),
                "Lev Tolstoy", 870, "Great book for adult",
                "In Russia's struggle with Napoleon, Tolstoy saw a tragedy that involved " +
                        "all mankind.", Language.OTHER);
        // mocked
        when(bookRepository.findByName("War and Peace")).thenReturn(Optional.of(book));

        // act
        BookDTO bookDTO = bookService.getBookByName("War and Peace");

        // assert
        assertNotNull(bookDTO);
        assertEquals("War and Peace", bookDTO.getName());
        verify(bookRepository, times(1)).findByName("War and Peace");
    }

    @Test
    void testGetBookByName_NameNotFound() {
        // arrange
        when(bookRepository.findByName("War and Peace")).thenReturn(Optional.empty());

        // act & assert
        assertThrows(NotFoundException.class, () -> bookService.getBookByName("War and Peace"));
        verify(bookRepository, times(1)).findByName("War and Peace");
    }

    @Test
    void testUpdateBookByName() {
        // arrange
        Book existingBook = new Book(1L, "War and Peace", "Classic", AgeGroup.ADULT,
                BigDecimal.valueOf(3), LocalDate.of(2020, 5, 12),
                "Lev Tolstoy", 870, "Great book for adult",
                "In Russia's struggle with Napoleon, Tolstoy saw a tragedy that involved " +
                        "all mankind.", Language.OTHER);

        BookDTO newDataBookDTO = new BookDTO("Winnie-the-Pooh", "Children", AgeGroup.CHILD,
                BigDecimal.valueOf(2), LocalDate.of(2021, 11, 23),
                "Alan Alexander Milne", 161, "Great book for children and adult",
                "The adventures of Christopher Robin and his friends in which Pooh Bear uses a " +
                        "balloon to get honey, Piglet meets a Heffalump, and Eeyore has a birthday.",
                Language.ENGLISH);

        // mocked
        when(bookRepository.findByName("War and Peace")).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocationOnMock ->
                invocationOnMock.getArgument(0));
        // act
        BookDTO updatedBookDto = bookService.updateBookByName("War and Peace", newDataBookDTO);

        // assert
        assertNotNull(updatedBookDto);
        assertEquals("Winnie-the-Pooh", updatedBookDto.getName());
        assertEquals("Children", updatedBookDto.getGenre());
        assertEquals(AgeGroup.CHILD, updatedBookDto.getAgeGroup());
        assertEquals(BigDecimal.valueOf(2), updatedBookDto.getPrice());
        assertEquals(LocalDate.of(2021, 11, 23), updatedBookDto.getPublicationDate());
        assertEquals("Alan Alexander Milne", updatedBookDto.getAuthor());
        assertEquals(161, updatedBookDto.getPages());
        assertEquals("Great book for children and adult", updatedBookDto.getCharacteristics());
        assertEquals("The adventures of Christopher Robin and his friends in which Pooh Bear uses a " +
                "balloon to get honey, Piglet meets a Heffalump, and Eeyore has a birthday.", updatedBookDto.getDescription());
        assertEquals(Language.ENGLISH, updatedBookDto.getLanguage());

        verify(bookRepository).save(existingBook);
    }

    @Test
    void testDeleteBookByName() {
        // arrange
        Book bookForDeleted = new Book(1L, "War and Peace", "Classic", AgeGroup.ADULT,
                BigDecimal.valueOf(3), LocalDate.of(2020, 5, 12),
                "Lev Tolstoy", 870, "Great book for adult",
                "In Russia's struggle with Napoleon, Tolstoy saw a tragedy that involved " +
                        "all mankind.", Language.OTHER);

        // mocked
        when(bookRepository.findByName("War and Peace")).thenReturn(Optional.of(bookForDeleted));

        // act
        bookService.deleteBookByName("War and Peace");

        // assert
        verify(bookRepository).delete(bookForDeleted);
        verify(bookRepository).findByName("War and Peace");
    }

    @Test
    void testAddBook() {
        // arrange
        BookDTO bookDTONew = new BookDTO("Winnie-the-Pooh", "Children", AgeGroup.CHILD,
                BigDecimal.valueOf(2), LocalDate.of(2021, 11, 23),
                "Alan Alexander Milne", 161, "Great book for children and adult",
                "The adventures of Christopher Robin and his friends in which Pooh Bear uses a " +
                        "balloon to get honey, Piglet meets a Heffalump, and Eeyore has a birthday.",
                Language.ENGLISH);
        Book bookForAdded = new Book(1L, "Winnie-the-Pooh", "Children", AgeGroup.CHILD,
                BigDecimal.valueOf(2), LocalDate.of(2021, 11, 23),
                "Alan Alexander Milne", 161, "Great book for children and adult",
                "The adventures of Christopher Robin and his friends in which Pooh Bear uses a " +
                        "balloon to get honey, Piglet meets a Heffalump, and Eeyore has a birthday.",
                Language.ENGLISH);

        // mocked
        when(bookRepository.save(any(Book.class))).thenReturn(bookForAdded);

        // act
        BookDTO bookDtoForAdded = bookService.addBook(bookDTONew);

        // assert
        assertNotNull(bookDtoForAdded);
        assertNotNull(bookForAdded.getId());
        assertEquals(bookDTONew.getName(), bookDtoForAdded.getName());
        assertEquals(bookDTONew.getGenre(), bookDtoForAdded.getGenre());
        assertEquals(bookDTONew.getAgeGroup(), bookDtoForAdded.getAgeGroup());
        assertEquals(bookDTONew.getPrice(), bookDtoForAdded.getPrice());
        assertEquals(bookDTONew.getPublicationDate(), bookDtoForAdded.getPublicationDate());
        assertEquals(bookDTONew.getAuthor(), bookDtoForAdded.getAuthor());
        assertEquals(bookDTONew.getPages(), bookDtoForAdded.getPages());
        assertEquals(bookDTONew.getCharacteristics(), bookDtoForAdded.getCharacteristics());
        assertEquals(bookDTONew.getDescription(), bookDtoForAdded.getDescription());
        assertEquals(bookDTONew.getLanguage(), bookDtoForAdded.getLanguage());

        verify(bookRepository, times(1)).save(any(Book.class));
    }
}
