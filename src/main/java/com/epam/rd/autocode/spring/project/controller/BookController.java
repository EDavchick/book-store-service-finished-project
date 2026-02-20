package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books")
public class BookController {
    private final BookService service;
    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllBooks(Model model) {
        model.addAttribute("allBooks", service.getAllBooks());
        return "books";
    }

    @GetMapping("/add")
    public String addBookForm(){
        return "add-book-form";
    }

    @PostMapping("/add")
    public String addBook(Model model,
                          @ModelAttribute(value = "addBook") BookDTO bookDTO) {
        try {
            model.addAttribute("addBook", service.addBook(bookDTO));
            return "redirect:/books";
        } catch (AlreadyExistException e) {
            model.addAttribute("errorMessage", "Book with name " + bookDTO.getName() + " is already exist");
            model.addAttribute("addBook", bookDTO);
            return "add-book-form";
        }
    }

    @GetMapping("/update/{name}")
    public String updateBookForm(Model model,
                                 @PathVariable(value = "name") String name) {
        model.addAttribute("updateBook", service.getBookByName(name));
        return "update-book-form";
    }

    @PostMapping("/update/{name}")
    public String updateBook(@PathVariable(value = "name") String name,
                             @Valid @ModelAttribute("updateBook") BookDTO bookDTO,
                             BindingResult bindingResult,                       // Сюда запишутся ошибки (например, если дата пустая)
                             Model model) {
        if (bindingResult.hasErrors()){
            String error = bindingResult.getAllErrors().get(0).getDefaultMessage();
            model.addAttribute("errorMessage", error);
            return "update-book-form";
        }
        service.updateBookByName(name, bookDTO);
        return "redirect:/books";
    }

    @GetMapping("/delete/{name}")
    public String deleteBook(@PathVariable(value = "name") String name) {
        service.deleteBookByName(name);
        return "redirect:/books";
    }

    @GetMapping("/find")
    public String findBookByName(@RequestParam(name = "name", required = false) String name,
                                 Model model) {
        if (name != null && !name.isEmpty()) {
            try {
                model.addAttribute("book", service.getBookByName(name));
            } catch (NotFoundException e) {
                model.addAttribute("errorMessage", "Book with name " + name + " not found");
            }
        }
        return "find-book-form";
    }





}
