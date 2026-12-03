-- Начальные тестовые данные (пользователи создаются программно при первом запуске)

INSERT INTO authors (full_name) VALUES
    ('Блинов Игорь Николаевич'),
    ('Булгаков Михаил Афанасьевич'),
    ('Достоевский Фёдор Михайлович'),
    ('Кнут Дональд'),
    ('Мартин Роберт'),
    ('Таненбаум Эндрю'),
    ('Толстой Лев Николаевич'),
    ('Хорстманн Кей С.');

INSERT INTO books (isbn, title, author_id, genre, publish_year, total_copies, available_copies) VALUES
    ('978-985-001-037-7', 'Война и мир', (SELECT id FROM authors WHERE full_name = 'Толстой Лев Николаевич'), 'Классика', 2018, 5, 4),
    ('978-985-001-074-2', 'Анна Каренина', (SELECT id FROM authors WHERE full_name = 'Толстой Лев Николаевич'), 'Классика', 2019, 3, 3),
    ('978-985-001-111-4', 'Преступление и наказание', (SELECT id FROM authors WHERE full_name = 'Достоевский Фёдор Михайлович'), 'Классика', 2020, 4, 3),
    ('978-985-001-148-0', 'Мастер и Маргарита', (SELECT id FROM authors WHERE full_name = 'Булгаков Михаил Афанасьевич'), 'Классика', 2021, 4, 3),
    ('978-985-001-185-5', 'Java. Методы программирования', (SELECT id FROM authors WHERE full_name = 'Блинов Игорь Николаевич'), 'Программирование', 2013, 6, 5),
    ('978-985-001-222-7', 'Java. Библиотека профессионала. Том 1', (SELECT id FROM authors WHERE full_name = 'Хорстманн Кей С.'), 'Программирование', 2022, 3, 3),
    ('978-985-001-259-3', 'Чистый код', (SELECT id FROM authors WHERE full_name = 'Мартин Роберт'), 'Программирование', 2022, 4, 2),
    ('978-985-001-296-8', 'Чистая архитектура', (SELECT id FROM authors WHERE full_name = 'Мартин Роберт'), 'Программирование', 2018, 2, 2),
    ('978-985-001-333-0', 'Искусство программирования. Том 1', (SELECT id FROM authors WHERE full_name = 'Кнут Дональд'), 'Математика', 2019, 2, 2),
    ('978-985-001-370-5', 'Современные операционные системы', (SELECT id FROM authors WHERE full_name = 'Таненбаум Эндрю'), 'Информатика', 2015, 3, 3),
    ('978-985-001-407-8', 'Компьютерные сети', (SELECT id FROM authors WHERE full_name = 'Таненбаум Эндрю'), 'Информатика', 2019, 3, 2),
    ('978-985-001-444-3', 'Идиот', (SELECT id FROM authors WHERE full_name = 'Достоевский Фёдор Михайлович'), 'Классика', 2020, 1, 0);

INSERT INTO readers (full_name, card_number, student_group, phone, registered_at) VALUES
    ('Иванов Иван Иванович', '20260001', '10701124', '+375291234567', DATEADD(DAY, -200, CURRENT_DATE)),
    ('Петрова Анна Сергеевна', '20260002', '10701124', '+375297654321', DATEADD(DAY, -190, CURRENT_DATE)),
    ('Сидоров Павел Олегович', '20260003', '10701224', '+375441112233', DATEADD(DAY, -180, CURRENT_DATE)),
    ('Козлова Мария Андреевна', '20260004', '10701224', '+375333334455', DATEADD(DAY, -170, CURRENT_DATE)),
    ('Новиков Дмитрий Игоревич', '20260005', '10702324', '+375255556677', DATEADD(DAY, -160, CURRENT_DATE)),
    ('Морозова Елена Викторовна', '20260006', '10702324', '+375291119988', DATEADD(DAY, -150, CURRENT_DATE)),
    ('Волков Артём Сергеевич', '20260007', '10701124', '+375447778899', DATEADD(DAY, -140, CURRENT_DATE)),
    ('Лебедев Никита Павлович', '20260008', '10701324', '+375292223344', DATEADD(DAY, -130, CURRENT_DATE));

INSERT INTO loans (book_id, reader_id, issued_by, issue_date, due_date, return_date, status, fine) VALUES
    ((SELECT id FROM books WHERE isbn = '978-985-001-037-7'), (SELECT id FROM readers WHERE card_number = '20260001'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -3, CURRENT_DATE), DATEADD(DAY, 11, CURRENT_DATE), NULL, 'ISSUED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-185-5'), (SELECT id FROM readers WHERE card_number = '20260001'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -5, CURRENT_DATE), DATEADD(DAY, 9, CURRENT_DATE), NULL, 'ISSUED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-259-3'), (SELECT id FROM readers WHERE card_number = '20260002'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -20, CURRENT_DATE), DATEADD(DAY, -6, CURRENT_DATE), NULL, 'OVERDUE', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-111-4'), (SELECT id FROM readers WHERE card_number = '20260003'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -10, CURRENT_DATE), DATEADD(DAY, 4, CURRENT_DATE), NULL, 'ISSUED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-185-5'), (SELECT id FROM readers WHERE card_number = '20260004'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -40, CURRENT_DATE), DATEADD(DAY, -26, CURRENT_DATE), DATEADD(DAY, -28, CURRENT_DATE), 'RETURNED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-148-0'), (SELECT id FROM readers WHERE card_number = '20260005'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -25, CURRENT_DATE), DATEADD(DAY, -11, CURRENT_DATE), NULL, 'OVERDUE', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-259-3'), (SELECT id FROM readers WHERE card_number = '20260006'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -2, CURRENT_DATE), DATEADD(DAY, 12, CURRENT_DATE), NULL, 'ISSUED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-037-7'), (SELECT id FROM readers WHERE card_number = '20260007'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -45, CURRENT_DATE), DATEADD(DAY, -31, CURRENT_DATE), DATEADD(DAY, -29, CURRENT_DATE), 'RETURNED', 0.20),
    ((SELECT id FROM books WHERE isbn = '978-985-001-407-8'), (SELECT id FROM readers WHERE card_number = '20260002'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -1, CURRENT_DATE), DATEADD(DAY, 13, CURRENT_DATE), NULL, 'ISSUED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-185-5'), (SELECT id FROM readers WHERE card_number = '20260006'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -60, CURRENT_DATE), DATEADD(DAY, -46, CURRENT_DATE), DATEADD(DAY, -46, CURRENT_DATE), 'RETURNED', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-444-3'), (SELECT id FROM readers WHERE card_number = '20260008'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -15, CURRENT_DATE), DATEADD(DAY, -1, CURRENT_DATE), NULL, 'OVERDUE', 0.00),
    ((SELECT id FROM books WHERE isbn = '978-985-001-074-2'), (SELECT id FROM readers WHERE card_number = '20260003'), (SELECT id FROM users WHERE username = 'librarian'), DATEADD(DAY, -90, CURRENT_DATE), DATEADD(DAY, -76, CURRENT_DATE), DATEADD(DAY, -70, CURRENT_DATE), 'RETURNED', 0.60);
