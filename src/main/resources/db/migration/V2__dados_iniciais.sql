INSERT INTO categoria (nome, descricao) VALUES
    ('Programação', 'Desenvolvimento de software e algoritmos'),
    ('Engenharia de software', 'Projeto e manutenção de software'),
    ('Banco de dados', 'Modelagem e persistência');

INSERT INTO autor (nome, nacionalidade) VALUES
    ('Robert C. Martin', 'Estadunidense'),
    ('Eric Evans', 'Estadunidense'),
    ('Aditya Bhargava', NULL),
    ('Martin Kleppmann', NULL),
    ('Andrew Hunt', 'Estadunidense'),
    ('David Thomas', NULL);

INSERT INTO livro (titulo, isbn, ano_publicacao, quantidade_total, quantidade_disponivel, categoria_id) VALUES
    ('Código Limpo', '9788576082675', 2009, 3, 2, 1),
    ('Domain-Driven Design', '9788550800653', 2016, 2, 2, 2),
    ('Entendendo Algoritmos', '9788575225639', 2017, 1, 1, 1),
    ('Arquitetura Limpa', '9788550804606', 2019, 1, 1, 2),
    ('Projetando Sistemas Intensivos em Dados', '9788575227024', 2019, 2, 2, 3),
    ('O Programador Pragmático', '9788577807008', 2010, 2, 1, 1);

INSERT INTO livro_autor (livro_id, autor_id) VALUES
    (1, 1), (2, 2), (3, 3), (4, 1), (5, 4), (6, 5), (6, 6);

INSERT INTO leitor (nome, email, tipo, logradouro, cidade, uf, cep) VALUES
    ('Ana Ribeiro', 'ana@example.com', 'ALUNO', 'Rua A, 10', 'Santa Teresa', 'ES', '29650-000'),
    ('Bruno Melo', 'bruno@example.com', 'PROFESSOR', 'Rua B, 11', 'Santa Teresa', 'ES', '29650-000'),
    ('Carla Santos', 'carla@example.com', 'ALUNO', 'Rua C, 12', 'Santa Teresa', 'ES', '29650-000'),
    ('Diego Lima', 'diego@example.com', 'PROFESSOR', 'Rua D, 13', 'Santa Teresa', 'ES', '29650-000');

INSERT INTO emprestimo (livro_id, leitor_id, data_emprestimo, data_prevista_devolucao,
                        data_devolucao, multa, status, tipo_leitor_na_contratacao) VALUES
    (1, 1, DATEADD(DAY, -10, CURRENT_DATE), DATEADD(DAY, -3, CURRENT_DATE), NULL, 0, 'ATIVO', 'ALUNO'),
    (2, 2, DATEADD(DAY, -20, CURRENT_DATE), DATEADD(DAY, -6, CURRENT_DATE),
        DATEADD(DAY, -2, CURRENT_DATE), 2.00, 'DEVOLVIDO', 'PROFESSOR'),
    (6, 3, CURRENT_DATE, DATEADD(DAY, 7, CURRENT_DATE), NULL, 0, 'ATIVO', 'ALUNO');
