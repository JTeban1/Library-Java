-- Sample data for Library Management System
USE library_db;

-- Insert sample users (username/password for testing)
-- Admin: admin / admin123
-- Assistants: assistant1 / assist123, assistant2 / assist123
-- Members: johndoe / john123, janesmith / jane123, bobjohnson / bob123, member1 / member123
INSERT INTO users (username, password, full_name, email, status, role) VALUES
('admin', 'admin123', 'System Administrator', 'admin@library.com', 'ACTIVE', 'ADMIN'),
('assistant1', 'assist123', 'Alice Assistant', 'assistant1@library.com', 'ACTIVE', 'ASSISTANT'),
('assistant2', 'assist123', 'Bob Assistant', 'assistant2@library.com', 'ACTIVE', 'ASSISTANT'),
('johndoe', 'john123', 'John Doe', 'john.doe@email.com', 'ACTIVE', 'MEMBER'),
('janesmith', 'jane123', 'Jane Smith', 'jane.smith@email.com', 'ACTIVE', 'MEMBER'),
('bobjohnson', 'bob123', 'Bob Johnson', 'bob.johnson@email.com', 'ACTIVE', 'MEMBER'),
('member1', 'member123', 'Test Member', 'member1@library.com', 'ACTIVE', 'MEMBER');

-- Insert sample books
INSERT INTO books (title, author, isbn, publisher, year_published, genre, quantity, availability_status) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 'Scribner', 1925, 'Fiction', 3, 'AVAILABLE'),
('1984', 'George Orwell', '978-0451524935', 'Signet Classic', 1949, 'Science Fiction', 2, 'AVAILABLE'),
('To Kill a Mockingbird', 'Harper Lee', '978-0061120084', 'Harper Perennial', 1960, 'Fiction', 2, 'AVAILABLE'),
('Pride and Prejudice', 'Jane Austen', '978-0141439518', 'Penguin Classics', 1813, 'Romance', 2, 'AVAILABLE'),
('The Catcher in the Rye', 'J.D. Salinger', '978-0316769174', 'Little, Brown', 1951, 'Fiction', 1, 'AVAILABLE');

-- Insert sample loans (user_id 4 = johndoe, user_id 5 = janesmith)
-- Standard loan period is 14 days
INSERT INTO loans (book_id, user_id, loan_date, due_date, status) VALUES
(1, 4, '2024-10-01', '2024-10-15', 'ACTIVE'),
(2, 5, '2024-10-05', '2024-10-19', 'ACTIVE');

-- Update book availability for loaned books
UPDATE books SET availability_status = 'LOANED' WHERE book_id IN (1, 2);
